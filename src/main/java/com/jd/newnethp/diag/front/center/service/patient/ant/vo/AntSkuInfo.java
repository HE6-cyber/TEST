package com.jd.newnethp.diag.front.center.service.patient.ant.vo;

/**
 * @author wangmeng247
 * @date 2019/12/19 09:59:54
 */
public class AntSkuInfo {
    /**
     *
     */
    private Long skuId;
    /**
     * sku名称
     */
    private String skuName;
    /**
     * sku图片地址
     */
    private String skuUrl;

    /**
     * sku数量
     */
    private Integer skuNum;
    /**
     * sku售后数量
     */
    private Integer skuReturnNum;

    public Long getSkuId() {
        return skuId;
    }

    public AntSkuInfo setSkuId(Long skuId) {
        this.skuId = skuId;
        return this;
    }

    public String getSkuName() {
        return skuName;
    }

    public AntSkuInfo setSkuName(String skuName) {
        this.skuName = skuName;
        return this;
    }

    public String getSkuUrl() {
        return skuUrl;
    }

    public AntSkuInfo setSkuUrl(String skuUrl) {
        this.skuUrl = skuUrl;
        return this;
    }

    public Integer getSkuNum() {
        return skuNum;
    }

    public AntSkuInfo setSkuNum(Integer skuNum) {
        this.skuNum = skuNum;
        return this;
    }

    public Integer getSkuReturnNum() {
        return skuReturnNum;
    }

    public AntSkuInfo setSkuReturnNum(Integer skuReturnNum) {
        this.skuReturnNum = skuReturnNum;
        return this;
    }
}
