package com.jd.newnethp.diag.front.center.service.rpc.content.impl;

import com.jd.jdh.algorithm.common.engineering.dto.AlgorithmJsfResult;
import com.jd.jdh.algorithm.engineering.system.center.proxy.dto.ProxyRequestDTO;
import com.jd.jdh.algorithm.engineering.system.center.proxy.export.ProxyServiceExport;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.content.ProxyServiceContentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.content.domain.AlgorithmRecommendContentResultDTO;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

@Slf4j
@Service
public class ProxyServiceContentExportRpcImpl implements ProxyServiceContentExportRpc {

    @Resource(name = "proxyServiceContentExport")
    private ProxyServiceExport proxyServiceContentExport;

    @Override
    public AlgorithmRecommendContentResultDTO contentProxy(String sceneCode, ProxyRequestDTO proxyRequestDTO){
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.RPC_CONTENT_PROXYSERVICECONTENTEXPORTRPCIMPL_CONTENTPROXY);
        try{
            log.info("ProxyServiceExportRpcImpl->contentProxy-> sceneCode={},param={}", sceneCode, JsonUtil.toJSONString(proxyRequestDTO));
            AlgorithmJsfResult<Object> proxy = proxyServiceContentExport.proxy(sceneCode, proxyRequestDTO);
            log.info("ProxyServiceExportRpcImpl->contentProxy-> result={}",JsonUtil.toJSONString(proxy));
            if (!proxy.isSuccess()){
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            if(Objects.nonNull(proxy.getData())) {
                AlgorithmRecommendContentResultDTO algorithmRecommendDTO = JsonUtil.parseObject(JsonUtil.toJSONString(proxy.getData()), AlgorithmRecommendContentResultDTO.class);
                if (Objects.nonNull(algorithmRecommendDTO)&& CollectionUtil.isNotEmpty(algorithmRecommendDTO.getRecommends())) {
                    return algorithmRecommendDTO;
                }
            }
            log.error("ProxyServiceExportRpcImpl->contentProxy->算法推荐接口未内容!!!!");
            return null;
        } catch (Throwable e) {
            log.error("ProxyServiceExportRpcImpl->contentProxy->rpc异常",e);
            UmpUtil.getInstance().error(callerInfo);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }
}
