package com.jd.newnethp.diag.front.center.service.rpc.patienthealth;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoParam;

/**
 * 健康档案新增修改接口
 * author zhangshaodi
 * 接口文档
 * https://cf.jd.com/pages/viewpage.action?pageId=1050074845
 *
 * @date 2022/11/21 19:45
 */
public interface PatientInfoCommandExportServiceRpc {

    /**
     * 新增健康档案V2
     * @param patientBaseInfoDTO
     * @return
     */
    JsfResult<PatientBaseInfoDTO> savePatientInfo(PatientBaseInfoParam patientBaseInfoDTO);

    /**
     * 修改健康档案V2
     * @param patientBaseInfoDTO
     * @return
     */
    JsfResult<Boolean>  updatePatientInfo(PatientBaseInfoParam patientBaseInfoDTO);

    /**
     * 新增健康档案—患者简单健康档案
     * @param patientBaseInfoDTO
     * @return
     */
    JsfResult<PatientBaseInfoDTO> savePatientBasicInfo(PatientBaseInfoParam patientBaseInfoDTO);

    /**
     * 修改健康档案—患者简单健康档案
     * @param patientBaseInfoDTO
     * @return
     */
    JsfResult<Boolean> updatePatientBasicInfo(PatientBaseInfoParam patientBaseInfoDTO);

}
