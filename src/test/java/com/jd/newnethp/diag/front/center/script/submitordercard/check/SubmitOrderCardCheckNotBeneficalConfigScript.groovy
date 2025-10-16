package com.jd.newnethp.diag.front.center.script.submitordercard.check

import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonInstRelPropResultDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.collections.MapUtils

import java.util.stream.Collectors

/**
 * 校验sku是否符合
 * zhangkai317
 */
class SubmitOrderCardCheckNotBeneficalConfigScript extends SingletonScript {


    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("userBeneficial",UserBeneficialDTO.class);
        Map<String, List<BusinessConfigCommonInstRelPropResultDTO>> beneficialConfig = context.findContextVal("beneficialConfig",Map.class) as Map<String, List<BusinessConfigCommonInstRelPropResultDTO>>
        if(Objects.nonNull(userBeneficialDTO) && MapUtils.isNotEmpty(beneficialConfig)){
            List<BusinessConfigCommonInstRelPropResultDTO> businessConfigCommonInstRelPropResultDTOS = beneficialConfig.get(PreDiagGuideConstant.PROP_ALIAS);
            if(CollectionUtil.isNotEmpty(businessConfigCommonInstRelPropResultDTOS)){
                List<Long> values = businessConfigCommonInstRelPropResultDTOS.stream().map(e -> Long.valueOf(e.getPropValue())).collect(Collectors.toList());
                return !values.contains(submitOrdersCardParam.getDepartmentCode())
            }
            return false
        }
        return true
    }
}
