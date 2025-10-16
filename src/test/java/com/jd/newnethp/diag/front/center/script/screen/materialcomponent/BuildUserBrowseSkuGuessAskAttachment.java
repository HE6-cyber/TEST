package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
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
 * @description: 构建用户浏览历史sku的猜你想问
 * @date 2025/4/21 17:43
 */
public class BuildUserBrowseSkuGuessAskAttachment extends SingletonScript {

    private final String JDH_MODEL_GATEWAY_URL = "/biz/rest";

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    private static final Map<String, List<String>> guessWantQuestionsMap = new HashMap<>();

    static {
        guessWantQuestionsMap.put("default", Arrays.asList("预防流感，医用口罩怎么选？", "医用面膜有哪些推荐品牌？", "关节疼痛，止痛贴怎么选？"));
    }


    @Override
    public Object run(Binding binding) {
        logger.info("BuildUserBrowseSkuGuessAskAttachment -> run | binding:{}", JSON.toJSONString(binding));
        Object param = binding.getVariable("screenItemInfo");
        if (Objects.isNull(param)) {
            logger.error("BuildUserBrowseSkuGuessAskAttachment screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String sceneCode = binding.getVariable("sceneCode").toString();
        if (StringUtil.isEmpty(sceneCode)) {
            logger.info("BuildUserBrowseSkuGuessAskAttachment sceneCode is null");
            return null;
        }

        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;

        final List<String> questions = guessQuestion(screenItemInfo, sceneCode);

        JSONObject result = new JSONObject();
        result.put("questions", questions);

        return result;
    }


    private List<String> guessQuestion(ScreenItemInfo screenItemInfo, String sceneCode) {
        List<String> guessWantQuestions = guessWantQuestionsMap.get(screenItemInfo.getScreenItemId().toString());
        if (CollectionUtil.isEmpty(guessWantQuestions)) {
            guessWantQuestions = guessWantQuestionsMap.get("default");
        }
        List<String> content;
        List<JSONObject> configList = getBrowseHistoryConfig(screenItemInfo.getScreenItemId());
        Map<String, List<JSONObject>> skuCategoryMap = new HashMap<>();
        skuCategoryMap.put(sceneCode, configList);
        Map<String, List<String>> productIdBrowseHistory = screenToolService.getProductIdBrowseHistory(screenItemInfo.getPin(), skuCategoryMap, 10);
        List<String> skuList = new ArrayList<>();
        if (MapUtils.isNotEmpty(productIdBrowseHistory)) {
            skuList = productIdBrowseHistory.get(sceneCode);
        }
        logger.info("BuildUserBrowseSkuGuessAskAttachment -> skuList:{}", JSON.toJSONString(skuList));


        content = getAiGuessAskResult(screenItemInfo.getPin(), sceneCode, skuList);
        if (content.size() < 3) {
            int num = 3 - content.size();
            final List<Integer> integers = generateUniqueRandomNumbers(num);
            for (Integer index : integers) {
                final String s = guessWantQuestions.get(index);
                content.add(s);
            }
        }
        logger.info("BuildUserBrowseSkuGuessAskAttachment -> 组装完成后content:{}", JSON.toJSONString(content));
        return content;
    }

    public List<Integer> generateUniqueRandomNumbers(int num) {
        List<Integer> result = new ArrayList<>();
        List<Integer> numbers = new ArrayList<>();

        // 初始化一个包含0到6的列表
        for (int i = 0; i < 3; i++) {
            numbers.add(i);
        }

        // 使用Collections.shuffle方法随机打乱列表
        Collections.shuffle(numbers);

        for (int i = 0; i < num; i++) {
            result.add(numbers.get(i));
        }
        return result;
    }


    private List<JSONObject> getBrowseHistoryConfig(Long screenItemId) {
        List<JSONObject> configList = new ArrayList<>();
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_BrowseHistory_config_" + screenItemId, "");
        if (StringUtil.isNotBlank(config)) {
            configList = JsonUtil.parseArray(config, JSONObject.class);
        }
        return configList;
    }


    private List<String> getAiGuessAskResult(String pin, String sceneCode, List<String> skuList) {
        List<String> content;
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("model", "Chatbot");
        jsonObject.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
        jsonObject.put("method", "jdh.chatbot.guess.ask");
        jsonObject.put("scene_code", sceneCode);
        JSONObject parameter = new JSONObject();
        if (CollectionUtil.isNotEmpty(skuList)) {
            List<JSONObject> sku_info_list = new ArrayList<>();
            parameter.put("sku_info_list", sku_info_list);
            for (String skuId : skuList) {
                JSONObject skuO = new JSONObject();
                skuO.put("sku_id", skuId);
                sku_info_list.add(skuO);
            }
        }
        parameter.put("pin", pin);
        jsonObject.put("parameter", parameter);
        String httpResult = sendAiRequest(propertyUtil.getJdh_model_gateway_url() + JDH_MODEL_GATEWAY_URL, jsonObject.toJSONString(), 50000);
        content = extractContent(httpResult);
        logger.info("BuildUserBrowseSkuGuessAskAttachment -> 算法返回content:{}", JSON.toJSONString(content));
        return content;
    }


    /**
     * 发起http请求，设置了1s的超时时间
     *
     * @param url
     * @param jsonStr
     * @return
     */
    private String sendAiRequest(String url, String jsonStr, int socketTimeout) {
        logger.info("BuildUserBrowseSkuGuessAskAttachment -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
        CallerInfo callerInfo = UmpUtil.getInstance().start("BuildUserBrowseSkuGuessAskAttachment.sendAiRequest");
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(3000) // 连接超时
                .setConnectionRequestTimeout(3000) // 请求超时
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
                logger.warn("BuildUserBrowseSkuGuessAskAttachment -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("BuildUserBrowseSkuGuessAskAttachment -> sendPostReq | error", e);
            e.printStackTrace();
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("BuildUserBrowseSkuGuessAskAttachment -> sendPostReq | result:{}", result);
        return result;
    }

    private List<String> extractContent(String jsonResponse) {
        List<String> result = new ArrayList<>();

        try {
            // 将字符串转换为JSONObject
            JSONObject jsonObject = JSON.parseObject(jsonResponse);

            // 获取choices数组
            JSONArray choices = jsonObject.getJSONArray("choices");

            // 遍历choices数组
            for (int i = 0; i < choices.size(); i++) {
                JSONObject choice = choices.getJSONObject(i);
                JSONObject message = choice.getJSONObject("message");
                JSONArray attachments = message.getJSONArray("attachment");

                // 遍历attachments数组
                for (int j = 0; j < attachments.size(); j++) {
                    JSONObject attachment = attachments.getJSONObject(j);
                    JSONArray contentArray = attachment.getJSONArray("content");

                    // 遍历content数组，并添加到contents列表中
                    for (int k = 0; k < contentArray.size(); k++) {
                        result.add(contentArray.getString(k));
                    }
                }
            }

        } catch (Throwable throwable) {
            logger.info("BuildUserBrowseSkuGuessAskAttachment -> extractContent | error,throwable", throwable);
        }
        return result;
    }


}
