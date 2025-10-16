package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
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

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 170智能药师换一换 获取新的猜你想问列表 脚本
 */
public class FrontFassRobotPharmacistChangeGuess_170Vega extends SingletonScript {

    @Resource
    private DuccUtil duccUtil;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private GrayscaleService grayscaleService;


    @Override
    public Object run(Binding binding) {
        try {
            logger.info("FrontFassRobotPharmacistChangeGuess_170Vega -> run | binding:{}", JSON.toJSONString(binding));
            String pin = (String)binding.getVariable("pin");
            String drugskuId = (String)binding.getVariable("drugskuId");
            String screenItemId = (String)binding.getVariable("screenItemId");
            String chatBotPin = (String)binding.getVariable("chatBotPin");
            Boolean isChange = (Boolean)binding.getVariable("isChange");
            List<String> skuList = Collections.singletonList(drugskuId);
            if (Objects.isNull(pin)) {
                logger.error("FrontFassRobotPharmacistChangeGuess_170Vega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            List<String> queList;
//            PageTouchstoneResult pageTouchstoneResult2 = grayscaleService.pageTouchstone(pin, "JDHNethpPatient_91044", null, false);
//            if (pageTouchstoneResult2.getGrayscaleResultBool()) {
                queList = buildPharmacistGuessYouWantAsk(drugskuId, pin);
//            }else {
//                queList = algorithmQueList(pin, skuList, screenItemId, chatBotPin, isChange);
//            }
            return buildHealthList(queList, isChange);

        } catch (Throwable throwable) {
            logger.error("FrontFassRobotPharmacistChangeGuess_170Vega -> run error", throwable);
        }
        return null;
    }

    private List<String> algorithmQueList(String pin, List<String> skuList, String screenItemId, String chatBotPin, Boolean isChange){
        String sceneCode = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemId);
            sceneCode = sceneMap.get(chatBotPin);
        }
        logger.info("FrontFassRobotPharmacistChangeGuess_170Vega.run,chatBotPin：{},sceneCode={}", chatBotPin, sceneCode);
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject guessAskParam = new JSONObject();
        guessAskParam.put("model", "Chatbot");
        guessAskParam.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
        guessAskParam.put("method", "jdh.chatbot.guess.ask");
        guessAskParam.put("scene_code", sceneCode);
        JSONObject parameter = new JSONObject();
        List<JSONObject> sku_info_list = new ArrayList<>();
        parameter.put("sku_info_list", sku_info_list);
        parameter.put("need_fall_back", "1");
        for (String skuId : skuList) {
            JSONObject skuO = new JSONObject();
            skuO.put("sku_id", skuId);
            sku_info_list.add(skuO);
        }
        parameter.put("pin", pin);
        guessAskParam.put("parameter", parameter);
        String JDH_MODEL_GATEWAY_URL = "/biz/rest";
        String httpResult = getAiGuessAskResult(propertyUtil.getJdh_model_gateway_url() + JDH_MODEL_GATEWAY_URL, guessAskParam.toJSONString());
        return extractContent(httpResult);
    }

