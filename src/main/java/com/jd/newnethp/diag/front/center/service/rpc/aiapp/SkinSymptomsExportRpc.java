package com.jd.newnethp.diag.front.center.service.rpc.aiapp;

import com.jd.nethp.ai.export.dto.SkinSymptomsDTO;
import com.jd.nethp.ai.export.param.SkinSymptomsSaveParam;

import java.util.List;

public interface SkinSymptomsExportRpc {
    /**
     * 根据pid和疾病查询皮肤症状记录
     * @param userPin
     * @param patientId
     * @param diseaseId
     * @return
     */
    SkinSymptomsDTO getSkinDetectionInfo(String userPin, Long patientId, String diseaseId);

    /**
     * 保存皮肤症状评估结果信息
     * @param saveParams
     * @return
     */
    Long saveSkinDetectionInfo(List<SkinSymptomsSaveParam> saveParams);
}
