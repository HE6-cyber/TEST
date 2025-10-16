package com.jd.newnethp.diag.front.center.service.commoncomponent.dependency;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.Map;
import java.util.Set;

/**
 * 执行bean节点
 * @author songyuntong1
 * @date 2023-02-08 10:12
 */
@Builder
@Getter
@AllArgsConstructor
public class BeanDependencyNode {

    /**
     * 当前bean节点
     */
    private String node;
    /**
     * 如果是虚拟bean,虚拟bean的执行节点
     */
    private String functionId;
    /**
     * 依赖的node
     */
    private Set<BeanDependencyNode> dependencyNodes;
    /**
     * 节点上下文信息
     */
    private Map<String,Object> nodeContext;

}
