package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.AiChatMemoryServiceClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMemoryIdDTO;
import com.jdh.application.front.dto.memory.CreateMemoryIdParamDTO;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName RobotChatbotStartFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description 172流程开始节点
 * @Date 15:23 2025/6/16
 **/
public class RobotChatbotStartFlowNode_172Vega extends SingletonScript {


    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private AiChatMemoryServiceClientRpc aiChatMemoryServiceClientRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotStartFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            String userPin = listener.getScreenItemInfo().getPin();
            Long screenRecordId = listener.getScreenItemInfo().getScreenRecordId();
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            ChatbotBizCodeEnum bizCodeEnum = null;
            if (StringUtil.isNotEmpty(listener.getParam().getQuery().getCustomJsonData())) {
                // 解析customJsonBiz
                JSONObject customBizJsonObj = RobotMsgParseUtil.parseQueryCustomBizObj(listener.getParam());
                if (Objects.nonNull(customBizJsonObj)) {
                    listener.putVariable("customBiz", customBizJsonObj);
                }
                //拍照提问兼容
                if (Objects.isNull(customBizJsonObj)) {
                    JSONObject customJsonData = JsonUtil.parseObject(listener.getParam().getQuery().getCustomJsonData());
                    String bizCode = customJsonData.getString("bizCode");
                    if(StringUtil.isNotEmpty(bizCode) && ChatbotBizCodeEnum.PICTURE_QUESTION.getCode().equals(bizCode)) {
                        customBizJsonObj = new JSONObject();
                        customBizJsonObj.put("bizCode",bizCode);
                        customBizJsonObj.put("pictureAiType",customJsonData.get("pictureAiType"));
                        listener.putVariable("customBiz", customBizJsonObj);
                    }
                }
                bizCodeEnum = RobotMsgParseUtil.getBizCode(customBizJsonObj);
                if (Objects.nonNull(bizCodeEnum)) {
                    listener.putVariable("chatBotBizCodeEnum", bizCodeEnum);
                }
            }

