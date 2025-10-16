package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotLlmJsonRepairUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeCellVectorSearchDto;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotAgentStreamTextGenerationFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 170 agent-流式文本生成节点
 * @Date 23:57 2025/7/15
 **/
public class RobotChatbotAgentStreamTextGenerationFlowNode_170Vega extends SingletonScript {


    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    private static final String PHARMACIST_GUESS_ANSWER = "pharmacist_guess_answer_key";




    private static final Map<String,String>  intent_prefix_bizCode_mapping =new HashMap<>();
    static {
        intent_prefix_bizCode_mapping.put("product_info_consult_合理用药","合理用药");
        intent_prefix_bizCode_mapping.put("symptom_consult_问诊咨询","问诊咨询");
        intent_prefix_bizCode_mapping.put("shop_assistant","导购");
        intent_prefix_bizCode_mapping.put("diagnosis_assistant_导诊","导诊");
        intent_prefix_bizCode_mapping.put("service_consult_客服服务","客服服务");
        intent_prefix_bizCode_mapping.put("small_talk_其他","其他");
        intent_prefix_bizCode_mapping.put("report_parse_报告解读","报告解读");
        intent_prefix_bizCode_mapping.put("psychological_counseling_心理健康","心理健康");
    }

    /**
     * 需要查询山河客户服务知识库的意图
     */
    private static final List<String>  use_shanHe_knowledge_intent_List=Arrays.asList("service_consult_客服服务","small_talk_其他");


    private static final List<String>  CAN_COLLECT_JSON_INTENT_PREFIX_LIST = new ArrayList<>();

    private static final List<String>  CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST = new ArrayList<>();


    private static final List<String>  SHOW_DOCTOR_QA_INTENT_LIST = new ArrayList<>();

    static {
        CAN_COLLECT_JSON_INTENT_PREFIX_LIST.add("health_edu_健康科普咨询");
        CAN_COLLECT_JSON_INTENT_PREFIX_LIST.add("product_info_consult_合理用药");
        CAN_COLLECT_JSON_INTENT_PREFIX_LIST.add("symptom_consult_问诊咨询");
    }

    private static final List<String>  SHOW_TEXT_LINE_INTENT_LIST = new ArrayList<>();
    static {
        SHOW_TEXT_LINE_INTENT_LIST.add("product_info_consult_合理用药-特殊人群");
        SHOW_TEXT_LINE_INTENT_LIST.add("product_info_consult_合理用药-用药禁忌");
        SHOW_TEXT_LINE_INTENT_LIST.add("product_info_consult_合理用药-药物相互作用");
        SHOW_TEXT_LINE_INTENT_LIST.add("product_info_consult_合理用药-不良反应 ");
    }


    static {
        CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST.add("product_info_consult_合理用药");
        CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST.add("symptom_consult");
        CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST.add("health_edu_健康科普咨询");
    }

    static {
        SHOW_DOCTOR_QA_INTENT_LIST.add("symptom_consult_问诊咨询-疾病");
    }

