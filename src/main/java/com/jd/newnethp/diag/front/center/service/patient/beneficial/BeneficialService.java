package com.jd.newnethp.diag.front.center.service.patient.beneficial;


import com.jd.newnethp.diag.front.center.export.patient.gw.dto.beneficial.BeneficialDoctorDTO;

/**
 * 权益接口
 *
 * @author wufeifan5
 * @date 2022-08-10 10:12
 */
public interface BeneficialService {

    /**
     * 根据权益id查询医生信息
     * @param beneficialId 权益id
     * @param userPin 登录pin 白名单使用
     * @return
     */
    BeneficialDoctorDTO queryDiagDoctorInfoByBeneficialId(Long beneficialId , String userPin);
}
