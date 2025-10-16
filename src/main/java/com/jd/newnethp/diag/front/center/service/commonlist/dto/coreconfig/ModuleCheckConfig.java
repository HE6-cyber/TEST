package com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig;

import lombok.Data;

import java.util.List;

/**
 * 参数校验模块配置
 * @author chenweixu3
 * @date 2023/3/21 9:23 PM
 **/
@Data
public class ModuleCheckConfig {

    /**
     * 执行bean
     */
    private BeanConfig bean;
    /**
     * 校验配置项
     */
    private List<CheckConfig> checkList;

}