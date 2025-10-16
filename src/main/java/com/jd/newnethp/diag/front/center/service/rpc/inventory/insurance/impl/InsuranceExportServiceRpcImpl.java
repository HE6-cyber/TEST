package com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.service.insurance.InsuranceExportService;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityDetailResponse;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityRequest;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityResponse;
import com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance.InsuranceExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class InsuranceExportServiceRpcImpl implements InsuranceExportServiceRpc {

    @Autowired
    private InsuranceExportService insuranceExportService;

    @Override
    @JProfiler(jKey = "front.center.InsuranceExportServiceRpcImpl.checkPolicyEligibility", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CheckPolicyEligibilityResponse checkPolicyEligibility(CheckPolicyEligibilityRequest checkPolicyEligibilityRequest) {
        try {
            log.info("InsuranceExportServiceRpcImpl->checkPolicyEligibility,param={}", JsonUtil.toJSONString(checkPolicyEligibilityRequest));
            JsfResult<CheckPolicyEligibilityResponse> result = insuranceExportService.checkPolicyEligibility(checkPolicyEligibilityRequest);
            log.info("InsuranceExportServiceRpcImpl->checkPolicyEligibility,result={}", JsonUtil.toJSONString(result));
            if(result != null && Objects.equals(result.getCode(), "0000")){
                return result.getData();
            }
        } catch (Exception e) {
            log.error("InsuranceExportServiceRpcImpl->checkPolicyEligibility,error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "front.center.InsuranceExportServiceRpcImpl.batchCheckPolicyEligibility", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CheckPolicyEligibilityDetailResponse> batchCheckPolicyEligibility(List<CheckPolicyEligibilityRequest> checkPolicyEligibilityRequestList) {
        try {
            log.info("InsuranceExportServiceRpcImpl->checkPolicyEligibilityRequestList,param={}", JsonUtil.toJSONString(checkPolicyEligibilityRequestList));
            JsfResult<List<CheckPolicyEligibilityDetailResponse>> result = insuranceExportService.batchCheckPolicyEligibility(checkPolicyEligibilityRequestList);
            log.info("InsuranceExportServiceRpcImpl->checkPolicyEligibilityRequestList,result={}", JsonUtil.toJSONString(result));
            if(result != null && Objects.equals(result.getCode(), "0000")){
                return result.getData();
            }
        } catch (Exception e) {
            log.error("InsuranceExportServiceRpcImpl->checkPolicyEligibilityRequestList,error", e);
        }
        return null;
    }
}
