package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 好评率、接诊人数、平均响应时间等反馈信息构建组件
 *
 * @author pengdeman
 */
@Slf4j
@Component("feedbackInfo")
public class FeedbackInfoUnitImpl implements DoctorListSearchServiceUnit {

    @Autowired
    DuccUtil duccUtil;
    @Autowired
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;
    @Autowired
    private DoctorFeedbackInfoService doctorFeedbackInfoService;
    @Autowired
    private VegaService vegaService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_feedbackInfo_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos, DoctorListSearchSupportDTO doctorListSearchSuppor) {
        log.info("doctor_list_frame_feedbackInfo->start={}", System.currentTimeMillis());

        for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {

            DoctorInfoDTO doctorInfo = doctorInfoDtoMap.get(doctorListItemDto.getDoctorId());
            if (Objects.isNull(doctorInfo)) {
                continue;
            }

            try {
                FeedbackInfoDTO feedbackInfo = new FeedbackInfoDTO();
                feedbackInfo.setPatientEvaluationRate(doctorFeedbackInfoService.patientEvaluationRateProcess(doctorInfo.getPatientEvaluationRate()));
                feedbackInfo.setReceivePatientNum(doctorFeedbackInfoService.receivePatientNumProcess(doctorInfo.getReceivePatientNum()));
                if (Objects.nonNull(doctorInfo.getAverageResponseTime())) {
                    DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(doctorInfo.getDoctorId());
                    feedbackInfo.setAverageResponseTimeDTO(responseTimeDTO);
                }
                Double averageResponseTime = doctorInfo.getAverageResponseTime();
                log.info("doctor_detail_frame_feedbackInfo->feedbackInfo={}, end={} doctorId={} averageResponseTime={}",
                        JsonUtil.toJSONString(feedbackInfo), System.currentTimeMillis(), doctorInfo.getDoctorId(), averageResponseTime);
                doctorListItemDto.setFeedbackInfo(feedbackInfo);
            } catch (Throwable e) {
                log.error("doctor_list_frame_feedbackInfo->buildDoctorListInfo, error:", e);
            }
        }

    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_feedbackInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> detailInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        Map<String, Object> param = Maps.newHashMapWithExpectedSize(8);
        param.put("detailInfoMap", detailInfoMap);
        param.put("doctorItemList", doctorItemList);
        param.put("doctorListSearchSuppor", doctorListSearchSuppor);
        vegaService.executeScript("DoctorListFeedBackInfoScript", param);
    }

}
