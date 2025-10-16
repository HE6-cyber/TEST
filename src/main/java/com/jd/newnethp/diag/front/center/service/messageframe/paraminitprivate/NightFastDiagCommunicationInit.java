package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.media.RecordExportRpc;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
import com.jd.newnethp.media.diag.export.media.enums.BusinessTypeEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 夜间速诊-问诊结束后查询该问诊单所有会话记录判定是否存在有效沟通
 * @author chenweixu3
 * @date 2022/4/1 11:05 AM
 **/
@Service
public class NightFastDiagCommunicationInit implements MessageDataInit {

    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(NightFastDiagCommunicationInit.class);
    /**
     * 通话时长判断节点
     */
    private static final Integer TIME_LIMIT = 120;
    /**
     * 异常结束责任方-医生
     */
    private static final Integer EXCEPTION_DOCTOR = 1;
    /**
     * 异常结束责任方-患者
     */
    private static final Integer EXCEPTION_PATIENT = 2;


    @Autowired
    private RecordExportRpc recordExportRpc;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        // 当问诊结束时，查询诊中该问诊单下所有通话，若没有结果，返回null
        // 有结果，判断是否存在正常结束（时长需大于2分钟）的电话通话
        // 若存在，返回null
        // 若不存在，校验最后一次通话情况，1. 接通未超过2分钟 || 医生未接通 = 医生未接通；2. 患者未接通；
        Integer NFDExceptionResponsibleRole = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.info("NightFastDiagCommunicationInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (BusinessSceneEnum.NIGHT_FAST_DIAG.getType().equals(diagInfo.getInnerBusinessDataObj().getBusinessScene())) {
                logger.debug("NightFastDiagCommunicationInit#judgeDuty -> businessId={}, businessType={}", diagInfo.getPlatformDiagId().toString(), BusinessTypeEnum.DIAG_COMMON.type);
                List<MeetingCallRecordSumDTO> meetingCallRecordSumDTOS = recordExportRpc.queryRecordSumByBusIdAndType(diagInfo.getPlatformDiagId().toString(), BusinessTypeEnum.DIAG_COMMON.type);
                logger.debug("NightFastDiagCommunicationInit#judgeDuty -> result={}", JsonUtil.toJSONString(meetingCallRecordSumDTOS));
                if (!CollectionUtils.isEmpty(meetingCallRecordSumDTOS)) {
                    boolean normalFlag = false;
                    for (MeetingCallRecordSumDTO item : meetingCallRecordSumDTOS) {
                        if ((item.getMeetingStatus() == 1 || item.getMeetingStatus() == 3) && item.getTalkedTime() > TIME_LIMIT) {
                            normalFlag = true;
                            break;
                        }
                    }
                    if (!normalFlag) {
                        MeetingCallRecordSumDTO lastMeeting = meetingCallRecordSumDTOS.stream().sorted(Comparator.comparing(MeetingCallRecordSumDTO::getCreated).reversed()).collect(Collectors.toList()).get(0);
//                        if ((lastMeeting.getMeetingStatus() == 1 || lastMeeting.getMeetingStatus() == 3) && lastMeeting.getTalkedTime() <= TIME_LIMIT) {
//                            NFDExceptionResponsibleRole = EXCEPTION_DOCTOR;
//                        } else if (lastMeeting.getMeetingStatus() == 2) {
//                            if (StringUtils.isBlank(lastMeeting.getErrorPin())) {
//                                logger.error("NightFastDiagCommunicationInit#judgeDuty -> meetingStatus is 2, but errorPin is null, meetingId={}", lastMeeting.getId());
//                            } else {
//                                NFDExceptionResponsibleRole = judgeDuty(diagInfo, lastMeeting.getErrorPin());
//                            }
//                        }
                        if (lastMeeting.getMeetingStatus() == 2) {
                            if (StringUtils.isBlank(lastMeeting.getErrorPin())) {
                                logger.error("NightFastDiagCommunicationInit#judgeDuty -> meetingStatus is 2, but errorPin is null, meetingId={}", lastMeeting.getId());
                            } else {
                                NFDExceptionResponsibleRole = judgeDuty(diagInfo, lastMeeting.getErrorPin());
                            }
                        }
                    }
                }
            }
        } catch (DataInitException de) {
            logger.error("NightFastDiagCommunicationInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("NightFastDiagCommunicationInit#initData -> has error", e);
        }
        logger.info("NightFastDiagCommunicationInit#initData -> NFDExceptionResponsibleRole={}", NFDExceptionResponsibleRole);
        return NFDExceptionResponsibleRole;
    }

    private Integer judgeDuty(DiagInfoTransferDTO diagInfo, String userPin) {
        if (userPin.equals(diagInfo.getUserPin())) {
            return EXCEPTION_PATIENT;
        }
        return EXCEPTION_DOCTOR;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.NIGHTFASTDIAG_COMMUNICATION_INFO.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.NIGHTFASTDIAG_COMMUNICATION_INFO.getKey();
    }

}