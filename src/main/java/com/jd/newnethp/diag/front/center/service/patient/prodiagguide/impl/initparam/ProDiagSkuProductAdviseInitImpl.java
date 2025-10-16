package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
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
@Component("proDiagSkuProductAdviseInit")
public class ProDiagSkuProductAdviseInitImpl implements ProDiagInitParam {

    @Autowired
    private ProductAdviseService productAdviseService;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        String drugSkuIdStr = proDiagGuideContext.getParamMap().get("drugskuId")+"";
        ProductAdviseDTO productAdviseDTO = productAdviseService.queryProductAdviseInfoBySkuId(Long.valueOf(drugSkuIdStr),"JD8888");
        if(productAdviseDTO == null){
            return;
        }
        productAdviseDTO.setMaterialName("");
        productAdviseDTO.setCooperationOrgName("");
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_SKU_PRODUCT_ADVISE,productAdviseDTO);
    }
}
