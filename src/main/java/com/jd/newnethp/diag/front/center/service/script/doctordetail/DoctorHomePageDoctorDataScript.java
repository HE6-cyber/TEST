package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceDataDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.rpc.review.DoctorFollowExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowQueryDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 医生主页-医生数据信息脚本
 *
 * @author pengdeman
 */
public class DoctorHomePageDoctorDataScript extends SingletonScript {

    @Autowired
    private DoctorFollowExportRpc doctorFollowExportRpc;
    @Autowired
    private DoctorFeedbackInfoService doctorFeedbackInfoService;

    @Override
    public Object run(Binding binding) {

        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("doctorDetail");
        DoctorDetailConfigDTO doctorDetailResponse = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailResponse");
        QueryDoctorDetailParam queryDoctorDetailParam = (QueryDoctorDetailParam) binding.getVariable("queryDoctorDetailParam");

        List<DoctorServiceDataDTO> doctorServiceDataList = new ArrayList<>();
        // 好评率
        buildPatientEvaluationRate(doctorDetail, doctorServiceDataList);
        // 接诊量
        buildReceivePatientNum(doctorDetail, doctorServiceDataList);
        // 平均等待时长
        buildAverageResponseTime(doctorDetailResponse, doctorDetail, doctorServiceDataList);
        // 粉丝数
        buildFansNum(doctorDetail, doctorServiceDataList);
        // 从业年限
        buildEntirePeriodOfActualOperation(doctorDetail, doctorServiceDataList);

        doctorDetailResponse.setDoctorServiceDataList(doctorServiceDataList);
        return null;
    }

    private void buildPatientEvaluationRate(DoctorInfoDetailClientDTO doctorDetail, List<DoctorServiceDataDTO> doctorServiceDataList) {
        if (Objects.nonNull(doctorDetail.getPatientEvaluationRate())) {
            doctorServiceDataList.add(new DoctorServiceDataDTO("好评率", doctorFeedbackInfoService.patientEvaluationRateProcess(doctorDetail.getPatientEvaluationRate())));
        }else {
            doctorServiceDataList.add(new DoctorServiceDataDTO("好评率", "-"));
        }
    }

    private void buildReceivePatientNum(DoctorInfoDetailClientDTO doctorDetail, List<DoctorServiceDataDTO> doctorServiceDataList) {
        String professionName = "接诊量";
        if (CollectionUtil.isNotEmpty(doctorDetail.getProfessionInfoList()) && Objects.nonNull(doctorDetail.getProfessionInfoList().get(0))
                && doctorDetail.getProfessionInfoList().get(0).getProfessionType() != 1) {
            professionName = "咨询量";
        }
        if (Objects.nonNull(doctorDetail.getReceivePatientNum())) {
            doctorServiceDataList.add(new DoctorServiceDataDTO(professionName, doctorFeedbackInfoService.receivePatientNumProcess(doctorDetail.getReceivePatientNum())));
        } else {
            doctorServiceDataList.add(new DoctorServiceDataDTO(professionName, "-"));
        }
    }

    private void buildAverageResponseTime(DoctorDetailConfigDTO doctorDetailResponse, DoctorInfoDetailClientDTO doctorDetail, List<DoctorServiceDataDTO> doctorServiceDataList) {
        try {
            DoctorAverageResponseTimeDTO ave = doctorFeedbackInfoService.averageResponseTimeProcess(doctorDetail.getDoctorId());
            doctorServiceDataList.add(new DoctorServiceDataDTO("平均等待", ave.getAverageResponseTime(), ave.getTimeUnit()));
            doctorDetailResponse.setAverageResponseTimeDTO(ave);
        } catch (Exception e) {
            logger.error("DoctorHomePageDoctorDataScript->获取平均接诊时长异常=》", e);
        }
    }

    private void buildFansNum(DoctorInfoDetailClientDTO doctorDetail, List<DoctorServiceDataDTO> doctorServiceDataList) {
        try {
            DoctorFollowQueryDTO followQueryDTO = new DoctorFollowQueryDTO();
            followQueryDTO.setDoctorId(doctorDetail.getDoctorId());
            int doctorFansNum = doctorFollowExportRpc.getDoctorFollowUserList(doctorDetail.getDoctorId());
            doctorServiceDataList.add(new DoctorServiceDataDTO("粉丝数", doctorFansNum+""));
        } catch (Exception e) {
            logger.error("DoctorHomePageDoctorDataScript->获取粉丝数异常=》", e);
        }
    }

    private void buildEntirePeriodOfActualOperation(DoctorInfoDetailClientDTO doctorDetail, List<DoctorServiceDataDTO> doctorServiceDataList) {
        try {
            Date practiceTime = doctorDetail.getPracticeTime();
            if (Objects.isNull(practiceTime)) {
                logger.info("DoctorHomePageDoctorDataScript->从业年限为空！");
                return;
            }
            long days = TimeUtil.daysDifference(practiceTime);
            DoctorServiceDataDTO doctorServiceDataDTO = new DoctorServiceDataDTO();
            doctorServiceDataDTO.setTitle("从业年限");
            if (days < 30L) {
                doctorServiceDataDTO.setContent("1");
                doctorServiceDataDTO.setUnit("个月");
            } else if (days > 30L && days <= 365L) {
                BigDecimal bigDecimal = new BigDecimal(days).divide(new BigDecimal(30L), RoundingMode.DOWN);
                doctorServiceDataDTO.setContent(bigDecimal.toPlainString());
                doctorServiceDataDTO.setUnit("个月");
            } else {
                BigDecimal bigDecimal = new BigDecimal(days).divide(new BigDecimal(365L), RoundingMode.DOWN);
                doctorServiceDataDTO.setContent(bigDecimal.toPlainString());
                doctorServiceDataDTO.setUnit("年");
            }
            doctorServiceDataList.add(doctorServiceDataDTO);
        } catch (Exception e) {
            logger.error("DoctorHomePageDoctorDataScript->获取从业年限异常=》", e);
        }
    }
}
