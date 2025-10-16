package com.jd.newnethp.diag.front.center.script.screen.sse._172;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.regex.Pattern;

/**
 * 169- 首意图业务逻辑处理
 */
public class RobotChatBotSseAttachmentRealTimeHandler_172Vega extends SingletonScript {


    private final BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Autowired
    private VegaService vegaService;

    private static final Map<String, List<String>> intentActionCodeMap = new HashMap<>();


    private static final List<String> skuRecommandTextConfigs = new ArrayList<>();
    private static final Map<String, List<String>> attachmentKeyActionCodeMap = new HashMap<>();

    static {
        intentActionCodeMap.put("symptom_consult", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("health_edu", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-剂量频次", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-疗程", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-给药时机", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-给药方法", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-儿童用药", Arrays.asList("biz_healthyRecordLoadingCard"));

        attachmentKeyActionCodeMap.put("use_history",Arrays.asList("biz_chatHistoryLoadingCard"));

        skuRecommandTextConfigs.addAll(Arrays.asList("我已了解您的选品需求，结合您的购物偏好检索京东海量商品库，为您挑选最匹配的商品。\n",
                "已接收到您的需求，我正在分析并结合实时商品数据，为您甄选最匹配的商品推荐清单。\n",
                "我已开始为您定制专属推荐，根据您的需求，从海量商品库中匹配最适合您的优选好物。\n",
                "我正在结合您的需求进行智能商品匹配，从众多优质商品中精选最适合您的产品。\n",
                "嗯嗯，我了解您的商品挑选需求了，结合商品特点和偏好特征，为您定制商品推荐清单。\n",
                "已经启动个性化推荐引擎，正在结合商品特性，为您筛选最匹配的优质商品推荐。\n",
                "我明白您的需求啦，正在通过智能分析引擎，从海量商品库中为您精准匹配商品选择。\n",
                "正在为您进行全方位商品搜索，基于您的选品需求，从京东商品库中筛选最符合的精品。\n",
                "正在为您定制专属推荐方案，结合您的需求，从众多优质商品中精心挑选最适合您的产品。\n",
                "好的，我明白您的需求了，正在分析和检索，从京东海量商品库中为您精选最匹配的商品。\n"));

    }

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        String screenRecordId = null;
        String screenItemId = null;
        String userPin = null;
        String streamChatId = null;
        ChatModelStreamingResponse.Attachment attachment = null;
        Map<String, Object> chatKeyWords = new HashMap<>();
        List<JSONObject> resList = new ArrayList<>();
        try {
            logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega.run binding={}", JsonUtil.toJSONString(binding));
            resultMap.put("success", false);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            if (!binding.hasVariable("attachment")) {
                logger.error("RobotChatBotSseAttachmentRealTimeHandler_172Vega attachment is null");
                return resultMap;
            }
            screenRecordId = String.valueOf(listener.getScreenItemInfo().getScreenRecordId());
            screenItemId = String.valueOf(listener.getScreenItemInfo().getScreenItemId());
            userPin = listener.getScreenItemInfo().getPin();
            streamChatId = listener.getStreamChatId();
            attachment = (ChatModelStreamingResponse.Attachment) binding.getVariable("attachment");
            logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega attachment ==>{}", JsonUtil.toJSONString(attachment));
            if (Objects.isNull(attachment)) {
                return resultMap;
            }
            //算法业务节点，命中导购意图调用搜索接口，营养师
            if (attachment.getType().equals("sku_recommend")) {
                JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
                if (contentJson.containsKey("execute_source")) {
                    List<String> strings = JsonUtil.parseArray(contentJson.getString("execute_source"), String.class);
                    if (!strings.isEmpty() && strings.contains("nethp")) {
                        Collections.shuffle(skuRecommandTextConfigs);
                        logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega skuRecommandTextConfigs msg==>{}", skuRecommandTextConfigs.get(0));
                        listener.onLLmTextEvent(skuRecommandTextConfigs.get(0));
                    }
                }
            }
            if (attachment.getType().equals("single_intent")) {
                List<BusinessAttachment> intentAttachmentList = getIntentAttachmentList(attachment, chatKeyWords);
                logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega intentAttachmentList ==>{}", JsonUtil.toJSONString(intentAttachmentList));
                logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega chatKeyWords ==>{}", JsonUtil.toJSONString(chatKeyWords));
                if (CollectionUtil.isEmpty(intentAttachmentList)) {
                    return resultMap;
                }
                if (intentAttachmentList.stream().anyMatch(a -> a.getNewIntentWithCommand().equals("service_consult_客服服务"))) {
                    if (Pattern.compile("正品|真品|保真").matcher(listener.getParam().getQuery().getContent()).find()) {
                        listener.onLLmEvaluateTextEvent("京东所售商品都是经过严格把关，由正规渠道采购，均是全新（夺宝岛商品除外）正品行货，商品出库时也会按照要求发货，我们对产品的品质非常重视，还请您放心哦。", false);
                        //客服正品意图修改固定话术
                        resultMap.put("isFinish", true);
                        return resultMap;
                    }
                }
                for (BusinessAttachment businessAttachment : intentAttachmentList) {
                    // 处理逻辑
                    handlerIntentAttachmentBusiness(listener, businessAttachment, chatKeyWords, resList);
                }
                resultMap.put("success", true);
            }
            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatBotSseAttachmentRealTimeHandler_172Vega ex", ex);
            return resultMap;
        } finally {
            Map<String, Object> monitorParams = new HashMap<>();
            monitorParams.put("result", resList);
            monitorParams.put("attachmentList", attachment);
            monitorParams.put("chatKeyWords", chatKeyWords);
            monitorParams.put("streamChatId", streamChatId);
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("RobotChatBotSseSingleIntentBusiness_169Vega.run")
                    .businessData(monitorParams)
                    .orderId(screenRecordId)
                    .diagId(screenItemId)
                    .traceId(PfinderContext.getInstance().traceId())
                    .userPin(userPin)
                    .businessQuota("模型首意图逻辑处理返回").level("1").build());
        }
    }

