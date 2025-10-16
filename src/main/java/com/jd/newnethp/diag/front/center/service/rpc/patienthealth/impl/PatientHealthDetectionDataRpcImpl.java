package com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl;

import com.jd.health.patient.dto.PatientInquiryDoctorCardDTO;
import com.jd.health.patient.param.PatientInquiryDoctorCardParam;
import com.jd.health.patient.response.JsfResult;
import com.jd.health.patient.service.PatientBloodPressureExportService;
import com.jd.health.patient.service.PatientBloodSugarExportService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientHealthDetectionDataRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 患者健康检测数据查询rpc
 * @author chenweixu3
 * @date 2022/10/26 8:04 PM
 **/
@Slf4j
@Service
public class PatientHealthDetectionDataRpcImpl implements PatientHealthDetectionDataRpc {

    @Autowired
    private PatientBloodSugarExportService patientBloodSugarExportService;
    @Autowired
    private PatientBloodPressureExportService patientBloodPressureExportService;

    /**
     * 获取问医生卡片数据(患者端JSF调用)
     */
    @Override
    public PatientInquiryDoctorCardDTO getInquiryDoctorCard(PatientInquiryDoctorCardParam param) throws Exception {
        log.info("PatientHealthDetectionDataRpcImpl#getInquiryDoctorCard -> PatientInquiryDoctorCardParam={}", JsonUtil.toJSONString(param));
        if (Objects.isNull(param)) {
            log.info("PatientHealthDetectionDataRpcImpl#getInquiryDoctorCard -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        PatientInquiryDoctorCardDTO result = null;
        try {
            JsfResult<PatientInquiryDoctorCardDTO> inquiryDoctorCard = patientBloodSugarExportService.getInquiryDoctorCard(param);
            log.info("PatientHealthDetectionDataRpcImpl#getInquiryDoctorCard -> result={}", JsonUtil.toJSONString(inquiryDoctorCard));
            if (inquiryDoctorCard != null && BusinessErrorCode.SUCCESS.getCode().equals(inquiryDoctorCard.getCode()) && Objects.nonNull(inquiryDoctorCard.getData())) {
                result = inquiryDoctorCard.getData();
            }
        } catch (Exception e) {
            log.info("PatientHealthDetectionDataRpcImpl#getInquiryDoctorCard -> has error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return result;
    }

}