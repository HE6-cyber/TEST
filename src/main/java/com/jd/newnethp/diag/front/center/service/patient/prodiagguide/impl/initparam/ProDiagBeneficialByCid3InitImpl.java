package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.patient.rights.MyRightsService;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 通过三级类目查询权益【非药场景值52】
 *
 * @author pengdeman
 */
@Slf4j
@Component("proDiagBeneficialByCid3Init")
public class ProDiagBeneficialByCid3InitImpl implements ProDiagInitParam {

    @Resource
    private MyRightsService myRightsService;


    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_HAVE_RIGHT_BY_CID3, false);
        //非药
        ProductAdviseDTO productAdviseDTO = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_CATEGORY_PRODUCT_ADVISE, ProductAdviseDTO.class);
        if(Objects.nonNull(productAdviseDTO) && FrontConstant.PRODUCT_ADVISE_NOT_NEED_PAY.equals(productAdviseDTO.getNeedUserPay())) {
            // 通过商品二级类目查询权益信息
            RightsInfoDTO param = new RightsInfoDTO();
            param.setThirdBusinessId(FrontConstant.BUSINESS_HEALTH_PRODUCTS);
            param.setBusinessName("category");
            RightsInfoDTO rightsInfo = myRightsService.getRightsInfoBySku(param);
            if (Objects.nonNull(rightsInfo) && Objects.nonNull(rightsInfo.getOccupyCode()) && rightsInfo.getOccupyCode() > 0) {
                OccupyDTO occupyDTO = new OccupyDTO();
                occupyDTO.setUserPin(proDiagGuideContext.getUserPin());
                occupyDTO.setOccupyCode(rightsInfo.getOccupyCode());
                Boolean haveRight = myRightsService.haveRights(occupyDTO);
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_HAVE_RIGHT_BY_CID3, haveRight);
            }
        }
    }
}
