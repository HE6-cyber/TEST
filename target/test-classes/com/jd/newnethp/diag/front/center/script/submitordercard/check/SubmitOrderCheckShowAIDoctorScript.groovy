package com.jd.newnethp.diag.front.center.script.submitordercard.check


import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript

/**
 * 校验sku是否符合
 * zhangkai317
 */
class SubmitOrderCheckShowAIDoctorScript extends SingletonScript {


    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        Boolean isShowAIDoctor = context.findContextVal("isShowAIDoctor",Boolean.class)
        return Objects.equals(isShowAIDoctor,Boolean.TRUE)
    }
}
