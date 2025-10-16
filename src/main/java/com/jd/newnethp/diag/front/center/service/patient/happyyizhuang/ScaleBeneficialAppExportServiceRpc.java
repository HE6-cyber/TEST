package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang;

import com.jd.nethp.survey.plan.center.export.dto.ScaleAnswerInfoDTO;

import java.util.List;

public interface ScaleBeneficialAppExportServiceRpc {

    List<ScaleAnswerInfoDTO> queryHappyYiZhuangScaleList(Long beneficialId, String userPin, Integer flag);
}
