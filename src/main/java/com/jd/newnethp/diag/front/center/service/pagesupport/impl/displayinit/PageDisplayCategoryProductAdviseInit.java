package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.AdviceConfigUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.cps.ProductAdviseService;
import com.jd.newnethp.diag.front.center.service.patient.rights.MyRightsService;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsInfoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 根据类目查询是否有配置
 * @author zhangkai317
 */
@Component("pageDisplayCategoryProductAdviseInit")
public class PageDisplayCategoryProductAdviseInit implements PageDisplayInitData {
    @Autowired
    private ProductAdviseService productAdviseService;
    @Resource
    private MyRightsService myRightsService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        if(!AdviceConfigUtil.checkConfig(pageDisplayContext)){
            return;
        }
        SkuInfoVO skuInfoVO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SKU_INFO,SkuInfoVO.class);
        if(skuInfoVO == null){
            return;
        }

        ProductAdviseDTO productAdviseDTO = productAdviseService.queryProductAdviseInfoByCategoryId(Long.valueOf(skuInfoVO.getCid()),"JD8888");
        if(Objects.isNull(productAdviseDTO)){
            return;
        }
        productAdviseDTO.setMaterialName("");
        productAdviseDTO.setCooperationOrgName("");

        String category =pageDisplayContext.find("category", String.class);
        // 免费的,非母婴的查询
        if(FrontConstant.PRODUCT_ADVISE_NOT_NEED_PAY.equals(productAdviseDTO.getNeedUserPay()) && !"motherBaby".equals(category)) {
            // 通过固定类目标记查询权益信息
            RightsInfoDTO param = new RightsInfoDTO();
            param.setThirdBusinessId(FrontConstant.BUSINESS_HEALTH_PRODUCTS);
            param.setBusinessName("category");
            RightsInfoDTO rightsInfo = myRightsService.getRightsInfoBySku(param);
            if (Objects.nonNull(rightsInfo) && Objects.nonNull(rightsInfo.getOccupyCode()) && rightsInfo.getOccupyCode() > 0) {
                OccupyDTO occupyDTO = new OccupyDTO();
                occupyDTO.setUserPin(pageDisplayContext.getUserPin());
                occupyDTO.setOccupyCode(rightsInfo.getOccupyCode());
                Boolean haveRight = myRightsService.haveRights(occupyDTO);
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_HAVE_RIGHT_BY_CID, haveRight);
            }
        }
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_CATEGORY_PRODUCT_ADVISE,productAdviseDTO);

    }
}
