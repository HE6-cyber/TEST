package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.cmp.soa.ugc.dto.ContentAuthorDTO;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.dto.ContentLabelDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.CommonQueryDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Classname ScreenAIhealthStewardVega
 * @Description 检测工具-AI健康管家脚本
 * 1、猜你想问
 * 2.1、流式对话
 * 2.2、结果推荐
 * @Date 2023/10/20 9:15 下午
 * @Created by xuheng
 */
public class ScreenAIhealthStewardVega extends SingletonScript {
    @Autowired
    private ChatStreamResponseTool chatStreamResponseTool;
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private CommentExportRpc commentExportRpc;

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;
    @Value('${ducc-env}')
    private String env;
    @Autowired
    private DoctorListService doctorListService;

    private static Map<String, String> chatStreamUrl_map = new HashMap();
    static {
        chatStreamUrl_map.put("130_yfb", "http://nlp-service-export-test.jd.local/llm_assist_inquiry/generate_inquiry_chatstream");
        chatStreamUrl_map.put("130_production", "http://nlp-service-export.jd.local/llm_assist_inquiry/generate_inquiry_chatstream");
        chatStreamUrl_map.put("110_yfb", "http://llm-biz-server-lfpre.healthai.svc.lf10.n.jd.local/health/chatstream");
        chatStreamUrl_map.put("110_production", "http://llm-gateway.jdh.com/health/chatstream");
        chatStreamUrl_map.put("137_yfb", "http://llm-biz-server-lfpre.healthai.svc.lf10.n.jd.local/health/chatstream");
        chatStreamUrl_map.put("137_production", "http://llm-gateway.jdh.com/health/chatstream");
    }

