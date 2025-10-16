package com.jd.newnethp.diag.front.center.service.patient.subsequentvisitdata;

import com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.JudgeDiseaseHighRiskDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.JudgePatientDiagRecordUploadDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.SubsequentVisitDataDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;

import java.util.List;

/**
 * 患者复诊资料
 *
 * @author pengdeman
 */
public interface PatientDiagRecordInfoService {

    /**
     * 新增或修改患者复诊资料
     *
     * @param param 患者信息
     * @return 操作结果
     */
    List<SubsequentVisitDataDTO> addOrUpdatePatientDiagRecord(List<PatientDiagRecordInfoDTO> param);

    /**
     * 判断复诊资料图片上传
     *
     * @param param 入参
     * @return 判断结果
     */
    Boolean judgePatientDiagRecordUpload(JudgePatientDiagRecordUploadDTO param);

    /**
     * 判断患者年龄限制6岁
     *
     * @param param 入参
     * @return 判断结果
     */
    Boolean judgePatientAge(JudgePatientDiagRecordUploadDTO param);

    /**
     * 判断疾病高风险
     *
     * @param param 入参
     * @return 判断结果
     */
    Boolean judgeDiseaseHighRisk(JudgeDiseaseHighRiskDTO param);
}
