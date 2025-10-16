package com.jd.newnethp.diag.front.center.service.patient.order;

/**
 * 用户订单 关系服务
 *
 * @author liujiangshan1
 * @date 2022-07-08 20:11
 */
public interface UserOrderRelation {

    /**
     * 查询最近用户下单一级科室
     * @param userPin
     * @return
     */
    Long getRecentFirstDeptId(String userPin);
}
