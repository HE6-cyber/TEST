package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description
 * @Date 15:47 2025/7/22
 **/
public class RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega extends SingletonScript {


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

    /**
     * 怎么挑
     */
    private final String CUSTOM_FUNC_GIFT_SELECT = ChatbotBizCodeEnum.GIFT_SELECT.getCode();

    private final static String BIZ_COUPON_CARD_NAME = "biz_couponCard";

    static {
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-商品对比", Arrays.asList("biz_realNutritionCard"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-营养品", Arrays.asList("biz_productCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-效果不佳", Arrays.asList("biz_realNutritionCard"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-肾功能不全者用药（肝肾功能不全者用药）", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-儿童患者用药", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-老年患者用药", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-孕哺用药", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-过敏人群用药", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-蚕豆病", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-其他", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应-表现", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用药禁忌", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-长期用药安全性", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应-处理", Arrays.asList("biz_realNutritionCard"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-有效性-效果不佳", Arrays.asList("biz_realNutritionCard"));


        // 自定义的bizCode或者业务转换的code
        BIZ_CODE_ACTION_CODE_MAP.put(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode(), Arrays.asList("guess_trace_ask", "biz_productCard"));
        BIZ_CODE_ACTION_CODE_MAP.put(ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode(), Arrays.asList("guess_trace_ask"));
        BIZ_CODE_ACTION_CODE_MAP.put("default_actionCode", Arrays.asList("guess_trace_ask"));
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega run binding:{}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        boolean executeFinish = false;
        try {
            Map<String, Object> chatKeyWords = processContext.get(RobotConstants.CHAT_KEY_WORDS);
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega.run chatKeyWords:{}", JsonUtil.toJSONString(chatKeyWords));
            if (MapUtil.isEmpty(chatKeyWords)) {
                chatKeyWords = new HashMap<>();
            }
            Map intentMap = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            if (MapUtil.isEmpty(intentMap)) {
                intentMap = new HashMap();
            }
            // 提取意图
            String intent = (String) intentMap.get("intent");
            String subcommand = (String) intentMap.get("subcommand");
            String intentSubcommand = (String) intentMap.get("intentSubcommand");
            if (StringUtil.isBlank(intentSubcommand)) {
                intentSubcommand = intent + "_" + subcommand;
            }

            // 怎么挑biz处理
            JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
            String bizCode = null;
            if (Objects.nonNull(customBiz)) {
                bizCode = customBiz.getString("bizCode");
            }
            if (StringUtil.isBlank(bizCode)) {
                bizCode = listener.getCustomJsonDataVariable("bizCode", String.class);
            }
            List<String> actionCodeList = new ArrayList<>();

            //怎么挑处理
            executeFinish = handleGiftSelectAction(bizCode, chatKeyWords, customBiz, actionCodeList);
            if(!executeFinish){
                List<String> compResult = processContext.getCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY, List.class);
                if(Objects.nonNull(compResult)){
                    actionCodeList.addAll(compResult);
                    executeFinish = true;
                }
            }
            // 如果还没结束，则根据bizCode获取自定义的
            if (!executeFinish) {
                if (StringUtil.isNotEmpty(bizCode) && BIZ_CODE_ACTION_CODE_MAP.containsKey(bizCode)) {
                    List<String> bizCodeActionCodeList = BIZ_CODE_ACTION_CODE_MAP.get(bizCode);
                    if (CollectionUtil.isNotEmpty(bizCodeActionCodeList)) {
                        actionCodeList.addAll(bizCodeActionCodeList);
                        executeFinish = true;
                    }
                }
            }
            // 根据意图来处理
            if (!executeFinish && StringUtil.isNotBlank(intentSubcommand)) {
                final List<String> codes = INTENT_ACTION_CODE_MAP.get(intentSubcommand);
                if (CollectionUtil.isNotEmpty(codes)) {
                    actionCodeList.addAll(codes);
                } else {
                    final List<String> codes2 = INTENT_ACTION_CODE_MAP.get(intent);
                    if (CollectionUtil.isNotEmpty(codes2)) {
                        actionCodeList.addAll(codes2);
                    }
                }
                if (CollectionUtil.isNotEmpty(actionCodeList)) {
                    executeFinish = true;
                }
            }
            if (actionCodeList == null) {
                actionCodeList = new ArrayList<>();
            }
            if (!executeFinish && intent.equals("manual_service")) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run manual_service意图流程");
                String urlBiz = HttpUtil.getParamFromUrl(listener.getScreenItemInfo().getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega->urlBiz:{}", urlBiz);
                if ("skuDetail".equals(urlBiz)) {
                    actionCodeList.add("biz_realNutritionCard");
                } else {
                    if (subcommand.equals("真人卡片-营养师") || subcommand.equals("真人卡片-人工")) {
                        actionCodeList.add("biz_realNutritionCard");
                    }
                }
                executeFinish = true;
            }
            String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNum(listener.getScreenItemInfo().getScreenRecordId().toString(), listener.getScreenItemInfo().getPin());
            String inc = jimRedisService.get(turnNumKey);
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega->couponSend,pin={},inc={}", listener.getScreenItemInfo().getPin(), inc);
            if (Objects.equals(inc, "3")) {
                logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega->couponSend，命中优惠券,pin={}", listener.getScreenItemInfo().getPin());
                actionCodeList.add(BIZ_COUPON_CARD_NAME);
            }
            // 如果都没有则添加追问
            if (!executeFinish && BIZ_CODE_ACTION_CODE_MAP.containsKey("default_actionCode")) {
                actionCodeList.addAll(BIZ_CODE_ACTION_CODE_MAP.get("default_actionCode"));
            }
            // 如果还没结束，则根据意图处理
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega.run actionCodeList={}", JsonUtil.toJSONString(actionCodeList));
            // 如果最后也没有，则直接结束流程
            if (CollectionUtil.isNotEmpty(actionCodeList)) {
                processContext.putCompResult(RobotConstants.ACTION_CODE_LIST, actionCodeList);
            } else {
                resultMap.put("isFinish", true);
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega ex", ex);
            resultMap.put("success", false);
        } finally {
            logger.info("RobotChatbotFilterAndHandlerAttachmentFlowNode_172Vega end");
        }
        return resultMap;
    }


    public boolean handleGiftSelectAction(String bizCode, Map<String, Object> chatKeyWords, JSONObject bizCodeObj, List<String> actionCodeList) {
        boolean isFinish = false;
        if (Objects.equals(CUSTOM_FUNC_GIFT_SELECT, bizCode)) {
            if ("Y".equals(chatKeyWords.get("Proceed"))) {
                // 在流程中时，不出追问
                if ("N".equals(chatKeyWords.get("LastRound"))) {
                    actionCodeList.add("biz_giftSelectCueCard");
                    actionCodeList.add("biz_productCard");
                    isFinish = true;
                } else {
                    actionCodeList.add("biz_productCard");
                    actionCodeList.add("guess_trace_ask");
                    isFinish = true;
                }
                // 第一轮不出商卡
                Integer node = bizCodeObj.getInteger("node");
                if (Objects.nonNull(node) && node == 1) {
                    actionCodeList.remove("biz_productCard");
                }
            } else {
                actionCodeList.add("guess_trace_ask");
            }
        }
        return isFinish;
    }
}
