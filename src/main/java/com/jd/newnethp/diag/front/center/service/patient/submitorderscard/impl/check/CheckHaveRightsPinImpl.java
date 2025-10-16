package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 校验是否有复诊权益
 *
 * @author pengdeman
 */
@Service("checkHaveRightsPin")
public class CheckHaveRightsPinImpl implements CheckCardShowRuleService {

    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        Map<String, String> param = cardConfigInfo.getParam();
        Map<String, Object> contextParam = submitOrderCardContext.getContextParam();
        if(MapUtils.isEmpty(param)){
            return false;
        }
        String epidemicChannel = param.get("epidemicChannel");
        if(StringUtil.isBlank(epidemicChannel)){
            return false;
        }
        Boolean chenck = (Boolean)contextParam.get(epidemicChannel + SubmitOrderCardConstant.EPIDEMIC_CHANNEL_PIN);
        return Objects.equals(Boolean.TRUE,chenck);
    }
}
