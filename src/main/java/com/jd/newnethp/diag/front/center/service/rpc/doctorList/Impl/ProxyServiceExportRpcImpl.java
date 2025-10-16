package com.jd.newnethp.diag.front.center.service.rpc.doctorList.Impl;

import com.jd.jdh.algorithm.common.engineering.dto.AlgorithmJsfResult;
import com.jd.jdh.algorithm.engineering.system.center.proxy.dto.ProxyRequestDTO;
import com.jd.jdh.algorithm.engineering.system.center.proxy.export.ProxyServiceExport;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.ProxyServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain.AlgorithmRecommendDTO;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 推荐RPC实现
 * @author pengdeman
 */
@Slf4j
@Service
public class ProxyServiceExportRpcImpl implements ProxyServiceExportRpc {

    @Resource(name = "proxyServiceExport")
    private ProxyServiceExport proxyServiceExport;
    @Override
    public AlgorithmRecommendDTO proxy(String usageScenario, String sceneCode, ProxyRequestDTO proxyRequestDTO) {
        if (StringUtil.isBlank(usageScenario)) {
            log.error("ProxyServiceExportRpcImpl->proxy->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try{
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.PROXY_SERVICE_PROXY+"_"+usageScenario);
            log.info("ProxyServiceExportRpcImpl->proxy-> sceneCode={},param={}", sceneCode, JsonUtil.toJSONString(proxyRequestDTO));
            AlgorithmJsfResult proxy = proxyServiceExport.proxy(sceneCode, proxyRequestDTO);
            log.info("ProxyServiceExportRpcImpl->proxy-> result={}",JsonUtil.toJSONString(proxy));
            if (proxy.isSuccess()){
                AlgorithmRecommendDTO algorithmRecommendDTO = JsonUtil.parseObject(JsonUtil.toJSONString(proxy.getData()),AlgorithmRecommendDTO.class);
                if (algorithmRecommendDTO == null || CollectionUtil.isEmpty(algorithmRecommendDTO.getContent())) {
                    log.error("ProxyServiceExportRpcImpl->proxy->算法推荐接口未推出医生!!!!");
                    return null;
                }
                algorithmRecommendDTO.setTraceId(proxy.getTraceId());
                return algorithmRecommendDTO;
            }
        } catch (Throwable e) {
            log.error("ProxyServiceExportRpcImpl->proxy->rpc异常",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERYDOCTORLIST_KEY, String.format("获取预问诊推荐医生列表异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
        return null;
    }
}
