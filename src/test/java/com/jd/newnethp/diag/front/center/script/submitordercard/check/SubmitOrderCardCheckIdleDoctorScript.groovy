package com.jd.newnethp.diag.front.center.script.submitordercard.check


import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript

/**
 * 是否有空闲医生
 * zhangkai317
 */
class SubmitOrderCardCheckIdleDoctorScript extends SingletonScript {


    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        logger.info("SubmitOrderCardCheckIdleDoctorScript-run")
        Boolean havaIdleDoctor = context.findContextVal("havaIdleDoctor",Boolean.class) as Boolean
        if(Objects.isNull(havaIdleDoctor)){
            return false
        }
        return havaIdleDoctor
    }
}
