package com.jd.newnethp.diag.front.center.service.screenTool.component;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotAsyncTimeoutExecutorUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotLlmJsonRepairUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.JdSsrfCheckUtil;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * @ClassName AiShanHeBigModelServiceComponent
 * @Author gaoyanguo3
 * @Description 山河大模型服务组件
 * @Date 11:04 2025/7/16
 **/
@Component
@Slf4j
public class AiShanHeBigModelServiceComponent {

    private static final String ERROR_TEXT = "哎呀，不好意思，网络开小差了，请稍后再试试吧。";

    private static final String  sse_end_point ="/sse/agent/api/streaming";

    private static final String  completions_end_point ="/sse/agent/api/completions";


    @Autowired
    private ChatbotAsyncTimeoutExecutorUtils chatbotAsyncTimeoutExecutorUtils;

    @Autowired
    private ChatbotConfigPropertyUtil configPropertyUtil;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JdSsrfCheckUtil jdSsrfCheckUtil;

    /**
     * 山河流式模型调用底层
     * @param listener
     * @param streamParam
     * @return
     */
    public Map<String,Object>  llmStreamingRequest(StreamEventSourceListener listener, ShanHeAgentStreamChatModelParam streamParam) {
        log.info("AiShanHeBigModelServiceComponent.llmStreamingRequest streamParam={}",JsonUtil.toJSONString(streamParam));
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put("success",true);
        Integer streamChatHttpSocketTimeoutSecond = duccUtil.getIntegerConfig(DuccResource.SCREENTOOL_CONFIG, "stream_chat_http_socket_timeout_second", 20000);
        Long screenItemId = listener.getScreenItemInfo().getScreenItemId();
        String streamChatId = listener.getStreamChatId();
        CallerInfo callerInfoAll = UmpUtil.getInstance().start(UmpKeyConstant.SCREEN_TOOL_LLM_SSE_MONITOR);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREEN_TOOL_LLM_SSE_MONITOR + "_" + screenItemId);
        StringBuilder contentBuilder = new StringBuilder();

        // 监控开始时间
        Map<String, Object> monitorInfo = ChatBotMonitorContextHolder.getMonitorInfo();
        long startTime =System.currentTimeMillis();
        monitorInfo.put("llmStartTime",startTime);
        // json标记
        String jsonPosition = streamParam.getJsonPosition();
        String jsonFlag = streamParam.getJsonFlag();

        List<String> jsonFlagList = new ArrayList<>();
        if (StringUtil.isNotBlank(jsonFlag)){
            jsonFlagList = Arrays.asList(jsonFlag.split(","));
        }
        putDefaultUserInputVariable(streamParam);

        // 设置扩展属性
        Map<String,Object> businessData =streamParam.getBusinessData();
        if (CollUtil.isEmpty(businessData)){
            businessData =new HashMap<>();
        }
        businessData.put("screenItemId",screenItemId);
        businessData.put("streamChatId",streamChatId);
        businessData.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
        streamParam.setBusinessData(businessData);

        // 环境
        Integer envType = streamParam.getEnvType();
        if (Objects.isNull(envType)){
            envType = configPropertyUtil.getShanHeApiEnv();
            if (Objects.nonNull(envType)){
                streamParam.setEnvType(envType);
            }
        }


        boolean needHandlerJson= StringUtils.isNotBlank(jsonFlag) && StringUtils.isNotBlank(jsonPosition);

        boolean jsonExtracted = false; // 标记是否已经提取了 JSON
        StringBuilder jsonBuilder = new StringBuilder(); // 用于累积 JSON 数据

        boolean isError = false;

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            // 配置请求超时时间
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(5000).setSocketTimeout(streamChatHttpSocketTimeoutSecond * 1000).setConnectionRequestTimeout(8000).build();

