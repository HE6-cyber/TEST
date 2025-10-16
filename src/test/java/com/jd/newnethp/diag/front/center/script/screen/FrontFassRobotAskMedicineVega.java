package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ScreenRecordSessionParam;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 对话机器人看病买药问药品脚本
 * @date 2024/11/25 15:52
 */
public class FrontFassRobotAskMedicineVega extends SingletonScript {

    private ChatMessage chatMessage;

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private RedisLock redisLock;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 健康大模型网关地址
     */
    private final String JDH_MODEL_GATEWAY_URL = "/biz/rest";
    /**
     * 健康大模型网关地址，仅透传场景使用
     */
    private final String JDH_AI_GATEWAY_URL = "/biz/router";
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    /**
     * 问药品，浏览sku类目配置信息
     */
    private static final String drugQuestionsSkuCategory = "[{\"white_cid1\": [13314]}]";
    /**
     * 问药品默认配置
     */
    private static final List<Map<String, Object>> drugQuestions = new ArrayList<>();

    static {

        drugQuestions.add(new HashMap<String, Object>() {{
            put("text", "司美格鲁肽怎么用？");
            put("highlight", Collections.singleton("司美格鲁肽"));
        }});
        drugQuestions.add(new HashMap<String, Object>() {{
            put("text", "米诺地尔多久见效？");
            put("highlight", Collections.singleton("米诺地尔"));
        }});
        drugQuestions.add(new HashMap<String, Object>() {{
            put("text", "发热可以吃布洛芬吗？");
            put("highlight", Collections.singleton("布洛芬"));
        }});
        drugQuestions.add(new HashMap<String, Object>() {{
            put("text", "乳酸菌素片能长期服用吗？");
            put("highlight", Collections.singleton("乳酸菌素片"));
        }});
        drugQuestions.add(new HashMap<String, Object>() {{
            put("text", "阿莫西林有什么副作用？");
            put("highlight", Collections.singleton("阿莫西林"));
        }});
        drugQuestions.add(new HashMap<String, Object>() {{
            put("text", "玻璃酸钠滴眼液需要用多久？");
            put("highlight", Collections.singleton("玻璃酸钠滴眼液"));
        }});
        drugQuestions.add(new HashMap<String, Object>() {{
            put("text", "阿达帕林凝胶可以治疗什么？");
            put("highlight", Collections.singleton("阿达帕林凝胶"));
        }});
    }


