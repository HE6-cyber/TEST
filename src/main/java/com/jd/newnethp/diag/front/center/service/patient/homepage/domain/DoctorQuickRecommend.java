package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import lombok.Data;

import java.util.List;

/**
 * 预问诊推荐医生快筛接口返回数据对象
 *
 * @author pengdeman
 */
@Data
public class DoctorQuickRecommend {

    /**
     * AB规则 1老逻辑 2新逻辑
     */
    private Integer abRule;

    /**
     * 推荐标签编码
     */
    private String code;

    /**
     * 链路ID
     */
    private String traceId;

    /**
     * 推荐标签【本地医生】【好评优先】【回复极速】【知名专家】
     */
    private String name;

    /**
     * 预问诊推荐医生快筛接口返回数据对象医生信息
     */
    private List<DoctorQuickRecommendDoctorInfo> result;

}