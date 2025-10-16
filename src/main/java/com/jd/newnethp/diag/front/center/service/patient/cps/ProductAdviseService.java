package com.jd.newnethp.diag.front.center.service.patient.cps;

import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.cps.center.export.dto.advise.SkuAdviseAgencyDTO;

/**
 * 商品咨询
 * @author zhangkai317
 * @date 2020-10-12
 */
public interface ProductAdviseService {


    /**
     * 根据sku查询是否合作商品
     * @param skuId
     * @return
     */
    ProductAdviseDTO queryProductAdviseInfoBySkuId(Long skuId,String tenantType);


    /**
     * 查询是否非合作商品
     * @param categoryId
     * @return
     */
    ProductAdviseDTO queryProductAdviseInfoByCategoryId(Long categoryId,String tenantType);

}
