package com.jd.newnethp.diag.front.center.script.screen.sse._181;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

public class FrontFassRobotOpenScreenCard_181Vega extends SingletonScript {
    private static final List<Map<String, Object>> QUESTIONS = new ArrayList<>();

    static {
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "湿疹的常见触发因素？");
            put("title", "疾病诊断");
            put("highlight", Collections.singleton("湿疹"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "支气管扩张的影像学表现？");
            put("title", "疾病诊断");
            put("highlight", Collections.singleton("支气管扩张"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "产后抑郁症的识别与干预？");
            put("title", "疾病诊断");
            put("highlight", Collections.singleton("抑郁症"));
        }});


        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "高血压最新分级标准？");
            put("title", "疾病管理");
            put("highlight", Collections.singleton("高血压"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "慢阻肺稳定期管理？");
            put("title", "疾病管理");
            put("highlight", Collections.singleton("慢阻肺"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "胃溃疡的常见诱因？");
            put("title", "疾病诊断");
            put("highlight", Collections.singleton("胃溃疡"));
        }});


        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "PD-1常见不良反应？");
            put("title", "药物治疗");
            put("highlight", Collections.singleton("PD-1"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "GLP-1使用注意事项？");
            put("title", "药物治疗");
            put("highlight", Collections.singleton("GLP-1"));
        }});

        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "内分泌相关最新文献推荐？");
            put("title", "学术前沿");
            put("highlight", Collections.singleton("内分泌"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "Meta分析在医学研究中的应用？");
            put("title", "学术前沿");
            put("highlight", Collections.singleton("Meta分析"));
        }});

        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "制定有效的体重管理计划？");
            put("title", "健康指导");
            put("highlight", Collections.singleton("体重管理"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "慢性肾脏病患者饮食建议？");
            put("title", "健康指导");
            put("highlight", Collections.singleton("慢性肾脏病"));
        }});

    }

    @Resource
    private JimRedisService jimRedisService;

    @Autowired
    private ScreenToolService screenToolService;

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("FrontFassRobotOpenScreenCard_181Vega -> run | binding:{}", JSON.toJSONString(binding));
            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordIdObj)) {
                logger.error("FrontFassRobotOpenScreenCard_181Vega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            // 页面来源  开屏： openScreen   IM: im
            String sourcePage = (String) binding.getVariable("sourcePage");
            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("FrontFassRobotOpenScreenCard_181Vega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final Object type = binding.getVariable("type");
            final Object contentId = binding.getVariable("contentId");
            String userPin = (String) pinObj;
            Long recordId = (Long) screenRecordIdObj;


            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
            final String str = jimRedisService.get(cacheKey);
            logger.info("FrontFassRobotOpenScreenCard_181Vega -> run | cache:{}", str);
            if (StringUtil.isBlank(str)) {
                return null;
            }
            final ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);

            //热门问题卡片在开屏和im中换一换走以下逻辑
            if (Objects.nonNull(type) && Objects.equals("hotQuestion", type)) {
                logger.info("FrontFassRobotOpenScreenCard_181Vega -> run | type not null");
                //接口返回
                if (Objects.equals("openScreen", sourcePage)) {
                    return getHotQuestionCard(screenItemInfo);
                }
                Object mIdObj = binding.getVariable("mid");
                if (Objects.isNull(mIdObj)) {
                    logger.error("FrontFassRobotOpenScreenCard_181Vega mIdObj is null");
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
                }
                Long mId = (Long) mIdObj;
                //更新消息
                if (Objects.equals("im", sourcePage)) {
                    final JSONObject hotQuestionCard = getHotQuestionCard(screenItemInfo);
                    screenItemInfo.buildTextMessage(hotQuestionCard);
                    logger.info("FrontFassRobotOpenScreenCard_181Vega -> run | update msg:{}", hotQuestionCard);
                    screenToolService.updateChatMsg(screenItemInfo.getScreenRecordId(), mId, screenItemInfo.getPin(), hotQuestionCard);
                    return null;
                }
            }
            JSONObject result = getHotQuestionCard(screenItemInfo);
            logger.info("FrontFassRobotOpenScreenCard_181Vega -> run | result:{}", JsonUtil.toJSONString(result));
            return result;

        } catch (Exception e) {
            logger.error("FrontFassRobotOpenScreenCard_181Vega -> run error", e);
            Profiler.businessAlarm("umpcustom_FrontFassRobotOpenScreenCard_181Vega_error", String.format("FrontFassRobotOpenScreenCard_181Vega error，logid:%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    private JSONObject getHotQuestionCard(ScreenItemInfo screenItemInfo) {
        //取人工配置问题
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        jsonObject.put("nativeId", "00010237");
        jsonObject.put("templateData", build00010237TemplateData(screenItemInfo));
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
//        jsonObject.put("videoUrl", "https://laputa.jd.com/WebRTCVideo/pages/index/index?avatarIdLip=daozhentai007&bizCode=daozhentai002&sceneId=SX174GXWD");

        return jsonObject;
    }

    private JSONObject build00010237TemplateData(ScreenItemInfo screenItemInfo) {
        JSONObject templateData = new JSONObject();

        JSONObject head = new JSONObject();
        head.put("title", "猜你想问");
        head.put("buttonName", "换一换");

        JSONObject body = new JSONObject();
        body.put("questions", getGuessQuestions(screenItemInfo));

        templateData.put("head", head);
        templateData.put("body", body);
        return templateData;
    }

    private List<JSONObject> getGuessQuestions(ScreenItemInfo screenItemInfo) {
        List<JSONObject> questions = new ArrayList<>();
        List<JSONObject> nextThreeQuestions = new ArrayList<>();

        for (Map<String, Object> question : QUESTIONS) {
            JSONObject question1 = new JSONObject();
            question1.putAll(question);
            questions.add(question1);
        }

        //随机打乱顺序
        Collections.shuffle(questions, new Random(1754915908));
        logger.info("FrontFassRobotOpenScreenCard_181Vega -> getGuessQuestions | questions:{}", JSON.toJSONString(questions));

        int index = 0;
        final String s = jimRedisService.get(getQuestionIndexKey(screenItemInfo));
        logger.info("FrontFassRobotOpenScreenCard_181Vega -> getGuessQuestions | index:{}", s);
        if (StringUtil.isNotBlank(s)) {
            index = Integer.parseInt(s);
        }
        int count = 3;
        nextThreeQuestions = getNextThreeQuestions(questions, index, screenItemInfo, count, nextThreeQuestions);
        for (JSONObject jsonObject : nextThreeQuestions) {
            jsonObject.put("askNum", getRandom() + "人问过");
            jsonObject.put("highlightColor", "02B176");
        }
        logger.info("FrontFassRobotOpenScreenCard_181Vega -> getGuessQuestions | nextThreeQuestions:{}", JSON.toJSONString(nextThreeQuestions));
        return nextThreeQuestions;
    }

    public List<JSONObject> getNextThreeQuestions(List<JSONObject> questions, int currentIndex, ScreenItemInfo screenItemInfo, int countNum, List<JSONObject> nextThreeQuestions) {
        logger.info("FrontFassRobotOpenScreenCard_181Vega -> getNextThreeQuestions | currentIndex:{},countNum:{}", currentIndex, countNum);
        int count = 0;

        while (count < countNum) {
            if (currentIndex + 1 >= questions.size()) {
                currentIndex = 0;
            } else {
                currentIndex = (currentIndex + 1) % questions.size();
            }
            nextThreeQuestions.add(questions.get(currentIndex));
            count++;
        }
        jimRedisService.set(getQuestionIndexKey(screenItemInfo), String.valueOf(currentIndex));
        return nextThreeQuestions;
    }

    private String getQuestionIndexKey(ScreenItemInfo screenItemInfo) {
        return "FrontFassRobotOpenScreenCard_181Vega_getQuestions_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
    }

    private int getRandom() {
        Random random = new Random();
        int min = 50000;
        int max = 100000;
        return random.nextInt(max - min + 1) + min;
    }
}
