package com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser;

import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;

/**
 * 列表数据加工接口
 * P : 原始数据
 * R : 加工对象
 * 规范一个行为供模板调用
 * 1. 多结果列表进行加工（禁止对列表数据行数进行操作，也就是add、delete操作）
 *
 * @author chenweixu3
 * @date 2023/3/10 11:01 AM
 **/
public interface ListDataProcess {

    /**
     * 数据加工
     * @param queryBean 当前执行bean属于哪个query组件
     * @param beanConfig 当前执行bean配置
     * @param context 列表上下文参数
     * @throws Exception
     */
    void process(String queryBean, BeanConfig beanConfig, ListBaseContext context) throws Exception;

}