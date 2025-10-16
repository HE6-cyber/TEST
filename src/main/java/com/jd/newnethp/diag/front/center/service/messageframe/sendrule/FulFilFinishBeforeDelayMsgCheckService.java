package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.mq.dto.FulfilFinishRuleConfig;
import com.jdh.nethp.message.frame.MessageCheckService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

/**
 * @ClassName fulFilFinishBeforeDelayMsgCheckService
 * @Description yebin20
 * @Author yebin20
 * @Date 2022/11/15 21:59
 * @Version 1.0
 **/
@Component("fulFilFinishBeforeDelayMsgCheckService")
public class FulFilFinishBeforeDelayMsgCheckService implements MessageCheckService {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Boolean exeCuteRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        if (sendMessageData == null) {
            logger.error("fulFilFinishBeforeDelayMsgCheckService#executing -> sendMessageData为空，FulFilFinishAfterDelayMsgCheckService校验不通过，不发送此规则消息");
            return false;
        }
        try {
            Map<String, Object> param = sendMessageData.getParam();
            if (!param.containsKey("expiryDate")) {
                logger.error("fulFilFinishBeforeDelayMsgCheckService#executing -> expiryDate为空，FulFilFinishAfterDelayMsgCheckService校验不通过，不发送此规则消息");
                return false;
            }
            Date expiryDate = new Date(Long.parseLong(sendMessageData.getParam().get("expiryDate") + ""));
            FulfilFinishRuleConfig fulfilFinishRuleConfig = new FulfilFinishRuleConfig(JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.FULFILFINISH_MESSAGE_RULE_CONFIG)));
            //过期时间 - 过期前时长 要大于当前时间 才能发送
            return expiryDate.getTime() - fulfilFinishRuleConfig.getBeforeDayInMinutes() * 60 * 1000 > System.currentTimeMillis();
        } catch (Exception e) {
            logger.error("fulFilFinishBeforeDelayMsgCheckService#executeRule -> has error", e);
        }
        return Boolean.TRUE;
    }
}
