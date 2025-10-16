package com.jd.newnethp.diag.front.center.service.rpc.medicine;

import com.jd.medicine.b2c.app.domain.AddressRequestDto;
import com.jd.medicine.b2c.app.domain.nethp.SkuInfoDto;
import com.jd.medicine.b2c.app.domain.nethp.response.DrugAvailableResponse;

import java.util.List;
import java.util.Map;

/**
 * 大药房接口判断该SKU是否无法开方
 * author zhangshaodi
 *
 * @date 2022/8/24 18:14
 */
public interface NethpPrescriptDrugQueryExportRpc {

    Map<Long, DrugAvailableResponse> queryDrugsAvailability(String userPin,List<SkuInfoDto> skuList, AddressRequestDto addressRequestDto);
}
