package com.jd.newnethp.diag.front.center.script.submitordercard.initdata;

import com.google.common.collect.Maps;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityRequest;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityResponse;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance.InsuranceExportServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 *
 * 保险查询
 * @author zhangkai317
 * @data 2024年08月13日
 */
public class SubmitOrderCardQueryInsuranceScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryInsuranceScript.class);

    @Autowired
    private InsuranceExportServiceRpc insuranceExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Long skuId = paramVal.getSkuId();
        if(Objects.isNull(skuId)){
            return null;
        }
        CheckPolicyEligibilityRequest checkPolicyEligibilityRequest = new CheckPolicyEligibilityRequest();
        checkPolicyEligibilityRequest.setUserPin(context.getUserPin());
        checkPolicyEligibilityRequest.setSkuId(skuId);
        checkPolicyEligibilityRequest.setPolicyTypeId("timelyShield");
        CheckPolicyEligibilityResponse checkPolicyEligibilityResponse = insuranceExportServiceRpc.checkPolicyEligibility(checkPolicyEligibilityRequest);
        Map<String,Object> result = Maps.newConcurrentMap();
        if(Objects.nonNull(checkPolicyEligibilityResponse) && Objects.equals(checkPolicyEligibilityResponse.isEligible(),Boolean.TRUE)){
            result.put("isOpenInsurance", Boolean.TRUE);
        }
        return result;
    }
}
