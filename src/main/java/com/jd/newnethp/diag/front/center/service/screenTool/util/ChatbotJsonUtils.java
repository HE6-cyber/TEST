package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class ChatbotJsonUtils {

    public static String toJSONString(Object object) {
        return object == null ? null : JSON.toJSONString(object, SerializerFeature.DisableCircularReferenceDetect);
    }

    public static JSONObject parseLLMContent(String llmContent) {
        if(Objects.isNull(llmContent) || StringUtil.isEmpty(llmContent)){
            return null;
        }
        try {
            Pattern pattern = Pattern.compile("```json\\s+(.*?)\\s+```", Pattern.DOTALL);
            if (StringUtil.isNotEmpty(llmContent)) {
                Matcher matcher = pattern.matcher(llmContent);
                if (matcher.find()) {
                    // 提取JSON代码部分
                    llmContent = matcher.group(1);
                }
                return JsonUtil.parseObject(llmContent);
            }
        } catch (Exception e) {
            log.error("ChatbotJsonUtils parseLLMContent error", e);
        }
        return null;
    }
}
