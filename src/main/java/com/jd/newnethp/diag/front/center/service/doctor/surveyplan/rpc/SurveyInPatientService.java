package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc;


import com.jd.nethp.survey.plan.center.export.dto.PatientTaskGroupDTO;
import com.jd.nethp.survey.plan.center.export.dto.PatientTaskItemDTO;

import java.util.List;

/**
 * @author kai.zheng
 * @Description: 患者的随访
 * @date 2019-11-21 11:36
 */
public interface SurveyInPatientService {
    /**
     * 查询患者的随访, 问诊表和量表
     * @param docPin
     * @param patientId
     * @return
     */
    List<PatientTaskGroupDTO> queryPatientItemTask(String docPin, Long patientId);

    /**
     *
     * @param docPin
     * @param patientId
     * @param type
     * @return
     */
    List<PatientTaskItemDTO> queryItemList(String docPin, Long patientId, Integer type);
}
