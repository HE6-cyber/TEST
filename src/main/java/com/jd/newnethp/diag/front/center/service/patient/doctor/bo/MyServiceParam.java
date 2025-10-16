package com.jd.newnethp.diag.front.center.service.patient.doctor.bo;

import lombok.Data;

import java.util.Map;

/**
 * @Classname MyServiceParam
 * @Description 我的服务 param
 * @Date 2023/1/9 8:35 下午
 * @Created by xuheng
 */
@Data
public class MyServiceParam {

    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 租户
     */
    private String tenantType;
    /**
     * 页码
     */
    private Integer pageNum;
    /**
     * 每页条数
     */
    private Integer pageSize;
    /**
     * 原始每页条数
     */
    private Integer oldPageSize;

    /**
     * 起始位偏移量   -左 +右
     */
    private int startDeviation;

    /**
     * 数据源条数
     * 此处使用具体been的名称作为key,方便后续通过配置计算
     */
    private Map<String,Integer> countMap;
}
