package com.jd.newnethp.diag.front.center.service.message;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.beneficial.BeneficialDoctorDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;

/**
 * 请填写类的描述
 *
 * @author fengshuo15
 * @date 2021-01-08 15:53f
 */
public interface NethpDiagInfoExportServiceRpc {

    DiagInfoDTO getNethpDiagInfoByDiagId(Long diagId,String userPin);

    /**
     * 根据权益id查询医生信息
     * @param userPin
     * @param beneficialId
     * @return
     */
    BeneficialDoctorDTO queryDiagDoctorInfoByBeneficialId(String userPin, Long beneficialId);
}
