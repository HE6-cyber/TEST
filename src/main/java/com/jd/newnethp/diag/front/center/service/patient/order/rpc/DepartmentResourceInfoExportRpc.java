package com.jd.newnethp.diag.front.center.service.patient.order.rpc;

import com.jdh.nethp.triage.export.dto.PatientDrugInfoDepartmentDto;
import com.jdh.nethp.triage.export.param.PatientAndDrugsParam;

/**
 * 请填写类的描述
 *
 * @author yinqikuo
 * @date 2021-01-14 20:02
 */
public interface DepartmentResourceInfoExportRpc {

    /**
     * 根据患者药品信息查询对应科室
     *
     * @param patientAndDrugsParam
     * @return
     */
    PatientDrugInfoDepartmentDto queryDepartmentByPatientDrugInfo(PatientAndDrugsParam patientAndDrugsParam);
}
