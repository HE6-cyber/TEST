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
import com.jd.nethp.ai.export.service.psy.param.AiPsyRobotExecuteParam;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceDataDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.MsgChannelExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.psychology.PsychologyServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.AiApplicationFrontFlowExecuteClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenChatManageService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.impl.ScreenToolServiceImpl;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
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
public class ScreenPsychologyChatVega_v1 extends SingletonScript {


    @Autowired
    private ScreenToolServiceImpl screenToolService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private JimRedisService jimRedisService;

    private final static Map<String, List<String>> sceneGuessWantMap = new HashMap<>();

    @Autowired
    private ScaleExportServiceRpc scaleExportServiceRpc;

    @Autowired
    private AiApplicationFrontFlowExecuteClientRpc aiApplicationFrontFlowExecuteClientRpc;

    @Autowired
    private DoctorListService doctorListService;

    @Autowired
    private PsychologyServiceRpc psychologyServiceRpc;

    @Autowired
    private DoctorFeedbackInfoService doctorFeedbackInfoService;

    @Autowired
    private ScreenChatManageService screenChatManageService;

    @Autowired
    private MsgChannelExportRpc msgChannelExportRpc;

    private static final List<Long> DOCTOR_IDS = Arrays.asList(419432371904L, 4255121091237L, 333312488808L, 369713642450L, 283611528453L, 371513714407L, 401313916626L, 369113624940L, 403513950135L);

    static {
        sceneGuessWantMap.put("162_default", Arrays.asList("如何处理和家人的矛盾？", "如何提升情绪控制能力？", "生活发生变化，我该怎样适应？", "心情不好怎么调节？"));
        sceneGuessWantMap.put("166_default", Arrays.asList("如何处理和家人的矛盾？", "如何提升情绪控制能力？", "生活发生变化，我该怎样适应？", "心情不好怎么调节？"));
    }

    private final static Map<Integer, String> roleNameMap = new HashMap(1);

    static {
        roleNameMap.put(3, "小鱼");
    }


    private static final Map<Long, List<String>> SCALE_URL_MAP = new HashMap<>();

