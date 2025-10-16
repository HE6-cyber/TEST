package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * groupReceptionDoctorPin初始化
 *
 * @author chenweixu3
 * @date 2021-04-12 18:27
 */
@Service
public class GroupReceptionDoctorPinInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(GroupReceptionDoctorPinInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        String groupReceptionDoctorPin = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("GroupReceptionDoctorPinInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            InnerBusinessData innerBusinessData = (InnerBusinessData) messageDataMap.get(MessageDataInitEnum.COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey());
            logger.debug("GroupReceptionDoctorPinInit#initData -> 上下文获取 innerBusinessData={}", JsonUtil.toJSONString(innerBusinessData));
            if (null == innerBusinessData) {
                logger.debug("GroupReceptionDoctorPinInit#initData -> 上下文中不存在innerBusinessData");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "上下文中不存在innerBusinessData");
            }
            if (StringUtil.isBlank(innerBusinessData.getGid())) {
                logger.debug("GroupReceptionDoctorPinInit#initData -> innerBusinessData数据错误 innerBusinessData={}", JsonUtil.toJSONString(innerBusinessData));
                return groupReceptionDoctorPin;
            }
            String doctorPin = diagInfo.getDoctorPin();
            if (!StringUtil.isBlank(diagInfo.getReceptionAssistantDoctorPin())) {
                doctorPin = diagInfo.getReceptionAssistantDoctorPin();
            }
            groupReceptionDoctorPin = doctorPin;
        } catch (DataInitException de) {
            logger.error("GroupReceptionDoctorPinInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("GroupReceptionDoctorPinInit#initData -> has error", e);
        }
        logger.info("GroupReceptionDoctorPinInit#initData -> groupReceptionDoctorPin={}", groupReceptionDoctorPin);
        return groupReceptionDoctorPin;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_GROUPRECEPTIONDOCTORPIN_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_GROUPRECEPTIONDOCTORPIN_OF_MESSAGE_DATA_INIT.getKey();
    }

}