    private void handlerIntentAttachmentBusiness(ChatbotStreamEventSourceListener listener, BusinessAttachment businessAttachment, Map<String, Object> chatKeyWords, List<JSONObject> resList) {
        String actionCode = businessAttachment.getActionCode();
        String streamChatId = listener.getStreamChatId();
        logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega.handlerIntentAttachmentBusiness==>streamChatId={},actionCode={}", streamChatId, actionCode);
        // 将康档案选择患者卡
        if (Objects.equals(actionCode, "biz_healthyRecordLoadingCard")) {
            JSONObject jsonObject = buildHealthyRecordLoadingCard(chatKeyWords, listener);
            if (Objects.nonNull(jsonObject)) {
                resList.add(jsonObject);
            }
            logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega.handlerIntentAttachmentBusiness biz_healthyRecordLoadingCard over");
        }
        // 应用历史总结
        if (Objects.equals(actionCode, "biz_chatHistoryLoadingCard")) {
            if(chatKeyWords.containsKey("use_history") && "1".equals(chatKeyWords.get("use_history").toString())) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("code", "loading");
                jsonObject.put("position", "process");
                Map<String, Object> wordsMap = new HashMap<>();
                wordsMap.put("text", "正在回顾对话记录");
                wordsMap.put("processText", "关联");
                jsonObject.put("data", wordsMap);
                resList.add(jsonObject);
                logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega.handlerIntentAttachmentBusiness biz_chatHistoryLoadingCard over");
            }
        }
        if (CollectionUtil.isNotEmpty(resList)) {
            for (JSONObject jsonObject : resList) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    logger.error("RobotChatBotSseAttachmentRealTimeHandler_172Vega.handlerIntentAttachmentBusiness==>thread exception", e);
                }
            }
        }
    }
    /**
     * 构建健康档案选择卡
     *
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private JSONObject buildHealthyRecordLoadingCard(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        String userPin = listener.getScreenItemInfo().getPin();
        boolean havePatientIds = chatKeyWords.containsKey("patient_id");
        if (!havePatientIds) {
            return null;
        }
        List<Long> patientIds = (List<Long>) chatKeyWords.getOrDefault("patient_id", new ArrayList<>());
        if (CollectionUtil.isEmpty(patientIds)) {
            return null;
        }
        Long patientId = patientIds.get(0);
        Map<String, Object> fassMap = new HashMap<>();
        fassMap.put("patient_id", patientId);
        fassMap.put("userPin", userPin);
        Object object = vegaService.executeScript("RobotBuildHealthyRecordLoadingAttachment", fassMap);

        if (Objects.isNull(object)) {
            return null;
        }
        return (JSONObject) object;

    }


    private List<BusinessAttachment> getIntentAttachmentList(ChatModelStreamingResponse.Attachment attachment, Map<String, Object> chatKeyWords) {
        if (StringUtil.isBlank(attachment.getContent())) {
            return new ArrayList<>();
        }
        JSONObject jsonObject = (JSONObject) JSON.parseArray(attachment.getContent()).get(0);
        extractedKeywords(chatKeyWords, jsonObject);
        final JSONArray intentArray = jsonObject.getJSONArray("intent");
        if (CollectionUtil.isEmpty(intentArray)) {
            return null;
        }
        String intent = (String) intentArray.get(0);
        String subcommand = jsonObject.getString("subcommand");
        String newIntentAttachment = intent + "_" + subcommand;
        List<String> actionCodes = new ArrayList<>();
        if(intentActionCodeMap.containsKey(newIntentAttachment)) {
            actionCodes.addAll(intentActionCodeMap.get(newIntentAttachment));
        }
        if (CollectionUtils.isEmpty(actionCodes)) {
            actionCodes.addAll(intentActionCodeMap.getOrDefault(intent, new ArrayList<>()));
        }
        logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega.getIntentAttachmentList attachmentKeyActionCodeMap:{}", JsonUtil.toJSONString(attachmentKeyActionCodeMap));
        if(Objects.nonNull(chatKeyWords)){
            for (Map.Entry<String, Object> keyword : chatKeyWords.entrySet()) {
                if(attachmentKeyActionCodeMap.containsKey(keyword.getKey())){
                    logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega.getIntentAttachmentList keyword:{}", keyword.getKey());
                    logger.info("RobotChatBotSseAttachmentRealTimeHandler_172Vega.getIntentAttachmentList actionCodes:{}", JsonUtil.toJSONString(actionCodes));
                    List<String> strings = attachmentKeyActionCodeMap.get(keyword.getKey());
                    if(CollectionUtil.isNotEmpty(strings)) {
                        actionCodes.addAll(strings);
                    }
                }
            }
        }
        List<BusinessAttachment> attachmentList = new ArrayList<>();
        for (String actionCode : actionCodes) {
            if(attachmentList.stream().anyMatch(att->att.getActionCode().equals(actionCode))){
                continue;
            }
            BusinessAttachment businessAttachment = new BusinessAttachment();
            businessAttachment.setType(attachment.getType());
            businessAttachment.setNewIntentWithCommand(newIntentAttachment);
            businessAttachment.setIntent(intent);
            businessAttachment.setSubcommand(subcommand);
            businessAttachment.setActionCode(actionCode);
            businessAttachment.setContent(attachment.getContent());
            attachmentList.add(businessAttachment);
        }
        return attachmentList;
    }
    private void extractedKeywords(Map<String, Object> chatKeyWords, JSONObject jsonObject) {
        if (Objects.isNull(jsonObject)) {
            return;
        }
        // 问诊记录Id
        if (jsonObject.containsKey("patient_id")) {
            final JSONArray patient_ids = jsonObject.getJSONArray("patient_id");
            if (CollectionUtil.isNotEmpty(patient_ids)) {
                chatKeyWords.put("patient_id", patient_ids);
            }
        }
        //算法返回使用历史标识
        if (jsonObject.containsKey("use_history")) {
            chatKeyWords.put("use_history", jsonObject.getString("use_history"));
        }
    }
}
