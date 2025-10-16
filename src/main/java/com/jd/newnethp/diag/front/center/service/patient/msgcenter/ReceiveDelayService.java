package com.jd.newnethp.diag.front.center.service.patient.msgcenter;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.message.dto.DelayInfoDTO;

/**
 * Description: 接收处理延迟队列消息
 *
 * @author 黄帅
 * @date 2021-01-15 17:11
 */
public interface ReceiveDelayService {

    /**
     * 接收补充档案延迟消息
     *
     * @param delayInfoDTO
     * @return
     */
    Boolean freezeChangeDelay(DelayInfoDTO delayInfoDTO);

    /**
     * 复诊续方合规临时大药房提交问诊单接口--延迟消息补偿下单
     * @param drugDiagOrderParamDTO
     * @return
     */
    Boolean drugDiagSubmitOrderDelay(DrugDiagOrderParamDTO drugDiagOrderParamDTO);


}
