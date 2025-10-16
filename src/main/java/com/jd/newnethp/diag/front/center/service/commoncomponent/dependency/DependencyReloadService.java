package com.jd.newnethp.diag.front.center.service.commoncomponent.dependency;

/**
 * 依赖关系更新服务
 * @author songyuntong1
 * @date 2023-02-01 20:30
 */
public interface DependencyReloadService {
    /**
     * 配置加载(启动或者配置更新重载)
     * @param dependencyConfig
     */
    void reload(String dependencyConfig,BusinessModuleEnum businessModuleEnum);

}