    static {
        SCALE_URL_MAP.put(96550368894976L, Arrays.asList("https://laputa.jd.com/fun-assessment/mbti/cover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/mbti/mbtiresult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(96550383565824L, Arrays.asList("https://laputa.jd.com/fun-assessment/emotion/emotionCover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/emotion/emotionResult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(96550389857280L, Arrays.asList("https://laputa.jd.com/fun-assessment/underwater/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/underwater/result?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97467222768640L, Arrays.asList("https://laputa.jd.com/xlszrqxcp/pages/index/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/emotionChest12v/pages/result/index?answerSheetId=%s&hy_entry=AIpsych"));

        SCALE_URL_MAP.put(97833910320128L, Arrays.asList("https://laputa.jd.com/fun-assessment/emotion/emotionCover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/emotion/emotionResult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97834813151232L, Arrays.asList("https://laputa.jd.com/fun-assessment/mbti/cover?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/mbti/mbtiresult?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97834001031168L, Arrays.asList("https://laputa.jd.com/fun-assessment/underwater/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/fun-assessment/underwater/result?answerSheetId=%s&hy_entry=AIpsych"));
        SCALE_URL_MAP.put(97836297953280L, Arrays.asList("https://laputa.jd.com/xlszrqxttjd/pages/index/index?scaleId=%s&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank&hy_entry=AIpsych", "https://laputa.jd.com/emotionChest12v/pages/result/index?answerSheetId=%s&hy_entry=AIpsych"));

    }


    private static final List<Map<String,Object>>   WELCOME_CARD_CONFIG = new ArrayList<>(32);
    static {
        Map<String,Object>  happyMood =new HashMap<>();
        happyMood.put("moodIcon","https://img11.360buyimg.com/imagetools/jfs/t1/224710/7/35450/2926/676006beF072c9a85/a5578d7313f2872d.png");
        happyMood.put("moodText","喜悦");
        happyMood.put("moodContent", "今天我感到非常喜悦，想和你分享这份快乐。");
        WELCOME_CARD_CONFIG.add(happyMood);

        Map<String,Object>  gratitudeMood =new HashMap<>();
        gratitudeMood.put("moodIcon","https://img10.360buyimg.com/imagetools/jfs/t1/225945/27/34926/2907/676006beF4ae8ec04/8dc10bb7e23c4659.png");
        gratitudeMood.put("moodText","感恩");
        gratitudeMood.put("moodContent", "我心中充满了感恩，迫不及待地想与你分享。");
        WELCOME_CARD_CONFIG.add(gratitudeMood);


        Map<String,Object>  hopeMood =new HashMap<>();
        hopeMood.put("moodIcon","https://img11.360buyimg.com/imagetools/jfs/t1/231623/4/34257/2622/676006beFbabca748/df79b7e37e4b68a4.png");
        hopeMood.put("moodText","期盼");
        hopeMood.put("moodContent", "我对未来充满了期盼，想和你聊聊我的期待和想象。");
        WELCOME_CARD_CONFIG.add(hopeMood);

        Map<String,Object>  sadMood =new HashMap<>();
        sadMood.put("moodIcon","https://img13.360buyimg.com/imagetools/jfs/t1/234587/36/35137/3068/676006beF70646a9e/3d4827235243ed53.png");
        sadMood.put("moodText","沮丧");
        sadMood.put("moodContent", "我有些沮丧，希望能与你谈谈，想找到一些鼓励和支持。");
        WELCOME_CARD_CONFIG.add(sadMood);


        Map<String,Object>  angerMood =new HashMap<>();
        angerMood.put("moodIcon","https://img11.360buyimg.com/imagetools/jfs/t1/231530/21/37934/2826/676006beFcbe14dba/9cd9cdaa2bcc8781.png");
        angerMood.put("moodText","怨愤");
        angerMood.put("moodContent", "我感到一丝怨愤，想和你分享我的困惑和不满，期待你的建议。");
        WELCOME_CARD_CONFIG.add(angerMood);

        Map<String,Object>  fearMood =new HashMap<>();
        fearMood.put("moodIcon","https://img14.360buyimg.com/imagetools/jfs/t1/226012/21/35387/2834/676006beF3994747c/c5ede77c3954b435.png");
        fearMood.put("moodText","恐慌");
        fearMood.put("moodContent", "目前我感到恐慌，希望能与你交流，看看你是否能帮我理清思绪，找到一些安慰。");
        WELCOME_CARD_CONFIG.add(fearMood);


    }


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenPsychologyChatVega_v1-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("ScreenPsychologyChatVega_v1 paramObj is null");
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
            JSONObject mqContent = null;
            if (binding.hasVariable("mqContent")) {
                mqContent = (JSONObject) binding.getVariable("mqContent");
            }
            logger.info("ScreenPsychologyChatVega_v1.run,streamChatFinish={},streamChatShowEnd={}", streamChatFinish, streamChatShowEnd);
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
                logger.info("ScreenPsychologyChatVega_v1->run | screenRecord:{}", JSON.toJSONString(screenRecord));
                //当前单处于进行中
                if (Objects.equals(screenRecord.getScreenStatus(), 1)) {
                    businessStreamChat(screenItemInfo, chatMessage);
                }

                if (Objects.equals(screenRecord.getScreenStatus(), 2)) {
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


                    if (!Objects.equals(screenRecordId, screenItemInfo.getScreenRecordId())) {
                        logger.info("ScreenPsychologyChatVega_v1 -> run | 上一个检测ID：{},最新检测ID：{},pin:{}", screenRecordId, screenItemInfo.getScreenRecordId(), screenItemInfo.getPin());
                        businessStreamChat(screenItemInfo, chatMessage);
                        //发送event事件
                        Map<String, String> map1 = new HashMap<>();
                        map1.put("sendType", "LLM");
                        map1.put("scene", "psychology");
                        map1.put("actionCode", "10002");
                        msgChannelExportRpc.sendEventMessage(screenItemInfo.buildEventMessage(map1));

                        ScreenRecordParam updateParam = new ScreenRecordParam();
                        updateParam.setUserPin(screenRecord.getUserPin());
                        updateParam.setScreenRecordId(screenRecordId);
                        updateParam.setScreenItemId(screenRecord.getScreenItemId());
                        updateParam.setEndTime(new Date());
                        screenToolExportRpc.saveScreenRecord(updateParam);
                    }
                }

            } else if (StringUtil.isNotBlank(streamChatFinish) || StringUtil.isNotBlank(streamChatShowEnd)) {
                //推送量表卡片、心理援助卡片
                buildCard(screenItemInfo, streamChatFinish, streamChatShowEnd, mqContent);
            } else {
                List<JSONObject> objectList = new ArrayList<>();

                //判断是否是当天首次检测ID，推送引导卡片
                final String recordExtInfo = screenItemInfo.getRecordExtInfo();
                final JSONObject jsonObject = JSON.parseObject(recordExtInfo);
                if (jsonObject.containsKey("todayOrder") && Objects.equals(jsonObject.getIntValue("todayOrder"), 0)) {
                    //推送欢迎语卡片
                    JSONObject jsonObject1 = buildImWelcomeCard(screenItemInfo);

                    objectList.add(jsonObject1);

                    objectList.add(guessYouWant(screenItemInfo));
                } else {
                    List<String> guessWantInfos = psychologyServiceRpc.getGuessWantInfo(screenItemInfo.getPin(), screenItemInfo.getScreenItemId());
                    JSONObject jsonObject1 = new JSONObject();
                    //发送欢迎语
                    if (CollectionUtil.isNotEmpty(guessWantInfos)) {
                        jsonObject1.put("text", guessWantInfos.get(0));
                        jsonObject1.put("msgType", "text");
                        jsonObject1.put("screenRecordId", screenItemInfo.getScreenRecordId());
                        jsonObject1.put("isEvaluation", false);
                        jsonObject1.put("msgDataTypeFlag", "his_guess");
                        jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));
                    } else {
                        jsonObject1 = buildImWelcomeTextCard(screenItemInfo);
                    }

                    objectList.add(jsonObject1);

                    //首次推送猜你想问卡片
                    objectList.add(guessYouWant(screenItemInfo));
                }
                map.put("resultAddChatList", objectList);
            }


        } catch (Exception e) {
            logger.error("ScreenPsychologyChatVega_v1#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREEN_PSYCHOLOGY_CHATVEGA_ERROR, String.format("ScreenPsychologyChatVega_v1 error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }


    /**
     * 构建欢迎语卡片
     * @param screenItemInfo
     * @return
     */
    private  JSONObject  buildImWelcomeCard(ScreenItemInfo screenItemInfo){
        JSONObject template = new JSONObject();
        template.put("msgType", "template2");
        template.put("nativeId", "00010229");
        template.put("screenRecordId", screenItemInfo.getScreenRecordId());
        template.put("isEvaluation", false);
        template.put("templateData", buildWelcomeCardTemplateData(screenItemInfo));
        template.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));
        return template;
    }


    private  JSONObject  buildImWelcomeTextCard(ScreenItemInfo screenItemInfo){
        //推送猜你想问卡片
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("msgType", "text");
        jsonObject1.put("text", "嗨 朋友你好，不管是日常点滴，学习职场，还是心情起伏、爱情迷茫，都可以找我聊聊，无论何时我都一直在你身边！");
        jsonObject1.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject1.put("isEvaluation", false);
        jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));
        return jsonObject1;
    }




    private  JSONObject  buildWelcomeCardTemplateData(ScreenItemInfo screenItemInfo){
        logger.info("ScreenPsychologyChatVega_v1.buildWelcomeCardTemplateData screenItemInfo={}",JsonUtil.toJSONString(screenItemInfo));
        JSONObject jsonObject =new JSONObject();
        JSONObject doctorCard = new JSONObject();

        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getExtInfo();
        Object title = screenDetailsExt.getOrDefault("roleInfo",new HashMap<>()).get("roleWelcomeTitle");
        Object subTitle = screenDetailsExt.getOrDefault("roleInfo",new HashMap<>()).get("roleWelcomeSubTitle");
        Object roleImg = screenDetailsExt.getOrDefault("roleInfo",new HashMap<>()).get("roleImg");
        JSONObject header = new JSONObject();
        header.put("title", title);
        header.put("subTitle", subTitle);
        header.put("bgImg", "xxx");


        JSONObject body = new JSONObject();
        body.put("roleIcon","xxx");
        body.put("roleImg",roleImg);
        body.put("bodyTitle","今日份心情");
        body.put("moodIndexData",WELCOME_CARD_CONFIG);

        doctorCard.put("header", header);
        doctorCard.put("body", body);
        jsonObject.put("welcomeCardData",doctorCard);
        return jsonObject;
    }





    private JSONObject guessYouWant(ScreenItemInfo screenItemInfo) {
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenItemInfo.getScreenRecordId());
        param.setUserPin(screenItemInfo.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord == null) {
            return null;
        }

        final JSONObject parseObject = JSON.parseObject(screenRecord.getExtInfo());
        String scene = parseObject.getString("page_sourceid");

        if (StringUtil.isBlank(scene)) {
            scene = "default";
        }

        final List<String> questions = sceneGuessWantMap.get(screenItemInfo.getScreenItemId() + "_" + scene);

        return buildChat(questions, screenItemInfo);
    }

    private void buildCard(ScreenItemInfo screenItemInfo, String streamChatFinish, String streamChatShowEnd, JSONObject mqContent) {
        logger.info("ScreenPsychologyChatVega_v1.recommend.start,pin={},streamChatFinish={},streamChatShowEnd={}", screenItemInfo.getPin(), streamChatFinish, streamChatShowEnd);
        List<JSONObject> recommend;
        if (StringUtil.isBlank(streamChatFinish)) {
            return;
        }
        if (mqContent.getBoolean("sseError")) {
            return;
        }

        if (jimRedisService.exsits("streamChatId_" + streamChatFinish)) {
            return;
        }

        //构建推荐物料
        recommend = getRecommend(screenItemInfo, streamChatFinish, mqContent);
        logger.info("ScreenPsychologyChatVega_v1.recommend:{}", JSON.toJSON(recommend));
        Long seqNumber = (long) Integer.MAX_VALUE;
        if (CollectionUtil.isEmpty(recommend)) {
            //发送流式 end消息
            mqContent.put("isfinish", true);
            mqContent.put("seqNumber", seqNumber);
            String realTimeMsgKey = ChatStreamResponseTool.getRealTimeSseMsgkey(screenItemInfo.getPin(), mqContent.getString("sceneCode"), streamChatFinish);
            final JSONObject jsonObject = ScreenItemInfo.buildRealTimeJSONObject(mqContent, streamChatFinish);
            if (Objects.nonNull(jsonObject)) {
                jsonObject.remove("incrementContent");
            }
            screenChatManageService.cacheRealTimeMsg(realTimeMsgKey, System.currentTimeMillis(), jsonObject);

            //发送咚咚消息
            String content = mqContent.getString("content");
            if (StringUtil.isBlank(content)) {
                content = "已停止回答";
            }
            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("msgType", "text");
            jsonObject1.put("text", content);
            jsonObject1.put("streamChatId", streamChatFinish);
            jsonObject1.put("screenRecordId", screenItemInfo.getScreenRecordId());
            jsonObject1.put("isEvaluation", true);
            jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));

            final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject1);
            messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);

        } else {
            //缓存流式 卡片消息
            mqContent.put("seqNumber", seqNumber);
            mqContent.put("isfinish", true);
            mqContent.put("type", "attachment");
            mqContent.put("attachment", recommend);
            String realTimeMsgKey = ChatStreamResponseTool.getRealTimeSseMsgkey(screenItemInfo.getPin(), mqContent.getString("sceneCode"), streamChatFinish);
            screenChatManageService.cacheRealTimeMsg(realTimeMsgKey, System.currentTimeMillis(), ScreenItemInfo.buildRealTimeJSONObject(mqContent, streamChatFinish));


            //发送咚咚消息
            String content = mqContent.getString("content");
            if (StringUtil.isBlank(content)) {
                content = "已停止回答";
            }

            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("msgType", "text");
            jsonObject1.put("text", content);
            jsonObject1.put("streamChatId", streamChatFinish);
            jsonObject1.put("screenRecordId", screenItemInfo.getScreenRecordId());
            jsonObject1.put("isEvaluation", true);
            jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));
            jsonObject1.put("attachment", recommend);

            final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject1);
            messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);

        }
        jimRedisService.setEx("streamChatId_" + streamChatFinish, "1", 1, TimeUnit.DAYS);

    }


    private List<JSONObject> getRecommend(ScreenItemInfo screenItemInfo, String streamChatFinish, JSONObject mqContent) {
        List result = new ArrayList<>();

        //推荐真人医生咨询师
        if (mqContent.getBoolean("realConsultant")) {
            final List<DoctorInfoClientDTO> doctorInfos = doctorListService.queryBaseInfoByIds(DOCTOR_IDS, "JD8888", null);

            // 创建一个 Map 来记录每个 doctorId 在输入列表中的索引
            Map<Long, Integer> idIndexMap = new HashMap<>();
            for (int i = 0; i < DOCTOR_IDS.size(); i++) {
                idIndexMap.put(DOCTOR_IDS.get(i), i);
            }

            // 对 doctorInfos 列表进行排序
            doctorInfos.sort(Comparator.comparingInt(doctorInfo -> idIndexMap.get(doctorInfo.getDocId())));

            List<DoctorInfoClientDTO> filterDoctors = new ArrayList<>();
            for (DoctorInfoClientDTO doctorInfo : doctorInfos) {
                if (filterDoctors.size() >= 2) {
                    break;
                }
                final List<DoctorServiceInfoClientDTO> doctorServiceInfoList = doctorInfo.getDoctorServiceInfoList();

                final List<DoctorServiceInfoClientDTO> dtoList = doctorServiceInfoList.stream().filter(x -> Objects.equals(x.getOnSellStatus(), 8)).filter(x -> Objects.equals(x.getServiceTypeId(), 2) || Objects.equals(x.getServiceTypeId(), 3)).collect(Collectors.toList());

                if (!dtoList.isEmpty()) {
                    filterDoctors.add(doctorInfo);
                }
            }
            logger.info("ScreenPsychologyChatVega_v1 -> getRecommend | filterDoctors:{}", JSON.toJSONString(filterDoctors));
            if (filterDoctors.isEmpty()) {
                return result;
            }

            JSONObject template = new JSONObject();
            template.put("msgType", "template2");
            template.put("nativeId", "00010231");
            template.put("position", "suffix");
            template.put("templateData", buildDoctorCard(filterDoctors));
            template.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));

            result.add(template);

        }

        //推荐心理援助卡片
        if (mqContent.getBoolean("hitRiskKeyword")) {
            final Map map = buildHelpChat(screenItemInfo);
            result.add(map);

        }

        //推送量表卡片
        final Object scaleIdList = mqContent.get("scaleIdList");
        if (Objects.nonNull(scaleIdList)) {
            List<Long> scaleIds = (List) scaleIdList;
//            scaleIds = Arrays.asList(96746841690112L);
            if (CollectionUtil.isEmpty(scaleIds)) {
                return result;
            }
            final List<Long> collect = scaleIds.stream().map(x -> Long.parseLong(String.valueOf(x))).limit(1).collect(Collectors.toList());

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
            tenantParam.setTenantUnid("83865626d76b4225a3fb71450377af19");
            tenantParam.setAppUnid(FrontConstant.SCALE_APP_UNID);
            final List<ScaleInfoDTO> scaleInfoDTOS = scaleExportServiceRpc.queryScaleInfoList(scaleInfoParam, tenantParam);
            if (CollectionUtil.isNotEmpty(scaleInfoDTOS)) {
                final Map map = buildScaleChat(screenItemInfo, scaleInfoDTOS);

                saveScaleIdToRecord(screenItemInfo, canSendScales);

                result.add(map);
            }
        }
        return result;
    }

    private void saveScaleIdToRecord(ScreenItemInfo screenItemInfo, List<Long> canSendScales) {
        final ScreenRecordParam recordParam1 = new ScreenRecordParam();
        recordParam1.setUserPin(screenItemInfo.getPin());
        recordParam1.setScreenRecordId(screenItemInfo.getScreenRecordId());
        final ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(recordParam1);

        final String extInfo = screenRecord.getExtInfo();
        final JSONObject jsonObject = JSON.parseObject(extInfo);
        if (jsonObject.containsKey("scaleIds")) {
            final List<Long> scaleIds1 = JSON.parseArray(JSON.toJSONString(jsonObject.get("scaleIds")), Long.class);
            scaleIds1.addAll(canSendScales);
            jsonObject.put("scaleIds", scaleIds1);
        } else {
            jsonObject.put("scaleIds", canSendScales);
        }
        final ScreenRecordParam recordParam = new ScreenRecordParam();
        recordParam.setScreenItemId(screenRecord.getScreenItemId());
        recordParam.setScreenRecordId(screenRecord.getScreenRecordId());
        recordParam.setUserPin(screenRecord.getUserPin());
        recordParam.setExtInfo(jsonObject.toJSONString());
        screenToolExportRpc.saveScreenRecord(recordParam);
    }

    @NotNull
    private JSONObject buildDoctorCard(List<DoctorInfoClientDTO> doctorInfos) {
        JSONObject doctorCard = new JSONObject();

        JSONObject header = new JSONObject();
        header.put("title", "咨询师推荐");
        header.put("leftIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/160786/7/51655/1210/672982beF1cefb022/93b7f9474b27b605.png");


        JSONObject body = new JSONObject();
        List<JSONObject> doctors = new ArrayList<>();
        body.put("doctorInfos", doctors);
        for (DoctorInfoClientDTO doctorInfo : doctorInfos) {
            JSONObject doctor = new JSONObject();
            doctor.put("doctorId", doctorInfo.getDocId());
            doctor.put("doctorName", doctorInfo.getDocName());
            doctor.put("doctorHeadPic", doctorInfo.getDocHeadPic());
            doctor.put("doctorDepartment", doctorInfo.getSecondDepartName());
            doctor.put("doctorTitle", doctorInfo.getDocTitleName());
            doctor.put("doctorHospital", doctorInfo.getHospitalName());
            doctor.put("doctorGoodAt", doctorInfo.getDocGoodAt());
            doctor.put("buttonName", "去咨询");
            doctor.put("jumpUrl", "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId=" + doctorInfo.getDocId() + "&_psyTarget=_blank");

            doctor.put("doctorGoodEvaluate", new DoctorServiceDataDTO("好评率", doctorFeedbackInfoService.patientEvaluationRateProcess(doctorInfo.getPatientEvaluationRate())));
            doctor.put("doctorReceivePatientNum", new DoctorServiceDataDTO("咨询量", doctorFeedbackInfoService.receivePatientNumProcess(doctorInfo.getReceivePatientNum())));
//            doctor.put("doctorAverageResponseTime", new DoctorServiceDataDTO("平均等待", String.valueOf((int) (doctorInfo.getPeoAverageResponseTime() / 60)), "分钟"));


            final Map<Integer, List<DoctorTagClientDTO>> doctorTagDTOMap = doctorInfo.getDoctorTagDTOMap();

            final List<DoctorTagClientDTO> tag1 = doctorTagDTOMap.get(10567);
            if (CollectionUtil.isNotEmpty(tag1)) {
                doctor.put("doctorTitleTags", tag1.stream().limit(3).peek(x -> {
                    x.setCreateTime(null);
                    x.setDictionaryType(null);
                }).collect(Collectors.toList()));
            }

            final List<DoctorTagClientDTO> tag2 = doctorTagDTOMap.get(10480);
            if (CollectionUtil.isNotEmpty(tag2)) {
                doctor.put("doctorGoodAtTags", tag2.stream().limit(3).peek(x -> {
                    x.setCreateTime(null);
                    x.setDictionaryType(null);
                }).collect(Collectors.toList()));
            }

            doctors.add(doctor);
        }


        JSONObject footer = new JSONObject();
        footer.put("buttonName", "查看更多");
        footer.put("buttonUrl", "https://pro.m.jd.com/mall/active/yuUcyTZ3R2Z1V34uwVAxYdrTUHp/index.html?babelChannel=ttt47&hy_entry=AIpsych&_psyTarget=_blank");

        doctorCard.put("header", header);
        doctorCard.put("body", body);
        doctorCard.put("footer", footer);
        return doctorCard;
    }

    /**
     * 流式消息发送
     */
    private void streamChat(ScreenItemInfo screenItemInfo, ChatStreamParam streamParam) {
        logger.info("ScreenPsychologyChatVega_v1.streamChat={}", JsonUtil.toJSONString(streamParam));
        streamParam.setSceneCode("psychology");
        streamParam.checkMustParam();
        final AiPsyRobotExecuteParam flowExecuteClientParam = new AiPsyRobotExecuteParam();

        flowExecuteClientParam.setTenantId("JD8888");
        flowExecuteClientParam.setBizScene(String.valueOf(screenItemInfo.getScreenItemId()));
        flowExecuteClientParam.setScreenItemId(screenItemInfo.getScreenItemId());
        flowExecuteClientParam.setPin(screenItemInfo.getPin());
        flowExecuteClientParam.setSceneCode(streamParam.getSceneCode());
        flowExecuteClientParam.setSessionId(streamParam.getSessionId());
        flowExecuteClientParam.setChatMultiTurnId(streamParam.getChatMultiTurnId());
        flowExecuteClientParam.setInput(streamParam.getInput());
        flowExecuteClientParam.setPreMessageId(streamParam.getPreMessageId());
        streamParam.getInfo().put("role", screenItemInfo.getRole());
        streamParam.getInfo().put("roleName", roleNameMap.get(screenItemInfo.getRole()));
        flowExecuteClientParam.setInfo(streamParam.getInfo());
        flowExecuteClientParam.setStartTime(screenItemInfo.getStartTime());
        flowExecuteClientParam.setScreenRecordId(screenItemInfo.getScreenRecordId());

        aiApplicationFrontFlowExecuteClientRpc.llmBusinessExecute(flowExecuteClientParam);
    }

    private void businessStreamChat(ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();

        final JSONObject jsonObject = JSON.parseObject(customJsonData);
        String streamChatId;
        if (jsonObject.containsKey("streamChatId")) {
            streamChatId = jsonObject.getString("streamChatId");
        } else {
            streamChatId = UuidUtils.getUUID();
        }
        this.streamChat(screenItemInfo, buildStreamParam(streamChatId, screenItemInfo, chatMessage));
    }


    private JSONObject buildChat(List<String> queList, ScreenItemInfo screenItemInfo) {
        if (CollectionUtil.isEmpty(queList)) {
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010190");
        resultAddChat.put("templateData", buildTemplateData10190(queList, screenItemInfo));
        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));

        return resultAddChat;
    }


    private Map buildHelpChat(ScreenItemInfo screenItemInfo) {

        Map resultAddChat = new HashMap();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010188");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("templateData", buildTemplateData10188(screenItemInfo));
        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));

        return resultAddChat;
    }

    private Map buildScaleChat(ScreenItemInfo screenItemInfo, List<ScaleInfoDTO> scaleInfoDTOS) {

        Map resultAddChat = new HashMap();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010228");
        resultAddChat.put("position", "card");
        resultAddChat.put("templateData", buildTemplateData10189(scaleInfoDTOS));
        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenPsychologyChatVega_v1"));

        return resultAddChat;
    }


    private static Object buildTemplateData10190(List<String> queList, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        for (String que : queList) {
            Map map = new HashMap();
            String clickType = "event";

            String leftIcon = "https://img14.360buyimg.com/imagetools/jfs/t1/218260/31/48501/716/67404b63F9d60baf3/69fc6539c7af27c8.png";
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


    private Object buildTemplateData10189(List<ScaleInfoDTO> scaleInfoDTOS) {
        Map<String, List<JSONObject>> content = new HashMap<>();

        List<JSONObject> list = new ArrayList<>();

        for (ScaleInfoDTO scaleInfoDTO : scaleInfoDTOS) {
            JSONObject js = new JSONObject();
            js.put("scaleTitle", scaleInfoDTO.getScaleName());
            js.put("scaleDesc", scaleInfoDTO.getGuide());

            String coverImage = scaleInfoDTO.getCoverImage();

            js.put("coverImage", coverImage);
            js.put("clickType", "link");
            js.put("buttonName", "去测评");
            js.put("linkUrl", getScaleUrl(scaleInfoDTO.getScaleId()));
            js.put("headsImg", "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
            js.put("headsDesc", scaleInfoDTO.getAnsweredCount() + "人已测");
            list.add(js);
        }
        content.put("scaleList", list);
        return content;
    }




    private String getScaleUrl(Long scaleId) {
        String url;
        if (SCALE_URL_MAP.containsKey(scaleId)) {
            url = String.format(SCALE_URL_MAP.get(scaleId).get(0), scaleId);
        } else {
            String u = "https://scale.healthjd.com/Details?scaleId=%s&application=1&sceneType=1&ReturnUrl=-1&closeWebview=1&_psyTarget=_blank";
            url = String.format(u, scaleId);
        }
        return url;
    }

    private ChatStreamParam buildStreamParam(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage) {
        ChatStreamParam streamParam = new ChatStreamParam();
        streamParam.setUserPin(screenItemInfo.getPin());
        streamParam.setSessionId(screenItemInfo.getSid());

        if (chatMessage != null) {
            streamParam.setPreMessageId(chatMessage.getMid().toString());
            String content = chatMessage.getBody().getContent();
            streamParam.setInput(content);
        }
        streamParam.setInfo(Maps.newHashMap());
        streamParam.setBusinessTime(System.currentTimeMillis());
        streamParam.setBusinessId(screenItemInfo.getScreenRecordId().toString());
        streamParam.setChatId(streamChatId);
        streamParam.setBusinessScene("psychology");
        Map infoMap = new HashMap();
        infoMap.put("screenRecordId", screenItemInfo.getScreenRecordId());
        infoMap.put("streamChatId", streamChatId);
        streamParam.setInfo(infoMap);
        return streamParam;
    }

}
