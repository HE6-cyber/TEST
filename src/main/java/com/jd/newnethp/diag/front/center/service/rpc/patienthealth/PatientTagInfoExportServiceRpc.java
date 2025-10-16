package com.jd.newnethp.diag.front.center.service.rpc.patienthealth;

import com.jd.health.patient.param.PatientTagInfoParam;
import com.jd.health.patient.response.JsfResult;

import java.util.List;

public interface PatientTagInfoExportServiceRpc {
    /**
     * 保存患者标签接口
     * https://joyspace.jd.com/pages/VCq5EHuaeFs8878rHAhr
     * @param patientTagInfoParam
     * @return
     */
    Boolean savePatientTagInfo(List<PatientTagInfoParam> patientTagInfoParam);

}