    private static final List<String>  CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST = new ArrayList<>();
    static {
        CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.add("product_info_consult_合理用药");
        CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.add("symptom_consult");
        CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.add("health_edu_健康科普咨询");
    }



    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotAgentStreamTextGenerationFlowNode_170Vega.run binding={}", JsonUtil.toJSONString(binding));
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
            JSONObject bizCodeObj = listener.getVariable("customBiz", JSONObject.class);
            String bizCodeVal = null;
            if (Objects.nonNull(bizCodeObj)){
                bizCodeVal = bizCodeObj.getString("bizCode");
            }
            processContext.putCompResult(RobotConstants.NODE_ENTER_SOURCE,"agent");
            // 选择的档案信息π
            Map<String, Object> patientInfoMap = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
            // 山河模型的变量信息
            Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);

            String  intent = (String) intentMap.get("intent");
            String  subCommand = (String) intentMap.get("subcommand");
            String  intentSubcommand = (String) intentMap.get("intentSubcommand");

            boolean collectFirstRoundJson = CAN_COLLECT_JSON_INTENT_PREFIX_LIST.stream()
                    .anyMatch(intentSubcommand::startsWith);



            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            String bizCode = subCommand;

            String  matchedBizCode = getValueByPrefix(intentSubcommand);

            if (StringUtil.isNotBlank(matchedBizCode)){
                bizCode = matchedBizCode;
            }
            chatModelParam.setBizCode(bizCode);
            if (MapUtil.isEmpty(shanHeVariable)){
                shanHeVariable =new HashMap<>();
            }

            Map<String, Object> shanHeVariableMap = new HashMap<>(shanHeVariable);
            if (!shanHeVariableMap.containsKey("Health_Record")){
                shanHeVariableMap.put("Health_Record",patientInfoMap);
            }

            String presetAnswer = getPresetAnswer(listener, processContext,bizCodeVal);
            logger.info("RobotChatbotAgentStreamTextGenerationFlowNode_170Vega-->run presetAnswer={}", JsonUtil.toJSONString(presetAnswer));
            buildShanHeVariable(shanHeVariableMap,listener);
            shanHeVariableMap.put("guess_may_ask_answer",presetAnswer);

            // 查询山河知识库，构建知识库槽位
            if (use_shanHe_knowledge_intent_List.contains(intentSubcommand)){
                String query = ChatbotSseQuery2MsgParamObjUtils.getTextQuery(listener.getParam());
                List<String> customerServiceKnowledge = getCustomerServiceKnowledge(query);
                shanHeVariableMap.put("customer_service_contents",customerServiceKnowledge);
            }


            chatModelParam.setUserInputs(shanHeVariableMap);
            // 信息采集第一轮的意图,前置异步调用
            if (collectFirstRoundJson){
                logger.info("RobotChatbotAgentStreamTextGenerationFlowNode_170Vega.run 开始异步信息采集流程");
                infoCollectFirstRoundAgent(listener,processContext,environmentInfo,shanHeVariableMap,intentSubcommand);
            }

            boolean canInvokeHealthTips = CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST.stream()
                    .anyMatch(intentSubcommand::startsWith);
            if (canInvokeHealthTips){
                logger.info("RobotChatbotAgentStreamTextGenerationFlowNode_170Vega.run 开始异步用药小帖士");
                handlerHealthyTips(listener,processContext,environmentInfo,shanHeVariableMap);
                preDrugCombinationExecute(listener,processContext);
            }


            // 健康档案条的露出
            boolean canShowHealthRecordCard = CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.stream()
                    .anyMatch(intentSubcommand::startsWith);
            if (canShowHealthRecordCard && MapUtils.isNotEmpty(patientInfoMap)){
                List<String> actionCodeList =new ArrayList<>();
                actionCodeList.add("biz_healthyRecordLoadingCard");
                actionCodeList.add("biz_healthyRecordCard");
                Map<String,Object>  fassMap = new HashMap<>();
                fassMap.put("selectPatientInfoMap",patientInfoMap);
                fassMap.put("actionCodeList",actionCodeList);
                fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
                Object object =vegaService.executeScript("BuildPatientHealthyRecordCardAttachment",fassMap);
                logger.info("RobotChatbotAgentStreamTextGenerationFlowNode_170Vega.run 健康档案卡输出结果 result={}",JsonUtil.toJSONString(object));
            }


            Map<String, Object> llmResult = new HashMap<>();
            if (StringUtil.isNotBlank(presetAnswer)){
                chatModelParam.setBizCode("guess_may_ask_answer");
                llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
            }else {
                llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
            }
            Boolean success = (Boolean) llmResult.getOrDefault("success", false);
            if (success) {
                String textResponse = (String) llmResult.get("textResponse");
                processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, textResponse);
            }else {
                result.put("isFinish",true);
            }
        } catch (Throwable e) {
            logger.error("RobotChatbotAgentStreamTextGenerationFlowNode_170Vega.run  ex", e);
            result.put("success", false);
        }
        return result;
    }

    private void buildShanHeVariable(Map<String, Object> shanHeVariable, StreamEventSourceListener listener) {
        String streamChatId = listener.getStreamChatId();

        // 用 LinkedHashMap 保持顺序
        Map<String, String> keyNameMap = new LinkedHashMap<>();
        keyNameMap.put("drug_contents", RobotRedisKeyUtil.getRobotDrugContentSlotKey(streamChatId));
        keyNameMap.put("drug_qa_contents", RobotRedisKeyUtil.getRobotDrugQAContentSlotKey(streamChatId));
        keyNameMap.put("websearch_contents", RobotRedisKeyUtil.getRobotWebSearchContentSlotKey(streamChatId));
        keyNameMap.put("Drugcombination", RobotRedisKeyUtil.getRobotDrugCombinationContentSlotKey(streamChatId));
        keyNameMap.put("drug_combination_label", RobotRedisKeyUtil.getRobotDrugCombinationLabelContentSlotKey(streamChatId));
        String[] keysArray = keyNameMap.values().toArray(new String[0]);
        List<String> values = jimRedisService.getJimClient().mGet(keysArray);

        int idx = 0;
        for (String variableName : keyNameMap.keySet()) {
            shanHeVariable.put(variableName, values.get(idx));
            idx++;
        }
    }


    private void infoCollectFirstRoundAgent(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext,Map<String, Object> environmentInfo,Map<String,Object> shanHeVariable,String intentSubCommand ) {
        // 异步调用脚本,信息采集第一轮
        aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(() -> {
            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setBizCode("beginning_collecting_information");
            chatModelParam.setUserInputs(shanHeVariable);
            chatModelParam.setTimeout(20000);
            Map<String, Object> map = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
            boolean success = (boolean) map.getOrDefault("success",false);
            // 信息采集JSON
            if (success){
                String jsonResponse = (String) map.get("llmContent");
                if (StringUtil.isBlank(jsonResponse)){
                    return;
                }
                String json = ChatbotLlmJsonRepairUtils.repairJson(jsonResponse);
                JSONObject jsonObject = JsonUtil.parseObject(json);
                String  SupplementaryInformation = jsonObject.getString("SupplementaryInformation");
                if (StringUtil.isNotBlank(SupplementaryInformation)){
                    processContext.putChatKeyWords("SupplementaryInformation",SupplementaryInformation);
                }
                boolean isEmptyOptions =true;
                JSONArray jsonArray = jsonObject.getJSONArray("Options");
                if (jsonArray!=null && !jsonArray.isEmpty()){
                    processContext.putChatKeyWords("rational_use_info_options",jsonArray);
                    isEmptyOptions = false;
                }
                JSONArray  remainingRound = jsonObject.getJSONArray("remaining_round");
                if (remainingRound!=null && !remainingRound.isEmpty()){
                    processContext.putChatKeyWords("remaining_round",remainingRound.get(0));
                }
                String infoCollectId = null;
                if (Objects.equals(SupplementaryInformation,"1") && !isEmptyOptions){
                    List<String>  actionCodeList = new ArrayList<>();
                    actionCodeList.add("biz_custom_choose_help_guide");
                    if (SHOW_DOCTOR_QA_INTENT_LIST.contains(intentSubCommand)){
                        actionCodeList.add("biz_featuredDoctorQACard");
                    }


                    actionCodeList.add("biz_combinationMedicationCardNew");
                    actionCodeList.add("biz_infoCollectionCode");
                    boolean canShowTextLineCard = SHOW_TEXT_LINE_INTENT_LIST.stream()
                            .anyMatch(intentSubCommand::startsWith);
                    if (canShowTextLineCard){
                        actionCodeList.add("biz_PharmacistLineData");
                    }
                    actionCodeList.add("biz_highRiskCardDoctor");
                    processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY,actionCodeList);
                    infoCollectId = IdUtil.fastSimpleUUID();
                    processContext.putChatKeyWords("infoCollectionId", infoCollectId);
                    listener.putVariable("firstRoundsInfoCollectEnd","1");
                }
            }
        });
    }


    private  void  handlerHealthyTips(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext,Map<String, Object> environmentInfo,Map<String,Object> shanHeVariable){
        aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(() -> {
            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setBizCode("health_tips");
            chatModelParam.setUserInputs(shanHeVariable);
            chatModelParam.setTimeout(30000);

            Map<String, Object> map = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
            boolean success = (boolean) map.getOrDefault("success",false);
            // 用药小帖士
            if (success) {
                String jsonResponse = (String) map.get("llmContent");
                if (StringUtil.isBlank(jsonResponse)) {
                    return ;
                }
                String json = ChatbotLlmJsonRepairUtils.repairJson(jsonResponse);
                JSONObject jsonObject = JsonUtil.parseObject(json);
                String health_tips = jsonObject.getString("health_tips");
                if (StringUtil.isNotBlank(health_tips)){
                    processContext.putChatKeyWords("health_tips",health_tips);
                }
            }
        });
    }

    /**
     * 猜你想问点击判断
     * @param listener
     * @param processContext
     * @return
     */
    private String getPresetAnswer(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext,String bizCode) {
        try {
            String pin = listener.getScreenItemInfo().getPin();
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pin, "JDHNethpPatient_98610", null, false);
            if (pageTouchstoneResult == null || !pageTouchstoneResult.getGrayscaleResultBool()) {
                return null;
            }
            if (!Objects.equals(ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode(),bizCode)){
                return null;
            }
            //判断类型输入
            String content = "";
            //用户输入,判断类型
            if ("text".equals(listener.getParam().getQuery().getType())) {
                content = listener.getParam().getQuery().getContent();
            }
            String drugSkuId = processContext.getCompResult("drugSkuId",String.class);
            if (StringUtil.isBlank(drugSkuId) || StringUtil.isBlank(content)) {
                return null;
            }
            String drugId = null;
            String categoryId = "default";
            DrugDetailInfoDTO bpDrugDetailInfo = bpDrugInfoExportRpc.getBpDrugDetailInfo(Long.parseLong(drugSkuId));
            if (Objects.nonNull(bpDrugDetailInfo) && MapUtils.isNotEmpty(bpDrugDetailInfo.getDrugInfoMap())) {
                if (bpDrugDetailInfo.getDrugInfoMap().containsKey("drugId")) {
                    drugId = bpDrugDetailInfo.getDrugInfoMap().get("drugId");
                }
                if (bpDrugDetailInfo.getDrugInfoMap().containsKey("drugCategory3Id")) {
                    categoryId = bpDrugDetailInfo.getDrugInfoMap().get("drugCategory3Id");
                }
            }
            if (StringUtil.isEmpty(drugId)) {
                return null;
            }
            String categoryDrug = String.format("%s_%s_%s", categoryId, content, drugId);
            String redisKey = String.format("%s_%s", PHARMACIST_GUESS_ANSWER, categoryDrug);
            String questionStr = jimRedisService.get(redisKey);
            if (StringUtil.isBlank(questionStr)) {
                return null;
            }
            return questionStr;
        }catch (Throwable ex){
            logger.error("RobotChatbotAgentStreamTextGenerationFlowNode_170Vega.getPresetAnswer ex",ex);
            return null;
        }

    }


    private void preDrugCombinationExecute(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        logger.info("RobotChatbotAgentStreamTextGenerationFlowNode_170Vega.preDrugCombinationExecute 开始执行");
        // 异步调用脚本,生成前置猜你想问
        Map<String, Object> fassMap = new HashMap<>();
        fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
        fassMap.put(RobotConstants.CHAT_BOT_FLOW_CONTEXT, processContext);
        aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(() -> {
            vegaService.executeScript("RobotChatbotPreCombinationTherapyAgentFlowNode_170Vega", fassMap);
        });
    }


    private List<String> getCustomerServiceKnowledge(String query) {
        if (StringUtil.isBlank(query)){
            return null;
        }
        Long[] kbIds = new Long[] {104L};
        KnowledgeCellSearchParam knowledgeCellSearchParam = new KnowledgeCellSearchParam();
        knowledgeCellSearchParam.setRerankModel("bgeRerank");
        knowledgeCellSearchParam.setIsRerank(true);
        knowledgeCellSearchParam.setKnowledgeId(kbIds);
        knowledgeCellSearchParam.setContent(query);
        knowledgeCellSearchParam.setMinScore(0.3);
        knowledgeCellSearchParam.setMaxNums(10);
        List<KnowledgeCellVectorSearchDto> knowledgeCellVectorSearchDtos = knowledgeBaseInfoClientRpc.searchKnowledgeInfo(knowledgeCellSearchParam);
        if (CollectionUtil.isEmpty(knowledgeCellVectorSearchDtos)) {
            return null;
        }
        List<String>  contents =new ArrayList<>();
        for (KnowledgeCellVectorSearchDto knowledgeCellVectorSearchDto : knowledgeCellVectorSearchDtos) {
            contents.add(knowledgeCellVectorSearchDto.getExtend());
        }
        logger.info("flow.RobotChatbotAgentStreamTextGenerationFlowNode_170Vega.getCustomerServiceKnowledge contents={}",JsonUtil.toJSONString(contents));
        return contents;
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
