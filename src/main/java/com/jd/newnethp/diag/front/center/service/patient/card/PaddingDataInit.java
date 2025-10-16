package com.jd.newnethp.diag.front.center.service.patient.card;

import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-04-06 16:38
 */
public interface PaddingDataInit {

    /**
     * 动态初始化数据
     */
    Object initData(ParamContext paramContext);
    /**
     * 获取执行优先级
     * @return
     */
    Integer executePriority();
    /**
     * 用于根据beanName获取bean，需与配置中第一个属性一致
     */
    String getKey();
}
