package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.MessageGrayscaleDTO;
import com.jdh.nethp.message.frame.MessageSendRuleService;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 抽象发送规则
 * @author zhangkai317
 * @date 2021年03月21日
 */
public abstract class AbstractSendMsgRule implements MessageSendRuleService {

    private static final Logger logger = LogUtil.getLogger(AbstractSendMsgRule.class);

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ABTestService abTestService;

    @Override
    public Boolean executeRule(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        logger.debug("AbstractSendMsgRule#executeRule -> msgId:{}, messageDataMap:{}", sendMsgConfig.getMsgId(), JsonUtil.toJSONString(messageDataMap));
        Boolean check = checkRule(messageDataMap, sendMessageData, sendMsgConfig);
        logger.debug("AbstractSendMsgRule#executeRule -> checkRule result:{}", check);
        if (!check) {
            return false;
        }
        Boolean grayscale = grayscaleRule(messageDataMap, sendMessageData, sendMsgConfig);
        logger.debug("AbstractSendMsgRule#executeRule -> grayscaleRule result:{}", grayscale);
        if (!grayscale) {
            return false;
        }
        return executing(messageDataMap, sendMessageData, sendMsgConfig);
    }

    /**
     * 执行抽象的发送规则
     */
    private Boolean checkRule(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        try {
            // 从消息配置中获取sendMsgRuleDuccKey
            Map<String, Object> msgDynamicConfigMap = sendMsgConfig.getMsgDynamicConfig();
            Object duccKeyObj = msgDynamicConfigMap.get("sendMsgRuleDuccKey");
            if (duccKeyObj == null || StringUtil.isBlank(duccKeyObj.toString())) {
                return true;
            }
            // 根据sendMsgRuleDuccKey的值，获取support空间的配置
            String duccKey = duccKeyObj.toString();
            String duccValue = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, duccKey, "");
            if (StringUtil.isBlank(duccValue)) {
                return true;
            }
            logger.debug("AbstractSendMsgRule#checkRule -> config:{}", duccValue);
            JSONObject ruleConfig = JsonUtil.parseObject(duccValue);
            Map<String, String> ruleConfigKeyMap = ruleConfig.getObject("checkKey", new TypeReference<Map<String, String>>(){});
            if (MapUtils.isEmpty(ruleConfigKeyMap)) {
                return true;
            }
            // 根据support空间的配置对本次消息进行校验
            JsonObjectConfig configJsonPath = new JsonObjectConfig(duccValue);
            JsonObjectConfig configParam = new JsonObjectConfig(JsonUtil.toJSONString(messageDataMap));
            for (String key : ruleConfigKeyMap.keySet()) {
                String field = ruleConfigKeyMap.get(key);
                Object fieldValue = configParam.getConfigObject(field);
                String fieldValueStr = "";
                // 如果属性为空不发送消息
                if (fieldValue != null && StringUtil.isNotBlank(fieldValue.toString())) {
                    fieldValueStr = fieldValue.toString();
                }
                List<String> ruleValueList = configJsonPath.getList("checkRule." + key);
                // 不包含
                if (key.startsWith("not_")) {
                    // 不包含的属性,找到户返回false
                    if (ruleValueList.contains(fieldValueStr)) {
                        logger.debug("AbstractSendMsgRule#checkRule -> notContains return false checkKey:{}, checkFiled:{}, checkValue:{}, config:{}", key, field, fieldValueStr, ruleValueList);
                        return false;
                    }
                } else {
                    // 包含的值,找不到返回false
                    if (!ruleValueList.contains(fieldValueStr)) {
                        logger.debug("AbstractSendMsgRule#checkRule -> contains return false checkKey:{}, checkFiled:{}, checkValue:{}, config:{}", key, field, fieldValueStr, ruleValueList);
                        return false;
                    }
                }
            }
            logger.debug("AbstractSendMsgRule#checkRule -> rule pass--->");
            return true;
        } catch (Exception e) {
            logger.error("AbstractSendMsgRule#checkRule -> has error", e);
            UmpUtil.getInstance().businessAlarm(UmpKeyConstant.ABSTRACTSENDMSGRULE_CHECKRULE_ERROR, System.currentTimeMillis(), "配置化消息发送-AbstractSendMsgRule#checkRule异常");
            return false;
        }
    }

    /**
     * 消息灰度：结合试金石
     */
    private Boolean grayscaleRule(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        try {
            // 从消息配置中获取grayscaleRuleDuccKey
            Map<String, Object> msgDynamicConfigMap = sendMsgConfig.getMsgDynamicConfig();
            Object duccKeyObj = msgDynamicConfigMap.get("grayscaleRuleDuccKey");
            if (duccKeyObj == null || StringUtil.isBlank(duccKeyObj.toString())) {
                logger.debug("AbstractSendMsgRule#grayscaleRule -> grayscaleRuleDuccKey is null");
                return true;
            }
            // 根据grayscaleRuleDuccKey的值，获取support空间的配置
            String duccKey = duccKeyObj.toString();
            String duccValue = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, duccKey, "");
            if (StringUtil.isBlank(duccValue)) {
                logger.debug("AbstractSendMsgRule#grayscaleRule -> grayscaleRuleDuccValue is null");
                return true;
            }
            logger.debug("AbstractSendMsgRule#grayscaleRule -> config:{}", duccValue);
            MessageGrayscaleDTO messageGrayscaleDTO = JsonUtil.parseObject(duccValue, MessageGrayscaleDTO.class);
            // 配置检查
            if (!checkMessageGrayscaleConfig(messageGrayscaleDTO)) {
                logger.debug("AbstractSendMsgRule#grayscaleRule -> checkMessageGrayscaleConfig is false");
                return true;
            }
            // userPin提取
            parseUserPin(messageGrayscaleDTO, messageDataMap);
            logger.debug("AbstractSendMsgRule#grayscaleRule -> messageGrayscaleDTO:{}", JsonUtil.toJSONString(messageGrayscaleDTO));
            // 根据support空间的配置对本次消息进行校验
            UserInfo userInfo = new UserInfo();
            userInfo.setUserPin(messageGrayscaleDTO.getUserPin());
            ExpLabel expLabelInfo = abTestService.getExpLabelInfo(userInfo, messageGrayscaleDTO.getExpId(), messageGrayscaleDTO.getDefaultExpLabel());
            if (Objects.isNull(expLabelInfo) || !expLabelInfo.isRunning()) {
                logger.debug("AbstractSendMsgRule#grayscaleRule -> ab试验或已结束");
                return true;
            }
            Boolean abTestResult = abTestService.getBooleanValue(
                    messageGrayscaleDTO.getExpId(),
                    expLabelInfo.getLabel(),
                    messageGrayscaleDTO.getResultKey(),
                    messageGrayscaleDTO.getDefaultResult()
            );
            logger.debug("AbstractSendMsgRule#grayscaleRule -> abTestResult={}", abTestResult);
            return messageGrayscaleDTO.getMessageJudge().equals(abTestResult);
        } catch (Exception e) {
            logger.error("AbstractSendMsgRule#grayscaleRule -> has error", e);
            UmpUtil.getInstance().businessAlarm(UmpKeyConstant.ABSTRACTSENDMSGRULE_GRAYSCALERULE_ERROR, System.currentTimeMillis(), "配置化消息发送-AbstractSendMsgRule#grayscaleRule异常");
            return false;
        }
    }

    /**
     * 检查消息灰度配置
     */
    private boolean checkMessageGrayscaleConfig(MessageGrayscaleDTO messageGrayscaleDTO) {
        if (Objects.isNull(messageGrayscaleDTO)
                || Objects.isNull(messageGrayscaleDTO.getGrayscale())
                || Objects.equals(messageGrayscaleDTO.getGrayscale(),Boolean.FALSE)
                || StringUtil.hasBlank(messageGrayscaleDTO.getUserPin(), messageGrayscaleDTO.getExpId(), messageGrayscaleDTO.getDefaultExpLabel(), messageGrayscaleDTO.getResultKey())
                || Objects.isNull(messageGrayscaleDTO.getDefaultResult())
                || Objects.isNull(messageGrayscaleDTO.getMessageJudge())
        ) {
            logger.info("AbstractSendMsgRule#checkMessageGrayscaleConfig -> 配置校验不通过 messageGrayscaleDTO={}", messageGrayscaleDTO);
            return false;
        }
        return true;
    }

    /**
     * userPin提取
     */
    private void parseUserPin(MessageGrayscaleDTO messageGrayscaleDTO, MessageDataMap messageDataMap) {
        JsonObjectConfig messageContext = new JsonObjectConfig(JsonUtil.toJSONString(messageDataMap));
        Object userPin = messageContext.getConfigObject(messageGrayscaleDTO.getUserPin());
        if (Objects.nonNull(userPin)) {
            messageGrayscaleDTO.setUserPin(userPin.toString());
        }
    }

    protected abstract Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig);

}