package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ScreenRecordSessionParam;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.SessionMidParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author gaoyanguo3
 * @description: 心情树洞
 * @date 2024/09/19 09:48
 */
public class FrontFassRobotMoodTreeHoldVega extends SingletonScript {

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private RedisLock redisLock;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    @Autowired
    private ImQueryExportRpc imQueryExportRpc;

    private static final List<String> questions = Arrays.asList(
            "中年危机真的存在吗？",
            "如何与青春期的孩子沟通？",
            "如何培养独立自主的能力？",
            "“网瘾”真的一无是处吗？",
            "如何应对诱惑保持婚姻忠诚？",
            "网络时代如何平衡虚拟世界和现实生活？",
            "父母如何帮孩子树立正确的人生观？",
            "该如何面对生活中的“不如意”？",
            "青春期的性教育怎么聊？",
            "中年危机vs中年良机，如何化挑战为机遇？",
            "青春期规划：如何找到人生方向？",
            "亲子关系重塑：如何在尊重中实现共同成长？",
            "婚姻生活中如何重燃爱火？",
            "压力管理小妙招？",
            "“拖延症”怎么破解？",
            "怎样维系老友谊，发展新人脉？"
    );

    private ChatMessage chatMessage;

    @Autowired
    private ScreenItemInfoCacheService screenItemInfoCacheService;

    @Override
    public Object run(Binding binding) {
        JSONObject result = new JSONObject();
        logger.info("FrontFassRobotMoodTreeHoldVega -> run:{}", JSON.toJSONString(binding));
        ScreenItemInfo screenItemInfo = null;
        String userPin = null;
        Long   recordId = null;

        // 页面来源  开屏： openScreen   IM: im
        String sourcePage = (String)binding.getVariable("sourcePage");

        // false 代表前台按钮 true: 代表： 后台逻辑
        boolean handlerHotQuestionTop = false;
        if (binding.hasVariable("screenItemInfo")) {
            screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            handlerHotQuestionTop = true;
            userPin = screenItemInfo.getPin();
            recordId = screenItemInfo.getScreenRecordId();
        } else {
            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordIdObj)) {
                logger.error("FrontFassRobotMoodTreeHoldVega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("FrontFassRobotMoodTreeHoldVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            userPin = (String) pinObj;
            recordId = (Long) screenRecordIdObj;
        }

        //加锁
        String lockKey = "front_fass_mood_tree_hold_" + userPin;
        try {
            final boolean lock = redisLock.tryLock(lockKey, PfinderContext.getInstance().traceId(), 1, TimeUnit.MINUTES);
            if (!lock) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            if (Objects.isNull(screenItemInfo)) {
                final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
                final String str = jimRedisService.get(cacheKey);
                screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);
            }
            screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.MOOD_TREE_HOLE.getCode());
            ScreenRecordSessionParam recordSessionParam = new ScreenRecordSessionParam();
            recordSessionParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
            recordSessionParam.setUserPin(screenItemInfo.getPin());
            recordSessionParam.setScreenItemId(screenItemInfo.getScreenItemId());
            recordSessionParam.setChatBotPin(screenItemInfo.getChatBotPin());
            recordSessionParam.setRobotSceneFlag(ChatbotBizCodeEnum.MOOD_TREE_HOLE.getCode());
            screenToolService.startRecordSession(recordSessionParam);

            //判断用户是否是连续点击心情树洞按钮，中间没有发送其他消息
            //查询用户消息，判断最后一条消息是否是心情树洞卡片
            final Boolean isMoodTreeHoldCard = checkLastMsgIsMoodTreeHoldCard(screenItemInfo);
            logger.info("FrontFassRobotMoodTreeHoldVega -> run | chatMessage:{}", JSON.toJSONString(chatMessage));
            logger.info("FrontFassRobotMoodTreeHoldVega -> run | isMoodTreeHoldCard:{}", isMoodTreeHoldCard);
            logger.info("FrontFassRobotMoodTreeHoldVega -> run | pin={},screenRecordId={}, sourcePage:{}",userPin,recordId, sourcePage);

