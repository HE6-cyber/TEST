package com.jd.newnethp.diag.front.center.service.patient.ant.vo.request;

/**
 * @author wangmeng247
 * @date 2019/12/19 10:19:04
 */
public class SyncAntSkuInfo {
    /**
     *
     */
    private String skuId;
    /**
     * sku数量
     */
    private Integer skuNum;
    /**
     * sku退回数量
     */
    private Integer skuReturnNum;

    public String getSkuId() {
        return skuId;
    }

    public SyncAntSkuInfo setSkuId(String skuId) {
        this.skuId = skuId;
        return this;
    }

    public Integer getSkuNum() {
        return skuNum;
    }

    public SyncAntSkuInfo setSkuNum(Integer skuNum) {
        this.skuNum = skuNum;
        return this;
    }

    public Integer getSkuReturnNum() {
        return skuReturnNum;
    }

    public SyncAntSkuInfo setSkuReturnNum(Integer skuReturnNum) {
        this.skuReturnNum = skuReturnNum;
        return this;
    }
}
