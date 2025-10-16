package com.jd.newnethp.diag.front.center.service.commonlist.modulequery;

import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;

/**
 * 列表数据查询
 * @author chenweixu3
 * @date 2023/3/22 5:19 PM
 */
public interface ListDataQuerier {

    /**
     * 列表数据查询
     * @param beanConfig 当前执行bean配置
     * @param context 上下文
     */
    void ListDataQuery(BeanConfig beanConfig, ListBaseContext context);

}