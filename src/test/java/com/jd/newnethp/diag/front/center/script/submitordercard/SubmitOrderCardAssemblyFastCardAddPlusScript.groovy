package com.jd.newnethp.diag.front.center.script.submitordercard

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript

/**
 * plus卡添加权益信息
 * zhangkai317
 */
class SubmitOrderCardAssemblyFastCardAddPlusScript extends SingletonScript {



    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("plusBeneficial", UserBeneficialDTO.class);
        if (Objects.nonNull(userBeneficialDTO)) {
            showSkuInfoDTO.setBeneficialId(userBeneficialDTO.getBeneficialId());
            showSkuInfoDTO.setRightsTotalNum(userBeneficialDTO.getTotalCount());
            showSkuInfoDTO.setRightsResidueNum(userBeneficialDTO.getResidueCount());
            showSkuInfoDTO.setBeneficialProvider(userBeneficialDTO.getBeneficialProvider().toString());
        }
        return showSkuInfoDTO
    }
}
