package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/7/1 20:31
 */
public interface DiagDetailExportRpc {
    /**
     * 根据问诊单号查询问诊详细信息
     * @param diagId
     * @param userPin
     * @return
     */
    DiagDetailDTO getNethpDiagDetailByDiagId(Long diagId,String userPin);
    /**
     * 根据订单号查询问诊详细信息
     * @param orderId
     * @param userPin
     * @return
     */
    DiagDetailDTO getNethpDiagDetailByOrderId(Long orderId, String userPin);
}
