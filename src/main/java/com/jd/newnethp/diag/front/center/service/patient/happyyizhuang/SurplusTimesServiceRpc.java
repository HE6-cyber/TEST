package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang;

import com.jd.medicine.settlement.purse.export.dto.ExternalBeneficialInfoDTO;

public interface SurplusTimesServiceRpc {
    /**
     * 绿通门诊查询剩余权益次数接口
     * @param ownerPin
     * @param beneficialId
     * @return
     */
    ExternalBeneficialInfoDTO queryBeneficalResidueCount(String ownerPin, Long beneficialId);
}
