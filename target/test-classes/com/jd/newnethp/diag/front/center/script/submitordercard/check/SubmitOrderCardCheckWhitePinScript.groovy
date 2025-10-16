package com.jd.newnethp.diag.front.center.script.submitordercard.check

import com.google.common.collect.Lists
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript

/**
 * 上线临时白名单
 * zhangkai317
 */
class SubmitOrderCardCheckWhitePinScript extends SingletonScript {

    private static final List<String> whitePin = Lists.newArrayList("plus-154","jd_7bcff2f106055","hyxinren038","116789844-122436")
    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        return whitePin.contains(context.getUserPin());
    }
}
