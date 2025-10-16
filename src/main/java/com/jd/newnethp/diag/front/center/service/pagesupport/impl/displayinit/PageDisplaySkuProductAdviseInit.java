package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.AdviceConfigUtil;
import com.jd.newnethp.diag.front.center.service.patient.cps.ProductAdviseService;
import com.jd.newnethp.diag.front.center.service.patient.rights.MyRightsService;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsInfoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 根据sku查询是否有配置
 */
@Component("pageDisplaySkuProductAdviseInit")
public class PageDisplaySkuProductAdviseInit implements PageDisplayInitData {
    @Autowired
    private ProductAdviseService productAdviseService;
    @Autowired
    private MyRightsService myRightsService;
    @Override
    public void initData(PageDisplayContext pageDisplayContext) {

        if(!AdviceConfigUtil.checkConfig(pageDisplayContext)){
            return;
        }
        Object drugskuIdObject = pageDisplayContext.getParamMap().get("drugskuId");
        if (Objects.isNull(drugskuIdObject)) {
            return;
        }
        String drugSkuIdStr = String.valueOf(drugskuIdObject);
        if(StringUtil.isBlank(drugSkuIdStr)){
            return;
        }
        ProductAdviseDTO productAdviseDTO = productAdviseService.queryProductAdviseInfoBySkuId(Long.valueOf(drugSkuIdStr),"JD8888");
        if(Objects.isNull(productAdviseDTO)){
            return;
        }
        productAdviseDTO.setMaterialName("");
        productAdviseDTO.setCooperationOrgName("");
        if(!FrontConstant.PRODUCT_ADVISE_NOT_NEED_PAY.equals(productAdviseDTO.getNeedUserPay())){
            RightsInfoDTO param = new RightsInfoDTO();
            param.setThirdBusinessId(drugSkuIdStr);
            RightsInfoDTO rightsInfoDTO = myRightsService.getRightsInfoBySku(param);
            if(rightsInfoDTO != null && rightsInfoDTO.getOccupyCode() != null && rightsInfoDTO.getOccupyCode() > 0){
                OccupyDTO occupyDTO = new OccupyDTO();
                occupyDTO.setUserPin(pageDisplayContext.getUserPin());
                occupyDTO.setOccupyCode(rightsInfoDTO.getOccupyCode());
                Boolean haveRight = myRightsService.haveRights(occupyDTO);
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_HAVEN_RIGHT_BY_SKU,haveRight);
            }
        }
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SKU_PRODUCT_ADVISE,productAdviseDTO);

    }



}
