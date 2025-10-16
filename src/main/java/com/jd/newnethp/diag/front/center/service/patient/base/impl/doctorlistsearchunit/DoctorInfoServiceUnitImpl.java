package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.ProfessionInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生信息构建组件【第一层】
 *
 * @author pengdeman
 * @date 2021-04-08 10:58
 */
@Slf4j
@Component("floor1")
public class DoctorInfoServiceUnitImpl implements DoctorListSearchServiceUnit {

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private DoctorBasicService doctorBasicService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor1_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {
        Map<Long, String> personalProfile = new HashMap<>(8);
        try {
            if (Objects.nonNull(doctorListSearchSuppor) && Objects.nonNull(doctorListSearchSuppor.getParamContext()) && Objects.nonNull(doctorListSearchSuppor.getParamContext().get("personalProfile"))) {
                personalProfile = (Map<Long, String>) doctorListSearchSuppor.getParamContext().get("personalProfile");
            }
        } catch (Exception e) {
            log.info("doctor_list_frame_floor1->个人简介解析异常");
        }
        Map<Long, String> finalPersonalProfile = personalProfile;

        doctorListItemDtos.forEach(doctorListItemDto -> {
            DoctorInfoDTO doctorInfoDto = doctorInfoDtoMap.get(doctorListItemDto.getDoctorId());
            if (Objects.nonNull(doctorInfoDto)) {
                //构建医生标签
                List<DoctorTagDTO> doctorTags = new ArrayList<>();
                if (Objects.nonNull(doctorInfoDto.getHospitalGradeId()) && doctorInfoDto.getHospitalGradeId() == 3) {
                    doctorTags.add(new DoctorTagDTO("hospitalGradeId", 1, "三甲", 0, true));
                }
                if (Objects.nonNull(doctorInfoDto.getOpenRx()) && doctorInfoDto.getOpenRx()) {
                    doctorTags.add(new DoctorTagDTO("openRx", 1, "可开方", 0,true));
                }

                //获取医生打标map
                Map<Integer, List<DoctorTagSearchDTO>> tagMap = doctorInfoDto.getDoctorTagSearchDTOMap();
                if (MapUtils.isNotEmpty(tagMap)) {
                    log.info("DoctorInfoServiceUnitImpl-->buildDoctorListInfo, doctorTagMap={}", JsonUtil.toJSONString(tagMap));
                    // 处理医生打标标签【医生列表】
                    boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SELF_SUPPORT_DOCTOR_MARK_SWITCH,true);
                    if (flag) {
                        Map<Integer, List<DoctorTagClientDTO>> convertResult = doctorBasicService.doctorTagBeanConvert(tagMap);
                        if (MapUtils.isNotEmpty(convertResult)) {
                            List<DoctorTagDTO> doctorTag = doctorBasicService.processDoctorTag(convertResult, DuccConstant.DOCTOR_TAG_SHOW_CONFIG);
                            if (CollectionUtils.isNotEmpty(doctorTag)) {
                                doctorTags.addAll(doctorTag);
                                doctorTags = doctorTags.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
                            }
                        }
                    }
                    //获取医生营销标签
                    List<DoctorTagSearchDTO> doctorMarketingTags = tagMap.get(FrontConstant.DOCTOR_TAG_MARKETING);
                    if (CollectionUtils.isNotEmpty(doctorMarketingTags)) {
                        //获取营销标签展示配置
                        Map<String, Object> floor1Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR1_CONFIG_KEY);
                        if (MapUtils.isNotEmpty(floor1Config)) {
                            Map<String, Object> marketingTagsConfig = (Map<String, Object>) floor1Config.get(DuccConstant.FLOOR1_MARKETING_TAGS);
                            //将医生营销类标签封装统一返回
                            if (MapUtils.isNotEmpty(marketingTagsConfig)) {
                                for (DoctorTagSearchDTO marketingTag : doctorMarketingTags) {
                                    Map<String, Object> item = (Map<String, Object>) marketingTagsConfig.get(marketingTag.getDictionaryId().toString());
                                    if (MapUtils.isNotEmpty(item) && Objects.nonNull(item.get("tagType")) && Objects.nonNull(item.get("tagContent"))) {
                                        Integer tagSort  = Objects.nonNull(item.get("tagSort")) ? Integer.parseInt(item.get("tagSort").toString()) : 0;
                                        doctorTags.add(new DoctorTagDTO(marketingTag.getDictionaryId().toString(), Integer.getInteger(item.get("tagType").toString()), item.get("tagContent").toString(), tagSort, true));
                                    }
                                }
                            }
                        }
                    }
                }
                //其他组件可能修改
                if(doctorListItemDto.getDoctorInfo() == null){
                    synchronized (doctorListItemDto){
                        if(doctorListItemDto.getDoctorInfo() == null){
                            DoctorBaseInfoDTO doctorBaseInfoDto = new DoctorBaseInfoDTO();
                            doctorBaseInfoDto.setDoctorTagList(doctorTags);
                            BeanUtils.copyProperties(doctorInfoDto, doctorBaseInfoDto);
                            doctorListItemDto.setDoctorInfo(doctorBaseInfoDto);
                        }
                    }
                }
                DoctorBaseInfoDTO doctorBaseInfoDto=doctorListItemDto.getDoctorInfo();
                if (Objects.nonNull(doctorBaseInfoDto.getFamous()) && Objects.nonNull(doctorBaseInfoDto.getFullRecommend())
                        && doctorBaseInfoDto.getFamous() && doctorBaseInfoDto.getFullRecommend()) {
                    doctorBaseInfoDto.setFullRecommend(null);
                }
                doctorBaseInfoDto.setDoctorTagList(doctorTags);
                doctorBaseInfoDto.setPersonalProfile(finalPersonalProfile.get(doctorInfoDto.getDoctorId()));
            }
        });
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor1", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        doctorItemList.forEach(doctorListItemDto -> {
            DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(doctorListItemDto.getDoctorId());
            if (Objects.nonNull(doctorInfoDto)) {
                //构建医生标签
                List<DoctorTagDTO> doctorTags = new ArrayList<>();
                if (Objects.nonNull(doctorInfoDto.getHospitalGradeId()) && doctorInfoDto.getHospitalGradeId() == 3) {
                    doctorTags.add(new DoctorTagDTO("hospitalGradeId", 1, "三甲", 0, true));
                }
                if (Objects.nonNull(doctorInfoDto.getOpenRx()) && doctorInfoDto.getOpenRx()) {
                    doctorTags.add(new DoctorTagDTO("openRx", 1, "可开方", 0, true));
                }

                //获取医生打标map
                Map<Integer, List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO>> tagMap = doctorInfoDto.getDoctorTagSearchDTOMap();
                if (MapUtils.isNotEmpty(tagMap)) {
                    log.info("doctor_list_frame_floor1-->componentExecute, doctorTagMap={}", JsonUtil.toJSONString(tagMap));
                    // 处理医生打标标签【医生列表】
                    boolean flag = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.SELF_SUPPORT_DOCTOR_MARK_SWITCH,true);
                    if (flag) {
                        Map<Integer, List<DoctorTagClientDTO>> convertResult = doctorBasicService.doctorTagBeanConvertNew(tagMap);
                        if (MapUtils.isNotEmpty(convertResult)) {
                            List<DoctorTagDTO> doctorTag = doctorBasicService.processDoctorTag(convertResult, DuccConstant.DOCTOR_TAG_SHOW_CONFIG);
                            if (CollectionUtils.isNotEmpty(doctorTag)) {
                                doctorTags.addAll(doctorTag);
                                doctorTags = doctorTags.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
                            }
                        }
                    }
                    Boolean marketingSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "floor1_marketing_tags_switch", true);
                    if (marketingSwitch) {
                        //获取医生营销标签
                        List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO> doctorMarketingTags = tagMap.get(FrontConstant.DOCTOR_TAG_MARKETING);
                        if (CollectionUtils.isNotEmpty(doctorMarketingTags)) {
                            //获取营销标签展示配置
                            Map<String, Object> floor1Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR1_CONFIG_KEY);
                            if (MapUtils.isNotEmpty(floor1Config)) {
                                Map<String, Object> marketingTagsConfig = (Map<String, Object>) floor1Config.get(DuccConstant.FLOOR1_MARKETING_TAGS);
                                //将医生营销类标签封装统一返回
                                if (MapUtils.isNotEmpty(marketingTagsConfig)) {
                                    for (com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO marketingTag : doctorMarketingTags) {
                                        Map<String, Object> item = (Map<String, Object>) marketingTagsConfig.get(marketingTag.getDictionaryId().toString());
                                        if (MapUtils.isNotEmpty(item) && Objects.nonNull(item.get("tagType")) && Objects.nonNull(item.get("tagContent"))) {
                                            Integer tagSort  = Objects.nonNull(item.get("tagSort")) ? Integer.parseInt(item.get("tagSort").toString()) : 0;
                                            doctorTags.add(new DoctorTagDTO(marketingTag.getDictionaryId().toString(), Integer.getInteger(item.get("tagType").toString()), item.get("tagContent").toString(), tagSort, true));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                //其他组件可能修改
                if(doctorListItemDto.getDoctorInfo() == null){
                    synchronized (doctorListItemDto){
                        if(doctorListItemDto.getDoctorInfo() == null){
                            DoctorBaseInfoDTO doctorBaseInfoDto = new DoctorBaseInfoDTO();
                            doctorBaseInfoDto.setDoctorTagList(doctorTags);
                            BeanUtils.copyProperties(doctorInfoDto, doctorBaseInfoDto);
                            doctorListItemDto.setDoctorInfo(doctorBaseInfoDto);
                            doctorListItemDto.setOperationalOpenRxStatus(doctorInfoDto.getOperationalOpenRxStatus());
                        }
                    }
                }
                DoctorBaseInfoDTO doctorBaseInfoDto = doctorListItemDto.getDoctorInfo();
                Boolean marketingSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "floor1_marketing_tags_switch", true);
                if (marketingSwitch) {
                    doctorBaseInfoDto.setDoctorTagList(doctorTags);
                }
                if (Objects.nonNull(doctorInfoDto.getDoctorIntro())) {
                    doctorBaseInfoDto.setPersonalProfile(doctorInfoDto.getDoctorIntro().replaceAll("\"" , "'"));
                }
                // 医生职业
                if (Objects.nonNull(doctorInfoDto.getProfessionInfoList())) {
                    try {
                        doctorListItemDto.setProfessionInfoList(JsonUtil.parseArray(JsonUtil.toJSONString(doctorInfoDto.getProfessionInfoList()), ProfessionInfoDTO.class));
                    } catch (Exception e) {
                        log.error("doctor_list_frame_floor1->componentExecute->getProfessionInfoList() error", e);
                    }
                }
                doctorBaseInfoDto.setSettled(Objects.isNull(doctorBaseInfoDto.getSettled()) || doctorBaseInfoDto.getSettled());
            }
        });
    }
}
