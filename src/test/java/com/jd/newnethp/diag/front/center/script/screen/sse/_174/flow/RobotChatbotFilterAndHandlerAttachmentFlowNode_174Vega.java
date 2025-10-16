package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow;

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
 * @ClassName RobotChatbotFilterAndHandlerAttachmentFlowNode_174Vega
 * @Author gaoyanguo3
 * @Description 意图过滤一级actionCode转换姐弟那
 * @Date 15:47 2025/7/22
 **/
public class RobotChatbotFilterAndHandlerAttachmentFlowNode_174Vega extends SingletonScript {


    @Autowired
    private JimRedisService jimRedisService;
    /**
     * intent-subcommand 映射actionCode
     */
    private static final Map<String, List<String>> INTENT_ACTION_CODE_MAP = new HashMap<>();
    /**
     * 根据customBiz中的bizCode配置
     */
    private static final Map<String, List<String>> BIZ_CODE_ACTION_CODE_MAP = new HashMap<>();



    static {
        INTENT_ACTION_CODE_MAP.put("product_info_consult", Arrays.asList("biz_productCard", "guess_trace_ask"));

        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-药师", Arrays.asList("biz_realPeopleCard"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-营养师", Arrays.asList("biz_realPeopleCard"));
        INTENT_ACTION_CODE_MAP.put("report_parse_报告解读", Arrays.asList("biz_productCard", "guess_trace_ask"));

        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-症状", Arrays.asList("biz_featuredDoctorQACard", "biz_doctorCard", "biz_productCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult", Arrays.asList("biz_doctorCard", "biz_productCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-疾病", Arrays.asList("biz_featuredDoctorQACard", "biz_featuredProductCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询", Arrays.asList("biz_productCard", "guess_trace_ask"));


        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购", Arrays.asList("biz_productCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-药品", Arrays.asList("biz_productCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-营养品", Arrays.asList("biz_productCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-医疗器械", Arrays.asList("biz_productCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("health_edu_健康科普咨询", Arrays.asList("biz_productCard", "guess_trace_ask"));


        BIZ_CODE_ACTION_CODE_MAP.put(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode(), Arrays.asList("biz_productCard","guess_trace_ask"));
    }



    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_174Vega run binding:{}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String,Object>  chatKeyWords = processContext.get(RobotConstants.CHAT_KEY_WORDS);
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_174Vega.run chatKeyWords:{}", JsonUtil.toJSONString(chatKeyWords));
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
            JSONArray personNameArray = (JSONArray) intentMap.get("person_name");
            if (personNameArray!=null && !personNameArray.isEmpty()) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("person_name", personNameArray);
                processContext.putChatKeyWords("person_name",jsonObject);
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
            final List<String> codes = INTENT_ACTION_CODE_MAP.get(intentSubcommand);
            if (CollectionUtil.isNotEmpty(codes)) {
                intentConfigActionCodeList.addAll(codes);
            } else {
                final List<String> codes2 = INTENT_ACTION_CODE_MAP.get(intent);
                if (CollectionUtil.isNotEmpty(codes2)) {
                    intentConfigActionCodeList.addAll(codes2);
                }
            }

            boolean isExecuteFinish = false;
            List<String> actionCodeList = new ArrayList<>();
            List<String> customActionCodeList = processContext.getCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY, List.class);
            if (customActionCodeList!=null){
                if (!customActionCodeList.isEmpty()){
                    actionCodeList.addAll(customActionCodeList);
                }
                isExecuteFinish = true;
            }

            if (!isExecuteFinish){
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

            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_174Vega.run beforeFilter actionCodeList={}",JsonUtil.toJSONString(actionCodeList));
            // 如果还没结束，则根据意图处理
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_174Vega.run actionCodeList={}",JsonUtil.toJSONString(actionCodeList));
            // 如果最后也没有，则直接结束流程
            if (CollectionUtil.isNotEmpty(actionCodeList)){
                processContext.putCompResult(RobotConstants.ACTION_CODE_LIST,actionCodeList);
            }else {
                resultMap.put("isFinish",true);
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotFilterAndHandlerAttachmentFlowNode_174Vega ex",ex);
            resultMap.put("success",false);
        }finally {
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_174Vega end");
        }
        return resultMap;
    }






}
