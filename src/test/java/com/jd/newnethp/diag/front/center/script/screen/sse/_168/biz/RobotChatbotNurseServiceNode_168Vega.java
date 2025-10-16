package com.jd.newnethp.diag.front.center.script.screen.sse._168.biz;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.*;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 护士上门逻辑
 * @date 2025/9/11 16:19
 */
public class RobotChatbotNurseServiceNode_168Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    @Qualifier("jimRedisAiRobotService")
    private JimRedisService jimRedisAiRobotService;
    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;
    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private ChatbotModelParameterBuild2Utils chatbotModelParameterBuild2Utils;
    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotNurseServiceNode_168Vega -> run enter");
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        try {

            ChatbotStreamEventSourceListener listener;
            if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
                listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
            } else {
                listener = null;
            }

            String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(listener.getScreenItemInfo().getScreenRecordId().toString(), listener.getScreenItemInfo().getPin());
            String lastSkuId = jimRedisService.get(skuRedisKey);

            if (StringUtil.isEmpty(lastSkuId)) {
                return resultMap;
            }

            String bizCode = HttpUtil.getParamFromUrl(listener.getScreenItemInfo().getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            if (!Objects.equals(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode(), bizCode)) {
                return resultMap;
            }
            String content = listener.getParam().getQuery().getContent();

            SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(lastSkuId);
            if (Objects.isNull(skuInfoDTO)) {
                return resultMap;
            }

            final String redisKey1 = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(listener.getScreenItemInfo().getScreenItemId(), skuInfoDTO.getCid().toString(), content);
            final String cacheStr = jimRedisAiRobotService.get(redisKey1);
            logger.info("RobotChatbotNurseServiceNode_168Vega -> run | cacheStr:{}", cacheStr);
            if (StringUtil.isBlank(cacheStr)) {
                return resultMap;
            }

            final JSONObject configContent = JSON.parseObject(cacheStr, JSONObject.class);

            final String serviceSkuIds = configContent.getString("serviceSkuIds");
            if (StringUtil.isBlank(serviceSkuIds)) {
                return resultMap;
            }
            final String replace = serviceSkuIds.replace("，", ",");
            final List<String> skuIds = Arrays.stream(replace.split(",")).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(skuIds)) {
                return resultMap;
            }

//            String subcommand = null;
//            CompletableFuture<Map<String, Object>> intentRecognition = null;
//
//            JSONObject customJsonData = JsonUtil.parseObject(listener.getParam().getQuery().getCustomJsonData());
//            JSONObject customBiz = customJsonData.getJSONObject("customBiz");
//
//            if (customBiz != null && customBiz.containsKey("subcommand")) {
//                subcommand = customBiz.getString("subcommand");
//            } else {
//                //调用意图识别
////                intentRecognition = algorithmicAtomicInterfaceComponent.intentRecognition(chatbotModelParameterBuild2Utils.buildModelParameterByListener(listener), propertyUtil.getJdh_model_gateway_url() + "/biz/router");
//            }

            //发送护士服务卡片
            streamChatThreadPoolTaskExecutor.submit(() -> {
                Map<String, Object> param = new HashMap<>();
                param.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
                param.put("skuIdList", skuIds);
                final Object attachment = vegaService.executeScript("BuildNurseServiceCardAttachment", param);
                if (Objects.nonNull(attachment)) {
                    listener.onAttachmentEvent(Collections.singletonList(attachment));
                }
            });

            //流式回复
            Map<String, Object> userInput = new HashMap<>();
            userInput.put("Product_name", skuInfoDTO.getSkuName());
            final SkuInfoDTO skuInfoDTO1 = productQueryRpc.querySkuInfo(skuIds.get(0));
            if (Objects.nonNull(skuInfoDTO1)) {
                userInput.put("Service_name", skuInfoDTO1.getSkuName());
            }
            final Map<String, Object> invoked = invokeHowSelectStreamModel(listener, "chatbot.xiaowei.nurse.service", "chatbot.xiaowei.nurse.service", resultMap, userInput);
            final String textResponse = (String) invoked.get(RobotConstants.STREAM_MODEL_TEXT_RESULT);

