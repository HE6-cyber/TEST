package com.jd.newnethp.diag.front.center.service.rpc.medicine;

import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.query.DrugConvertToSkuQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.query.SkuToDrugQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.result.DrugSkuSimpleDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.result.SkuIdAndDrugDTO;

import java.util.List;
import java.util.Map;

/**
 * 药品SKU查询RPC接口
 * @author pengdeman
 */
public interface BPDrugSkuQueryExportRpc {

    /**
     * 查询同品sku信息
     * @param drugConvertToSkuQuery
     * @return
     */
    Map<Long, List<DrugSkuSimpleDTO>> drugConvertToSku(DrugConvertToSkuQueryDTO drugConvertToSkuQuery, String userPin);

    /**
     * 根据skuId集合查询药品信息
     * @param skuToDrugQueryDTO
     * @return
     */
    List<SkuIdAndDrugDTO> getDrugInfoBySkuIdSet(SkuToDrugQueryDTO skuToDrugQueryDTO);
}
