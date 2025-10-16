package com.jd.newnethp.diag.front.center.service.rpc.patienthealth;

import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.health.patient.response.JsfResult;
import com.jd.health.patient.response.Page;

/**
 * 健康档案新接口
 * author zhangshaodi
 *
 * @date 2022/1/10 13:56
 */
public interface PatientInfoExportServiceRpc {
    /**
     * 保存患者信息
     * @param patientInfoDTO
     * @return
     */
    JsfResult<PatientInfoDTO> addPatientInfo(PatientInfoDTO patientInfoDTO);

    /**
     * 保存患者信息【带实名】
     * @param patientInfoDTO
     * @return
     */
    JsfResult<PatientInfoDTO> addPatientInfoIdentify(PatientInfoDTO patientInfoDTO);

    /**
     * 更新患者信息
     * @param patientInfoDTO
     * @return
     */
    JsfResult<PatientInfoDTO> updatePatientInfo(PatientInfoDTO patientInfoDTO);


    /**
     * 更新患者信息【带实名】
     * @param patientInfoDTO
     * @return
     */
    JsfResult<PatientInfoDTO> updatePatientInfoIdentify(PatientInfoDTO patientInfoDTO);

    /**
     * 删除患者信息
     * @param patientInfoParam
     * @return
     */
    Boolean deletePatientInfo(PatientInfoParam patientInfoParam);

    /**
     * 查询患者信息
     * @param patientInfoParam
     * @return
     */
    PatientInfoDTO queryPatientInfo(PatientInfoParam patientInfoParam);

    /**
     * 分页查询患者信息
     * @param patientInfoParam
     * @return
     */
    Page<PatientInfoDTO> pagePatientInfo(PatientInfoParam patientInfoParam);

}
