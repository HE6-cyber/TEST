package com.jd.newnethp.diag.front.center.service.patient.healthmanagement;

import com.jd.health.management.platform.employee.export.dto.AppOrderDetailDTO;
import com.jd.health.management.platform.employee.export.dto.UserRightInfoDTO;
import com.jd.health.management.platform.employee.export.dto.UserServiceInfoDTO;
import com.jd.health.management.platform.employee.export.param.OrderQueryParam;

import java.util.List;

/**
 * 健管-订单履约接口
 *
 * @author chenweixu3
 * @date 2021-06-03 15:27
 */
public interface OrderFulfilApiServiceRpc {

    List<UserServiceInfoDTO> queryServiceListByOrder(String userPin, Long orderId);

    List<UserRightInfoDTO> queryRightInfoListByOrder(String userPin, Long orderId);

    /**
     * 根据订单信息查询用户服务包&用户权益信息列表接口
     * @param queryParam
     * @return 由健管履约sku对应的用户服务包
     */
    AppOrderDetailDTO queryOrderDetailByOrder(OrderQueryParam queryParam);

}