package com.jd.newnethp.diag.front.center.service.vega;

import java.util.Map;

/**
 * vega服务
 *
 * @author zhaobaolin1
 * @date 2023-01-05 3:15 下午
 **/
public interface VegaService {

    Object getData(String beanName, Map param);

    /**
     * 执行函数脚本
     *
     * @param scriptName 函数名称
     * @param param 所需要的参数
     * @return
     */
    Object executeScript(String scriptName, Map<String, Object> param);
}
