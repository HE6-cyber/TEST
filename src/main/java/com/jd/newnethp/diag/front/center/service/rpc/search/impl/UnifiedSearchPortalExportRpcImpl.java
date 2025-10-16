package com.jd.newnethp.diag.front.center.service.rpc.search.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.algorithm.engineering.search.newExport.UnifiedSearchPortalExport;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 推荐医生RPC实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class UnifiedSearchPortalExportRpcImpl implements UnifiedSearchPortalExportRpc {

    @Autowired
    private UnifiedSearchPortalExport unifiedSearchPortalExport;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.UNIFIED_SEARCH_PORTAL_SEARCH, mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, Object> search(String sceneCode, Map<String, Object> paramMap) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("newnethpfront.rpc.unifiedSearchPortalExport.search.sceneCode." + sceneCode);
        if (log.isInfoEnabled()) {
            log.info("UnifiedSearchPortalExportRpcImpl->search->sceneCode={}, paramMap={}", sceneCode, JsonUtil.toJSONString(paramMap));
        }
        try {
            Result<Object> rpcResult = unifiedSearchPortalExport.search(sceneCode, paramMap);
            if (log.isInfoEnabled()) {
                log.info("UnifiedSearchPortalExportRpcImpl->search->sceneCode={},result={}",sceneCode, JsonUtil.toJSONString(rpcResult));
            }
            if (Objects.nonNull(rpcResult) && BusinessErrorCode.SUCCESS.getCode().equals(rpcResult.getCode()) && Objects.nonNull(rpcResult.getData())) {
                return JsonUtil.parseObject(JsonUtil.toJSONString(rpcResult.getData()), Map.class);
            }
        } catch (Exception e) {
            log.error("UnifiedSearchPortalExportRpcImpl->search->error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_UNIFIED_SEARCH_PORTAL_SEARCH_ERROR, String.format("搜索推荐医生idRPC接口异常，traceId=%s, logId=%s, error=%s", MDC.get(SystemConstant.NHP_TRACE_LOGID), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            if (Objects.nonNull(callerInfo)) {
                UmpUtil.getInstance().error(callerInfo);
            }
        } finally {
            if (Objects.nonNull(callerInfo)) {
                UmpUtil.getInstance().end(callerInfo);
            }
        }
        return null;
    }
}
