package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;

/**
 * 订单详情服务
 * author zhangshaodi
 *
 * @date 2022/12/26 15:13
 */
public interface OrderDetailServiceUnit {

    /**
     * 组装相关业务数据
     * @param orderDetailContextDTO
     */
    void buildOrderDetailInfo(OrderDetailContextDTO orderDetailContextDTO);
}
