package com.jd.newnethp.diag.front.center.service.patient.order.faas

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.cps.center.export.dto.inspection.ExamineSheetDTO
import com.jd.newnethp.cps.center.export.dto.inspection.InspectSheetInfoDTO
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.InspectionQueryService
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO
import com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Autowired

class SubmitPrevProcess688 extends SingletonScript {

    @Autowired
    private InspectionQueryService inspectionQueryService;


    @Autowired
    private DiagDetailExportRpc diagDetailExportRpc;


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

            //重新设置回去
            param.setBusinessExtendData(businessExtendDataJson.toJSONString());

            //如果为空 就进行默认副赋值
            if(StringUtils.isBlank(param.getDiseaseDesc())){
                param.setDiseaseDesc("医生您好，以下是我的检查单报告，请帮我解读")
            }
        }
        return null
    }

}
