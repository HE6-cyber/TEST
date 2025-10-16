package com.jd.newnethp.diag.front.center.service.businesssource.dto;

/**
 * 查询业务来源关联信息入参
 * @author pengdeman
 * @date 2024-02-27 20：14
 */
public class QueryBusinessSourceMappingInfoParam {

    /**
     * 业务来源
     */
    private String businessSource;

    public String getBusinessSource() {
        return businessSource;
    }

    public void setBusinessSource(String businessSource) {
        this.businessSource = businessSource;
    }

    @Override
    public String toString() {
        return "QueryBusinessSourceMappingInfoParam{" +
                "businessSource='" + businessSource + '\'' +
                '}';
    }
}
