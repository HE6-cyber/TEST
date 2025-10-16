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
* @ClassName : AppointmentTimeDelay5RuleImpl
* @Description :系统视频来电前5分钟--公众号订阅消息--您的{2}将在{3}分钟后开始
* @Author : ext.guoshuai5
* @Date: 2022/9/26 15:47
*/
@Component("appointmentTimeDelay5Rule")
public class AppointmentTimeDelay5RuleImpl implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(AppointmentTimeDelay5RuleImpl.class);

    private static final long FIVE_MINUTES_IN_MILLISECOND = 5 * 60 * 1000L;

    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Long result = -1L;
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("AppointmentTimeDelay5RuleImpl#executeRule -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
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
                    long scheduledTime = appointmentTime.getTime() - FIVE_MINUTES_IN_MILLISECOND;
                    result = (scheduledTime - now) / 1000;
                }

            } else {
                logger.error("AppointmentTimeDelay5RuleImpl#executeRule -> 问诊单查询失败 diagId={},延时设置为-1，消息立即发送，但是会在发送规则中被拦截", diagId);
            }
        } catch (Exception e) {
            logger.error("AppointmentTimeDelay5RuleImpl#executeRule -> has error!，延时设置为-1，消息立即发送，但是会在发送规则中被拦截", e);
        }
        logger.info("AppointmentTimeDelay5RuleImpl#executeRule -> result:{}", result);
        return result;
    }

}