package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName RobotChatbotAgentPlannerFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 170 总路由，划分业务biz路由和agent logic路由
 * @Date 21:09 2025/8/13
 **/
public class RobotChatbotAgentPlannerFlowNode_174Vega extends SingletonScript {

    /**
     * 详细问诊结束的标记
     */
   private static final List<String> detailedQaStatusEndList = Arrays.asList("end", "-1");
    /**
     * 拍照提问中的-脱发
     */
   private static final String  TEST_HAIR_LOSS_PICTURE_TYPE = "testHairLoss";

    @Autowired
    private VegaService vegaService;
    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;
    @Autowired
    private DuccUtil duccUtil;


    private static final Map<String,String> logic_flow_map = new HashMap<>();
    static {
        logic_flow_map.put("biz_code_router", "bizCode_router_flow");
        logic_flow_map.put("agent_router", "agent_router_flow");
    }


    private static final List<String>  agent_flow_biz_code_list =new ArrayList<>();
    static {
        agent_flow_biz_code_list.add(ChatbotBizCodeEnum.USER_SELECT_RECORD_PATIENT.getCode());
    }





    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotAgentPlannerFlowNode_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            // 处理一些知识逻辑，设置到上下文中
            String biz = listener.getVariable("biz",String.class);
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();

            isHighRiskHealthProduct(listener,processContext);

            // 提取skuId
            String drugSkuId = buildDrugSkuId(screenItemInfo);
            processContext.putCompResult("drugSkuId",drugSkuId);
            // 定义routerCode
            String routerCode = getRouterCode(listener,processContext);
            processContext.putEnvironment("routerCode",routerCode);


            Long  screenRecordId  = screenItemInfo.getScreenRecordId();
            String userPin = screenItemInfo.getPin();

            // 默认走到agent
            String  routerKey = "agent_router";

