package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName RobotChatbotAgentPlannerFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 170 总路由，划分业务biz路由和agent logic路由
 * @Date 21:09 2025/8/13
 **/
public class RobotChatbotAgentPlannerFlowNode_170Vega extends SingletonScript {




    @Autowired
    private VegaService vegaService;

    /**
     * 试金石
     */
    @Autowired
    private GrayscaleService grayscaleService;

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
        agent_flow_biz_code_list.add(ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode());
    }


    private static Map<String, String> categoryDefaultMap = new HashMap<>();
    static {
        categoryDefaultMap.put("base","C_pharmaist_gen_v1");
        categoryDefaultMap.put("old","C_pharmaist_gen_v1");
        categoryDefaultMap.put("new","C_pharmaist_gen_v2");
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
            JSONObject bizDataObj = listener.getVariable("customBiz",JSONObject.class);


            isHighRiskHealthProduct(listener,processContext);


            String  drugSkuId = processContext.getCompResult("drugSkuId", String.class);
            // 定义routerCode
            String routerCode = getSkuRouterCode(listener.getScreenItemInfo().getPin(), drugSkuId,listener);
            processContext.putEnvironment("routerCode",routerCode);


            ChatbotBizCodeEnum bizCodeEnum = listener.getVariable("chatBotBizCodeEnum", ChatbotBizCodeEnum.class);
            String  routerKey = "agent_router";
            if (Objects.nonNull(bizCodeEnum)) {
                if (agent_flow_biz_code_list.contains(bizCodeEnum.getCode())) {
                    routerKey  ="agent_router";
                }else {
                    routerKey  ="biz_code_router";
                }
            }
            String routerFlowKey = logic_flow_map.get(routerKey);
            result.put("condition_key",routerFlowKey);
        }catch (Throwable e) {
            logger.error("RobotChatbotAgentPlannerFlowNode_170Vega.run  ex",e);
            result.put("success",false);
            result.put("isFinish",true);
        }
        return result;
    }








    /**
     * 根据用户Pin和药品SKU ID获取对应的路由器代码。
     * @param userPin 用户Pin码。
     * @param drugskuId 药品SKU ID。
     * @return 对应的路由器代码。
     */
    private String getSkuRouterCode(String userPin, String drugskuId,StreamEventSourceListener listener) {
        String routerCode = null;
        if (StringUtil.isNotEmpty(drugskuId)){
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("skuId", drugskuId);
            paramsMap.put("userPin", userPin);
            paramsMap.put("defaultKey", "pharmacist170DefaultCategoryRouter");
            paramsMap.put("screenItemId",listener.getScreenItemInfo().getScreenItemId());
            Map<String, Object> routerMap = (Map<String, Object>) vegaService.executeScript("SkuDetailRouterCodeABTestVega", paramsMap);
            if (routerMap.containsKey("routerCode")) {
                routerCode = routerMap.get("routerCode").toString();
            }
        }
        if (StringUtil.isBlank(routerCode)) {
            PageTouchstoneResult abTestResult = grayscaleService.pageTouchstone(userPin, "JDHNethpPatient_99671", null, false);
            if (abTestResult.getRunning()) {
                String bucket = abTestResult.getLabel();
                if (categoryDefaultMap.containsKey(bucket)) {
                    routerCode = categoryDefaultMap.get(bucket);
                }
            }
            if (StringUtil.isEmpty(routerCode) && categoryDefaultMap.containsKey("default")) {
                routerCode = categoryDefaultMap.get("default");
            }
        }
        if (StringUtil.isBlank(routerCode)) {
            routerCode = categoryDefaultMap.get("base");
        }
        logger.info("flow.RobotChatbotAgentPlannerFlowNode_170Vega.getSkuRouterCode routerCode={}",routerCode);
        return routerCode;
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
