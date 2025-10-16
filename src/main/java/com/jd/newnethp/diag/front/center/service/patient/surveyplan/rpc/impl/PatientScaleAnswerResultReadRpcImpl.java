package com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.survey.plan.center.export.tool.app.ScaleAnswerResultReadExportService;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.UserAnswerSurveyDTO;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc.PatientScaleAnswerResultReadRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class PatientScaleAnswerResultReadRpcImpl implements PatientScaleAnswerResultReadRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生端-医生进行中的随访计划
     */
    @Autowired
    private ScaleAnswerResultReadExportService scaleAnswerResultReadExportService;

    /**
     * 医生查询最终答卷
     *
     * @param toolId
     * @param ticketId
     * @param userPin 网关传参
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.PatientScaleAnswerResultReadRpcImpl.queryScaleAnswerForUser", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserAnswerSurveyDTO queryScaleAnswerForUser(Long toolId, Long ticketId, String userPin) {
        logger.info("PatientScaleAnswerResultReadRpcImpl-->queryScaleAnswerForUser before rcp call| userPin={},toolId={},ticketId={}",
                userPin, toolId, ticketId);
        UserAnswerSurveyDTO result = null;
        if (StringUtil.isEmpty(userPin)) {
            return result;
        }
        JsfResult<UserAnswerSurveyDTO> jsfResult = scaleAnswerResultReadExportService.queryScaleAnswerForUser(toolId, ticketId, userPin);
        logger.info("PatientScaleAnswerResultReadRpcImpl-->queryScaleAnswerForUser after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }
}
