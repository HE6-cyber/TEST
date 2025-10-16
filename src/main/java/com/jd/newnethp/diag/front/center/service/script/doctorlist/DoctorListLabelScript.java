package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorLabelConstants;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagRelationClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生列表标签处理脚本
 *
 * @author pengdeman
 */
public class DoctorListLabelScript extends SingletonScript {

    @Autowired
    private DoctorBasicService doctorBasicService;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {

        logger.info("DoctorListLabelScript->binding={}", JsonUtil.toJSONString(binding));
        if (Objects.isNull(binding.getVariable("doctorDetail")) || Objects.isNull(binding.getVariable("doctorListItem"))) {
            return null;
        }

        List<DoctorTagDTO> marketingLabel = new LinkedList<>();
        List<DoctorTagDTO> generalLabel = new LinkedList<>();

        DoctorDetailInfoDTO doctorDetail = (DoctorDetailInfoDTO) binding.getVariable("doctorDetail");
        Map<String, Object> commonLabelConfig = Objects.nonNull(binding.getVariable("commonLabelConfig")) ? (Map<String, Object>) binding.getVariable("commonLabelConfig") : new HashMap<>();
        Map<Long, Boolean> localLabelYn = Objects.nonNull(binding.getVariable("localLabelYn")) ? (Map<Long, Boolean>) binding.getVariable("localLabelYn") : new HashMap<>();
        DoctorListItemDTO doctorListItem = (DoctorListItemDTO) binding.getVariable("doctorListItem");
        Map<Long, Integer> hospitalSortTopMap = Objects.nonNull(binding.getVariable("hospitalSortTopMap")) ? (Map<Long, Integer>) binding.getVariable("hospitalSortTopMap") : new HashMap<>();
        Map<String, List<EntityTagRelationClientDTO>> entityTagRelationMap = (Map<String, List<EntityTagRelationClientDTO>>) binding.getVariable("entityTagRelationMap");

        if (Objects.nonNull(doctorDetail.getFamous()) && doctorDetail.getFamous() && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.FAMOUS_DOCTOR))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.FAMOUS_DOCTOR).toString(), DoctorTagDTO.class));
        }
        if(Objects.nonNull(doctorDetail.getOpenRx()) && doctorDetail.getOpenRx() && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.OPEN_RX))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.OPEN_RX).toString(), DoctorTagDTO.class));
        }
        if(Objects.nonNull(doctorDetail.getOpenRx()) && !doctorDetail.getOpenRx() && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.NOT_OPEN_RX))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.NOT_OPEN_RX).toString(), DoctorTagDTO.class));
        }

        // 获取医生营销标签信息
        Map<Integer, List<DoctorTagSearchDTO>> tagMap = doctorDetail.getDoctorTagSearchDTOMap();
        try {
            if (MapUtils.isNotEmpty(tagMap)) {
                Map<Integer, List<DoctorTagClientDTO>> convertResult = doctorBasicService.doctorTagBeanConvertNew(tagMap);
                if (MapUtils.isNotEmpty(convertResult)) {

                    List<DoctorTagDTO> doctorLabel = doctorBasicService.processDoctorTag(convertResult, DoctorLabelConstants.DOCTOR_LABEL_CONFIG);
                    if (CollectionUtils.isNotEmpty(doctorLabel)) {
                        marketingLabel.addAll(doctorLabel);
                    }
                    // 单病种权威标签特殊处理，此标签数量会无限增加，所有需要特殊处理
                    if (Objects.nonNull(convertResult.get(FrontConstant.DOCTOR_TAG_LEVEL_10515))
                            && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.SINGLE_DISEASE))) {
                        DoctorTagDTO singleDisease = JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.SINGLE_DISEASE).toString(), DoctorTagDTO.class);
                        List<DoctorTagClientDTO> doctorTagSearchs = convertResult.get(FrontConstant.DOCTOR_TAG_LEVEL_10515);
                        singleDisease.setTagContent(doctorTagSearchs.get(0).getDictionaryDesc());
                        marketingLabel.add(singleDisease);
                        doctorListItem.setBackgroundImg("https://img11.360buyimg.com/imagetools/jfs/t1/160410/14/40108/5772/64dc8064Fcc1abf2e/0d1dc1d789648e01.png");

                        // 如果存在单病种标签则移除名医标签
                        marketingLabel = marketingLabel.stream().filter(doctorTagDTO -> !"famousDoctor".equals(doctorTagDTO.getTagField())).collect(Collectors.toList());
                    }
                }
            }
            // 设置返回标签数量
            Integer marketingLabelSize = null;
            // 标签排序
            marketingLabel = marketingLabel.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
            // 标签截取
            if (Objects.nonNull(marketingLabelSize) && marketingLabel.size() > marketingLabelSize) {
                marketingLabel = marketingLabel.subList(0, marketingLabelSize);
            }

            // 三甲标签
            if(Objects.nonNull(doctorDetail.getHospitalGradeId()) && doctorDetail.getHospitalGradeId() == 3 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS))){
                generalLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS).toString(), DoctorTagDTO.class));
            }

            // 本地标签
//            if (MapUtils.isNotEmpty(localLabelYn) && Objects.nonNull(localLabelYn.get(doctorDetail.getDoctorId())) && localLabelYn.get(doctorDetail.getDoctorId())) {
//                generalLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.LOCAL_DOCTOR).toString(), DoctorTagDTO.class));
//            }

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
            if (Objects.nonNull(doctorDetail.getHospitalId()) && Objects.nonNull(doctorDetail.getSecondDepartId())
                    && entityTagRelationMap.containsKey(doctorDetail.getHospitalId()+"_"+doctorDetail.getSecondDepartId())) {
                List<EntityTagRelationClientDTO> departLabels = entityTagRelationMap.get(doctorDetail.getHospitalId()+"_"+doctorDetail.getSecondDepartId());
                for (EntityTagRelationClientDTO departLabel : departLabels) {
                    DoctorTagDTO doctorTagDto = hospitalTags.get(departLabel.getTagId());
                    if (Objects.nonNull(doctorTagDto) && doctorTagDto.getShowFlag()){
                        doctorTagDto.setTagField(departLabel.getTagId());
                        doctorTagDto.setTagContent(departLabel.getTagName());
                        generalLabel.add(doctorTagDto);
                        showHospitalTop = Boolean.FALSE;
                    }
                }
            }
            if (showHospitalTop) {
                // 医院排名标签
                if (Objects.nonNull(hospitalSortTopMap.get(doctorDetail.getHospitalId()))) {
                    DoctorTagDTO doctorTag = hospitalTags.get(hospitalSortTopMap.get(doctorDetail.getHospitalId()).toString());
                    if(Objects.nonNull(doctorTag) && doctorTag.getShowFlag()){
                        generalLabel.add(doctorTag);
                    }
                }
            }
            generalLabel = generalLabel.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
//        DoctorLabelDTO doctorLabel = new DoctorLabelDTO();
//        doctorLabel.setMarketingLabel(marketingLabel);
//        doctorLabel.setGeneralLabel(generalLabel);
            doctorListItem.getDoctorLabel().setGeneralLabel(generalLabel);
            doctorListItem.getDoctorLabel().setMarketingLabel(marketingLabel);
        } catch (Exception e) {
            logger.error("DoctorListLabelScript_error,e=",e);
        }

        return null;
    }
}
