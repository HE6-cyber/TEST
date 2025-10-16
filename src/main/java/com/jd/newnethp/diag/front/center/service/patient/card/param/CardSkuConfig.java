package com.jd.newnethp.diag.front.center.service.patient.card.param;

import com.alibaba.fastjson.JSONObject;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-04-06 16:30
 */
public class CardSkuConfig {
    private String checkEl;

    private JSONObject skuItem;


    public String getCheckEl() {
        return checkEl;
    }

    public CardSkuConfig setCheckEl(String checkEl) {
        this.checkEl = checkEl;
        return this;
    }

    public JSONObject getSkuItem() {
        return skuItem;
    }

    public CardSkuConfig setSkuItem(JSONObject skuItem) {
        this.skuItem = skuItem;
        return this;
    }
}
