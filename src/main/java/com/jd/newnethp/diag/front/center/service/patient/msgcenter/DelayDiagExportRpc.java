package com.jd.newnethp.diag.front.center.service.patient.msgcenter;

import com.jd.medicine.b2c.delayqueue.export.dto.DelayMessageDTO;
import com.jd.newnethp.in.diag.export.delaydiag.dto.DelayDiagDTO;

/**
 * 延诊--rpc
 *
 * @author liudehui1
 * @date 2019-10-22 18:22
 */
public interface DelayDiagExportRpc {

    /**
     * push
     * @param delayMessageDTO
     * @return
     */
    Boolean push(DelayMessageDTO delayMessageDTO);


    /**
     * 查询最新延诊信息
     *
     * @param userPin 用户pin
     * @param diagId  问诊id
     */
    DelayDiagDTO queryNewDelayDiag(String userPin, String doctorPin, Long diagId);
}
