package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName FrontFassRobotAddToDesktopCard_174Vega
 * @Author gaoyanguo3
 * @Description 大为添加到桌面
 * @Date 11:07 2025/8/12
 **/
public class FrontFassRobotAddToDesktopCard_174Vega extends SingletonScript {

    private static final int DEFAULT_DURATION_DAYS = 15;
    private static final boolean USE_DAY = true;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private MessageCenterService messageCenterService;


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotAddToDesktopCard_174Vega.run.binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result = new HashMap<>();
        result.put("success",false);
        Object pinObj = binding.getVariable("pin");
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        Long  screenItemId = (Long) binding.getVariable("screenItemId");
        if (Objects.isNull(pinObj) || Objects.isNull(screenRecordIdObj) ||Objects.isNull(screenItemId)) {
            logger.error("FrontFassRobotAddToDesktopCard_174Vega pin或者screenRecordId后者screenItemId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Object evaluateScoreObj = binding.getVariable("evaluateScore");
        Integer evaluateScore = null;
        if (Objects.nonNull(evaluateScoreObj)){
            evaluateScore = (Integer) evaluateScoreObj;
        }
        if (Objects.isNull(evaluateScore)){
            logger.error("FrontFassRobotAddToDesktopCard_174Vega evaluateScore评价等级为空");
            return result;
        }
        String pin = (String) pinObj;

        final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(pin, screenRecordIdObj.toString());
        final String str = jimRedisService.get(cacheKey);
        if (StringUtil.isBlank(str)) {
            return result;
        }
        final ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);

        String key = String.format("ai_chatbot_add_desktop_card:last_send_time:%s:%s", pin, screenItemId);
        try {
            boolean canSendCard = canSendCardByLastSendTime(key);
            boolean hasGoodConsult = evaluateScore>=4;
            // 3. 满足条件才展示卡片
            boolean showCard = canSendCard && hasGoodConsult;
            logger.info("FrontFassRobotAddToDesktopCard_174Vega.run showCard={}", showCard);
            if (!showCard){
                return result;
            }
            JSONObject jsonObject = buildAddDesktopCard(screenItemInfo);
            final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
            boolean send=  messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
            if (send){
                recordSendTime(key);
            }
            result.put("success",send);
        }catch (Throwable ex){
            logger.error("FrontFassRobotAddToDesktopCard_174Vega.run ex",ex);
        }
        return result;
    }


    private JSONObject buildAddDesktopCard(ScreenItemInfo screenItemInfo) {

        JSONObject resultAddChat = getJsonObject();

        JSONObject jsonObject= new JSONObject();
        jsonObject.put("msgType", ImMsgTypeEnum.TEXT.getCode());
        jsonObject.put("text", "");
        jsonObject.put("nativeId", "00010289");
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("isEvaluation", false);
        jsonObject.put("isfinish", true);
        jsonObject.put("streamChatId",UUID.randomUUID().toString());
        jsonObject.put("isError", false);
        jsonObject.put("screenChatSort", 1);
        jsonObject.put("attachment", Collections.singletonList(resultAddChat));
        return jsonObject;
    }

    @NotNull
    private static JSONObject getJsonObject() {
        JSONObject dataObj =new JSONObject();
        dataObj.put("text","添加【大为医生】到桌面，咨询更方便");
        JSONObject  buttonJson =new JSONObject();
        buttonJson.put("text","去添加");
        dataObj.put("button",buttonJson);
        JSONObject  openPageInfo =new JSONObject();
        openPageInfo.put("openPageName","大为医生");
        openPageInfo.put("openPageIcon","https://img12.360buyimg.com/img/jfs/t1/319726/23/24067/72040/689b06a7F8b0e816c/c90a9da6c15fe587.png");
        openPageInfo.put("openPageUrl","https://laputa.healthjd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&transparentenable=true&disableReuse=true&needLogin=true&screenItemId=174&biz=HY&page_sourceid=Zhuomian&hy_entry=Dawei_Zhuomian");
        dataObj.put("openPageInfo",openPageInfo);
        dataObj.put("shortUrl","https://3.cn/2n-EN4ed");

        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "00010289");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        resultAddChat.put("nativeId", "00010289");
        return resultAddChat;
    }

    /**
     * 判断是否可以发送卡片：缓存记录的上次发送时间与当前时间间隔是否超过配置天数
     */
    private boolean canSendCardByLastSendTime(String key) {
        String lastSendTimeStr = jimRedisService.get(key);
        if (Objects.isNull(lastSendTimeStr)){
            return true;
        }
        long now = System.currentTimeMillis();
        long lastSendTime = Long.parseLong(lastSendTimeStr);

        if (USE_DAY) {
            long intervalMillis = DEFAULT_DURATION_DAYS * 24L * 60 * 60 * 1000;
            return (now - lastSendTime) >= intervalMillis;
        } else {
            long intervalMillis = DEFAULT_DURATION_DAYS * 60L * 1000;
            return (now - lastSendTime) >= intervalMillis;
        }
    }

    /**
     * 记录本次发送时间（覆盖原时间戳）
     */
    private void recordSendTime(String key) {
        long now = System.currentTimeMillis();
        // 推荐设置一个较长的过期时间（如180天），避免key永久堆积
        jimRedisService.setEx(key, String.valueOf(now), 31, TimeUnit.DAYS);
    }
}
