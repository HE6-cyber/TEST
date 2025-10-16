package com.jd.newnethp.diag.front.center.service.patient.base.param;

/**
 * 查询sku相关埋点信息参数
 *
 * @author dupenglun
 * @date 2022-02-17 17:27
 */
public class QuerySkuReportLogParam {

    /**
     * 问诊服务sku
     */
    private Long skuId;

    /**
     * 租户
     */
    private String tenantId;

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
}
