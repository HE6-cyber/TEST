package com.jd.newnethp.diag.front.center.script.screen.sse._178;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

public class FrontFassRobotOpenScreenCard_178Vega extends SingletonScript {
    @Resource
    private DuccUtil duccUtil;
    @Resource
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenToolService screenToolService;
    @Autowired
    private JdhChatLlmService chatLlmService;
    private static final Map<String, List<String>> guessWantQuestionsMap = new HashMap<>();

    static {
        guessWantQuestionsMap.put("default", Arrays.asList("点此拆盲盒，享优惠大礼！", "天气渐暖，预防感冒小技巧", "初夏胃肠疾病如何预防?", "如何预防花粉过敏？", "运动后如何快速补充电解质？", "如何缓解季节性鼻炎？", "夏季减肥保健品如何选？"));
        guessWantQuestionsMap.put("148", Arrays.asList("运动后如何快速补充电解质？", "提升免疫力的保健品有哪些？", "蛋白粉如何挑选？", "哪些保健品利于心血管健康？", "如何补充蛋白质？", "不同类型维生素的作用是？"));
        guessWantQuestionsMap.put("172", Arrays.asList("运动后如何快速补充电解质？", "提升免疫力的保健品有哪些？", "蛋白粉如何挑选？", "哪些保健品利于心血管健康？", "如何补充蛋白质？", "不同类型维生素的作用是？"));
    }

    //推送养生问答卡片

