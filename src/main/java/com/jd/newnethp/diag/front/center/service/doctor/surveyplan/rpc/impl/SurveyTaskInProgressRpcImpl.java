package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.survey.plan.center.export.app.SurveyTaskInProgressExportService;
import com.jd.nethp.survey.plan.center.export.dto.SurveyDetailDTO;
import com.jd.nethp.survey.plan.center.export.dto.SurveyTaskInProgressDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.SurveyTaskInProgressRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class SurveyTaskInProgressRpcImpl implements SurveyTaskInProgressRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生端-医生进行中的随访计划
     */
    @Autowired
    private SurveyTaskInProgressExportService surveyTaskInProgressExportService;

    /**
     * 查询医生进行中的随访计划
     *
     * @param docPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyTaskInProgressRpcImpl.queryTaskInProgressByDocPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SurveyTaskInProgressDTO> queryTaskInProgressByDocPin(String docPin) {
        logger.info("SurveyTaskInProgressRpcImpl-->queryTaskInProgressByDocPin before rcp call| docPin={}",
                docPin);
        List<SurveyTaskInProgressDTO> result = null;
        if (StringUtil.isEmpty(docPin)) {
            return result;
        }
        JsfResult<List<SurveyTaskInProgressDTO>> jsfResult = surveyTaskInProgressExportService.queryTaskInProgressByDocPin(docPin);
        logger.info("SurveyTaskInProgressRpcImpl-->queryTaskInProgressByDocPin after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 根据任务组id查询任务列表
     *
     * @param taskGroupId
     * @param docPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyTaskInProgressRpcImpl.queryInProgressDetailByTaskGroupId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyDetailDTO queryInProgressDetailByTaskGroupId(Long taskGroupId, String docPin) {
        logger.info("SurveyTaskInProgressRpcImpl-->queryInProgressDetailByTaskGroupId before rcp call| docPin={},taskGroupId={}",
                docPin, taskGroupId);
        SurveyDetailDTO result = null;
        if (StringUtil.isEmpty(docPin) || taskGroupId == null) {
            return result;
        }
        JsfResult<SurveyDetailDTO> jsfResult = surveyTaskInProgressExportService.queryInProgressDetailByTaskGroupId(taskGroupId, docPin);
        logger.info("SurveyTaskInProgressRpcImpl-->queryInProgressDetailByTaskGroupId after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }else if(AppBusinessErrorCode.PIN_VERIFY_ERROR.getCode().equals(jsfResult.getCode())){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PIN_VERIFY_ERROR);
        }
        return result;
    }
}
