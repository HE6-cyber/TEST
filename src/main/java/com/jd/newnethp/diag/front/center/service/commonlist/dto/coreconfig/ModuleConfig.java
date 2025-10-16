package com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig;

import lombok.Data;

import java.util.List;

/**
 * 模块配置父类
 * @author chenweixu3
 * @date 2023/3/22 8:01 PM
 **/
@Data
public class ModuleConfig {

    /**
     * 参数校验模块
     */
    private List<ModuleCheckConfig> moduleCheckConfigList;
    /**
     * 查询模块
     */
    private List<ModuleQueryConfig> moduleQueryConfigList;
    /**
     * 组件执行超时时间
     */
    private Long executeTimeOut;

}