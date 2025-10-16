package com.jd.newnethp.diag.front.center.service.patient.order.faas

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.cps.center.export.dto.inspection.ExamineSheetDTO
import com.jd.newnethp.cps.center.export.dto.inspection.InspectSheetInfoDTO
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.InspectionQueryService
import com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.lang3.StringUtils
import org.apache.commons.lang3.math.NumberUtils
import org.springframework.beans.factory.annotation.Autowired

class SubmitPrevProcess67 extends SingletonScript {


    @Autowired
    private InspectionQueryService inspectionQueryService;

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
                logger.info("SubmitPrevProcess67->run,检验单信息未找到,userPin:{},diagReportId:{}", userPin, diagReportId);
                throw new BusinessException(AppBusinessErrorCode.REPORT_ID_NOT_FOUND);
            }
            String diagReportUserPin = inspectSheetInfoDTO.getUserPin();
            Long diagReportPatientId = inspectSheetInfoDTO.getPatientId()
            //userPin 或 patientId 不一致
            if (!StringUtils.equals(diagReportUserPin, userPin) || !StringUtils.equals(Objects.toString(patientId), Objects.toString(diagReportPatientId))) {
                logger.info("SubmitPrevProcess67->run,数据校验不通过,diagReportUserPin:{},userPin:{},patientId:{},diagReportPatientId:{}", diagReportUserPin, userPin, patientId, diagReportPatientId);
                throw new BusinessException(AppBusinessErrorCode.PATIENT_ARG_ERROR_IDCARD_NOT_VALIDATE);
            }


            Long diagId = inspectSheetInfoDTO.getDiagId()
            String businessExtendData = param.getBusinessExtendData();
            JSONObject businessExtendDataJson = JsonUtil.parseObject(businessExtendData);
            businessExtendDataJson.put("relateDiagId", Objects.toString(diagId))

            param.setDiseaseDesc("医生，请为我进行报告解读")
            //重新设置回去
            param.setBusinessExtendData(businessExtendDataJson.toJSONString());
        }

        if ("10005".equals(diagReportType)) {
            ExamineSheetDTO examineSheetDTO = inspectionQueryService.queryExamineBySheetId(userPin, Long.parseLong(diagReportId));
            if (examineSheetDTO == null) {
                logger.info("SubmitPrevProcess128->run,检查单信息未找到,userPin:{},diagReportId:{}", userPin, diagReportId);
                throw new BusinessException(AppBusinessErrorCode.REPORT_ID_NOT_FOUND);
            }
            Long diagId = examineSheetDTO.getDiagId()
            String businessExtendData = param.getBusinessExtendData();
            JSONObject businessExtendDataJson = JsonUtil.parseObject(businessExtendData);
            businessExtendDataJson.put("relateDiagId", Objects.toString(diagId))

            param.setDiseaseDesc("医生您好，以下是我的检查单报告，请帮我解读")
            //重新设置回去
            param.setBusinessExtendData(businessExtendDataJson.toJSONString());
        }
        return null
    }
}
