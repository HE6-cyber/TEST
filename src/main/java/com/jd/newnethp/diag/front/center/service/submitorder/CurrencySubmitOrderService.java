package com.jd.newnethp.diag.front.center.service.submitorder;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO;

/**
 * 通用提单
 * @author zhangkai317
 */
public interface CurrencySubmitOrderService {

    DiagOrderSubmitDTO submitOrder(DiagOrderParam diagOrderParam);
}
