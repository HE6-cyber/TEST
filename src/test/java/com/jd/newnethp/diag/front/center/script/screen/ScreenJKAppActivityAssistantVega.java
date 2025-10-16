package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.marketing.JdhAIGiftJsfServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.SessionMidParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.marketing.export.client.vo.AIMsgVo;
import com.jdh.marketing.export.client.vo.GiftLabelParam;
import com.jdh.marketing.export.client.vo.QueryAIKeyParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Classname ScreenJKAppActivityAssistantVega
 * @Description 检测工具-健康app活动助手 导购接口文档 https://joyspace.jd.com/pages/ej4SJFuPuxgC3nDJnvm9
 * @Date 2024/1/11 3:45 下午
 * @Created by xuheng
 */
public class ScreenJKAppActivityAssistantVega extends SingletonScript {
    @Autowired
    private ChatStreamResponseTool chatStreamResponseTool;
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;


    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private JimRedisService jimRedisService;


    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JdhAIGiftJsfServiceRpc jdhAIGiftJsfServiceRpc;

    @Value("${ducc-env}")
    private String env;

    @Autowired
    private ImQueryExportRpc imQueryExportRpc;
    private final static int LABEL_TYPE_PERSON=1;
    private final static int LABEL_TYPE_PERSON_LABEL=2;

    /**
     * 消息类型-文本
     */
    private final static int MSG_TYPE_TEXT = 1;

    /**
     * 消息类型-图片
     */
    private final static int MSG_TYPE_CARD = 2;

    /**
     * 消息类型-集合
     */
    private final static int MSG_TYPE_COLLECTION = 3;
    /**
     * 消息类型-猜你想问
     */
    private final static int MSG_TYPE_GUESS_ASK = 5;

    private static Map<String, String> chatStreamUrl_map = new HashMap();
    static {
        chatStreamUrl_map.put("132_yfb", "http://shopping-assistant-chatbot-yfb.jdh.com/api/assistant_chat_stream");
        chatStreamUrl_map.put("132_production", "http://shopping-assistant-chatbot.jdh.com/api/assistant_chat_stream");

        chatStreamUrl_map.put("136_yfb", "http://shopping-assistant-chatbot-yfb.jdh.com/api/assistant_chat_stream");
        chatStreamUrl_map.put("136_production", "http://shopping-assistant-chatbot.jdh.com/api/assistant_chat_stream");
    }

    private static Map<String, String> searchSkuUrl_map = new HashMap();
    static {
        searchSkuUrl_map.put("132_yfb", "http://shopping-assistant-chatbot-yfb.jdh.com/api/jd_search");
        searchSkuUrl_map.put("132_production", "http://shopping-assistant-chatbot.jdh.com/api/jd_search");

        searchSkuUrl_map.put("136_yfb", "http://shopping-assistant-chatbot-yfb.jdh.com/api/jd_search");
        searchSkuUrl_map.put("136_production", "http://shopping-assistant-chatbot.jdh.com/api/jd_search");
    }
    private static Map<String, String> skuCardIconUrl_map = new HashMap();
    static {
        skuCardIconUrl_map.put("132_yfb", "https://storage.360buyimg.com/imgtools/c5f931523b-f460ed90-b996-11ee-b172-811ddb4cbc7b.png");
        skuCardIconUrl_map.put("132_production", "https://storage.360buyimg.com/imgtools/c5f931523b-f460ed90-b996-11ee-b172-811ddb4cbc7b.png");

        skuCardIconUrl_map.put("136_yfb", "https://storage.360buyimg.com/imgtools/c5f931523b-f460ed90-b996-11ee-b172-811ddb4cbc7b.png");
        skuCardIconUrl_map.put("136_production", "https://storage.360buyimg.com/imgtools/c5f931523b-f460ed90-b996-11ee-b172-811ddb4cbc7b.png");
    }

    private static Map<String, String> skuCardTitle_map = new HashMap();
    static {
        skuCardTitle_map.put("132_yfb", "小助手为您精选以下商品");
        skuCardTitle_map.put("132_production", "小助手为您精选以下商品");

        skuCardTitle_map.put("136_yfb", "小助手为您精选以下商品");
        skuCardTitle_map.put("136_production", "小助手为您精选以下商品");
    }