            if (Objects.equals(sourcePage,"openScreen")) {
                //否
                //1.新建算法chat_code
                sendNewMoodTreeHoldCard(userPin, recordId, screenItemInfo,handlerHotQuestionTop);
            } else {
                if (isMoodTreeHoldCard){
                    //是
                    //更新卡片内容   00010224	心情树洞猜你想问卡片
                    final JSONObject jsonObject = buildUpdateMsg(screenItemInfo,handlerHotQuestionTop);
                    updateChatMsg(recordId, chatMessage.getMid(), userPin, jsonObject, screenItemInfo);
                }else {
                    sendNewMoodTreeHoldCard(userPin, recordId, screenItemInfo,handlerHotQuestionTop);
                }
            }


        } catch (Throwable throwable) {
            logger.error("FrontFassRobotMoodTreeHoldVega -> run | throwable", throwable);
            result.put("isSuccess", Boolean.FALSE);
            return result;
        } finally {
            redisLock.unLock(lockKey, PfinderContext.getInstance().traceId());
        }

        return result;
    }

    private void sendNewMoodTreeHoldCard(String userPin, Long recordId, ScreenItemInfo screenItemInfo,boolean handlerHotQuestionTop) {
        //否
        //1.新建算法chat_code
        createNewChatCode(userPin, recordId, screenItemInfo);

        //2.发送欢迎语
        // 00010223: 心情树洞欢迎卡片
        sendGreetingMsg(recordId, screenItemInfo);

        List<String> queList =new ArrayList<>(3);
        Collections.shuffle(questions);

        // 只处理后台调用
        if (handlerHotQuestionTop){
            queList = buildPopQuestionList(screenItemInfo);
        }
        if (CollectionUtil.isEmpty(queList)){
            //随机取三个问题
            queList = questions.subList(0, 3);
        }
        //3.发送心情树洞卡片  00010224	心情树洞猜你想问卡片
        sendMoodTreeHoldHotQuestionCard(screenItemInfo, queList);
    }

    private List<String>  buildPopQuestionList(ScreenItemInfo screenItemInfo) {
        String contentId = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_CONTENT_ID);
        logger.info("FrontFassRobotMoodTreeHoldVega -> run contentId:{}", contentId);
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, screenItemInfo.getPin(), screenItemInfo.getScreenItemId(), contentId);
        String popupResult = jimRedisService.get(popupKey);
        logger.info("FrontFassRobotMoodTreeHoldVega -> run contentId:{},popupResult={}", contentId,popupResult);
        List<String> queList =new ArrayList<>();
        if (StringUtil.isNotBlank(popupResult)){
            UserTagNewsDTO userTagNewsDTO = JsonUtil.parseObject(popupResult,UserTagNewsDTO.class);
            if (Objects.nonNull(userTagNewsDTO) && Objects.equals(userTagNewsDTO.getContentType(),"moodHole")){
                queList.add(userTagNewsDTO.getNewsContent());
                //从列表中随机取出两个，并且要和userTagNewsDTO.getNewsContent() 的内容不一样的
                List<String> newQuestionList =new ArrayList<>();
                newQuestionList.addAll(questions);
                newQuestionList.remove(userTagNewsDTO.getNewsContent());
                Collections.shuffle(newQuestionList);
                List<String> configList = newQuestionList.subList(0, 2);
                queList.addAll(configList);
            }
        }
        return queList;
    }

    private JSONObject buildUpdateMsg(ScreenItemInfo screenItemInfo,boolean handlerHotQuestionTop) {
        //随机取三个问题
        Collections.shuffle(questions);
        List<String> queList =new ArrayList<>(3);
        // 只处理后台调用
        if (handlerHotQuestionTop){
            queList = buildPopQuestionList(screenItemInfo);
        }
        if (CollectionUtil.isEmpty(queList)){
            queList = questions.subList(0, 3);
        }
        JSONObject jsonObject1 = buildChat(queList, screenItemInfo);
        if (jsonObject1 == null) {
            return null;
        }
        jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject1.put("chatbotMsg", true);
        //jsonObject1.put("actionCode", "001153");
        logger.info("FrontFassRobotMoodTreeHoldVega -> buildUpdateMsg | jsonObject1:{}", jsonObject1.toJSONString());
        return jsonObject1;
    }


    private void updateChatMsg(Long screenRecordId, Long mid, String userPin, JSONObject jsonObject, ScreenItemInfo screenItemInfo) {
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenRecordId);
        screenRecordParam.setUserPin(userPin);
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        if (screenRecord == null) {
            return;
        }
        QueryChatParam chatParam = new QueryChatParam();
        String extInfo = screenRecord.getExtInfo();
        if (StringUtil.isBlank(extInfo)) {
            return;
        }
        JSONObject jsonObject2 = JsonUtil.parseObject(extInfo);
        chatParam.setAppId(DongDongAppEnum.fromTenant(jsonObject2.getString("tenantType")).getDoctorApp());
        chatParam.setSid(screenRecord.getSid());
        chatParam.setMid(mid);
        chatParam.setPin(userPin);
        chatParam.setOriginalChange(true);
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(chatParam);
        if (commonChatMessage == null) {
            return;
        }
        SessionMidParam param = new SessionMidParam();
        param.setSid(screenRecord.getSid());
        param.setMid(mid.toString());
        param.setApp(commonChatMessage.getFrom().getApp());
        param.setClientType(commonChatMessage.getFrom().getClientType());

        param.setPin(screenItemInfo.getChatBotPin());
        String change = StringUtil.isNotBlank(commonChatMessage.getOriginalChangeString()) ? commonChatMessage.getOriginalChangeString() : commonChatMessage.getBody().getChange();
        JSONObject jsonObject3 = new JSONObject();
        if (StringUtil.isNotBlank(change)) {
            jsonObject3 = JsonUtil.parseObject(change);
        }
        jsonObject3.putAll(jsonObject);
        param.setChangeJson(JsonUtil.toJSONString(jsonObject3));
        if (StringUtil.isNotBlank(change)) {
            JSONObject jsonObject4 = JsonUtil.parseObject(change);
            if (jsonObject4.containsKey("timeStamp")) {
                param.setTimeStamp(jsonObject4.getLong("timeStamp"));
            }
        }
        imQueryExportRpc.updateMsgByMid(param);
    }

    /**
     * 检查最后一条消息是否是心情树卡片
     *
     * @param itemInfo 包含屏幕项目信息的对象
     * @return 如果最后一条消息是心情树卡片则返回 true，否则返回 false
     */
    private Boolean checkLastMsgIsMoodTreeHoldCard(ScreenItemInfo itemInfo) {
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
            if (!Objects.equals(nativeId, "00010224")) {
                return false;
            }
            this.setChatMessage(chatMessage);
            return true;
        }
        return false;
    }

    private void createNewChatCode(String userPin, Long recordId, ScreenItemInfo screenItemInfo) {
        final Map chatCode = createAiChatCode(screenItemInfo, screenItemInfo.getSid(), false);

        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(recordId);
        screenRecordParam.setUserPin(userPin);
        screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        //修改chatCode
        if (Objects.nonNull(screenRecord) && StringUtil.isNotBlank(screenRecord.getExtInfo())) {
            String extInfo = screenRecord.getExtInfo();
            JSONObject jsonObject = JSON.parseObject(extInfo);
            if (Objects.nonNull(jsonObject)) {
                jsonObject.put("chatCode", chatCode.get("chatCode"));
                screenRecordParam.setExtInfo(jsonObject.toJSONString());
                screenToolExportRpc.saveScreenRecord(screenRecordParam);
            }
        }
    }

    /**
     * 发送心情树洞热门问题卡片
     *
     * @param screenItemInfo
     * @param queList
     */
    private void sendMoodTreeHoldHotQuestionCard(ScreenItemInfo screenItemInfo, List<String> queList) {
        JSONObject jsonObject1 = buildChat(queList, screenItemInfo);
        if (jsonObject1 == null) {
            return;
        }
        jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject1.put("chatbotMsg", true);
        jsonObject1.put("screenRecordId", screenItemInfo.getScreenRecordId());
        //jsonObject1.put("actionCode", "001153");
        jsonObject1.put("robotSceneFlag", screenItemInfo.getRobotSceneFlag());
        DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject1);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
    }

    /**
     * 发送心情树洞功能介绍语
     *
     * @param recordId
     * @param screenItemInfo
     */
    private void sendGreetingMsg(Long recordId, ScreenItemInfo screenItemInfo) {
        JSONObject jsonObject = buildMoodTreeHoldGreetingCardMsg();
        jsonObject.put("screenRecordId", recordId);
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("isError", false);
        jsonObject.put("robotSceneFlag",screenItemInfo.getRobotSceneFlag());
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }


    private JSONObject buildMoodTreeHoldGreetingCardMsg() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "template2");
        jsonObject.put("nativeId", "00010223");
        jsonObject.put("templateData", buildTreeHoldGreetingTemplateData());
        return jsonObject;
    }


    private Object buildTreeHoldGreetingTemplateData() {
        Map templateData = new HashMap();
        Map header = new HashMap();
        header.put("title", "嗨，你好呀，欢迎进入心情树洞。");
        header.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/28350/36/23859/15161/66f047e9F8a479f1f/e30e4a3223fba248.png");
        header.put("bgImage", "https://img12.360buyimg.com/imagetools/jfs/t1/91365/36/49060/26458/66f0fa46Fbbb9f444/1516906426010064.png");

        Map content = new HashMap();
        content.put("content", "无论日常点滴、学习职场、心情起伏、爱情迷茫，都可以找我聊聊天。我在听~");

        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }


    private Map createAiChatCode(ScreenItemInfo screenItemInfo, String sid, boolean isNewTopic) {
        Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get("createJDHChatFass");
        if (MapUtils.isNotEmpty(objectMap)) {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", screenItemInfo);
            faasParam.put("userPin", screenItemInfo.getPin());
            faasParam.put("sid", sid);
            faasParam.put("isNewTopic", isNewTopic);
            return fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
        }
        return null;
    }


    /**
     * @param queList
     * @param info
     * @return
     */
    private JSONObject buildChat(List<String> queList, ScreenItemInfo info) {
        if (CollectionUtil.isEmpty(queList)) {
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010224");
        resultAddChat.put("templateData", buildTemplateData(queList));

        return resultAddChat;
    }


    private Object buildTemplateData(List<String> queList) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        if (CollectionUtil.isNotEmpty(queList)) {
            for (String que : queList) {
                if (StringUtil.isBlank(que)) {
                    continue;
                }
                Map map = new HashMap();
                String clickType = "event";
                map.put("text", que);
                map.put("clickType", clickType);
                healthList.add(map);
            }
        }
        Map header = new HashMap();
        header.put("title", "心情树洞");
        header.put("subTitle", "可以试试聊这些或者直接输入，我来帮您寻找内心的答案。");
        header.put("icon", "https://img12.360buyimg.com/imagetools/jfs/t1/107282/32/52453/2046/66f047deFc46fc676/d6db1ec2be2c72d5.png");
        header.put("bgImage", "https://img13.360buyimg.com/imagetools/jfs/t1/5899/6/24697/15032/66f049b9Fe70ecd38/fb273641a951f976.png");

        Map content = new HashMap();
        content.put("healthList", healthList);

        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }

    public ChatMessage getChatMessage() {
        return chatMessage;
    }

    public void setChatMessage(ChatMessage chatMessage) {
        this.chatMessage = chatMessage;
    }
}

