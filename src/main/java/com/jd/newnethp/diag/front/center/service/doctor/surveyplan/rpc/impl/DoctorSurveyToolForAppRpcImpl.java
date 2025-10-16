package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.survey.plan.center.export.tool.app.DoctorSurveyToolForAppExportService;
import com.jd.nethp.survey.plan.center.export.tool.dto.SurveyPlanToolDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.query.DoctorSurveyToolsQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleInfoDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.DoctorSurveyToolForAppRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class DoctorSurveyToolForAppRpcImpl implements DoctorSurveyToolForAppRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生端-查询量表/问诊表/患教/提醒列表/信息 加入移除收藏
     * https://cf.jd.com/pages/viewpage.action?pageId=233964786
     */
    @Autowired
    private DoctorSurveyToolForAppExportService doctorSurveyToolForAppExportService;


    /**
     * 查询量表列表
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorSurveyToolForAppRpcImpl.doctorQueryScales", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<SurveyPlanToolDTO> doctorQueryScales(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorQueryScales-->surveyToolsQueryDTO before rcp call| doctorSurveyToolsQueryDTO={}", JsonUtil.toJSONString(doctorSurveyToolsQueryDTO));
        Pagination<SurveyPlanToolDTO> pagination = null;
        if (doctorSurveyToolsQueryDTO == null){
            return pagination;
        }
        JsfResult<Pagination<SurveyPlanToolDTO>> result = doctorSurveyToolForAppExportService.doctorQueryScales(doctorSurveyToolsQueryDTO);
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorQueryScales-->surveyToolsQueryDTO after rcp call| result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
            pagination = result.getData();
        }
        return pagination;
    }

    /**
     * 查询问诊表列表
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorSurveyToolForAppRpcImpl.doctorQueryInquiryTable", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<SurveyPlanToolDTO> doctorQueryInquiryTable(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorQueryInquiryTable-->surveyToolsQueryDTO before rcp call| doctorSurveyToolsQueryDTO={}", JsonUtil.toJSONString(doctorSurveyToolsQueryDTO));
        Pagination<SurveyPlanToolDTO> pagination = null;
        if (doctorSurveyToolsQueryDTO == null){
            return pagination;
        }
        JsfResult<Pagination<SurveyPlanToolDTO>> result = doctorSurveyToolForAppExportService.doctorQueryInquiryTable(doctorSurveyToolsQueryDTO);
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorQueryInquiryTable-->surveyToolsQueryDTO after rcp call| result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
            pagination = result.getData();
        }
        return pagination;
    }

    /**
     * 查询提醒列表
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorSurveyToolForAppRpcImpl.doctorQueryAlerts", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<SurveyPlanToolDTO> doctorQueryAlerts(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorQueryAlerts-->surveyToolsQueryDTO before rcp call| doctorSurveyToolsQueryDTO={}", JsonUtil.toJSONString(doctorSurveyToolsQueryDTO));
        Pagination<SurveyPlanToolDTO> pagination = null;
        if (doctorSurveyToolsQueryDTO == null){
            return pagination;
        }
        JsfResult<Pagination<SurveyPlanToolDTO>> result = doctorSurveyToolForAppExportService.doctorQueryAlerts(doctorSurveyToolsQueryDTO);
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorQueryAlerts-->surveyToolsQueryDTO after rcp call| result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
            pagination = result.getData();
        }
        return pagination;
    }

    /**
     * 查询患教列表
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorSurveyToolForAppRpcImpl.doctorQueryPatientEducationArticles", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<SurveyPlanToolDTO> doctorQueryPatientEducationArticles(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorQueryPatientEducationArticles-->surveyToolsQueryDTO before rcp call| doctorSurveyToolsQueryDTO={}", JsonUtil.toJSONString(doctorSurveyToolsQueryDTO));
        Pagination<SurveyPlanToolDTO> pagination = null;
        if (doctorSurveyToolsQueryDTO == null){
            return pagination;
        }
        JsfResult<Pagination<SurveyPlanToolDTO>> result = doctorSurveyToolForAppExportService.doctorQueryPatientEducationArticles(doctorSurveyToolsQueryDTO);
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorQueryPatientEducationArticles-->surveyToolsQueryDTO after rcp call| result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
            pagination = result.getData();
        }
        return pagination;
    }

    /**
     * 查询提醒内容(根据toolId获取Tool)
     *
     * @param toolId
     * @return
     */
    @Override
    public SurveyPlanToolDTO doctorGetToolDetailByToolId(Long toolId) {
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorGetToolDetailByToolId-->before rcp call| toolId={}", toolId);
        SurveyPlanToolDTO result = null;
        if (toolId == null){
            return result;
        }
        JsfResult<SurveyPlanToolDTO> jsfResult = doctorSurveyToolForAppExportService.doctorGetToolDetailByToolId(toolId);
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorGetToolDetailByToolId-->after rcp call| result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * APP端医生复制工具(医生将工具加入[我的收藏])
     *
     * @param toolId
     * @param doctorPin
     * @return
     */
    @Override
    public Boolean doctorCopySurveyPlanTool(Long toolId, String doctorPin) {
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorCopySurveyPlanTool-->before rcp call| toolId={},doctorPin={}", toolId, doctorPin);
        Boolean result = Boolean.FALSE;
        if (toolId == null || StringUtil.isEmpty(doctorPin)){
            return result;
        }
        JsfResult<Boolean> jsfResult = doctorSurveyToolForAppExportService.doctorCopySurveyPlanTool(toolId,doctorPin);
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorCopySurveyPlanTool-->after rcp call| result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }else if (jsfResult != null && !"9999".equals(jsfResult.getCode())){
            AppBusinessErrorCode undefinedError = AppBusinessErrorCode.UNDEFINED_ERROR;
            undefinedError.setDescription(jsfResult.getMsg());
            throw BusinessException.asBusinessException(undefinedError);
        }
        return result;
    }

    /**
     * APP端医生删除工具(医生将工具从[我的收藏]移除)
     *
     * @param toolId
     * @param doctorPin
     * @return
     */
    @Override
    public Boolean doctorRemoveSurveyPlanTool(Long toolId, String doctorPin) {
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorRemoveSurveyPlanTool-->before rcp call| toolId={},doctorPin={}", toolId, doctorPin);
        Boolean result = Boolean.FALSE;
        if (toolId == null || StringUtil.isEmpty(doctorPin)){
            return result;
        }
        JsfResult<Boolean> jsfResult = doctorSurveyToolForAppExportService.doctorRemoveSurveyPlanTool(toolId,doctorPin);
        logger.info("DoctorSurveyToolForAppRpcImpl-->doctorRemoveSurveyPlanTool-->after rcp call| result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 通过toolId获取量表内容,含题
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    public SurveyScaleInfoDTO getDoctorReadScaleDetail(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        logger.info("DoctorSurveyToolForAppRpcImpl-->getDoctorReadScaleDetail-->before rcp call| doctorSurveyToolsQueryDTO={}", JsonUtil.toJSONString(doctorSurveyToolsQueryDTO));
        SurveyScaleInfoDTO surveyScaleInfoDTO = null;
        if (doctorSurveyToolsQueryDTO == null){
            return surveyScaleInfoDTO;
        }
        JsfResult<SurveyScaleInfoDTO> result = doctorSurveyToolForAppExportService.getDoctorReadScaleDetail(doctorSurveyToolsQueryDTO);
        logger.info("DoctorSurveyToolForAppRpcImpl-->getDoctorReadScaleDetail-->after rcp call| result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
            surveyScaleInfoDTO = result.getData();
        }
        return surveyScaleInfoDTO;
    }
}
