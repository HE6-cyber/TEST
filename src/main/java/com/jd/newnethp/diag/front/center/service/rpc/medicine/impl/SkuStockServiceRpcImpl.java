package com.jd.newnethp.diag.front.center.service.rpc.medicine.impl;

import com.jd.medicine.b2c.commoncenter.export.StockExport;
import com.jd.medicine.b2c.commoncenter.export.domain.AreaStockStateParamVo;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.common.beans.Result;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.medicine.product.export.param.DpgDetailInfoQueryParam;
import com.jd.medicine.product.export.service.DpgManagementService;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.content.common.constants.AppConstants;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 查询大药房库存接口
 *
 * @author shizhanwei3
 */
@Service
public class SkuStockServiceRpcImpl implements SkuStockServiceRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private StockExport stockExport;
    @Resource
    private DpgManagementService dpgManagementService;


    @Override
    @JProfiler(jKey = "rpc.medical.SkuStockServiceRpcImpl.queryAreaStockState", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<String, Map<String, String>> queryAreaStockState(AreaStockStateParamVo areaStockStateParam) {
        return stockExport.queryAreaStockState(areaStockStateParam);
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.medicine.impl.SkuStockServiceRpcImpl.queryDpgDetailInfo")
    public List<DpgInfoDetailDTO> queryDpgDetailInfo(DpgDetailInfoQueryParam dpgDetailInfoQueryParam) {
        try {

            com.jd.medicine.product.export.base.ClientInfo clientInfo = new com.jd.medicine.product.export.base.ClientInfo(FrontConstant.APP_ID, FrontConstant.APP_NAME, "", "");
            logger.info("SkuStockServiceRpcImpl -> queryDpgDetailInfo, dpgDetailInfoQueryParam={}", JsonUtil.toJSONString(dpgDetailInfoQueryParam));
            final Result<List<DpgInfoDetailDTO>> result = dpgManagementService.queryDpgDetailInfo(clientInfo, dpgDetailInfoQueryParam);
            logger.info("SkuStockServiceRpcImpl -> queryDpgDetailInfo, result={}", JsonUtil.toJSONString(result));
            return result.getData();
        } catch (Exception e) {
            logger.info("SkuStockServiceRpcImpl -> queryDpgDetailInfo | error", e);
            return null;
        }

    }
}