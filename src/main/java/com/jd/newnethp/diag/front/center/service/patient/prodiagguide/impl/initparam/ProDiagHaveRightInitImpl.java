package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.cps.ProductAdviseService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.patient.rights.MyRightsService;
import com.jd.newnethp.diag.patient.center.export.core.dto.prediag.PreDiagModelSwitchResultDTO;
import com.jd.newnethp.diag.review.center.export.dto.OccupyDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * sku合作
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagHaveRightInit")
public class ProDiagHaveRightInitImpl implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private MyRightsService myRightsService;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        String drugSkuIdStr = proDiagGuideContext.getParamMap().get("drugskuId")+"";
        RightsInfoDTO param = new RightsInfoDTO();
        param.setThirdBusinessId(drugSkuIdStr);
        RightsInfoDTO rightsInfoDTO = myRightsService.getRightsInfoBySku(param);
        if(rightsInfoDTO != null && rightsInfoDTO.getOccupyCode() != null && rightsInfoDTO.getOccupyCode() > 0){
            OccupyDTO occupyDTO = new OccupyDTO();
            occupyDTO.setUserPin(proDiagGuideContext.getUserPin());
            occupyDTO.setOccupyCode(rightsInfoDTO.getOccupyCode());
            Boolean haveRight = myRightsService.haveRights(occupyDTO);
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_HAVEN_RIGHT,haveRight);
        }

    }
}
