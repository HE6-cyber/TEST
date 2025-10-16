package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang;

import com.jd.medicine.settlement.purse.export.dto.LvtongBeneficialDTO;

public interface HappyYiZhuangExportServiceRpc {
    /**
     * 绿通门诊同步权益次数接口
     * @param beneficialDTO
     * @return
     */
    Boolean decrHappyYiZhuangLvtongOutpatientDepatment(LvtongBeneficialDTO beneficialDTO);
}
