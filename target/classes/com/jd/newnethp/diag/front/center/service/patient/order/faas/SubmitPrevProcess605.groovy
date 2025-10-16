package com.jd.newnethp.diag.front.center.service.patient.order.faas

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.cps.center.export.dto.inspection.InspectSheetInfoDTO
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.InspectionQueryService
import com.jd.newnethp.diag.front.center.service.rpc.medicalpromise.MedicalPromiseJsfExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO
import com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.o2oservice.export.medicalpromise.dto.MedicalPromiseDTO
import com.jdh.o2oservice.export.medicalpromise.query.MedicalPromiseRequest
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource

class SubmitPrevProcess605 extends SingletonScript {

    @Autowired
    private InspectionQueryService inspectionQueryService;


    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;


    @Resource
    private MedicalPromiseJsfExportRpc medicalPromiseJsfExportRpc;



    @Override
    Object run(Binding binding) {
        DiagOrderParam param = binding.getVariable("param");

        String userPin = param.getUserPin();
        Long patientId = param.getPatientId();

        String paramExtendData = param.getParamExtendData();
        JSONObject paramExtendDataJson = JsonUtil.parseObject(paramExtendData);
        String diagReportType = paramExtendDataJson.getString("diagReportType")
        String diagReportId = paramExtendDataJson.getString("diagReportId")
        if (StringUtils.isBlank(diagReportType) || StringUtils.isBlank(diagReportId)) {
            return null;
        }

        //如果是检验单
        if ("10001".equals(diagReportType)) {
            InspectSheetInfoDTO inspectSheetInfoDTO = inspectionQueryService.queryInspectSheetBySheetId(userPin, Long.parseLong(diagReportId));
            if (inspectSheetInfoDTO == null) {
                logger.info("SubmitPrevProcess605->run,检验单信息未找到,userPin:{},diagReportId:{}", userPin, diagReportId);
                //检验单异常
                throw new BusinessException(AppBusinessErrorCode.REPORT_ID_NOT_FOUND);
            }
            String diagReportUserPin = inspectSheetInfoDTO.getUserPin();
            Long diagReportPatientId = inspectSheetInfoDTO.getPatientId()
            //userPin 或 patientId 不一致
            if (!StringUtils.equals(diagReportUserPin, userPin)) {
                logger.info("SubmitPrevProcess605->run,数据校验不通过,diagReportUserPin:{},userPin:{}", diagReportUserPin, userPin);
                throw new BusinessException(AppBusinessErrorCode.PATIENT_ARG_ERROR_IDCARD_NOT_VALIDATE);
            }
            Long diagId = inspectSheetInfoDTO.getDiagId()
            String businessExtendData = param.getBusinessExtendData();
            JSONObject businessExtendDataJson = JsonUtil.parseObject(businessExtendData);
            businessExtendDataJson.put("relateDiagId", Objects.toString(diagId))

            //设定二级科室
            Long secondDepartmentId = this.queryDoctorDepartmentCode(diagId, userPin);
            paramExtendDataJson.put("triageDepCode", secondDepartmentId);

            //重新设置回去
            param.setBusinessExtendData(businessExtendDataJson.toJSONString());
            param.setParamExtendData(paramExtendDataJson.toJSONString());

            //如果为空 就进行默认入职
            if(StringUtils.isBlank(param.getDiseaseDesc())){
                param.setDiseaseDesc("医生，请为我进行报告解读")
            }
        }

        if("10006".equalsIgnoreCase(diagReportType)){
            MedicalPromiseRequest medicalPromiseRequest = new MedicalPromiseRequest();
            medicalPromiseRequest.setMedicalPromiseId(Long.valueOf(diagReportId.toString()));
            medicalPromiseRequest.setPatientDetail(true);
            MedicalPromiseDTO medicalPromiseDTO = medicalPromiseJsfExportRpc.queryMedicalPromise(medicalPromiseRequest);
            String medicalPromiseUserPin = medicalPromiseDTO.getUserPin();
            //userPin  不一致
            if (!StringUtils.equals(medicalPromiseUserPin, userPin)) {
                logger.info("SubmitPrevProcess605->run,数据校验不通过,diagReportUserPin:{},userPin:{}", medicalPromiseUserPin, userPin);
                throw new BusinessException(AppBusinessErrorCode.PATIENT_ARG_ERROR_IDCARD_NOT_VALIDATE);
            }

            //如果为空 就进行默认入职
            if(StringUtils.isBlank(param.getDiseaseDesc())){
                param.setDiseaseDesc("医生您好，这是我的检验单报告，请您帮我进行解读")
            }

        }
        return null
    }

    private Long queryDoctorDepartmentCode(Long diagId, String userPin) {
        DiagDetailDTO diagDetailDTO = diagDetailExportRpc.getNethpDiagDetailByDiagId(diagId, userPin);
        if (diagDetailDTO == null) {
            logger.info("SubmitPrevProcess605->queryDoctorDepartmentCode,查询问诊单信息失败,diagId:{},userPin:{}", diagId, userPin);
            throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_QUERY_DIAG_ERROR);
        }
        DiagInfoDTO diagInfoDTO = diagDetailDTO.getDiagInfoDTO();
        if (diagDetailDTO == null) {
            logger.info("SubmitPrevProcess605->queryDoctorDepartmentCode,查询问诊单详情失败,diagId:{},userPin:{}", diagId, userPin);
            throw new BusinessException(AppBusinessErrorCode.SUBMIT_ORDER_QUERY_DIAG_ERROR);
        }

        return diagInfoDTO.getReceptionSecondDepartmentCode();
    }

}
