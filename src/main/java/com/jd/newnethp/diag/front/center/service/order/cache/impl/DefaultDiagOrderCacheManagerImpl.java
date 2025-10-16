package com.jd.newnethp.diag.front.center.service.order.cache.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.order.cache.CacheContext;
import com.jd.newnethp.diag.front.center.service.order.cache.CacheTypeEnum;
import com.jd.newnethp.diag.front.center.service.order.cache.DiagOrderCacheManager;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 默认通用订单缓存管理器
 *
 * @author yinqikuo
 * @date 2021-01-16 16:07
 */
@Service
public class DefaultDiagOrderCacheManagerImpl implements DiagOrderCacheManager {

    /**
     * 日志服务
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * Redis服务
     */
    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 缓存订单
     *
     * @param cacheContext
     * @return
     */
    @Override
    public Boolean cacheOrder(CacheContext cacheContext) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->cacheOrder, cacheContext={}", JsonUtil.toJSONString(cacheContext));

        validateCacheContext(cacheContext);
        String data = JsonUtil.toJSONStringWithDateFormat(cacheContext.getOrderData());
        String cacheKey = getCacheKey(cacheContext.getCacheTypeEnum(), cacheContext.getUserPin());
        jimRedisService.set(cacheKey, data);

        logger.info("DefaultDiagOrderCacheManagerImpl-->cacheOrder, 已缓存");
        return Boolean.TRUE;
    }

    /**
     * 根据业务场景缓存订单
     * 以 businessScene 为 field hash 存储
     *
     * @param cacheContext
     * @param businessScene
     * @return
     */
    @Override
    public Boolean cacheOrderByBusinessScene(CacheContext cacheContext, Integer businessScene) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->cacheOrderByBusinessScene, cacheContext={}, businessScene={}", JsonUtil.toJSONString(cacheContext), businessScene);

        validateCacheContext(cacheContext);

        if (businessScene == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String data = JsonUtil.toJSONStringWithDateFormat(cacheContext.getOrderData());
        String cacheKey = getCacheKey(cacheContext.getCacheTypeEnum(), cacheContext.getUserPin());
        jimRedisService.hSet(cacheKey, String.valueOf(businessScene), data);

        logger.info("DefaultDiagOrderCacheManagerImpl-->cacheOrderByBusinessScene, 已缓存");
        return Boolean.TRUE;
    }

    /**
     * 移除缓存订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @return
     */
    @Override
    public Boolean removeCacheOrder(CacheTypeEnum cacheTypeEnum, String userPin) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->removeCacheOrder, cacheTypeEnum={}, userPin={}", cacheTypeEnum, userPin);

        if (cacheTypeEnum == null || StringUtil.isBlank(userPin)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String cacheKey = getCacheKey(cacheTypeEnum, userPin);
        jimRedisService.del(cacheKey);

        logger.info("DefaultDiagOrderCacheManagerImpl-->removeCacheOrder, 已移除缓存");
        return Boolean.TRUE;
    }

    /**
     * 根据业务场景移除缓存订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @param businessScene
     * @return
     */
    @Override
    public Boolean removeCacheOrderByBusinessScene(CacheTypeEnum cacheTypeEnum, String userPin, Integer businessScene) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->removeCacheOrderByBusinessScene, cacheTypeEnum={}, userPin={}, businessScene={}", cacheTypeEnum, userPin, businessScene);

        if (cacheTypeEnum == null || StringUtil.isBlank(userPin) || businessScene == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String cacheKey = getCacheKey(cacheTypeEnum, userPin);
        jimRedisService.hDel(cacheKey, String.valueOf(businessScene));

        logger.info("DefaultDiagOrderCacheManagerImpl-->removeCacheOrderByBusinessScene, 已移除缓存");
        return Boolean.TRUE;
    }

    /**
     * 获取订单列表
     *
     * @param cacheTypeEnum
     * @param userPin
     * @param clazz
     * @return
     */
    @Override
    public <T> List<T> getOrderList(CacheTypeEnum cacheTypeEnum, String userPin, Class<T> clazz) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->getOrderList, cacheTypeEnum={}, userPin={}", cacheTypeEnum, userPin);

        if (cacheTypeEnum == null || StringUtil.isBlank(userPin)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String cacheKey = getCacheKey(cacheTypeEnum, userPin);
        String data = jimRedisService.get(cacheKey);
        List<T> orderList = JsonUtil.parseArray(data, clazz);

        logger.info("DefaultDiagOrderCacheManagerImpl-->getOrderList, orderList={}", data);
        return orderList;
    }

    /**
     * 获取单个订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @param clazz
     * @return
     */
    @Override
    public <T> T getSingleOrder(CacheTypeEnum cacheTypeEnum, String userPin, Class<T> clazz) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->getSingleOrder, cacheTypeEnum={}, userPin={}", cacheTypeEnum, userPin);

        if (cacheTypeEnum == null || StringUtil.isBlank(userPin)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String cacheKey = getCacheKey(cacheTypeEnum, userPin);
        String data = jimRedisService.get(cacheKey);
        T order = JsonUtil.parseObject(data, clazz);

        logger.info("DefaultDiagOrderCacheManagerImpl-->getSingleOrder, order={}", data);
        return order;
    }

    /**
     * 根据业务场景获取订单列表
     *
     * @param cacheTypeEnum
     * @param userPin
     * @param businessScene
     * @param clazz
     * @return
     */
    @Override
    public <T> List<T> getOrderListByBusinessScene(CacheTypeEnum cacheTypeEnum, String userPin, Integer businessScene, Class<T> clazz) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->getOrderListByBusinessScene, cacheTypeEnum={}, userPin={}, businessScene={}", cacheTypeEnum, userPin, businessScene);

        if (cacheTypeEnum == null || StringUtil.isBlank(userPin) || businessScene == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String cacheKey = getCacheKey(cacheTypeEnum, userPin);
        String data = jimRedisService.hGet(cacheKey, String.valueOf(businessScene));
        List<T> orderList = JsonUtil.parseArray(data, clazz);

        logger.info("DefaultDiagOrderCacheManagerImpl-->getOrderListByBusinessScene, orderList={}", data);
        return orderList;
    }

    /**
     * 根据业务场景获取单个订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @param businessScene
     * @param clazz
     * @return
     */
    @Override
    public <T> T getSingleOrderByBusinessScene(CacheTypeEnum cacheTypeEnum, String userPin, Integer businessScene, Class<T> clazz) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->getSingleOrderByBusinessScene, cacheTypeEnum={}, userPin={}, businessScene={}", cacheTypeEnum, userPin, businessScene);

        if (cacheTypeEnum == null || StringUtil.isBlank(userPin) || businessScene == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String cacheKey = getCacheKey(cacheTypeEnum, userPin);
        String data = jimRedisService.hGet(cacheKey, String.valueOf(businessScene));
        T order = JsonUtil.parseObject(data, clazz);

        logger.info("DefaultDiagOrderCacheManagerImpl-->getSingleOrderByBusinessScene, order={}", data);
        return order;
    }

    /**
     * 是否存在订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @return
     */
    @Override
    public Boolean existOrder(CacheTypeEnum cacheTypeEnum, String userPin) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->existOrder, cacheTypeEnum={}, userPin={}", cacheTypeEnum, userPin);

        if (cacheTypeEnum == null || StringUtil.isBlank(userPin)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String cacheKey = getCacheKey(cacheTypeEnum, userPin);
        boolean existOrder = jimRedisService.exsits(cacheKey);

        logger.info("DefaultDiagOrderCacheManagerImpl-->existOrder, existOrder={}", existOrder);
        return existOrder;
    }

    /**
     * 是否存在指定业务场景的订单
     *
     * @param cacheTypeEnum
     * @param userPin
     * @param businessScene
     * @return
     */
    @Override
    public Boolean existOrderByBusinessScene(CacheTypeEnum cacheTypeEnum, String userPin, Integer businessScene) {
        logger.info("DefaultDiagOrderCacheManagerImpl-->existOrderByBusinessScene, cacheTypeEnum={}, userPin={}, businessScene={}", cacheTypeEnum, userPin, businessScene);

        if (cacheTypeEnum == null || StringUtil.isBlank(userPin) || businessScene == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String cacheKey = getCacheKey(cacheTypeEnum, userPin);
        String existOrderData = jimRedisService.hGet(cacheKey, String.valueOf(businessScene));
        //底层没有提供 hash hExist 方法，临时判断是否存在方案
        boolean existOrder = StringUtil.isNoneBlank(existOrderData);

        logger.info("DefaultDiagOrderCacheManagerImpl-->existOrderByBusinessScene, existOrder={}", existOrder);
        return existOrder;
    }
}
