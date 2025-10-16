package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.settlement.purse.export.dto.LvtongBeneficialDTO;

public interface HappyYiZhuangExportRpc {
    /**
     * 绿通门诊同步权益次数接口
     * @param beneficialDTO
     * @return
     */
    Boolean syncLvtongTimes(LvtongBeneficialDTO beneficialDTO);
}
