package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmBaseReqDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmRespDto;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Service
public class JdhChatLlmServiceImpl implements JdhChatLlmService {

    @Resource
    ChatbotConfigPropertyUtil chatbotConfigPropertyUtil;
    /**
     * 健康大模型网关地址
     */
    private final String JDH_MODEL_GATEWAY_URL = "/biz/rest";
    /**
     * 健康大模型网关地址，仅透传场景使用
     */
    private final String JDH_AI_GATEWAY_URL = "/biz/router";
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.screen.impl.JdhChatLlmServiceImpl.addChatMessages", mState = {JProEnum.TP, JProEnum.FunctionError})
    public boolean addChatMessages(JdhChatLlmBaseReqDto reqDto) {
        if (StringUtil.isEmpty(reqDto.getChat_code()) || StringUtil.isEmpty(reqDto.getScene_code()) || StringUtil.isEmpty(reqDto.getPin())) {
            return false;
        }
        if (CollectionUtil.isEmpty(reqDto.getMessage_list())) {
            return false;
        }
        try {
            reqDto.setApp_key(chatbotConfigPropertyUtil.getJdh_model_gateway_appKey());
            final String postPath = "/chat/add_cust_message";
            String reqUrl = chatbotConfigPropertyUtil.getJdh_model_gateway_url() + postPath;
            String result = HttpUtil.sendPost(reqUrl, JSON.toJSONString(reqDto), 2);
            if (StringUtil.isNotEmpty(result)) {
                TypeReference<JdhChatLlmRespDto<Map>> typeRef = new TypeReference<JdhChatLlmRespDto<Map>>() {
                };
                JdhChatLlmRespDto<Map> jdhChatLlmRespDto = JSON.parseObject(result, typeRef);
                if (jdhChatLlmRespDto.isSuccess()) {
                    if (MapUtils.isNotEmpty(jdhChatLlmRespDto.getData()) && jdhChatLlmRespDto.getData().containsKey("success")) {
                        return jdhChatLlmRespDto.getData().get("success").toString().equals("1");
                    }
                }
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Exception e) {
            log.error("JdhChatLlmServiceImpl.addChatMessages 调用RPC失败", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    public List<String> getAiGuessAskResult(String pin, String sceneCode, List<String> skuList, Integer timeoutMilliSec) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.ROBOT_ROBOT4GUESSWANTVEGA_GETAIGUESSASKRESULT);
        List<String> content = new ArrayList<>();
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("model", "Chatbot");
            jsonObject.put("app_key", chatbotConfigPropertyUtil.getJdh_model_gateway_appKey());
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
            String httpResult = sendAiRequest(chatbotConfigPropertyUtil.getJdh_model_gateway_url() + JDH_MODEL_GATEWAY_URL, jsonObject.toJSONString(), timeoutMilliSec);
            content = extractContent(httpResult);
        } catch (Exception e) {
            log.error("JdhChatLlmServiceImpl -> getAiGuessAskResult | error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        log.info("JdhChatLlmServiceImpl -> 算法返回content:{}", JSON.toJSONString(content));
        return content;
    }

    public Map<String, List<String>> getNerWords(List<String> inputs, Integer timeoutMilliSec) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.ROBOT_JDHCHATLLMSERVICE_GETNERWORDS);
        Map<String, List<String>> result = new HashMap<>();
        if (CollectionUtil.isEmpty(inputs)) {
            return result;
        }
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("app_key", chatbotConfigPropertyUtil.getJdh_model_gateway_appKey());
            jsonObject.put("method", "jdh.llm.ner");
            JSONObject parameter = new JSONObject();
            parameter.put("data", inputs);
            parameter.put("source", "string");
            parameter.put("businessId", "string");
            parameter.put("useRule", true);
            jsonObject.put("parameter", parameter);
            String httpResult = sendAiRequest(chatbotConfigPropertyUtil.getJdh_model_gateway_url() + JDH_AI_GATEWAY_URL, jsonObject.toJSONString(), timeoutMilliSec);
            List<List<String>> lists = parseNerResponse(httpResult);
            if (CollectionUtil.isNotEmpty(lists) && lists.size() == inputs.size()) {
                for (int i = 0; i < inputs.size(); i++) {
                    result.put(inputs.get(i), lists.get(i));
                }
            }
        } catch (Exception e) {
            log.error("JdhChatLlmServiceImpl -> getNerWords | error", e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return result;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.screen.impl.JdhChatLlmServiceImpl.addChatMessages-Map", mState = {JProEnum.TP, JProEnum.FunctionError})
    public boolean addChatMessages(Map paramMap) {
        if(MapUtils.isEmpty(paramMap)){
           return false;
        }
        if(StringUtil.isEmpty(MapUtils.getString(paramMap, "chat_code"))
                || StringUtil.isEmpty(MapUtils.getString(paramMap, "scene_code"))
                || StringUtil.isEmpty(MapUtils.getString(paramMap, "pin"))){
            return false;
        }
        if (Objects.isNull(MapUtils.getObject(paramMap, "message_list"))) {
            return false;
        }
        try {
            //reqDto.setApp_key(chatbotConfigPropertyUtil.getJdh_model_gateway_appKey());
            paramMap.put("app_key",chatbotConfigPropertyUtil.getJdh_model_gateway_appKey());
            final String postPath = "/chat/add_cust_message";
            String reqUrl = chatbotConfigPropertyUtil.getJdh_model_gateway_url() + postPath;
            String result = HttpUtil.sendPost(reqUrl, JSON.toJSONString(paramMap), 2);
            if (StringUtil.isNotEmpty(result)) {
                TypeReference<JdhChatLlmRespDto<Map>> typeRef = new TypeReference<JdhChatLlmRespDto<Map>>() {
                };
                JdhChatLlmRespDto<Map> jdhChatLlmRespDto = JSON.parseObject(result, typeRef);
                if (jdhChatLlmRespDto.isSuccess()) {
                    if (MapUtils.isNotEmpty(jdhChatLlmRespDto.getData()) && jdhChatLlmRespDto.getData().containsKey("success")) {
                        return jdhChatLlmRespDto.getData().get("success").toString().equals("1");
                    }
                }
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Exception e) {
            log.error("JdhChatLlmServiceImpl.addChatMessages 调用RPC失败", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    private List<List<String>> parseNerResponse(String response) {
        List<List<String>> result = new ArrayList<>();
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
        return result;
    }

    private List<String> extractContent(String jsonResponse) {
        List<String> result = new ArrayList<>();
        if (StringUtil.isEmpty(jsonResponse)) {
            return result;
        }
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
        return result;
    }
    private String sendAiRequest(String url, String jsonStr, int socketTimeout) {
        log.info("JdhChatLlmServiceImpl -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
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
                log.warn("JdhChatLlmServiceImpl -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            log.error("JdhChatLlmServiceImpl -> sendPostReq | error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        log.info("JdhChatLlmServiceImpl -> sendPostReq | result:{}", result);
        return result;
    }

}
