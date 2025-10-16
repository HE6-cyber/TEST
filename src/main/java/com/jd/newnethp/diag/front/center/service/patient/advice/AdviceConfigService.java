package com.jd.newnethp.diag.front.center.service.patient.advice;

import java.util.List;
import java.util.Map;

/**
 * 商品推荐配置接口
 *
 * @author zhangyafeng1
 * @date 2022-10-18 01:20
 */
public interface AdviceConfigService {
    /**
     * 查询咚咚客服转接插件信息
     * @param drugskuId
     * @param pageFrom
     * @return
     */
    List<Map<String, Object>> queryDdKeFuTransferPlugin(String drugskuId, String pageFrom);

}
