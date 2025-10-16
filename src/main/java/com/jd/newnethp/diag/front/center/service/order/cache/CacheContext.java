package com.jd.newnethp.diag.front.center.service.order.cache;

/**
 * 缓存信息上下文
 *
 * @author yinqikuo
 * @date 2021-01-16 16:25
 */
public class CacheContext<T> {
    /**
     * 订单缓存业务类型
     */
    private CacheTypeEnum cacheTypeEnum;

    /**
     * 用户 PIN
     */
    private String userPin;

    /**
     * 订单数据
     */
    T orderData;

    public CacheTypeEnum getCacheTypeEnum() {
        return cacheTypeEnum;
    }

    public void setCacheTypeEnum(CacheTypeEnum cacheTypeEnum) {
        this.cacheTypeEnum = cacheTypeEnum;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public T getOrderData() {
        return orderData;
    }

    public void setOrderData(T orderData) {
        this.orderData = orderData;
    }
}
