package com.jd.newnethp.diag.front.center.service.patient.order;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO;

/**
 * 交易系统通用下单服务
 *
 * @author yinqikuo
 * @date 2020-10-20 18:41
 */
public interface DiagOrderService {
    /**
     * 交易通用下单
     *
     * @param diagOrderParam
     * @return
     */
    DiagOrderSubmitDTO submitOrder(DiagOrderParam diagOrderParam);


    /**
     * 大药房提单
     * @param drugDiagOrderParamDTO
     * @return
     */
    DrugDiagOrderResultDTO drugDiagSubmitOrder(DrugDiagOrderParamDTO drugDiagOrderParamDTO);



}
