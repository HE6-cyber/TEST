package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.regex.Pattern;

/**
 * @ClassName RobotChatbotIntentAgentRouterFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description 172 agent-默认的文本生成模型节点
 * @Date 23:57 2025/7/15
 **/
public class RobotChatbotGeneralStreamTextGenerationFlowNode_172Vega extends SingletonScript {

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private VegaService vegaService;

    private static final Map<String, List<String>> intentActionCodeMap = new HashMap<>();

    static {
        intentActionCodeMap.put("symptom_consult", Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("health_edu", Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量", Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-剂量频次", Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-疗程", Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-给药时机", Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-给药方法", Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-儿童用药", Arrays.asList("biz_healthyRecordCard"));
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotGeneralStreamTextGenerationFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            // 环境信息上下文
            Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            // 意图识别结果
            Map contextCompResult = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            // 山河模型的变量信息
            Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);

            // 选择的档案信息π
            Map<String, Object> patientInfoMap = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);

            if (MapUtil.isEmpty(contextCompResult)) {
                contextCompResult = new HashMap<>();
            }
            String intent = (String) contextCompResult.get("intent");
            String subcommand = (String) contextCompResult.get("subcommand");
            if (StringUtil.isBlank(subcommand)) {
                subcommand = "其他";
            }
            String intentSubcommand = intent + "_" + subcommand;
            List<String> actionCodes = new ArrayList<>();
            if (intentActionCodeMap.containsKey(intentSubcommand)) {
                actionCodes.addAll(intentActionCodeMap.get(intentSubcommand));
            }
            if (CollectionUtils.isEmpty(actionCodes)) {
                actionCodes.addAll(intentActionCodeMap.getOrDefault(intent, new ArrayList<>()));
            }
            //意图判断固定回复
            String fixReplyText = intentFixReply(intentSubcommand, listener);
            if(StringUtil.isNotEmpty(fixReplyText)){
                listener.onLLmEvaluateTextEvent(fixReplyText,false);
                listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.hideMessageTool,true);
                result.put("isFinish", true);
                return result;
            }

            logger.info("RobotChatbotGeneralStreamTextGenerationFlowNode_172Vega.run actionCodes={}", JsonUtil.toJSONString(actionCodes));
            for (String actionCode : actionCodes) {
                try {
                    List<JSONObject> jsonObjectList = handlerActionCodeAttachmentBusiness(actionCode,listener,processContext,patientInfoMap);
                } catch (Throwable e) {
                    logger.error("RobotChatbotGeneralStreamTextGenerationFlowNode_172Vega.run error", e);
                }
            }

            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setBizCode(subcommand);
            if (MapUtil.isEmpty(shanHeVariable)){
                shanHeVariable =new HashMap<>();
            }
            if (!shanHeVariable.containsKey("Health_Record")){
                shanHeVariable.put("Health_Record",patientInfoMap);
            }
            chatModelParam.setUserInputs(shanHeVariable);
            Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
            Boolean success = (Boolean) llmResult.getOrDefault("success", false);
            if (success) {
                String textResponse = (String) llmResult.get("textResponse");
                processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, textResponse);
            }

        } catch (Throwable e) {
            logger.error("RobotChatbotGeneralStreamTextGenerationFlowNode_172Vega.run  ex", e);
            result.put("success", false);
        }
        return result;
    }

    /**
     * 客服服务意图下关键字判断，回复固定文案
     * @param intentSubcommand
     * @param listener
     * @return
     */
    private String intentFixReply(String intentSubcommand,StreamEventSourceListener listener){
        if ("service_consult_客服服务".equals(intentSubcommand)) {
            if (Pattern.compile("正品|真品|保真").matcher(listener.getParam().getQuery().getContent()).find()) {
                return "京东所售商品都是经过严格把关，由正规渠道采购，均是全新（夺宝岛商品除外）正品行货，商品出库时也会按照要求发货，我们对产品的品质非常重视，还请您放心哦。";
            }
        }
        return null;
    }


    private List<JSONObject> handlerActionCodeAttachmentBusiness(String actionCode,StreamEventSourceListener listener, ChatbotFlowProcessContext processContext, Map<String, Object> patientInfoMap) {
        List<JSONObject> resList = new ArrayList<>();
        if (Objects.equals(actionCode, "biz_healthyRecordCard")){
            List<String> actionCodeList =new ArrayList<>();
            actionCodeList.add("biz_healthyRecordLoadingCard");
            actionCodeList.add("biz_healthyRecordCard");
            if (MapUtil.isEmpty(patientInfoMap)){
                return new ArrayList<>();
            }
            Map<String,Object>  fassMap = new HashMap<>();
            fassMap.put("selectPatientInfoMap",patientInfoMap);
            fassMap.put("actionCodeList",actionCodeList);
            fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
            Object object =vegaService.executeScript("BuildPatientHealthyRecordCardAttachment",fassMap);
            if (Objects.nonNull(object)){
                Map<String,Object>  resMap = (Map<String, Object>) object;
                resList = (List<JSONObject>) resMap.getOrDefault("attachmentList",new ArrayList<>());
            }
        }
        return resList;
    }




}
