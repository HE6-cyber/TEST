package com.jd.newnethp.diag.front.center.script.screen.sse._178;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 169- 首意图业务逻辑处理
 */
public class RobotChatBotSseAttachmentRealTimeHandler_178Vega extends SingletonScript {


    private final BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Autowired
    private VegaService vegaService;

    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;

    private static final Map<String, List<String>> intentActionCodeMap = new HashMap<>();
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;

    private static final List<String> skuRecommandTextConfigs = new ArrayList<>();
    //算法single_intent返回的entrance_source值对应的卡片配置
    private static final Map<String, List<String>> singleIntentEntranceSourceActionCodeMap = new HashMap<>();

    static {
        intentActionCodeMap.put("symptom_consult", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("health_edu", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-剂量频次", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-疗程", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-给药时机", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-给药方法", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("product_info_consult_合理用药-用法用量-儿童用药", Arrays.asList("biz_healthyRecordLoadingCard"));

        singleIntentEntranceSourceActionCodeMap.put("5",Arrays.asList("biz_tongueToolLoadingCard"));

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
            logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega.run binding={}", JsonUtil.toJSONString(binding));
            resultMap.put("success", false);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            if (!binding.hasVariable("attachment")) {
                logger.error("RobotChatBotSseAttachmentRealTimeHandler_178Vega attachment is null");
                return resultMap;
            }
            screenRecordId = String.valueOf(listener.getScreenItemInfo().getScreenRecordId());
            screenItemId = String.valueOf(listener.getScreenItemInfo().getScreenItemId());
            userPin = listener.getScreenItemInfo().getPin();
            streamChatId = listener.getStreamChatId();
            attachment = (ChatModelStreamingResponse.Attachment) binding.getVariable("attachment");
            logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega attachment ==>{}", JsonUtil.toJSONString(attachment));
            if (Objects.isNull(attachment)) {
                return resultMap;
            }
            extractedKeywords(chatKeyWords, attachment);
            //算法业务节点，命中导购意图调用搜索接口，营养师
            if (attachment.getType().equals("sku_recommend")) {
                JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
                if (contentJson.containsKey("execute_source")) {
                    List<String> strings = JsonUtil.parseArray(contentJson.getString("execute_source"), String.class);
                    if (!strings.isEmpty() && strings.contains("nethp")) {
                        Collections.shuffle(skuRecommandTextConfigs);
                        logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega skuRecommandTextConfigs msg==>{}", skuRecommandTextConfigs.get(0));
                        listener.onLLmTextEvent(skuRecommandTextConfigs.get(0));
                    }
                }
            }
            if (attachment.getType().equals("tongue_json_result")) {
                //异步调用模型，生成舌诊推荐结果
                asyncGenerateTongueResult(listener,chatKeyWords);
                return resultMap;
            }

            if (attachment.getType().equals("single_intent")) {
                //判断entrance_source=5，node=1,进入舌诊，发送舌诊入口卡片;resultMap添加isFinish=true;
                if(chatKeyWords.containsKey("entrance_source") && "5".equals(chatKeyWords.get("entrance_source").toString())) {
                    if (chatKeyWords.containsKey("node") && "1".equals(chatKeyWords.get("node").toString())) {
                        tongueLoadingOut(chatKeyWords, listener);
                        resultMap.put("isFinish", true);
                        return resultMap;
                    }
                }
                List<BusinessAttachment> intentAttachmentList = getIntentAttachmentList(attachment, chatKeyWords);
                logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega intentAttachmentList ==>{}", JsonUtil.toJSONString(intentAttachmentList));
                logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega chatKeyWords ==>{}", JsonUtil.toJSONString(chatKeyWords));
                if (CollectionUtil.isEmpty(intentAttachmentList)) {
                    return resultMap;
                }
                for (BusinessAttachment businessAttachment : intentAttachmentList) {
                    // 处理逻辑
                    handlerIntentAttachmentBusiness(listener, businessAttachment, chatKeyWords, resList, resultMap);
                }
            }
            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatBotSseAttachmentRealTimeHandler_178Vega ex", ex);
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


    private void asyncGenerateTongueResult(ChatbotStreamEventSourceListener listener, Map<String, Object> chatKeyWords) {
        if (MapUtils.isEmpty(chatKeyWords) || !chatKeyWords.containsKey("tcm_Tongue_Constitution_Identification")) {
            return;
        }
        //构造舌诊结果标题
        JSONObject tongueTitleCard = new JSONObject();
        JSONObject tongueTitleCardData =new JSONObject();
        tongueTitleCardData.put("title","您的中医体质报告");
        tongueTitleCard.put("data",tongueTitleCardData);
        tongueTitleCard.put("code", "00010284");
        tongueTitleCard.put("position", "prefix");
        listener.onTokenAfterAttachmentEvent(Collections.singletonList(tongueTitleCard));

        String query = chatKeyWords.get("tcm_Tongue_Constitution_Identification").toString();
        List<JSONObject> shanheApps = new ArrayList<>();
        JSONObject tea = new JSONObject();
        tea.put("appId", 655);
        tea.put("appToken", "48627649FC245D31259A1A0C2F62197C");
        tea.put("key", "tongueTea");
        shanheApps.add(tea);
        JSONObject medicine = new JSONObject();
        medicine.put("appId", 656);
        medicine.put("appToken", "D0C0BF7FC79CC061D4C683AF87FAEDA2");
        medicine.put("key", "tongueMedicine");
        shanheApps.add(medicine);
        JSONObject paste = new JSONObject();
        paste.put("appId", 657);
        paste.put("appToken", "4DFABA15C6E31C016844C7516F0202DE");
        paste.put("key", "tonguePaste");
        shanheApps.add(paste);
        logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega asyncGenerateTongueResult run, shanheApps:{}", JsonUtil.toJSONString(shanheApps));
        shanheApps.forEach(shanheApp->{
            //发起3个模型调用，生成体质推荐内容
            CompletableFuture.runAsync(() -> {
                logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega asyncGenerateTongueResult run, shanheApp:{}", JsonUtil.toJSONString(shanheApp));
                ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
                completionsRequest.setAppId(shanheApp.getLong("appId"));
                completionsRequest.setAppToken(shanheApp.getString("appToken"));
                completionsRequest.setQuery(query);
                ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
                logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega asyncGenerateTongueResult run, shanheApp result:{}", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
                if (Objects.nonNull(shanHeLlmCompletionsDto) && CollectionUtil.isNotEmpty(shanHeLlmCompletionsDto.getChoices())) {
                    if (Objects.nonNull(shanHeLlmCompletionsDto.getChoices().get(0).getMessage())) {
                        String content = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                        if (StringUtil.isNotEmpty(content)) {
                            Pattern pattern = Pattern.compile("```json\\s+(.*?)\\s+```", Pattern.DOTALL);
                            Matcher matcher = pattern.matcher(content);
                            if (matcher.find()) {
                                // 提取JSON代码部分
                                content = matcher.group(1);
                            }
                            JSONObject questionObj = JsonUtil.parseObject(content);
                            if (Objects.nonNull(questionObj) && !questionObj.isEmpty()) {
                                listener.putVariable(shanheApp.getString("key"),content);
                                logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega asyncGenerateTongueResult run, shanheApp:{},content:{}", JsonUtil.toJSONString(shanheApp),content);
                            }
                        }
                    }
                }
            }, streamChatThreadPoolTaskExecutor).exceptionally(e -> {
                logger.error("RobotChatBotSseAttachmentRealTimeHandler_178Vega asyncGenerateTongueResult error", e);
                Profiler.businessAlarm("CUSTOM_UMP_KYE_RobotChatBotSseAttachmentRealTimeHandler_178_asyncGenerateTongueResult", String.format("RobotChatBotSseAttachmentRealTimeHandler_178Vega asyncGenerateTongueResult error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                return null;
            });
        });

    }
    private void tongueLoadingOut(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
            listener.onLLmEvaluateTextEvent("好的，请您拍摄舌头，我来为您看舌象辩证。",false);
            Map<String, Object> bizData = new HashMap<>();
            bizData.put("bizCode", "tongueImgDetection");
            bizData.put("node", "2");
            Map<String,Object> tongueCard = new HashMap<>();
            tongueCard.put("text","点击测体质");
            tongueCard.put("jumpUrl","");
            tongueCard.put("type","sendImg");
            tongueCard.put("takePhotoUrl","https://laputa.jd.com/aiCapture/pages/index/index?fid=index&takeType=tongueDiagnosis&showTabNum=1");
            tongueCard.put("customBiz",bizData);

            JSONObject cardObj = new JSONObject();
            cardObj.put("data", Collections.singletonList(tongueCard));
            cardObj.put("position", "list");
            cardObj.put("code", "00010277");
            cardObj.put("nativeId", "00010277");
            listener.onAttachmentEvent(Collections.singletonList(cardObj));
    }

    private void handlerIntentAttachmentBusiness(ChatbotStreamEventSourceListener listener, BusinessAttachment businessAttachment, Map<String, Object> chatKeyWords, List<JSONObject> resList,Map<String, Object> resultMap) {
        String actionCode = businessAttachment.getActionCode();
        String streamChatId = listener.getStreamChatId();
        logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega.handlerIntentAttachmentBusiness==>streamChatId={},actionCode={}", streamChatId, actionCode);
        // 将康档案选择患者卡
        if (Objects.equals(actionCode, "biz_healthyRecordLoadingCard")) {
            JSONObject jsonObject = buildHealthyRecordLoadingCard(chatKeyWords, listener);
            if (Objects.nonNull(jsonObject)) {
                resList.add(jsonObject);
            }
            logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega.handlerIntentAttachmentBusiness biz_healthyRecordLoadingCard over");
        }
        //判断bizCode=tongueImgDetection and node=2 输出 "解读  正在撰写详细报告"
        if (Objects.equals(actionCode, "biz_tongueToolLoadingCard")) {
            if(chatKeyWords.containsKey("node") && "2".equals(chatKeyWords.get("node").toString())) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("code", "loading");
                jsonObject.put("position", "process");
                Map<String, Object> wordsMap = new HashMap<>();
                wordsMap.put("text", "正在撰写详细报告");
                wordsMap.put("processText", "解读");
                jsonObject.put("data", wordsMap);
                resList.add(jsonObject);
                logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega.handlerIntentAttachmentBusiness biz_tongueToolLoadingCard over");
            }
        }
        if (CollectionUtil.isNotEmpty(resList)) {
            for (JSONObject jsonObject : resList) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    logger.error("RobotChatBotSseAttachmentRealTimeHandler_178Vega.handlerIntentAttachmentBusiness==>thread exception", e);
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
        logger.info("RobotChatBotSseAttachmentRealTimeHandler_178Vega.getIntentAttachmentList attachmentKeyActionCodeMap:{}", JsonUtil.toJSONString(singleIntentEntranceSourceActionCodeMap));
        if(Objects.nonNull(chatKeyWords) && chatKeyWords.containsKey("entrance_source")){
            if(singleIntentEntranceSourceActionCodeMap.containsKey(chatKeyWords.get("entrance_source").toString())){
                List<String> strings = singleIntentEntranceSourceActionCodeMap.get(chatKeyWords.get("entrance_source").toString());
                if(CollectionUtil.isNotEmpty(strings)) {
                    actionCodes.addAll(strings);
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
    private void extractedKeywords(Map<String, Object> chatKeyWords, ChatModelStreamingResponse.Attachment attachment) {
        JSONArray contentArr = JSON.parseArray(attachment.getContent());
        if(CollectionUtil.isEmpty(contentArr)){
            return;
        }
        JSONObject jsonObject = contentArr.getJSONObject(0);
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
        //算法返回业务标识，舌诊=5
        if (jsonObject.containsKey("entrance_source")) {
            JSONArray jsonArray = jsonObject.getJSONArray("entrance_source");
            if (CollectionUtil.isNotEmpty(jsonArray)){
                chatKeyWords.put("entrance_source", jsonArray.get(0));
            }
        }
        if (jsonObject.containsKey("node")) {
            JSONArray jsonArray = jsonObject.getJSONArray("node");
            if (CollectionUtil.isNotEmpty(jsonArray)){
                chatKeyWords.put("node", jsonArray.get(0));
            }
        }
        if (jsonObject.containsKey("tcm_Tongue_Constitution_Identification")) {
            String tcmTongueConstitutionIdentification = jsonObject.getString("tcm_Tongue_Constitution_Identification");
            if (StringUtil.isNotEmpty(tcmTongueConstitutionIdentification)){
                chatKeyWords.put("tcm_Tongue_Constitution_Identification", tcmTongueConstitutionIdentification);
            }
        }

    }
}
