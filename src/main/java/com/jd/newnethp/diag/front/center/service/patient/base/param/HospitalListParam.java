package com.jd.newnethp.diag.front.center.service.patient.base.param;

import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @Classname HospitalListParamDTO
 * @Description 医院查询参数
 * @Date 2023/6/8 10:59 上午
 * @Created by xuheng
 */
@Data
public class HospitalListParam {
    /**
     * 地图项目id
     */
    private String mapId;
    /**
     * 租户id
     */
    private String tenantId;
    /**
     * 搜索框内查询条件
     */
    private String querySentence;
    /**
     * 1-综合排序 2-距离从近到远
     */
    private Integer sortItem;
    /**
     * 省id
     */
    private Integer provinceId;
    /**
     * 市id
     */
    private Integer cityId;
    /**
     * 区县id
     */
    private Integer regionId;
    /**
     * 纬度
     */
    private String lat;
    /**
     * 经度
     */
    private String lon;
    /**
     * 医院等级（1一级医院；2 二级医院;3 三级甲等；4 三级其他）
     */
    private Set<Integer> hospitalGradeIds;
    /**
     * 是否可挂号
     */
    private Boolean register;
    private String pvId;
    private String logId;
    private String uuid;
    /**
     * 用户pin
     */
    private String userPin;
    private Integer pageIndex;
    private Integer pageSize;
    /**
     * 筛选条件
     */
    private List<SearchTab> searchTabList;
    /**
     * uri
     */
    private String url;
    /**
     * 机构id
     */
    private Long institutionId;

}
