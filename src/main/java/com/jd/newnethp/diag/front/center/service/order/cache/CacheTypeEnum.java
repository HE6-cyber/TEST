package com.jd.newnethp.diag.front.center.service.order.cache;

/**
 * 订单缓存业务类型枚举
 * 用作缓存业务 KEY 构成的一部分："front:diag:order:" + CacheTypeEnum + ":" + userPin
 *
 * @author yinqikuo
 * @date 2021-01-16 15:47
 */
public enum CacheTypeEnum {
    /**
     * 未结束订单
     */
    UnFinishedOrder,
}
