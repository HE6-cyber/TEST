package com.jd.newnethp.diag.front.center.service.rpc.patienthealth;

import com.jd.health.patient.dto.PatientInquiryDoctorCardDTO;
import com.jd.health.patient.param.PatientInquiryDoctorCardParam;

/**
 * 患者健康检测数据查询rpc
 * @author chenweixu3
 * @date 2022/10/26 8:04 PM
 **/
public interface PatientHealthDetectionDataRpc {

    /**
     * 获取问医生卡片数据(患者端JSF调用)
     */
    PatientInquiryDoctorCardDTO getInquiryDoctorCard(PatientInquiryDoctorCardParam param) throws Exception;

}