package com.jd.newnethp.diag.front.center.script.submitordercard.check

import com.google.common.collect.Sets
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript

/**
 * 校验sku是否符合
 * zhangkai317
 */
class SubmitOrderCardCheckFastPhoneDeptScript extends SingletonScript {


    private static final Set<Long> deptList = Sets.newHashSet(
            7300016L,7300072L,7300075L,7300046L,7300073L,
            7300025L,7300085L,7300090L,7300078L,7300074L,7300216L,7300241L,
            7300026L,7300077L,7300211L,7300076L,7300133L,7300027L,7300081L,
            7300106L,7300080L,7300028L,7300201L)

    @Override
    Object run(Binding binding) {
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam
        if(deptList.contains(submitOrdersCardParam.getDepartmentCode())){
            return true
        }
        return false
    }
}
