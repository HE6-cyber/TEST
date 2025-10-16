package com.jd.newnethp.diag.front.center.service.rpc.laputa;

import com.jdh.laputa.biz.client.dto.MedicationHistoryDTO;
import com.jdh.laputa.biz.client.res.MedicationHistoryReq;

import java.util.List;

/**
 * 查询用户历史购药信息RPC
 * @author pengdeman
 */
public interface LaputaBaseServiceRpc {

    /**
     * 查询历史药品信息
     * @param medicationHistoryReq
     * @return
     */
    List<MedicationHistoryDTO> queryMedicationHistoryList(MedicationHistoryReq medicationHistoryReq);

}