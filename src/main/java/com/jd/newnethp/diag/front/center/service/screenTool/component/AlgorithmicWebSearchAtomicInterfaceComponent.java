package com.jd.newnethp.diag.front.center.service.screenTool.component;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotAsyncTimeoutExecutorUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.JdSsrfCheckUtil;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * @ClassName AlgorithmicWebSearchAtomicInterfaceComponent
 * @Author gaoyanguo3
 * @Description 算法原子接口组件 - webSearch接口
 * @Date 18:18 2025/7/16
 **/
@Component
@Slf4j
public class AlgorithmicWebSearchAtomicInterfaceComponent {






    /**
     * 重排
     */
    private static final String  request_method_retrieval_rerank = "jdh.component.retrieval.rerank";
    /**
     * web search
     */
    private static final String  request_method_web_search = "/v1/web-search";





    @Autowired
    private ChatbotAsyncTimeoutExecutorUtils chatbotAsyncTimeoutExecutorUtils;

    @Autowired
    private JdSsrfCheckUtil jdSsrfCheckUtil;











    /**
     * 搜索(web-search)接口（非流式）
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>   getWebSearch(Map<String,Object> param,Map<String,String> headers,Integer timeout,String url){
        String httpUrl = url+request_method_web_search;
        log.info("AlgorithmicWebSearchAtomicInterfaceComponent.getWebSearch param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,httpUrl);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getWebSearch_MONITOR");
        try {
            Map<String,Object>  result =  getWebSearchData(httpUrl,param,headers,timeout);
            return result;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicWebSearchAtomicInterfaceComponent.getWebSearch ex",ex);
            return new HashMap<>();
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getWebSearchData(String gatewayUrl, Map<String, Object> parameters,Map<String,String> headers, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getWebSearchDataByHttpRequest(gatewayUrl, parameters,headers),timeout, TimeUnit.MILLISECONDS);
    }



    private Map<String, Object> getWebSearchDataByHttpRequest(String httpUrl, Map<String, Object> parameters,Map<String,String> headers) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicWebSearchAtomicInterfaceComponent.getWebSearchDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }

        HttpResponse execute = HttpRequest.post(httpUrl).headerMap(headers,true).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicWebSearchAtomicInterfaceComponent.getWebSearchDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                JSONArray jsonArray = jsonObject.getJSONArray("search_result");
                if (jsonArray!=null && !jsonArray.isEmpty()){
                    resultMap.put("search_result",jsonArray);
                }
            }
        }
        return resultMap;
    }



    /**
     * 搜索(web-search)接口（非流式）
     * @param param
     * @param timeout
     * @param url
     * @return
     */
    public  Map<String,Object>   getRetrievalRerank(Map<String,Object> param,Integer timeout,String url){
        param.put("method",request_method_retrieval_rerank);
        log.info("AlgorithmicWebSearchAtomicInterfaceComponent.getRetrievalRerank param={},timeout={},url={}",JsonUtil.toJSONString(param),timeout,url);
        CallerInfo callerInfo = UmpUtil.getInstance().start("screenTool.ai.chatbot.getRetrievalRerank_MONITOR");
        try {
            Map<String,Object>  result =  getRetrievalRerankData(url,param,timeout);
            return result;
        }catch (Throwable ex) {
            UmpUtil.getInstance().error(callerInfo);
            log.info("AlgorithmicWebSearchAtomicInterfaceComponent.getRetrievalRerank ex",ex);
            return null;
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private Map<String, Object> getRetrievalRerankData(String gatewayUrl, Map<String, Object> parameters, Integer timeout) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getRetrievalRerankDataByHttpRequest(gatewayUrl, parameters),timeout, TimeUnit.MILLISECONDS);
    }



    private Map<String, Object> getRetrievalRerankDataByHttpRequest(String httpUrl, Map<String, Object> parameters) {
        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("AlgorithmicWebSearchAtomicInterfaceComponent.getRetrievalRerankDataByHttpRequest 地址不合法，请检查");
            return new HashMap<>();
        }
        String  headerReqId = (String) parameters.get("x_request_id");
        HttpResponse execute = HttpRequest.post(httpUrl).header("X-Request-Id",headerReqId).body(JsonUtil.toJSONString(parameters)).execute();
        Map<String, Object> resultMap = new HashMap<>();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("AlgorithmicWebSearchAtomicInterfaceComponent.getRetrievalRerankDataByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                Integer code = jsonObject.getInteger("code");
                if (Objects.equals(code, 0)) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    JSONObject output = data.getJSONObject("output");
                    Integer outputCode = output.getInteger("code");
                    if (Objects.equals(outputCode,0)){
                        JSONObject attachment = output.getJSONArray("attachment").getJSONObject(0);
                        JSONObject content = attachment.getJSONObject("content");
                        if (Objects.nonNull(content)){
                            JSONArray jsonArray = content.getJSONArray("recall_web_result_list");
                            if (jsonArray!=null && !jsonArray.isEmpty()){
                                resultMap.put("recall_web_result_list",jsonArray);
                            }
                        }
                    }

                }
            }
        }
        return resultMap;
    }




}
