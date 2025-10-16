package com.jd.newnethp.diag.front.center.service.order.cache;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;

import java.util.List;

/**
 * 通用订单缓存管理器
 *
 * @author yinqikuo
 * @date 2021-01-16 15:36
 */
public interface DiagOrderCacheManager {

    /**
     * 缓存订单
     *
     * @param cacheContext
     * @return
     */
    Boolean cacheOrder(CacheContext cacheContext);

    /**
     * 根据业务场景缓存订单
     * 以 businessScene 为 field hash 存储
     *
     * @param cacheContext
     * @param businessScene
     * @return
     */
    Boolean cacheOrderByBusinessScene(CacheContext cacheContext, Integer businessScene);

    /**
     * 移除缓存订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @return
     */
    Boolean removeCacheOrder(CacheTypeEnum cacheTypeEnum, String userPin);

    /**
     * 根据业务场景移除缓存订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @param businessScene
     * @return
     */
    Boolean removeCacheOrderByBusinessScene(CacheTypeEnum cacheTypeEnum, String userPin, Integer businessScene);

    /**
     * 获取订单列表
     *
     * @param cacheTypeEnum
     * @param userPin
     * @return
     */
    <T> List<T> getOrderList(CacheTypeEnum cacheTypeEnum, String userPin, Class<T> clazz);

    /**
     * 获取单个订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @return
     */
    <T> T getSingleOrder(CacheTypeEnum cacheTypeEnum, String userPin, Class<T> clazz);

    /**
     * 根据业务场景获取订单列表
     *
     * @param cacheTypeEnum
     * @param userPin
     * @return
     */
    <T> List<T> getOrderListByBusinessScene(CacheTypeEnum cacheTypeEnum, String userPin, Integer businessScene, Class<T> clazz);

    /**
     * 根据业务场景获取单个订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @return
     */
    <T> T getSingleOrderByBusinessScene(CacheTypeEnum cacheTypeEnum, String userPin, Integer businessScene, Class<T> clazz);

    /**
     * 是否存在订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @return
     */
    Boolean existOrder(CacheTypeEnum cacheTypeEnum, String userPin);

    /**
     * 是否存在指定业务场景的订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @param businessScene
     * @return
     */
    Boolean existOrderByBusinessScene(CacheTypeEnum cacheTypeEnum, String userPin, Integer businessScene);

    /**
     * 获取缓存 KEY
     *
     * @param cacheTypeEnum
     * @param userPin
     * @return
     */
    default String getCacheKey(CacheTypeEnum cacheTypeEnum, String userPin) {
        return String.format("%s:%s:%s", RedisConstant.DIAG_ORDER_CACHE_KEY_PREFIX, cacheTypeEnum, userPin);
    }

    /**
     * 校验缓存上下文
     *
     * @param cacheContext
     */
    default void validateCacheContext(CacheContext cacheContext) {
        if (cacheContext == null || cacheContext.getCacheTypeEnum() == null || StringUtil.isBlank(cacheContext.getUserPin())) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
    }
}
