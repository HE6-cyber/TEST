package com.jd.newnethp.diag.front.center.service.rpc.medicine;

import com.jd.medicine.b2c.commoncenter.export.domain.AreaStockStateParamVo;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.medicine.product.export.param.DpgDetailInfoQueryParam;

import java.util.List;
import java.util.Map;

public interface SkuStockServiceRpc {


    Map<String, Map<String, String>> queryAreaStockState(AreaStockStateParamVo areaStockStateParam);

    /**
     * 查询搭配购药品名
     *
     * @param dpgDetailInfoQueryParam
     * @return
     */
    List<DpgInfoDetailDTO> queryDpgDetailInfo(DpgDetailInfoQueryParam dpgDetailInfoQueryParam);
}
