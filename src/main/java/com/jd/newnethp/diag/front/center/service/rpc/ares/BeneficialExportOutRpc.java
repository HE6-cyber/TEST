package com.jd.newnethp.diag.front.center.service.rpc.ares;

import java.util.Map;

/**
 * @Classname BeneficialExportOutRpc
 * @Description 阿瑞斯外部权益服务
 * @Date 2024/3/19 7:54 下午
 * @Created by xuheng
 */
public interface BeneficialExportOutRpc {

    /**
     * 查询权益是否可用
     * @param var1
     * @return
     */
    Boolean query(Map<String, Object> var1);

    /**
     * 冻结权限
     * @param request 请求参数的Map
     * @return 是否成功冻结的布尔值
     */
    Boolean freeze(Map<String, Object> request);
}
