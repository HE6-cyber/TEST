package com.jd.newnethp.diag.front.center.service.messageframe.service;

/**
 * 查询问诊单数据，为message单独写，后续号迁移
 *
 * @author liujiangshan1
 * @date 2021-11-03 21:26
 */
public interface DiagOrderDataService  {

    /**
     * 根据问诊单id查询 患者是否已购药
     *
     * @param diagId of type Long
     * @return Boolean
     */
    Boolean whetherPurchaseDrug(Long diagId);
}
