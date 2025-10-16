package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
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

@Component("NPSLastTenMinutesDelyRule")
public class NPSLastTenMinutesDelyRuleImpl implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(NPSLastTenMinutesDelyRuleImpl.class);

    private static final long TEN_MINUTES_IN_MINUTES = 10;
    private static final long TEN_MINUTES_IN_MILLISECOND = 10 * 60 * 1000L;
    private static final long TEN_SECOND_IN_MILLISECOND = 10 * 1000L;


    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Long result = -1L;
        if (sendMessageData == null || sendMessageData.getParam() == null || sendMessageData.getParam().get("diagId") == null) {
            logger.error("NPSLastTenMinutesDelyRuleImpl#executeRule -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return result;
        }
        try {
            Long diagId = Long.parseLong(sendMessageData.getParam().get("diagId") + "");
            DiagQueryParam param = new DiagQueryParam();
            param.setDiagId(diagId);
            DiagInfoDTO nethpDiagInfoByDiagId = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
            if (nethpDiagInfoByDiagId != null) {
                long now = System.currentTimeMillis();
                Date diagnoseStartTime = nethpDiagInfoByDiagId.getDiagnoseStartTime();
                Integer diagLimitTimes = nethpDiagInfoByDiagId.getDiagLimitTimes();
                if (diagLimitTimes == null || diagLimitTimes <= TEN_MINUTES_IN_MINUTES) {
                    logger.info("NPSLastTenMinutesDelyRuleImpl#executeRule -> 问诊单持续时间小于等于10分钟，延时设置为-1，消息立即发送，但是会在发送规则中被拦截");
                    return result;
                }
                long scheduledTime = diagnoseStartTime.getTime() + diagLimitTimes * 60 * 1000 - TEN_MINUTES_IN_MILLISECOND - TEN_SECOND_IN_MILLISECOND;
                if (scheduledTime <= now) {
                    logger.info("NPSLastTenMinutesDelyRuleImpl#executeRule -> 计划发送时间小于等于当前时间，不再发送延时提醒，延时设置为-1，消息立即发送，但是会在发送规则中被拦截");
                    return result;
                }
                result = (scheduledTime - now) / 1000;
            } else {
                logger.error("NPSLastTenMinutesDelyRuleImpl#executeRule -> 问诊单查询失败 diagId={},延时设置为-1，消息立即发送，但是会在发送规则中被拦截", diagId);
            }
        } catch (Exception e) {
            logger.error("NPSLastTenMinutesDelyRuleImpl#executeRule -> has error!，延时设置为-1，消息立即发送，但是会在发送规则中被拦截", e);
        }
        logger.info("NPSLastTenMinutesDelyRuleImpl#executeRule -> result:{}", result);
        return result;
    }

}