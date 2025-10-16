package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.ActivityTypeAndTagTypeRefEnum;
import com.jd.newnethp.diag.front.center.common.enums.DoctorTagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.FloatingWindowTypeEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.FloatingWindowInfoDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生主页-浮窗信息构建
 *
 * @author pengdeman
 * @date 2021-04-15 11:33
 */
@Slf4j
@Component("floatingWindow")
public class FloatingWindowUnitImpl implements DoctorDetailServiceUnit {

    @Resource
    private ActivityService activityService;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_floatingWindow", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse,
                                      DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        Map<String, Object> floatingWindowConfig = (Map<String, Object>) doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.FLOATING_WINDOW);
        log.info("doctor_detail_frame_floatingWindow->floatingWindowConfig: {}", floatingWindowConfig);
        if (MapUtils.isEmpty(floatingWindowConfig)) {
            return;
        }

        List<FloatingWindowInfoDTO> floatingWindowInfos = Lists.newArrayListWithCapacity(8);

        // 构建直播浮窗信息
        Map<String, Object> liveStreamConfig = (Map<String, Object>) floatingWindowConfig.get(FloatingWindowTypeEnum.LIVE_STREAMING.getTypeKey());
        if (MapUtils.isNotEmpty(liveStreamConfig) && Objects.nonNull(doctorDetail.getDoctorTagDTOMap())
                && Objects.nonNull(doctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING))) {
            List<DoctorTagClientDTO> baseDoctorTags = doctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING).stream()
                    .filter(doctorTag -> DoctorTagTypeEnum.LIVE.getTagId().equals(doctorTag.getDictionaryId())).collect(Collectors.toList());
            if (baseDoctorTags.size() > 0) {
                FloatingWindowInfoDTO floatingWindowInfo = new FloatingWindowInfoDTO();
                floatingWindowInfo.setFloatingWindowName(Objects.isNull(liveStreamConfig.get(DoctorDetailConstant.FLOATING_WINDOW_NAME)) ? null : liveStreamConfig.get(DoctorDetailConstant.FLOATING_WINDOW_NAME).toString());
                floatingWindowInfo.setImgUrl(Objects.isNull(liveStreamConfig.get(DoctorDetailConstant.FLOATING_WINDOW_IMGURL)) ? null : liveStreamConfig.get(DoctorDetailConstant.FLOATING_WINDOW_IMGURL).toString());
                floatingWindowInfo.setFloatingWindowType(FloatingWindowTypeEnum.LIVE_STREAMING.getTypeKey());

                //获取直播背景图片和视频信息
                Map<String, String> liveBackGroundUrlMap = (Map<String, String>) liveStreamConfig.get(DoctorDetailConstant.LIVE_BACKGROUND_URL);
                Map<String, String> liveVideoUrlMap = (Map<String, String>) liveStreamConfig.get(DoctorDetailConstant.LIVE_VIDEO_URL);
                if (MapUtils.isNotEmpty(liveBackGroundUrlMap)) floatingWindowInfo.setTagBackgroundUrl(liveBackGroundUrlMap.get(doctorDetail.getDoctorId().toString()));
                if (MapUtils.isNotEmpty(liveVideoUrlMap)) floatingWindowInfo.setTagBackgroundVideoUrl(liveVideoUrlMap.get(doctorDetail.getDoctorId().toString()));
                //获取直播浮窗跳转地址
                Map<String, String> liveTargetUrlMap = (Map<String, String>) liveStreamConfig.get(DoctorDetailConstant.LIVE_TARGET_URL);
                if (MapUtils.isNotEmpty(liveTargetUrlMap)) floatingWindowInfo.setTagUrl(liveTargetUrlMap.get(doctorDetail.getDoctorId().toString()));

                floatingWindowInfos.add(floatingWindowInfo);
            }
        }

        // 构建义诊浮窗信息
        Map<String, String> charityClinicsConfig = (Map<String, String>) floatingWindowConfig.get(FloatingWindowTypeEnum.CHARITY_CLINICS.getTypeKey());
        List<Long> doctorIds = Collections.singletonList(doctorDetail.getDoctorId());
        Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);
        List<Integer> activityTypes = activityMap.values().stream().map(ActivitySkuDTO::getActivityType).collect(Collectors.toList());
        if(activityTypes.contains(ActivityTypeAndTagTypeRefEnum.VOLUNTEER_DIAG_ACTIVITY.getActivityType())){

            FloatingWindowInfoDTO floatingWindowInfo = new FloatingWindowInfoDTO();
            floatingWindowInfo.setFloatingWindowName(charityClinicsConfig.get(DoctorDetailConstant.FLOATING_WINDOW_NAME));
            floatingWindowInfo.setImgUrl(charityClinicsConfig.get(DoctorDetailConstant.FLOATING_WINDOW_IMGURL));
            floatingWindowInfo.setTagUrl(charityClinicsConfig.get(DoctorDetailConstant.FLOATING_WINDOW_TARGETURL));
            floatingWindowInfo.setFloatingWindowType(FloatingWindowTypeEnum.CHARITY_CLINICS.getTypeKey());
            floatingWindowInfos.add(floatingWindowInfo);

        }
        log.info("doctor_detail_frame_floatingWindow->floatingWindowInfos: {}", JsonUtil.toJSONString(floatingWindowInfos));
        doctorDetailResponse.setFloatingWindowInfos(floatingWindowInfos);
    }
}
