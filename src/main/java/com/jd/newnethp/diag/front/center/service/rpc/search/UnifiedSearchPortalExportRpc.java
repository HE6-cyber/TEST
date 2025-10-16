package com.jd.newnethp.diag.front.center.service.rpc.search;

import java.util.Map;

/**
 * 推荐医生RPC
 *
 * @author pengdeman
 */
public interface UnifiedSearchPortalExportRpc {

    /**
     * 搜索推荐医生id
     * 接口文档：https://joyspace.jd.com/pages/pI55WPQAPtX8poor123m
     *
     * @param sceneCode 场景code
     * @param paramMap 接口参数
     * @return 搜索推荐医生id信息
     */
    Map<String, Object> search(String sceneCode, Map<String, Object> paramMap);
}
