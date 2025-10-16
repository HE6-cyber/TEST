package com.jd.newnethp.diag.front.center.service.businesssource;

import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;

import java.util.Map;

/**
 * 业务来源信息查询
 * @author pengdeman
 * @date 2024-03-01 16:34
 */
public interface BusinessSourceService {

    /**
     * 查询业务来源关联信息
     * ducc配置key：businessSourceMappingInfo
     * @param param 查询业务来源关联信息的参数
     * @return 业务来源关联信息的结果
     */
    Map<String, Object> queryBusinessSourceMappingInfo(QueryBusinessSourceMappingInfoParam param);

}
