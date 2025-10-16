package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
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
 * @description: 机器人4.0猜你想问接口
 * @date 2024/4/18 14:34
 */
public class Robot4GuessWantVega extends SingletonScript {

    /**
     * 健康大模型网关地址
     */
    private final String JDH_MODEL_GATEWAY_URL = "/biz/rest";

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    private static final Map<String, List<String>> guessWantQuestionsMap = new HashMap<>();

    private static final Map<String,String>  guessWantStrategy = new HashMap<>();

    static {
        guessWantQuestionsMap.put("default", Arrays.asList("点此拆盲盒，享优惠大礼！", "天气渐暖，预防感冒小技巧", "初夏胃肠疾病如何预防?", "如何预防花粉过敏？", "运动后如何快速补充电解质？", "如何缓解季节性鼻炎？", "夏季减肥保健品如何选？"));
        guessWantQuestionsMap.put("144", Arrays.asList("点此拆盲盒，享优惠大礼！", "天气渐暖，预防感冒小技巧", "初夏胃肠疾病如何预防?", "如何预防花粉过敏？", "运动后如何快速补充电解质？", "如何缓解季节性鼻炎？", "夏季减肥保健品如何选？"));
        guessWantQuestionsMap.put("147", Arrays.asList("季节性过敏药物的选择和使用注意事项？", "热中暑的早期症状有哪些，如何快速反应？", "流感治疗的主要药物？", "腹泻的常见原因及预防？", "怎么提升免疫力？", "我最近总是感到疲倦，为什么？", "如何控制血糖？"));
//        guessWantQuestionsMap.put("148", Arrays.asList("运动后如何快速补充电解质？", "夏季减肥保健品如何选？", "提升免疫力的保健品有哪些？", "蛋白粉如何挑选？", "哪些保健品利于心血管健康？", "如何补充蛋白质？", "不同类型维生素的作用是？"));
        guessWantQuestionsMap.put("148", Arrays.asList("运动后如何快速补充电解质？", "秋季呼吸道养护怎么选？", "提升免疫力的保健品有哪些？", "蛋白粉如何挑选？", "哪些保健品利于心血管健康？", "如何补充蛋白质？", "不同类型维生素的作用是？"));
        guessWantQuestionsMap.put("165",Arrays.asList("腹泻了如何明确病因？", "皮肤瘙痒怎么办？", "经常打喷嚏是什么原因？", "感冒发烧了怎么用药？", "总是头痛可能是什么病？", "容易口腔溃疡是什么原因？", "牙龈出血怎么办？", "总是咳嗽可能是什么病？", "手脚总是脱皮怎么办？", "经常犯困可能是什么疾病？", "注意力不集中是什么原因？", "头皮容易出油是为什么？", "高血压如何控制", "手脚冰凉如何调理", "孩子缺乏维生素怎么办"));
        guessWantStrategy.put("165","local");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("Robot4GuessWantVega -> binding:{}", JSON.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        List<String> guessWantQuestions = guessWantQuestionsMap.get("default");
        try {
            Object screenItemIdObj = binding.getVariable("screenItemId");
            if (Objects.isNull(screenItemIdObj)) {
                logger.error("Robot4GuessWantVega screenItemId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("Robot4GuessWantVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Long screenItemId = (Long) screenItemIdObj;
            String pin = (String) pinObj;
            logger.info("Robot4GuessWantVega -> run | screenItemId:{},pin:{}", screenItemId, pin);

            String sceneCode = null;
            final ScreenItemInfo screenItemInfo = getScreenItemInfo(screenItemId, pin);

            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemId.toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            guessQuestion(result, screenItemInfo, sceneCode, pin);

        } catch (Exception e) {
            logger.error("Robot4GuessWantVega#run error", e);
            result.put("guessAsk", guessWantQuestions);
        }
        return result;
    }

    public List<Integer> generateUniqueRandomNumbers(int num) {
        List<Integer> result = new ArrayList<>();
        List<Integer> numbers = new ArrayList<>();

        // 初始化一个包含0到6的列表
        for (int i = 0; i < 7; i++) {
            numbers.add(i);
        }

        // 使用Collections.shuffle方法随机打乱列表
        Collections.shuffle(numbers);

        for (int i = 0; i < num; i++) {
            result.add(numbers.get(i));
        }
        return result;
    }


    /**
     * 获取检测配置
     *
     * @param screenItemId
     * @return
     */
    private String getScreenConfig(Long screenItemId) {
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemId, "");
        if (StringUtil.isBlank(config)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return config;
    }

    /**
     * 获取指定检测配置信息
     *
     * @param screenItemId
     * @param userPin
     * @return
     */
    public ScreenItemInfo getScreenItemInfo(Long screenItemId, String userPin) {
        String config = getScreenConfig(screenItemId);
        ScreenItemInfo dto = JsonUtil.parseObject(config, ScreenItemInfo.class);
        dto.setPin(userPin);
        logger.info("Robot4GuessWantVega.getScreenItemInfo,ScreenItemInfo:{}", JsonUtil.toJSONString(dto));
        return dto;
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
            logger.info("Robot4GuessWantVega -> extractContent | error,throwable", throwable);
        }
        return result;
    }

    private void guessQuestion(Map<String, Object> result, ScreenItemInfo screenItemInfo, String sceneCode, String pin) {
        List<String> guessWantQuestions = guessWantQuestionsMap.get(screenItemInfo.getScreenItemId().toString());
        if (CollectionUtil.isEmpty(guessWantQuestions)) {
            guessWantQuestions = guessWantQuestionsMap.get("default");
        }
        String  strategy =  guessWantStrategy.get(screenItemInfo.getScreenItemId().toString());
        List<String> content = new ArrayList<>();
        if (!Objects.equals(strategy,"local")){
            /**
             * 获取sku
             */
            List<JSONObject> configList = getBrowseHistoryConfig(screenItemInfo.getScreenItemId());
            Map<String, List<JSONObject>> skuCategoryMap = new HashMap<>();
            skuCategoryMap.put(sceneCode, configList);
            Map<String, List<String>> productIdBrowseHistory = screenToolService.getProductIdBrowseHistory(pin, skuCategoryMap, 10);
            List<String> skuList = new ArrayList<>();
            if (MapUtils.isNotEmpty(productIdBrowseHistory)) {
                skuList = productIdBrowseHistory.get(sceneCode);
            }
            logger.info("Robot4GuessWantVega -> skuList:{}", JSON.toJSONString(skuList));
            content = getAiGuessAskResult(pin, sceneCode, skuList);
        }else {
            content =guessWantQuestions;
        }
        if (content.size() < 7 && !Objects.equals(strategy,"local")) {
            int num = 7 - content.size();
            final List<Integer> integers = generateUniqueRandomNumbers(num);
            for (Integer index : integers) {
                final String s = guessWantQuestions.get(index);
                content.add(s);
            }
        }
        logger.info("Robot4GuessWantVega -> 组装完成后content:{}", JSON.toJSONString(content));

        String redisKey = "robot4_guess_want_redis_key_prefix_" + pin + "_" + screenItemInfo.getScreenItemId();
        jimRedisService.lPush(redisKey, JSON.toJSONString(content));
        jimRedisService.expire(redisKey, screenItemInfo.getRecordStrategyDurationSecond());
        result.put("guessAsk", content);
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
        List<String> content = new ArrayList<>();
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
        String httpResult = sendAiRequest(propertyUtil.getJdh_model_gateway_url() + JDH_MODEL_GATEWAY_URL, jsonObject.toJSONString(),500);
        content = extractContent(httpResult);
        logger.info("Robot4GuessWantVega -> 算法返回content:{}", JSON.toJSONString(content));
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
        logger.info("Robot4GuessWantVega -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.ROBOT_ROBOT4GUESSWANTVEGA_GETAIGUESSASKRESULT);
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(200) // 连接超时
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
                logger.warn("Robot4GuessWantVega -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("Robot4GuessWantVega -> sendPostReq | error", e);
            e.printStackTrace();
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("Robot4GuessWantVega -> sendPostReq | result:{}", result);
        return result;
    }
}
