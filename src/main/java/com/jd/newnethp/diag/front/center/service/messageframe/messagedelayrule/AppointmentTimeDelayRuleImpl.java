package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.media.RecordExportRpc;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
import com.jd.newnethp.media.diag.export.media.enums.BusinessTypeEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;

/**
* @ClassName : AppointmentTimeDelayRuleImpl
* @Description :电话问诊开始前10分钟提醒医生接听短信规则
* @Author : ext.guoshuai5
* @Date: 2022/7/6 16:24
*/
@Component("appointmentTimeDelayRule")
public class AppointmentTimeDelayRuleImpl implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(AppointmentTimeDelayRuleImpl.class);

    private static final long TEN_MINUTES_IN_MILLISECOND = 10 * 60 * 1000L;

    /**
     * 通话时长判断节点
     */
    private static final Integer TIME_LIMIT = 120;

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Autowired
    private RecordExportRpc recordExportRpc;

    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Long result = -1L;
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("AppointmentTimeDelayRuleImpl#executeRule -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return result;
        }
        try {
            Long diagId = Long.parseLong(sendMessageData.getParam().get("diagId") + "");
            DiagQueryParam param = new DiagQueryParam();
            param.setDiagId(diagId);
            DiagInfoDTO nethpDiagInfoByDiagId = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
            if (nethpDiagInfoByDiagId != null) {
                //限定问诊单类型才去查呼叫记录,关联两个ducc消息:front_msg_pay_finish_delay_sms/front_msg_update_appointment_time_delay_sms
                //非电话类型直接返回
                if(!DiagTypeEnum.PHONE.getId().equals(nethpDiagInfoByDiagId.getDiagType())  &&  !DiagTypeEnum.PHONE_MENTALITY.getId().equals(nethpDiagInfoByDiagId.getDiagType())){
                    logger.info("AppointmentTimeDelayRuleImpl#executeRule ->问诊单不是电话类型,不进行后续查询呼叫记录处理,问诊单号:{}", diagId);
                    return result;
                }

                logger.info("AppointmentTimeDelayRuleImpl#executeRule -> businessId={}, businessType={}", nethpDiagInfoByDiagId.getPlatformDiagId().toString(), BusinessTypeEnum.DIAG_COMMON.type);
                List<MeetingCallRecordSumDTO> meetingCallRecordSumDTOS = recordExportRpc.queryRecordSumByBusIdAndType(nethpDiagInfoByDiagId.getPlatformDiagId().toString(), BusinessTypeEnum.DIAG_COMMON.type);
                logger.info("AppointmentTimeDelayRuleImpl#executeRule -> meetingCallRecordSumDTOS={}", JsonUtil.toJSONString(meetingCallRecordSumDTOS));
                boolean normalFlag = false;
                if (!CollectionUtils.isEmpty(meetingCallRecordSumDTOS)) {
                    for (MeetingCallRecordSumDTO item : meetingCallRecordSumDTOS) {
                        if (item.getTalkedTime() != null && item.getTalkedTime() > TIME_LIMIT) {
                            normalFlag = true;
                            break;
                        }
                    }
                }
                Date appointmentTime = nethpDiagInfoByDiagId.getAppointmentTime();
                if (!normalFlag && appointmentTime != null) {
                    long now = System.currentTimeMillis();
                    long scheduledTime = appointmentTime.getTime() - TEN_MINUTES_IN_MILLISECOND;
                    result = (scheduledTime - now) / 1000;
                }

            } else {
                logger.error("AppointmentTimeDelayRuleImpl#executeRule -> 问诊单查询失败 diagId={},延时设置为-1，消息立即发送，但是会在发送规则中被拦截", diagId);
            }
        } catch (Exception e) {
            logger.error("AppointmentTimeDelayRuleImpl#executeRule -> has error!，延时设置为-1，消息立即发送，但是会在发送规则中被拦截", e);
        }
        logger.info("AppointmentTimeDelayRuleImpl#executeRule -> result:{}", result);
        return result;
    }

}