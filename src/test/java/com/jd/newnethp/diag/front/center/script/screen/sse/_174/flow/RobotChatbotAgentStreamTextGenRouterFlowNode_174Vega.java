package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotAgentStreamTextGenRouterFlowNode_174Vega
 * @Author gaoyanguo3
 * @Description 174 agent-流式文本生成节点
 * 产品的逻辑是： 如果是意图或者拍照提问进入详细问诊,如果模型没有返回选项和剩余轮次，依然按照进入详细问诊的逻辑处理
 *
 * @Date 23:57 2025/7/15
 **/
public class RobotChatbotAgentStreamTextGenRouterFlowNode_174Vega extends SingletonScript {


    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    @Autowired
    private JimRedisService jimRedisService;


    @Autowired
    private VegaService vegaService;
    /**
     * 试金石
     */
    @Autowired
    private GrayscaleService grayscaleService;


    private static final Map<String,String> logic_flow_map = new HashMap<>();
    static {
        logic_flow_map.put("detailed_summary_flow_node", "detailInquirySummaryAgentNode");
        logic_flow_map.put("detailed_enter_flow_node", "detailed_enter_flow_node");
        logic_flow_map.put("other_agent_router_node", "other_agent_flow_node");
    }


    /**
     * 可以进入详细问诊的意图
     */
    private static final Map<String,String>  enter_detailed_qa_intent_config =new HashMap<>();

    static {
        enter_detailed_qa_intent_config.put("symptom_consult_问诊咨询-症状", "信息收集-问诊咨询-症状");
        enter_detailed_qa_intent_config.put("symptom_consult_问诊咨询-疾病", "信息收集-问诊咨询-疾病");
        enter_detailed_qa_intent_config.put("symptom_consult_问诊咨询-效果不佳", "");
        enter_detailed_qa_intent_config.put("symptom_consult_问诊咨询-其他", "");
        enter_detailed_qa_intent_config.put("shop_assistant_导购-药品", "");
        enter_detailed_qa_intent_config.put("shop_assistant_导购-商品对比", "");
        enter_detailed_qa_intent_config.put("report_parse_报告解读", "");
        enter_detailed_qa_intent_config.put("manual_service_真人卡片-医生", "");
        enter_detailed_qa_intent_config.put("diagnosis_assistant_导诊", "");
    }

    /**
     * 拍照提问映射
     */
    private static final Map<String, String> PICTURE_BIZ_CODE_MAP = new HashMap<>();
    static {
        // 检验检查
        PICTURE_BIZ_CODE_MAP.put("reportExplain", "picture_examination");
        // 处方
        PICTURE_BIZ_CODE_MAP.put("recordsExplain", "picture_prescription");
        // 舌苔
        PICTURE_BIZ_CODE_MAP.put("tongueDiagnosis", "picture_tongue");
        // 药盒
        PICTURE_BIZ_CODE_MAP.put("medicineExplain", "picture_drug");
        // 皮肤分析
        PICTURE_BIZ_CODE_MAP.put("photographSkin", "picture_skin");
        // 通用o
        PICTURE_BIZ_CODE_MAP.put("takePhoto", "picture_general");
    }

    /**
     * 合理用药意图增加试金石控制是否进入详细问诊，在试金石内，走详细问诊逻辑，不在试金石内走普通模型流程
     */
    private static final String rational_use_of_drugs_intent_prefix="product_info_consult_合理用药";
    private static final Map<String,String>  rational_use_of_drugs_mapping = new HashMap<>();
    static {
        rational_use_of_drugs_mapping.put("inABTest","");
        rational_use_of_drugs_mapping.put("not_inABTest","");
    }



