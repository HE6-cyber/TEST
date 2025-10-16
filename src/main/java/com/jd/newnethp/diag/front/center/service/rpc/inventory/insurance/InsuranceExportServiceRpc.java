package com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance;

import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityDetailResponse;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityRequest;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityResponse;

import java.util.List;

public interface InsuranceExportServiceRpc {

    /**
     * 是否开启准时保
     * @param checkPolicyEligibilityRequest
     * @return
     */
    CheckPolicyEligibilityResponse checkPolicyEligibility(CheckPolicyEligibilityRequest checkPolicyEligibilityRequest);

    /**
     * 批量是否开启准时保
     * @param checkPolicyEligibilityRequest
     * @return
     */
    List<CheckPolicyEligibilityDetailResponse> batchCheckPolicyEligibility(List<CheckPolicyEligibilityRequest> checkPolicyEligibilityRequest);
}
