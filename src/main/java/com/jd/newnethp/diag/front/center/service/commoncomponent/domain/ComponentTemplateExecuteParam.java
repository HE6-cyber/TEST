package com.jd.newnethp.diag.front.center.service.commoncomponent.domain;

import com.jd.newnethp.diag.front.center.service.commoncomponent.ComponentBaseContext;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Set;

/**
 * 基础组件执行模板入参
 * @author zhangkai317
 * @data 2023年03月01日
 * @param <T>
 */
@Getter
@SuperBuilder
public class ComponentTemplateExecuteParam<T extends ComponentBaseContext> {
    /**
     * 依赖分组
     */
    private final List<Set<BeanDependencyNode>> executeBeanGroups;

    /**
     * 组件上下文数据
     */
    private final T componentBaseContext;
}
