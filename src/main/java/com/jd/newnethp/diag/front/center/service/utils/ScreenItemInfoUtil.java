package com.jd.newnethp.diag.front.center.service.utils;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;

import java.util.*;

@Slf4j
public class ScreenItemInfoUtil {

    public static List<JSONObject> getChatList(ScreenItemInfo itemInfo) {
        List<JSONObject> jsonObjects = new ArrayList<>();
        Map<String, Object> objectMap = itemInfo.getScreenDetailsExt().get("chatConfig");
        if (MapUtils.isNotEmpty(objectMap)) {
            Collection<Object> values = objectMap.values();
            if (CollectionUtil.isNotEmpty(values)) {
                for (Object obj : values) {
                    if (Objects.isNull(obj)) {
                        continue;
                    }
                    List<JSONObject> jsonObjects1 = (List<JSONObject>) obj;
                    if (CollectionUtil.isNotEmpty(jsonObjects1)) {
                        jsonObjects.addAll(jsonObjects1);
                    }
                }
            }
        }
        return jsonObjects;
    }

    /**
     * 获取执行顺序，如果所有的都已完成，则返回最后一个的index
     *
     * @param itemInfo
     * @return
     */
    public static Integer getScreenChatSort(ScreenItemInfo itemInfo) {
        int result = 0;
        List<JSONObject> chatConfig = getChatList(itemInfo);
        //找到第一个不是finish状态的位置
        if (CollectionUtil.isNotEmpty(chatConfig)) {
            for (int i = 0; i < chatConfig.size(); i++) {
                if ("finish".equals(chatConfig.get(i).getString("chatStatus"))) {
                    result++;
                }
            }
            if (result > chatConfig.size()) {
                result = chatConfig.size();
            }
        }
        return result;
    }

    /**
     * 获取当前执行的脚本
     * @param itemInfo
     * @return
     */
    public static String getScreenChatSortMsgBackVega(ScreenItemInfo itemInfo){
        List<JSONObject> chatConfig = getChatList(itemInfo);
        if (CollectionUtil.isEmpty(chatConfig)) {
            log.error("ScreenItemInfoUtil.getScreenChatSortMsgBackVega chatConfig为空");
            return null;
        }
        String lastMsgBackSource = null;
        for (JSONObject chat : chatConfig) {
            lastMsgBackSource = chat.getString("msgBackSource");
            if (!"finish".equals(chat.getString("chatStatus")) && StringUtil.isNotBlank(lastMsgBackSource)) {
                return lastMsgBackSource;
            }
        }
        return lastMsgBackSource;
    }

    public static JSONObject getChatByChatSort(ScreenItemInfo info) {
        final Integer screenChatSort = getScreenChatSort(info);
        List<JSONObject> jsonObjects = getChatList(info);
        return jsonObjects.stream().filter(o -> screenChatSort.equals(o.getInteger("screenChatSort"))).findFirst().orElse(null);
    }
}
