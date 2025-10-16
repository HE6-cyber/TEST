package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 是否有诊后订单
 * author zhangkai317
 *
 * @date 2022/4/6 15:31
 */
@Service("proDiagAfterDiagOrderInit")
public class ProDiagAfterDiagOrderInitServiceImpl implements ProDiagInitParam {
    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        Object doctorId = proDiagGuideContext.getParamMap().get("doctorId");
        //查询医患是否存在诊后报道问诊单
        List<Map<String, Object>> diagAfterInfos = afterPreDiagorderService.queryDiagAfterOrder(proDiagGuideContext.getUserPin(),Long.valueOf(String.valueOf(doctorId)));
        if (CollectionUtil.isEmpty(diagAfterInfos) || MapUtils.isEmpty(diagAfterInfos.get(0))) {
            return;
        }
        Map<String,Object> diagAfterInfo = diagAfterInfos.get(0);
        if(!Objects.equals("JD8888",diagAfterInfo.get("tenantType"))){
            return;
        }
        Object orderTime = diagAfterInfo.get("orderTime");
        if(Objects.nonNull(orderTime)){
            Date orderTimeDate = (Date) orderTime;
            diagAfterInfo.put("orderTimeStamp",orderTimeDate.getTime());
        }
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_AFTER_DIAG_ORDER, diagAfterInfo);
    }
}
