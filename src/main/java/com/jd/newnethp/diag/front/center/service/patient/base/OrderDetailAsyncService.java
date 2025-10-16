package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import java.util.concurrent.Future;

/**
 * 异步查询订单详情
 * author zhangshaodi
 *
 * @date 2022/12/26 14:49
 */
public interface OrderDetailAsyncService {

    /**
     * 组装订单详情相关业务数据
     * @param orderDetailContextDTO
     * @return
     */
    Future<Boolean> queryOrderDetailScheduling(String module,OrderDetailContextDTO orderDetailContextDTO);
}
