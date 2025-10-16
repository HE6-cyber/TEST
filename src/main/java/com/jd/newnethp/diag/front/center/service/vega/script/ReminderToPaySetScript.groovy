package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.diag.review.center.export.param.nethpconfig.BusinessConfigCommonInstRelPropResultDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.collections.MapUtils
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.util.stream.Collectors

/**
 * 设置不匹配科室内容
 * @author zhangyafeng1
 * @date 2023-09-19 17:55
 */
class ReminderToPaySetScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(ReminderToPaySetScript.class);
    @Autowired
    private VegaService vegaService;

    @Override
    Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("userBeneficial",UserBeneficialDTO.class);
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam
        Map<String, List<BusinessConfigCommonInstRelPropResultDTO>> beneficialConfig = context.findContextVal("beneficialConfig",Map.class) as Map<String, List<BusinessConfigCommonInstRelPropResultDTO>>
        if(Objects.nonNull(userBeneficialDTO) && MapUtils.isNotEmpty(beneficialConfig)){
            List<BusinessConfigCommonInstRelPropResultDTO> businessConfigCommonInstRelPropResultDTOS = beneficialConfig.get(PreDiagGuideConstant.PROP_ALIAS);
            if(CollectionUtil.isNotEmpty(businessConfigCommonInstRelPropResultDTOS)){
                List<Long> values = businessConfigCommonInstRelPropResultDTOS.stream().map(e -> Long.valueOf(e.getPropValue())).collect(Collectors.toList());
                if(!values.contains(submitOrdersCardParam.getDepartmentCode())){
                    resultMap.put("reminderToPayText","根据您的病情描述所匹配的科室不在您的权益卡免费问诊科室范围内，因此需要您支付相关问诊服务费用")
                }
            }
        }
        return resultMap;
    }
}
