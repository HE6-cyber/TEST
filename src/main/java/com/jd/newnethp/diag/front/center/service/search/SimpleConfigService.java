package com.jd.newnethp.diag.front.center.service.search;


import com.jd.newnethp.diag.front.center.common.domain.search.SimpleConfig;

/**
 * 搜索条件配置Service接口
 *
 * @author zhangyafeng1
 * @date 2024-08-08 00:01
 */
public interface SimpleConfigService {

    /**
     * 按configId查询搜索条件配置
     * @param configId
     * @return
     */
    SimpleConfig queryByConfigId(Long configId);
}
