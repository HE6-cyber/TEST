package com.jd.newnethp.diag.front.center.service.patient.order;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FamilyCardOrderDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;

/**
 * 家庭医生服务
 *
 * @author zhaobaolin
 * @date 2019-06-12 14:24
 */
public interface FamilyDoctorService {

    /**
     * 订单详情页
     * @param orderId
     * @param channel
     * @return
     */
    FamilyCardOrderDetailDTO familyDoctorOrderDetail(Long orderId, Integer channel, String userPin, DiagDetailDTO diagDetailDTO);

    /**
     * 支持京练订单详情，兼容familyDoctorOrderDetail
     * @param orderId
     * @param channel
     * @param userPin
     * @return
     */
    FamilyCardOrderDetailDTO familyDoctorOrderDetailV2(Long orderId, Integer channel, String userPin);
}
