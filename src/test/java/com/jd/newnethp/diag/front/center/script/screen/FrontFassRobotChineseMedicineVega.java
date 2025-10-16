package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.dto.ContentParagraphDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.marketing.MaterialConfigRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotGenerateContentService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ScreenRecordSessionParam;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.base.ChatMessageBodyTemplate;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.apache.commons.collections4.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 对话机器人看病买药中医养生脚本
 * @date 2024/11/25 15:53
 */
public class FrontFassRobotChineseMedicineVega extends SingletonScript {

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private ScreenToolService screenToolService;
    @Resource
    private JimRedisService jimRedisService;

    @Autowired
    private MaterialConfigRpcService materialConfigRpcService;
    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;
    @Autowired
    private RobotGenerateContentService robotGenerateContentService;
    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private RedisLock redisLock;

    private static final String  DEFAULT_TEXT ="了解中医养生小知识，调理健康好身体，找我就对啦！";

    private static final Map<String,List<Long>>   special_show_items =new HashMap<>();
    static {
        special_show_items.put("special_show_items",Arrays.asList(165L));
    }

    private static final Map<Long,String>  TEXT_CONFIG  = new HashMap<>();
    static {
        TEXT_CONFIG.put(165L,"了解自身中医体质，调理健康好身体，有任何问题，都可以问我！");
    }



    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotChineseMedicineVega -> run:{}", JSON.toJSONString(binding));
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
        JSONObject result = new JSONObject();
        String userPin = (String) pinObj;
        Long recordId = (Long) screenRecordIdObj;

