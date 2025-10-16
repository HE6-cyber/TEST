package com.jd.newnethp.diag.front.center.service.screenTool.strategy.util;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;

import java.net.URL;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author lijinzhao6
 * @description: CreateServiceUtil
 * @date 2024/5/22 14:17
 */
public class CreateServiceUtil {

    private static Logger logger = LogUtil.getLogger(CreateServiceUtil.class);

    /**
     * 检测工具-会话流程序号
     */
    private static String SCREEN_CHATPROCESS_SORT = "screenChatSort";

    public static List<JSONObject> getChatList(ScreenItemInfo info) {
        int sort = 0;
        List<JSONObject> jsonObjects = new ArrayList<>();
        Map<String, Object> objectMap = info.getScreenDetailsExt().get("chatConfig");
        if (MapUtils.isNotEmpty(objectMap)) {
            Collection<Object> values = objectMap.values();
            if (CollectionUtil.isNotEmpty(values)) {
                for (Object obj : values) {
                    if (Objects.isNull(obj)) {
                        continue;
                    }
                    List<JSONObject> jsonObjects1 = (List<JSONObject>) obj;
                    if (CollectionUtil.isNotEmpty(jsonObjects1)) {
                        for (JSONObject jsonObject : jsonObjects1) {
                            if (jsonObject == null) {
                                continue;
                            }
                            if (Objects.isNull(jsonObject.get(SCREEN_CHATPROCESS_SORT))) {
                                jsonObject.put(SCREEN_CHATPROCESS_SORT, sort);
                            }
                            sort++;
                        }
                        jsonObjects.addAll(jsonObjects1);
                    }
                }
            }
        }
        return jsonObjects;
    }

    public static String extractParam(String url, String paramName) {
        Pattern pattern = Pattern.compile(paramName + "=([^&]*)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }


    public static String getValueFromUrl(String url, String urlKey) {
        if (StringUtil.isEmpty(url)) {
            return null;
        }
        String roleValue = null;
        try {
            URL urlObj = new URL(url);
            String query = urlObj.getQuery(); // 获取查询字符串部分

            Map<String, String> params = new HashMap<>();
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                //兼容特殊情况：部分url里存在 &=这种特殊情况解析会报错
                if (pair != null && pair.length > 1) {
                    String key = pair[0];
                    String value = pair.length > 1 ? pair[1] : null;
                    params.put(key, value);
                }
            }

            if (params.containsKey(urlKey)) {
                roleValue = params.get(urlKey);
            }
        } catch (Exception e) {
            logger.error("ScreenToolServiceImpl.getValueFromUrl error", e);
        }
        return roleValue;
    }


}