    private static Map<Long, String> hotqQuestion_Card_bgImg = new HashMap();
    static {
        hotqQuestion_Card_bgImg.put(125L, "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
        hotqQuestion_Card_bgImg.put(110L, "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
    }
    private static Map<Long, String> hotqQuestion_Card_leftIcon = new HashMap();
    static {
        hotqQuestion_Card_leftIcon.put(110L, "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
    }
    private static Map<Long, String> skuRecommend_Card_bgImg = new HashMap();
    static {
        skuRecommend_Card_bgImg.put(110L, "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
    }
    private static Map<Long, String> skuRecommend_Card_leftIcon = new HashMap();
    static {
        skuRecommend_Card_leftIcon.put(110L, "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
    }
    private static Map<Long, String> skuRecommend_Card_text = new HashMap();
    static {
        skuRecommend_Card_text.put(110L, "[{\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/157542/11/35708/1024/64cb643dFaca14d17/ec90f149f349e505.png\"},{\"text\":\"商品不代表专业治疗方案，详遵医嘱 \"},{\"text\":\"问医生 >\",\"light\":\"#00b4c4\",\"clickType\":\"link\",\"linkUrl\":\"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\"}]");
    }
    private static Map<Long, String> diagRecommend_Card_bgImg = new HashMap();
    static {
        diagRecommend_Card_bgImg.put(110L, "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
    }
    private static Map<Long, String> diagRecommend_Card_leftIcon = new HashMap();
    static {
        diagRecommend_Card_leftIcon.put(110L, "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
    }
    private static Map<Long, String> health_Card_bgImg_cardType3 = new HashMap();
    static {
        health_Card_bgImg_cardType3.put(110L, "https://img14.360buyimg.com/imagetools/jfs/t1/233180/9/778/51029/653a0cb2Fa1109d3a/be2d05db6e718b69.png");
    }
    private static Map<Long, String> health_Card_bgImg = new HashMap();
    static {
        health_Card_bgImg.put(110L, "https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png");
    }
    private static Map<Long, String> health_Card_leftIcon = new HashMap();
    static {
        health_Card_leftIcon.put(110L, "https://img14.360buyimg.com/imagetools/jfs/t1/154274/20/22382/1870/627c9954E9ff1a839/ea4024c541bf3ad1.png");
    }
    private static Map<Long, String> health_Card_rightIcon = new HashMap();
    static {
        health_Card_rightIcon.put(110L, "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenAIhealthStewardVega-->inter={}",JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        ;
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("ScreenAIhealthStewardVega paramObj is null");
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
            logger.info("ScreenAIhealthStewardVega.run,streamChatFinish={},streamChatShowEnd={}",streamChatFinish,streamChatShowEnd);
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

            if (chatMessage != null) {
                streamChat(screenItemInfo, chatMessage, map,sceneCode);
            } else if (chatMessage == null && Long.valueOf(130).equals(screenItemInfo.getScreenItemId())) {
                //兜底
                List list = new ArrayList();
                Map resultAddChat = new HashMap();
                resultAddChat.put("msgType","text");
                resultAddChat.put("text","您可以输出想问的问题，我来帮您解答。");
                resultAddChat.put("isEvaluation",true);
                list.add(resultAddChat);
                map.put("resultAddChatList",list);
            } else if (StringUtil.isNotBlank(streamChatFinish)||StringUtil.isNotBlank(streamChatShowEnd)) {
                //数据转换参考ScreenHealthRecordChatVega
                recommend(screenItemInfo,streamChatFinish,streamChatShowEnd);
            } else {
                //首次推送猜你想问
                firstRecommend(screenItemInfo,map,sceneCode);
            }



        } catch (Exception e) {
            logger.error("ScreenAIhealthStewardVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENAIHEALTHSTEWARDVEGA_ERROR, String.format("ScreenAIhealthStewardVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private void firstRecommend(ScreenItemInfo screenItemInfo, Map map, String sceneCode) {
        List list = new ArrayList();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene", "healthAssistant");
        jsonObject.put("chainName", "guessAsk");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("sceneCode", sceneCode);
        paramsMap.put("userPin", screenItemInfo.getPin());
        paramsMap.put("patientId", screenItemInfo.getPid());
        IntHosPatientInfoDTO patientDetailByPatientId = null;
        try {
            if (screenItemInfo.getPid() != null){
                patientDetailByPatientId = patientHealthRecordRpc.getPatientDetailByPatientId(screenItemInfo.getPid(), screenItemInfo.getPin());
            }
        } catch (Exception e) {
            logger.error("ScreenAIhealthStewardVega#run getPatientDetailByPatientId is error", e);
        }
        if (patientDetailByPatientId != null){
            paramsMap.put("patientName", patientDetailByPatientId.getPatientName());
        }
        jsonObject.put("body", paramsMap);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        Object o = algorithmServiceRpc.inferByJsonString(jsonString);
        if (Objects.nonNull(o)) {
            Map map1 = JsonUtil.parseObject(JsonUtil.toJSONString(o), Map.class);
            if (MapUtils.isNotEmpty(map1)) {
                Map map2 = buildChat(map1,screenItemInfo);
                list.add(map2);
            }
        }
        map.put("resultAddChatList", list);
    }

    private void recommend(ScreenItemInfo screenItemInfo, String streamChatFinish, String streamChatShowEnd) {
        logger.info("ScreenAIhealthStewardVega.recommend.start,streamChatFinish={},streamChatShowEnd={}",streamChatFinish,streamChatShowEnd);
        jimRedisService.setEx("screenTool_AIHealth_"+streamChatShowEnd,"true",30, TimeUnit.DAYS);
        List<JSONObject> recommend = null;
        if (StringUtil.isNotBlank(streamChatFinish)){
            recommend = getAIRecommend(screenItemInfo);
            boolean exsits = jimRedisService.exsits("screenTool_AIHealth_" + streamChatFinish);
            if (exsits && CollectionUtil.isNotEmpty(recommend)){
                //发送
                for (JSONObject jsonObject : recommend) {
                    DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
                    Boolean res = messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
                }
            }else {
                //暂存
                ScreenRecordParam screenRecordParam = new ScreenRecordParam();
                screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
                screenRecordParam.setUserPin(screenItemInfo.getPin());
                screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
                screenRecordParam.setTempContent(JsonUtil.toJSONString(recommend));
                screenToolExportRpc.saveScreenRecord(screenRecordParam);
            }
        }else if (StringUtil.isNotBlank(streamChatShowEnd)){
            recommend = getTempRecommend(screenItemInfo);
            if (CollectionUtil.isEmpty(recommend)){
                return;
            }
            //发送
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

    private List<JSONObject> getAIRecommend(ScreenItemInfo screenItemInfo) {
        List<JSONObject> result = new ArrayList<>();
        //处理推荐
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene", "healthAssistant");
        jsonObject.put("chainName", "getAssistantRecommendResults");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("userPin", screenItemInfo.getPin());
        String sceneCode = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)){
            sceneCode =(String) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
        }
        paramsMap.put("sceneCode", sceneCode);
        paramsMap.put("sessionId", screenItemInfo.getSid());
        paramsMap.put("patientId", screenItemInfo.getPid());

        jsonObject.put("body", paramsMap);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        Object o = algorithmServiceRpc.inferByJsonString(jsonString);
        if (Objects.nonNull(o)) {
            Map map1 = JsonUtil.parseObject(JsonUtil.toJSONString(o), Map.class);
            if (MapUtils.isNotEmpty(map1)) {
                JSONObject mapChat = buildRecommendReusltChat(map1, screenItemInfo);
                result.add(mapChat);
            }
        }
        return result;
    }

    private void streamChat(ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, Map map, String sceneCode) {
        List list = new ArrayList();
        String streamChatId = UuidUtils.getUUID();
        //处理流式消息
        ChatStreamParam streamParam = buildStreamParam(streamChatId, screenItemInfo, chatMessage,sceneCode);
        logger.info("ScreenAIhealthStewardVega.streamChat={}",JsonUtil.toJSONString(streamParam));
        streamParam.checkMustParam();
        String url = chatStreamUrl_map.get(screenItemInfo.getScreenItemId() + "_" + env);
        chatStreamResponseTool.sendChatStreamContentMessage(streamParam,url);
        list.add(buildStreamChat(streamChatId, screenItemInfo));
        map.put("resultAddChatList", list);
    }

    private Map buildChat(Map map, ScreenItemInfo screenItemInfo) {
        if (MapUtils.isEmpty(map)) {
            return MapUtils.EMPTY_MAP;
        }
        Map resultAddChat = new HashMap();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010161");
        resultAddChat.put("templateData", buildcainixiangwen10161(map,screenItemInfo));

        return resultAddChat;
    }

    /**
     * {
     *     "msgType":"template2",
     *     "templateData":{
     *         "header":{
     *             "title":"Hi，徐恒，猜您想问以下问题："
     *         },
     *         "bgImg":"https://img11.360buyimg.com/imagetools/jfs/t1/224081/5/1285/9037/653a0badFb010b775/1f976d3a1fa12f8e.png",
     *         "theme":"green",
     *         "content":{
     *             "healthList":[
     *                 {
     *                     "rightIcon":"https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png",
     *                     "text":"什么是我的健康值？",
     *                     "clickType":"event"
     *                 },
     *                 {
     *                     "rightIcon":"https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png",
     *                     "text":"如何提高我的档案完整度？",
     *                     "clickType":"event"
     *                 },
     *                 {
     *                     "rightIcon":"https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png",
     *                     "text":"我有哪些健康异常？",
     *                     "clickType":"event"
     *                 },
     *                 {
     *                     "rightIcon":"https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png",
     *                     "text":"我有哪些疾病风险？",
     *                     "clickType":"event"
     *                 }
     *             ]
     *         }
     *     },
     *     "nativeId":"00010161"
     * }
     *
     * @param AImap
     * @param screenItemInfo
     * @return
     */
    private static Object buildcainixiangwen10161(Map AImap, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();
        String title =(String) AImap.get("title");
        Object questions = AImap.get("questions");
        List<Object> objects = JsonUtil.parseArray(JsonUtil.toJSONString(questions), Object.class);
        List healthList = new ArrayList();
        for (Object v : objects) {
            Map map = new HashMap();
            map.put("text",v);
            map.put("rightIcon","https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png");
            map.put("clickType","event");
            healthList.add(map);
        }
        Map content = new HashMap();
        content.put("healthList",healthList);
        Map header = new HashMap();
        header.put("title",title);

        String bgImg = hotqQuestion_Card_bgImg.get(screenItemInfo.getScreenItemId());
        templateData.put("bgImg",bgImg);
        templateData.put("header",header);
        templateData.put("theme","green");
        templateData.put("content",content);
        return templateData;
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
        resultAddChat.put("isEvaluation", true);
        return resultAddChat;
    }

    /**
     * https://joyspace.jd.com/pages/YQsMUeZoCGh3H0ht7jgI
     * @param map
     * @param screenItemInfo
     * @return
     */
    private JSONObject buildRecommendReusltChat(Map map, ScreenItemInfo screenItemInfo) {
        JSONObject resultAddChat = new JSONObject();
        if (MapUtils.isNotEmpty(map) && map.containsKey("actionCode")) {
            String actionCode = (String) map.get("actionCode");
            switch (actionCode) {
                //7001:推药；7002:推医生;7004:推医生（定向）；7005:推内容卡片；7006:推健康管家回答卡片，7007:彩蛋优惠券批次id集合
                case "7001":
                    Object drugList = map.get("drugList");
                    Object search_iput = map.get("search_iput");
                    List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(drugList), String.class);
                    List<String> searchIput = JsonUtil.parseArray(JsonUtil.toJSONString(search_iput), String.class);
                    resultAddChat.put("msgType", "template2");
                    resultAddChat.put("nativeId", "00010167");
                    resultAddChat.put("templateData", buildDrugListData(stringList, searchIput,screenItemInfo));
                    resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenAIhealthStewardVega"));
                    break;
                case "7002":
                    Object doctorPicture = map.get("doctor_picture");
                    List<Map> doctorPictureMap = JsonUtil.parseArray(JsonUtil.toJSONString(doctorPicture), Map.class);
                    resultAddChat.put("msgType", "template2");
                    resultAddChat.put("nativeId", "00010169");
                    resultAddChat.put("templateData", buildDoctorPictureData(doctorPictureMap,screenItemInfo));
                    resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenAIhealthStewardVega"));
                    break;
                case "7004":
                    //{"firstDepartmentId":33,"firstDepartmentId":7300072, "doctors":[{"traceId": "0b12bd4alq0lomnl-144233","doctorId": "364913594995","doctorPin": "15536248037_p"},{"traceId": "0b12bd4alq0lomnl-144233","doctorId": "263111055191","doctorPin": "15010972859_p"}]}
                    Object doctorList = map.get("doctor_list");
                    JSONObject doctorListJsonObj = JsonUtil.parseObject(JsonUtil.toJSONString(doctorList));
                    resultAddChat.put("msgType", "template2");
                    resultAddChat.put("nativeId", "00010176");
                    Object o = buildDoctorList(doctorListJsonObj,screenItemInfo);
                    if (Objects.isNull(o)) {
                        return null;
                    }
                    resultAddChat.put("templateData", o);
                    resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenAIhealthStewardVega"));
                    break;
                case "7005":
                    Object content = map.get("content");
                    JSONObject contentObject = JsonUtil.parseObject(JsonUtil.toJSONString(content));
                    resultAddChat.put("msgType", "template2");
                    resultAddChat.put("nativeId", "00010175");
                    Object contentResult =  buildContent(contentObject,screenItemInfo);
                    if (Objects.isNull(contentResult)) {
                        return null;
                    }
                    resultAddChat.put("templateData", contentResult);
                    resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenAIhealthStewardVega"));
                    break;
                case "7006":
                    //{"cardType":"1","title":"健康值","desc":"Hi，以下是您的分数明细，有疑问可以向我提问噢～","details":[{"name":"健康值总分为60分","tag":"亚健康型","buttonName":"去查看","jumpUrl":"https://laputa.jd.com/healthValue/home/index?patientId=1190361973629&tenantUnid=8888_3_hy-healthValue_2_66aquq","buttonType":"1"}]}
                    Object healthCard = map.get("health_card");
                    JSONObject healthCardObject = JsonUtil.parseObject(JsonUtil.toJSONString(healthCard));
                    resultAddChat.put("msgType","template2");
                    resultAddChat.put("nativeId",getHealthCardNativeId(healthCardObject));
                    Object healthCardResult = buildHealthCardTemplateData(healthCardObject ,screenItemInfo);
                    if (Objects.isNull(healthCardResult)) {
                        return null;
                    }
                    resultAddChat.put("templateData",healthCardResult);
                    resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenAIhealthStewardVega"));
                    break;
            }
        }
        return resultAddChat;
    }

    public static void main(String[] args) {
        String ai = "{\"actionCode\":\"7005\",\"content\":{\"cintentIds\":[{\"summary\":\"在日常生活中每个人都会出现疾病，那么出现这种情况，它会对大家的日常生活以及平时的工作造成很大的影响，所以在平时的生活中，一定要做到早发现早治疗，避免疾病的出现，这样可以有效的缓解这种症状，在平时的饮食上多吃一些新鲜的蔬菜水果，补充体内的水分以及营养。\",\"recallType\":\"article\",\"esScore\":1.0,\"contentId\":\"472192\",\"qualityScore\":3.0,\"recallName\":\"esRecall\",\"relationLevel\":\"A\",\"id\":\"472192\",\"title\":\"分享4个治过敏性鼻炎小妙招\",\"modelScore\":3.000000000004722,\"recallIndex\":\"472192\"}],\"tenantId\":287}}";

        Map map = JsonUtil.parseObject(ai, Map.class);
        Object content = map.get("content");
        JSONObject contentJsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(content));
        System.out.println("------contentObject={}" + JsonUtil.toJSONString(contentJsonObject));


        Long tenantId = Long.valueOf(contentJsonObject.getString("tenantId"));
        Object contentIdsObj = contentJsonObject.get("cintentIds");
        List<Map> contentMapList = JsonUtil.parseArray(JsonUtil.toJSONString(contentIdsObj), Map.class);
        System.out.println("------contentObject={}" + JsonUtil.toJSONString(contentMapList));
    }


    /**
     * {
     * bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     * theme: 'green', // green,red，后续可参考走天空之城配置
     * header: {
     * title: '可能适合您的商品',
     * },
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
     * }],
     * skuBtnList: [{
     * text: '查看更多商品 ',
     * rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     * clickType: 'link',
     * linkUrl: 'https://1232131312.com'
     * }],
     * },
     * footer: {
     * // 灰色文本带特殊色高亮
     * textArray: [
     * { icon: 'https://img13.360buyimg.com/imagetools/jfs/t1/157542/11/35708/1024/64cb643dFaca14d17/ec90f149f349e505.png' }, // light高亮文本，值为高亮颜色
     * { text: '小助手查不到您的相关指标信息，补充后我来帮您智能分析～' },
     * { text: '测试高亮文案', light: '#ccc' }, // light高亮文本，值为高亮颜色
     * ],
     * }
     * }
     * 构建商品推荐卡片
     * nativeId=00010167
     *
     * @param stringList
     * @param searchIput
     * @param screenItemInfo
     * @return
     */
    private Object buildDrugListData(List<String> stringList, List<String> searchIput, ScreenItemInfo screenItemInfo) {
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuIdsPin(stringList,screenItemInfo.getPin());
        Map templateData = new HashMap();
        List skuList = new ArrayList();
        List<Long> collect = stringList.stream().map(Long::parseLong).collect(Collectors.toList());
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(collect);
        logger.info("sssssss={}",JsonUtil.toJSONString(commentSummarys));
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
            if (MapUtils.isNotEmpty(commentSummarys) && commentSummarys.containsKey(skuIdLong)){
                Map map1 = commentSummarys.get(skuIdLong);
                String skuDesc = null;
                Object commentCountStr = map1.get("commentCountStr");
                Object goodRateShow = map1.get("goodRateShow");
                if (!"0".equals(commentCountStr) && !(0==(int)goodRateShow)){
                    skuDesc = commentCountStr+"条评价·"+goodRateShow+"%好评率";
                }
                map.put("skuDesc",skuDesc);
            }
            String s = "https://item.jd.com/"+entry.getKey()+".html";
            map.put("linkUrl", s);
            if (map.containsKey("linkUrl")) {
                map.put("clickType", "link");
            }
            skuList.add(map);

        }

        List skuBtnList = new ArrayList();
//        Map btn = new HashMap();
//        if (CollectionUtil.isNotEmpty(searchIput)){
//            for (String s : searchIput) {
//                btn.put("linkUrl", "https://so.m.jd.com/ware/search.action?keyword="+s);
//                continue;
//            }
//        }
//        if (btn.containsKey("linkUrl")){
//            btn.put("text", "查看更多商品");
//            btn.put("rightIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png");
//            btn.put("clickType", "link");
//        }
//        if (MapUtils.isNotEmpty(btn)){
//            skuBtnList.add(btn);
//        }
        Map btn = new HashMap();
        if (CollectionUtil.isNotEmpty(searchIput)){
            for (String s : searchIput) {
                btn.put("key", s);
                continue;
            }
        }
        if (btn.containsKey("key")){
            btn.put("text", "查看更多商品");
            btn.put("clickType", "popUpEvent");
            btn.put("eventAction", "searchSku");
        }
        if (MapUtils.isNotEmpty(btn)){
            skuBtnList.add(btn);
        }

        String textArrayString = skuRecommend_Card_text.get(screenItemInfo.getScreenItemId());
        List<Map> textArray = JsonUtil.parseArray(textArrayString, Map.class);

        Map content = new HashMap();
        content.put("skuList", skuList);
        content.put("skuBtnList", skuBtnList);
        Map header = new HashMap();
        header.put("title", "可能适合您的商品");
        String leftIcon = skuRecommend_Card_leftIcon.get(screenItemInfo.getScreenItemId());
        header.put("leftIcon", leftIcon);
        Map footer = new HashMap();
        footer.put("textArray", textArray);

        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("footer", footer);
        String bgImg = skuRecommend_Card_bgImg.get(screenItemInfo.getScreenItemId());
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
        return templateData;
    }


    /**
     * {
     * bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     * theme: 'green', // green,red，后续可参考走天空之城配置
     * header: {
     * title: '为您推荐以下服务',
     * },
     * content: {
     * imageList: [
     * { clickType: 'link', backUrl: '', linkUrl: '' }
     * ]
     * }
     * }
     * 构建问诊服务推荐卡片
     * nativeId=00010169
     *
     * @param doctorPictureMap
     * @param screenItemInfo
     * @return
     */
    private Object buildDoctorPictureData(List<Map> doctorPictureMap, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        for (Map dto : doctorPictureMap) {
            Map map = new HashMap();
            map.put("clickType", "link");
            map.put("backUrl", dto.get("pic_url"));
            map.put("linkUrl", dto.get("jump_url"));
            map.put("type", dto.get("type"));
            healthList.add(map);
        }

        Map content = new HashMap();
        content.put("imageList", healthList);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        String leftIcon = diagRecommend_Card_leftIcon.get(screenItemInfo.getScreenItemId());
        header.put("leftIcon", leftIcon);

        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("bgImg", "");
        String bgImg = diagRecommend_Card_bgImg.get(screenItemInfo.getScreenItemId());
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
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

    /**
     * 定向医生列表
     * @param screenItemInfo
     * @return
     */
    private Object buildDoctorList(JSONObject doctorListJsonObj,ScreenItemInfo screenItemInfo){
        Long firstDepartmentId = Long.parseLong(doctorListJsonObj.getString("firstDepartmentId"));
        Long secondDepartmentId = Long.parseLong(doctorListJsonObj.getString("secondDepartmentId"));
        List<Map> doctorListMap = JsonUtil.parseArray(doctorListJsonObj.getString("doctors_list"), Map.class);

        Map templateData = new HashMap();
        Map content = new HashMap();

        //header
        Map header = new HashMap();
        header.put("title", "为您推荐以下专家");
        String leftIcon = diagRecommend_Card_leftIcon.get(screenItemInfo.getScreenItemId());
        header.put("leftIcon", leftIcon);
        templateData.put("header", header);

        //content doctorList
        List<Long> collect =new  ArrayList();
        for (Map map:doctorListMap
             ) {
             if(Objects.nonNull(map.get("doctorId"))) {
                 collect.add(Long.valueOf((String) map.get("doctorId")));
             }
        }
        if (CollectionUtil.isEmpty(collect)){
            return null;
        }

        CommonQueryDoctorListParam commonQueryDoctorListParam = new CommonQueryDoctorListParam();
        commonQueryDoctorListParam.setPin(screenItemInfo.getPin());
        commonQueryDoctorListParam.setChannel(DiagChannelEnum.MP.getChannel());
        commonQueryDoctorListParam.setPageIndex(1);
        commonQueryDoctorListParam.setPageSize(collect.size());
        commonQueryDoctorListParam.setUseScene("ScreenAIHealthSteward");
        commonQueryDoctorListParam.setDoctorIds(collect);
        Map<String, Object> extendInfo = new HashMap<>();
        extendInfo.put("tenantType", "JD8888");
        commonQueryDoctorListParam.setExtendInfo(extendInfo);
        DoctorListResultDTO doctorListResultDTO = doctorListService.commonQueryDoctorList(commonQueryDoctorListParam);
        if (CollectionUtil.isEmpty(doctorListResultDTO.getDoctorList())) {
            logger.warn("buildDoctorList-select doctor error");
            return null;
        }

        //跳转医生列表
        List skuBtnList = new ArrayList();
        Map btn = new HashMap();
        btn.put("text", "查看更多医生");
        //https://m.healthjd.com/doctorHospitalList/2?departmentId=33&secondDepartId=7300072&saveDoctorListClickHistory=true
        btn.put("linkUrl", "https://m.healthjd.com/doctorHospitalList/2?departName=&departmentId=" +firstDepartmentId+"&secondDepartId="+secondDepartmentId);
        btn.put("clickType", "link");

        if (MapUtils.isNotEmpty(btn)){
            skuBtnList.add(btn);
        }
        content.put("doctorList", doctorListResultDTO.getDoctorList());
        content.put("skuBtnList", skuBtnList);
        templateData.put("content",content);
        //背景
        String bgImg = diagRecommend_Card_bgImg.get(screenItemInfo.getScreenItemId());
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");

        return templateData;
    }


    /**
     * 推荐内容
     * {
     *   "bgImg": "https:图片路径",
     *   "theme": "green",
     *   "header": {
     *     "title": "猜你想问以下问题"
     *   },
     *   "content": [
     *     {
     *       "desc": "血压总降不下来，可能是因为忽略了这点",
     *       "tags": ["#饮食", "#预防", "#心血管疾病"],
     *       "coverUrl": "https://封面图标地址",
     *       "doctorAvatar": "https://医生头像",
     *       "doctorName": "医生名称",
     *       "jobTitle": "职称",
     *       "jumpUrl": "卡片调整地址"
     *     }
     *   ]
     * }
     *
     * {
     *   "bgImg": "https:图片路径",
     *   "theme": "green",
     *   "header": {
     *     "title": "猜你想问以下问题"
     *   },
     *   "content":  {
     * 		list: [
     * {
     * "desc": "血压总降不下来，可能是因为忽略了这点",
     * "tags": ["#饮食", "#预防", "#心血管疾病"],
     * "coverUrl": "https://封面图标地址",
     * "doctorAvatar": "https://医生头像",
     * "doctorName": "医生名称",
     * "jobTitle": "职称",
     * "jumpUrl": "卡片调整地址"
     * }
     * ]
     *        }
     * }
     * @param contentJsonObject
     * @param screenItemInfo
     * @return
     */
    private Object buildContent(JSONObject contentJsonObject,ScreenItemInfo screenItemInfo){
        Map templateData = new HashMap();

        //header
        Map header = new HashMap();
        header.put("title", "猜您可能想看");
        String leftIcon = diagRecommend_Card_leftIcon.get(screenItemInfo.getScreenItemId());
        header.put("leftIcon", leftIcon);
        templateData.put("header", header);

        //contentNative 给前端页面卡片的正文封装，  queryContentDetail 内容中台
        Long tenantId = Long.valueOf(contentJsonObject.getString("tenantId"));
        Object contentIdsObj = contentJsonObject.get("contentIds");
        List<Map> contentMapList = JsonUtil.parseArray(JsonUtil.toJSONString(contentIdsObj), Map.class);

        List<ContentDTO> contentDetailList = queryContentDetail(tenantId, contentMapList);
        if (CollectionUtil.isEmpty(contentDetailList)){
            return null;
        }
        List<Map> contentList = new ArrayList<>();
        for (ContentDTO dto: contentDetailList
             ) {
            Map<String, Object> contentDetail = new HashMap<>();
            contentDetail.put("contentId", dto.getContentId());
            contentDetail.put("desc", dto.getContentName());
            List<ContentLabelDTO> contentLabelDTOS = dto.getContentLabels();
            List<String> tags = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(contentLabelDTOS)) {
                contentLabelDTOS.stream().forEach(e -> {
                    tags.add("#"+e.getName());
                });
            }
            contentDetail.put("tags", tags);
            contentDetail.put("coverUrl", "http://image.healthjd.com/da/" +dto.getTitlePicUrl());
            if (CollectionUtil.isNotEmpty(dto.getAuthors())) {
                ContentAuthorDTO contentAuthorDTO = dto.getAuthors().get(0);
                contentDetail.put("doctorAvatar", "http://image.healthjd.com/da/"+contentAuthorDTO.getHeadPic());
                contentDetail.put("doctorName", contentAuthorDTO.getAuthorName());
                contentDetail.put("jobTitle", contentAuthorDTO.getTitleName());
            }

            contentDetail.put("jumpUrl",dto.getContentDetailUrl() );
            contentList.add(contentDetail);
        }
        Map map = new HashMap();
        map.put("articleList", contentList);

        templateData.put("content",map);

        //背景
        String bgImg = diagRecommend_Card_bgImg.get(screenItemInfo.getScreenItemId());
        templateData.put("bgImg", bgImg);
        templateData.put("theme","green");
        return templateData;
    }

    /**
     * 获取内容详情
     * @param tenantId
     * @param contentMapList
     * @return
     */
    private List<ContentDTO> queryContentDetail(Long tenantId,List<Map> contentMapList ) {
        List<Long> contentIds = new ArrayList<>();
        for (Map contentMap: contentMapList
        ) {
            Long  contentId = Long.parseLong((String) contentMap.get("contentId"));
            if (Objects.nonNull(contentId)){
                contentIds.add(contentId);
            }
        }
        if (CollectionUtil.isEmpty(contentIds)) {
            return null;
        }
        ContentParam contentParam = new ContentParam();
        contentParam.setTenantId(tenantId);
        contentParam.setContentIds(contentIds);
        contentParam.setPageNo(1);
        contentParam.setPageSize(contentIds.size());
        List<ContentDTO> list = contentExportServiceRpc.queryContentByIds(contentParam);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        //内容状态 1:上线 2:下线
        list.stream().filter(e -> e.getContentStatus() == 1).collect(Collectors.toList());
        return list;
    }

    /**
     * 健康管家回答卡片,卡片id的获取
     * @param healthCardObject
     * @return
     */
    private String getHealthCardNativeId (JSONObject healthCardObject) {
        String cardType = healthCardObject.getString("cardType");
        if (Objects.isNull(cardType)) {
            logger.warn("ScreenAIhealthStewardVega-getHealthCardNativeId-cardType is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR,"算法返回参数异常");
        }
        //cardType为卡片类型（1 健康值；2 健康完整度；3 异常提醒；4 风险提醒
        /**
         * 档案完整度：00010171
         * 健康值总分：00010170
         *
         * 风险提醒：00010164
         * 异常提醒：00010163
         */
        switch (cardType){
            case "1":
                return "00010170";
            case "2":
                return "00010171";
            case "3":
                return "00010163";
            case "4":
                return "00010164";
            default:
                logger.warn("ScreenAIhealthStewardVega-getHealthCardNativeId-cardType is error");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR,"算法返回参数异常");
        }
    }

    /**
     * healthCard
     * 健康档案健康管家猜你想问问题及答案
     * @return
     */
    private Object buildHealthCardTemplateData(JSONObject healthCardObject, ScreenItemInfo screenItemInfo) {
        String cardType = healthCardObject.getString("cardType");
        if (Objects.isNull(cardType)) {
            logger.warn("ScreenAIhealthStewardVega-getHealthCardNativeId-cardType is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR,"算法返回参数异常");
        }
        switch (cardType){
            case "1":
            case "2":return build10163(healthCardObject,screenItemInfo);
            case "3":
                Map map = build10163(healthCardObject,screenItemInfo);

                map.put("bgImg",health_Card_bgImg_cardType3.get(screenItemInfo.getScreenItemId()));
                return map;
            case "4":
                return build10164(healthCardObject,screenItemInfo);
        }
        return null;
    }


    /**
     * {
     *     bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     *     theme: 'green', // green,red，后续可参考走天空之城配置
     *     header: {
     *       leftIcon: 'https://img14.360buyimg.com/imagetools/jfs/t1/154274/20/22382/1870/627c9954E9ff1a839/ea4024c541bf3ad1.png', // 图片路径
     *       title: '异常提醒',
     *     },
     *     content: {
     *       // 黑色文本带色高亮
     *       lightTextArray: [
     *         { text: '小助手查不到您的相关指标信息，补充后我来帮您智能分析～' },
     *         { text: '测试高亮文案' }, // light特殊高亮文本，值为高亮颜色
     *         { text: 'sdfasdfsd' },
     *       ],
     *       healthList: [
     *         {
     *           text: '舒张压舒张压',
     *           icon: 'url地址',
     *           iconText: '高',
     *           iconClass: 'healthListIconClass',
     *           rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         },
     *         {
     *           text: '舒张压舒张压',
     *           icon: 'url地址',
     *           iconText: '高',
     *           iconClass: 'healthListIconClass',
     *           rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         },
     *       ],
     *     },
     *     action: {
     *       itemClick: (item: any) => {
     *         console.log(1111, item)
     *       }
     *     }
     *   }
     * @return
     */
    private Object build10164(JSONObject healthCardObject, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();


        Map lightText = new HashMap();
        lightText.put("text",healthCardObject.getString("desc"));
        List<Map> lightTextArray = Arrays.asList(lightText);
        List healthList = new ArrayList();
        List<JSONObject> detail = JsonUtil.parseArray(healthCardObject.getString("details"),JSONObject.class);
        for (JSONObject jsonObject : detail) {
            Map map = new HashMap();
            map.put("text",jsonObject.getString("name"));
            map.put("iconText",jsonObject.getString("tag"));
            map.put("rightIcon",health_Card_rightIcon.get(screenItemInfo.getScreenItemId()));
            String clickType = "event";
            if (jsonObject.containsKey("jumpUrl")){
                clickType = "link";
            }
            map.put("clickType",clickType);
            map.put("linkUrl",jsonObject.getString("jumpUrl"));
            healthList.add(map);
        }

        Map content = new HashMap();
        content.put("lightTextArray",lightTextArray);
        content.put("healthList",healthList);
        Map header = new HashMap();
        header.put("title",healthCardObject.getString("title"));
        header.put("leftIcon",health_Card_leftIcon.get(screenItemInfo.getScreenItemId()));



        templateData.put("header",header);
        templateData.put("content",content);
        templateData.put("bgImg",health_Card_bgImg.get(screenItemInfo.getScreenItemId()));
        templateData.put("theme","green");
        return templateData;
    }

    /**
     *[
     *         {
     *             "messageType": 1,
     *             "class": "com.jd.health.patient.dto.SmartAssistantOutputDTO",
     *             "contentType": 3,
     *             "content": "健康值是京东健康基于牛津健康联盟4-4-60模型，基于您当前的健康档案数据实时评估此数据下的健康状况、疾病风险及健康行为的综合性评估方案。分值越高，代表健康状况越好。\n健康值仅表示您当前档案数据的评估，分值仅供个人健康参考，不代表您的真实健康状况，不具备医学诊疗意义，如您有任何不适请及时就医。"
     *         },
     *         {
     *             "messageType": 1,
     *             "detail": [
     *                 {
     *                     "buttonType": 2,
     *                     "name": "健康值总分538分",
     *                     "tag": "待提升",
     *                     "class": "com.jd.health.patient.dto.SmartAssistantOutputDetailDTO",
     *                     "jumpUrl": "https://laputa-yf.jd.com/healthValue/home/index?patientId=1190361973629&tenantUnid=8888_3_hy-healthValue_2_66aquq"
     *                 }
     *             ],
     *             "nativeId": "00010163",
     *             "title": "健康值",
     *             "class": "com.jd.health.patient.dto.SmartAssistantOutputDTO",
     *             "contentType": 2,
     *             "desc": "Hi，以下是您的分数明细，有疑问可以向我提问噢～"
     *         }
     *     ]
     *
     *
     *
     * {
     *     bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     *     theme: 'green', // green,red，后续可参考走天空之城配置
     *     header: {
     *       leftIcon: 'https://img14.360buyimg.com/imagetools/jfs/t1/154274/20/22382/1870/627c9954E9ff1a839/ea4024c541bf3ad1.png', // 图片路径
     *       title: '异常提醒',
     *     },
     *     content: {
     *       // 黑色文本带色高亮
     *       lightTextArray: [
     *         { text: '小助手查不到您的相关指标信息，补充后我来帮您智能分析～' },
     *         { text: '测试高亮文案' }, // light特殊高亮文本，值为高亮颜色
     *         { text: 'sdfasdfsd' },
     *       ],
     *       healthList: [
     *         {
     *           text: '舒张压舒张压舒',
     *           icon: 'url地址',
     *           iconText: '中',
     *           iconClass: 'healthListIconClass',
     *           rightButtonText: '去查看',
     *           clickType: 'link',
     *           linkUrl: '跳转地址',
     *         }
     *       ],
     *     }
     *   }
     * @return
     */
    private Map build10163(JSONObject healthCardObject, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();


        Map lightText = new HashMap();
        lightText.put("text",healthCardObject.getString("desc"));
        List<Map> lightTextArray = Arrays.asList(lightText);
        List healthList = new ArrayList();
        List<JSONObject> detail = JsonUtil.parseArray(healthCardObject.getString("details"),JSONObject.class);
        for (JSONObject jsonObject : detail) {
            Map map = new HashMap();
            map.put("text",jsonObject.getString("name"));
            map.put("iconText",jsonObject.getString("tag"));
            map.put("rightButtonText",jsonObject.getString("buttonName"));
            if (StringUtil.isBlank(jsonObject.getString("buttonName"))){
                map.put("rightIcon",health_Card_rightIcon.get(screenItemInfo.getScreenItemId()));
            }
            String clickType = "event";
            if (jsonObject.containsKey("jumpUrl")){
                clickType = "link";
            }
            map.put("clickType",clickType);
            map.put("linkUrl",jsonObject.getString("jumpUrl"));
            healthList.add(map);
        }

        Map content = new HashMap();
        content.put("lightTextArray",lightTextArray);
        content.put("healthList",healthList);
        Map header = new HashMap();
        header.put("title",healthCardObject.getString("title"));
        header.put("leftIcon",health_Card_leftIcon.get(screenItemInfo.getScreenItemId()));



        templateData.put("header",header);
        templateData.put("content",content);
        templateData.put("bgImg",health_Card_bgImg.get(screenItemInfo.getScreenItemId()));
        templateData.put("theme","green");
        return templateData;
    }


}