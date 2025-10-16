package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DrugDiagOrderResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.order.SubmitOrderPageService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 大药房订单信息
 */
@Component("proDiagDrugOrderInfoInit")
public class ProDiagDrugOrderInfoInitImpl implements ProDiagInitParam {
    @Autowired
    private SubmitOrderPageService submitOrderPageService;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        DrugDiagOrderParamDTO drugDiagOrderParamDTO = new DrugDiagOrderParamDTO();
        Map<String, Object> paramMap = proDiagGuideContext.getParamMap();
        drugDiagOrderParamDTO.setDrugOrderId(Long.valueOf(String.valueOf(paramMap.get("drugorderid"))));
        drugDiagOrderParamDTO.setUserPin(proDiagGuideContext.getUserPin());
        DrugDiagOrderResultDTO drugDiagOrderResultDTO = submitOrderPageService.getDiagInfo(drugDiagOrderParamDTO);
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DRUG_ORDER_INFO,drugDiagOrderResultDTO);
    }
}
