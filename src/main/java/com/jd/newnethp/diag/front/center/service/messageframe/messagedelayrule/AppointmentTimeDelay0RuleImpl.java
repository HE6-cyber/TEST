package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
* @ClassName : AppointmentTimeDelay0RuleImpl
* @Description :系统或医生发起视频来电--公众号订阅消息--{0}{1}向您发起视频呼叫
* @Author : ext.guoshuai5
* @Date: 2022/9/26 15:47
*/
@Component("appointmentTimeDelay0Rule")
public class AppointmentTimeDelay0RuleImpl implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(AppointmentTimeDelay0RuleImpl.class);

    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Long result = -1L;
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("AppointmentTimeDelay0RuleImpl#executeRule -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return result;
        }
        try {
            Long diagId = Long.parseLong(sendMessageData.getParam().get("diagId") + "");
            DiagQueryParam param = new DiagQueryParam();
            param.setDiagId(diagId);
            DiagInfoDTO nethpDiagInfoByDiagId = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
            if (nethpDiagInfoByDiagId != null) {
                Date appointmentTime = nethpDiagInfoByDiagId.getAppointmentTime();
                if (appointmentTime != null) {
                    long now = System.currentTimeMillis();
                    result = (appointmentTime.getTime() - now) / 1000;
                }

            } else {
                logger.error("AppointmentTimeDelay0RuleImpl#executeRule -> 问诊单查询失败 diagId={},延时设置为-1，消息立即发送，但是会在发送规则中被拦截", diagId);
            }
        } catch (Exception e) {
            logger.error("AppointmentTimeDelay0RuleImpl#executeRule -> has error!，延时设置为-1，消息立即发送，但是会在发送规则中被拦截", e);
        }
        logger.info("AppointmentTimeDelay0RuleImpl#executeRule -> result:{}", result);
        return result;
    }

}