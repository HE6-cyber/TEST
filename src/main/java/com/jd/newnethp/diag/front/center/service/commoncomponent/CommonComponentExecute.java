package com.jd.newnethp.diag.front.center.service.commoncomponent;


import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * 执行组件
 * @author zhangkai317
 * @Date 2023年01月30日
 * 公共执行组件
 */
public interface CommonComponentExecute<T extends ComponentBaseContext> {


    /**
     * 执行
     * @param componentBaseContext 上下文参数
     * @param componentExecuteParam 每个组件执行时参数
     */
    void execute(@NotNull(message = "上下文不能为空!") @Valid T componentBaseContext, ComponentExecuteParam componentExecuteParam);

}
