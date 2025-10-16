package com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * 组件执行bean
 * @author chenweixu3
 * @date 2023/3/22 4:42 PM
 **/
@Data
public class BeanConfig {

    /**
     * 执行bean
     */
    private String beanName;
    /**
     * 执行bean(faas)
     */
    private String faasBeanName;
    /**
     * 扩展参数
     */
    private JSONObject attr;

}