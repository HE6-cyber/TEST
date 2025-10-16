package com.jd.newnethp.diag.front.center.service.patient.ant.vo.response;

/**
 * @author wangmeng247
 * @date 2019/12/24 18:10:28
 */
public class AntResponseSkuInfo {
    /**
     * sku
     */
    private String skuId;
    /**
     * 类型 9是vip  其它不是vip
     */
    private String typeId;

    public String getSkuId() {
        return skuId;
    }

    public AntResponseSkuInfo setSkuId(String skuId) {
        this.skuId = skuId;
        return this;
    }

    public String getTypeId() {
        return typeId;
    }

    public AntResponseSkuInfo setTypeId(String typeId) {
        this.typeId = typeId;
        return this;
    }
}
