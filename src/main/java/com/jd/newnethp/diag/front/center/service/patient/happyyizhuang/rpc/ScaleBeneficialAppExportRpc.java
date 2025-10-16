package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc;

import com.jd.nethp.survey.plan.center.export.dto.ScaleAnswerInfoDTO;

import java.util.List;

public interface ScaleBeneficialAppExportRpc {
    /**
     * 查询幸福亦庄员工心理健康量表列表
     * @param beneficialId
     * @param userPin
     * @return
     */
    List<ScaleAnswerInfoDTO> queryStaffScaleList(Long beneficialId, String userPin);

    /**
     * 查询幸福亦庄家属心理健康量表列表
     * @param beneficialId
     * @param userPin
     * @return
     */
    List<ScaleAnswerInfoDTO> queryFamilyScaleList(Long beneficialId, String userPin);

}
