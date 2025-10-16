package com.jd.newnethp.diag.front.center.service.script.feedbackinfo;

import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * 好评率处理脚本
 *
 * @author pengdeman
 */
public class ApplauseRateScript extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        if (!binding.hasVariable("patientEvaluationRate")) {
            return "-";
        }
        Double patientEvaluationRate = (Double) binding.getVariable("patientEvaluationRate");
        BigDecimal rateNum = BigDecimal.valueOf(patientEvaluationRate * 100);
        if (rateNum.compareTo(BigDecimal.valueOf(0)) <= 0) {
            return "-";
        } else if(rateNum.compareTo(BigDecimal.valueOf(0)) > 0 &&rateNum.compareTo(BigDecimal.valueOf(1)) < 0){
            return rateNum.setScale(0, BigDecimal.ROUND_UP)+"%";
        }else if(rateNum.compareTo(BigDecimal.valueOf(1)) >= 0 &&rateNum.compareTo(BigDecimal.valueOf(99)) <= 0){
            return rateNum.setScale(0,BigDecimal.ROUND_HALF_UP)+"%";
        }else {
            return rateNum.setScale(0,BigDecimal.ROUND_DOWN)+"%";
        }
    }
}
