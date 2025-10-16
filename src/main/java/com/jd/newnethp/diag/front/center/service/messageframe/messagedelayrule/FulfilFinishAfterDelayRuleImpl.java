package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.mq.dto.FulfilFinishRuleConfig;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;


@Component("fulfilFinishAfterDelayRule")
public class FulfilFinishAfterDelayRuleImpl implements MessageDelayRuleService {

    private final Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;


    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        long result = -1L;
        try {
            Date effectiveDate = new Date(Long.parseLong(sendMessageData.getParam().get("effectiveDate") + ""));
            FulfilFinishRuleConfig fulfilFinishRuleConfig = new FulfilFinishRuleConfig(JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.FULFILFINISH_MESSAGE_RULE_CONFIG)));
            if (effectiveDate != null) {
                if (fulfilFinishRuleConfig != null) {
                    result = fulfilFinishRuleConfig.getAfterDayInMinutes() * 60 ;
                } else {
                    logger.error("FulfilFinishAfterDelayRuleImpl#executeRule -> sendMessageData.fulfilFinishRuleConfigObj is null");
                }
            } else {
                logger.error("FulfilFinishAfterDelayRuleImpl#executeRule -> sendMessageData.effectiveDate is null");
            }
        } catch (Exception e) {
            logger.error("FulfilFinishAfterDelayRuleImpl#executeRule -> has error", e);
        }
        return result;
    }

}