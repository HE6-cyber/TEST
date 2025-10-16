package com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.tool.app.ScaleInfoReadExportService;
import com.jd.nethp.survey.plan.center.export.tool.dto.query.SurveyToolsQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleInfoDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleIntroduceDTO;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.DoctorScaleInfoReadRpc;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc.PatientScaleInfoReadRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class PatientScaleInfoReadRpcImpl implements PatientScaleInfoReadRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 随访计划-医患端-查询量表/问诊表/患教文章内容信息
     * https://cf.jd.com/pages/viewpage.action?pageId=233481365
     */
    @Autowired
    private ScaleInfoReadExportService scaleInfoReadExportService;

    /**
     * 通过toolId获取量表简介信息，不含题
     *
     * @param toolId
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.PatientScaleInfoReadRpcImpl.getPatientScaleIntroduceByToolId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyScaleIntroduceDTO getPatientScaleIntroduceByToolId(Long toolId) {
        logger.info("PatientScaleInfoReadRpcImpl-->getPatientScaleIntroduceByToolId before rcp call| toolId={}", toolId);
        SurveyScaleIntroduceDTO result = null;
        if (toolId == null){
            return result;
        }
        JsfResult<SurveyScaleIntroduceDTO> jsfResult = scaleInfoReadExportService.getPatientScaleIntroduceByToolId(toolId);
        logger.info("PatientScaleInfoReadRpcImpl-->getPatientScaleIntroduceByToolId after rcp call| result={}", JsonUtil.toJSONString(result));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }
}
