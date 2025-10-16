package com.jd.newnethp.diag.front.center.service.commoncomponent.dependency;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 拓扑排序，依赖解析
 * @author songyuntong1
 * @date 2023-01-05 21:46
 */
public interface DependencyResolutionService {

    /**
     * 传入需要执行的beans,获取所有需要执行bean构成的二维数组,list元素set内元素可并行执行,list元素按照顺序串行执行
     * @param nodes 需要处理的bean,必传
     * @param businessModuleEnum 业务模块,必传
     * @return
     */
    List<Set<BeanDependencyNode>> generateDependencyGraph(@NotEmpty(message = "需要解析的bean集合不可为空") @Valid List<BeanDependencyNode> nodes, @NotNull @Valid BusinessModuleEnum businessModuleEnum);

    /**
     * 构建入参bean列表所依赖bean的执行图(排除入参的bean，但是如果入参bean之间有依赖的话，被依赖的不会被排除)
     * @param nodes 需要处理的bean,必传
     * @param businessModuleEnum 业务模块,必传
     * @return
     */
    @Deprecated
    List<Set<BeanDependencyNode>> generateDependencyGraphSafeExcludeParam(List<BeanDependencyNode> nodes, BusinessModuleEnum businessModuleEnum);

    /**
     * 构建入参bean列表所依赖bean的执行图(排除入参的bean，但是如果入参bean之间有依赖的话，被依赖的bean也会被排除)
     * @param nodes 需要处理的bean,必传
     * @param businessModuleEnum 业务模块,必传
     */
    @Deprecated
    List<Set<BeanDependencyNode>> generateDependencyGraphAllExcludeParam(List<BeanDependencyNode> nodes, BusinessModuleEnum businessModuleEnum);

    /**
     * 对外提供排序的能力(不需要配置导入),只需要告诉依赖关系就可以生成依赖图
     * @param referenceMap 依赖关系
     * @return
     */
    List<Set<String>> businessTopologicalSort(Map<String, Set<String>> referenceMap);

    /**
     * 对外提供排序的能力(不需要配置导入),只需要告诉依赖关系就可以生成依赖图
     * @param nodes 依赖关系放在BeanDependencyNode中的dependencyNodes
     * @return
     */
    List<Set<BeanDependencyNode>> businessTopologicalSort(List<BeanDependencyNode> nodes);





}