            // 查询检测Id上最新的详细问诊信息
            ChatBotDetailQaInfo detailedQaInfoCache = getBotDetailQaInfo(userPin, screenRecordId, listener);
            if (Objects.nonNull(detailedQaInfoCache)){
                String jsonStr  = JsonUtil.toJSONString(detailedQaInfoCache);
                JSONObject  detailedCustomBizJson = JsonUtil.parseObject(jsonStr,JSONObject.class);
                listener.putVariable("customBiz", detailedCustomBizJson);
                ChatbotBizCodeEnum bizCodeEnum = RobotMsgParseUtil.getBizCode(detailedCustomBizJson);
                if (Objects.nonNull(bizCodeEnum)) {
                    listener.putVariable("chatBotBizCodeEnum", bizCodeEnum);
                }
                listener.putVariable("chatBotDetailQaInfo",detailedQaInfoCache);
                routerKey  ="biz_code_router";
            }else {
                ChatbotBizCodeEnum bizCodeEnum = listener.getVariable("chatBotBizCodeEnum", ChatbotBizCodeEnum.class);
                // 如果是拍照提问
                if (Objects.nonNull(bizCodeEnum)) {
                    JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
                    if (Objects.equals(bizCodeEnum.getCode(),ChatbotBizCodeEnum.PICTURE_QUESTION.getCode())){
                        String  pictureAiType = customBiz.getString("pictureAiType");
                        if (Objects.equals(pictureAiType,TEST_HAIR_LOSS_PICTURE_TYPE)){
                            routerKey  ="biz_code_router";
                        }
                    }else {
                        if (agent_flow_biz_code_list.contains(bizCodeEnum.getCode())) {
                            routerKey  ="agent_router";
                        }else {
                            routerKey  ="biz_code_router";
                        }
                    }
                }
            }
            String routerFlowKey = logic_flow_map.get(routerKey);
            result.put("condition_key",routerFlowKey);
        }catch (Throwable e) {
            logger.error("RobotChatbotAgentPlannerFlowNode_174Vega.run  ex",e);
            result.put("success",false);
            result.put("isFinish",true);
        }
        return result;
    }

    @Nullable
    private ChatBotDetailQaInfo getBotDetailQaInfo(String userPin, Long screenRecordId, StreamEventSourceListener listener) {
        ChatBotDetailQaInfo detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecordId);
        JSONObject bizDataObj = listener.getVariable("customBiz",JSONObject.class);
        String  bizCode = null;
        if (Objects.nonNull(detailedQaInfoCache)){
            if (Objects.nonNull(bizDataObj)){
                String isClickCard = bizDataObj.getString("isClickCard");
                logger.info("RobotChatbotAgentPlannerFlowNode_170Vega.run isClickCard={}",isClickCard);
                detailedQaInfoCache.setIsClickCard(isClickCard);
                bizCode = bizDataObj.getString("bizCode");
            }
            if (detailedQaStatusEndList.contains(detailedQaInfoCache.getDetailedAaStatus())){
                logger.info("RobotChatbotAgentPlannerFlowNode_170Vega.run 当前的详细问诊已经结束");
                detailedQaInfoCache = null;
            }
        }
        // 这里有个特殊逻辑，如果还在详细问诊过程中，点击拍照提问按照详细问诊的图片来处理
        if (Objects.nonNull(detailedQaInfoCache)){
            if (Objects.equals(bizCode,ChatbotBizCodeEnum.PICTURE_QUESTION.getCode())){
                logger.info("RobotChatbotAgentPlannerFlowNode_170Vega.run 当前在详细问诊过程中,命中拍照提问的逻辑,强制走详细问诊流程");
                detailedQaInfoCache.setBizCode(ChatbotBizCodeEnum.DETAILED_QA_INFO_BIZ.getCode());
                detailedQaInfoCache.setPictureAiType("commonImageUpload");
                detailedQaInfoCache.setPictureBizCode("commonType");
            }
            if (Objects.equals(bizCode,ChatbotBizCodeEnum.USER_SELECT_RECORD_PATIENT.getCode())){
                logger.info("RobotChatbotAgentPlannerFlowNode_170Vega.run 当前在详细问诊过程中,用户切换了档案");
                detailedQaInfoCache.setBizCode(ChatbotBizCodeEnum.DETAILED_QA_INFO_BIZ.getCode());
            }
        }
        return detailedQaInfoCache;
    }


    private String buildDrugSkuId(ScreenItemInfo screenItemInfo) {
        try {
            String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
            logger.info("flow.RobotChatbotAgentPlannerFlowNode_174Vega.buildDrugSkuId skuId={}",skuId);
            return skuId;
        }catch (Throwable dx){
            logger.error("flow.RobotChatbotAgentPlannerFlowNode_174Vega.buildDrugSkuId dx",dx);
            return null;
        }

    }


    /**
     * 获取对应的路由编码
     * @param listener
     * @param processContext
     * @return 对应的路由器代码。
     */
    private String getRouterCode(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext) {
        return null;
    }

    private  void  isHighRiskHealthProduct(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext){
        List<String> healthProducts = processContext.getChatKeyWords("health_products", List.class);
        if (CollectionUtil.isEmpty(healthProducts)){
            return;
        }
        String forbiddenDrugNamesStr = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robotRecommendPrescriptionDrugNames", "[]");
        final List<String> forbiddenDrugNames = JSON.parseArray(forbiddenDrugNamesStr, String.class);
        String prescriptionDrugNamesStr = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robotRecommendForbiddenDrugNames", "[]");
        final List<String> prescriptionDrugNames = JSON.parseArray(prescriptionDrugNamesStr, String.class);


        // 检查 healthProducts 是否在 forbiddenDrugNames 或 prescriptionDrugNames 中
        boolean hasForbidden = CollUtil.containsAny(healthProducts, forbiddenDrugNames);
        boolean hasPrescription = CollUtil.containsAny(healthProducts, prescriptionDrugNames);
        if (hasForbidden || hasPrescription){
            processContext.putChatKeyWords("card_doctor","0");
        }
    }
}
