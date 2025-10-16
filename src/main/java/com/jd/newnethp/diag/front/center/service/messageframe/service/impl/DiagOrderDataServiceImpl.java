package com.jd.newnethp.diag.front.center.service.messageframe.service.impl;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.service.messageframe.service.DiagOrderDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2021-11-03 21:28
 */
@Service
public class DiagOrderDataServiceImpl implements DiagOrderDataService {
    /**
     * 日志
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 问诊单 是否购药缓存 此key是与大数据约定的key（大数据计算，我们通过此key取数据） redis实例是 jim://3050993161526624241/6335 %s 问诊单号
     */
    public static final String CACHE_KEY_WHETHER_PURCHASE_DRUG = "nhp-review-purchasedrug-%s";
    /**
     * redis服务
     */
    @Resource
    private JimRedisService jimRedisService6335;

    @Override
    public Boolean whetherPurchaseDrug(Long diagId) {
        String cacheKey = String.format(CACHE_KEY_WHETHER_PURCHASE_DRUG, diagId);
        boolean keyExist = jimRedisService6335.exsits(cacheKey);
        logger.info("DiagInfoRemoteServiceImpl-->whetherPurchaseDrug,diagId:{},purchaseDrug:{}", diagId, keyExist);
        return keyExist;
    }
}
