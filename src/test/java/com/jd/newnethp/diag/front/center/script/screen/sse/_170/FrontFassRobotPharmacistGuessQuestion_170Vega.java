package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import com.alibaba.excel.annotation.ExcelProperty;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotExcelUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.*;


/**
 * 170 根据3级类目配置药师猜你想问的问题和基于drugId的答案
 */
public class FrontFassRobotPharmacistGuessQuestion_170Vega extends SingletonScript {

    @Resource
    private JimRedisService jimRedisService;

    private static final String PHARMACIST_GUESS_QUESTION = "pharmacist_guess_question_key";
    private static final String PHARMACIST_GUESS_ANSWER = "pharmacist_guess_answer_key";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotPharmacistGuessQuestion_170Vega-->inter={}", JsonUtil.toJSONString(binding));
        String fileUrl = binding.getVariable("fileUrl").toString();
        if (StringUtil.isBlank(fileUrl)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> questionMap = new HashMap<>();
        Map<String, Object> resultMap = new HashMap<>();
        Map<String, Set<String>> categoryQuestionMap = new HashMap<>();
        Map<String, Set<String>> categoryDrugAnswerMap = new HashMap<>();
        try {
            InputStream inputStream = ChatbotExcelUtils.getInputStream(fileUrl);
            List<FrontFassRobotPharmacistGuessQuestion_170Vega.GuessQuestionData> guessQuestionDataList = ChatbotExcelUtils.parseFromInputSteam(inputStream, FrontFassRobotPharmacistGuessQuestion_170Vega.GuessQuestionData.class);
            if (CollectionUtil.isEmpty(guessQuestionDataList)){
                logger.info("FrontFassRobotPharmacistGuessQuestion_170Vega guessQuestionDataList is empty");
                return resultMap;
            }
            for (GuessQuestionData guessQuestionData : guessQuestionDataList) {
                logger.info("FrontFassRobotPharmacistGuessQuestion_170Vega-->run start, guessQuestionData={}", JsonUtil.toJSONString(guessQuestionData));
                String categoryId = StringUtil.trim(guessQuestionData.getCategoryId());
                String question = StringUtil.trim(guessQuestionData.getQuestion());
                if (StringUtil.isEmpty(question)) {
                    logger.info("FrontFassRobotPharmacistGuessQuestion_170Vega-->run end, question is empty");
                    continue;
                }
                if (StringUtil.isEmpty(categoryId)) {
                    categoryId = "default";
                }
                putNewData(categoryQuestionMap, categoryId, question);
                logger.info("FrontFassRobotPharmacistGuessQuestion_170Vega-->run end, categoryQuestionMap={}", JsonUtil.toJSONString(categoryQuestionMap));
                questionMap = convertQuestion(categoryQuestionMap);
                logger.info("FrontFassRobotPharmacistGuessQuestion_170Vega-->run end, questionMap={}", JsonUtil.toJSONString(questionMap));

                String drugId = StringUtil.trim(guessQuestionData.getDrugId());
                String answer = StringUtil.trim(guessQuestionData.getAnswer());
                if (StringUtil.isEmpty(drugId) || StringUtil.isEmpty(answer)) {
                    logger.info("FrontFassRobotPharmacistGuessQuestion_170Vega-->run end, drugId || answer is empty");
                    continue;
                }
                String categoryDrug = String.format("%s_%s_%s", categoryId, question, drugId);
                putNewData(categoryDrugAnswerMap, categoryDrug, answer);
            }

            logger.info("FrontFassRobotPharmacistGuessQuestion_170Vega-->run end, categoryDrugAnswerMap={}", JsonUtil.toJSONString(categoryDrugAnswerMap));
            insertRedis(PHARMACIST_GUESS_ANSWER, categoryDrugAnswerMap);
//            insertRedis(PHARMACIST_GUESS_QUESTION, categoryQuestionMap);
        }catch (Exception e){
            logger.error("FrontFassRobotPharmacistGuessQuestion_170Vega-->run exception:", e);
        }
        return questionMap;
    }

    private Map<String, Object> convertQuestion(Map<String, Set<String>> categoryDrugAnswerMap) {
        if (MapUtils.isEmpty(categoryDrugAnswerMap)) {
            return null;
        }
        Map<String, Object> questionMap = new HashMap<>();
        for (Map.Entry<String, Set<String>> entry : categoryDrugAnswerMap.entrySet()) {
            Map<String, Set<String>> data = new HashMap<>();
            data.put("guessAsk", entry.getValue());
            questionMap.put(entry.getKey(), data);
        }
        return questionMap;
    }

    private void insertRedis(String keyPre, Map<String, Set<String>> dataMap) {
        if (MapUtils.isEmpty(dataMap)) {
            return;
        }
        for (Map.Entry<String, Set<String>> entry : dataMap.entrySet()) {
            String key = entry.getKey();
            Set<String> value = entry.getValue();
            jimRedisService.set(String.format("%s_%s", keyPre, key), JsonUtil.toJSONString(value));
        }

    }

    private void putNewData(Map<String, Set<String>> map, String key, String value) {
        if (StringUtil.isEmpty(key) || StringUtil.isEmpty(value)) {
            return;
        }
        if (map.containsKey(key)) {
            Set<String> categoryQuestionList = map.get(key);
            categoryQuestionList.add(value);
        }else {
            Set<String> categoryQuestionList = new HashSet<>();
            categoryQuestionList.add(value);
            map.put(key, categoryQuestionList);
        }
    }


    static class GuessQuestionData{
        @ExcelProperty(index = 0)
        private String categoryId;
        @ExcelProperty(index = 1)
        private String question;
        @ExcelProperty(index = 2)
        private String drugId;
        @ExcelProperty(index = 3)
        private String answer;

        public String getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(String categoryId) {
            this.categoryId = categoryId;
        }

        public String getDrugId() {
            return drugId;
        }

        public void setDrugId(String drugId) {
            this.drugId = drugId;
        }

        public String getQuestion() {
            return question;
        }

        public void setQuestion(String question) {
            this.question = question;
        }

        public String getAnswer() {
            return answer;
        }

        public void setAnswer(String answer) {
            this.answer = answer;
        }
    }
}
