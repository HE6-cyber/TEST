package com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateSessionStrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Map;

/**
 * @author lijinzhao6
 * @description: 创建算法团队会话
 * @date 2024/5/22 15:52
 */
@Slf4j
@Component("qiWeiCreateSessionStrategy")
public class QiWeiCreateSessionStrategy implements RobotCreateSessionStrategy {



    @Autowired
    private FassExecuteService fassExecuteService;

    private static String CREATE_JDH_CHAT_FASS = "createJDHChatFass";

    @Override
    public JSONObject create(ScreenItemInfo screenItemInfo) {
        return createSid2(screenItemInfo);
    }


    private JSONObject createSid2(ScreenItemInfo screenItemInfo) {
        JSONObject map = new JSONObject();
        String sid = screenItemInfo.getSid();
        map.put("sid", sid);
        map.put("sidCreateTime", System.currentTimeMillis());
        Map chatCodeMap = createAiChatCode(screenItemInfo, sid, false);
        log.info("QiWeiCreateSessionStrategy -> createSid2 | chatCodeMap:{}", JSON.toJSONString(chatCodeMap));
        if (MapUtils.isNotEmpty(chatCodeMap) && chatCodeMap.containsKey("chatCode")) {
            map.put("chatCode", chatCodeMap.get("chatCode"));
        } else {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        screenItemInfo.setChatBotPin(screenItemInfo.getChatBotPin());
        screenItemInfo.getExtInfo().put("isNewChat", false);
        return map;

    }


    private Map createAiChatCode(ScreenItemInfo screenItemInfo, String sid, boolean isNewTopic) {
        Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get(CREATE_JDH_CHAT_FASS);
        if (MapUtils.isNotEmpty(objectMap)) {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", screenItemInfo);
            faasParam.put("userPin", screenItemInfo.getPin());
            faasParam.put("sid", sid);
            faasParam.put("isNewTopic", isNewTopic);
            return fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
        }
        return null;
    }


}
