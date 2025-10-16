package com.jd.newnethp.diag.front.center.service.patient.card.param;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-04-06 16:29
 */
public class CardConfig {
    /**
     * 初始化结果
     */
    private List<String> initData;


    private List<CardSkuConfig> skuList;

    public List<String> getInitData() {
        return initData;
    }

    public CardConfig setInitData(List<String> initData) {
        this.initData = initData;
        return this;
    }

    public List<CardSkuConfig> getSkuList() {
        return skuList;
    }

    public CardConfig setSkuList(List<CardSkuConfig> skuList) {
        this.skuList = skuList;
        return this;
    }
}
