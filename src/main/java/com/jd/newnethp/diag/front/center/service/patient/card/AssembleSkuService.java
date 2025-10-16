package com.jd.newnethp.diag.front.center.service.patient.card;

import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-04-06 16:40
 */
public interface AssembleSkuService {

    List<DoctorPhoneDiagDTO>  querySkuData(ParamContext paramContext);
}
