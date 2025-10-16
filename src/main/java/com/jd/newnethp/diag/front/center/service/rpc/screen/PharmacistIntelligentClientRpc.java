package com.jd.newnethp.diag.front.center.service.rpc.screen;


import com.jdh.nethp.doctor.diag.client.pharmacistintelligentanster.dto.DrugScaleInfoDTO;
import com.jdh.nethp.doctor.diag.client.pharmacistintelligentanster.param.QueryDrugParam;

import java.util.List;

/**
 * 药品通用名查询量表
 */
public interface PharmacistIntelligentClientRpc {


    /**
     * 根据药品通用名查询
     * @param param
     * @return
     */
    List<DrugScaleInfoDTO> queryDrugScaleInfo(QueryDrugParam param);

}
