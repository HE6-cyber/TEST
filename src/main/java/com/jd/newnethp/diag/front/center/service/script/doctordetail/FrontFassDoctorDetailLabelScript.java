package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorLabelConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorLabelDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.label.LabelService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.tag.HospitalTagDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 新版医生标签处理脚本
 *
 * @author pengdeman
 */
public class FrontFassDoctorDetailLabelScript extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private LabelService labelService;

    @Override
    public Object run(Binding binding) {

        if (!binding.hasVariable("doctorDetail") || !binding.hasVariable("doctorDetailResponse")) {
            logger.info("FrontFassDoctorDetailLabelScript->入参为空！");
            return null;
        }

        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("doctorDetail");
        DoctorDetailConfigDTO doctorDetailResponse = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailResponse");

        List<DoctorTagDTO> marketingLabel = new LinkedList<>();
        // 解析通用标签配置【三甲】、【本地】、【处方】
        Map<String, Object> commonLabelConfig = Maps.newHashMapWithExpectedSize(16);
        String commonLabelConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorLabelConstants.COMMON_TAG_CONFIG);
        if (StringUtil.isNotEmpty(commonLabelConfigString)) {
            commonLabelConfig = JSON.parseObject(commonLabelConfigString, Map.class);
        }

        if(Objects.nonNull(doctorDetail.getOperationalOpenRxStatus()) && doctorDetail.getOperationalOpenRxStatus() == 1 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.OPEN_RX))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.OPEN_RX).toString(), DoctorTagDTO.class));
        }
        if(Objects.nonNull(doctorDetail.getOperationalOpenRxStatus()) && doctorDetail.getOperationalOpenRxStatus() != 1 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.NOT_OPEN_RX))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.NOT_OPEN_RX).toString(), DoctorTagDTO.class));
        }

        // 医生标签，目前取年度好医生
        Map<String, Map<Integer, List<EntityTagInfoClientDTO>>> doctorTagInfoMap = labelService.getDoctorTagInfoMap("FrontFassDoctorDetailLabelScript", Lists.newArrayList(doctorDetail.getDoctorId()));
        if (Objects.nonNull(doctorDetail.getDoctorId()) && Objects.nonNull(doctorTagInfoMap.get(doctorDetail.getDoctorId().toString()))) {
            Map<Integer, List<EntityTagInfoClientDTO>> doctorTagInfoItem = doctorTagInfoMap.get(doctorDetail.getDoctorId().toString());
            if (Objects.nonNull(doctorTagInfoItem.get(DoctorLabelConstants.DOCTOR_TAG_YEAR_GOOD_DOCTOR_ID))
                    && doctorTagInfoItem.get(DoctorLabelConstants.DOCTOR_TAG_YEAR_GOOD_DOCTOR_ID).size() > 0) {
                DoctorTagDTO goodDoctorTag = new DoctorTagDTO();
                goodDoctorTag.setTagSort(8);
                goodDoctorTag.setTagField(DoctorLabelConstants.DOCTOR_TAG_YEAR_GOOD_DOCTOR_ID.toString());
                goodDoctorTag.setTagType(2);
                goodDoctorTag.setTagContent(doctorTagInfoItem.get(DoctorLabelConstants.DOCTOR_TAG_YEAR_GOOD_DOCTOR_ID).size()+"届京东好医生");
                goodDoctorTag.setShowFlag(true);
                Map<String, Object> extendInfo = new HashMap<>();
                Map<String, Object> tagDetail = new HashMap<>();
                tagDetail.put("title", "荣膺"+doctorTagInfoItem.get(DoctorLabelConstants.DOCTOR_TAG_YEAR_GOOD_DOCTOR_ID).size()+"届京东好医生");
                tagDetail.put("tagIntro", "\"京东好医生\"是由京东互联网医院根据医生真实线上服务的患者量、回复情况、患者评价等因子综合评选出来最受患者认可的\"好医生\"。");
                List<Map<String, Object>> tagListInfo = new ArrayList<>();
                List<EntityTagInfoClientDTO> tagList = doctorTagInfoItem.get(DoctorLabelConstants.DOCTOR_TAG_YEAR_GOOD_DOCTOR_ID);
                for (EntityTagInfoClientDTO tag : tagList) {
                    Map<String, Object> tagListInfoItem = new HashMap<>();
                    tagListInfoItem.put("tagName", tag.getTagName());
                    tagListInfoItem.put("icon", "");
                    tagListInfo.add(tagListInfoItem);
                }
                tagDetail.put("tagList", tagListInfo);
                extendInfo.put("tagDetail", tagDetail);
                goodDoctorTag.setExtendInfo(extendInfo);
                marketingLabel.add(goodDoctorTag);
            }

            // 解析主数据标签【名医】【京东精选】、【院士】、【自营医生】、【单病种标签】
            List<DoctorTagDTO> doctorTag = labelService.doctorLabelBuilder(doctorTagInfoItem, DoctorLabelConstants.DOCTOR_TAG_CONFIG);
            if (CollectionUtil.isNotEmpty(doctorTag)) {
                marketingLabel.addAll(doctorTag);
            }
        }

        // 【院士】>【单病种权威】>【名医】同时存在时只展示优先级最高的
        List<DoctorTagDTO> filterYuanShi =marketingLabel.stream().filter(m -> DoctorLabelConstants.DOCTOR_TAG_ACADEMICIAN_ID.equals(m.getTagField())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(filterYuanShi)) {
            List<DoctorTagDTO> singleDisease =marketingLabel.stream().filter(m -> DoctorLabelConstants.SINGLE_DISEASE.equals(m.getTagField())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(singleDisease)) {
                // 如果存在单病种标签则移除名医标签
                marketingLabel = marketingLabel.stream().filter(doctorTagDTO -> !DoctorLabelConstants.FAMOUS_DOCTOR.equals(doctorTagDTO.getTagField())).collect(Collectors.toList());
            }
        } else {
            // 如果存在院士标签则移除名医/单病种标签
            marketingLabel = marketingLabel.stream().filter(doctorTagDTO -> (!DoctorLabelConstants.FAMOUS_DOCTOR.equals(doctorTagDTO.getTagField()) && !DoctorLabelConstants.SINGLE_DISEASE.equals(doctorTagDTO.getTagField()))).collect(Collectors.toList());
        }

        // 医院标签处理
        String hospitalLabelConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorLabelConstants.HOSPITAL_TAG_CONFIG, "");
        if (StringUtil.isNotBlank(hospitalLabelConfig)) {
            Map<String, Object> hospitalLabelConfigMap = JsonUtil.parseObject(hospitalLabelConfig, Map.class);
            if (Objects.nonNull(hospitalLabelConfigMap.get(DoctorLabelConstants.SHOW_LABEL))) {
                Map<String, DoctorTagDTO> hospitalTags = (Map<String, DoctorTagDTO>) hospitalLabelConfigMap.get(DoctorLabelConstants.SHOW_LABEL);
                // 【科室前十】标签和【百强医院】标签互斥，存在科室前十不展示医院排名
                Boolean showHospitalTop = Boolean.TRUE;
                List<HospitalTagDTO> hospitalDepartTagList = labelService.getHospitalDepartTagList(doctorDetail.getHospitalId(), doctorDetail.getSecondDepartId().toString());
                if (CollectionUtil.isNotEmpty(hospitalDepartTagList)){
                    for (HospitalTagDTO hospitalDepartTag : hospitalDepartTagList) {
                        DoctorTagDTO DoctorTagDto = hospitalTags.get(hospitalDepartTag.getTagId());
                        if (Objects.nonNull(DoctorTagDto) && DoctorTagDto.getShowFlag()){
                            DoctorTagDto.setTagField("topTenDepartment");
                            DoctorTagDto.setTagContent(hospitalDepartTag.getTagName());
                            marketingLabel.add(DoctorTagDto);
                            showHospitalTop = Boolean.FALSE;
                        }
                    }
                }
                if (showHospitalTop) {
                    Map<Long, Integer> hospitalSortTopMap = labelService.getHospitalSortTopByIds(Collections.singletonList(doctorDetail.getHospitalId()));
                    if (Objects.nonNull(hospitalSortTopMap.get(doctorDetail.getHospitalId()))) {
                        DoctorTagDTO doctorTagDto = hospitalTags.get(hospitalSortTopMap.get(doctorDetail.getHospitalId()).toString());
                        if(Objects.nonNull(doctorTagDto) && doctorTagDto.getShowFlag()){
                            doctorTagDto.setTagField("hospitalTop");
                            marketingLabel.add(doctorTagDto);
                        }
                    }
                }
            }
        }
        // 标签排序
        marketingLabel = marketingLabel.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());

        // 医院前面的第一行标签
        List<DoctorTagDTO> generalLabel = new LinkedList<>();
        // 心理咨询师professionType6 或者是心理治疗师professionType17 不展示三甲标签
        Boolean showTopThreeHospitals = true;
        if (Objects.nonNull(doctorDetail.getProfessionInfoList()) && Objects.nonNull(doctorDetail.getProfessionInfoList().get(0))
                && Objects.nonNull(doctorDetail.getProfessionInfoList().get(0).getProfessionType())) {
            Integer professionType = doctorDetail.getProfessionInfoList().get(0).getProfessionType();
            if (professionType == 6 || professionType == 17) {
                showTopThreeHospitals = false;
            }
        }
        if(showTopThreeHospitals && Objects.nonNull(doctorDetail.getHospitalGradeId()) && doctorDetail.getHospitalGradeId() == 3 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS))){
            generalLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS).toString(), DoctorTagDTO.class));
        }
        DoctorLabelDTO doctorLabel = doctorDetailResponse.getDoctorLabel();
        if (doctorLabel == null){
            doctorLabel = new DoctorLabelDTO();
        }
        doctorLabel.setGeneralLabel(generalLabel);
        doctorLabel.setMarketingLabel(marketingLabel);
        doctorDetailResponse.setDoctorLabel(doctorLabel);
        return null;
    }
}
