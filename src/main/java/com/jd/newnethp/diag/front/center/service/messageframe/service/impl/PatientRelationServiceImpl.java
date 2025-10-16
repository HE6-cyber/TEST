package com.jd.newnethp.diag.front.center.service.messageframe.service.impl;

import com.jd.newnethp.diag.front.center.service.messageframe.service.PatientRelationService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.ReportExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2021-11-03 19:41
 */
@Service
public class PatientRelationServiceImpl implements PatientRelationService {

    @Autowired
    private ReportExportRpc reportExportRpc;
    /**
     * 会话查询
     */
    @Autowired
    private ImMessageExportRpc imMessageExportRpc;

    @Override
    public PatientRelationBaseDTO getLatestPatientByPatientId(String doctorPin,Long patientId) {
        String latestSid = reportExportRpc.getLatestSid(doctorPin,patientId);
        PatientRelationBaseDTO patientRelationBaseDTO=imMessageExportRpc.getPatientRelationBysid(latestSid);
        return patientRelationBaseDTO;
    }
}
