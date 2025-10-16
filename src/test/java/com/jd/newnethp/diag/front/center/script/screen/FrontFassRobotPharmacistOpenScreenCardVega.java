package com.jd.newnethp.diag.front.center.script.screen;

import cn.hutool.core.net.URLDecoder;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.*;

public class FrontFassRobotPharmacistOpenScreenCardVega extends SingletonScript {
    @Autowired
    private ScreenToolService screenToolService;
    @Resource
    private JimRedisService jimRedisService;
    @Resource
    private DuccUtil duccUtil;

    @Resource
    private JdhChatLlmService jdhChatLlmService;

    /**
     * 问药品，浏览sku类目配置信息
     */
    private static final String drugQuestionsSkuCategory = "[{\"white_cid1\": [13314]}]";

    /**
     * 问疾病默认配置
     */
    private static final List<Map<String, String>> diseaseQuestions = new ArrayList<>();

    /**
     * 问药品默认配置
     */
    private static final List<Map<String, String>> drugQuestions = new ArrayList<>();

    static {
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "一到秋天老打喷嚏是咋了？");
            put("richText", "一到秋天<span style=\"color:#00b4c4\">老打喷嚏</span>是咋了？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "秋天皮肤很干燥怎么回事？");
            put("richText", "秋天<span style=\"color:#00b4c4\">皮肤很干燥</span>怎么回事？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "天冷了关节痛是什么原因？");
            put("richText", "天冷了<span style=\"color:#00b4c4\">关节痛</span>是什么原因？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "发烧了如何明确病因？");
            put("richText", "<span style=\"color:#00b4c4\">发烧了</span>如何明确病因？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "总是头痛可能是什么病？");
            put("richText", "总是<span style=\"color:#00b4c4\">头痛</span>可能是什么病？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "容易口腔溃疡是什么原因？");
            put("richText", "容易<span style=\"color:#00b4c4\">口腔溃疡</span>是什么原因？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "经常牙龈出血怎么办？");
            put("richText", "经常<span style=\"color:#00b4c4\">牙龈出血</span>怎么办？");
        }});
        diseaseQuestions.add(new HashMap<String, String>() {{
            put("text", "总是咳嗽是什么原因？");
            put("richText", "总是<span style=\"color:#00b4c4\">咳嗽</span>是什么原因？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "司美格鲁肽怎么用？");
            put("richText", "<span style=\"color:#00b4c4\">司美格鲁肽</span>怎么用？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "米诺地尔多久见效？");
            put("richText", "<span style=\"color:#00b4c4\">米诺地尔</span>多久见效？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "发热可以吃布洛芬吗？");
            put("richText", "发热可以吃<span style=\"color:#00b4c4\">布洛芬</span>吗？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "乳酸菌素片能长期服用吗？");
            put("richText", "<span style=\"color:#00b4c4\">乳酸菌素片</span>能长期服用吗？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "阿莫西林有什么副作用？");
            put("richText", "<span style=\"color:#00b4c4\">阿莫西林</span>有什么副作用？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "玻璃酸钠滴眼液需要用多久？");
            put("richText", "<span style=\"color:#00b4c4\">玻璃酸钠滴眼液</span>需要用多久？");
        }});
        drugQuestions.add(new HashMap<String, String>() {{
            put("text", "阿达帕林凝胶可以治疗什么？");
            put("richText", "<span style=\"color:#00b4c4\">阿达帕林凝胶</span>可以治疗什么？");
        }});
    }

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotPharmacistOpenScreenCardVega -> run:{}", JSON.toJSONString(binding));
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        if (Objects.isNull(screenRecordIdObj)) {
            logger.error("FrontFassRobotNutritionistOpenScreenCardVega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("FrontFassRobotPharmacistOpenScreenCardVega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 当前的url
        String url = null;
        if (binding.hasVariable("url")){
            url =  binding.getVariable("url").toString();
        }
        logger.info("FrontFassRobotPharmacistOpenScreenCardVega.run  url={}",url);
        String userPin = (String) pinObj;
        Long recordId = (Long) screenRecordIdObj;
        Map<String, Object> result = new HashMap<>();
        try {
            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
            final String str = jimRedisService.get(cacheKey);
            if (StringUtil.isBlank(str)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            // 药师的开屏新增逻辑，解析猜你想问
            String drugName =  HttpUtil.getParamFromUrl(url, "drugname");
            String diseaseName =  HttpUtil.getParamFromUrl(url, "diseasename");
            if (StringUtil.isNotBlank(drugName)){
                drugName = URLDecoder.decode(drugName, Charset.defaultCharset());
            }
            if (StringUtil.isNotBlank(diseaseName)){
                diseaseName = URLDecoder.decode(diseaseName, Charset.defaultCharset());
            }
            logger.info("FrontFassRobotPharmacistOpenScreenCardVega#run drugName={},diseaseName={}",drugName,diseaseName);


            result.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
            result.put("nativeId", "00010209");
            result.put("templateData", getQuestionCards(userPin,sceneCode,drugName,diseaseName));
            result.put("screenChatSort", ScreenItemInfoUtil.getScreenChatSort(screenItemInfo));
            result.put("sendToIm",true);
        } catch (Exception e) {
            logger.error("FrontFassRobotPharmacistOpenScreenCardVega#run error", e);
            Profiler.businessAlarm("umpcustom_FrontFassRobotPharmacistOpenScreenCardVega_error", String.format("FrontFassRobotPharmacistOpenScreenCardVega error，logid:%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return result;
    }

    private List<Map<String, Object>> getQuestionCards(String pin, String sceneCode,String drugName,String diseaseName) {
        List<Map<String, Object>> recommendedCards = new ArrayList<>();
        List<JSONObject> drugSkuCategory = JsonUtil.parseArray(drugQuestionsSkuCategory, JSONObject.class);
        Map<String, List<JSONObject>> skuCategoryMaps = new HashMap<>();
        skuCategoryMaps.put("drugQuestion", drugSkuCategory);
        Map<String, List<String>> skuHistoryMap = screenToolService.getProductIdBrowseHistory(pin, skuCategoryMaps, 5);
        logger.info("FrontFassRobotPharmacistOpenScreenCardVega --> getQuestionCards skuHistoryMap:{}", JsonUtil.toJSONString(skuHistoryMap));
        getDrugCard(pin, sceneCode, recommendedCards, skuHistoryMap,drugName);
        if (StringUtil.isBlank(diseaseName)){
            List diseaseQuestion = getDiseaseQuestion();
            recommendedCards.add(getAskDeaseCard(diseaseQuestion));
        }else {
            List<Map> diseaseQuestion = getCardQuestions(pin, sceneCode, new ArrayList<>(), diseaseName);
            if (CollectionUtil.isEmpty(diseaseQuestion)){
                diseaseQuestion = getDiseaseQuestion();
            }
            recommendedCards.add(getAskDeaseCard(diseaseQuestion));
        }
        return recommendedCards;
    }

    /**
     * 构造问疾病
     */
    private Map<String, Object> getAskDeaseCard( List diseaseQuestion ) {
        Map<String, Object> card = new HashMap<>();
        card.put("items", diseaseQuestion);
        card.put("themeType", "symptom");
        card.put("title", "问问症状");
        card.put("subTitle", "身体不舒服，可以这样问我");
        card.put("nativeId", "00010209");
        card.put("icon","https://img13.360buyimg.com/imagetools/jfs/t1/262198/33/5508/3480/6773e6a6Fff47eae4/e87dc378fd801ed9.png");
        card.put("bgImg","https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
        return card;
    }

    @NotNull
    private static List<Map> getDiseaseQuestion() {
        List<Map> diseaseQuestion = new ArrayList<>(diseaseQuestions);
        Collections.shuffle(diseaseQuestion);
        diseaseQuestion = diseaseQuestion.subList(0, 3);
        return diseaseQuestion;
    }


    /**
     * 构造问药品问题并高亮处理
     */
    private void getDrugCard(String pin, String sceneCode, List<Map<String, Object>> recommendedCards, Map<String, List<String>> skuHistoryMap,String query) {
        List<Map> drugItems = getCardQuestions(pin, sceneCode, skuHistoryMap.get("drugQuestion"),query);
        logger.info("FrontFassRobotPharmacistOpenScreenCardVega --> getQuestionCards drugItems:{}", JsonUtil.toJSONString(drugItems));
        if (drugItems.size() < 3) {
            Collections.shuffle(drugQuestions);
            drugItems.addAll(drugQuestions.subList(0, 3 - drugItems.size()));
        }
        //取3个或者3个以内，调用ner接口，组装问题数据
        //如果不足3个，从兜底数据补充
        if (CollectionUtil.isNotEmpty(drugItems)) {
            Map<String, Object> card = new HashMap<>();
            card.put("title", "查查药品");
            card.put("themeType", "drug");
            card.put("subTitle", "药品不知道怎么吃，帮您科学合理用药");
            card.put("items", drugItems);
            card.put("nativeId", "00010209");
            card.put("icon","https://img13.360buyimg.com/imagetools/jfs/t1/256619/10/7150/3535/6773e6a6F62657351/52366321974a0287.png");
            card.put("bgImg","https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
            recommendedCards.add(card);
        }
    }


    private List<String>  getOpenGuessDataList(String query) {
        List<String>  guessDataList = new ArrayList<>();
        if (StringUtil.isBlank(query)){
            return guessDataList;
        }
        String redisKey = "chatbot_pharmacist_open_guess_data_"+query.trim();
        String s = jimRedisService.get(redisKey);
        try {
            if (StringUtil.isNotBlank(s)){
                List<String>  dataList = JsonUtil.parseArray(s, String.class);
                Collections.shuffle(dataList);
                guessDataList =  dataList.subList(0, Math.min(3, dataList.size()));
            }
        }catch (Throwable ex){
            logger.error("FrontFassRobotPharmacistOpenScreenCardVega.getOpenGuessDataList==>ex",ex);
        }
        return guessDataList;
    }


    private List<Map> getCardQuestions(String pin, String sceneCode, List<String> skuList,String query) {
        List<Map> items = new ArrayList<>();
        List<String> drugQuestion  =new ArrayList<>();
        if (StringUtil.isNotBlank(query)){
            drugQuestion =  getOpenGuessDataList(query);
        }else {
            drugQuestion = new ArrayList<>(jdhChatLlmService.getAiGuessAskResult(pin, sceneCode, skuList,750));
        }
        if (CollectionUtil.isNotEmpty(drugQuestion)) {
            drugQuestion.sort(Comparator.comparingInt(String::length));
            if (drugQuestion.size() > 3) {
                drugQuestion = drugQuestion.subList(0, 3);
            }
            Map<String, List<String>> drugRichQuestion = jdhChatLlmService.getNerWords(drugQuestion,300);
            logger.info("FrontFassRobotPharmacistOpenScreenCardVega -> getCardQuestions drugRichQuestion:{}", JSON.toJSONString(drugRichQuestion));
            String richTemp = "<span style=\"color:#00b4c4\">%s</span>";
            for (String ques : drugQuestion) {
                Map quesMap = new HashMap();
                quesMap.put("text", ques);
                if (MapUtils.isNotEmpty(drugRichQuestion) && drugRichQuestion.containsKey(ques)) {
                    List<String> newWords = drugRichQuestion.get(ques);
                    if (CollectionUtil.isNotEmpty(newWords)) {
                        //超过70%不高亮
                        for (String newWord : newWords) {
                            if (ques.length() * 0.7 >= newWord.length()) {
                                String richNer = String.format(richTemp, newWord);
                                quesMap.put("richText", ques.replace(newWord, richNer));
                                break;
                            }
                        }
                    }
                }
                if (!quesMap.containsKey("richText")) {
                    quesMap.put("richText", ques);
                }
                items.add(quesMap);
            }
        }
        return items;
    }
}
