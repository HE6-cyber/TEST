package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Objects;

@Slf4j
@Service
public class ShanHeLlmRpcServiceImpl implements ShanHeLlmRpcService {

    @Value("${llm.shanhe.api.domain}")
    private String shanheApiDomain;

    private final static String tenantId = "JD8888";

    private final static String shanheCompletetionUrl = "/sse/chat/api/completions";

    private final static String successCode = "0000";

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.screen.impl.ShanHeLlmRpcServiceImpl.llmCompletionsCall", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ShanHeLlmCompletionsDto llmCompletionsCall(ShanHeLlmCompletionsRequest completionsRequest) {
        log.info("ShanHeLlmRpcServiceImpl.llmCompletionsCall completionsRequest:{}", JsonUtil.toJSONString(completionsRequest));
        if (Objects.isNull(completionsRequest) || StringUtil.isEmpty(completionsRequest.getAppToken()) || Objects.isNull(completionsRequest.getAppId())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isEmpty(completionsRequest.getQuery())) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (StringUtil.isEmpty(completionsRequest.getTenantId())) {
            completionsRequest.setTenantId(tenantId);
        }
        try {
            String apiUrl = this.shanheApiDomain + shanheCompletetionUrl;
            String llmResultStr = doPostWithAuth(apiUrl, JSON.toJSONString(completionsRequest), completionsRequest.getAppToken(), completionsRequest.getTimeout());

            log.info("ShanHeLlmRpcServiceImpl.llmCompletionsCall llmResultStr:{}", llmResultStr);
            if (StringUtil.isNotEmpty(llmResultStr)) {
                TypeReference<JsfResult<ShanHeLlmCompletionsDto>> typeReference = new TypeReference<JsfResult<ShanHeLlmCompletionsDto>>() {
                };
                JsfResult<ShanHeLlmCompletionsDto> jsfResult = JsonUtil.parseObject(llmResultStr, typeReference);
                if (successCode.equals(jsfResult.getCode())) {
                    return jsfResult.getData();
                } else {
                    throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
                }
            }
        } catch (Exception e) {
            log.error("ShanHeLlmRpcServiceImpl.llmCompletionsCall 调用RPC失败", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    private String doPostWithAuth(String url, String stringEntity, String appToken, Integer timeout) {
        log.info("NethpHttpClient -> simplePost start, url={},stringEntity={}", url, stringEntity);

        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        try {
            HttpPost httpPost = new HttpPost(url);
            //设置编码
            httpPost.addHeader("Content-Type", "application/json;charset=utf-8");
            httpPost.addHeader("appToken", appToken);
            StringEntity paramEntity = new StringEntity(stringEntity, "utf-8");
            paramEntity.setContentEncoding("UTF-8");
            paramEntity.setContentType("application/json");
            httpPost.setEntity(paramEntity);

            // 设置超时时间
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(timeout)
                    .setSocketTimeout(timeout)
                    .setConnectionRequestTimeout(timeout)
                    .build();
            httpPost.setConfig(requestConfig);

            response = (CloseableHttpResponse) httpClient.execute(httpPost);
            log.info("HttpClientUtil -> simplePost, response={},s={}", response.toString(), JsonUtil.toJSONString(response));

            int status = response.getStatusLine().getStatusCode();
            if (status >= 200 && status < 300) {
                HttpEntity httpEntity = response.getEntity();
                return EntityUtils.toString(httpEntity, "UTF-8");//取出应答字符串
            } else {
                throw new ClientProtocolException("Unexpected response status: " + status);
            }
        } catch (IOException e) {
            log.error("HttpClientUtil --> simplePost IO超时", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.HTTP_IO_EXCEPTION);
        } catch (Exception e) {
            log.error("HttpClientUtil --> simplePost 未知异常", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.HTTP_UNKNOWN_EXCEPTION);
        } finally {
            if (response != null) {
                try {
                    response.close();
                } catch (IOException var3) {
                    log.error("closeResponse execute error!!");
                }
            }
            // 关闭 HttpClient
            if (httpClient != null) {
                try {
                    httpClient.close();
                } catch (IOException e) {
                }
            }
        }
    }
}
