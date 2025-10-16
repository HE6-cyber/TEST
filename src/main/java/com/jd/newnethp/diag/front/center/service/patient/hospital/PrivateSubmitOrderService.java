package com.jd.newnethp.diag.front.center.service.patient.hospital;

/**
 * 私域提单相关Service
 *
 * @author madekai
 * @date 2020-02-13 14:43
 */
public interface PrivateSubmitOrderService {

    /**
     * 私域提单-预约挂号校验
     *
     * @param pin   患者pin
     * @param start 预约开始时间
     * @param end   预约结束时间
     */
    void verifySubmitOrder(String pin, String start, String end);

}
