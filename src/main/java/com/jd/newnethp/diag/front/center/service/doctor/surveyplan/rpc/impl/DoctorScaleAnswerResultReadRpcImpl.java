package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.survey.plan.center.export.tool.app.ScaleAnswerResultReadExportService;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.UserAnswerSurveyDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.DoctorScaleAnswerResultReadRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



@Service
public class DoctorScaleAnswerResultReadRpcImpl implements DoctorScaleAnswerResultReadRpc {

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
     * @param doctorPin 网关传参
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorScaleAnswerResultReadRpcImpl.queryScaleAnswerForDoctor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserAnswerSurveyDTO queryScaleAnswerForDoctor(Long toolId, Long ticketId, String doctorPin) {
        logger.info("SurveyTaskInProgressRpcImpl-->queryScaleAnswerForDoctor before rcp call| docPin={},toolId={},ticketId={}",
                doctorPin, toolId, ticketId);
        UserAnswerSurveyDTO result = null;
        if (StringUtil.isEmpty(doctorPin)) {
            return result;
        }
        JsfResult<UserAnswerSurveyDTO> jsfResult = scaleAnswerResultReadExportService.queryScaleAnswerForDoctor(toolId, ticketId, doctorPin);
        logger.info("SurveyTaskInProgressRpcImpl-->queryScaleAnswerForDoctor after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }else if(AppBusinessErrorCode.PIN_VERIFY_ERROR.getCode().equals(jsfResult.getCode())){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PIN_VERIFY_ERROR);
        }
        return result;
    }
}
