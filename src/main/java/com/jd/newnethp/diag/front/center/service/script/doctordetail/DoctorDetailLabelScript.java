package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorLabelConstants;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.label.LabelService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.tag.HospitalTagDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生详情标签脚本
 *
 * @author pengdeman
 */
public class DoctorDetailLabelScript extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorBasicService doctorBasicService;
    @Autowired
    private LabelService labelService;

    @Override
    public Object run(Binding binding) {

        if (Objects.isNull(binding.getVariable("doctorDetail")) || Objects.isNull(binding.getVariable("doctorDetailResponse"))) {
            logger.info("DoctorDetailLabelScript->入参为空！");
            return null;
        }

        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("doctorDetail");
        DoctorDetailConfigDTO doctorDetailResponse = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailResponse");

        List<DoctorTagDTO> doctorTagList = new LinkedList<>();
        // 解析通用标签配置
        Map<String, Object> commonLabelConfig = Maps.newHashMapWithExpectedSize(16);
        String commonLabelConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorLabelConstants.COMMON_LABEL_CONFIG);
        if (StringUtil.isNotEmpty(commonLabelConfigString)) {
            commonLabelConfig = JSON.parseObject(commonLabelConfigString, Map.class);
        }

        if(Objects.nonNull(doctorDetail.getHospitalGradeId()) && doctorDetail.getHospitalGradeId() == 3 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS))){
            doctorTagList.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS).toString(), DoctorTagDTO.class));
        }
        if(Objects.nonNull(doctorDetail.getOperationalOpenRxStatus()) && doctorDetail.getOperationalOpenRxStatus() == 1 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.OPEN_RX))){
            doctorTagList.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.OPEN_RX).toString(), DoctorTagDTO.class));
        }
        if(Objects.nonNull(doctorDetail.getOperationalOpenRxStatus()) && doctorDetail.getOperationalOpenRxStatus() != 1 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.NOT_OPEN_RX))){
            doctorTagList.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.NOT_OPEN_RX).toString(), DoctorTagDTO.class));
        }
        if (Objects.nonNull(doctorDetail.getFamous()) && doctorDetail.getFamous() && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.FAMOUS_DOCTOR))) {
            doctorTagList.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.FAMOUS_DOCTOR).toString(), DoctorTagDTO.class));
        }

        // 解析主数据标签
        List<DoctorTagDTO> doctorTag = doctorBasicService.processDoctorTag(doctorDetail.getDoctorTagDTOMap(), DoctorLabelConstants.DOCTOR_LABEL_CONFIG);
        if (CollectionUtil.isNotEmpty(doctorTag)) {
            doctorTagList.addAll(doctorTag);
        }

        // 单病种权威标签特殊处理，此标签数量会无限增加，所有需要特殊处理
        if (Objects.nonNull(doctorDetail.getDoctorTagDTOMap()) && Objects.nonNull(doctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_LEVEL_10515))
                && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.SINGLE_DISEASE))) {
            DoctorTagDTO singleDisease = JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.SINGLE_DISEASE).toString(), DoctorTagDTO.class);
            List<DoctorTagClientDTO> doctorTagSearchs = doctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_LEVEL_10515);
            singleDisease.setTagContent(doctorTagSearchs.get(0).getDictionaryDesc());
            doctorTagList.add(singleDisease);
            // 如果存在单病种标签则移除名医标签
            doctorTagList = doctorTagList.stream().filter(doctorTagDTO -> !"famousDoctor".equals(doctorTagDTO.getTagField())).collect(Collectors.toList());
        }

        // 设置返回标签数量
        Integer labelSize = null;
        // 标签排序
        doctorTagList = doctorTagList.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
        if (Objects.nonNull(labelSize) && doctorTagList.size() > labelSize) {
            doctorTagList = doctorTagList.subList(0, labelSize);
        }
        doctorDetailResponse.getDoctorTagList().addAll(doctorTagList);


        // 医院标签处理
        String hospitalLabelConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorLabelConstants.HOSPITAL_LABEL_CONFIG, "");
        if (StringUtil.isBlank(hospitalLabelConfig)) {
            return null;
        }
        Map<String, Object> hospitalLabelConfigMap = JsonUtil.parseObject(hospitalLabelConfig, Map.class);
        if (Objects.isNull(hospitalLabelConfigMap.get(DoctorLabelConstants.SHOW_LABEL))) {
            return null;
        }
        Map<String, DoctorTagDTO> hospitalTags = (Map<String, DoctorTagDTO>) hospitalLabelConfigMap.get(DoctorLabelConstants.SHOW_LABEL);
        // 科室前十标签和医院排名标签互斥，存在科室前十不展示医院排名
        Boolean showHospitalTop = Boolean.TRUE;
        List<DoctorTagDTO> hospitalTagList = new ArrayList<>();
        List<HospitalTagDTO> hospitalDepartTagList = labelService.getHospitalDepartTagList(doctorDetail.getHospitalId(), doctorDetail.getSecondDepartId().toString());
        if (CollectionUtil.isNotEmpty(hospitalDepartTagList)){
            for (HospitalTagDTO hospitalDepartTag : hospitalDepartTagList) {
                DoctorTagDTO DoctorTagDto = hospitalTags.get(hospitalDepartTag.getTagId());
                if (Objects.nonNull(DoctorTagDto) && DoctorTagDto.getShowFlag()){
                    DoctorTagDto.setTagField(hospitalDepartTag.getTagId());
                    DoctorTagDto.setTagContent(hospitalDepartTag.getTagName());
                    hospitalTagList.add(DoctorTagDto);
                    showHospitalTop = Boolean.FALSE;
                }
            }
        }
        if (showHospitalTop) {
            // 批量查询医院排名信息
            Map<Long, Integer> hospitalSortTopMap = labelService.getHospitalSortTopByIds(Collections.singletonList(doctorDetail.getHospitalId()));
            if (Objects.nonNull(hospitalSortTopMap.get(doctorDetail.getHospitalId()))) {
                DoctorTagDTO doctorTagDto = hospitalTags.get(hospitalSortTopMap.get(doctorDetail.getHospitalId()).toString());
                if(Objects.nonNull(doctorTagDto) && doctorTagDto.getShowFlag()){
                    hospitalTagList.add(doctorTagDto);
                }
            }
        }
        doctorDetailResponse.getDoctorTagList().addAll(hospitalTagList);

        return null;
    }
}
