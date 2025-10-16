package com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.survey.plan.center.export.app.SurveyTaskInProgressExportService;
import com.jd.nethp.survey.plan.center.export.dto.SurveyDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc.PatientSurveyTaskInProgressRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



@Service
public class PatientSurveyTaskInProgressRpcImpl implements PatientSurveyTaskInProgressRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 醫患端-进行中的随访计划
     */
    @Autowired
    private SurveyTaskInProgressExportService surveyTaskInProgressExportService;

    /**
     * 根据任务组id查询任务列表
     *
     * @param taskGroupId
     * @param patientPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.PatientSurveyTaskInProgressRpcImpl.queryInProgressDetailByTaskGroupIdAndPatientPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyDetailDTO queryInProgressDetailByTaskGroupIdAndPatientPin(Long taskGroupId, String patientPin) {
        logger.info("PatientSurveyTaskInProgressRpcImpl-->queryInProgressDetailByTaskGroupIdAndPatientPin before rcp call| patientPin={},taskGroupId={}",
                patientPin, taskGroupId);
        SurveyDetailDTO result = null;
        if (StringUtil.isEmpty(patientPin) || taskGroupId == null) {
            return result;
        }
        JsfResult<SurveyDetailDTO> jsfResult = surveyTaskInProgressExportService.queryInProgressDetailByTaskGroupIdAndPatientPin(taskGroupId, patientPin);
        logger.info("PatientSurveyTaskInProgressRpcImpl-->queryInProgressDetailByTaskGroupIdAndPatientPin after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }
}
