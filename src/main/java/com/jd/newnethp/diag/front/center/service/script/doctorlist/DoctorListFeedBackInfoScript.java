package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.FeedbackInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 医生列表反馈信息处理脚本
 * @author pengdeman
 */
public class DoctorListFeedBackInfoScript extends SingletonScript {

    @Autowired
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorFeedbackInfoService doctorFeedbackInfoService;

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorListFeedBackInfoScript->binding={}", JsonUtil.toJSONString(binding));
        if (Objects.isNull(binding.getVariable("detailInfoMap")) || Objects.isNull(binding.getVariable("doctorItemList"))) {
            return null;
        }
        Map<Long, DoctorDetailInfoDTO> detailInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("detailInfoMap");
        List<DoctorListItemDTO> doctorItemList = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");

        for (DoctorListItemDTO doctorListItemDto : doctorItemList) {
            DoctorDetailInfoDTO doctorInfo = detailInfoMap.get(doctorListItemDto.getDoctorId());
            if (Objects.isNull(doctorInfo)) {
                continue;
            }
            FeedbackInfoDTO feedbackInfo = new FeedbackInfoDTO();
            feedbackInfo.setPatientEvaluationRate(this.patientEvaluationRateProcess(doctorInfo.getPatientEvaluationRate()));
            feedbackInfo.setReceivePatientNum(this.receivePatientNumProcess(doctorInfo.getReceivePatientNum()));

//            if (Objects.nonNull(doctorInfo.getAverageResponseTime())) {
//                    DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(doctorInfo.getDoctorId());
//                    if (Objects.nonNull(responseTimeDTO) && Objects.nonNull(responseTimeDTO.getAverageResponseTime()) && Objects.nonNull(responseTimeDTO.getTimeUnit())) {
//                        feedbackInfo.setAverageResponseTime(responseTimeDTO.getAverageResponseTime()+responseTimeDTO.getTimeUnit());
//                    }
//                    feedbackInfo.setAverageResponseTimeDTO(responseTimeDTO);
//            }
            DoctorAverageResponseTimeDTO ave = doctorFeedbackInfoService.averageResponseTimeProcess(doctorListItemDto.getDoctorId());
            feedbackInfo.setAverageResponseTimeDTO(ave);

            doctorListItemDto.setFeedbackInfo(feedbackInfo);
        }
        return null;
    }

    private String receivePatientNumProcess(Long receivePatientNum) {
        if (Objects.isNull(receivePatientNum)) {
            return "-";
        }
        BigDecimal rpNum = BigDecimal.valueOf(receivePatientNum);
        if (rpNum.compareTo(BigDecimal.valueOf(0)) <= 0){
            return "-";
        }
        boolean complianceSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.COMPLIANCE_SWITCH , false);
        if (rpNum.compareTo(BigDecimal.valueOf(99)) > 0 && complianceSwitch){
            return "99+";
        }
        if (rpNum.compareTo(BigDecimal.valueOf(10000)) > 0 && rpNum.compareTo(BigDecimal.valueOf(100000)) < 0) {
            BigDecimal roundNum = rpNum.divide(BigDecimal.valueOf(10000), 1, BigDecimal.ROUND_HALF_UP);
            return roundNum + "万";
        } else if(rpNum.compareTo(BigDecimal.valueOf(100000)) > 0) {
            return "10w+";
        } else {
            return receivePatientNum.toString();
        }
    }

    private String patientEvaluationRateProcess(Double patientEvaluationRate) {
        if (Objects.isNull(patientEvaluationRate)) {
            return "-";
        }
        BigDecimal rateNum = BigDecimal.valueOf(patientEvaluationRate * 100);
        if (rateNum.compareTo(BigDecimal.valueOf(0)) <= 0) {
            return "-";
        } else if(rateNum.compareTo(BigDecimal.valueOf(0)) > 0 &&rateNum.compareTo(BigDecimal.valueOf(1)) < 0){
            return rateNum.setScale(0, BigDecimal.ROUND_UP)+"%";
        }else if(rateNum.compareTo(BigDecimal.valueOf(1)) >= 0 &&rateNum.compareTo(BigDecimal.valueOf(99)) <= 0){
            return rateNum.setScale(0,BigDecimal.ROUND_HALF_UP)+"%";
        }else {
            return rateNum.setScale(0,BigDecimal.ROUND_DOWN)+"%";
        }
    }
}
