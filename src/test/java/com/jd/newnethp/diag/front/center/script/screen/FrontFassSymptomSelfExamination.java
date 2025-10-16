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
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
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
 * @author lijinzhao6
 * @description: 症状自查脚本
 * @date 2024/7/1 14:48
 */
public class FrontFassSymptomSelfExamination extends SingletonScript {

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
    @Autowired
    private ScreenItemInfoCacheService screenItemInfoCacheService;

    private static final List<String> questions = Arrays.asList("腹泻了如何明确病因？", "皮肤瘙痒可能是什么病？", "经常打喷嚏是什么原因？", "发烧了如何明确病因？", "总是头痛可能是什么病？", "容易口腔溃疡是什么原因？", "经常牙龈出血怎么办？", "总是咳嗽可能是什么病？", "手脚总是脱皮怎么办？", "经常犯困可能是什么疾病？", "注意力不集中是什么原因？", "头皮容易出油是为什么？");
    private static final List<String> question_highlight = Arrays.asList("腹泻", "皮肤瘙痒", "打喷嚏", "发烧", "头痛", "口腔溃疡", "牙龈出血", "咳嗽", "脱皮", "犯困", "注意力不集中", "出油");


    private ChatMessage chatMessage;

    @Override
    public Object run(Binding binding) {
        JSONObject result = new JSONObject();
        logger.info("FrontFassSymptomSelfExamination -> run:{}", JSON.toJSONString(binding));
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        if (Objects.isNull(screenRecordIdObj)) {
            logger.error("Robot4GuessWantVega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 页面来源  开屏： openScreen   IM: im
        String sourcePage = (String) binding.getVariable("sourcePage");
        logger.info("FrontFassSymptomSelfExamination -> run sourcePage:{}", sourcePage);
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("Robot4GuessWantVega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String) pinObj;
        Long recordId = (Long) screenRecordIdObj;

        //加锁
        String lockKey = "front_fass_symptom_self_examination_" + userPin;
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
            screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode());
            ScreenRecordSessionParam recordSessionParam = new ScreenRecordSessionParam();
            recordSessionParam.setScreenRecordId(Long.parseLong(recordId.toString()));
            recordSessionParam.setUserPin(userPin);
            recordSessionParam.setScreenItemId(screenItemInfo.getScreenItemId());
            recordSessionParam.setChatBotPin(screenItemInfo.getChatBotPin());
            recordSessionParam.setRobotSceneFlag(screenItemInfo.getRobotSceneFlag());
            screenToolService.startRecordSession(recordSessionParam);

            //判断用户是否是连续点击症状自查按钮，中间没有发送其他消息
            //查询用户消息，判断最后一条消息是否是症状自查卡片
            final Boolean isSelfCheckCard = checkLastMsgIsSelfCheckCard(screenItemInfo);
            logger.info("FrontFassSymptomSelfExamination -> run | chatMessage:{}", JSON.toJSONString(chatMessage));
            logger.info("FrontFassSymptomSelfExamination -> run | isSelfCheckCard:{}", isSelfCheckCard);

            // 如果是开屏，则强制推送新的卡片
            if (Objects.equals(sourcePage, "openScreen")) {
                sendNewSelfCheckCard(userPin, recordId, screenItemInfo);
            } else {
                if (isSelfCheckCard) {
                    //是
                    //更新卡片内容
                    final JSONObject jsonObject = buildUpdateMsg(screenItemInfo);
                    updateChatMsg(recordId, chatMessage.getMid(), userPin, jsonObject, screenItemInfo);
                } else {
                    //否
                    //1.新建算法chat_code
                    sendNewSelfCheckCard(userPin, recordId, screenItemInfo);
                }
            }

        } catch (Throwable throwable) {
            logger.error("FrontFassSymptomSelfExamination -> run | throwable", throwable);
            result.put("isSuccess", Boolean.FALSE);
            return result;
        } finally {
            redisLock.unLock(lockKey, PfinderContext.getInstance().traceId());
        }

        return result;
    }

    private void sendNewSelfCheckCard(String userPin, Long recordId, ScreenItemInfo screenItemInfo) {
        //否
        //1.新建算法chat_code
        createNewChatCode(userPin, recordId, screenItemInfo);

        //2.发送欢迎语
        sendGreetingMsg(recordId, screenItemInfo);

        //随机取三个问题
        final List<String> strings = JSON.parseArray(JSON.toJSONString(questions), String.class);
        Collections.shuffle(strings);
        List<String> queList = strings.subList(0, 3);

        //3.发送症状自查卡片
        sendSelfCheckCard(screenItemInfo, queList);
    }

    private JSONObject buildUpdateMsg(ScreenItemInfo screenItemInfo) {
        //随机取三个问题
        final List<String> strings = JSON.parseArray(JSON.toJSONString(questions), String.class);
        Collections.shuffle(strings);
        List<String> queList = strings.subList(0, 3);
        JSONObject jsonObject1 = buildChat(queList, screenItemInfo);
        if (jsonObject1 == null) {
            return null;
        }
        jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject1.put("chatbotMsg", true);
        logger.info("FrontFassSymptomSelfExamination -> buildUpdateMsg | jsonObject1:{}", jsonObject1.toJSONString());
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

    private Boolean checkLastMsgIsSelfCheckCard(ScreenItemInfo itemInfo) {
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

    private void sendSelfCheckCard(ScreenItemInfo screenItemInfo, List<String> queList) {
        JSONObject jsonObject1 = buildChat(queList, screenItemInfo);
        if (jsonObject1 == null) {
            return;
        }
        jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject1.put("chatbotMsg", true);
        jsonObject1.put("robotSceneFlag", screenItemInfo.getRobotSceneFlag());
        DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject1);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
    }

    private void sendGreetingMsg(Long recordId, ScreenItemInfo screenItemInfo) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", "Hi，您可以告诉我您哪里不舒服，我会帮您排查可能存在的疾病，并且为您推荐最适合您的医生。");
//            jsonObject.put("streamChatId", UuidUtils.getUUID());
        jsonObject.put("screenRecordId", recordId);
        jsonObject.put("isEvaluation", true);
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("isError", false);
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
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
        resultAddChat.put("nativeId", "00010215");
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
                try {
                    map.put("highlight", Collections.singletonList(question_highlight.get(questions.indexOf(que))));
                } catch (Throwable throwable) {
                    logger.error("buildTemplateData error", throwable);
                }
                map.put("highlightColor", "00b4c4");
                map.put("clickType", clickType);
                healthList.add(map);
            }
        }
        Map header = new HashMap();
        header.put("title", "症状自查");
        header.put("subTitle", "可以试试这样问或者输入症状，自查可能的疾病风险");

        Map content = new HashMap();
        content.put("healthList", healthList);
        content.put(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode(), 1);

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