    private static final Map<String,String>  intent_prefix_bizCode_mapping =new HashMap<>();
    static {
        intent_prefix_bizCode_mapping.put("product_info_consult_合理用药","合理用药");
        intent_prefix_bizCode_mapping.put("symptom_consult_问诊咨询","问诊咨询");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotAgentStreamTextGenRouterFlowNode_174Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            // 环境信息上下文
            Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            // 拿到上下文中的意图
            Map intentMap = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            if (MapUtil.isEmpty(intentMap)){
                intentMap = new HashMap();
            }
            String userPin = listener.getScreenItemInfo().getPin();
            JSONObject bizCodeObj = listener.getVariable("customBiz", JSONObject.class);
            String bizCodeVal = null;
            String pictureAiType = null;
            if (Objects.nonNull(bizCodeObj)){
                bizCodeVal = bizCodeObj.getString("bizCode");
                pictureAiType = bizCodeObj.getString("pictureAiType");
            }
            processContext.putCompResult(RobotConstants.NODE_ENTER_SOURCE,"agent");
            // 选择的档案信息π
            Map<String, Object> patientInfoMap = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
            // 山河模型的变量信息
            Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);

            String  intent = (String) intentMap.get("intent");
            String  subCommand = (String) intentMap.get("subcommand");
            String  intentSubcommand = (String) intentMap.get("intentSubcommand");

            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            String routerBizCode = subCommand;

            // 合理用药的逻辑
            PageTouchstoneResult abTestResult = grayscaleService.pageTouchstone(userPin, "xxxx", null, true);
            String abTestKey = "not_inABTest";
            if (abTestResult.getRunning() && abTestResult.getGrayscaleResultBool()) {
                abTestKey = "inABTest";
            }

            String pictureAiTypeBizCode = getPictureAiTypeBizCode(bizCodeVal, pictureAiType);

            String canEnterDerailedCode = enter_detailed_qa_intent_config.get(intentSubcommand);

            boolean needEnterDerailed = false;
            if (StringUtil.isNotBlank(pictureAiTypeBizCode)){
                routerBizCode = pictureAiTypeBizCode;
                needEnterDerailed = true;
            }else if (StringUtil.isNotBlank(canEnterDerailedCode)){
                routerBizCode = canEnterDerailedCode;
                needEnterDerailed = true;
            }else if (intentSubcommand.startsWith(rational_use_of_drugs_intent_prefix)){
                routerBizCode = rational_use_of_drugs_mapping.get(abTestKey);
                if (Objects.equals(abTestKey,"inABTest")){
                    needEnterDerailed = true;
                }
            }else {
                String  matchedBizCode = getValueByPrefix(intentSubcommand);
                if (StringUtil.isNotBlank(matchedBizCode)){
                    routerBizCode = matchedBizCode;
                }
            }
            logger.info("RobotChatbotAgentStreamTextGenRouterFlowNode_174Vega.run routerBizCode={}", routerBizCode);
            // 这里如果bizCode为空，则最终会用routerCode下全局兜底的
            chatModelParam.setBizCode(routerBizCode);
            if (MapUtil.isEmpty(shanHeVariable)){
                shanHeVariable =new HashMap<>();
            }

            Map<String, Object> shanHeVariableMap = new HashMap<>(shanHeVariable);
            if (!shanHeVariableMap.containsKey("Health_Record")){
                shanHeVariableMap.put("Health_Record",patientInfoMap);
            }
            shanHeVariableMap.put("New_Diagnosis","1");

