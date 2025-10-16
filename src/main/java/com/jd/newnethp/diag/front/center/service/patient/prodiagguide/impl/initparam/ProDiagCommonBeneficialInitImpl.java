package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * 通用权益
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagCommonBeneficialInit")
public class ProDiagCommonBeneficialInitImpl implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        Map<String,Object> pageParamMap = proDiagGuideContext.getParamMap();
        Object beneficialIdObj = pageParamMap.get("beneficialId");
        Object shopbeneficialIdObj = pageParamMap.get("shopBeneficialId");
        Long beneficialId = null;
        if(Objects.nonNull(beneficialIdObj)){
            beneficialId = Long.valueOf(beneficialIdObj.toString());
        }else if(Objects.nonNull(shopbeneficialIdObj)){
            beneficialId = Long.valueOf(shopbeneficialIdObj.toString());
        }
        if(Objects.isNull(beneficialId)){
            return;
        }
        UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(proDiagGuideContext.getUserPin(),beneficialId);
        if(validateBeneficial(userBeneficialDTO)){
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_COMMON_BENEFICIAL,userBeneficialDTO);
        }
    }

    /**
     * 校验权益是否有效
     *
     * @param userBeneficialDTO
     * @return
     */
    private Boolean validateBeneficial(UserBeneficialDTO userBeneficialDTO) {

        Date now = new Date();

        try {
            if (now.before(userBeneficialDTO.getExpiryDate()) && userBeneficialDTO.getCurrentStatus() == 2) {
                // 无限次
                if(userBeneficialDTO.getTotalCount()== -1){
                    return true;
                }
                // 有限次
                if(userBeneficialDTO.getTotalCount() > 0 && userBeneficialDTO.getResidueCount() > 0){
                    return true;
                }
            }
        } catch (Throwable t) {
            //nothing to do
        }

        return false;
    }

}
