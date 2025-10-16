package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeCellVectorSearchDto;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName RobotChatbotAgentPlannerFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description  172 总路由，划分业务biz路由和agent logic路由
 * @Date 14:55 2025/7/15
 **/
public class RobotChatbotAgentPlannerFlowNode_172Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;



    private static final Map<String,String>   logic_flow_map = new HashMap<>();
    static {
        logic_flow_map.put("biz_code_router", "bizCode_router_flow");
        logic_flow_map.put("agent_router", "agent_router_flow");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotAgentPlannerFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            // 处理一些知识逻辑，设置到上下文中
            String biz = listener.getVariable("biz",String.class);
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            JSONObject bizDataObj = listener.getVariable("customBiz",JSONObject.class);
            String bizCode = null;
            if (Objects.nonNull(bizDataObj)){
                bizCode = bizDataObj.getString("bizCode");
            }
            try {
                setLlmKnowledgeInfo(screenItemInfo, biz, processContext, bizDataObj,bizCode);
            }catch (Throwable ex){
                logger.error("RobotChatbotAgentPlannerFlowNode_172Vega.run  处理说明书知识异常",ex);
            }
            // 设置路由code
            String routerCode = setRouterCode(screenItemInfo, biz, processContext, bizDataObj,listener,bizCode);
            logger.info("RobotChatbotAgentPlannerFlowNode_172Vega.run routerCode={}",routerCode);
            // 处理切换档案的，patientId可以作为模型的占位符号
            Long patientId = null;
            if (Objects.nonNull(bizDataObj)){
                boolean isHealthyRecordPatientSelectBizCode = bizDataObj.containsKey("patientId");
                if (isHealthyRecordPatientSelectBizCode) {
                    if (bizDataObj.containsKey("patientId")) {
                        patientId = bizDataObj.getLong("patientId");
                    }
                }
            }
            if (Objects.nonNull(patientId)) {
                listener.putVariable("selectPatientId", patientId);
            }

            ChatbotBizCodeEnum bizCodeEnum = listener.getVariable("chatBotBizCodeEnum", ChatbotBizCodeEnum.class);
            String  routerKey = "agent_router";
            if (Objects.nonNull(bizCodeEnum)) {
                if (Objects.equals(bizCodeEnum.getCode(), ChatbotBizCodeEnum.USER_SELECT_RECORD_PATIENT.getCode())) {
                    routerKey  ="agent_router";
                }else {
                    routerKey  ="biz_code_router";
                }
            }
            String routerFlowKey = logic_flow_map.get(routerKey);
            result.put("condition_key",routerFlowKey);
        }catch (Throwable e) {
            logger.error("RobotChatbotAgentPlannerFlowNode_172Vega.run  ex",e);
            result.put("success",false);
            result.put("isFinish",true);
        }
        return result;
    }

    private void setLlmKnowledgeInfo(ScreenItemInfo screenItemInfo, String bizCodeFromUrl, ChatbotFlowProcessContext processContext, JSONObject bizDataObj,String bizCode) {
        String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        //营养师商详、器械商详，补充说明书和QA作为参数
        if (StringUtil.isNotEmpty(bizCodeFromUrl) && ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode().equals(bizCodeFromUrl)) {
            String lastSkuId = jimRedisService.get(skuRedisKey);
            String skuParamsCacheKey = RobotRedisKeyUtil.getStreamChatSkuParamsCacheKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin(), lastSkuId);
            if (StringUtil.isNotEmpty(lastSkuId)) {
                String skuParams = jimRedisService.get(skuParamsCacheKey);
                if (StringUtil.isNotEmpty(skuParams)) {
                    Map skuParamObj = JsonUtil.parseObject(skuParams, Map.class);
                    if (skuParamObj.containsKey("nutrition_instructions")) {
                        String skuInstructions = buildSkuInstructions((Map) skuParamObj.get("nutrition_instructions"));
                        if (StringUtil.isNotEmpty(skuInstructions)) {
                            processContext.putShanHeLLmVariable("nutrition_instructions",skuInstructions);
                        }
                    }
                    if (skuParamObj.containsKey("similar_QA_knowledges")) {
                        processContext.putShanHeLLmVariable("similar_QA_knowledges",skuParamObj.get("similar_QA_knowledges"));
                    }
                }
            }
        }
        if (ChatbotBizCodeEnum.GIFT_SELECT.getCode().equals(bizCode)) {
            if (Objects.nonNull(bizDataObj)){
                processContext.putShanHeLLmVariable("productAndGroups",getKeywordKnowledge(bizDataObj.getString("keyword")));
            }
        }
    }


    /**
     * 设置routerCode
     * @param processContext
     */
    private  String    setRouterCode(ScreenItemInfo screenItemInfo, String bizCodeFromUrl, ChatbotFlowProcessContext processContext,
                                   JSONObject bizDataObj,StreamEventSourceListener listener,String bizCode){
        String  routerCode = "chatbot.nutritionist.general";
        processContext.putEnvironment("routerCode",routerCode);
        if (StringUtil.isNotEmpty(bizCodeFromUrl)) {
            if (bizCodeFromUrl.equals(ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode())) {
                String drugSkuId = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), "drugskuId");
                routerCode ="chatbot.nutritionist.sxy";
                processContext.putEnvironment("routerCode",routerCode);
                Map<String, Object> paramsMap = new HashMap<>();
                paramsMap.put("skuId", drugSkuId);
                paramsMap.put("userPin", screenItemInfo.getPin());
                paramsMap.put("screenItemId",screenItemInfo.getScreenItemId());
                Map<String, Object> routerMap = (Map<String, Object>) vegaService.executeScript("SkuDetailRouterCodeABTestVega", paramsMap);
                if (routerMap.containsKey("routerCode")) {
                    String abRouterCode = routerMap.get("routerCode").toString();
                    if (StringUtil.isNotEmpty(abRouterCode)) {
                        logger.info("RobotChatbotAgentPlannerFlowNode_172Vega.setRouterCode routerCode={}",routerCode);
                        routerCode = abRouterCode;
                        processContext.putEnvironment("routerCode",routerCode);
                        try {
                            boolean containsAbTestResult = routerMap.containsKey("abTestResult");
                            if (containsAbTestResult){
                                PageTouchstoneResult abTestResult  = (PageTouchstoneResult) routerMap.get("abTestResult");
                                processContext.putEnvironment("routerAbLabel",abTestResult.getLabel());
                            }
                        }catch (Throwable ex){
                            logger.info("RobotChatbotAgentPlannerFlowNode_172Vega.setRouterCode ex",ex) ;
                        }
                    }
                }
            }
        }
        processContext.putEnvironment("sourceRouterCode",routerCode);

        if (ChatbotBizCodeEnum.PERSONAL_NUTRITION_PLAN.getCode().equals(bizCode)) {
            String intent = null;
            String subcommand = null;
            if (Objects.nonNull(bizDataObj)){
                intent = bizDataObj.getString("intent");
                subcommand = bizDataObj.getString("subcommand");
            }
            if (StringUtil.isBlank(intent) && StringUtil.isBlank(subcommand)){
                routerCode = "chatbot.nutritionist.plan";
                processContext.putEnvironment("routerCode",routerCode);
            }
        }
        if (ChatbotBizCodeEnum.GIFT_SELECT.getCode().equals(bizCode)) {
            int nodeInt = bizDataObj.getIntValue("node");
            if (nodeInt <= 5) {
                routerCode = "chatbot.nutritionist.pick";
                processContext.putEnvironment("routerCode",routerCode);
            }else {
                logger.info("RobotChatbotAgentPlannerFlowNode_172Vega.setRouterCode 怎么挑最大轮次 nodeInt={}",nodeInt);
            }
        }
        if (ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode().equals(bizCode)){
            routerCode = "nutrition_gift";
            processContext.putEnvironment("routerCode",routerCode);
        }
        return routerCode;
    }





    private String buildSkuInstructions(Map skuProperty) {
        if (MapUtils.isEmpty(skuProperty)) {
            return null;
        }
        List<String> sortedProNames = Arrays.asList("产品名", "品牌名", "适宜人群", "不适宜人群", "产品功能", "功效", "营养成分", "产品卖点", "用法用量", "注意事项",
                "致敏提示", "主要原料", "辅料", "主要组成与结构", "包装规格", "规格/型号", "产地", "贮藏方法", "保质期", "批准文号");
        StringBuilder skuInfo = new StringBuilder();
        for (String proName : sortedProNames) {
            if (skuProperty.containsKey(proName)) {
                skuInfo.append(proName);
                skuInfo.append("：");
                skuInfo.append(skuProperty.get(proName));
                skuInfo.append("；");
            }
        }
        if (skuInfo.length() > 0) {
            skuInfo.deleteCharAt(skuInfo.length() - 1);
        }
        return skuInfo.toString();
    }


    private String getKeywordKnowledge(String keyword) {
        if (StringUtil.isBlank(keyword)){
            return null;
        }
        KnowledgeCellSearchParam knowledgeCellSearchParam = new KnowledgeCellSearchParam();
        Long[] kbIds = new Long[1];
        kbIds[0] = 96L;
        knowledgeCellSearchParam.setKnowledgeId(kbIds);
        knowledgeCellSearchParam.setContent(keyword);
        knowledgeCellSearchParam.setMinScore(0.3);
        knowledgeCellSearchParam.setMaxNums(1);
        List<KnowledgeCellVectorSearchDto> knowledgeCellVectorSearchDtos = knowledgeBaseInfoClientRpc.searchKnowledgeInfo(knowledgeCellSearchParam);
        if (CollectionUtil.isNotEmpty(knowledgeCellVectorSearchDtos)) {
            return knowledgeCellVectorSearchDtos.get(0).getContent();
        }
        return null;
    }
}
