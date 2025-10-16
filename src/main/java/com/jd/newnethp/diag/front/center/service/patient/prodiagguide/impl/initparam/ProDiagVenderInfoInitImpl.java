package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.VenderInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("proDiagVenderInfoInit")
public class ProDiagVenderInfoInitImpl implements ProDiagInitParam {

    /**
     * 日志
     */
    private final Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc;
    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {

        try{
            UserBeneficialDTO userBeneficialDTO = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_COMMON_BENEFICIAL,UserBeneficialDTO.class);
            if(Objects.isNull(userBeneficialDTO)){
                return;
            }
            VenderInfoDTO venderInfoDTO = rightsInfoExportRpc.getVenderInfoByServicePackId(userBeneficialDTO.getServicePackageConfigId());
            if(Objects.nonNull(venderInfoDTO)){
                proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_VENDER_INFO,venderInfoDTO);
            }
        }catch (Exception e){
            logger.info("ProDiagVenderInfoInitImpl-->initParam error",e);
        }

    }
}
