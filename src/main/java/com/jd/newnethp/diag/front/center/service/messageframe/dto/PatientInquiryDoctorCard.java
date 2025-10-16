package com.jd.newnethp.diag.front.center.service.messageframe.dto;

import com.jd.health.patient.dto.PatientInquiryDoctorCardDataDTO;
import com.jd.health.patient.dto.PatientInquiryDoctorCardImgDTO;
import lombok.Data;

import java.util.List;

/**
 * 健康数据检测卡片实体
 * @author chenweixu3
 * @date 2022/11/10 5:54 PM
 **/
@Data
public class PatientInquiryDoctorCard {

    private String icon;
    private String title;
    private String prefix;
    private List<PatientInquiryDoctorCardDataDTO> dataList;
    private List<PatientInquiryDoctorCardImgDTO> imgList;
    private String suffix;
    private String jumpLink;
    private Integer dataType;
    private Long doctorId;

}