    private Object buildHealthList(List<String> queList, Boolean isChange) {
        List<Map<String, Object>> healthList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(queList)) {
            String rightIcon = "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png";
            for (String que : queList) {
                if (StringUtil.isBlank(que)) {
                    continue;
                }
                Map<String, Object> map = new HashMap<>();
                //如果是json格式的话,格式化并放入意图信息
                if (que.contains("question")) {
                    JSONObject jsonObject = JsonUtil.parseObject(que);
                    if (jsonObject != null) {
                        String question = jsonObject.getString("question");
                        if (StringUtil.isNotBlank(question)) {
                            map.put("text", question);
                        }
                        if (StringUtil.isNotBlank(jsonObject.getString("iconUrl"))) {
                            map.put("iconUrl", jsonObject.getString("iconUrl"));
                        }
                        jsonObject.put("bizCode", ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode());
                        map.put("customBiz", JsonUtil.toJSONString(jsonObject));
                    }
                } else {
                    Map<String, Object> bizData = new HashMap<>();
                    bizData.put("bizCode", ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode());
                    map.put("customBiz", JsonUtil.toJSONString(bizData));
                    map.put("text", que);
                }

                if (!isChange) {
                    map.put("rightIcon", rightIcon);
                    map.put("clickType", "event");
                }
                healthList.add(map);
            }
        }
        if (CollectionUtil.isEmpty(healthList)){
            return null;
        }
        Map<String, Object> content = new HashMap<>();
        content.put("healthList", healthList);
        return content;
    }

    private String getAiGuessAskResult(String url, String jsonStr) {
        logger.info("FrontFassRobotPharmacistChangeGuess_170Vega -> getAiGuessAskResult | url:{},jsonStr:{}", url, jsonStr);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.ROBOT_ROBOT4GUESSWANTVEGA_GETAIGUESSASKRESULT);
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(200) // 连接超时
                .setConnectionRequestTimeout(200) // 请求超时
                .setSocketTimeout(1000) // 套接字超时
                .build();
        // 创建post请求方式实例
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
                logger.warn("FrontFassRobotPharmacistChangeGuess_170Vega -> getAiGuessAskResult | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("FrontFassRobotPharmacistChangeGuess_170Vega -> getAiGuessAskResult | error", e);
            e.printStackTrace();
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("FrontFassRobotPharmacistChangeGuess_170Vega -> getAiGuessAskResult | result:{}", result);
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
            logger.info("FrontFassRobotPharmacistChangeGuess_170Vega -> extractContent | error,throwable", throwable);
        }
        return result;
    }

    private List<String> buildPharmacistGuessYouWantAsk(String skuId, String pin) {
        logger.info("Robot4SkuConsultVega -> buildPharmacistGuessYouWantAsk,skuId={},pin={}", skuId, pin);
        List<String> qaList = new ArrayList<>();
        List<String> skuList = new ArrayList<>();
        skuList.add(skuId);
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(skuList, pin);
        if (MapUtils.isEmpty(productInfoBySkuIds) || !productInfoBySkuIds.containsKey(skuList.get(0))) {
            logger.error("Robot4SkuConsultVega productInfoBySkuIds is null");
            return qaList;
        }
        ProductInfo productInfo = productInfoBySkuIds.get(skuId);
        // 从ducc配置中获取药师类目对应的问题配置
        JSONObject pharmacistCategoryIdGuessAskConfig = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "pharmacist_categoryId_guess_ask", JSONObject.class, null);
        if (pharmacistCategoryIdGuessAskConfig == null) {
            logger.info("Robot4SkuConsultVega->buildPharmacistGuessYouWantAsk,skuId={},pharmacistCategoryIdGuessAskList is empty", skuId);
            return qaList;
        }

        // 获取类目ID，如果为空则使用default
        String categoryIdToFind = (productInfo != null && productInfo.getCatid() != null)
                ? productInfo.getCatid().toString()
                : "default";

        // 通过类目获取相应问题
        JSONObject categoryIdGuessAskConfig = pharmacistCategoryIdGuessAskConfig.getJSONObject(categoryIdToFind);
        if (categoryIdGuessAskConfig == null){
            categoryIdGuessAskConfig = pharmacistCategoryIdGuessAskConfig.getJSONObject("default");
        }
        if (categoryIdGuessAskConfig == null){
            return qaList;
        }
        List<String> categoryQList = categoryIdGuessAskConfig.getJSONArray("guessAsk").toJavaList(String.class);
        // 对categoryQList打乱顺序重排
        Collections.shuffle(categoryQList);
        // 添加类目问题到结果列表，最多5个
        if (!categoryQList.isEmpty()) {
            qaList.addAll(categoryQList.subList(0, Math.min(categoryQList.size(), 5)));
        }

        logger.info("Robot4SkuConsultVega->buildPharmacistGuessYouWantAsk,skuId={},categoryIdToFind={},categoryQList={},qaList={}",
                skuId, categoryIdToFind, JsonUtil.toJSONString(categoryQList), JsonUtil.toJSONString(qaList));

        return qaList;
    }
}
