package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.health.medical.examination.export.dto.CheckGroupDTO;
import com.jd.health.medical.examination.export.param.QueryCheckGroupSkuParam;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2021-03-25 14:50
 */
public interface MedicalConsumptionRpc {
    /**
     * 查看检验单服务是否有货
     * @param queryCheckGroupSkuParam
     * @return
     */
    List<CheckGroupDTO> queryCheckGroupByNo(QueryCheckGroupSkuParam queryCheckGroupSkuParam);
}
