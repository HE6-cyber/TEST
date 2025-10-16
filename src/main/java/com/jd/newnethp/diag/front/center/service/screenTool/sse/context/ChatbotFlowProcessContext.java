package com.jd.newnethp.diag.front.center.service.screenTool.sse.context;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @ClassName ChatbotFlowProcessContext
 * @Author gaoyanguo3
 * @Description 流程编排执行上下文
 * @Date 11:12 2025/5/30
 **/

@Slf4j
public class ChatbotFlowProcessContext {


    @Getter
    private Map<String, Map<String, Object>> data = new ConcurrentHashMap<>();


    private void put0(String topic, String key, Object value) {
        if (!data.containsKey(topic)) {
            data.put(topic, new HashMap<>());
        }
        data.get(topic).put(key, value);
    }


    public void put(String topic, String key, Object value) {
        this.put0(topic, key, value);
    }


    /**
     * 设置chatKeyWords
     *
     * @param key
     * @param value
     */
    public void putChatKeyWords(String key, Object value) {
        this.put(RobotConstants.CHAT_KEY_WORDS, key, value);
    }

    public void putChatKeyWords(Map<String, Object> map) {
        if (CollectionUtils.isEmpty(map)) {
            return;
        }
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            this.putChatKeyWords(entry.getKey(), entry.getValue());
        }
    }


    public void putShanHeLLmVariable(String key, Object value){
        this.put(RobotConstants.SHAN_HE_VARIABLE, key, value);
    }


    public void putEnvironment(String key, Object value){
        this.put(RobotConstants.ENVIRONMENT_CONTEXT_KEY, key, value);
    }

    public void putEnvironmentMap(Map<String, Object> map){
        if (CollectionUtils.isEmpty(map)) {
            return;
        }
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            this.putEnvironment(entry.getKey(), entry.getValue());
        }
    }

    public void putShanHeLLmVariable(Map<String, Object> map) {
        if (CollectionUtils.isEmpty(map)) {
            return;
        }
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            this.putShanHeLLmVariable(entry.getKey(), entry.getValue());
        }
    }


    public Object getShanHeLLmVariable(String key) {
        return get(RobotConstants.SHAN_HE_VARIABLE, key);
    }

    /**
     * 从chatKeyWords中获取数据
     *
     * @param key
     * @param clazz
     * @param <T>
     * @return
     */
    public <T> T getChatKeyWords(String key, Class<T> clazz) {
        return get(RobotConstants.CHAT_KEY_WORDS, key, clazz);
    }

    public Object getChatKeyWords(String key) {
        return get(RobotConstants.CHAT_KEY_WORDS, key);
    }

    public Map<String,Object>  get(String topic){
        return this.data.get(topic);
    }

    public void putCompResult(String key, Object value) {
        checkFlowContextKey(key);
        this.put(RobotConstants.CHAT_BOT_COMPONENT_RESULT, key, value);
    }

    private void checkFlowContextKey(String key) {
        DuccUtil duccUtil = SpringContextHolder.getBean(DuccUtil.class);
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "chatbot_flow_comp_result_key_config", "{}");
        Map<String, String> compResultKey = JsonUtil.parseObject(config, Map.class);
        boolean configKeyValue = compResultKey.containsKey(key);
        if (!configKeyValue) {
            log.info("cChatbotFlowProcessContext.putCompResult 设置的key没有配置，请先配置后在设置");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
    }


    public <T> T getCompResult(String key, Class<T> clazz) {
        return get(RobotConstants.CHAT_BOT_COMPONENT_RESULT, key, clazz);
    }


    public <T> T get(String topic, String key, Class<T> clazz) {
        if (!data.containsKey(topic)) {
            return null;
        }
        return clazz.cast(data.get(topic).get(key));
    }


    public Map<String, Object> get(String topic, String... keys) {
        Map<String, Object> topicData = data.get(topic);
        if (topicData == null) {
            return null;
        }
        Map<String, Object> result = new HashMap<>();
        for (String key : keys) {
            result.put(key, topicData.get(key));
        }
        return result;
    }


}
