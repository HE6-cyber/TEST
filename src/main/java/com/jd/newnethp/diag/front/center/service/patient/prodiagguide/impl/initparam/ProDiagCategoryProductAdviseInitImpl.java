package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.cps.ProductAdviseService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * sku合作
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagCategoryProductAdviseInit")
public class ProDiagCategoryProductAdviseInitImpl implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private ProductAdviseService productAdviseService;

    /**
     * 灰度
     */
    @Autowired
    private GrayscaleService grayscaleService;
    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        SkuInfoVO skuInfoVO = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_SKU_INFO,SkuInfoVO.class);
        if(skuInfoVO == null){
            return;
        }
        ProductAdviseDTO productAdviseDTO = productAdviseService.queryProductAdviseInfoByCategoryId(Long.valueOf(skuInfoVO.getCid()),"JD8888");
        if(productAdviseDTO == null){
            return;
        }
        boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.NO_GRUG_ADVISE_SWITCH,proDiagGuideContext.getUserPin(),true);
        if(flag){
            productAdviseDTO.setMaterialName("");
            productAdviseDTO.setCooperationOrgName("");
        }
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_CATEGORY_PRODUCT_ADVISE,productAdviseDTO);
    }
}
