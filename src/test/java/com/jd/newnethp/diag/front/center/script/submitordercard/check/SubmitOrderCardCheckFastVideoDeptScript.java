package com.jd.newnethp.diag.front.center.script.submitordercard.check;

import com.google.common.collect.Sets;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Set;

/**
 * 校验极速视频科室信息
 *
 * @author wangfugang11
 * @date 2024-10-29 20:41
 */
public class SubmitOrderCardCheckFastVideoDeptScript extends SingletonScript {

    private static final Set<Long> deptList = Sets.newHashSet(
            7300072L,7300075L,7300016L,7300084L,7300230L,7300106L,7300026L,7300227L,7300073L,7300216L,7300046L,7300025L,7300085L,7300078L,7300032L,7300080L);

    @Override
    public Object run(Binding binding) {
        Object o = binding.getVariable("submitOrdersCardParam");
        if (o == null) {
            return false;
        }
        SubmitOrderCardParam submitOrdersCardParam = (SubmitOrderCardParam) o;
        if(deptList.contains(submitOrdersCardParam.getDepartmentCode())){
            logger.info("SubmitOrderCardCheckFastVideoDeptScript->1 true");
            return true;
        }
        logger.info("SubmitOrderCardCheckFastVideoDeptScript->2 false");
        return false;
    }
}
