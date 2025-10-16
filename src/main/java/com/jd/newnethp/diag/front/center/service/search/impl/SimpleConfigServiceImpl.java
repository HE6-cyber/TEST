package com.jd.newnethp.diag.front.center.service.search.impl;

import com.jd.jim.cli.Cluster;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.logging.rxlog.UniqRequestIdGen;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.search.SimpleConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.dao.SimpleConfigDao;
import com.jd.newnethp.diag.front.center.service.search.SimpleConfigService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;


/**
 * 搜索条件配置Service接口实现
 *
 * @author zhangyafeng1
 * @date 2024-08-08 00:08
 */
@Service
public class SimpleConfigServiceImpl implements SimpleConfigService {
    /**
     * logger
     */

    private static Logger logger = LogUtil.getLogger(SimpleConfigServiceImpl.class);

    @Autowired
    private SimpleConfigDao simpleConfigDao;
    @Autowired
    @Qualifier("jimClientMain")
    private Cluster jimClientMain;
    @Autowired
    private RedisLock redisLock;
    @Value("${ducc-env}")
    private String env;
    @Autowired
    private DuccUtil duccUtil;

    /**
     * 按configId查询搜索条件配置
     * @param configId
     * @return
     */
    @Override
    public SimpleConfig queryByConfigId(Long configId) {
        String cacheKey = "CacheKey:SimpleConfig:id:" + configId;
        String cacheValue = jimClientMain.get(cacheKey);
        if (StringUtil.isNotBlank(cacheValue) && !Objects.equals(cacheValue, "null")) {
            SimpleConfig config = JsonUtil.parseObject(cacheValue, SimpleConfig.class);
            return config;
        }
        String lockKey = "LockKey:SimpleConfig:id:" + configId;
        String requestId = UniqRequestIdGen.generateReqId();
        boolean locked = redisLock.tryLockWithRetry(lockKey, requestId, 10, TimeUnit.SECONDS, 1, 20);
        if (locked) {
            try {
                cacheValue = jimClientMain.get(cacheKey);
                if (StringUtil.isNotBlank(cacheValue)) {
                    SimpleConfig config = JsonUtil.parseObject(cacheValue, SimpleConfig.class);
                    return config;
                }
                SimpleConfig config = simpleConfigDao.selectByConfigId(configId, env);
                if (Objects.nonNull(config)) {
                    Integer cache_time  = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM,"simple_config_cache_time",300);
                    jimClientMain.setEx(cacheKey, JsonUtil.toJSONString(config), cache_time, TimeUnit.SECONDS);
                }
                return config;
            }finally {
                redisLock.unLock(lockKey,requestId);
            }
        }
        // 没有获取到锁，再查一遍缓存
        cacheValue = jimClientMain.get(cacheKey);
        if (StringUtil.isNotBlank(cacheValue) && !Objects.equals(cacheValue, "null")) {
            SimpleConfig config = JsonUtil.parseObject(cacheValue, SimpleConfig.class);
            return config;
        }
        return null;
    }
}
