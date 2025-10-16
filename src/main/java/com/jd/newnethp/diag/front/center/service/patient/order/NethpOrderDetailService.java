package com.jd.newnethp.diag.front.center.service.patient.order;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ImDiagDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDetailDTO;

/**
 * 互医查询订单详情
 *
 * @author dihuaide
 * @date 2019-04-11 10:56
 */
public interface NethpOrderDetailService {
    /**
     * 根据订单号和用户pin查询订单详情-IM点击患者卡片
     * @param orderId 订单号
     * @param userPin 用户pin
     * @return        互医订单详情
     */
    ImDiagDetailDTO queryImDiagDetail(Long orderId,Long diagId, String userPin);

    /**
     * 患者待接诊页面，轮询根据订单id获取问诊单状态
     * @param orderId
     * @param pin
     * @return
     */
    int pollingQueryOrderStatusByOrderId(Long orderId, String pin);
}
