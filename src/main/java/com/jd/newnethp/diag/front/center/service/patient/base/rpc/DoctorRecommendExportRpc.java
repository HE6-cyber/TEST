package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;

import java.util.List;
import java.util.Map;

/**
 * 垂搜推荐医生RPC
 *
 * @author pengdeman
 */
public interface DoctorRecommendExportRpc {

    /**
     * 通过场景查询推荐医生
     * 接口文档：https://cf.jd.com/pages/viewpage.action?pageId=839890031
     *
     * @param sceneCode 场景值
     * @param paramJson 入参
     * @return 推荐医生列表
     */
    List<DoctorRecommendRankDTO> doctorRecommend(String sceneCode, Map paramJson);
}