//            List<String> history = Arrays.asList("user:" + content, "assistant:" + textResponse);
//            final String traceAsk = getTraceAsk(listener, lastSkuId, history);

            //构造猜你想问卡片
//            listener.onAttachmentEvent(Collections.singletonList(buildGuessTraceAsk(traceAsk)));

            resultMap.put("isFinish", true);

        } catch (Exception e) {
            logger.error("RobotChatbotNurseServiceNode_168Vega -> run | error", e);
            return resultMap;
        }

        return resultMap;
    }

    @NotNull
    private String getTraceAsk(StreamEventSourceListener listener, String skuId, Object history) {
        logger.info("RobotChatbotHowSelectNode_168BizVega -> getTraceAsk | skuId:{}", skuId);
        final Map<String, Object> environmentInfo = getEnvironmentInfo(listener);
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
        chatModelParam.setRouterCode("chatbot.xiaowei.nurse.service");
        chatModelParam.setBizCode("chatbot.xiaowei.nurse.service.guessAsk");

        final SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);

        Map<String, Object> userInputs = new HashMap<>();
        userInputs.put("skuInfo", skuInfoDTO.getSkuName());
        userInputs.put("history", history);
        chatModelParam.setUserInputs(userInputs);
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        String llmContent = (String) llmResult.get("llmContent");
        if (StringUtil.isNotBlank(llmContent)) {
            llmContent = llmContent.replace("```json", "").replace("```", "");
        }
        logger.info("RobotChatbotHowSelectNode_168BizVega -> getTraceAsk | skuId:{},llmContent:{}", skuId, llmContent);
        return llmContent;
    }

    private JSONObject buildGuessTraceAsk(String asks) {
        if (StringUtil.isBlank(asks)) {
            return null;
        }
        List<String> quesList = JsonUtil.parseArray(asks, String.class);
        if (CollectionUtil.isEmpty(quesList)) {
            return null;
        }
        List<Map<String, Object>> traceQues = new ArrayList<>();
        for (String ques : quesList) {
            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", ques);
            quesObj.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/314318/36/17722/683/6878ca95Fc4087ad0/9511b7941cce22e4.png");
            traceQues.add(quesObj);
        }
        JSONObject dataObj = new JSONObject();
        dataObj.put("title", "您还可以这样问");
        dataObj.put("list", traceQues);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "guessTrackAsk");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }


    private Map<String, Object> invokeHowSelectStreamModel(StreamEventSourceListener listener, String routerCode, String bizCode, Map<String, Object> resultMap, Map<String, Object> userInput) {
        final Map<String, Object> environmentInfo = getEnvironmentInfo(listener);
        Map<String, Object> res = new HashMap<>();

        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
        chatModelParam.setRouterCode(routerCode);
        chatModelParam.setBizCode(bizCode);
        chatModelParam.setUserInputs(userInput);
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
        if (StringUtil.isNotBlank((String) llmResult.get("textResponse"))) {
            res.put(RobotConstants.STREAM_MODEL_TEXT_RESULT, llmResult.get("textResponse"));
        }
        boolean success = (boolean) llmResult.getOrDefault("success", true);
        resultMap.put("success", success);
        if (!success) {
            resultMap.put("isFinish", true);
        }
        return res;
    }

    @NotNull
    private Map<String, Object> getEnvironmentInfo(StreamEventSourceListener listener) {
        Map<String, Object> environmentInfo = new HashMap<>();
        environmentInfo.put("shanHeApiUrl", propertyUtil.getShanHeApiDomain());
        environmentInfo.put("shanHeEnv", propertyUtil.getShanHeApiEnv());
        environmentInfo.put("shanHeAppToken", "E05CBC9EAE98F537B1940C08B6117C96");
        environmentInfo.put("shanHeSpaceId", 15L);
        environmentInfo.put("pin", listener.getScreenItemInfo().getPin());
        environmentInfo.put("streamChatId", listener.getStreamChatId());
        return environmentInfo;
    }


}
