package com.jd.newnethp.diag.front.center.service.rpc.algorithm.imple;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmExportRpc;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class AlgorithmExportRpcImpl implements AlgorithmExportRpc {


    /**
     * 算法网关接口地址
     */
    @Value("${jdh.algorithm.infer.http.url}")
    private String httpRequestUrl;
    /**
     * 算法网关接口秘钥
     */
    @Value("${jdh.algorithm.infer.http.token}")
    private String httpRequestToken;



    @Override
    public Map<String,Object> authSearch(String sceneCode, Map<String, Object> body) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.rpc.algorithmExport.authSearch.sceneCode." + sceneCode);
        if (log.isInfoEnabled()) {
            log.info("AlgorithmExportRpcImpl->authSearch->sceneCode={}, paramMap={}", sceneCode, JsonUtil.toJSONString(body));
        }
        try {
            Map<String,Object>  paramMap =new HashMap<>();
            paramMap.put("scene",sceneCode);
            paramMap.put("body",body);
            HttpResponse execute = HttpRequest.post(httpRequestUrl).header("Authorization", httpRequestToken).body(JsonUtil.toJSONString(paramMap)).execute();
            int status = execute.getStatus();
            if (Objects.equals(status, HttpStatus.HTTP_OK)){
                String result = execute.body();
                log.info("AlgorithmExportRpcImpl->authSearch  httpStatus={},result={}",status,result);
                if (StringUtil.isNotBlank(result)){
                    Map<String,Object> map = JsonUtil.parseObject(result,Map.class);
                    Object code = map.getOrDefault("code", -1);
                    if (Objects.equals(code,0)){
                        Map<String,Object> data = (Map<String, Object>) map.getOrDefault("data", new HashMap<>());
                        return data;
                    }
                }
            }
        } catch (Exception e) {
            log.error("AlgorithmExportRpcImpl->authSearch->error", e);
            if (Objects.nonNull(callerInfo)) {
                UmpUtil.getInstance().error(callerInfo);
            }
        } finally {
            if (Objects.nonNull(callerInfo)) {
                UmpUtil.getInstance().end(callerInfo);
            }
        }
        return new HashMap<>();
    }
}
