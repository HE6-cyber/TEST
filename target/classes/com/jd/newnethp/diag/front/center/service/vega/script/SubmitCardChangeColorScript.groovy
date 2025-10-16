package com.jd.newnethp.diag.front.center.service.vega.script


import com.jd.medicine.base.common.logging.LogUtil
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpDiscountDiagFeeDTO
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger

/**
 * 提单卡颜色设置
 * @author zhangyafeng1
 * @date 2023-09-19 17:55
 */
class SubmitCardChangeColorScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(SubmitCardChangeColorScript.class);


    @Override
    Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        // 优惠价
        FrontNethpDiscountDiagFeeDTO discountPriceInfo = context.findContextVal("directedDoctorDiscountPrice", FrontNethpDiscountDiagFeeDTO.class)
        if(Objects.nonNull(discountPriceInfo)){
            resultMap.put("isGreenCardStyle",true)
        }
        return resultMap;
    }
}