    @Override
    public Object run(Binding binding) {

        JSONObject result = new JSONObject();
        logger.info("FrontFassRobotAskMedicineVega -> run:{}", JSON.toJSONString(binding));
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        if (Objects.isNull(screenRecordIdObj)) {
            logger.error("FrontFassRobotAskMedicineVega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 页面来源  开屏： openScreen   IM: im
        String sourcePage = (String) binding.getVariable("sourcePage");
        logger.info("FrontFassRobotAskMedicineVega -> run sourcePage:{}", sourcePage);
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("FrontFassRobotAskMedicineVega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String) pinObj;
        Long recordId = (Long) screenRecordIdObj;

        //加锁
        String lockKey = "front_fass_robot_ask_medicine_" + userPin;
        try {
            final boolean lock = redisLock.tryLock(lockKey, PfinderContext.getInstance().traceId(), 1, TimeUnit.MINUTES);
            if (!lock) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
            final String str = jimRedisService.get(cacheKey);
            if (StringUtil.isBlank(str)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            final ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);


            ScreenRecordSessionParam recordSessionParam = new ScreenRecordSessionParam();
            recordSessionParam.setScreenRecordId(Long.parseLong(recordId.toString()));
            recordSessionParam.setUserPin(userPin);
            recordSessionParam.setScreenItemId(screenItemInfo.getScreenItemId());
            recordSessionParam.setChatBotPin(screenItemInfo.getChatBotPin());
            recordSessionParam.setRobotSceneFlag(screenItemInfo.getRobotSceneFlag());
            screenToolService.startRecordSession(recordSessionParam);

            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            // 如果是开屏，则强制推送新的卡片
            if (Objects.equals(sourcePage, "openScreen")) {
                sendNewAskMedicineCard(sceneCode, recordId, screenItemInfo);
            } else {
                final Boolean isAskMedicineCard = checkLastMsgIsAskMedicineCard(screenItemInfo);
                logger.info("FrontFassRobotAskMedicineVega -> run | isAskMedicineCard:{}", isAskMedicineCard);

                if (isAskMedicineCard) {
                    //是
                    //更新卡片内容
                    final JSONObject jsonObject = getQuestionCards(screenItemInfo.getPin(), sceneCode, screenItemInfo);
                    screenToolService.updateChatMsg(recordId, chatMessage.getMid(), userPin, jsonObject);
                } else {
                    //否
                    //1.新建算法chat_code
                    sendNewAskMedicineCard(userPin, recordId, screenItemInfo);
                }
            }

        } catch (Throwable throwable) {
            logger.error("FrontFassRobotAskMedicineVega -> run | throwable", throwable);
            result.put("isSuccess", Boolean.FALSE);
            return result;
        } finally {
            redisLock.unLock(lockKey, PfinderContext.getInstance().traceId());
        }

        return null;
    }


    private void sendNewAskMedicineCard(String sceneCode, Long recordId, ScreenItemInfo screenItemInfo) {
        //2.发送欢迎语
        sendGreetingMsg(recordId, screenItemInfo);

        //3.发送药品查查卡片
        sendAskMedicineCard(screenItemInfo, sceneCode);
    }

    private void sendGreetingMsg(Long recordId, ScreenItemInfo screenItemInfo) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", "Hi，药品不知道怎么吃？需要注意什么？有哪些副作用？，有任何用药问题都可以问我！");
        jsonObject.put("screenRecordId", recordId);
        jsonObject.put("isEvaluation", false);
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("isError", false);
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }

    private void sendAskMedicineCard(ScreenItemInfo screenItemInfo, String sceneCode) {

        final JSONObject questionCards = getQuestionCards(screenItemInfo.getPin(), sceneCode, screenItemInfo);
        if (MapUtils.isEmpty(questionCards)) {
            return;
        }
        DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(questionCards);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
    }


    private Boolean checkLastMsgIsAskMedicineCard(ScreenItemInfo itemInfo) {
        //判断最后一条是不是开启新话题系统消息，如果是，则直接返回false
        QueryMsgParam queryMsgParam = new QueryMsgParam();
        queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
        queryMsgParam.setPin(itemInfo.getPin());
        queryMsgParam.setSid(itemInfo.getSid());
        //30分钟
        long endTime = System.currentTimeMillis();
        long startTime = endTime - 60 * 30 * 1000;
        queryMsgParam.setStartTime(startTime);
        queryMsgParam.setEndTime(endTime);
        List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
        if (CollectionUtil.isNotEmpty(chatMessages)) {
            //last message
            ChatMessage chatMessage = chatMessages.get(0);

            final String type = chatMessage.getBody().getType();
            if (!Objects.equals(type, "template2")) {
                return false;
            }

            final String nativeId = chatMessage.getBody().getTemplate().getNativeId();
            if (!Objects.equals(nativeId, "00010215")) {
                return false;
            }
            this.setChatMessage(chatMessage);
            return true;
        }
        return false;
    }


    private JSONObject getQuestionCards(String pin, String sceneCode, ScreenItemInfo screenItemInfo) {
        List<JSONObject> drugSkuCategory = JsonUtil.parseArray(drugQuestionsSkuCategory, JSONObject.class);
        Map<String, List<JSONObject>> skuCategoryMaps = new HashMap<>();
        skuCategoryMaps.put("drugQuestion", drugSkuCategory);
        Map<String, List<String>> skuHistoryMap = screenToolService.getProductIdBrowseHistory(pin, skuCategoryMaps, 5);
        logger.info("FrontFassRobotAskMedicineVega --> getQuestionCards skuHistoryMap:{}", JsonUtil.toJSONString(skuHistoryMap));

        JSONObject card = new JSONObject();
        List<Map> drugItems = getCardQuestions(pin, sceneCode, skuHistoryMap.get("drugQuestion"));
        logger.info("FrontFassRobotAskMedicineVega --> getQuestionCards drugItems:{}", JsonUtil.toJSONString(drugItems));
        if (drugItems.size() < 3) {
            Collections.shuffle(drugQuestions);
            drugItems.addAll(drugQuestions.subList(0, 3 - drugItems.size()));
        }

        JSONObject templateData = new JSONObject();

        JSONObject head = new JSONObject();
        head.put("title", "查查药品");
        head.put("subTitle", "药品不知道怎么吃，帮您科学合理用药");

        JSONObject content = new JSONObject();
        for (Map drugItem : drugItems) {
            drugItem.put("clickType", "event");
            drugItem.put("highlightColor", "00b4c4");
        }
        content.put("healthList", drugItems);

        templateData.put("header", head);
        templateData.put("content", content);


        card.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        card.put("msgType", "template2");
        card.put("nativeId", "00010215");
        card.put("templateData", templateData);
        card.put("chatbotMsg", true);


        return card;
    }

    @NotNull
    private List<Map> getCardQuestions(String pin, String sceneCode, List<String> skuList) {
        List<Map> items = new ArrayList<>();
        List<String> drugQuestion = new ArrayList<>(getAiGuessAskResult(pin, sceneCode, skuList));
        if (CollectionUtil.isEmpty(drugQuestion)) {
            return items;
        }
        Collections.shuffle(drugQuestion);
        if (drugQuestion.size() > 3) {
            drugQuestion = drugQuestion.subList(0, 3);
        }
        Map<String, List<String>> drugRichQuestion = getNerWords(drugQuestion);
        logger.info("FrontFassRobotAskMedicineVega -> getCardQuestions drugRichQuestion:{}", JSON.toJSONString(drugRichQuestion));

        for (String ques : drugQuestion) {
            Map quesMap = new HashMap();
            quesMap.put("text", ques);
            if (MapUtils.isNotEmpty(drugRichQuestion) && drugRichQuestion.containsKey(ques)) {
                List<String> newWords = drugRichQuestion.get(ques);
                if (CollectionUtil.isNotEmpty(newWords)) {
                    //超过70%不高亮
                    for (String newWord : newWords) {
                        if (ques.length() * 0.7 >= newWord.length()) {
                            quesMap.put("highlight", Collections.singleton(newWord));
                            break;
                        }
                    }
                }
            }
            items.add(quesMap);
        }
        return items;
    }


    private Map<String, List<String>> getNerWords(List<String> inputs) {
        Map<String, List<String>> result = new HashMap<>();
        if (CollectionUtil.isNotEmpty(inputs)) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
            jsonObject.put("method", "jdh.llm.ner");
            JSONObject parameter = new JSONObject();
            parameter.put("data", inputs);
            parameter.put("source", "string");
            parameter.put("businessId", "string");
            parameter.put("useRule", true);
            jsonObject.put("parameter", parameter);
            String httpResult = sendAiRequest(propertyUtil.getJdh_model_gateway_url() + JDH_AI_GATEWAY_URL, jsonObject.toJSONString(), 300);
            List<List<String>> lists = parseNerResponse(httpResult);
            if (CollectionUtil.isNotEmpty(lists) && lists.size() == inputs.size()) {
                for (int i = 0; i < inputs.size(); i++) {
                    result.put(inputs.get(i), lists.get(i));
                }
            }
        }
        return result;
    }


    private List<List<String>> parseNerResponse(String response) {
        List<List<String>> result = new ArrayList<>();
        try {
            JSONObject aiResObj = JsonUtil.parseObject(response);
            if (aiResObj.containsKey("code") && aiResObj.getInteger("code") == 0 && aiResObj.containsKey("data")) {
                if (Objects.nonNull(aiResObj.get("data"))) {
                    JSONArray datas = aiResObj.getJSONObject("data").getJSONArray("data");
                    if (CollectionUtil.isNotEmpty(datas)) {
                        for (int i = 0; i < datas.size(); i++) {
                            List<String> wordList = new ArrayList<>();
                            JSONArray wordsArr = datas.getJSONArray(i);
                            if (CollectionUtil.isNotEmpty(wordsArr)) {
                                for (int j = 0; j < wordsArr.size(); j++) {
                                    wordList.add(wordsArr.getJSONObject(j).getString("entityName"));
                                    JSONArray subEntitiesArray = wordsArr.getJSONObject(j).getJSONArray("subEntities");
                                    if (CollectionUtil.isNotEmpty(subEntitiesArray)) {
                                        for (int k = 0; k < subEntitiesArray.size(); k++) {
                                            wordList.add(subEntitiesArray.getJSONObject(k).getString("entityName"));
                                        }
                                    }
                                }
                            }
                            result.add(wordList);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("FrontFassRobotAskMedicineVega-->parseNerResponse error", e);
        }
        return result;
    }


    private List<String> getAiGuessAskResult(String pin, String sceneCode, List<String> skuList) {
        List<String> content = new ArrayList<>();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("model", "Chatbot");
        jsonObject.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
        jsonObject.put("method", "jdh.chatbot.guess.ask");
        jsonObject.put("scene_code", sceneCode);
        JSONObject parameter = new JSONObject();
        if (CollectionUtil.isNotEmpty(skuList)) {
            List<JSONObject> sku_info_list = new ArrayList<>();
            parameter.put("sku_info_list", sku_info_list);
            for (String skuId : skuList) {
                JSONObject skuO = new JSONObject();
                skuO.put("sku_id", skuId);
                sku_info_list.add(skuO);
            }
        }
        parameter.put("pin", pin);
        jsonObject.put("parameter", parameter);
        String httpResult = sendAiRequest(propertyUtil.getJdh_model_gateway_url() + JDH_MODEL_GATEWAY_URL, jsonObject.toJSONString(), 500);
        content = extractContent(httpResult);
        logger.info("FrontFassRobotAskMedicineVega -> 算法返回content:{}", JSON.toJSONString(content));
        return content;
    }


    /**
     * 发起http请求，设置了1s的超时时间
     *
     * @param url
     * @param jsonStr
     * @return
     */
    private String sendAiRequest(String url, String jsonStr, int socketTimeout) {
        logger.info("FrontFassRobotAskMedicineVega -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.ROBOT_ROBOT4GUESSWANTVEGA_GETAIGUESSASKRESULT);
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(200) // 连接超时
                .setConnectionRequestTimeout(200) // 请求超时
                .setSocketTimeout(socketTimeout) // 套接字超时
                .build();
        HttpPost httpPost = new HttpPost(url);
        httpPost.setConfig(requestConfig);

        httpPost.setHeader("Content-type", "application/json;charset=utf-8");
        String reqId = UUID.randomUUID().toString();
        logger.info("FrontFassRobotAskMedicineVega -> sendPostReq.reqId={}",reqId);
        httpPost.setHeader("X-Request-Id", reqId);

        // 设置参数---设置消息实体 也就是携带的数据
        StringEntity entity = new StringEntity(jsonStr, StandardCharsets.UTF_8);
        // 设置编码格式
        entity.setContentEncoding("UTF-8");
        // 发送Json格式的数据请求
        entity.setContentType("application/json");
        // 把请求消息实体塞进去
        httpPost.setEntity(entity);
        // 执行http的post请求
        CloseableHttpResponse httpResponse;
        String result = null;
        try {
            httpResponse = httpClient.execute(httpPost);
            result = EntityUtils.toString(httpResponse.getEntity(), "UTF-8");
            if (httpResponse.getStatusLine().getStatusCode() != 200) {
                logger.warn("FrontFassRobotAskMedicineVega -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("FrontFassRobotAskMedicineVega -> sendPostReq | error", e);
            e.printStackTrace();
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("FrontFassRobotAskMedicineVega -> sendPostReq | result:{}", result);
        return result;
    }


    private List<String> extractContent(String jsonResponse) {
        List<String> result = new ArrayList<>();

        try {
            // 将字符串转换为JSONObject
            JSONObject jsonObject = JSON.parseObject(jsonResponse);
            // 获取choices数组
            JSONArray choices = jsonObject.getJSONArray("choices");
            // 遍历choices数组
            for (int i = 0; i < choices.size(); i++) {
                JSONObject choice = choices.getJSONObject(i);
                JSONObject message = choice.getJSONObject("message");
                JSONArray attachments = message.getJSONArray("attachment");

                // 遍历attachments数组
                for (int j = 0; j < attachments.size(); j++) {
                    JSONObject attachment = attachments.getJSONObject(j);
                    JSONArray contentArray = attachment.getJSONArray("content");

                    // 遍历content数组，并添加到contents列表中
                    for (int k = 0; k < contentArray.size(); k++) {
                        result.add(contentArray.getString(k));
                    }
                }
            }
        } catch (Throwable throwable) {
            logger.info("FrontFassRobotAskMedicineVega -> extractContent | error,throwable", throwable);
        }
        return result;
    }

    public ChatMessage getChatMessage() {
        return chatMessage;
    }

    public void setChatMessage(ChatMessage chatMessage) {
        this.chatMessage = chatMessage;
    }


}
