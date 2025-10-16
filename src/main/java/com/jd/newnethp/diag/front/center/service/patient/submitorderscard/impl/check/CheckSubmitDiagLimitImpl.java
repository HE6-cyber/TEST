package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.rpc.trade.SubmitDiagLimitManagerExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.limit.SubmitDiagLimit;
import com.jd.newnethp.trade.center.export.core.param.limit.SubmitDiagLimitParam;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * @Author liliting1
 * @Date 2023/9/25
 * @Description:
 * @Version 1.0
 */
@Component("checkSubmitDiagLimit")
public class CheckSubmitDiagLimitImpl implements CheckCardShowRuleService {

    private static final Logger logger = LoggerFactory.getLogger(CheckSubmitDiagLimitImpl.class);

    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        Map<String, Object> contextParam = submitOrderCardContext.getContextParam();
        if (contextParam != null && !contextParam.isEmpty()){
            Object result = contextParam.get(SubmitOrderCardConstant.REMAINING_NUM);
            if (Objects.nonNull(result)){
                return Integer.valueOf(result.toString())>0;
            }
        }
        return false;
    }
}
