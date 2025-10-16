package com.jd.newnethp.diag.front.center.service.rpc.stock.impl;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.stock.AreaStockStateExportRpc;
import com.jd.stock.base.CallerParam;
import com.jd.stock.state.export.AreaStockStateExport;
import com.jd.stock.state.export.vo.param.AreaStockStateGlobalParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 查询区域库存RPC实现
 * @author pengdeman
 */
@Slf4j
@Service
public class AreaStockStateExportRpcImpl implements AreaStockStateExportRpc {

    @Autowired
    private AreaStockStateExport areaStockStateExport;

    @Override
    @JProfiler(jKey = "rpc.areaStockStateExport.queryAreaStockStateGlobal", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, Map<String, String>> queryAreaStockStateGlobal(AreaStockStateGlobalParam areaStockStateGlobalParam) {
        try {
            CallerParam callerParam = new CallerParam();
            callerParam.setBuId(322);
            callerParam.setSystemName(FrontConstant.JDOS_APP_NAME);
            callerParam.setNationId("CN");
            callerParam.setTimezone("GMT+8");
            callerParam.setLanguage("zh");
            callerParam.setSysIp(IpUtil.getInet4AddressNoException());
            log.info("AreaStockStateExportRpcImpl->queryAreaStockStateGlobal->callerParam={}, areaStockStateGlobalParam={}", JSON.toJSONString(callerParam), JSON.toJSONString(areaStockStateGlobalParam));
            Map<String, Map<String, String>> rpcResult = areaStockStateExport.queryAreaStockStateGlobal(callerParam, areaStockStateGlobalParam);
            log.info("AreaStockStateExportRpcImpl->queryAreaStockStateGlobal->rpcResult={}", JSON.toJSONString(rpcResult));
            return rpcResult;
        } catch (Exception e) {
            log.error("AreaStockStateExportRpcImpl->queryAreaStockStateGlobal->error=", e);
            Profiler.businessAlarm("UmpCustom_areaStockStateExport.queryAreaStockStateGlobal_error", String.format("查询用户历史购药信息RPC异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

}
