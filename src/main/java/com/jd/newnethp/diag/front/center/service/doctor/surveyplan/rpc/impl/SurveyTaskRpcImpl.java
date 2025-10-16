package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.app.SurveyTaskExportService;
import com.jd.nethp.survey.plan.center.export.dto.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.SurveyTaskRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class SurveyTaskRpcImpl implements SurveyTaskRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生选择一个随访计划模板后，修改或不修改模板上的计划执行时间，并按计划向患者发送计划内容
     * https://cf.jd.com/pages/viewpage.action?pageId=231051755
     */
    @Autowired
    private SurveyTaskExportService surveyTaskExportService;


    /**
     * 医生主动发送随访计划到一个患者
     *
     * @param sendPlanToPatientParamDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyTaskRpcImpl.doctorSendToPatientByPlan", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean doctorSendToPatientByPlan(SendPlanToPatientParamDTO sendPlanToPatientParamDTO) {
        logger.info("SurveyTaskRpcImpl-->doctorSendToPatientByPlan before rcp call| sendPlanToPatientParamDTO={}", JsonUtil.toJSONString(sendPlanToPatientParamDTO));
        Boolean result = Boolean.FALSE;
        if (sendPlanToPatientParamDTO == null){
            return result;
        }
        JsfResult<Boolean> jsfResult = surveyTaskExportService.doctorSendToPatientByPlan(sendPlanToPatientParamDTO);
        logger.info("SurveyTaskRpcImpl-->doctorSendToPatientByPlan after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }else if (jsfResult != null && "0001".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }else if (jsfResult != null && "30005".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        } else if(jsfResult != null && "30006".equals(jsfResult.getCode())) {
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription("发送失败，请选择其他模板");
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }

    /**
     * 医生主动发送随访计划到多个患者
     *
     * @param sendPlanToPatientListParamDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyTaskRpcImpl.doctorSendToPatientListByPlan", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean doctorSendToPatientListByPlan(SendPlanToPatientListParamDTO sendPlanToPatientListParamDTO) {
        logger.info("SurveyTaskRpcImpl-->doctorSendToPatientListByPlan before rcp call| sendPlanToPatientListParamDTO={}", JsonUtil.toJSONString(sendPlanToPatientListParamDTO));
        Boolean result = Boolean.FALSE;
        if (sendPlanToPatientListParamDTO == null){
            return result;
        }
        JsfResult<Boolean> jsfResult = surveyTaskExportService.doctorSendToPatientListByPlan(sendPlanToPatientListParamDTO);
        logger.info("SurveyTaskRpcImpl-->doctorSendToPatientListByPlan after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }else if (jsfResult != null && "0001".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }

    /**
     * 医生主动发送某种东西(量表、问诊表、患教文章)到一个患者
     *
     * @param sendToPatientParamDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyTaskRpcImpl.doctorSendToPatientDirect", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean doctorSendToPatientDirect(SendThingToPatientParamDTO sendToPatientParamDTO) {
        logger.info("SurveyTaskRpcImpl-->doctorSendToPatientDirect before rcp call| sendToPatientParamDTO={}", JsonUtil.toJSONString(sendToPatientParamDTO));
        Boolean result = Boolean.FALSE;
        if (sendToPatientParamDTO == null){
            return result;
        }
        JsfResult<Boolean> jsfResult = surveyTaskExportService.doctorSendToPatientDirect(sendToPatientParamDTO);
        logger.info("SurveyTaskRpcImpl-->doctorSendToPatientDirect after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }else if (jsfResult != null && !"99999".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }

    /**
     * 医生主动发送某种东西(量表、问诊表、患教文章)到多个患者
     *
     * @param sendToPatientListParamDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyTaskRpcImpl.doctorSendToPatientListDirect", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean doctorSendToPatientListDirect(SendThingToPatientListParamDTO sendToPatientListParamDTO) {
        logger.info("SurveyTaskRpcImpl-->doctorSendToPatientListDirect before rcp call| sendToPatientListParamDTO={}", JsonUtil.toJSONString(sendToPatientListParamDTO));
        Boolean result = Boolean.FALSE;
        if (sendToPatientListParamDTO == null){
            return result;
        }
        JsfResult<Boolean> jsfResult = surveyTaskExportService.doctorSendToPatientListDirect(sendToPatientListParamDTO);
        logger.info("SurveyTaskRpcImpl-->doctorSendToPatientListDirect after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }else if (jsfResult != null && !"99999".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }
}