            String apiHttpUrl = streamParam.getApiHttpUrl();
            if (StringUtils.isBlank(apiHttpUrl)) {
                apiHttpUrl = configPropertyUtil.getShanHeApiDomain();
            }
            String shanHeSseUrl = apiHttpUrl+sse_end_point;
            if (!jdSsrfCheckUtil.jdSsrfCheck(shanHeSseUrl)){
                log.error("AiShanHeBigModelServiceComponent.llmStreamingRequest.run 山河sse地址不合法，请检查");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            log.info("AiShanHeBigModelServiceComponent.llmStreamingRequest streamParam={}", JsonUtil.toJSONString(streamParam));
            // 创建请求
            HttpPost request = new HttpPost(shanHeSseUrl);
            request.setConfig(requestConfig);
            request.setHeader("X-Request-ID", streamChatId);
            request.setHeader("Content-type", "application/json;charset=utf-8");
            request.setHeader("accept", "text/event-stream");
            request.setHeader("appToken",streamParam.getAppToken());

            StringEntity entity = new StringEntity(JSON.toJSONString(streamParam), StandardCharsets.UTF_8);
            entity.setContentEncoding("UTF-8");
            entity.setContentType("application/json");
            request.setEntity(entity);
            // 发送请求并处理响应
            boolean firstFlag = true;
            boolean haveEmitOutPut = false;

            // 首token
            CallerInfo callerInfoFirstChar = UmpUtil.getInstance().start(UmpKeyConstant.SCREEN_TOOL_LLM_SSE_FIRST_CHAR + "_" + screenItemId);
            try (CloseableHttpResponse response = client.execute(request);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent()))) {
                String line;
                outLabel:
                while ((line = reader.readLine()) != null) {
                    // 解析每个 chunk 的内容
                    if (StringUtils.isEmpty(line)) {
                        continue;
                    }
                    log.info("AiShanHeBigModelServiceComponent.llmStreamingRequest.run | line:{}", line);
                    if (line.startsWith("data: ")) {
                        line = line.substring(6);
                    }
                    if (Objects.equals(line, "[DONE]")) {
                        log.info("AiShanHeBigModelServiceComponent.llmStreamingRequest.run | 流式返回结束");
                        break;
                    }
                    ShanHeChatModelStreamingResponse streamingResponse = JsonUtil.parseObject(line, ShanHeChatModelStreamingResponse.class);
                    String code = streamingResponse.getCode();
                    if (!"0000".equals(code)) {
                        // 处理错误
                        log.error("AiShanHeBigModelServiceComponent.llmStreamingRequest error with code: {}", code);
                        processStreamErrorCodeText(contentBuilder,code,listener);
                        resultMap.put("success",false);
                        isError =true;
                        break;
                    } else {
                        List<ShanHeChatModelStreamingResponse.Choice> choices = streamingResponse.getChoices();
                        if (CollectionUtil.isEmpty(choices)) {
                            continue;
                        }
                        for (ShanHeChatModelStreamingResponse.Choice choice : choices) {
                            ShanHeChatModelStreamingResponse.Delta delta = choice.getDelta();
                            if (Objects.isNull(delta)) {
                                continue;
                            }
                            String content = delta.getContent();
                            if (firstFlag && StringUtil.isNotBlank(content)) {
                                monitorInfo.put("llmFirstTokenTime",System.currentTimeMillis());
                                monitorInfo.put("llmFirstTokenCostTime",System.currentTimeMillis()-startTime);
                                firstFlag =false;
                                UmpUtil.getInstance().end(callerInfoFirstChar);
                            }
                            if (StringUtils.isNotEmpty(content)) {
                                if (!needHandlerJson){
                                    // 实时输出非 JSON 内容
                                    if (!haveEmitOutPut){
                                        haveEmitOutPut =true;
                                        listener.enableWaitAttachmentResponse();
                                    }
                                    listener.onLLmTextEvent(content);
                                    contentBuilder.append(content);
                                } else if ("start".equals(jsonPosition) && !jsonExtracted) {
                                    jsonBuilder.append(content);
                                    String matchedFlag = getMatchedFlag(jsonBuilder.toString(), jsonFlagList);
                                    if (matchedFlag != null) {
                                        // 提取完整 JSON
                                        String completeJson = extractCompleteJson(jsonBuilder.toString(), matchedFlag);
                                        resultMap.put("jsonResponse", completeJson);
                                        jsonExtracted = true;
                                        jsonBuilder.setLength(0);
                                    }
                                }else if ("end".equals(jsonPosition) ) {
                                    String matchedFlag = getMatchedFlag(content, jsonFlagList);
                                    if (!jsonExtracted && matchedFlag != null) {
                                        int flagIndex = content.indexOf(matchedFlag) + matchedFlag.length();
                                        jsonBuilder.append(content.substring(flagIndex));
                                        jsonExtracted = true; // 标记开始提取 JSON
                                    } else if (jsonExtracted) {
                                        // 继续累积 JSON 内容
                                        jsonBuilder.append(content);
                                    } else {

                                        if (!haveEmitOutPut){
                                            haveEmitOutPut =true;
                                            listener.enableWaitAttachmentResponse();
                                        }
                                        listener.onLLmTextEvent(content);
                                        contentBuilder.append(content);
                                    }
                                } else if (jsonExtracted && "start".equals(jsonPosition)) {
                                    // 输出 JSON 后面的内容
                                    if (!haveEmitOutPut){
                                        haveEmitOutPut =true;
                                        listener.enableWaitAttachmentResponse();
                                    }
                                    listener.onLLmTextEvent(content);
                                    contentBuilder.append(content);
                                }
                            }
                        }
                    }
                }
                log.info("AiShanHeBigModelServiceComponent.run.llmResponseEnd contentBuilder={}", contentBuilder.toString());
            }
            if (StringUtil.isBlank(contentBuilder)) {
                log.info("AiShanHeBigModelServiceComponent.run.llmResponseEnd llmText为空");
                resultMap.put("success",false);
            }
            String jsonObject = (String) resultMap.get("jsonResponse");
            if (StringUtil.isBlank(jsonObject)) {
                jsonObject = jsonBuilder.toString();
            }
            if (StringUtil.isNotBlank(jsonObject)){
                resultMap.put("jsonResponse",ChatbotLlmJsonRepairUtils.repairJson(jsonObject));
            }
            resultMap.put("textResponse",contentBuilder.toString());
        } catch (Throwable ex) {
            resultMap.put("success",false);
            log.error("AiShanHeBigModelServiceComponent.run.run ex", ex);
            String s = contentBuilder.toString();
            if (Objects.nonNull(ex.getMessage())){
                monitorInfo.put("llmErrMsg",ex.getMessage());
            }
            if (StringUtil.isBlank(s)) {
                monitorInfo.put("llmErrMsg","算法没有返回流式文案");
            }
            isError =true;
            listener.onLLmTextEvent("", true);
        }finally {
            if (isError){
                UmpUtil.getInstance().error(callerInfo);
                UmpUtil.getInstance().error(callerInfoAll);
            }
            monitorInfo.put("llmError",isError);
            log.info("AiShanHeBigModelServiceComponent.run.run end");
            monitorInfo.put("llmEndTime",System.currentTimeMillis());
            monitorInfo.put("llmTotalTime",System.currentTimeMillis()-startTime);
            UmpUtil.getInstance().end(callerInfo);
            UmpUtil.getInstance().end(callerInfoAll);
        }
        log.info("AiShanHeBigModelServiceComponent.run response={}", JsonUtil.toJSONString(resultMap));
        return resultMap;
    }



    public Map<String,Object> multiBufferLlmStreamingRequest(StreamEventSourceListener listener, ShanHeAgentStreamChatModelParam streamParam,int index) {
        log.info("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest streamParam={}",JsonUtil.toJSONString(streamParam));
        Map<String,Object> resultMap = new HashMap<>();
        resultMap.put("success",true);
        Integer streamChatHttpSocketTimeoutSecond = duccUtil.getIntegerConfig(DuccResource.SCREENTOOL_CONFIG, "stream_chat_http_socket_timeout_second", 20000);
        Long screenItemId = listener.getScreenItemInfo().getScreenItemId();
        String streamChatId = listener.getStreamChatId();
        CallerInfo callerInfoAll = UmpUtil.getInstance().start(UmpKeyConstant.SCREEN_TOOL_LLM_SSE_MONITOR );
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREEN_TOOL_LLM_SSE_MONITOR + "_" + screenItemId);
        StringBuilder contentBuilder = new StringBuilder();
        // 监控开始时间
        Map<String, Object> monitorInfo = ChatBotMonitorContextHolder.getMonitorInfo();
        long startTime =System.currentTimeMillis();
        monitorInfo.put("llmStartTime",startTime);
        // json标记
        String jsonPosition = streamParam.getJsonPosition();
        String jsonFlag = streamParam.getJsonFlag();

        List<String> jsonFlagList = new ArrayList<>();
        if (StringUtil.isNotBlank(jsonFlag)){
            jsonFlagList = Arrays.asList(jsonFlag.split(","));
        }
        putDefaultUserInputVariable(streamParam);
        // 设置扩展属性
        Map<String,Object> businessData =streamParam.getBusinessData();
        if (CollUtil.isEmpty(businessData)){
            businessData =new HashMap<>();
        }
        businessData.put("screenItemId",screenItemId);
        businessData.put("streamChatId",streamChatId);
        businessData.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
        streamParam.setBusinessData(businessData);
        // 环境
        Integer envType = streamParam.getEnvType();
        if (Objects.isNull(envType)){
            envType = configPropertyUtil.getShanHeApiEnv();
            if (Objects.nonNull(envType)){
                streamParam.setEnvType(envType);
            }
        }


        boolean needHandlerJson= StringUtils.isNotBlank(jsonFlag) && StringUtils.isNotBlank(jsonPosition);

        boolean jsonExtracted = false; // 标记是否已经提取了 JSON
        StringBuilder jsonBuilder = new StringBuilder(); // 用于累积 JSON 数据
        boolean isError =false;

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            // 配置请求超时时间
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(5000).setSocketTimeout(streamChatHttpSocketTimeoutSecond * 1000).setConnectionRequestTimeout(8000).build();

            String apiHttpUrl = streamParam.getApiHttpUrl();
            if (StringUtils.isBlank(apiHttpUrl)) {
                apiHttpUrl = configPropertyUtil.getShanHeApiDomain();
            }
            String shanHeSseUrl = apiHttpUrl+sse_end_point;
            if (!jdSsrfCheckUtil.jdSsrfCheck(shanHeSseUrl)){
                log.error("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest.run 山河sse地址不合法，请检查");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            log.info("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest streamParam={}", JsonUtil.toJSONString(streamParam));
            // 创建请求
            HttpPost request = new HttpPost(shanHeSseUrl);
            request.setConfig(requestConfig);
            request.setHeader("X-Request-ID", streamChatId);
            request.setHeader("Content-type", "application/json;charset=utf-8");
            request.setHeader("accept", "text/event-stream");
            request.setHeader("appToken",streamParam.getAppToken());

            StringEntity entity = new StringEntity(JSON.toJSONString(streamParam), StandardCharsets.UTF_8);
            entity.setContentEncoding("UTF-8");
            entity.setContentType("application/json");
            request.setEntity(entity);
            // 发送请求并处理响应
            boolean firstFlag = true;
            boolean haveEmitOutPut = false;

            // 首token
            CallerInfo callerInfoFirstChar = UmpUtil.getInstance().start(UmpKeyConstant.SCREEN_TOOL_LLM_SSE_FIRST_CHAR + "_" + screenItemId);
            try (CloseableHttpResponse response = client.execute(request);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent()))) {
                String line;
                outLabel:
                while ((line = reader.readLine()) != null) {
                    // 解析每个 chunk 的内容
                    if (StringUtils.isEmpty(line)) {
                        continue;
                    }
                    log.info("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest.run | line:{}", line);
                    if (line.startsWith("data: ")) {
                        line = line.substring(6);
                    }
                    if (Objects.equals(line, "[DONE]")) {
                        log.info("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest.run | 流式返回结束");
                        break;
                    }
                    ShanHeChatModelStreamingResponse streamingResponse = JsonUtil.parseObject(line, ShanHeChatModelStreamingResponse.class);
                    String code = streamingResponse.getCode();
                    if (!"0000".equals(code)) {
                        // 处理错误
                        log.error("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest error with code: {}", code);
                        processStreamErrorCodeText(contentBuilder,code,listener);
                        resultMap.put("success",false);
                        isError =true;
                        break;
                    } else {
                        List<ShanHeChatModelStreamingResponse.Choice> choices = streamingResponse.getChoices();
                        if (CollectionUtil.isEmpty(choices)) {
                            continue;
                        }
                        for (ShanHeChatModelStreamingResponse.Choice choice : choices) {
                            ShanHeChatModelStreamingResponse.Delta delta = choice.getDelta();
                            if (Objects.isNull(delta)) {
                                continue;
                            }
                            String content = delta.getContent();
                            if (firstFlag && StringUtil.isNotBlank(content)) {
                                monitorInfo.put("llmFirstTokenTime",System.currentTimeMillis());
                                monitorInfo.put("llmFirstTokenCostTime",System.currentTimeMillis()-startTime);
                                firstFlag =false;
                                UmpUtil.getInstance().end(callerInfoFirstChar);
                            }
                            if (StringUtils.isNotEmpty(content)) {
                                if (!needHandlerJson){
                                    // 实时输出非 JSON 内容
                                    if (!haveEmitOutPut){
                                        haveEmitOutPut =true;
                                        listener.enableWaitAttachmentResponse();
                                    }
                                    listener.onIndexLLmTextEvent(index,content);
                                    contentBuilder.append(content);
                                } else if ("start".equals(jsonPosition) && !jsonExtracted) {
                                    jsonBuilder.append(content);
                                    String matchedFlag = getMatchedFlag(jsonBuilder.toString(), jsonFlagList);
                                    if (matchedFlag != null) {
                                        // 提取完整 JSON
                                        String completeJson = extractCompleteJson(jsonBuilder.toString(), matchedFlag);
                                        resultMap.put("jsonResponse", completeJson);
                                        jsonExtracted = true;
                                        jsonBuilder.setLength(0);
                                    }
                                }else if ("end".equals(jsonPosition) ) {
                                    String matchedFlag = getMatchedFlag(content, jsonFlagList);
                                    if (!jsonExtracted && matchedFlag != null) {
                                        int flagIndex = content.indexOf(matchedFlag) + matchedFlag.length();
                                        jsonBuilder.append(content.substring(flagIndex));
                                        jsonExtracted = true; // 标记开始提取 JSON
                                    } else if (jsonExtracted) {
                                        // 继续累积 JSON 内容
                                        jsonBuilder.append(content);
                                    } else {
                                        if (!haveEmitOutPut){
                                            haveEmitOutPut =true;
                                            listener.enableWaitAttachmentResponse();
                                        }
                                        listener.onIndexLLmTextEvent(index,content);
                                        contentBuilder.append(content);
                                    }
                                } else if (jsonExtracted && "start".equals(jsonPosition)) {
                                    // 输出 JSON 后面的内容
                                    if (!haveEmitOutPut){
                                        haveEmitOutPut =true;
                                        listener.enableWaitAttachmentResponse();
                                    }
                                    listener.onIndexLLmTextEvent(index,content);
                                    contentBuilder.append(content);
                                }
                            }
                        }
                    }
                }
                log.info("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest.run.llmResponseEnd contentBuilder={}", contentBuilder.toString());
            }
            if (StringUtil.isBlank(contentBuilder)) {
                log.info("AiShanHeBigModelServiceComponent.run.multiBufferLlmStreamingRequest.llmResponseEnd llmText为空");
                resultMap.put("success",false);
            }
            String jsonObject = (String) resultMap.get("jsonResponse");
            if (StringUtil.isBlank(jsonObject)) {
                jsonObject = jsonBuilder.toString();
            }
            if (StringUtil.isNotBlank(jsonObject)){
                resultMap.put("jsonResponse", ChatbotLlmJsonRepairUtils.repairJson(jsonObject));
            }
            resultMap.put("textResponse",contentBuilder.toString());
        } catch (Throwable ex) {
            resultMap.put("success",false);
            log.error("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest.run.run ex", ex);
            String s = contentBuilder.toString();
            if (Objects.nonNull(ex.getMessage())){
                monitorInfo.put("llmErrMsg",ex.getMessage());
            }
            if (StringUtil.isBlank(s)) {
                monitorInfo.put("llmErrMsg","算法没有返回流式文案");
            }
            isError =true;
            listener.onLLmTextEvent("", true);
        }finally {
            if (isError){
                UmpUtil.getInstance().error(callerInfo);
                UmpUtil.getInstance().error(callerInfoAll);
            }
            monitorInfo.put("llmError",isError);
            log.info("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest.run.run end");
            monitorInfo.put("llmEndTime",System.currentTimeMillis());
            monitorInfo.put("llmTotalTime",System.currentTimeMillis()-startTime);
            UmpUtil.getInstance().end(callerInfo);
            UmpUtil.getInstance().end(callerInfoAll);
        }
        log.info("AiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest.run response={}", JsonUtil.toJSONString(resultMap));
        return resultMap;
    }


    /**
     *
     * @param listener
     * @param streamParam
     * @return
     */
    public Map<String,Object>  llmCompletionsRequest(StreamEventSourceListener listener, ShanHeAgentStreamChatModelParam streamParam){
        log.info("AiShanHeBigModelServiceComponent.llmCompletionsRequest streamParam={}",JsonUtil.toJSONString(streamParam));
        Map<String,Object> resultMap = new HashMap<>();
        Long screenItemId = listener.getScreenItemInfo().getScreenItemId();
        resultMap.put("success",true);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREEN_TOOL_LLM_COMPLETIONS_MONITOR + "_" + screenItemId);
        try {
            String apiHttpUrl = streamParam.getApiHttpUrl();
            if (StringUtils.isBlank(apiHttpUrl)) {
                apiHttpUrl = configPropertyUtil.getShanHeApiDomain();
            }
            String shanHeSseUrl = apiHttpUrl+completions_end_point;
            if (!jdSsrfCheckUtil.jdSsrfCheck(shanHeSseUrl)){
                log.error("AiShanHeBigModelServiceComponent.llmCompletionsRequest.run 山河sse地址不合法，请检查");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            putDefaultUserInputVariable(streamParam);
            // 设置扩展属性
            Map<String,Object> businessData =streamParam.getBusinessData();
            if (CollUtil.isEmpty(businessData)){
                businessData =new HashMap<>();
            }
            businessData.put("screenItemId",screenItemId);
            businessData.put("streamChatId",listener.getStreamChatId());
            businessData.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
            streamParam.setBusinessData(businessData);
            Integer timeout = streamParam.getTimeout()==null?3000:streamParam.getTimeout();
            Map<String,String> requestHeader = new HashMap<>();
            requestHeader.put("X-Request-ID", listener.getStreamChatId());
            requestHeader.put("Content-type", "application/json;charset=utf-8");
            requestHeader.put("appToken",streamParam.getAppToken());
            String shanHeCompletionsData = getShanHeCompletionsData(shanHeSseUrl, streamParam, timeout,requestHeader);
            if (StringUtil.isNotBlank(shanHeCompletionsData)){
                resultMap.put("success",true);
            }else {
                resultMap.put("success",false);
            }
            resultMap.put("llmContent",shanHeCompletionsData);
        }catch (Throwable ex){
            log.error("AiShanHeBigModelServiceComponent.llmCompletionsRequest ex ",ex);
            resultMap.put("success",false);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            log.info("AiShanHeBigModelServiceComponent.llmCompletionsRequest end ");
            UmpUtil.getInstance().end(callerInfo);
        }
        log.info("AiShanHeBigModelServiceComponent.llmCompletionsRequest resultMap={}",JsonUtil.toJSONString(resultMap));
        return resultMap;
    }

    private void putDefaultUserInputVariable(ShanHeAgentStreamChatModelParam streamParam) {
        Map<String, Object> userInputs = streamParam.getUserInputs();
        if (MapUtil.isEmpty(userInputs)){
            userInputs =new HashMap<>();
        }
        if (!userInputs.containsKey("date_time")){
            userInputs.put("date_time", DateUtil.formatDate(new Date(),"yyyy-MM-dd HH:mm:ss"));
        }
        streamParam.setUserInputs(userInputs);
    }

    /**
     * 调用山河模型，模型返回json文本，解析后返回
     * @param listener
     * @param streamParam
     * @return
     */
    public Map llmCompletionsRequestParseJson(StreamEventSourceListener listener, ShanHeAgentStreamChatModelParam streamParam){
        Map<String, Object> mapResult = llmCompletionsRequest(listener, streamParam);
        if(!mapResult.isEmpty() && Objects.equals(true,mapResult.get("success"))){
            if(mapResult.containsKey("llmContent")) {
                return JsonUtil.parseObject(mapResult.get("llmContent").toString(), Map.class);
            }
        }
        return null;
    }

    public CompletableFuture<String> llmCompletionsRequestFuture(StreamEventSourceListener listener, ShanHeAgentStreamChatModelParam streamParam){
        log.info("AiShanHeBigModelServiceComponent.llmCompletionsRequestFuture streamParam={}",JsonUtil.toJSONString(streamParam));
        Map<String,Object> resultMap = new HashMap<>();
        Long screenItemId = listener.getScreenItemInfo().getScreenItemId();
        resultMap.put("success",true);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREEN_TOOL_LLM_COMPLETIONS_MONITOR + "_" + screenItemId);
        try {
            String apiHttpUrl = streamParam.getApiHttpUrl();
            if (StringUtils.isBlank(apiHttpUrl)) {
                apiHttpUrl = configPropertyUtil.getShanHeApiDomain();
            }
            String shanHeSseUrl = apiHttpUrl+completions_end_point;
            if (!jdSsrfCheckUtil.jdSsrfCheck(shanHeSseUrl)){
                log.error("AiShanHeBigModelServiceComponent.llmCompletionsRequestFuture.run 山河sse地址不合法，请检查");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            // 设置扩展属性
            Map<String,Object> businessData =streamParam.getBusinessData();
            if (CollUtil.isEmpty(businessData)){
                businessData =new HashMap<>();
            }
            businessData.put("screenItemId",screenItemId);
            businessData.put("streamChatId",listener.getStreamChatId());
            businessData.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
            streamParam.setBusinessData(businessData);
            Map<String,String> requestHeader = new HashMap<>();
            requestHeader.put("X-Request-ID", listener.getStreamChatId());
            requestHeader.put("Content-type", "application/json;charset=utf-8");
            requestHeader.put("appToken",streamParam.getAppToken());
            return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeoutFuture(()-> getShanHeLlmCompletionsByHttpRequest(shanHeSseUrl, streamParam,requestHeader));
        }catch (Throwable ex){
            log.error("AiShanHeBigModelServiceComponent.llmCompletionsRequestFuture ex ",ex);
            resultMap.put("success",false);
            UmpUtil.getInstance().error(callerInfo);
            return null;
        }finally {
            log.info("AiShanHeBigModelServiceComponent.llmCompletionsRequestFuture end ");
            UmpUtil.getInstance().end(callerInfo);
        }
    }
    private String getShanHeCompletionsData(String gatewayUrl, ShanHeAgentStreamChatModelParam streamParam,Integer timeout,Map<String,String> headers) throws ExecutionException, InterruptedException, TimeoutException {
        return chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeout(()-> getShanHeLlmCompletionsByHttpRequest(gatewayUrl, streamParam,headers),timeout, TimeUnit.MILLISECONDS);
    }

    public String getShanHeLlmCompletionsByRouter(ShanHeAgentStreamChatModelParam streamParam) {
        log.info("RobotChatbotBaseShanHeLLmCompletionsComponentVega.getShanHeLlmCompletionsByRouter streamParam={}", JsonUtil.toJSONString(streamParam));
        Map<String, String> requestHeader = new HashMap<>();
        requestHeader.put("X-Request-ID", UUID.randomUUID().toString());
        requestHeader.put("Content-type", "application/json;charset=utf-8");
        requestHeader.put("appToken", streamParam.getAppToken());
        String httpUrl = configPropertyUtil.getShanHeApiDomain() + completions_end_point;
        streamParam.setEnvType(configPropertyUtil.getShanHeApiEnv());
        HttpResponse execute = HttpRequest.post(httpUrl).headerMap(requestHeader, true).body(JsonUtil.toJSONString(streamParam)).execute();
        if (Objects.nonNull(execute)) {
            String body = execute.body();
            log.info("RobotChatbotBaseShanHeLLmCompletionsComponentVega.getShanHeLlmCompletionsByRouter body={}", body);
            if (StringUtil.isNotBlank(body)) {
                JSONObject jsonObject = JsonUtil.parseObject(body);
                String code = jsonObject.getString("code");
                if (Objects.equals(code, "0000")) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    if (data != null) {
                        JSONArray choices = data.getJSONArray("choices");
                        if (choices != null && !choices.isEmpty()) {
                            JSONObject firstChoice = choices.getJSONObject(0);
                            JSONObject message = firstChoice.getJSONObject("message");
                            if (message != null) {
                                return message.getString("content");
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
    private String  getShanHeLlmCompletionsByHttpRequest(String httpUrl,ShanHeAgentStreamChatModelParam streamParam,Map<String,String> headers) {

        if (!jdSsrfCheckUtil.jdSsrfCheck(httpUrl)){
            log.error("RobotChatbotBaseShanHeLLmCompletionsComponentVega.getShanHeLlmCompletionsByHttpRequest 地址不合法，请检查");
            return null;
        }
        HttpResponse execute = HttpRequest.post(httpUrl).headerMap(headers,true).body(JsonUtil.toJSONString(streamParam)).execute();
        if (Objects.nonNull(execute)){
            String body = execute.body();
            log.info("RobotChatbotBaseShanHeLLmCompletionsComponentVega.getShanHeLlmCompletionsByHttpRequest body={}",body);
            if (StringUtil.isNotBlank(body)){
                JSONObject jsonObject = JsonUtil.parseObject(body);
                String code = jsonObject.getString("code");
                if (Objects.equals(code, "0000")) {
                    JSONObject data = jsonObject.getJSONObject("data");
                    if (data != null) {
                        JSONArray choices = data.getJSONArray("choices");
                        if (choices != null && !choices.isEmpty()) {
                            JSONObject firstChoice = choices.getJSONObject(0);
                            JSONObject message = firstChoice.getJSONObject("message");
                            if (message != null) {
                                return message.getString("content");
                            }
                        }
                    }
                }
            }
        }
        return null;
    }



    /**
     * 从content中提取以flag开头的完整JSON内容
     */
    private String extractCompleteJson(String content, String flag) {
        int flagIndex = content.indexOf(flag);
        if (flagIndex < 0) return "";
        return content.substring(flagIndex + flag.length()).trim();
    }


    /**
     * 获取content中第一个匹配的flag
     */
    private String getMatchedFlag(String content, List<String> flagList) {
        for (String flag : flagList) {
            if (content.contains(flag)) {
                return flag;
            }
        }
        return null;
    }


    private void processStreamErrorCodeText(StringBuilder contentBuilder,String code,StreamEventSourceListener listener) {
        String llmRiskText = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robotLlmRiskTextConfig", "{}");
        if (StringUtil.isBlank(llmRiskText)) {
            return;
        }
        final JSONObject jsonObject = JSON.parseObject(llmRiskText);

        String text = jsonObject.getString(code);
        if (StringUtil.isNotBlank(text)) {
            contentBuilder.append(text);
        } else {
            text = jsonObject.getString("default");
        }
        listener.onLLmTextEvent(text,true);
    }



}
