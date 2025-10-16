package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.task.dto.QueryDoctorPatientSurveyInfoDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.QueryDoctorPatientSurveyInfoParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentMap;

@Component
public class PreDiagDigitalDoingSurveyInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;
    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PRE_DIAG_DIGITAL_DOING_SURVEY;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        logger.info("PreDiagDigitalDoingSurveyInit.getPreDiagExecuteInitData, preDiagGuideBaseParam = {}", JSON.toJSONString(preDiagGuideBaseParam));
        Long doctorId = preDiagGuideBaseParam.findParamVal("doctorId", Long.class);
        if(Objects.isNull(doctorId)){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();

        String userPin = preDiagGuideBaseParam.getUserPin();
        if(Objects.isNull(userPin)){
            return null;
        }
        //查询进行中的付费随访
        querySurveyPlan(doctorId, userPin, context);
        return context;
    }

    /**
     * 付费随访
     * @param doctorId
     * @param userPin
     * @param context
     */
    private void querySurveyPlan(Long doctorId, String userPin, ConcurrentMap<String, Object> context) {
        QueryDoctorPatientSurveyInfoParam param = new QueryDoctorPatientSurveyInfoParam();
        param.setDoctorId(doctorId);
        param.setUserPin(userPin);
        param.setTenantType(TenantTypeRelationEnum.JD_JD.getCode());
        List<QueryDoctorPatientSurveyInfoDTO> queryDoctorPatientSurveyInfoDTOS = surveyPlanRpcService.queryDoctorPatientSurveyInfo(param);
        if (CollectionUtil.isNotEmpty(queryDoctorPatientSurveyInfoDTOS)) {
            context.put(PreDiagGuideConstant.HAS_DOING_SERVICE, true);
        }
    }
}