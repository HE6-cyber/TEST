package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc;

import com.jd.newnethp.diag.review.center.export.dto.NewUserTagDTO;

/**
 * 订单权益检验
 *
 * @author pengdeman
 */
public interface OrderRightsExportRpc {

    /**
     * 判断是否是新用户
     *
     * @param userPin 用户pin
     * @param source
     * @return 判断新用户业务返回
     */
    @Deprecated
    NewUserTagDTO whetherNewUser(String userPin, Integer source);

    /**
     * 判断是否新用户
     * @param userPin
     * @return
     */
    Boolean isNewUser(String userPin);

}
