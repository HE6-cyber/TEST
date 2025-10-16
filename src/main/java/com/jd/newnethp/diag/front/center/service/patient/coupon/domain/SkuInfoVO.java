package com.jd.newnethp.diag.front.center.service.patient.coupon.domain;

import java.math.BigDecimal;

/**
 * @author wangmeng247
 * @date 2019/11/13 18:10:42
 */
public class SkuInfoVO {
    /**
     * skuId
     */
    private String skuId;
    /**
     * skuNum
     */
    private Integer skuNum;
    /**
     *
     */
    private Integer venderId;
    /**
     * 是否可以使用东券  1 or null：可以     0：否
     */
    private Integer canUseDQ;
    /**
     * 是否可以使用京券  1 or null：可以     0：否
     */
    private Integer canUseJQ;
    /**
     * 三级类目
     */
    private Integer cid;

    /**
     * 京东价格
     * @return
     */
    private BigDecimal jdPrice;

    /**
     * 一级类目
     */
    private Integer cid1;

    /**
     * 二级类目
     */
    private Integer cid2;

    /**
     * spu话改造
     */
    private String itemId;

    /**
     * 店铺id
     */
    private String shopId;

    /**
     * sku 名称
     */
    private String skuName;
    /**
     * sku 对应的产品名称
     */
    private String productName;

    /**
     * 主图url
     */
    private String skuImgUrl;

    /**
     * spu
     */
    private String spuId;

    /**
     * 是否全国购 0否 1是
     */
    private Integer isGlobalPurchase;

    /**
     *商家业务身份
     * 格式类似   ",JXZ002,"
     */
    private String venderBizid;
    /**
     *是否送新取旧
     */
    private String sxqj;
    /**
     *百亿补贴标
     *
     * 0或者null 否 ；
     *
     * 1  官方补贴
     *
     * 2 非官方补贴
     */
    private String msbybt;
    /**
     * sku上架状态
     * 1：上架(可搜索，可购买)，
     * 0：下架(可通过skuid搜索，不可购买)，
     * 2：可上架（可通过skuid搜索，不可购买），
     * 10：pop 删除（不可搜索，不可购买））
     */
    private Integer skuStatus;

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public Integer getVenderId() {
        return venderId;
    }

    public void setVenderId(Integer venderId) {
        this.venderId = venderId;
    }

    public Integer getCanUseDQ() {
        return canUseDQ;
    }

    public void setCanUseDQ(Integer canUseDQ) {
        this.canUseDQ = canUseDQ;
    }

    public Integer getCanUseJQ() {
        return canUseJQ;
    }

    public void setCanUseJQ(Integer canUseJQ) {
        this.canUseJQ = canUseJQ;
    }

    public Integer getCid() {
        return cid;
    }

    public void setCid(Integer cid) {
        this.cid = cid;
    }

    public BigDecimal getJdPrice() {
        return jdPrice;
    }

    public void setJdPrice(BigDecimal jdPrice) {
        this.jdPrice = jdPrice;
    }

    public Integer getCid1() {
        return cid1;
    }

    public void setCid1(Integer cid1) {
        this.cid1 = cid1;
    }

    public Integer getCid2() {
        return cid2;
    }

    public void setCid2(Integer cid2) {
        this.cid2 = cid2;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getSkuName() {
        return skuName;
    }

    public void setSkuName(String skuName) {
        this.skuName = skuName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getSkuNum() {
        return skuNum;
    }

    public void setSkuNum(Integer skuNum) {
        this.skuNum = skuNum;
    }

    public String getSkuImgUrl() {
        return skuImgUrl;
    }

    public void setSkuImgUrl(String skuImgUrl) {
        this.skuImgUrl = skuImgUrl;
    }

    public String getSpuId() {
        return spuId;
    }

    public void setSpuId(String spuId) {
        this.spuId = spuId;
    }

    public Integer getIsGlobalPurchase() {
        return isGlobalPurchase;
    }

    public void setIsGlobalPurchase(Integer isGlobalPurchase) {
        this.isGlobalPurchase = isGlobalPurchase;
    }

    public String getVenderBizid() {
        return venderBizid;
    }

    public void setVenderBizid(String venderBizid) {
        this.venderBizid = venderBizid;
    }

    public String getSxqj() {
        return sxqj;
    }

    public void setSxqj(String sxqj) {
        this.sxqj = sxqj;
    }

    public String getMsbybt() {
        return msbybt;
    }

    public void setMsbybt(String msbybt) {
        this.msbybt = msbybt;
    }

    public Integer getSkuStatus() {
        return skuStatus;
    }

    public void setSkuStatus(Integer skuStatus) {
        this.skuStatus = skuStatus;
    }
}
