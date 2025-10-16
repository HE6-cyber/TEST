package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author gaoyanguo3
 * @description: 心情树洞主动退出逻辑
 * @date 2024/09/19 09:48
 */
public class FrontFassRobotMoodTreeHoldQuitVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ScreenItemInfoCacheService screenItemInfoCacheService;

    @Autowired
    private MessageCenterService messageCenterService;


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotMoodTreeHoldQuitVega execute start param={}",JSON.toJSONString(binding));
        // 监测ID
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        // 用户pin
        Object pinObj = binding.getVariable("pin");
        // screenItemId
        Object screenItemIdObj = binding.getVariable("screenItemId");
        if (Objects.isNull(screenRecordIdObj)){
            logger.error("FrontFassRobotMoodTreeHoldQuitVega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (Objects.isNull(screenItemIdObj)){
            logger.error("FrontFassRobotMoodTreeHoldQuitVega screenItemId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (Objects.isNull(pinObj)){
            logger.error("FrontFassRobotMoodTreeHoldQuitVega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject result = new JSONObject();
        result.put("isSuccess",true);
        try {
            String userPin = (String) pinObj;
            Long recordId = (Long) screenRecordIdObj;

            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
            final String str = jimRedisService.get(cacheKey);
            ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);
            // 发送退出消息
            sendMoodTreeHoldQuitMsg(recordId,screenItemInfo);
            // 清除缓存中的robotSceneFlag
            String robotSceneFlag = screenItemInfo.getRobotSceneFlag();
            if (Objects.equals(robotSceneFlag,ChatbotBizCodeEnum.MOOD_TREE_HOLE.getCode())){
                screenItemInfoCacheService.updateScreenItemInfoCache(screenItemInfo, ChatbotBizCodeEnum.JDH_CHATBOT.getCode(),"FrontFassRobotMoodTreeHoldQuitVega");
            }
            logger.info("FrontFassRobotMoodTreeHoldQuitVega execute success");
        }catch (Throwable ex){
            logger.error("FrontFassRobotMoodTreeHoldQuitVega quit err",ex);
            result.put("isSuccess",false);
            return result;
        }
        return result;
    }


    private void sendMoodTreeHoldQuitMsg(Long recordId, ScreenItemInfo screenItemInfo) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", "很开心能跟你聊天，希望对你有帮助。我们就先退出树洞咯~");
        jsonObject.put("screenRecordId", recordId);
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("isError", false);
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }


}

