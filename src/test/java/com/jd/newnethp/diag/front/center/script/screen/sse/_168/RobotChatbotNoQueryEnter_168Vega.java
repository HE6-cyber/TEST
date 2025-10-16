package com.jd.newnethp.diag.front.center.script.screen.sse._168;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * @author lijinzhao6
 * @description: AI小微携带query词进入
 * @date 2025/4/21 11:29
 */
public class RobotChatbotNoQueryEnter_168Vega extends SingletonScript {

    private static final List<String> QUESTIONS = Arrays.asList("腹泻了如何明确病因？", "皮肤瘙痒可能是什么病？", "经常打喷嚏是什么原因？", "发烧了如何明确病因？", "总是头痛可能是什么病？", "容易口腔溃疡是什么原因？", "经常牙龈出血怎么办？", "总是咳嗽可能是什么病？", "手脚总是脱皮怎么办？", "经常犯困可能是什么疾病？", "注意力不集中是什么原因？", "头皮容易出油是为什么？");
    private static final List<String> question_highlight = Arrays.asList("腹泻", "皮肤瘙痒", "打喷嚏", "发烧", "头痛", "口腔溃疡", "牙龈出血", "咳嗽", "脱皮", "犯困", "注意力不集中", "出油");

    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private DuccUtil duccUtil;
    private final String JDH_AI_GATEWAY_URL = "/biz/router";
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;


    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotNoQueryEnter_168Vega -> run,binding:{}", JSON.toJSONString(binding));
        Object param = binding.getVariable("screenItemInfo");
        if (Objects.isNull(param)) {
            logger.error("RobotChatbotNoQueryEnter_168Vega paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;

        String sceneCode = null;

        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
        }
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        final List<JSONObject> questions = getQuestions(screenItemInfo, sceneCode);

        sendMessage(screenItemInfo, questions);

        return null;
    }


