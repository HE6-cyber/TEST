package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiseaseLabelDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiseaseLabelInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.evaluate.client.dto.DiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 疾病标签信息构建组件【第五层】-该组件已废弃
 *
 * @author pengdeman
 * @date 2021-04-09 17:08
 */
@Deprecated
@Slf4j
@Component("floor5")
public class DiseaseLabelsServiceUnitImpl implements DoctorListSearchServiceUnit {

    /**
     * 医生列表显示疾病标签数量
     */
    private final int DEFAULT_DISEASE_LABELS_SIZE = 3;

    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor5_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {


        try {
            // 可配置不显示疾病标签的医生
            Map<String, Object> floor5Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR5_CONFIG_KEY);
            List<Long> dontShowDoctorIds = new ArrayList<>();
            if (MapUtils.isNotEmpty(floor5Config) && Objects.nonNull(floor5Config.get(DuccConstant.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID))) {
                dontShowDoctorIds = (List<Long>) floor5Config.get(DuccConstant.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID);
            }
            List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams = doctorInfoDtoMap.values().stream().map(doctorInfoDTO-> {
                DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
                doctorDiseaseLabelParam.setDoctorId(doctorInfoDTO.getDoctorId());
                doctorDiseaseLabelParam.setTenantId(doctorInfoDTO.getTenantId());
                return doctorDiseaseLabelParam;
            } ).collect(Collectors.toList());
            List<DoctorDiseaseLabelClientDTO> doctorDiseaseLabelClientDTOS = doctorEvaluationRemoteService.queryDoctorDiseaseLabel(doctorDiseaseLabelParams);
            if(CollectionUtils.isNotEmpty(doctorDiseaseLabelClientDTOS)){
                Map<Long,DoctorDiseaseLabelClientDTO> diseaseLabelClientDTOMap = doctorDiseaseLabelClientDTOS.stream().collect(Collectors.toMap(DoctorDiseaseLabelClientDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
                for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
                    DiseaseLabelInfoDTO diseaseLabelInfoDto = new DiseaseLabelInfoDTO();
                    DoctorDiseaseLabelClientDTO doctorDiseaseLabelClientDTO = diseaseLabelClientDTOMap.get(doctorListItemDto.getDoctorId());
                    if(Objects.nonNull(doctorDiseaseLabelClientDTO) && Objects.nonNull(doctorDiseaseLabelClientDTO.getDiseaseLabelClientDTOS())){
                        List<DiseaseLabelClientDTO> diseaseLabels = doctorDiseaseLabelClientDTO.getDiseaseLabelClientDTOS().stream().filter(d
                                -> d.getCount() != null && !"全部".equals(d.getDisease())).sorted(Comparator.comparingInt(DiseaseLabelClientDTO::getCount)
                                .reversed()).collect(Collectors.toList());
                        diseaseLabels = diseaseLabels.size() > DEFAULT_DISEASE_LABELS_SIZE ? diseaseLabels.subList(0, DEFAULT_DISEASE_LABELS_SIZE) : diseaseLabels;
                        List<DiseaseLabelDTO> diseaseLabelDtos = Lists.newArrayListWithCapacity(diseaseLabels.size());
                        diseaseLabels.forEach(diseaseLabel -> {
                            DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
                            diseaseLabelDTO.setDisease(diseaseLabel.getDisease());
                            String countStr;
                            if (Objects.nonNull(diseaseLabel.getCount()) && diseaseLabel.getCount() > 10000) {
                                countStr = BigDecimal.valueOf((float)diseaseLabel.getCount()/10000).setScale(1, BigDecimal.ROUND_HALF_UP)+"万";
                            } else {
                                countStr = Objects.nonNull(diseaseLabel.getCount()) ? diseaseLabel.getCount().toString() : "0";
                            }
                            diseaseLabelDTO.setCount(countStr);
                            diseaseLabelDtos.add(diseaseLabelDTO);
                        });
                        diseaseLabelInfoDto.setDiseaseLabels(diseaseLabelDtos);
                        if (!dontShowDoctorIds.contains(doctorListItemDto.getDoctorId())) {
                            doctorListItemDto.setDiseaseLabelInfo(diseaseLabelInfoDto);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("DiseaseLabelsServiceUnitImpl -> buildDoctorListInfo -> error:", e);
        }

    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor5", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        try {
            log.info("DiseaseLabelsServiceUnitImpl componentExecute->doctorInfoMap={}", JsonUtil.toJSONString(doctorInfoMap));
            log.info("DiseaseLabelsServiceUnitImpl componentExecute->doctorListSearchSuppor={}", JsonUtil.toJSONString(doctorListSearchSuppor));
            log.info("DiseaseLabelsServiceUnitImpl componentExecute->doctorItemList={}", JsonUtil.toJSONString(doctorItemList));
            // 可配置不显示疾病标签的医生
            Map<String, Object> floor5Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR5_CONFIG_KEY);
            List<Long> dontShowDoctorIds = new ArrayList<>();
            if (MapUtils.isNotEmpty(floor5Config) && Objects.nonNull(floor5Config.get(DuccConstant.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID))) {
                dontShowDoctorIds = (List<Long>) floor5Config.get(DuccConstant.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID);
            }
            List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams = doctorInfoMap.values().stream().map(doctorInfoDTO-> {
                DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
                doctorDiseaseLabelParam.setDoctorId(doctorInfoDTO.getDoctorId());
                doctorDiseaseLabelParam.setTenantId(doctorInfoDTO.getTenantId());
                return doctorDiseaseLabelParam;
            } ).collect(Collectors.toList());
            List<DoctorDiseaseLabelClientDTO> doctorDiseaseLabelClientDTOS = doctorEvaluationRemoteService.queryDoctorDiseaseLabel(doctorDiseaseLabelParams);
            if(CollectionUtils.isNotEmpty(doctorDiseaseLabelClientDTOS)){
                Map<Long,DoctorDiseaseLabelClientDTO> diseaseLabelClientDTOMap = doctorDiseaseLabelClientDTOS.stream().collect(Collectors.toMap(DoctorDiseaseLabelClientDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
                for (DoctorListItemDTO doctorListItemDto : doctorItemList) {
                    DiseaseLabelInfoDTO diseaseLabelInfoDto = new DiseaseLabelInfoDTO();
                    DoctorDiseaseLabelClientDTO doctorDiseaseLabelClientDTO = diseaseLabelClientDTOMap.get(doctorListItemDto.getDoctorId());
                    if(Objects.nonNull(doctorDiseaseLabelClientDTO) && Objects.nonNull(doctorDiseaseLabelClientDTO.getDiseaseLabelClientDTOS())){
                        List<DiseaseLabelClientDTO> diseaseLabels = doctorDiseaseLabelClientDTO.getDiseaseLabelClientDTOS().stream().filter(d
                                -> d.getCount() != null && !"全部".equals(d.getDisease())).sorted(Comparator.comparingInt(DiseaseLabelClientDTO::getCount)
                                .reversed()).collect(Collectors.toList());
                        diseaseLabels = diseaseLabels.size() > DEFAULT_DISEASE_LABELS_SIZE ? diseaseLabels.subList(0, DEFAULT_DISEASE_LABELS_SIZE) : diseaseLabels;
                        List<DiseaseLabelDTO> diseaseLabelDtos = Lists.newArrayListWithCapacity(diseaseLabels.size());
                        diseaseLabels.forEach(diseaseLabel -> {
                            DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
                            diseaseLabelDTO.setDisease(diseaseLabel.getDisease());
                            String countStr;
                            if (Objects.nonNull(diseaseLabel.getCount()) && diseaseLabel.getCount() > 10000) {
                                countStr = BigDecimal.valueOf((float)diseaseLabel.getCount()/10000).setScale(1, BigDecimal.ROUND_HALF_UP)+"万";
                            } else {
                                countStr = Objects.nonNull(diseaseLabel.getCount()) ? diseaseLabel.getCount().toString() : "0";
                            }
                            diseaseLabelDTO.setCount(countStr);
                            diseaseLabelDtos.add(diseaseLabelDTO);
                        });
                        diseaseLabelInfoDto.setDiseaseLabels(diseaseLabelDtos);
                        if (!dontShowDoctorIds.contains(doctorListItemDto.getDoctorId())) {
                            doctorListItemDto.setDiseaseLabelInfo(diseaseLabelInfoDto);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("DiseaseLabelsServiceUnitImpl -> buildDoctorListInfo -> error:", e);
        }
    }

    /**
     * 生成医生疾病标签列表缓存key
     *
     * @param doctorId 医生id
     * @return 缓存key
     */
    private String generateCacheKey(Long doctorId) {
        return "doctor_disease_labels_"+doctorId;
    }
}
