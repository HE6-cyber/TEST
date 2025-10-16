package com.jd.newnethp.diag.front.center.service.patient.inspection.rpc;

import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDTO;

/**
 * 请填写类的描述
 *
 * @author anyongcong
 * @date 2025-09-10 10:37
 */
public interface BpDrugDetailInfoRpc {


    /**
     * 根据药品id查询药品详情
     * @param drugId
     * @return
     */
    DrugDTO queryDrugDetailById(Long drugId);
}