    private void sendMessage(ScreenItemInfo screenItemInfo, List<JSONObject> questions) {

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", "您好，我是AI医生小微，我可以帮您解答任何健康问题，快来问问我吧");
        jsonObject.put("streamChatId", UUID.randomUUID().toString());
        jsonObject.put("isEvaluation", false);
        jsonObject.put("screenChatSort", 1);
        jsonObject.put("attachment", Collections.singletonList(buildAttachment(questions)));
        jsonObject.put("isError", false);
        jsonObject.put("msgSource", "sse");
        jsonObject.put("isfinish", true);

        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);

    }


    private JSONObject buildAttachment(List<JSONObject> questions) {
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", questions);
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "MultiQuestionsCard");
        return jsonObject1;
    }


    private List<JSONObject> getQuestions(ScreenItemInfo screenItemInfo, String sceneCode) {

        List<JSONObject> result = new ArrayList<>();
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("sceneCode", sceneCode);
        final Map map = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildUserBrowseSkuGuessAskAttachment"));

        List<String> questions = null;
        if (MapUtils.isNotEmpty(map)) {
            questions = (List<String>) map.get("questions");
        }

        if (questions.size() > 3) {
            questions = questions.subList(0, 3);
        }
        final JSONObject jsonObject = buildSkuConsultCard(questions);
        if (Objects.nonNull(jsonObject)) {
            result.add(jsonObject);
        }

        //随机取三个问题
        final List<String> strings = JSON.parseArray(JSON.toJSONString(QUESTIONS), String.class);
        Collections.shuffle(strings);
        List<String> queList = strings.subList(0, 3);

        final JSONObject skuConsult = buildAskSymptomCard(queList);
        if (Objects.nonNull(skuConsult)) {
            result.add(skuConsult);
        }

        return result;
    }


    private JSONObject buildSkuConsultCard(List<String> queList) {
        if (CollectionUtil.isEmpty(queList)) {
            return null;
        }
        final List<JSONObject> jsonObjects = buildSkuConsultItems(queList);

        JSONObject card = new JSONObject();
        card.put("items", jsonObjects);
        card.put("themeType", "skuConsult");
        card.put("title", "商品咨询");
        card.put("subTitle", "不知道怎么选，怎么用？我来帮您！");
        card.put("nativeId", "00010209");
        //card.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/256619/10/7150/3535/6773e6a6F62657351/52366321974a0287.png");
        card.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
        return card;
    }


    private JSONObject buildAskSymptomCard(List<String> queList) {

        final List<JSONObject> symptomItems = buildAskSymptomItems(queList);
        if (CollectionUtil.isEmpty(symptomItems)) {
            return null;
        }
        JSONObject card = new JSONObject();
        card.put("items", symptomItems);
        card.put("themeType", "symptom");
        card.put("title", "问问症状");
        card.put("subTitle", "身体不舒服，可以这样问我");
        card.put("nativeId", "00010209");
        //card.put("icon", "https://img13.360buyimg.com/imagetools/jfs/t1/262198/33/5508/3480/6773e6a6Fff47eae4/e87dc378fd801ed9.png");
        card.put("bgImg", "https://img11.360buyimg.com/imagetools/jfs/t1/258880/8/6144/49928/6773ef28Fb0ea693b/45ee1705ccfd4bb1.png");
        return card;
    }


    private List<JSONObject> buildAskSymptomItems(List<String> queList) {
        if (CollectionUtil.isEmpty(queList)) {
            return null;
        }
        List<JSONObject> result = new ArrayList<>();
        for (String s : queList) {
            if (StringUtil.isBlank(s)) {
                continue;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("text", s);
            try {
                jsonObject.put("highlight", Collections.singletonList(question_highlight.get(QUESTIONS.indexOf(s))));
            } catch (Throwable throwable) {
                logger.error("buildTemplateData error", throwable);
            }
            jsonObject.put("highlightColor", "02b176");
            jsonObject.put("clickType", "event");

            result.add(jsonObject);
        }
        return result;
    }


    private List<JSONObject> buildSkuConsultItems(List<String> queList) {
        if (CollectionUtil.isEmpty(queList)) {
            return null;
        }

        final Map<String, List<String>> nerWords = getNerWords(queList);
        List<JSONObject> result = new ArrayList<>();
        for (String s : queList) {
            if (StringUtil.isBlank(s)) {
                continue;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("text", s);
            try {

                if (MapUtils.isNotEmpty(nerWords) && nerWords.containsKey(s)) {
                    List<String> newWords = nerWords.get(s);
                    if (CollectionUtil.isNotEmpty(newWords)) {
                        jsonObject.put("highlight", newWords);
                    }
                }
            } catch (Throwable throwable) {
                logger.error("buildTemplateData error", throwable);
            }
            jsonObject.put("highlightColor", "02b176");
            jsonObject.put("clickType", "event");

            result.add(jsonObject);
        }
        return result;
    }


    private Map<String, List<String>> getNerWords(List<String> inputs) {
        Map<String, List<String>> result = new HashMap<>();
        if (CollectionUtil.isNotEmpty(inputs)) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
            jsonObject.put("method", "jdh.llm.ner");
            JSONObject parameter = new JSONObject();
            parameter.put("data", inputs);
            parameter.put("source", "string");
            parameter.put("businessId", "string");
            parameter.put("useRule", true);
            jsonObject.put("parameter", parameter);
            String httpResult = sendAiRequest(propertyUtil.getJdh_model_gateway_url() + JDH_AI_GATEWAY_URL, jsonObject.toJSONString(), 300);
            List<List<String>> lists = parseNerResponse(httpResult);
            if (CollectionUtil.isNotEmpty(lists) && lists.size() == inputs.size()) {
                for (int i = 0; i < inputs.size(); i++) {
                    result.put(inputs.get(i), lists.get(i));
                }
            }
        }
        return result;
    }


    private List<List<String>> parseNerResponse(String response) {
        List<List<String>> result = new ArrayList<>();
        try {
            JSONObject aiResObj = JsonUtil.parseObject(response);
            if (aiResObj.containsKey("code") && aiResObj.getInteger("code") == 0 && aiResObj.containsKey("data")) {
                if (Objects.nonNull(aiResObj.get("data"))) {
                    JSONArray datas = aiResObj.getJSONObject("data").getJSONArray("data");
                    if (CollectionUtil.isNotEmpty(datas)) {
                        for (int i = 0; i < datas.size(); i++) {
                            List<String> wordList = new ArrayList<>();
                            JSONArray wordsArr = datas.getJSONArray(i);
                            if (CollectionUtil.isNotEmpty(wordsArr)) {
                                for (int j = 0; j < wordsArr.size(); j++) {
                                    wordList.add(wordsArr.getJSONObject(j).getString("entityName"));
                                    JSONArray subEntitiesArray = wordsArr.getJSONObject(j).getJSONArray("subEntities");
                                    if (CollectionUtil.isNotEmpty(subEntitiesArray)) {
                                        for (int k = 0; k < subEntitiesArray.size(); k++) {
                                            wordList.add(subEntitiesArray.getJSONObject(k).getString("entityName"));
                                        }
                                    }
                                }
                            }
                            result.add(wordList);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("RobotChatbotNoQueryEnter_168Vega-->parseNerResponse error", e);
        }
        return result;
    }

    private String sendAiRequest(String url, String jsonStr, int socketTimeout) {
        logger.info("RobotChatbotNoQueryEnter_168Vega -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.ROBOT_ROBOT4GUESSWANTVEGA_GETAIGUESSASKRESULT);
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(200) // 连接超时
                .setConnectionRequestTimeout(200) // 请求超时
                .setSocketTimeout(socketTimeout) // 套接字超时
                .build();
        HttpPost httpPost = new HttpPost(url);
        httpPost.setConfig(requestConfig);
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");

        // 设置参数---设置消息实体 也就是携带的数据
        StringEntity entity = new StringEntity(jsonStr, StandardCharsets.UTF_8);
        // 设置编码格式
        entity.setContentEncoding("UTF-8");
        // 发送Json格式的数据请求
        entity.setContentType("application/json");
        // 把请求消息实体塞进去
        httpPost.setEntity(entity);
        // 执行http的post请求
        CloseableHttpResponse httpResponse;
        String result = null;
        try {
            httpResponse = httpClient.execute(httpPost);
            result = EntityUtils.toString(httpResponse.getEntity(), "UTF-8");
            if (httpResponse.getStatusLine().getStatusCode() != 200) {
                logger.warn("RobotChatbotNoQueryEnter_168Vega -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("RobotChatbotNoQueryEnter_168Vega -> sendPostReq | error", e);
            e.printStackTrace();
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("RobotChatbotNoQueryEnter_168Vega -> sendPostReq | result:{}", result);
        return result;
    }
}
