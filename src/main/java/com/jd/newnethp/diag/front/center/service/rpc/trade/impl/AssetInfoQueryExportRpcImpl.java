package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.AssetInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.asset.AssetInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.ExchangedAssetParam;
import com.jd.newnethp.trade.center.export.core.service.asset.AssetInfoQueryExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 获取兑换的虚拟资产信息
 * @author pengdeman
 */
@Slf4j
@Service
public class AssetInfoQueryExportRpcImpl implements AssetInfoQueryExportRpc {

    @Autowired
    private AssetInfoQueryExport assetInfoQueryExport;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.ASSET_INFO_QUERY_EXCHANGED_ASSERT, mState = {JProEnum.TP, JProEnum.FunctionError})
    public AssetInfoDTO queryExchangedAsset(String usageScenario, ExchangedAssetParam exchangedAssetParam) {
        if (log.isInfoEnabled()) {
            log.info("AssetInfoQueryExportRpcImpl->queryExchangedAsset->usageScenario={}, exchangedAssetParam={}", usageScenario, JsonUtil.toJSONString(exchangedAssetParam));
        }
        if (StringUtil.isBlank(usageScenario)) {
            log.error("AssetInfoQueryExportRpcImpl->queryExchangedAsset->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.ASSET_INFO_QUERY_EXCHANGED_ASSERT+"_"+usageScenario);
            Result<AssetInfoDTO> jsfResult = assetInfoQueryExport.queryExchangedAsset(ClientUtil.buildClientInfo(), exchangedAssetParam);
            if (log.isInfoEnabled()) {
                log.info("AssetInfoQueryExportRpcImpl->queryExchangedAsset->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            }
            if (Objects.nonNull(jsfResult) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), jsfResult.getCode())) {
                return jsfResult.getData();
            }
            throw BusinessException.asBusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        } catch (Exception e) {
            log.error("AssetInfoQueryExportRpcImpl->queryExchangedAsset->RPC invoke error=", e);
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
    }
}
