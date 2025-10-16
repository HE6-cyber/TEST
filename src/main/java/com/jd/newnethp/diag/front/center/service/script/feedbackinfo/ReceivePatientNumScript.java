package com.jd.newnethp.diag.front.center.service.script.feedbackinfo;

import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 接诊数量处理脚本
 *
 * @author pengdeman
 */
public class ReceivePatientNumScript extends SingletonScript {

    @Resource
    private DuccUtil duccUtil;
    @Override
    public Object run(Binding binding) {
        if (!binding.hasVariable("receivePatientNum")) {
            return "-";
        }
        Long receivePatientNum = (Long) binding.getVariable("receivePatientNum");
        BigDecimal rpNum = BigDecimal.valueOf(receivePatientNum);
        if (rpNum.compareTo(BigDecimal.valueOf(0)) <= 0){
            return "-";
        }
        boolean complianceSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.COMPLIANCE_SWITCH , false);
        if (rpNum.compareTo(BigDecimal.valueOf(99)) > 0 && complianceSwitch){
            return "99+";
         }
        if (rpNum.compareTo(BigDecimal.valueOf(10000)) > 0 && rpNum.compareTo(BigDecimal.valueOf(100000)) < 0) {
            BigDecimal roundNum = rpNum.divide(BigDecimal.valueOf(10000), 1, BigDecimal.ROUND_HALF_UP);
            return roundNum + "万";
        } else if(rpNum.compareTo(BigDecimal.valueOf(100000)) > 0) {
            return "10w+";
        } else {
            return receivePatientNum.toString();
        }
    }
}
