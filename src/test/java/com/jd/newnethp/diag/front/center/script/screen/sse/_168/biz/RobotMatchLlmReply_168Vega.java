package com.jd.newnethp.diag.front.center.script.screen.sse._168.biz;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.b2c.export.dto.address.AddressInfoDTO;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @author lijinzhao6
 * @description: 168模型文本回复
 * @date 2025/8/26 17:50
 */
public class RobotMatchLlmReply_168Vega extends SingletonScript {

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;


    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private AddressInfoExportRpc addressInfoExportRpc;

    @Autowired
    private ProductQueryRpc productQueryRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotMatchLlmReply_168Vega -> run | enter");
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);

        ChatbotStreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
        }

        String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(listener.getScreenItemInfo().getScreenRecordId().toString(), listener.getScreenItemInfo().getPin());
        String lastSkuId = jimRedisService.get(skuRedisKey);


        JSONObject customJsonData = JsonUtil.parseObject(listener.getParam().getQuery().getCustomJsonData());
        final JSONObject customBiz = customJsonData.getJSONObject("customBiz");

        if (Objects.isNull(customBiz)) {
            return resultMap;
        }

        if (!customBiz.containsKey("bizCode")) {
            return resultMap;
        }

        final String bizCode = customBiz.getString("bizCode");

        final String shanheBizCode = customBiz.getString("shanheBizCode");
        final String routerCode = customBiz.getString("routerCode");
        final JSONObject userInput = customBiz.getJSONObject("userInput");

        Map<String, Object> stringObjectMap = invokeHowSelectStreamModel(listener, routerCode, shanheBizCode, resultMap, userInput);

        if(Objects.equals(shanheBizCode, "chatbot.xiaowei.bloodSugar.analyze")){
            Map<String, Object> checkParam = Maps.newHashMap();
            Map<String, Object> chatKeyWords = new HashMap<>();
            chatKeyWords.put("department", "内分泌科");
            String address = this.queryUserDefaultAddress(listener.getParam().getUserPin());
            if(StringUtil.isNotEmpty(address)){
                chatKeyWords.put("guahaoSummaryQuery", address + "内分泌科");
            }
            checkParam.put("chatKeyWords", chatKeyWords);
            checkParam.put("screenItemInfo", listener.getScreenItemInfo());
            checkParam.put("streamChatId", listener.getStreamChatId());
            checkParam.put("clickEvent", "withDiseaseDesc");
            final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildRecommendDoctorAttachment"));
            List<JSONObject> jsonObjectList = new ArrayList<>();
            if (Objects.nonNull(resMap)) {
                JSONObject res = (JSONObject) resMap;
                jsonObjectList.add(res.getJSONObject("attachment"));
            }

            List<String> history = Arrays.asList("user:智能解读血糖数据。", "assistant:" + stringObjectMap.get("streamModelTextResult"));
            final String traceAsk = getTraceAsk(listener, lastSkuId, history);
            if(StringUtil.isNotBlank(traceAsk)){
                jsonObjectList.add(buildGuessTraceAsk(traceAsk));

            }
            if (!jsonObjectList.isEmpty()) {
                listener.onAttachmentEvent(jsonObjectList);
            }
        }

        resultMap.put("isFinish", true);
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

    private String queryUserDefaultAddress(String userPin) {
        logger.info("Robot4BuildConvenientServiceCardVega -> queryUserDefaultAddress userPin={}", userPin);
        List<AddressInfoDTO> addressInfoDTOS = addressInfoExportRpc.queryAddressList(userPin);
        logger.info("Robot4BuildConvenientServiceCardVega -> queryUserDefaultAddress addressInfoDTOS={}", JSON.toJSONString(addressInfoDTOS));
        List<String> areaList = Arrays.asList("北京", "上海", "重庆", "天津");
        for (AddressInfoDTO addressInfoDTO : addressInfoDTOS) {
            if (addressInfoDTO.isAddressDefault()) {
                String cityName = addressInfoDTO.getCityName();
                String provinceName = addressInfoDTO.getProvinceName();
                if (areaList.contains(provinceName)) {
                    return provinceName;
                }
                return cityName;
            }
        }
        return "";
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

}
