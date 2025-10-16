package com.jd.newnethp.diag.front.center.script.screen.sse._169;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ScreenRecordSessionParam;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 对话机器人看病买药找医生脚本
 * @date 2025/03/31 15:52
 */
public class FrontFassRobotLookingForDoctor_169Vega extends SingletonScript {

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private RedisLock redisLock;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {

        JSONObject result = new JSONObject();
        logger.info("FrontFassRobotLookingForDoctor_169Vega -> run:{}", JSON.toJSONString(binding));
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        if (Objects.isNull(screenRecordIdObj)) {
            logger.error("FrontFassRobotLookingForDoctor_169Vega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 页面来源  开屏： openScreen   IM: im
        String sourcePage = (String) binding.getVariable("sourcePage");
        logger.info("FrontFassRobotLookingForDoctor_169Vega -> run sourcePage:{}", sourcePage);
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("FrontFassRobotLookingForDoctor_169Vega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String) pinObj;
        Long recordId = (Long) screenRecordIdObj;

        //加锁
        String lockKey = "front_fass_robot_looking_for_doctor_" + userPin;
        try {
            final boolean lock = redisLock.tryLock(lockKey, PfinderContext.getInstance().traceId(), 1, TimeUnit.MINUTES);
            if (!lock) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
            final String str = jimRedisService.get(cacheKey);
            if (StringUtil.isBlank(str)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            final ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);


            ScreenRecordSessionParam recordSessionParam = new ScreenRecordSessionParam();
            recordSessionParam.setScreenRecordId(Long.parseLong(recordId.toString()));
            recordSessionParam.setUserPin(userPin);
            recordSessionParam.setScreenItemId(screenItemInfo.getScreenItemId());
            recordSessionParam.setChatBotPin(screenItemInfo.getChatBotPin());
            recordSessionParam.setRobotSceneFlag(screenItemInfo.getRobotSceneFlag());
            screenToolService.startRecordSession(recordSessionParam);

            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            //2.发送欢迎语
            // 如果是开屏，则强制推送
            if (Objects.equals(sourcePage, "openScreen")) {
                sendGreetingMsg(recordId, screenItemInfo);
            }

        } catch (Throwable throwable) {
            logger.error("FrontFassRobotLookingForDoctor_169Vega -> run | throwable", throwable);
            result.put("isSuccess", Boolean.FALSE);
            return result;
        } finally {
            redisLock.unLock(lockKey, PfinderContext.getInstance().traceId());
        }

        return null;
    }

    private void sendGreetingMsg(Long recordId, ScreenItemInfo screenItemInfo) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", "您好，请详细描述您的病情、症状、患病时长或用药情况，以便我为您安排合适的医生。");
        jsonObject.put("screenRecordId", recordId);
        jsonObject.put("isEvaluation", false);
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("isError", false);
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }
}
