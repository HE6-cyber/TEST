package com.jd.newnethp.diag.front.center.service.patient.coupon.rpc;

import com.jd.newnethp.diag.front.center.export.patient.ant.dto.SkuInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;

/**
 * @author wangmeng247
 * @date 2019/11/18 16:12:39
 */
public interface ProductInfoRpc {

    /**
     *
     * @param skuId
     * @return
     */
    SkuInfoVO getSkuInfoVO(String skuId);

    /**
     * 补全sku信息
     * @param skuInfoDTO
     * @return
     */
    SkuInfoDTO getSkuInfoDTOForAnt(SkuInfoDTO skuInfoDTO);


    /**
     * 获取自营非自营 10 自营
     * @param skuId
     * @return
     */
    Integer getGoodsType(Long skuId);
}
