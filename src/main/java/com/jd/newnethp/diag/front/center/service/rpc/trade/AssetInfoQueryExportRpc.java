package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.newnethp.trade.center.export.core.dto.asset.AssetInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.ExchangedAssetParam;

/**
 * 虚拟资产信息接口
 *
 * @author pengdeman
 */
public interface AssetInfoQueryExportRpc {

    /**
     * 获取兑换的虚拟资产
     * 接口文档：https://joyspace.jd.com/pages/LKdTUPRBmdpr0sL9UC1p
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param exchangedAssetParam 入参
     * @return 虚拟资产
     */
    AssetInfoDTO queryExchangedAsset(String usageScenario, ExchangedAssetParam exchangedAssetParam);
}
