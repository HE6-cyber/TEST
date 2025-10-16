package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.SceneCodeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生服务列表信息构建组件
 * IM推荐医生列表专用组件，配置于：im_recommend_doctor_list、preDiag_recommend_doctor_list
 *
 * @author pengdeman
 */
@Slf4j
@Service("imDoctorService")
public class IMDoctorServiceInfoImpl implements DoctorListSearchServiceUnit {

    @Resource
    private ActivityService activityService;
    @Autowired
    private VegaService vegaService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_imDoctorService_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {
        try {
            log.info("IMDoctorServiceInfoImpl -> buildDoctorListInfo -> doctorInfoDtoMap:{}", JsonUtil.toJSONString(doctorInfoDtoMap));
            if (MapUtils.isNotEmpty(doctorInfoDtoMap)) {
                // 查询医生的义诊活动信息
                List<Long> doctorIds = doctorInfoDtoMap.values().stream().map(DoctorInfoDTO::getDoctorId).collect(Collectors.toList());
                Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);

                for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
                    if (CollectionUtil.isEmpty(doctorListItemDto.getServiceList())) {
                        continue;
                    }
                    Map<String, Object> floor6Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR6_CONFIG_KEY);
                    Map<String, Map<String, Object>> doctorServiceConfig = (Map<String, Map<String, Object>>) floor6Config.get(DuccConstant.FLOOR6_DOCTOR_SERVICE_INFO);

                    Services commonTextService = null;
                    Services roundTexService = null;
                    for (Services services : doctorListItemDto.getServiceList()) {
                        //服务基本属性为空，跳过当前循环
                        if (StringUtil.hasBlank(services.getSceneCode()) || services.getServiceTypeId() == null
                                || services.getBusinessTypeId() == null) {
                            continue;
                        }
                        String serviceKey = services.getServiceTypeId() + "-" + services.getBusinessTypeId()+ "-" + services.getSceneCode();
                        //配置中不存在当前服务，跳过当前循环
                        if (!doctorServiceConfig.containsKey(serviceKey)) {
                            continue;
                        }
                        services.setServiceTypeName(doctorServiceConfig.get(serviceKey).get(DuccConstant.FLOOR6_SERVICE_NAME).toString());
                        // 通过医生id和skuId获取义诊活动信息
                        ActivitySkuDTO activitySku = activityMap.get(doctorListItemDto.getDoctorId() + "-" + services.getSkuId());
                        //如果存在义诊服务，设置义诊属性，结束循环
                        if (Objects.nonNull(activitySku)) {
                            services.setActivityType(activitySku.getActivityType());
                            services.setActivityRemainingNum(activitySku.getRemainingNum());
                            //如果活动剩余名额大于0，设置该服务实时价格为活动价,否则设置为京东价
                            services.setJdPrice(activitySku.getRemainingNum() > 0 ? activitySku.getActivityPrice().toString() : services.getJdPrice());
                            commonTextService = services;
                            break;
                        }

                        if (SceneCodeEnum.ROUND.getCode().equals(services.getSceneCode())) {
                            roundTexService = services;
                        } else {
                            commonTextService = services;
                        }
                    }
                    //如果存在轮次图文时，优先展示轮次图文
                    if (Objects.nonNull(roundTexService)) {
                        doctorListItemDto.setServiceList(Arrays.asList(roundTexService));
                        continue;
                    }
                    if (Objects.nonNull(commonTextService)) {
                        doctorListItemDto.setServiceList(Arrays.asList(commonTextService));
                    } else {
                        doctorListItemDto.setServiceList(null);
                    }

                }
            }
        } catch (Exception e) {
            log.error("IMDoctorServiceInfoImpl -> buildDoctorListInfo -> error:", e);
        }
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_imDoctorService", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> detailInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        try {
            log.info("IMDoctorServiceInfoImpl -> buildDoctorListInfo -> detailInfoMap:{}", JsonUtil.toJSONString(detailInfoMap));
            Map<String, Object> param = new HashMap<>();
            param.put("detailInfoMap", detailInfoMap);
            param.put("doctorListSearchSuppor", doctorListSearchSuppor);
            param.put("doctorItemList", doctorItemList);
            vegaService.executeScript("ImDoctorServiceScript", param);
        } catch (Exception e) {
            log.error("IMDoctorServiceInfoImpl -> buildDoctorListInfo -> error:", e);
        }
    }
}