            chatModelParam.setRouterCode("AIdoctor_dawei_consult_intent_v1");
            chatModelParam.setBizCode(routerBizCode);
            chatModelParam.setUserInputs(shanHeVariableMap);
            chatModelParam.setJsonPosition("end");
            chatModelParam.setJsonFlag("&&,```,```json,{");
            Map<String, Object> llmResult  = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
            Boolean success = (Boolean) llmResult.getOrDefault("success", false);
            // 兜底路由到通用的兜底路由
            String  conditionKey = logic_flow_map.get("other_agent_router_node");
            if (success) {
                String textResponse = (String) llmResult.get("textResponse");
                if (StringUtil.isNotBlank(textResponse)){
                    processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, textResponse);
                }
                // 处理json
                String jsonResponse = (String) llmResult.get("jsonResponse");
                if (StringUtil.isNotBlank(jsonResponse)){
                    JSONObject jsonObject = JsonUtil.parseObject(jsonResponse);
                    JSONObject questionOption = jsonObject.getJSONObject("questionOption");
                    if (Objects.nonNull(questionOption)){
                        // 这里是为了兼容线上的老逻辑
                        JSONArray jsonArray = new JSONArray();
                        jsonArray.add(questionOption);
                        processContext.putChatKeyWords("detailed_qa_add_info", JsonUtil.toJSONString(jsonArray));
                    }
                    JSONArray remainRoundsArray = jsonObject.getJSONArray("remaining_round");
                    String remainRounds =null;
                    if (CollectionUtil.isNotEmpty(remainRoundsArray)){
                        remainRounds = (String) remainRoundsArray.get(0);
                        processContext.putChatKeyWords("remaining_round",remainRounds);
                    }

                    Integer remainingRoundsInt = null;
                    if (StringUtil.isNotBlank(remainRounds)){
                        remainingRoundsInt = Integer.parseInt(remainRounds);
                    }
                    // 如果返回了轮次，轮次<=0 并且没有选项，则直接进入详细问诊总结流程
                    if (remainingRoundsInt != null && remainingRoundsInt <= 0 && Objects.nonNull(questionOption)){
                        conditionKey = logic_flow_map.get("detailed_summary_flow_node");
                        needEnterDerailed =false;
                        List<String> actionCodeList =Arrays.asList("biz_enterDetailedQaCard","biz_detailedQaProcessInfoCustomBiz",
                                "biz_detailedCompositeCard",
                                "biz_exitDetailedQaCard","biz_detailedQaInfoMonitor","biz_detailedQaEvaluationCard");
                        processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY,actionCodeList);
                    }
                }
                if (needEnterDerailed){
                    conditionKey = logic_flow_map.get("detailed_enter_flow_node");
                    processContext.putChatKeyWords("detailed_qa_status","start");
                    List<String> actionCodeList =Arrays.asList("biz_enterDetailedQaCard","biz_qa_add_info","biz_detailedQaProcessInfoCustomBiz","biz_detailedQaInfoMonitor");
                    processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY,actionCodeList);
                }
            }else {
                result.put("isFinish",true);
            }
            result.put("condition_key",conditionKey);
        } catch (Throwable e) {
            logger.error("RobotChatbotAgentStreamTextGenRouterFlowNode_174Vega.run  ex", e);
            result.put("success", false);
        }
        return result;
    }



    private String  getPictureAiTypeBizCode(String bizCode,String pictureAiType){
        String routerBizCode = null;
        if (Objects.equals(bizCode, ChatbotBizCodeEnum.PICTURE_QUESTION.getCode())){
            if (StringUtil.isNotBlank(pictureAiType)){
                routerBizCode = PICTURE_BIZ_CODE_MAP.get(pictureAiType);
            }
        }
        return routerBizCode;
    }




    public static String  getValueByPrefix(String prefix) {
        String bizCode = intent_prefix_bizCode_mapping.get(prefix);
        if (StringUtil.isNotBlank(bizCode)){
            return bizCode;
        }
        // 获取小于或等于 prefix 的最大键
        String longestMatch = null;

        // 遍历所有键，寻找最长的前缀匹配
        for (String key : intent_prefix_bizCode_mapping.keySet()) {
            if (prefix.startsWith(key)) {
                if (longestMatch == null || key.length() > longestMatch.length()) {
                    longestMatch = key;
                }
            }
        }

        if (longestMatch != null) {
            return intent_prefix_bizCode_mapping.get(longestMatch);
        }

        return null;
    }

}
