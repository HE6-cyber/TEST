package com.jd.newnethp.diag.front.center.script.submitordercard.check

import com.google.common.collect.Sets
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript

/**
 * 肿瘤科科室屏蔽
 * zhangkai317
 */
class SubmitOrderCardCheckOncologyDeptScript extends SingletonScript {

    private static final Set<Long> oncologyDeptSet = Sets.newHashSet(7300081L,7300082L,7300083L,7300144L,7300145L,7300244L)

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        if(oncologyDeptSet.contains(paramVal.getDepartmentCode())){
            return false
        }
        return true
    }
}
