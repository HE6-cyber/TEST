package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName RobotChatbotFilterAndHandlerAttachmentFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 意图过滤一级actionCode转换姐弟那
 * @Date 15:47 2025/7/22
 **/
public class RobotChatbotFilterAndHandlerAttachmentFlowNode_170Vega extends SingletonScript {


    @Autowired
    private JimRedisService jimRedisService;

    private static final String  manual_service_intent ="manual_service";
    /**
     * intent-subcommand 映射actionCode
     */
    private static final NavigableMap<String, List<String>> INTENT_ACTION_CODE_MAP = new TreeMap<>();
    /**
     * 根据customBiz中的bizCode配置
     */
    private static final Map<String, List<String>> BIZ_CODE_ACTION_CODE_MAP = new HashMap<>();



    static {
        INTENT_ACTION_CODE_MAP.put("product_info_consult",Arrays.asList("biz_custom_choose_help_guide","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","biz_highRiskCardDoctor","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-多药咨询-联合用药",Arrays.asList("biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群",Arrays.asList("biz_combinationMedicationCardNew","biz_healthTipsCard","biz_PharmacistLineData","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用药禁忌",Arrays.asList("biz_combinationMedicationCardNew","biz_healthTipsCard","biz_PharmacistLineData","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-药物相互作用",Arrays.asList("biz_combinationMedicationCardNew","biz_healthTipsCard","biz_PharmacistLineData","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应",Arrays.asList("biz_combinationMedicationCardNew","biz_healthTipsCard","biz_PharmacistLineData","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-长期用药安全性",Arrays.asList("biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-反弹性",Arrays.asList("biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用法用量",Arrays.asList("biz_custom_choose_help_guide","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-适应症",Arrays.asList("biz_custom_choose_help_guide","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-适用人群",Arrays.asList("biz_custom_choose_help_guide","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-注意事项",Arrays.asList("biz_custom_choose_help_guide","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-储存方法",Arrays.asList("biz_custom_choose_help_guide","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-其他药品信息",Arrays.asList("biz_custom_choose_help_guide","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-多药咨询",Arrays.asList("biz_custom_choose_help_guide","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-有效性",Arrays.asList("biz_custom_choose_help_guide","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));

        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-药师",Arrays.asList("biz_realPeopleCard"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-医生",Arrays.asList("biz_realPeopleCard"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-人工",Arrays.asList("biz_realPeopleCard_model"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-客服",Arrays.asList("biz_realPeopleCard_model"));

        INTENT_ACTION_CODE_MAP.put("report_parse_报告解读",Arrays.asList("biz_pharmacistProductCard","biz_combinationMedicationCardNew","biz_realPeopleCard_model","guess_trace_ask"));

        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-症状",Arrays.asList("biz_pharmacistProductCard","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult",Arrays.asList("biz_pharmacistProductCard","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-疾病",Arrays.asList("biz_featuredDoctorQACard","biz_pharmacistProductCard","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询",Arrays.asList("biz_pharmacistProductCard","biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));

        INTENT_ACTION_CODE_MAP.put("diagnosis_assistant_导诊",Arrays.asList("biz_pharmacistProductCard","biz_combinationMedicationCardNew","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant",Arrays.asList("biz_pharmacistProductCard","biz_combinationMedicationCardNew","biz_custom_choose_help_guide","biz_realPeopleCard_model","guess_trace_ask"));

        INTENT_ACTION_CODE_MAP.put("health_edu_健康科普咨询",Arrays.asList("biz_combinationMedicationCardNew","biz_healthTipsCard","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("service_consult_客服服务",Arrays.asList("biz_combinationMedicationCardNew","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("small_talk_其他",Arrays.asList("biz_combinationMedicationCardNew","biz_realPeopleCard_model","guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("psychological_counseling_心理健康",Arrays.asList("biz_realPeopleCard_model","guess_trace_ask"));



        BIZ_CODE_ACTION_CODE_MAP.put(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode(), Arrays.asList("guess_trace_ask"));
    }



    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_170Vega run binding:{}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        boolean executeFinish = false;
        try {
            Map<String,Object>  chatKeyWords = processContext.get(RobotConstants.CHAT_KEY_WORDS);
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_170Vega.run chatKeyWords:{}", JsonUtil.toJSONString(chatKeyWords));
            if (MapUtil.isEmpty(chatKeyWords)){
                chatKeyWords =new HashMap<>();
            }
            Map intentMap = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            if (MapUtil.isEmpty(intentMap)){
                intentMap = new HashMap();
            }
            List<String> productNames = (List<String>) chatKeyWords.get("product_names");
            if (CollectionUtil.isEmpty(productNames)){
                Object object = chatKeyWords.get("drug_name");
                chatKeyWords.put("product_names",object);
                processContext.putChatKeyWords(chatKeyWords);
            }

            String agentSource = processContext.getCompResult(RobotConstants.NODE_ENTER_SOURCE, String.class);
            // 提取意图
            String  intent  = (String) intentMap.get("originIntent");
            String  intentSubcommand  = (String) intentMap.get("originIntentSubcommand");
            if (Objects.equals(agentSource,"agent")){
                intent = (String) intentMap.get("intent");
                intentSubcommand = (String) intentMap.get("intentSubcommand");
            }else {
                if (StringUtil.isBlank(intent)){
                    intent = (String) intentMap.get("intent");
                }
                if (StringUtil.isBlank(intentSubcommand)){
                    intentSubcommand = (String) intentMap.get("intentSubcommand");
                }
            }

            List<String> intentConfigActionCodeList =new ArrayList<>();
            List<String> codes = INTENT_ACTION_CODE_MAP.getOrDefault(intentSubcommand,new ArrayList<>());
            if (CollectionUtil.isEmpty(codes)){
                codes = getValuesForPrefix(intentSubcommand);
                if (CollectionUtil.isEmpty(codes)){
                    codes = INTENT_ACTION_CODE_MAP.getOrDefault(intent,new ArrayList<>());
                }
            }
            if (CollectionUtil.isNotEmpty(codes)) {
                intentConfigActionCodeList.addAll(codes);
            }

            boolean isExecuteFinish = false;
            List<String> actionCodeList = new ArrayList<>();
            List<String> customActionCodeList = processContext.getCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY, List.class);
            if (CollectionUtil.isNotEmpty(customActionCodeList)){
                if (!intentConfigActionCodeList.contains("biz_highRiskCardDoctor")){
                    customActionCodeList.remove("biz_highRiskCardDoctor");
                }
                actionCodeList.addAll(customActionCodeList);
                isExecuteFinish = true;
            }



            if (!isExecuteFinish){
                // 怎么挑biz处理
                JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
                String bizCode = null;
                if (Objects.nonNull(customBiz)){
                    bizCode = customBiz.getString("bizCode");
                }
                if (StringUtil.isBlank(bizCode)){
                    bizCode = listener.getCustomJsonDataVariable("bizCode", String.class);
                }
                List<String> bizCodeActionList = BIZ_CODE_ACTION_CODE_MAP.get(bizCode);
                if (CollectionUtil.isNotEmpty(bizCodeActionList)){
                    actionCodeList.addAll(bizCodeActionList);
                }else {
                    if (CollectionUtil.isNotEmpty(intentConfigActionCodeList)){
                        actionCodeList.addAll(intentConfigActionCodeList);
                    }
                }
            }

            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_170Vega.run beforeFilter actionCodeList={}",JsonUtil.toJSONString(actionCodeList));
            if (!Objects.equals(intent,manual_service_intent)){
                if (CollectionUtil.isNotEmpty(actionCodeList)){
                    actionCodeList.remove("biz_realPeopleCard");
                }
            }else {
                JSONArray personNameArray = (JSONArray) intentMap.get("person_name");
                if (personNameArray!=null && !personNameArray.isEmpty()) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("person_name", personNameArray);
                    processContext.putChatKeyWords("person_name",jsonObject);
                }
            }
            // 如果还没结束，则根据意图处理
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_170Vega.run actionCodeList={}",JsonUtil.toJSONString(actionCodeList));
            // 如果最后也没有，则直接结束流程
            if (CollectionUtil.isNotEmpty(actionCodeList)){
                processContext.putCompResult(RobotConstants.ACTION_CODE_LIST,actionCodeList);
            }else {
                resultMap.put("isFinish",true);
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotFilterAndHandlerAttachmentFlowNode_170Vega ex",ex);
            resultMap.put("success",false);
        }finally {
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_170Vega end");
        }
        return resultMap;
    }



    public static List<String> getValuesForPrefix(String prefix) {
        // 获取小于或等于 prefix 的最大键
        String longestMatch = null;

        // 遍历所有键，寻找最长的前缀匹配
        for (String key : INTENT_ACTION_CODE_MAP.keySet()) {
            if (prefix.startsWith(key)) {
                if (longestMatch == null || key.length() > longestMatch.length()) {
                    longestMatch = key;
                }
            }
        }

        if (longestMatch != null) {
            return INTENT_ACTION_CODE_MAP.get(longestMatch);
        }

        return Collections.emptyList();
    }




}
