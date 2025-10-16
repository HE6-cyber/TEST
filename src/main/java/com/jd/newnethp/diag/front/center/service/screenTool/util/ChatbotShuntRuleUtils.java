package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.ChatbotGrayShuntConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName ChatbotShuntRuleUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 15:33 2025/6/26
 **/
@Component
@Slf4j
public class ChatbotShuntRuleUtils {

    /**
     * 默认分入流量比 1/1000
     */
    private static final Integer DEFAULT_SHUNT_PROPORTION = 1;

    /**
     * 全流量线
     */
    private static final Integer FULL_FLOW_LINE = 1000;

    /**
     * 0流量线
     */
    private static final Integer ZERO_FLOW_LINE = 0;


    @Autowired
    private DuccUtil duccUtil;


    private boolean getShuntConfigShunt(String pin,String screenItemId) {
        String config= duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG,"chatbot_item_flow_shunt_rule_config", "");
        if (StringUtil.isBlank(config)) {
            log.info("ChatbotShuntRuleUtils.getShuntConfigShunt config为空");
            return false;
        }
        Map<String,Object> configMap = JsonUtil.parseObject(config, Map.class);
        Object object = configMap.get("flow_id_" + screenItemId);
        if (Objects.isNull(object)){
            return false;
        }
        ChatbotGrayShuntConfig shuntConfig = JsonUtil.parseObject(JsonUtil.toJSONString(object),ChatbotGrayShuntConfig.class);
        return shuntRule(pin, shuntConfig.getSwitchStatus(), shuntConfig.getShuntProportion(), shuntConfig.getWhiteList(), shuntConfig.getBlackList());
    }

    public boolean getGrayShuntByPin(String pin, String screenItemId) {

        boolean shuntConfigShunt = getShuntConfigShunt(pin, screenItemId);

        return shuntConfigShunt;
    }


    private boolean shuntRule(String pin, boolean switchOpen, Integer shuntProportion, List<String> whiteListKey, List<String> blackListKey) {
        log.info("DuccShuntUtil -> shuntRule, pin={},functionName={},shuntProportion={},whiteListKey={},blackListKey={}", pin, switchOpen, shuntProportion, JsonUtil.toJSONString(whiteListKey), JsonUtil.toJSONString(blackListKey));
        // 分流开关
        if (!switchOpen) {
            return false;
        }

        // pin为空，不分流
        if (StringUtil.isBlank(pin)) {
            return false;
        }

        // 在白名单内，分流
        if (whiteListKey.contains(pin)) {
            return true;
        }

        // 在黑名单内，不分流
        if (blackListKey.contains(pin)) {
            return false;
        }

        // 在分流比例内，分流
        if (shuntProportion == null) {
            shuntProportion = DEFAULT_SHUNT_PROPORTION;
        }
        if (shuntProportion <= ZERO_FLOW_LINE) {
            return false;
        }
        if (FULL_FLOW_LINE.compareTo(shuntProportion) <= 0) {
            return true;
        }
        int remainder = shuntProportion % FULL_FLOW_LINE;
        if (remainder == ZERO_FLOW_LINE) {
            return true;
        }
        if (Math.abs(pin.hashCode()) % FULL_FLOW_LINE <= remainder) {
            return true;
        } else {
            return false;
        }
    }

}
