package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.componentexpend;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagStatusEnum;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 订单扩展
 */
@Component("proDiagComponentExtendReportOrder")
public class ComponentExtendReportOrderServiceImpl extends AbstractComponentExtendOrderServiceImpl {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());
    @Override
    protected void doing(ProDiagGuideContext proDiagGuideContext, List<QueryDiagListDTO> queryDiagListDTOS, JSONObject config) {
        Map<String, Object> paramMap = proDiagGuideContext.getParamMap();
        String reportId = String.valueOf(paramMap.get("reportId"));
        for(QueryDiagListDTO queryDiagListDTO : queryDiagListDTOS){
            String businessData = queryDiagListDTO.getBusinessData();
            if(StringUtil.isNotBlank(businessData)){
                JSONObject businessDataJson = JsonUtil.parseObject(businessData);
                if(businessDataJson.containsKey("reportId") && businessDataJson.getString("reportId").equals(reportId)){
                    String jumpType = "2";
                    if(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(queryDiagListDTO.getDiagnoseStatus())){
                        jumpType = "1";
                    }
                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_JUMP_TYPE,jumpType);
                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ID,queryDiagListDTO.getPlatformDiagId());
                    break;
                }
            }
        }
    }
}
