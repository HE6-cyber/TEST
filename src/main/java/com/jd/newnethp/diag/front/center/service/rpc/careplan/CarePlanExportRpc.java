package com.jd.newnethp.diag.front.center.service.rpc.careplan;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jdh.user.front.jsf.export.dto.ClientInfo;
import com.jdh.user.front.jsf.export.dto.GenerateCarePlanParamDTO;

public interface CarePlanExportRpc {

    /**
     * 生成就医规划
     * @param userpin
     * @param queryCondition
     * @param queryType
     * @return
     */
    Long generateCarePlan(String userpin,String queryCondition,Integer queryType);


}