        //加锁
        String lockKey = "front_fass_robot_chinese_medicine_" + userPin;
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
            // 新增特殊逻辑
            Long  screenItemId = screenItemInfo.getScreenItemId();
            String text = TEXT_CONFIG.getOrDefault(screenItemId,DEFAULT_TEXT);
            List<Long> specialShowItems = special_show_items.getOrDefault("special_show_items", new ArrayList<>());
            if (specialShowItems.contains(screenItemId)){
                final Boolean isTipCard = checkLastMsgIsTipCard(screenItemInfo);
                logger.info("FrontFassRobotAskMedicineVega.special -> run | isTipCard:{}", isTipCard);
                // 目前只发
                if (!isTipCard){
                    sendSpecialNewCard(screenItemInfo,text);
                }
            }else {
                // 如果是开屏，则强制推送新的卡片
                if (Objects.equals(sourcePage, "openScreen")) {
                    sendNewTipCard(screenItemInfo,text);
                } else {
                    final Boolean isTipCard = checkLastMsgIsTipCard(screenItemInfo);
                    logger.info("FrontFassRobotAskMedicineVega -> run | isTipCard:{}", isTipCard);

                    if (isTipCard) {
                        //是
                        //更新卡片内容
                        final String contentId = getContentId(screenItemInfo);
                        final JSONObject jsonObject = getTipCard(screenItemInfo, contentId);
                        screenToolService.updateChatMsg(recordId, chatMessage.getMid(), userPin, jsonObject);
                    } else {
                        //否
                        sendNewTipCard(screenItemInfo,text);
                    }
                }
            }
        } catch (Throwable throwable) {
            logger.error("FrontFassRobotAskMedicineVega -> run | throwable", throwable);
            result.put("isSuccess", Boolean.FALSE);
            return result;
        } finally {
            redisLock.unLock(lockKey, PfinderContext.getInstance().traceId());
        }

        return result;
    }

    private void sendNewTipCard(ScreenItemInfo screenItemInfo,String text) {
        final String contentId = getContentId(screenItemInfo);
        sendGreetingMsg(screenItemInfo,text);
        sendTipCard(screenItemInfo, contentId);
    }


    /**
     * 新的
     * @param screenItemInfo
     */
    private void sendSpecialNewCard(ScreenItemInfo screenItemInfo,String text){
        // 发送卡片
        sendSpecialGuessCard(screenItemInfo,text);
    }

    private void sendSpecialGuessCard(ScreenItemInfo screenItemInfo,String text) {
        JSONObject jsonObject = getNewGuessTraceAsk(screenItemInfo,text);

        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }

    @NotNull
    private JSONObject getNewGuessTraceAsk(ScreenItemInfo screenItemInfo,String text) {
        List<JSONObject> specialGuessTraceAsk = getSpecialGuessTraceAsk();

        JSONObject dataObj = new JSONObject();
        dataObj.put("title", "您还可以这样问");
        dataObj.put("list", specialGuessTraceAsk);

        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "guessTrackAsk");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        resultAddChat.put("lastEnd", true);
        List<JSONObject> jsonObjectList = Collections.singletonList(resultAddChat);


        JSONObject jsonObject= new JSONObject();
        jsonObject.put("msgType", ImMsgTypeEnum.TEXT.getCode());
        jsonObject.put("text", text);
        jsonObject.put("nativeId", "00010213");
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("isEvaluation", false);
        jsonObject.put("isfinish", true);
        jsonObject.put("streamChatId",UUID.randomUUID().toString());
        jsonObject.put("isError", false);
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("attachment", jsonObjectList);
        return jsonObject;
    }

    @Nullable
    private String getContentId(ScreenItemInfo screenItemInfo) {
        //预发
        //final List<AdvertGroupResult> advertGroupResults = materialConfigRpcService.queryMaterialAdverts(Collections.singletonList("07601244"));
        //线上
        final List<AdvertGroupResult> advertGroupResults = materialConfigRpcService.queryMaterialAdverts(Collections.singletonList("07710437"));
        //若无今日贴士，则不推送
        if (CollectionUtils.isEmpty(advertGroupResults)) {
            return null;
        }

        final AdvertGroupResult advertGroupResult = advertGroupResults.get(0);
        final List<AdvertResult> list = advertGroupResult.getList();
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        final AdvertResult advertResult = list.get(0);
        final String desc = advertResult.getDesc();
        if (!Objects.equals(DateUtil.getDate(), desc)) {
            logger.info("FrontFassRobotChineseMedicineVega -> getContentDTO | 今日无有效贴士，pin:{}", screenItemInfo.getPin());
        }

        final List<String> comment = advertResult.getComment();
        logger.info("FrontFassRobotChineseMedicineVega -> getContentDTO | comment:{}", JSON.toJSONString(comment));
        //兜底小贴士ID
        String contentId = "95646341250048";
        if (StringUtil.isBlank(contentId)) {
            logger.info("FrontFassRobotChineseMedicineVega -> getContentDTO | 当前无有效小贴士id");
            return null;
        }

        return contentId;
    }


    private Boolean checkLastMsgIsTipCard(ScreenItemInfo itemInfo) {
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
            if (!Objects.equals(type, "template2") && !Objects.equals(type,"text")) {
                return false;
            }
            ChatMessageBodyTemplate template = chatMessage.getBody().getTemplate();
            if (Objects.isNull(template)){
                return false;
            }

            final String nativeId = chatMessage.getBody().getTemplate().getNativeId();
            if (!Objects.equals(nativeId, "00010213")) {
                return false;
            }
            this.setChatMessage(chatMessage);
            return true;
        }
        return false;
    }


    private void sendGreetingMsg(ScreenItemInfo screenItemInfo,String  text) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", text);
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("isEvaluation", false);
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("isError", false);
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }


    private void sendTipCard(ScreenItemInfo screenItemInfo, String contentId) {
        final JSONObject jsonObject = getTipCard(screenItemInfo, contentId);
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }

    @NotNull
    private JSONObject getTipCard(ScreenItemInfo screenItemInfo, String contentId) {
        final JSONObject healthTipCard = buildHotTipCard(contentId);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        jsonObject.put("nativeId", "00010213");
        jsonObject.put("templateData", healthTipCard);
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("isEvaluation", false);
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("isError", false);
        return jsonObject;
    }

    private JSONObject buildHotTipCard(String contentId) {
        if (StringUtil.isBlank(contentId)) {
            return null;
        }
        ContentParam contentParam = new ContentParam();
        contentParam.setContentId(Long.parseLong(contentId));
        ContentDTO contentDTO = contentExportServiceRpc.queryContentById(contentParam);
        //如果查询内容为空，直接返回
        if (Objects.isNull(contentDTO) || !contentDTO.getContentStatus().equals(1) || CollectionUtils.isEmpty(contentDTO.getContentParagraphs())) {
            return null;
        }
        //构建贴士内容放入
        JSONObject card = new JSONObject();
        card.put("sendFlag", true);
        card.put("title", "每日养生");
        card.put("contentTitle", contentDTO.getContentName());
        card.put("month", DateUtil.getMonth() + "月");
        card.put("day", DateUtil.getDay());
        card.put("weekDay", DateUtil.getWeek());
        if (StringUtil.isNotEmpty(contentDTO.getTitlePicUrl())) {
            if (contentDTO.getTitlePicUrl().contains("https")) {
                card.put("contentPic", contentDTO.getTitlePicUrl());
            } else {
                card.put("contentPic", "https://img10.360buyimg.com/imagetools/" + contentDTO.getTitlePicUrl());
            }
        } else {
            card.put("contentPic", "https://jkimg10.360buyimg.com/pop/jfs/t1/3039/38/22449/3351938/6687a5fbF5a3d256f/8a542285d9becdd4.png");
        }
        StringBuilder sb = new StringBuilder();
        for (ContentParagraphDTO contentParagraph : contentDTO.getContentParagraphs()) {
            if ("2".equals(contentParagraph.getParagraphCode())) {
                sb.append(contentParagraph.getParagraphContent());
            }
        }
        card.put("content", sb.toString());
        card.put("contentId", contentDTO.getContentId());
        //构造猜你追问
        card.put("guessTraceAsk", getGuessTraceAsk(contentDTO));
        return card;
    }


    private List<JSONObject> getGuessTraceAsk(ContentDTO contentDTO) {

        //构造猜你追问
        List<String> questions = robotGenerateContentService.genContentFollowupQuestion(contentDTO);

        List<JSONObject> jsonObjects = new ArrayList<>(getSpecialGuessTraceAsk());

        if (CollectionUtil.isNotEmpty(questions)) {
            JSONObject jsonObject2 = new JSONObject();
            jsonObject2.put("text", questions.get(0));
            jsonObjects.add(jsonObject2);
        }

        return jsonObjects;
    }


    private List<JSONObject>  getSpecialGuessTraceAsk(){
        List<JSONObject> jsonObjects = new ArrayList<>();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("text", "拍舌苔，5s快速测体质");
        jsonObject.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/260485/10/24509/2727/67be8d51F7e5b43fe/175b43841f31b32b.png");
        jsonObject.put("url", "https://laputa.jd.com/jdh-tongue-diagnose/diagnose/home?sourcechannelid=jdjiankangzhushou&rephoto=1&hy_entry=JDsearchJKZS_AIShezhen");
        jsonObject.put("rightIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/241873/3/24917/5875/674d6e91Fe8a83f6c/6f2fd68d55761a20.png");
        jsonObjects.add(jsonObject);

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("text", "拍面相，测中医五行体质");
        jsonObject1.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/260485/10/24509/2727/67be8d51F7e5b43fe/175b43841f31b32b.png");
        jsonObject1.put("url", "https://laputa.jd.com/healthAssess/assess/assessProcedure?tenantCode=hm&tenantChannel=hmSelf&sopId=19");
        jsonObject1.put("rightIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/241873/3/24917/5875/674d6e91Fe8a83f6c/6f2fd68d55761a20.png");
        jsonObjects.add(jsonObject1);
        return jsonObjects;
    }


    private ChatMessage chatMessage;

    public ChatMessage getChatMessage() {
        return chatMessage;
    }

    public void setChatMessage(ChatMessage chatMessage) {
        this.chatMessage = chatMessage;
    }


}
