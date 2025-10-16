package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import lombok.Data;
import java.util.List;

/**
 * @author hexushuai@jd.com
 * @version 1.0.0
 * @description 预问诊优选医生返回明细对象
 * @date 2022/3/18 7:49 下午
 */
@Data
public class DoctorQuickRecommendResult {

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
     * 推荐医生列表
     */
    private List<IMRecommendDoctorListItem> imRecommendDoctorListItemList;
}
