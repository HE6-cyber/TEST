package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DoctorQuickRecommend;

import java.util.List;
import java.util.Map;

/**
 * 快筛推荐医生RPC
 *
 * @author pengdeman
 */
public interface DoctorQuickRecommendExportRpc {

    /**
     * 快筛推荐医生
     * 接口文档：https://cf.jd.com/pages/viewpage.action?pageId=783556574
     *
     * @param sceneCode 业务线场景
     * @param paramJson 入参
     * @return 推荐医生信息
     */
    List<DoctorQuickRecommend> doctorQuickRecommend(String sceneCode, Map paramJson);

}
