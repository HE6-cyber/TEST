package com.jd.newnethp.diag.front.center.service.job;

/**
 * jsf转发路由配置缓存job
 *
 * @author dupenglun
 * @date 2021-11-09 10:16
 */
public interface ForwardConfigCacheService {

    /**
     * 抽取白名单路由配置信息并存储
     * @return
     */
    Boolean saveConfigCache();
}
