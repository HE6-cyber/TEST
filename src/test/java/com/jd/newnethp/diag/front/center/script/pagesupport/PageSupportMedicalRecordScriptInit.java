package com.jd.newnethp.diag.front.center.script.pagesupport;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.MedicalRecordReviewExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.MedicalRecordInformationDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.ExamineDoctorStatusEnum;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.ExamineOperateStatusEnum;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 病历资料初始化
 * @author zhangyafeng1
 * @date 2023-04-25 01:34
 */
public class PageSupportMedicalRecordScriptInit extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportMedicalRecordScriptInit.class);

    @Autowired
    private MedicalRecordReviewExportRpc medicalRecordReviewExportRpc;
    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        Long doctorId = diagInfo.getReceptionDoctorId() != null ? diagInfo.getReceptionDoctorId() : diagInfo.getDoctorId();
        MedicalRecordInformationDTO medicalRecordInformationDTO = medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(diagInfo.getUserPin(), doctorId, diagInfo.getTenantType());
        JSONObject init = new JSONObject();
        if(medicalRecordInformationDTO == null || Objects.equals(ExamineDoctorStatusEnum.Examine_Reject.getCode(),medicalRecordInformationDTO.getExamineDoctorStatus()) || Objects.equals(ExamineOperateStatusEnum.Examine_Reject.getCode(),medicalRecordInformationDTO.getExamineOperateStatus())){
            init.put("recordIsNullOrReject", "1");
        }
        return init;
    }

}
