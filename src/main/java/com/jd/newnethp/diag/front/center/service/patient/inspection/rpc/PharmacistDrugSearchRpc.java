package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc;

import com.jd.newnethp.cps.center.export.dto.recommend.CombineDrugQueryDTO;
import com.jd.newnethp.cps.center.export.dto.recommend.RecommendDpgDrugAggregationDTO;
import com.jd.newnethp.cps.center.export.dto.recommend.RecommendImMsgParam;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author anyongcong
 * @date 2025-09-09 14:51
 */
public interface PharmacistDrugSearchRpc {

    /**
     * 查询联合用药新接口 JSF
     * @param combineDrugQueryDTO
     * @return
     */
    RecommendDpgDrugAggregationDTO queryDpgDetailInfoNewJSF(CombineDrugQueryDTO combineDrugQueryDTO);

    /**
     * 批量构建联合用药发送记录
     *
     * @param param
     * @return 每个批次的购买链接
     */
    List<String> batchBuildSendCombineDrugRecord(List<RecommendImMsgParam> param);
}
