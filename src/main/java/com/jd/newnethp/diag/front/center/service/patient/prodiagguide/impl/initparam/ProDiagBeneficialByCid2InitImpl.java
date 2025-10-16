package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.patient.rights.MyRightsService;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 通过二级类目查询权益【药品医生指导权益】
 *
 * @author pengdeman
 */
@Slf4j
@Component("proDiagBeneficialByCid2Init")
@Deprecated
public class ProDiagBeneficialByCid2InitImpl implements ProDiagInitParam{

    @Resource
    private ProductInfoRpc productInfoRpc;
    @Resource
    private MyRightsService myRightsService;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        String drugSkuIdStr = proDiagGuideContext.getParamMap().get("drugskuId")+"";
        SkuInfoVO skuInfo = productInfoRpc.getSkuInfoVO(drugSkuIdStr);
        log.info("proDiagBeneficialByCid2Init -> initParam -> skuInfo={}", JsonUtil.toJSONString(skuInfo));
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_HAVE_RIGHT_BY_CID2, false);
        if (Objects.isNull(skuInfo) || Objects.isNull(skuInfo.getCid2())) {
            return;
        }
        String drugConfigStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRO_DIAG_GUIDE_COMPONENT_DRUG,"");
        if(StringUtil.isNotBlank(drugConfigStr)){
            String[] cid3List = drugConfigStr.split(",");
            List<String> strings = Arrays.asList(cid3List);
            if(strings.contains(skuInfo.getCid()+"")){
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_HAVE_RIGHT_BUSINESS_ID,FrontConstant.BUSINESS_DRUG_PRODUCTS);
                // 通过商品二级类目查询权益信息
                RightsInfoDTO param = new RightsInfoDTO();
                param.setThirdBusinessId(FrontConstant.BUSINESS_DRUG_PRODUCTS);
                param.setBusinessName("category");
                RightsInfoDTO rightsInfo = myRightsService.getRightsInfoBySku(param);
                if (Objects.nonNull(rightsInfo) && Objects.nonNull(rightsInfo.getOccupyCode()) && rightsInfo.getOccupyCode() > 0) {
                    OccupyDTO occupyDTO = new OccupyDTO();
                    occupyDTO.setUserPin(proDiagGuideContext.getUserPin());
                    occupyDTO.setOccupyCode(rightsInfo.getOccupyCode());
                    Boolean haveRight = myRightsService.haveRights(occupyDTO);
                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_HAVE_RIGHT_BY_CID2, haveRight);
                }
            }
        }

    }
}
