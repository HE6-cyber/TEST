package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.health.scale.export.dto.ScaleInfoDTO;
import com.jd.health.scale.export.param.ScaleInfoParam;
import com.jd.health.scale.export.param.TenantParam;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.AiApplicationFrontFlowExecuteClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.impl.ScreenToolServiceImpl;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.application.front.param.flow.FlowExecuteClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 心理陪伴机器人聊天
 * @date 2024/3/14 11:07
 */
public class ScreenPsychologyChatVega extends SingletonScript {


    @Autowired
    private ScreenToolServiceImpl screenToolService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private JimRedisService jimRedisService;

    private final static Map<String, List<String>> sceneGuessWantMap;

    @Autowired
    private ScaleExportServiceRpc scaleExportServiceRpc;

    @Autowired
    private AiApplicationFrontFlowExecuteClientRpc aiApplicationFrontFlowExecuteClientRpc;

    static {
        sceneGuessWantMap = new HashMap<>();
        sceneGuessWantMap.put("138_default", Arrays.asList("如何处理和家人的矛盾？", "如何提升情绪控制能力？", "生活发生变化，我该怎样适应？", "心情不好怎么调节？"));
        sceneGuessWantMap.put("138_JDME", Arrays.asList("如何在工作中保持积极的心态？", "如何避免内耗？", "压力大容易失眠，有什么解决方法吗？", "如何建立自信，更好的面对恋爱关系？"));
        sceneGuessWantMap.put("138_JDSK", Arrays.asList("过度工作是否影响我的心理健康？", "如何避免工作内耗？", "压力大容易失眠，有什么解决方法吗？", "如何建立自信，更好的面对恋爱关系？"));
        sceneGuessWantMap.put("138_JDTY", Arrays.asList("如何改善睡眠质量差的困扰？", "如何建立自信，更好的面对恋爱关系？", "心理疾病能预防吗？怎么维护心理健康？", "我怎么知道现在自己是否焦虑？"));
        sceneGuessWantMap.put("138_JDXLZK", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？", "如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_JDKF", Arrays.asList("如何处理过多的负面情绪？", "工作压力大，我该怎么缓解？", "难以满足他人要求时，我该怎么办？", "如何平衡工作和生活？"));
        sceneGuessWantMap.put("139_JDWJGY", Arrays.asList("如何处理和家人的矛盾？", "如何提升情绪控制能力？", "生活发生变化，我该怎样适应？", "心情不好怎么调节？"));
        sceneGuessWantMap.put("138_DB", Arrays.asList("很难融入新的社交圈子，我该怎么办？", "考试临近时，我感觉很焦虑，如何缓解？", "失恋了，很难过，怎么办？", "如何应对孤独感？"));
        sceneGuessWantMap.put("138_DXS", Arrays.asList("很难融入新的社交圈子，我该怎么办？", "考试临近时，我感觉很焦虑，如何缓解？", "失恋了，很难过，怎么办？", "如何应对孤独感？"));
        sceneGuessWantMap.put("138_JDHYFM", Arrays.asList("总是担心孩子怎么办？", "经常感觉自己不快乐", "如何平衡工作和家庭之间的关系？"));
        sceneGuessWantMap.put("138_JDJKDA", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？", "如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("146_JDHJLT", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？", "如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_JDHYGG", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？", "如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_JDHY525", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？", "如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_WZ", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？", "如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_MXXL", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？", "如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_JDSS", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？", "如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_SOUL", Arrays.asList("如何维持长久的亲密关系？", "如何克服社交恐惧和焦虑？", "如何提高社交技巧，结交新朋友？", "如何应对孤独感？"));
        sceneGuessWantMap.put("138_ZJJK", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠问题？", "生活发生变化，我该怎样适应？", "心理疾病能预防吗？"));
        sceneGuessWantMap.put("138_JDQX", Arrays.asList("孤独久了会容易焦虑么？", "喜欢TA，要不要勇敢表达？", "什么是幸福亲密关系？"));
        sceneGuessWantMap.put("138_YQJK", Arrays.asList("如何在工作中保持积极的心态？", "如何避免工作内耗？", "压力大容易失眠，有什么解决方法吗？","如何建立自信，更好的面对恋爱关系？"));
        sceneGuessWantMap.put("138_WXJDH", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？","如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_WXJDHY", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？","如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_JDPLUS", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何更好地应对生活中的各种压力？","如何处理和家人的矛盾？"));
        sceneGuessWantMap.put("138_CSFL", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何克服社交恐惧和焦虑？","心理疾病能预防吗？"));
        sceneGuessWantMap.put("138_ADCBT", Arrays.asList("经常感到焦虑该怎么办？", "经常感到恐惧怎么办？"));
        sceneGuessWantMap.put("138_OLDMAN", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "如何应对孤独感？"));
        sceneGuessWantMap.put("138_BJFTS", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何提高社交技巧，结交新朋友？", "如何处理和家人的矛盾？", "如何应对孤独感？"));
        sceneGuessWantMap.put("138_JDactivity", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "生活发生变化，我该怎样适应？"));
        sceneGuessWantMap.put("138_Redbook11", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "生活发生变化，我该怎样适应？"));
        sceneGuessWantMap.put("138_Followup", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "怎么维护心理健康？"));
        sceneGuessWantMap.put("138_apptools", Arrays.asList("焦虑、抑郁等情绪如何调节？", "如何改善睡眠质量差的困扰？", "怎么维护心理健康？"));

    }

    private final static Map<Integer, String> roleNameMap = new HashMap(5);

    static {
        roleNameMap.put(1, "了了");
        roleNameMap.put(2, "晓晓");
        roleNameMap.put(3, "小鱼");
        roleNameMap.put(4, "宇辰");
        roleNameMap.put(5, "周周");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenPsychologyChatVega-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("ScreenPsychologyChatVega paramObj is null");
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
            String mqContent = "";
            if (binding.hasVariable("mqContent")) {
                mqContent = binding.getVariable("mqContent").toString();
            }
            logger.info("ScreenPsychologyChatVega.run,streamChatFinish={},streamChatShowEnd={}", streamChatFinish, streamChatShowEnd);
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;

            //消息体
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }

            if (chatMessage != null) {

                ScreenRecordParam recordParam = new ScreenRecordParam();
                recordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
                recordParam.setUserPin(screenItemInfo.getPin());
                ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(recordParam);
                logger.info("ScreenPsychologyChatVega->run | screenRecord:{}", JSON.toJSONString(screenRecord));
                //当前单处于进行中
                if (Objects.equals(screenRecord.getScreenStatus(), 1)) {
                    logger.info("这里是正常单进行中，进行聊天");
                    Map<String, Object> resultAddChat = businessStreamChat(screenItemInfo, chatMessage);
                    map.put("resultAddChatList", Collections.singletonList(resultAddChat));
                }

                if (Objects.equals(screenRecord.getScreenStatus(), 2)) {
                    logger.info("这里是单结束，重新创建服务进行聊天");
                    final Long screenRecordId = screenItemInfo.getScreenRecordId();

                    String url = "https://im.healthjd.com/chat/robot?screenItemId=" + screenItemInfo.getScreenItemId();
                    final JSONObject jsonObject = JSON.parseObject(screenRecord.getExtInfo());
                    if (jsonObject.containsKey("role")) {
                        screenItemInfo.setRole((Integer) jsonObject.get("role"));
                    }
                    if (jsonObject.containsKey("page_sourceid")) {
                        url = url + "&page_sourceid=" + jsonObject.getString("page_sourceid");
                    }

                    //尝试创建新服务
                    screenItemInfo.setScreenRecordId(null);
                    screenToolService.createScreenRecord(screenItemInfo, url);


                    if (Objects.equals(screenRecordId, screenItemInfo.getScreenRecordId())) {
                        logger.info("这里是创建服务已达上限。。。");
                    } else {
                        logger.info("这里是成功创建服务。。。进行聊天");
                        Map<String, Object> resultAddChat = businessStreamChat(screenItemInfo, chatMessage);
                        resultAddChat.put("actionCode", "001141");
                        map.put("resultAddChatList", Arrays.asList(resultAddChat));
                    }
                }


            } else if (StringUtil.isNotBlank(streamChatFinish) || StringUtil.isNotBlank(streamChatShowEnd)) {
                //推送量表卡片、心理援助卡片
                pushCards(screenItemInfo, streamChatFinish, streamChatShowEnd, mqContent);
            } else {
                //首次推送猜你想问卡片
                guessYouWant(screenItemInfo, map);
            }


        } catch (Exception e) {
            logger.error("ScreenPsychologyChatVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREEN_PSYCHOLOGY_CHATVEGA_ERROR, String.format("ScreenPsychologyChatVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }


    private void guessYouWant(ScreenItemInfo screenItemInfo, Map map) {
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenItemInfo.getScreenRecordId());
        param.setUserPin(screenItemInfo.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord == null) {
            return;
        }

        final JSONObject parseObject = JSON.parseObject(screenRecord.getExtInfo());
        String scene = parseObject.getString("page_sourceid");

        if (StringUtil.isBlank(scene)) {
            scene = "default";
        }

        final List<String> questions = sceneGuessWantMap.get(screenItemInfo.getScreenItemId() + "_" + scene);

        List list = new ArrayList();
        Map map2 = buildChat(questions, screenItemInfo);
        list.add(map2);
        map.put("resultAddChatList", list);
    }

    private void pushCards(ScreenItemInfo screenItemInfo, String streamChatFinish, String streamChatShowEnd, String mqContent) {
        //1-推送咚咚消息
        this.buildCard(screenItemInfo, streamChatFinish, streamChatShowEnd, mqContent);
    }

    private void buildCard(ScreenItemInfo screenItemInfo, String streamChatFinish, String streamChatShowEnd, String mqContent) {
        logger.info("ScreenPsychologyChatVega.recommend.start,pin={},streamChatFinish={},streamChatShowEnd={}", screenItemInfo.getPin(), streamChatFinish, streamChatShowEnd);
        jimRedisService.setEx("screenTool_guideShopp_" + streamChatShowEnd, "true", 30, TimeUnit.DAYS);
        List<JSONObject> recommend = null;
        if (StringUtil.isNotBlank(streamChatFinish)) {
            recommend = getRecommend(screenItemInfo, streamChatFinish, mqContent);
            boolean exsits = jimRedisService.exsits("screenTool_guideShopp_" + streamChatFinish);
            if (exsits && CollectionUtil.isNotEmpty(recommend)) {
                //发送
                for (JSONObject jsonObject : recommend) {
                    DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
                    Boolean res = messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
                }
            } else {
                //暂存
                ScreenRecordParam screenRecordParam = new ScreenRecordParam();
                screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
                screenRecordParam.setUserPin(screenItemInfo.getPin());
                screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
                screenRecordParam.setTempContent(JsonUtil.toJSONString(recommend));
                screenToolExportRpc.saveScreenRecord(screenRecordParam);
            }
        } else if (StringUtil.isNotBlank(streamChatShowEnd)) {
            recommend = getTempRecommend(screenItemInfo);
            if (CollectionUtil.isEmpty(recommend)) {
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
        if (screenRecord == null) {
            return null;
        }
        String tempContent = screenRecord.getTempContent();
        if (StringUtil.isNotBlank(tempContent)) {
            List<JSONObject> dongDongMsgChannelDTOS = JsonUtil.parseArray(tempContent, JSONObject.class);
            return dongDongMsgChannelDTOS;
        }
        return null;
    }


    private List<JSONObject> getRecommend(ScreenItemInfo screenItemInfo, String streamChatFinish, String mqContent) {

        List result = new ArrayList<>();

        final JSONObject parseObject = JSON.parseObject(mqContent);
        if (parseObject.getBoolean("hitRiskKeyword")) {

            logger.info("----》是否走到心理援助卡片");
            //推送心理援助卡片
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("userPin", screenItemInfo.getPin());
            Map realTimeMsgContent = screenToolService.getRealTimeMsgContent(streamChatFinish, screenItemInfo.getPin(), screenItemInfo.getScreenRecordId());
            paramsMap.put("sessionId", screenItemInfo.getSid());
            paramsMap.putAll(realTimeMsgContent);

            final Map map = buildHelpChat(screenItemInfo);

            result.add(map);

            return result;
        }

        //推送量表卡片
        final Object scaleIdList = parseObject.get("scaleIdList");
        if (Objects.nonNull(scaleIdList)) {
            List<Long> scaleIds = (List) scaleIdList;
            if (CollectionUtil.isEmpty(scaleIds)) {
                return result;
            }
            final List<Long> collect = scaleIds.stream().map(x -> Long.parseLong(String.valueOf(x))).limit(3).collect(Collectors.toList());

            List<Long> canSendScales = new ArrayList<>();
            for (Long scaleId : collect) {
                String scaleServiceSingleKey = "scaleServiceSingleKey_" + screenItemInfo.getScreenItemId() + "_" + screenItemInfo.getScreenRecordId() + "_" + scaleId;
                if (jimRedisService.exsits(scaleServiceSingleKey)) {
                    logger.info("{}已发送改量表，不再发送：量表id：{}", screenItemInfo.getScreenRecordId(), scaleId);
                    continue;
                }
                jimRedisService.setEx(scaleServiceSingleKey, "1", 1, TimeUnit.HOURS);
                canSendScales.add(scaleId);
            }

            if (CollectionUtil.isEmpty(canSendScales)) {
                return result;
            }

            ScaleInfoParam scaleInfoParam = new ScaleInfoParam();
            scaleInfoParam.setScaleIds(canSendScales);
            scaleInfoParam.setWithQuesitonInfos(true);

            TenantParam tenantParam = new TenantParam();
            tenantParam.setTenantUnid("18cf7822dfd94889bec660239dfd59fb");
            tenantParam.setAppUnid(FrontConstant.SCALE_APP_UNID);
            final List<ScaleInfoDTO> scaleInfoDTOS = scaleExportServiceRpc.queryScaleInfoList(scaleInfoParam, tenantParam);
            if (CollectionUtil.isNotEmpty(scaleInfoDTOS)) {
                final Map map = buildScaleChat(screenItemInfo, scaleInfoDTOS);
                result.add(map);
            }
        }
        return result;
    }

    /**
     * 流式消息发送
     */
    private Map<String, Object> streamChat(ScreenItemInfo screenItemInfo, ChatStreamParam streamParam) {
        logger.info("ScreenPsychologyChatVega.streamChat={}", JsonUtil.toJSONString(streamParam));
        streamParam.setSceneCode("111112");
        streamParam.checkMustParam();
        final FlowExecuteClientParam flowExecuteClientParam = new FlowExecuteClientParam();

        flowExecuteClientParam.setTenantId("JD8888");
        flowExecuteClientParam.setBizScene(String.valueOf(screenItemInfo.getScreenItemId()));
        flowExecuteClientParam.setPatientId(null);
        flowExecuteClientParam.setPin(screenItemInfo.getPin());
        flowExecuteClientParam.setSceneCode(streamParam.getSceneCode());
        flowExecuteClientParam.setSessionId(streamParam.getSessionId());
        flowExecuteClientParam.setChatMultiTurnId(streamParam.getChatMultiTurnId());
        flowExecuteClientParam.setInput(streamParam.getInput());
        flowExecuteClientParam.setPreMessageId(streamParam.getPreMessageId());
        streamParam.getInfo().put("role", screenItemInfo.getRole());
        streamParam.getInfo().put("roleName", roleNameMap.get(screenItemInfo.getRole()));
        flowExecuteClientParam.setInfo(streamParam.getInfo());


        aiApplicationFrontFlowExecuteClientRpc.aiApplicationFrontFlowExecute(flowExecuteClientParam);
        return this.buildStreamChat(streamParam.getChatId(), screenItemInfo);
    }


    /**
     * 业务逻辑封装流式消息发送
     */
    private Map<String, Object> businessStreamChat(ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage) {

        String streamChatId = UuidUtils.getUUID();
        ChatStreamParam streamParam = buildStreamParam(streamChatId, screenItemInfo, chatMessage);

        return this.streamChat(screenItemInfo, streamParam);
    }


    private Map buildChat(List<String> queList, ScreenItemInfo screenItemInfo) {
        if (CollectionUtil.isEmpty(queList)) {
            return MapUtils.EMPTY_MAP;
        }
        Map resultAddChat = new HashMap();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010190");
        resultAddChat.put("templateData", buildTemplateData10190(queList, screenItemInfo));

        return resultAddChat;
    }


    private Map buildHelpChat(ScreenItemInfo screenItemInfo) {

        Map resultAddChat = new HashMap();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010188");
        resultAddChat.put("templateData", buildTemplateData10188(screenItemInfo));
        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega"));

        return resultAddChat;
    }

    private Map buildScaleChat(ScreenItemInfo screenItemInfo, List<ScaleInfoDTO> scaleInfoDTOS) {

        Map resultAddChat = new HashMap();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010189");
        resultAddChat.put("templateData", buildTemplateData10189(scaleInfoDTOS));
        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega"));

        return resultAddChat;
    }


    private static Object buildTemplateData10190(List<String> queList, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        for (String que : queList) {
            Map map = new HashMap();
            String clickType = "event";

            String leftIcon = "https://img14.360buyimg.com/imagetools/jfs/t1/228704/30/15031/1038/65f80fc2Fc182dcca/09cf7e755276a461.png";
            map.put("text", que);
            map.put("leftIcon", leftIcon);
            map.put("clickType", clickType);
            healthList.add(map);
        }
        Map content = new HashMap();
        content.put("healthList", healthList);
        templateData.put("theme", "green");
        templateData.put("content", content);
        return templateData;
    }

    private static Object buildTemplateData10188(ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();

        Map<String, String> header = new HashMap<>();
        header.put("title", "心理援助热线");
        header.put("leftIcon", "https://img13.360buyimg.com/imagetools/jfs/t1/60703/25/25168/2173/65f8100bF0c874c3d/700c8a82f0698c72.png");

        templateData.put("header", header);

        templateData.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/207975/14/39928/112665/65f8100bF9367260e/0db08420c647bf73.png");
        templateData.put("theme", "green");


        Map<String, List<JSONObject>> content = new HashMap<>();

        List<JSONObject> list = new ArrayList<>();
        JSONObject js = new JSONObject();
        js.put("phoneName", "青少年服务热线");
        js.put("phone", "12355");
        list.add(js);

        JSONObject js2 = new JSONObject();
        js2.put("phoneName", "全国24小时心理援助热线");
        js2.put("phone", "4001619995");
        list.add(js2);
        content.put("concatList", list);

        templateData.put("content", content);


        return templateData;
    }


    private static Object buildTemplateData10189(List<ScaleInfoDTO> scaleInfoDTOS) {
        Map templateData = new HashMap();

        Map<String, String> header = new HashMap<>();
        header.put("title", "心理测评推荐");
        header.put("leftIcon", "https://img13.360buyimg.com/imagetools/jfs/t1/60703/25/25168/2173/65f8100bF0c874c3d/700c8a82f0698c72.png");

        templateData.put("header", header);

        templateData.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/207975/14/39928/112665/65f8100bF9367260e/0db08420c647bf73.png");
        templateData.put("theme", "green");


        Map<String, List<JSONObject>> content = new HashMap<>();

        List<JSONObject> list = new ArrayList<>();


        for (ScaleInfoDTO scaleInfoDTO : scaleInfoDTOS) {
            JSONObject js = new JSONObject();
            js.put("scaleTitle", scaleInfoDTO.getScaleName());
            js.put("rightIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
            js.put("scaleDesc", scaleInfoDTO.getGuide());
            js.put("coverImage", scaleInfoDTO.getCoverImage());
            js.put("clickType", "link");
            String linkUrl = "https://scale.jd.com/Details?scaleId=" + scaleInfoDTO.getScaleId() + "&hy_entry=AIpsych";
            js.put("linkUrl", linkUrl);
            list.add(js);
        }

        content.put("scaleList", list);

        templateData.put("content", content);


        return templateData;
    }

    private ChatStreamParam buildStreamParam(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage) {
        ChatStreamParam streamParam = new ChatStreamParam();
        streamParam.setUserPin(screenItemInfo.getPin());
        streamParam.setSessionId(screenItemInfo.getSid());

        if (chatMessage != null) {
            streamParam.setPreMessageId(chatMessage.getMid().toString());
            String content = chatMessage.getBody().getContent();
            logger.info("buildStreamParam-> content:{}", content);
            streamParam.setInput(content);
        }
        streamParam.setInfo(Maps.newHashMap());
        streamParam.setBusinessTime(System.currentTimeMillis());
        streamParam.setBusinessId(screenItemInfo.getScreenRecordId().toString());
        streamParam.setChatId(streamChatId);
        streamParam.setBusinessScene("screen");
        Map infoMap = new HashMap();
        infoMap.put("screenRecordId", screenItemInfo.getScreenRecordId());
        infoMap.put("streamChatId", streamChatId);
        streamParam.setInfo(infoMap);
        return streamParam;
    }

    private Map<String, Object> buildStreamChat(String streamChatId, ScreenItemInfo screenItemInfo) {
        Map<String, Object> resultAddChat = new HashMap();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", "请稍后...");
        resultAddChat.put("streamChatId", streamChatId);
        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
        resultAddChat.put("isEvaluation", true);
        return resultAddChat;
    }

}