            // 校验检测id信息
            ScreenRecordParam param = new ScreenRecordParam();
            param.setScreenRecordId(screenItemInfo.getScreenRecordId());
            param.setUserPin(screenItemInfo.getPin());
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
            if (screenRecord == null) {
                logger.error("RobotChatbotStartFlowNode_172Vega -> run | screenRecord is null screenRecordId={}", screenRecordId);
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            if (StringUtil.isNotBlank(bizCode)) {
                listener.putVariable("biz", bizCode);
            }

            final String extInfo = screenRecord.getExtInfo();
            if (StringUtil.isBlank(extInfo)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final JSONObject extIn = JSON.parseObject(extInfo);

            final String chatbotPin = extIn.getString("chatbotPin");
            if (Objects.isNull(chatbotPin)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String aiMemoryId = extIn.getString("aiMemoryId");
            //这里需要做一个兜底,防止切量的时候，memoryId为空，流程走不下去
            if (StringUtil.isBlank(aiMemoryId)) {
                aiMemoryId = handlerScreenRecordInfo(screenItemInfo, aiMemoryId, screenRecord, extInfo);
            }
            screenItemInfo.setChatBotPin(chatbotPin);


            //记录当前检测记录最后一条用户消息
            handlerCacheInfo(screenItemInfo, listener, bizCodeEnum);

            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            String sceneCode = null;
            String gatewayUrl = null;
            String appKey = null;
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
                gatewayUrl = sceneMap.get(sceneCode + "_gateway_url");
                appKey = sceneMap.get("appKey");
            }

            // scene code是必须的，因为意图识别等需要，每个流程都应该有自己的逻辑
            if (StringUtil.isBlank(sceneCode)) {
                logger.error("RobotChatbotStartFlowNode_172Vega.run sceneCode为空");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (StringUtil.isBlank(gatewayUrl)) {
                gatewayUrl = propertyUtil.getJdh_model_gateway_url();
            }
            // 将调用算法的上下文设置到modelParameterContext
            Map<String, Object> environmentContextKey = new HashMap<>();
            // 算法相关
            environmentContextKey.put("sceneCode", sceneCode);
            environmentContextKey.put("gatewayUrl", gatewayUrl+"/biz/router");
            environmentContextKey.put("app_key", appKey);
            environmentContextKey.put("toolType", "sh_product_info");
            environmentContextKey.put("model", RobotConstants.DEFAULT_MODEL);
            environmentContextKey.put("streamChatId", listener.getStreamChatId());
            environmentContextKey.put("pin", listener.getScreenItemInfo().getPin());
            // 会话上下文相关
            environmentContextKey.put("businessScene", RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
            environmentContextKey.put("sessionMemoryId", aiMemoryId);
            environmentContextKey.put("sessionMemoryRounds", 20);
            environmentContextKey.put("withExtraMessage", false);


            environmentContextKey.put("guessSessionMemoryRounds", 8);
            environmentContextKey.put("extractWordsSessionMemoryRounds", 8);
            environmentContextKey.put("intentSessionMemoryRounds", 8);

            // 山河相关
            environmentContextKey.put("shanHeAppToken", "E05CBC9EAE98F537B1940C08B6117C96");
            environmentContextKey.put("shanHeEnv", propertyUtil.getShanHeApiEnv());
            environmentContextKey.put("shanHeApiUrl",propertyUtil.getShanHeApiDomain());
            environmentContextKey.put("shanHeSpaceId", 5L);
            processContext.putEnvironmentMap(environmentContextKey);

        } catch (Throwable ex) {
            result.put("isFinish", true);
            logger.error("RobotChatbotStartFlowNode_172Vega.run ex", ex);
        }
        return result;
    }

    private void handlerCacheInfo(ScreenItemInfo screenItemInfo, StreamEventSourceListener listener,ChatbotBizCodeEnum bizCodeEnum) {
        String turnNumKeyGlobal = RobotRedisKeyUtil.getRobotRecordTurnNumGlobal(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        Long turnNumKeyGlobalInc = jimRedisService.inc(turnNumKeyGlobal);
        logger.info("RobotChatbotStartFlowNode_172Vega->run,turnNumKeyGlobalInc={}", turnNumKeyGlobalInc);

        String screenRecordLastUserMsgKey = RobotRedisKeyUtil.getScreenRecordLastUserMsgKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin());
        String content = null;
        String msgContent = listener.getParam().getQuery().getContent();
        String type = listener.getParam().getQuery().getType();
        if (StringUtil.isNotEmpty(msgContent) && "text".equals(type)){
            content = msgContent;
        }else if (StringUtil.isNotEmpty(msgContent) && "template2".equals(type)){
            final JSONObject jsonObject = JSON.parseObject(msgContent);
            content = jsonObject.getString("text");
        }
        if (StringUtil.isNotBlank(content)) {
            logger.info("RobotChatbotStartFlowNode_172Vega.run | screenRecordLastUserMsgKey:{}", screenRecordLastUserMsgKey);
            jimRedisService.setEx(screenRecordLastUserMsgKey, content, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
            String lastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
            jimRedisService.setEx(lastChiefComplaintKey, content, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
        }


        String sseUserQueryParamKey = RobotRedisKeyUtil.getSseUserQueryParamKey(listener.getStreamChatId());
        jimRedisService.setEx(sseUserQueryParamKey,JsonUtil.toJSONString(listener.getParam().getQuery()),2,TimeUnit.MINUTES);

        if (bizCodeEnum == null || !Arrays.asList("sendGift", "openBlindBox", "giftSelect", "personalNutritionPlan").contains(bizCodeEnum.getCode())) {
            String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNum(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
            Long inc = jimRedisService.inc(turnNumKey);
            logger.info("RobotChatbotStartFlowNode_172Vega->run,inc={}", inc);
        }


    }

    @NotNull
    private String handlerScreenRecordInfo(ScreenItemInfo screenItemInfo, String aiMemoryId, ScreenRecordDTO screenRecord, String extInfo) {
        CreateMemoryIdParamDTO params = new CreateMemoryIdParamDTO();
        params.setTenantId("JD8888");
        params.setBusinessScene(RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
        params.setPin(screenItemInfo.getPin());
        ChatMemoryIdDTO chatMemoryIdDTO = aiChatMemoryServiceClientRpc.createMemoryId(params);
        if (Objects.nonNull(chatMemoryIdDTO)) {
            aiMemoryId = chatMemoryIdDTO.getMemoryId();
        }
        if (StringUtil.isBlank(aiMemoryId)) {
            logger.error("RobotChatbotStartFlowNode_172Vega -> run memoryId为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenRecordParam updateParam = new ScreenRecordParam();
        updateParam.setScreenRecordId(screenRecord.getScreenRecordId());
        updateParam.setScreenItemId(screenRecord.getScreenItemId());
        updateParam.setUserPin(screenRecord.getUserPin());

        String recordExtInfo = screenRecord.getExtInfo();
        if (StringUtil.isNotBlank(recordExtInfo)) {
            JSONObject jsonObject2 = JsonUtil.parseObject(extInfo);
            jsonObject2.put("aiMemoryId", aiMemoryId);
            updateParam.setExtInfo(JsonUtil.toJSONString(jsonObject2));
            screenToolExportRpc.saveScreenRecord(updateParam);
        }
        return aiMemoryId;
    }
}