    private static Map<String, String> skuCardDesc_map = new HashMap();
    static {
        skuCardDesc_map.put("132_yfb", "标签选择越多，推荐的礼物越准确");
        skuCardDesc_map.put("132_production", "标签选择越多，推荐的礼物越准确");

        skuCardDesc_map.put("136_yfb", "标签选择越多，推荐的礼物越准确");
        skuCardDesc_map.put("136_production", "标签选择越多，推荐的礼物越准确");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenJKAppActivityAssistantVega-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("ScreenJKAppActivityAssistantVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String streamChatFinish = "";
            if (binding.hasVariable("streamChatFinish")) {
                streamChatFinish = binding.getVariable("streamChatFinish").toString();
            }
            String streamChatShowEnd = "";
            if (binding.hasVariable("streamChatShowEnd")) {
                streamChatShowEnd = binding.getVariable("streamChatShowEnd").toString();
            }
            logger.info("ScreenJKAppActivityAssistantVega.run,streamChatFinish={},streamChatShowEnd={}",streamChatFinish,streamChatShowEnd);
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)){
                sceneCode =(String) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            }
            if (StringUtil.isBlank(sceneCode)) {
                return map;
            }
            //消息体
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            logger.info("ScreenJKAppActivityAssistantVega-->chatMessage={}", JsonUtil.toJSONString(chatMessage));
            if (chatMessage != null) {
                // 判断消息类型 是否是普通对话
                JSONObject customJsonObject = getCustomJsonObject(chatMessage);
                if(isChoosePerson(customJsonObject)) {
                    logger.info("ScreenJKAppActivityAssistantVega--> isChoosePerson customJsonObject={}",JSON.toJSONString(customJsonObject));
                    // 判断消息类型 是否是选择群体
                    // 保存选择用户群体并返回标签（文案+卡片内容+选择标签数量）
                    List chatMsgResult = handleChoosePerson(screenItemInfo, customJsonObject);
                    if(chatMsgResult != null) {
                        map.put("resultAddChatList", chatMsgResult);
                    }
                    return map;
                } else if(isChoosePersonLabel(customJsonObject)) {
                    logger.info("ScreenJKAppActivityAssistantVega--> isChoosePersonLabel customJsonObject={}",JSON.toJSONString(customJsonObject));
                    // 判断消息类型 是否是选择群体标签
                    String input = handleChoosePersonLabels(screenItemInfo,customJsonObject);
                    if(StringUtil.isNotBlank(input)) {
                        streamShopAssistantChat(screenItemInfo, chatMessage, map, sceneCode, input);
                    }
                    return map;
                } else if(isGuessAsk(customJsonObject)){
                    String question = chatMessage.getBody().getContent();
                    logger.info("ScreenJKAppActivityAssistantVega--> isGuessAsk question={},customJsonObject={}",question,JSON.toJSONString(customJsonObject));
                    if(StringUtil.isNotBlank(question)) {
                        streamShopAssistantChat(screenItemInfo, chatMessage, map, sceneCode, question);
                    }
                    return map;
                } else {
                    logger.info("ScreenJKAppActivityAssistantVega-->streamChat={}", JsonUtil.toJSONString(binding));
                    // 如果消息是普通对话 开启流式消息
                    streamChat(screenItemInfo, chatMessage, map, sceneCode);
                }

            } else if (StringUtil.isNotBlank(streamChatFinish)||StringUtil.isNotBlank(streamChatShowEnd)) {
                logger.info("ScreenJKAppActivityAssistantVega--> streamEnd streamChatFinish={},streamChatShowEnd={}",streamChatFinish,streamChatShowEnd);
                String shopAssistantInput = jimRedisService.get("screenTool_AIHealth_ShopAssistant_" + (StringUtil.isNotBlank(streamChatFinish)?streamChatFinish:streamChatShowEnd));;
                if(StringUtils.isNotBlank(shopAssistantInput)) {
                    // 如果是导购结束消息
                    recommend(screenItemInfo, streamChatFinish, streamChatShowEnd, shopAssistantInput, sceneCode);
                }
            } else {
                logger.info("ScreenJKAppActivityAssistantVega-->firstRecommend={}", JsonUtil.toJSONString(binding));
                firstRecommend(screenItemInfo,map);
            }

        } catch (Exception e) {
            logger.error("ScreenJKAppActivityAssistantVega#run error", e);
        }
        return map;
    }
    private boolean isGuessAsk(JSONObject customJsonObject) {
        return Objects.equals(MSG_TYPE_GUESS_ASK, customJsonObject.getInteger("msgType"));
    }
    private boolean isChoosePerson(JSONObject customJsonObject) {
        return isLabelOfType(customJsonObject, LABEL_TYPE_PERSON);
    }

    private boolean isChoosePersonLabel(JSONObject customJsonObject) {
        return isLabelOfType(customJsonObject, LABEL_TYPE_PERSON_LABEL);
    }

    private JSONObject getCustomJsonObject(CommonChatMessage chatMessage){
        if (chatMessage == null || chatMessage.getBody() == null || chatMessage.getBody().getChatinfo() == null) {
            return null;
        }
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        if (StringUtils.isBlank(customJsonData)) {
            return null;
        }
        JSONObject customJsonObject = null;
        try {
            customJsonObject = JSON.parseObject(customJsonData);
            return customJsonObject;
        } catch (JSONException e) {

        }
        return null;
    }
    private boolean isLabelOfType(JSONObject customJsonObject, int labelType) {
        if(customJsonObject == null) {
            return false;
        }
        JSONArray labelVos = customJsonObject.getJSONArray("list");
        if (labelVos == null || labelVos.isEmpty()) {
            return false;
        }
        JSONObject labelItem = labelVos.getJSONObject(0);
        if (labelItem == null) {
            return false;
        }
        return Objects.equals(labelType, labelItem.getInteger("labelType"));
    }

    private List handleChoosePerson(ScreenItemInfo screenItemInfo, JSONObject customJsonObject){
        if(customJsonObject == null) {
            return null;
        }
        List<Integer> selectedLabelIds = getSelectedLabelIds(customJsonObject);
        if(CollectionUtils.isEmpty(selectedLabelIds)) {
            return null;
        }
        // 保存用户选择的群体标签
        GiftLabelParam giftLabelParam = new GiftLabelParam();
        giftLabelParam.setLabelType(LABEL_TYPE_PERSON);
        giftLabelParam.setSid(screenItemInfo.getSid());
        giftLabelParam.setPin(screenItemInfo.getPin());
        giftLabelParam.setLabelIds(selectedLabelIds);
        jdhAIGiftJsfServiceRpc.saveLabel(giftLabelParam);

        // 查询群体标签
        giftLabelParam = new GiftLabelParam();
        giftLabelParam.setSid(screenItemInfo.getSid());
        giftLabelParam.setPin(screenItemInfo.getPin());
        giftLabelParam.setLabelIds(selectedLabelIds);
        giftLabelParam.setLabelType(LABEL_TYPE_PERSON_LABEL);
        AIMsgVo aiMsgVo = jdhAIGiftJsfServiceRpc.queryLabelList(giftLabelParam);
        List chatMsgResult = new ArrayList();
        if(aiMsgVo != null) {
            if(StringUtils.isNotBlank(aiMsgVo.getMsgText())) {
                // 构建文案消息
                Map titleChatMsg = buildText(aiMsgVo.getMsgText(),screenItemInfo);
                chatMsgResult.add(titleChatMsg);
            }
            // 构建群体标签卡片消息
            Map labelCardChatMsg = buildChat("00010178", aiMsgVo);
            chatMsgResult.add(labelCardChatMsg);
            // 更新消息数据
            Long mid = customJsonObject.getLong("mid");
            logger.info("ScreenJKAppActivityAssistantVega-->handleChoosePerson mid={}",mid);
            if(mid != null) {
                JSONObject chatMsgForUpdate = new JSONObject();
                chatMsgForUpdate.put("selectedLabelIds", selectedLabelIds);
                updateChatMsg(screenItemInfo.getScreenRecordId(), mid, screenItemInfo.getPin(), chatMsgForUpdate);
            }

        }
        return chatMsgResult;
    }
    private String handleChoosePersonLabels(ScreenItemInfo screenItemInfo , JSONObject customJsonObject){
        if(customJsonObject == null) {
            return null;
        }
        List<Integer> selectedLabelIds = getSelectedLabelIds(customJsonObject);
        if(CollectionUtils.isEmpty(selectedLabelIds)) {
            return null;
        }
        GiftLabelParam giftLabelParam = new GiftLabelParam();
        giftLabelParam.setLabelType(LABEL_TYPE_PERSON_LABEL);
        giftLabelParam.setSid(screenItemInfo.getSid());
        giftLabelParam.setPin(screenItemInfo.getPin());
        giftLabelParam.setLabelIds(selectedLabelIds);
        jdhAIGiftJsfServiceRpc.saveLabel(giftLabelParam);
        // 更新消息数据
        Long mid = customJsonObject.getLong("mid");
        logger.info("ScreenJKAppActivityAssistantVega-->handleChoosePersonLabels mid={}",mid);
        if(mid != null) {
            JSONObject chatMsgForUpdate = new JSONObject();
            chatMsgForUpdate.put("selectedLabelIds", selectedLabelIds);
            updateChatMsg(screenItemInfo.getScreenRecordId(), mid, screenItemInfo.getPin(), chatMsgForUpdate);
        }
        QueryAIKeyParam queryAIKeyParam = new QueryAIKeyParam();
        queryAIKeyParam.setSid(screenItemInfo.getSid());
        queryAIKeyParam.setPin(screenItemInfo.getPin());
        String queryKey = jdhAIGiftJsfServiceRpc.queryAIKey(queryAIKeyParam);
        return queryKey;
    }

    private List<Integer> getSelectedLabelIds(JSONObject customJsonObject){
        JSONArray labelVos = customJsonObject.getJSONArray("list");
        if(labelVos == null || labelVos.isEmpty()) {
            return null;
        }
        List<Integer> selectLabels = new ArrayList<>();
        for (int i = 0; i < labelVos.size(); i++) {
            JSONObject labelItem = labelVos.getJSONObject(i);
            Boolean selected = labelItem.getBoolean("selected");
            if(Boolean.TRUE.equals(selected) && labelItem.containsKey("id")) {
                selectLabels.add(labelItem.getInteger("id"));
            }
        }
        return selectLabels;
    }


    /**
     * 更新消息
     * @param screenRecordId
     * @param mid
     * @param userPin
     * @param jsonObject
     * @return
     */
    private boolean updateChatMsg(Long screenRecordId, Long mid, String userPin, JSONObject jsonObject) {
        logger.info("ScreenJKAppActivityAssistantVega-->updateChatMsg mid={},jsonObject={}",mid,JSON.toJSONString(jsonObject));
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenRecordId);
        screenRecordParam.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        if (screenRecord == null){
            logger.info("ScreenJKAppActivityAssistantVega-->updateChatMsg ",JSON.toJSONString(screenRecord));
            return true;
        }
        QueryChatParam chatParam = new QueryChatParam();
        String extInfo = screenRecord.getExtInfo();
        if (StringUtil.isBlank(extInfo)){
            return true;
        }
        JSONObject jsonObject2 = JsonUtil.parseObject(extInfo);
        chatParam.setAppId(DongDongAppEnum.fromTenant(jsonObject2.getString("tenantType")).getDoctorApp());
        chatParam.setSid(screenRecord.getSid());
        chatParam.setMid(mid);
        chatParam.setPin(userPin);
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(chatParam);
        if (commonChatMessage == null){
            return true;
        }
        SessionMidParam param = new SessionMidParam();
        param.setSid(screenRecord.getSid());
        param.setMid(mid.toString());
        param.setApp(commonChatMessage.getFrom().getApp());
        param.setClientType(commonChatMessage.getFrom().getClientType());

        String chatBotPin = getChatBotPin(screenRecord);
        param.setPin(chatBotPin);
        String change = commonChatMessage.getBody().getChange();
        JSONObject jsonObject3 = new JSONObject();
        if (StringUtil.isNotBlank(change)){
            jsonObject3 = JsonUtil.parseObject(change);
        }
        jsonObject3.putAll(jsonObject);
        param.setChangeJson(JsonUtil.toJSONString(jsonObject3));
        String change1 = commonChatMessage.getBody().getChange();
        if (StringUtil.isNotBlank(change1)){
            JSONObject jsonObject4 = JsonUtil.parseObject(change1);
            if (jsonObject4.containsKey("timeStamp")){
                param.setTimeStamp(jsonObject4.getLong("timeStamp"));
            }
        }
        return imQueryExportRpc.updateMsgByMid(param);
    }
    private String getChatBotPin(ScreenRecordDTO screenRecord) {
        String chatBotPin = "JDHchatbot";
        String extInfo = screenRecord.getExtInfo();
        if (StringUtil.isNotBlank(extInfo)){
            JSONObject jsonObject1 = JsonUtil.parseObject(extInfo);
            String string = jsonObject1.getString("chatBotPin");
            if (StringUtil.isNotBlank(string)){
                chatBotPin = string;
            }
        }

        return chatBotPin;
    }


    private void firstRecommend(ScreenItemInfo screenItemInfo, Map map) {
        String pin = screenItemInfo.getPin();
        String sessionId= screenItemInfo.getSid();
        GiftLabelParam giftLabelParam = new GiftLabelParam();
        giftLabelParam.setPin(pin);
        giftLabelParam.setSid(sessionId);
        giftLabelParam.setLabelType(LABEL_TYPE_PERSON);
        AIMsgVo aiMsgVo = jdhAIGiftJsfServiceRpc.queryLabelList(giftLabelParam);
        if(aiMsgVo == null) {
            return ;
        }
        List msgResult = new ArrayList();
        if(StringUtils.isNotBlank(aiMsgVo.getMsgText())) {
            Map firstMsg = buildText(aiMsgVo.getMsgText(),screenItemInfo);
            msgResult.add(firstMsg);
        }

        Map chat = buildChat("00010177", aiMsgVo);
        msgResult.add(chat);
        map.put("resultAddChatList", msgResult);
    }

    private void recommend(ScreenItemInfo screenItemInfo, String streamChatFinish, String streamChatShowEnd,String key, String sceneCode) {
        logger.info("ScreenJKAppActivityAssistantVega.recommend.start,streamChatFinish={},streamChatShowEnd={}", streamChatFinish, streamChatShowEnd);
        // 流式消息到来后 保存推荐结果 两种场景
        // 前端显示没有结束 那么 streamChatShowEnd 为空 保存到 redis 的就是screenTool_AIHealth_ null
        // 前端显示结束 那么 streamChatShowEnd 不为空 保存到 redis 的就是screenTool_AIHealth_ xxxxxx
        if(StringUtils.isNotBlank(streamChatShowEnd)) {
            jimRedisService.setEx("screenTool_AIHealth_" + streamChatShowEnd, "true", 30, TimeUnit.DAYS);
        }
        List<JSONObject> recommend = null;
        if (StringUtil.isNotBlank(streamChatFinish)) {
            // 如果是消息结束(后端结束)  获取 AI 推荐内容
            recommend = getAIRecommend(screenItemInfo, key, sceneCode);
            logger.info("ScreenJKAppActivityAssistantVega.recommend.getAIRecommend,recommend={}", JSON.toJSONString(recommend));
            boolean isStreamChatShowEnd = jimRedisService.exsits("screenTool_AIHealth_" + streamChatFinish);
            // 如果前端显示也结束了 同时有推荐结果那么就发送消息
            if (isStreamChatShowEnd && CollectionUtil.isNotEmpty(recommend)) {
                //发送推荐内容
                for (JSONObject jsonObject : recommend) {
                    DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
                    Boolean res = messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
                }
            } else if(CollectionUtil.isNotEmpty(recommend)){
                // 如果前端显示没结束 同时有推荐结果那么将推荐结果缓存下来 等前端显示结束后再发送
                ScreenRecordParam screenRecordParam = new ScreenRecordParam();
                screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
                screenRecordParam.setUserPin(screenItemInfo.getPin());
                screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
                screenRecordParam.setTempContent(JsonUtil.toJSONString(recommend));
                screenToolExportRpc.saveScreenRecord(screenRecordParam);
            }
        } else if (StringUtil.isNotBlank(streamChatShowEnd)) {
            // 如果前端显示结束 尝试获取暂存的推荐内容
            recommend = getTempRecommend(screenItemInfo);
            if (CollectionUtil.isEmpty(recommend)) {
                return;
            }
            // 如果存在暂存的推荐内容 那么发送消息
            for (JSONObject jsonObject : recommend) {
                DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
                Boolean res = messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
            }
            ScreenRecordParam screenRecordParam = new ScreenRecordParam();
            screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
            screenRecordParam.setUserPin(screenItemInfo.getPin());
            screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
            screenRecordParam.setTempContent(JsonUtil.toJSONString(new ArrayList<>()));
            screenToolExportRpc.saveScreenRecord(screenRecordParam);
        }

    }


    private List<JSONObject> getTempRecommend(ScreenItemInfo screenItemInfo) {
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
        screenRecordParam.setUserPin(screenItemInfo.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        if (screenRecord == null){
            return null;
        }
        String tempContent = screenRecord.getTempContent();
        if (StringUtil.isNotBlank(tempContent)){
            List<JSONObject> dongDongMsgChannelDTOS = JsonUtil.parseArray(tempContent, JSONObject.class);
            return dongDongMsgChannelDTOS;
        }
        return null;
    }

    private List<JSONObject> getAIRecommend(ScreenItemInfo screenItemInfo,String key,String sceneCode) {
        List<JSONObject> result = new ArrayList<>();
        if(screenItemInfo == null) {
            return result;
        }
        /**
         * {
         *     "scene": "shoppingAssistant",
         *     "chainName": "jdSearch",
         *     "body": {
         *        "sceneCode": "050000", // str,六位数字，表示使用场景， 映射表见4.sceneCode映射表
         *        "userPin": "1111111", // str, 用户的pin
         *        "sessionId": "22222", // str, sessionId 列表
         *        //"request_type": "get_parameter", // 请求类型
         *        "sort_type":"", //搜索排序逻辑
         *        "key": "三九感冒灵" // 搜索关键词
         *        "pagesize": "20",  //每页结果数量
         *        "page": "1", //第几页
         *     }
         * }
         */
        JSONObject param = new JSONObject();
        param.put("scene", "shoppingAssistant");
        param.put("chainName", "jdSearch");

        //处理推荐
        JSONObject body = new JSONObject();
        body.put("userPin", screenItemInfo.getPin());
        body.put("sessionId", screenItemInfo.getSid());
        body.put("pagesize", 21);
        body.put("key", key);
        body.put("page", 1);
        body.put("sceneCode", sceneCode);
        param.put("body",body);
        String jsonString = JsonUtil.toJSONString(param);
        Object o = algorithmServiceRpc.inferByJsonString(jsonString);
        if (Objects.nonNull(o)) {
            JSONObject map1 = JsonUtil.parseObject(JsonUtil.toJSONString(o));
            if (MapUtils.isNotEmpty(map1)) {
                JSONObject mapChat = buildRecommendReusltChat(map1, screenItemInfo);
                logger.info("ScreenJKAppActivityAssistantVega.recommend.getAIRecommend,mapChat={}", mapChat);
                if (MapUtils.isNotEmpty(mapChat)) {
                    result.add(mapChat);
                }
            }
        }
        GiftLabelParam giftLabelParam = new GiftLabelParam();
        giftLabelParam.setSid(screenItemInfo.getSid());
        giftLabelParam.setPin(screenItemInfo.getPin());
        List<AIMsgVo> aiMsgVos = jdhAIGiftJsfServiceRpc.queryRedBagInfo(giftLabelParam);
        if(CollectionUtils.isNotEmpty(aiMsgVos)) {
            AIMsgVo textAiMsgVo = null;
            AIMsgVo redBagInfoAiMsgVo = null;
            for (AIMsgVo msgVo : aiMsgVos) {
                logger.info("ScreenJKAppActivityAssistantVega.getAIRecommend,msgVo={}", JSON.toJSONString(msgVo));
                if(Objects.equals(msgVo.getMsgType(),MSG_TYPE_TEXT)) {
                    logger.info("ScreenJKAppActivityAssistantVega.getAIRecommend,textAiMsgVo={}", JSON.toJSONString(msgVo));
                    textAiMsgVo = msgVo;
                }else if(Objects.equals(msgVo.getMsgType(),MSG_TYPE_CARD)) {
                    redBagInfoAiMsgVo = msgVo;
                }
            }
            if(textAiMsgVo != null) {
                result.add(buildText(textAiMsgVo.getMsgText(),screenItemInfo));
            }
            if(redBagInfoAiMsgVo != null) {
                result.add(buildRedBagInfoChat(redBagInfoAiMsgVo, screenItemInfo));
            }
        }
        logger.info("ScreenJKAppActivityAssistantVega.getAIRecommend,mapChat={}", JSON.toJSONString(result));
        return result;
    }


    private void streamChat(ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, Map map, String sceneCode) {
        List list = new ArrayList();
        String streamChatId = UuidUtils.getUUID();

        ChatStreamParam streamParam = buildStreamParam(streamChatId, screenItemInfo, chatMessage,sceneCode);
        logger.info("ScreenJKAppActivityAssistantVega.streamChat={}",JsonUtil.toJSONString(streamParam));
        streamParam.checkMustParam();
        String url = chatStreamUrl_map.get(screenItemInfo.getScreenItemId() + "_" + env);
        chatStreamResponseTool.sendChatStreamContentMessage(streamParam,url);
        list.add(buildStreamChat(streamChatId, screenItemInfo));
        map.put("resultAddChatList", list);
    }

    private void streamShopAssistantChat(ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, Map map, String sceneCode,String input) {
        List list = new ArrayList();
        String streamChatId = UuidUtils.getUUID();
        // 记录导购语消息
        jimRedisService.setEx("screenTool_AIHealth_ShopAssistant_" + streamChatId, input, 30, TimeUnit.DAYS);
        //处理流式消息
        ChatStreamParam streamParam = buildShopAssistantStreamParam(streamChatId, screenItemInfo, chatMessage,sceneCode,input);
        logger.info("ScreenJKAppActivityAssistantVega.streamShopAssistantChat={}",JsonUtil.toJSONString(streamParam));
        streamParam.checkMustParam();
        String url = chatStreamUrl_map.get(screenItemInfo.getScreenItemId() + "_" + env);
        chatStreamResponseTool.sendChatStreamContentMessage(streamParam,url);
        list.add(buildStreamChat(streamChatId, screenItemInfo));
        map.put("resultAddChatList", list);
    }

    private JSONObject buildText(String text,ScreenItemInfo screenItemInfo) {
        JSONObject resultAddChat = new JSONObject();
        if (StringUtils.isEmpty(text)) {
            return resultAddChat;
        }
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", text);
        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenJKAppActivityAssistantVega"));
        return resultAddChat;
    }
    private JSONObject buildChat(String nativeId,Object data) {
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId",nativeId);
        resultAddChat.put("templateData", data);
        return resultAddChat;
    }

    private ChatStreamParam buildShopAssistantStreamParam(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, String sceneCode,String input) {
        ChatStreamParam streamParam = new ChatStreamParam();
        streamParam.setSceneCode(sceneCode);
        if (chatMessage != null) {
            streamParam.setPreMessageId(chatMessage.getMid().toString());
        }
        streamParam.setUserPin(screenItemInfo.getPin());
        streamParam.setSessionId(screenItemInfo.getSid());
        streamParam.setBusinessTime(System.currentTimeMillis());
        streamParam.setBusinessId(screenItemInfo.getScreenRecordId().toString());
        streamParam.setInput(input);
        streamParam.setChatId(streamChatId);
        streamParam.setBusinessScene("screen");
        Map infoMap = new HashMap();
        infoMap.put("screenRecordId", screenItemInfo.getScreenRecordId());
        infoMap.put("streamChatId", streamChatId);
        infoMap.put("ocr", "0");
        streamParam.setInfo(infoMap);
        return streamParam;
    }


    private ChatStreamParam buildStreamParam(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, String sceneCode) {
        ChatStreamParam streamParam = new ChatStreamParam();
        streamParam.setSceneCode(sceneCode);
        streamParam.setUserPin(screenItemInfo.getPin());
        streamParam.setSessionId(screenItemInfo.getSid());
        //图片ocr类型
        String classId = null;
        if (chatMessage != null) {
            String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
            JSONObject jsonObject = new JSONObject();
            streamParam.setPreMessageId(chatMessage.getMid().toString());
            if (StringUtil.isNotBlank(customJsonData1)) {
                jsonObject = JsonUtil.parseObject(customJsonData1);
            }
            String inputContent = jsonObject.getString("inputValue");
            classId = jsonObject.getString("classId");
            String content = chatMessage.getBody().getContent();
            String url = chatMessage.getBody().getUrl();
            Object o = getOCRAllAnalyseUrl(url,classId);
            streamParam.setInput(StringUtil.isNotBlank(inputContent) ? inputContent : StringUtil.isNotBlank(content) ? content : Objects.nonNull(o) ? JsonUtil.toJSONString(o) :"{}");
            CommonChatMessage chatMsgByMid = getChatMsgByMid(chatMessage);
            if (chatMsgByMid != null){
                JSONObject jsonObject1 = JsonUtil.parseObject(chatMsgByMid.getBody().getChatinfo().getCustomJsonData());
                if (jsonObject1.containsKey("skuIdList")){
                    Object skuIdList = jsonObject1.get("skuIdList");
                    List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(skuIdList), String.class);
                    streamParam.setSkuIdList(stringList);
                }
            }
        }
        streamParam.setInfo(Maps.newHashMap());
        streamParam.setBusinessTime(System.currentTimeMillis());
        streamParam.setBusinessId(screenItemInfo.getScreenRecordId().toString());
        streamParam.setChatId(streamChatId);
        streamParam.setBusinessScene("screen");
        Map infoMap = new HashMap();
        infoMap.put("screenRecordId", screenItemInfo.getScreenRecordId());
        infoMap.put("streamChatId", streamChatId);
        infoMap.put("ocr", "0");
        infoMap.put("patientId", screenItemInfo.getPid());
        if (StringUtil.isNotBlank(classId)){
            infoMap.put("ocr", "1");
        }
        streamParam.setInfo(infoMap);
        return streamParam;
    }

    private Object getOCRAllAnalyseUrl(String url, String class_id) {
        if (StringUtil.isAnyBlank(url,class_id)){
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene","info-extract");
        jsonObject.put("chainName","extract.pillbox.v1");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("imgurl",url);
        paramsMap.put("class_id", class_id);
        jsonObject.put("body",paramsMap);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        return algorithmServiceRpc.inferByJsonString(jsonString);
    }

    private Object buildStreamChat(String streamChatId, ScreenItemInfo screenItemInfo) {
        Map resultAddChat = new HashMap();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", "请稍后...");
        resultAddChat.put("streamChatId", streamChatId);
        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
        resultAddChat.put("isEvaluation", false);
        return resultAddChat;
    }

    /**
     * https://joyspace.jd.com/pages/YQsMUeZoCGh3H0ht7jgI
     * @param bodyJSONObject
     * @param screenItemInfo
     * @return
     */
    private JSONObject buildRecommendReusltChat(JSONObject bodyJSONObject, ScreenItemInfo screenItemInfo) {
        logger.info("ScreenJKAppActivityAssistantVega.buildRecommendReusltChat,bodyJSONObject={}",JSON.toJSONString(bodyJSONObject));
        JSONObject resultAddChat = new JSONObject();
        JSONArray searchRes = bodyJSONObject.getJSONArray("search_res");
        if(searchRes == null || searchRes.isEmpty()) {
            return resultAddChat;
        }
        List<String> skuIdStrs = new ArrayList<>();
        for (int i = 0; i < searchRes.size(); i++) {
            String skuIdStr = searchRes.getJSONObject(i).getString("skuid");
            if(StringUtils.isEmpty(skuIdStr)) {
                continue;
            }
            skuIdStrs.add(skuIdStr);
        }

        logger.info("ScreenJKAppActivityAssistantVega.buildRecommendReusltChat,skuIdStrs={}", skuIdStrs);
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010180");
        Object skuList = buildSkuListData(skuIdStrs, screenItemInfo);
        logger.info("ScreenJKAppActivityAssistantVega.buildRecommendReusltChat,skuList={}", JSON.toJSONString(skuList));
        resultAddChat.put("templateData", skuList);
        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenJKAppActivityAssistantVega"));

        return resultAddChat;
    }

    private JSONObject buildRedBagInfoChat(AIMsgVo aiMsgVo, ScreenItemInfo screenItemInfo) {
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010179");
        resultAddChat.put("templateData", aiMsgVo);
        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenJKAppActivityAssistantVega"));

        return resultAddChat;
    }

    /**
     * {
     * content: {
     * skuList: [
     * {
     * skuImg: 'https://fasfsdfsd.com/sdfafsfsa.png',
     * iconText: '自营',
     * skuName: '撒旦法水电发发是发大水发放sad分手饭辅导费',
     * skuPrice: '9.90',
     * skuDesc: '80条评价·100%好评率',
     * clickType: 'link',
     * linkUrl: 'https://1232131312.com'
     * }]
     * }
     * }
     * 构建商品推荐卡片
     * nativeId=00010167
     *
     * @param skuIds
     * @param screenItemInfo
     * @return
     */
    private Object buildSkuListData(List<String> skuIds, ScreenItemInfo screenItemInfo) {
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuIdsPin(skuIds,screenItemInfo.getPin());
        Map templateData = new HashMap();
        List skuList = new ArrayList();
        for (Map.Entry<String, ProductInfo> entry : productInfoBySkuIds.entrySet()) {
            Map map = new HashMap();
            ProductInfo productInfo = entry.getValue();
            String key = entry.getKey();
            Long skuIdLong = null;
            try {
                skuIdLong = Long.valueOf(key);
                int goodsType = goodsTypeDiscerner.discern(skuIdLong);
                // 返回结果就是识别出的商品类型   10：自营
                map.put("iconText", goodsType == 10 ? "自营" : null);
            } catch (NumberFormatException e) {

            }
            map.put("skuImg", productInfo.getImgDfsUrl());
            map.put("skuId", productInfo.getSkuId());
            map.put("skuName", productInfo.getSkuName());
            map.put("skuPrice", productInfo.getJdPrice());
            map.put("showPrice", productInfo.getShowPrice());
            map.put("linePrice", productInfo.getLinePrice());
            String s = "https://item.jd.com/"+entry.getKey()+".html";
            map.put("linkUrl", s);
            if (map.containsKey("linkUrl")) {
                map.put("clickType", "link");
            }
            skuList.add(map);

        }
        String icon =  skuCardIconUrl_map.get(screenItemInfo.getScreenItemId() + "_" + env);
        String title =  skuCardTitle_map.get(screenItemInfo.getScreenItemId() + "_" + env);
        String desc =  skuCardDesc_map.get(screenItemInfo.getScreenItemId() + "_" + env);
        templateData.put("icon",icon);
        templateData.put("title",title);
        templateData.put("desc",desc);
        templateData.put("skuList", skuList);
        return templateData;
    }



    private CommonChatMessage getChatMsgByMid(CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        Long questionMid = JsonUtil.parseObject(customJsonData).getLong("mid");
        String sid = chatMessage.getGid() != null ? chatMessage.getGid() : chatMessage.getBody().getChatinfo().getSid();
        QueryChatParam param = new QueryChatParam();
        param.setAppId(chatMessage.getFrom().getApp());
        param.setSid(sid);
        param.setMid(questionMid);
        param.setPin(chatMessage.getFrom().getPin());
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(param);

        return commonChatMessage;
    }


}
