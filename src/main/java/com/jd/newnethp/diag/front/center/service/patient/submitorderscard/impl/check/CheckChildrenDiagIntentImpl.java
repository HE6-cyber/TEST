package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import IceInternal.Ex;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Author liliting1
 * @Date 2023/9/25
 * @Description:
 * @Version 1.0
 */
@Component("checkChildrenDiagIntent")
public class CheckChildrenDiagIntentImpl implements CheckCardShowRuleService {
    private static final Logger logger = LoggerFactory.getLogger(CheckChildrenDiagIntentImpl.class);

    @Resource
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;
    @Resource
    private IntentIdentificationExportRpc intentIdentificationExportRpc;
    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        try {
            String desc = submitOrdersCardParam.getDiseaseDesc();
            if (StringUtil.isEmpty(desc)){
                return false;
            }
            PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(submitOrdersCardParam.getUserPin(), submitOrdersCardParam.getPatientId());
            if (patientBaseInfoDTO == null){
                return false;
            }
            Map<String, Object> param = new HashMap<>();
            param.put("illnessDescription",desc);
            param.put("sceneCode", SubmitOrderCardConstant.CHILDREN_SCENE_CODE);
            String brithDay = patientBaseInfoDTO.getBirthday();
            Integer age = AgeUtil.getAge(DateUtil.parseDate(brithDay, "yyyy-MM-dd"));
            param.put("patientAge",age);
            Map<String, Object> map = intentIdentificationExportRpc.intentIdentification(param);
            if (Objects.isNull(map) || map.isEmpty()){
                return false;
            }
            //"result":1（儿科相关）0（与儿科无关）
            Object result = map.get("result");
            if (Objects.nonNull(result)){
                return Objects.equals(result.toString(),"1");
            }
        }catch (Exception e){
            logger.error("CheckChildrenDiagIntentImpl->runCheck|儿科意图识别异常",e);
        }
        return false;

    }
}
