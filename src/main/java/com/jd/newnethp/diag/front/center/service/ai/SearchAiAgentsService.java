package com.jd.newnethp.diag.front.center.service.ai;

import java.util.Map;

/**
 * 搜索ai智能体服务接口
 *
 * @author pengdeman
 */
public interface SearchAiAgentsService {

    /**
     * 获取科室列表搜索项
     * @param param 请求参数
     * @return 搜索项
     */
    Object getDepartmentListSearchItems(Map<String, Object> param);

    /**
     * 获取智能体搜索结果
     * @param param 搜索参数
     * @return 搜索结果
     */
    Object getAiAgentsSearchResult(Map<String, Object> param);
}
