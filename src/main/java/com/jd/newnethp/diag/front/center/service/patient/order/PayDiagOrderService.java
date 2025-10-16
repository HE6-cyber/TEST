package com.jd.newnethp.diag.front.center.service.patient.order;


import java.util.List;
import java.util.Map;

/**
 * 获取支付链接内部服务
 *
 * @author mengfei6
 * @date 2019/4/23 12:49
 */
public interface PayDiagOrderService {

    /**
     * 获取 支付成功页描述
     *
     * @param userPin 用户pin
     * @param orderId 订单
     * @param diagId 问诊单号
     * @return 描述信息
     */
    List<Map> getPaySuccessDescription(String userPin, Long orderId, Long diagId);
}
