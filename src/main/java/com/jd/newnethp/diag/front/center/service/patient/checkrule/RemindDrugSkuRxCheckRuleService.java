package com.jd.newnethp.diag.front.center.service.patient.checkrule;

import com.jd.newnethp.diag.front.center.export.dto.param.RemindDrugSkuRxParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugSkuStatusDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.RemindDrugSkuConfigDTO;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/28 10:50
 */
public interface RemindDrugSkuRxCheckRuleService {

    DrugSkuStatusDTO checkRule(RemindDrugSkuRxParam remindDrugSkuRxParam, RemindDrugSkuConfigDTO remindDrugSkuConfigDTO);

}
