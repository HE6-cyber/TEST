package com.jd.newnethp.diag.front.center.service.rpc.product.impl;

import com.jd.gms.crs.enums.MapIdType;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.product.MapRpcWrapperRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.inter.wrapper.export.product.MapRpcWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
public class MapRpcWrapperRpcImpl implements MapRpcWrapperRpc {
    @Autowired
    private MapRpcWrapper mapRpcWrapper;
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.product.impl.MapRpcWrapperRpcImpl.querySkuIdOnShelvesFromColorSize", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, List<String>> querySkuIdOnShelvesFromColorSize(NhpClientInfo clientInfo, Set<String> skuIds, MapIdType mapIdType) {
        try {
            log.info("MapRpcWrapperRpcImpl.querySkuIdOnShelvesFromColorSize skuIds:{},mapIdType:{}", JsonUtil.toJSONString(skuIds),JsonUtil.toJSONString(mapIdType));
            Result<Map<String, List<String>>> mapResult = mapRpcWrapper.querySkuIdOnShelvesFromColorSize(RxClientUtil.getNhpClientInfo(), skuIds, mapIdType);
            log.info("MapRpcWrapperRpcImpl.querySkuIdOnShelvesFromColorSize mapResult:{}", JsonUtil.toJSONString(mapResult));
            if (mapResult.getCode().equals(BusinessErrorCode.SUCCESS.getCode())){
                return mapResult.getData();
            }
        } catch (Exception e) {
            log.error("MapRpcWrapperRpcImpl.querySkuIdOnShelvesFromColorSize exception:", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
}
