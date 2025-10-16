package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenChatManageService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemSessionCacheDto;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class RobotGreetingMsgVega extends SingletonScript {
    @Autowired
    private ScreenChatManageService screenChatManageService;
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotGreetingMsgVega-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            map.put("chatStatus", "finish");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("RobotGreetingMsgVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            if (binding.hasVariable("current")) {
                JSONObject current = (JSONObject) binding.getVariable("current");
                String sessionCacheKey = ScreenItemInfo.getScreenItemSessionCacheKey(screenItemInfo.getPin(), screenItemInfo.getSid());
                String sessionCache = jimRedisService.get(sessionCacheKey);
                ScreenItemSessionCacheDto sessionCacheDto = new ScreenItemSessionCacheDto();
                if (StringUtil.isNotEmpty(sessionCache)) {
                    sessionCacheDto = JsonUtil.parseObject(sessionCache, ScreenItemSessionCacheDto.class);
                }
                if (Objects.isNull(sessionCacheDto.getGreetingFlag()) || !sessionCacheDto.getGreetingFlag()) {
                    sessionCacheDto.setGreetingFlag(true);
                    long expireSeconds = screenItemInfo.getSessionStrategyDurationSecond();
                    jimRedisService.setEx(sessionCacheKey, JsonUtil.toJSONString(sessionCacheDto), expireSeconds, TimeUnit.SECONDS);
                    JSONObject greetingMsg = current.getJSONObject("greetingMsg");
                    if (Objects.nonNull(greetingMsg) && greetingMsg.containsKey(screenItemInfo.getChatBotPin())) {
                        List<Map> msgList = new ArrayList<>();
                        Map<String, Object> resultAddChat = new HashMap();
                        resultAddChat.put("msgType", "text");
                        resultAddChat.put("text", greetingMsg.get(screenItemInfo.getChatBotPin()));
                        resultAddChat.put("streamChatId", UuidUtils.getUUID());
                        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
                        resultAddChat.put("isEvaluation", true);
                        msgList.add(resultAddChat);
                        Map msg = buildRealTimeMsg(greetingMsg.getString(screenItemInfo.getChatBotPin()));
                        double score = System.currentTimeMillis();
                        String realTimeMsgkey = ChatStreamResponseTool.getRealTimeMsgkey(screenItemInfo.getPin(), "screen", screenItemInfo.getScreenRecordId().toString(), resultAddChat.get("streamChatId").toString());
                        logger.info("RobotGreetingMsgVega-->buildRoleGreetings msg={}", JsonUtil.toJSONString(msg));
                        screenChatManageService.cacheRealTimeMsg(realTimeMsgkey, score, JsonUtil.toJSONString(msg));
                        map.put("resultAddChatList", msgList);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("RobotGreetingMsgVega#run error", e);
//            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_Robot4ChatVega_ERROR, String.format("RobotGreetingMsgVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private Map buildRealTimeMsg(String content) {
        Map bodyMap = new HashMap();
        bodyMap.put("text", content);
        bodyMap.put("isfinish", true);
        boolean equals = "网络异常，请稍后重试...".equals(content);
        bodyMap.put("isError", equals);
        return bodyMap;
    }
}