    @Override
    public Object run(Binding binding) {
        logger.info("RobotOpenScreenCard_178Vega -> run | binding:{}", JSON.toJSONString(binding));
        Long recordId = (Long) binding.getVariable("screenRecordId");
        if (Objects.isNull(recordId)) {
            logger.error("RobotOpenScreenCard_178Vega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        // 页面来源  开屏： openScreen   IM: im
//        String sourcePage = (String) binding.getVariable("sourcePage");
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("RobotOpenScreenCard_178Vega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String) pinObj;
        final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
        final String str = jimRedisService.get(cacheKey);
        if (StringUtil.isBlank(str)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);
        //返回数据对象
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        jsonObject.put("nativeId", "00010209");
        List<JSONObject> templateData = new ArrayList<>();
        try {
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            //中医节气卡片
            templateData.add(buildAITcmQuestionCardData(getQuestionsForToday()));
            //猜你想问
//            jsonObject.put("guessTraceAsk", guessQuestion(screenItemInfo, sceneCode));
        } catch (Exception e) {
            logger.info("RobotOpenScreenCard_178Vega -> run,error",e);
            Profiler.businessAlarm("RobotOpenScreenCard_178Vega_error", String.format("RobotOpenScreenCard_178Vega_error error，logid:%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        jsonObject.put("templateData", templateData);
        jsonObject.put("screenChatSort", ScreenItemInfoUtil.getScreenChatSort(screenItemInfo));
        //前端基于sendToIm判断是否调用后端发送卡片接口，将卡片带入消息历史
        jsonObject.put("sendToIm", false);
        return jsonObject;
    }


    public List<String> getQuestionsForToday() {
        String currentDate = getCurrentDate();

        String tcmSolarTermsCardConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "tcm_solar_terms_card_config");
        if (StringUtil.isBlank(tcmSolarTermsCardConfig)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        //节气配置
        Map<String, SolarTermConfig> solarTermsConfig = JSON.parseObject(tcmSolarTermsCardConfig)
                .getObject("solar_terms_config", new TypeReference<Map<String, SolarTermConfig>>() {});

        //托底配置
        List<String> defaultQuestions = JSON.parseObject(tcmSolarTermsCardConfig)
                .getObject("defaultQuestions", new TypeReference<List<String>>() {});

        //根据日期获取当前节气
        String currentTerm = getCurrentSolarTerm(currentDate,solarTermsConfig);
        List<String> questions = new ArrayList<>();
        if (currentTerm != null) {
            SolarTermConfig config = solarTermsConfig.get(currentTerm);
            questions.addAll(getRandomElements(config.getCardQuestions(), 1));
            questions.addAll(getRandomElements(defaultQuestions, 2));
        } else {
            questions.addAll(getRandomElements(defaultQuestions, 3));
        }
        logger.info("RobotOpenScreenCard_178Vega -> getQuestionsForToday,questions={}", JSON.toJSONString(questions));
        return questions;
    }

    private String getCurrentDate() {
        String now = DateUtil.getDate("MM-dd");
        logger.info("RobotOpenScreenCard_178Vega -> getCurrentDate,now={}",now);
        return now;
    }

    private String getCurrentSolarTerm(String date, Map<String, SolarTermConfig> solarTermsConfig) {
        for (Map.Entry<String, SolarTermConfig> entry : solarTermsConfig.entrySet()) {
            List<String> dateRange = entry.getValue().getDateRange();
            if (date.compareTo(dateRange.get(0)) >= 0 && date.compareTo(dateRange.get(1)) <= 0) {
                return entry.getKey();
            }
        }
        return null;
    }

    private static List<String> getRandomElements(List<String> list, int n) {
        List<String> copy = new ArrayList<>(list);
        Collections.shuffle(copy);
        return copy.subList(0, n);
    }

    private static class SolarTermConfig {
        private  List<String> dateRange;
        private  List<String> cardQuestions;

        public SolarTermConfig(List<String> dateRange, List<String> cardQuestions) {
            this.dateRange = dateRange;
            this.cardQuestions = cardQuestions;
        }

        public SolarTermConfig() {
        }

        public List<String> getDateRange() {
            return dateRange;
        }

        public List<String> getCardQuestions() {
            return cardQuestions;
        }
    }


    private List<String> guessQuestion(ScreenItemInfo screenItemInfo, String sceneCode) {
        List<String> guessWantQuestions = guessWantQuestionsMap.get(screenItemInfo.getScreenItemId().toString());
        if (CollectionUtil.isEmpty(guessWantQuestions)) {
            guessWantQuestions = guessWantQuestionsMap.get("default");
        }
        List<JSONObject> configList = getBrowseHistoryConfig(screenItemInfo.getScreenItemId());
        Map<String, List<JSONObject>> skuCategoryMap = new HashMap<>();
        skuCategoryMap.put(sceneCode, configList);
        Map<String, List<String>> productIdBrowseHistory = screenToolService.getProductIdBrowseHistory(screenItemInfo.getPin(), skuCategoryMap, 10);
        List<String> skuList = new ArrayList<>();
        if (MapUtils.isNotEmpty(productIdBrowseHistory)) {
            skuList = productIdBrowseHistory.get(sceneCode);
        }
        logger.info("RobotOpenScreenCard_178Vega -> guessQuestion,skuList={}", JSON.toJSONString(skuList));
        List<String> content = new ArrayList<>(chatLlmService.getAiGuessAskResult(screenItemInfo.getPin(), sceneCode, skuList, 700));
        logger.info("RobotOpenScreenCard_178Vega -> guessQuestion,组装完成后content:{}", JSON.toJSONString(content));
        if (CollectionUtil.isEmpty(content)) {
            content = guessWantQuestions;
        }
        if (content.size() > 3) {
            return content.subList(0, 3);
        } else {
            return content;
        }
    }

    private List<JSONObject> getBrowseHistoryConfig(Long screenItemId) {
        List<JSONObject> configList = new ArrayList<>();
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_BrowseHistory_config_" + screenItemId, "");
        if (StringUtil.isNotBlank(config)) {
            configList = JsonUtil.parseArray(config, JSONObject.class);
        }
        return configList;
    }

    private JSONObject buildAITcmQuestionCardData(List<String> questionList) {
        List<HashMap<String, String>> questionListData = questionList.stream()
                .map(item -> Maps.newHashMap(ImmutableMap.of("text", item, "richText", item))).collect(Collectors.toList());
        JSONObject card = new JSONObject();
        card.put("items", questionListData);
        card.put("themeType", "nutritional");
        card.put("title", "中医养生秘籍");
        card.put("subTitle", "传统智慧传承，健康相伴一生");
        //卡片ID和大林确认，卡片ID不变
        card.put("nativeId", "00010209");
//        card.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/260995/7/9176/2909/677ce290F7660e931/1e9c59c48492f664.png");
//        card.put("bgImg", "https://img13.360buyimg.com/imagetools/jfs/t1/258521/25/9261/35486/677ce739F0c993c82/a87c6409eeb0d74a.png");
        return card;
    }
}
