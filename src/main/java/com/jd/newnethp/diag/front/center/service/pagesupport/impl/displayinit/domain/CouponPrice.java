package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

public class CouponPrice {
    /**
     * 原价
     */
    private String jdPrice;

    /**
     * 最终价格
     */
    private String currentPrice;

    private Long skuId;

    public String getJdPrice() {
        return jdPrice;
    }

    public void setJdPrice(String jdPrice) {
        this.jdPrice = jdPrice;
    }

    public String getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(String currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }
}
