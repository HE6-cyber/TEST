package com.jd.newnethp.diag.front.center.script.screen.sse._177;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;

import java.util.*;

/**
 * 177 ai医院开屏接口
 *
 * @author zhangyafeng1
 * @date 2025-06-19 16:24
 */
public class FrontFassRobotAiHospitalOpenScreenCard_177Vega extends SingletonScript {
    private static final List<List<String>> QUESTIONS = new ArrayList<>();
    private static final List<List<Map<String, Object>>> NEW_QUESTIONS = new ArrayList<>();
    private static final String HIGHLIGHT_COLOR = "02B176";

    static {
        QUESTIONS.add(Lists.newArrayList("肚子疼挂什么科室？", "想咨询产科医生", "皮肤瘙痒怎么办？"));
        QUESTIONS.add(Lists.newArrayList("感冒应该挂什么科室？", "嗓子疼挂什么科室？", "感冒发烧了怎么用药？"));
        QUESTIONS.add(Lists.newArrayList("头晕恶心挂什么科室？", "男科问题咨询", "经常犯困可能是什么疾病？"));
        QUESTIONS.add(Lists.newArrayList("月经不规律想咨询妇科医生", "容易口腔溃疡是什么原因？", "咨询内科医生"));
        QUESTIONS.add(Lists.newArrayList("眼睛不适想咨询眼科医生", "头皮容易出油是为什么？", "高血压挂什么科室"));
        QUESTIONS.add(Lists.newArrayList("皮肤问题想咨询皮肤科医生", "帮我找心外科医生", "孩子缺乏维生素怎么办"));

        Map<String, Object> newQuestion1 = new HashMap<>();
        newQuestion1.put("text", "肚子疼挂什么科室？");
        newQuestion1.put("highlight", Lists.newArrayList("肚子疼"));
        newQuestion1.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion2 = new HashMap<>();
        newQuestion2.put("text", "想咨询产科医生");
        newQuestion2.put("highlight", Lists.newArrayList("产科医生"));
        newQuestion2.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion3 = new HashMap<>();
        newQuestion3.put("text", "皮肤瘙痒怎么办？");
        newQuestion3.put("highlight", Lists.newArrayList("皮肤瘙痒"));
        newQuestion3.put("highlightColor", HIGHLIGHT_COLOR);
        List<Map<String, Object>> list1 = new ArrayList<>();
        list1.add(newQuestion1);
        list1.add(newQuestion2);
        list1.add(newQuestion3);
        NEW_QUESTIONS.add(list1);

        Map<String, Object> newQuestion4 = new HashMap<>();
        newQuestion4.put("text", "感冒应该挂什么科室？");
        newQuestion4.put("highlight", Lists.newArrayList("感冒"));
        newQuestion4.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion5 = new HashMap<>();
        newQuestion5.put("text", "嗓子疼挂什么科室？");
        newQuestion5.put("highlight", Lists.newArrayList("嗓子疼"));
        newQuestion5.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion6 = new HashMap<>();
        newQuestion6.put("text", "感冒发烧了怎么用药？");
        newQuestion6.put("highlight", Lists.newArrayList("感冒发烧"));
        newQuestion6.put("highlightColor", HIGHLIGHT_COLOR);
        List<Map<String, Object>> list2 = new ArrayList<>();
        list2.add(newQuestion4);
        list2.add(newQuestion5);
        list2.add(newQuestion6);
        NEW_QUESTIONS.add(list2);

        Map<String, Object> newQuestion7 = new HashMap<>();
        newQuestion7.put("text", "头晕恶心挂什么科室？");
        newQuestion7.put("highlight", Lists.newArrayList("头晕恶心"));
        newQuestion7.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion8 = new HashMap<>();
        newQuestion8.put("text", "男科问题咨询？");
        newQuestion8.put("highlight", Lists.newArrayList("男科"));
        newQuestion8.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion9 = new HashMap<>();
        newQuestion9.put("text", "经常犯困可能是什么疾病？");
        newQuestion9.put("highlight", Lists.newArrayList("犯困"));
        newQuestion9.put("highlightColor", HIGHLIGHT_COLOR);
        List<Map<String, Object>> list3 = new ArrayList<>();
        list3.add(newQuestion7);
        list3.add(newQuestion8);
        list3.add(newQuestion9);
        NEW_QUESTIONS.add(list3);

        Map<String, Object> newQuestion10 = new HashMap<>();
        newQuestion10.put("text", "月经不规律想咨询妇科医生");
        newQuestion10.put("highlight", Lists.newArrayList("月经不规律"));
        newQuestion10.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion11 = new HashMap<>();
        newQuestion11.put("text", "容易口腔溃疡是什么原因？");
        newQuestion11.put("highlight", Lists.newArrayList("口腔溃疡"));
        newQuestion11.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion12 = new HashMap<>();
        newQuestion12.put("text", "咨询内科医生");
        newQuestion12.put("highlight", Lists.newArrayList("内科"));
        newQuestion12.put("highlightColor", HIGHLIGHT_COLOR);
        List<Map<String, Object>> list4 = new ArrayList<>();
        list4.add(newQuestion10);
        list4.add(newQuestion11);
        list4.add(newQuestion12);
        NEW_QUESTIONS.add(list4);

        Map<String, Object> newQuestion13 = new HashMap<>();
        newQuestion13.put("text", "眼睛不适想咨询眼科医生");
        newQuestion13.put("highlight", Lists.newArrayList("眼睛不适"));
        newQuestion13.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion14 = new HashMap<>();
        newQuestion14.put("text", "头皮容易出油是为什么？");
        newQuestion14.put("highlight", Lists.newArrayList("头皮容易出油"));
        newQuestion14.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion15 = new HashMap<>();
        newQuestion15.put("text", "高血压挂什么科室");
        newQuestion15.put("highlight", Lists.newArrayList("高血压"));
        newQuestion15.put("highlightColor", HIGHLIGHT_COLOR);
        List<Map<String, Object>> list5 = new ArrayList<>();
        list5.add(newQuestion13);
        list5.add(newQuestion14);
        list5.add(newQuestion15);
        NEW_QUESTIONS.add(list5);

        Map<String, Object> newQuestion16 = new HashMap<>();
        newQuestion16.put("text", "皮肤问题想咨询皮肤科医生");
        newQuestion16.put("highlight", Lists.newArrayList("皮肤问题"));
        newQuestion16.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion17 = new HashMap<>();
        newQuestion17.put("text", "帮我找心外科医生");
        newQuestion17.put("highlight", Lists.newArrayList("心外科医生"));
        newQuestion17.put("highlightColor", HIGHLIGHT_COLOR);
        Map<String, Object> newQuestion18 = new HashMap<>();
        newQuestion18.put("text", "孩子缺乏维生素怎么办");
        newQuestion18.put("highlight", Lists.newArrayList("维生素"));
        newQuestion18.put("highlightColor", HIGHLIGHT_COLOR);
        List<Map<String, Object>> list6 = new ArrayList<>();
        list6.add(newQuestion16);
        list6.add(newQuestion17);
        list6.add(newQuestion18);
        NEW_QUESTIONS.add(list6);
    }

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotAiHospitalOpenScreenCard_177Vega -> run:{}", JSON.toJSONString(binding));
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        if (Objects.isNull(screenRecordIdObj)) {
            logger.error("FrontFassRobotAiHospitalOpenScreenCard_177Vega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("FrontFassRobotAiHospitalOpenScreenCard_177Vega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

//        String userPin = (String) pinObj;
//        Long recordId = (Long) screenRecordIdObj;
        Map<String, Object> result = new HashMap<>();
        try {
            result.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
            result.put("nativeId", "00010237");
            result.put("screenText", "你好，我是数字人导诊护士-小南，我已接入AI京医专家团队及百万真人医生服务");
//            result.put("guessTraceAsk", getRandomQuestions());
            result.put("templateData", getQuestionsTemplateData());
            return result;
        } catch (Exception e) {
            Profiler.businessAlarm("umpcustom_FrontFassRobotAiHospitalOpenScreenCard_177Vega_error", String.format("FrontFassRobotPharmacistOpenScreenCard_170Vega error，logid:%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 随机获取猜你想问
     *
     * @return
     */
    private List<String> getRandomQuestions() {
        Random random = new Random();
        int num = random.nextInt(QUESTIONS.size()); // 生成随机数
        return QUESTIONS.get(num);
    }

    private Map<String, Object> getQuestionsTemplateData() {
        Map<String, Object> templateData = new HashMap<>();

        // 猜你想问 - 头
        JSONObject templateDataHead = new JSONObject();
        templateDataHead.put("title", "你可能关注的问题");
        templateDataHead.put("buttonName", "换一换");

        // 猜你想问 - 问题
        JSONObject templateDataBody = new JSONObject();
        templateDataBody.put("questions", getHotQuestions());

        templateData.put("head", templateDataHead);
        templateData.put("body", templateDataBody);

        return templateData;
    }

    private List<Map<String, Object>> getHotQuestions() {
        Random random = new Random();
        int num = random.nextInt(NEW_QUESTIONS.size()); // 生成随机数
        return NEW_QUESTIONS.get(num);
    }

}
