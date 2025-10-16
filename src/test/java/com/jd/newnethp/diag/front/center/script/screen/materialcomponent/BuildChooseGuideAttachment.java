package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author anyongcong
 * @description: 构建挑选指南
 * @date 2025/4/4 16:08
 */
public class BuildChooseGuideAttachment extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("BuildChooseGuideAttachment -> run | binding:{}", JSON.toJSONString(binding));
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            Map<String, Object> chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
            if (Objects.isNull(chatKeyWords.get("eq_drug_generic_name"))){
                return null;
            }
            List<String> drugNames = (List<String>) chatKeyWords.get("eq_drug_generic_name");
            Long screenRecordId = screenItemInfo.getScreenRecordId();

            // 增加帮你挑
            String drugName = drugNames.get(0);
            String screenRecordShowKey = "robot4_help_choose_show_in_screenRecordId_" + screenRecordId + "_" + drugName;
            boolean showInScreenRecordId = jimRedisService.exsits(screenRecordShowKey);
            logger.info("BuildChooseGuideAttachment screenRecordShowKey={},showInScreenRecordId={}", screenRecordShowKey, showInScreenRecordId);
            if (showInScreenRecordId) {
                return null;
            }
            String cacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_DRUG_HELP_CHOOSE_CACHE, drugName);
            String cacheValue = jimRedisService.get(cacheKey);
            logger.info("BuildChooseGuideAttachment cacheKey={},cacheValue={}", cacheKey, cacheValue);
            if (StringUtil.isBlank(cacheValue)) {
                return null;
            }
            Map<String, String> drugNameConfigMap = JsonUtil.parseObject(cacheValue, Map.class);
            JSONObject contentMap = new JSONObject();
            contentMap.put("labelName", "推荐内容");
            contentMap.put("title", drugName + "·挑选指南");
            contentMap.put("url", drugNameConfigMap.get("jumpUrl"));
            jimRedisService.setEx(screenRecordShowKey, "1", 1, TimeUnit.DAYS);
            List<JSONObject> quoteList = new ArrayList<>();
            quoteList.add(contentMap);
            Map<String, Object> result = new HashMap<>();
            result.put("contentList", quoteList);
            return result;
        }catch (Exception e){
            logger.error("BuildChooseGuideAttachment-->run exception:", e);
        }
        return null;
    }



}
