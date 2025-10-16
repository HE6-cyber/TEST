package com.jd.newnethp.diag.front.center.service.rpc.patienthealth;

import com.jd.health.patient.dto.SmartAssistantOutputDTO;
import com.jd.health.patient.param.SmartAssistantParam;

import java.util.List;

/**
 * @Classname PatientSmartAssistantExportServiceRpc
 * @Description 2d档案追问
 * @Date 2023/10/7 10:13 上午
 * @Created by xuheng
 */
public interface PatientSmartAssistantExportServiceRpc {

    List<SmartAssistantOutputDTO> intelligentOutput(SmartAssistantParam param);

    SmartAssistantOutputDTO getPatientCompletionCard(SmartAssistantParam param);
}
