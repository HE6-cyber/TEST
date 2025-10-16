package com.jd.newnethp.diag.front.center.service.messageframe.dto;

/**
 * 药品SKU信息
 *
 * @author chailin6
 * @date 2023-07-18 23:43
 */
public class DrugSkuInfo {
    private String skuId;

    private String skuName;

    private String drugImgUrl;

    private String price;

    private Integer num;

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getDrugImgUrl() {
        return drugImgUrl;
    }

    public void setDrugImgUrl(String drugImgUrl) {
        this.drugImgUrl = drugImgUrl;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }
}
