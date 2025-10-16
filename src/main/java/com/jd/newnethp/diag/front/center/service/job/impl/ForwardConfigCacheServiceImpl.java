package com.jd.newnethp.diag.front.center.service.job.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.job.ForwardConfigCacheService;
import com.jd.newnethp.diag.front.center.service.job.domain.YfbGwConfig;
import com.jd.newnethp.diag.front.center.service.job.domain.YfbServiceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * jsf转发路由配置缓存job
 *
 * @author dupenglun
 * @date 2021-11-09 10:27
 */
@Slf4j
@Service
public class ForwardConfigCacheServiceImpl implements ForwardConfigCacheService {

    /**
     * Redis服务
     */
    @Resource
    private JimRedisService jimRedisService3342;

    /**
     * 路由配置key集合
     */
    private static final String ALL_SERVICE_KEY = "ALL_SERVICE_KEY";

    /**
     * 路由配置key集合
     */
    private static final String YFBCFG_PRE_SERVICE_KEY = "YFBCFG_PRE_SERVICE_KEY";

    /**
     * 路由配置key集合
     */
    private static final String DEFAULT_STATIC_CONFIG_KEY = "defaultStaticConfig";

    /**
     * 路由配置key集合
     */
    private static final String ROUTER_CONFIG_CACHE_KEY = "router_config_cache_";

    /**
     * 抽取白名单路由配置信息并存储
     * @return
     */
    @Override
    public Boolean saveConfigCache() {
        try {
            Set<String> allKeySet = jimRedisService3342.zRange(ALL_SERVICE_KEY, 0, -1);
            log.info("ForwardConfigCacheServiceImpl-->saveConfigCache,  allKeySet:{}", JsonUtil.toJSONString(allKeySet));
            //集合为空时，直接返回
            if (CollectionUtil.isEmpty(allKeySet)) {
                log.info("ForwardConfigCacheServiceImpl-->saveConfigCache, allKeySet isEmpty");
                return true;
            }
            for (String keySuffix : allKeySet) {
                if (StringUtil.isBlank(keySuffix)) {
                    continue;
                }
                //标准预发环境配置不需要处理
                if (DEFAULT_STATIC_CONFIG_KEY.equals(keySuffix)) {
                    continue;
                }
                String yfbConfigStr = jimRedisService3342.get(YFBCFG_PRE_SERVICE_KEY  + keySuffix);
                if (StringUtil.isBlank(yfbConfigStr)) {
                    log.info("ForwardConfigCacheServiceImpl-->saveConfigCache, yfbConfigStr isEmpty");
                    continue;
                }
                YfbGwConfig yfbGwConfig = JSONObject.parseObject(yfbConfigStr, YfbGwConfig.class);
                log.info("ForwardConfigCacheServiceImpl-->saveConfigCache, yfbGwConfig:{}", JsonUtil.toJSONString(yfbGwConfig));
                if (StringUtil.isBlank(yfbGwConfig.getUserPins()) || CollectionUtil.isEmpty(yfbGwConfig.getYfbServiceConfigs())) {
                    continue;
                }
                String[] userPins = yfbGwConfig.getUserPins().split(",");
                log.info("ForwardConfigCacheServiceImpl-->saveConfigCache, userPins:{}", JsonUtil.toJSONString(userPins));
                for (YfbServiceConfig yfbServiceConfig : yfbGwConfig.getYfbServiceConfigs()) {
                    if (!"/routerjson".equals(yfbServiceConfig.getPrefixStr())) {
                        continue;
                    }
                    if (StringUtil.isBlank(yfbServiceConfig.getGwconfig())) {
                        continue;
                    }
                    for (String userPin : userPins) {
                        log.info("ForwardConfigCacheServiceImpl-->saveConfigCache, cacheKey:{}", ROUTER_CONFIG_CACHE_KEY + userPin);
                        jimRedisService3342.setEx(ROUTER_CONFIG_CACHE_KEY + userPin, yfbServiceConfig.getGwconfig(), 5, TimeUnit.MINUTES);
                    }
                }
            }
        } catch (Exception e) {
            log.error("ForwardConfigCacheServiceImpl-->saveConfigCache is error", e);
            return false;
        }
        return true;
    }
}
