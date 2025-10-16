package com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig;

import lombok.Data;

import java.util.List;

/**
 * 列表数据查询模块配置
 * @author chenweixu3
 * @date 2023/3/22 4:49 PM
 **/
@Data
public class ModuleQueryConfig {

    /**
     * 执行bean
     */
    private BeanConfig bean;
    /**
     * 数据加工组件二维数组
     */
    private List<List<BeanConfig>> processorList;
    /**
     * 结果集合并排序
     */
    private Integer mergeOrder;

}