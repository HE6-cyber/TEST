package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiseaseLabelInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiseaseLabelDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.evaluate.client.dto.DiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 页面医生列表-疾病标签组件
 *
 * @author pengdeman
 */
@Slf4j
@Component("diseaseLabels")
public class DiseaseLabelsUnitImpl implements DoctorListSearchServiceUnit {

    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_diseaseLabels_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos, DoctorListSearchSupportDTO doctorListSearchSuppor) {
        log.info("doctor_list_frame_diseaseLabels -> userPin={}", doctorListSearchSuppor.getPin());
        try {
            // 获取不显示疾病标签的医生配置
            Map<String, Object> diseaseLabelsConfig = new HashMap<>(16);
            if (Objects.nonNull(doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DISEASE_LABELS_CONFIG))) {
                diseaseLabelsConfig = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DISEASE_LABELS_CONFIG);
            }
            List<Long> dontShowDoctorIds = new ArrayList<>();
            if (MapUtils.isNotEmpty(diseaseLabelsConfig) && Objects.nonNull(diseaseLabelsConfig.get(DoctorListConfigConstants.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID))) {
                dontShowDoctorIds = (List<Long>) diseaseLabelsConfig.get(DoctorListConfigConstants.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID);
            }
            // 获取疾病标签展示数量配置
            Integer showSize = 3;
            if (MapUtils.isNotEmpty(diseaseLabelsConfig) && Objects.nonNull(diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_SIZE))) {
                showSize = (Integer) diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_SIZE);
            }
            // 获取疾病数量单位
            String numberUnit = "";
            if (MapUtils.isNotEmpty(diseaseLabelsConfig) && Objects.nonNull(diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_NUMBER_UNIT))) {
                numberUnit = (String) diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_NUMBER_UNIT);
            }

            // 获取query词
            String queryWord = "";
            if (Objects.nonNull(doctorListSearchSuppor.getDoctorListParam()) && Objects.nonNull(doctorListSearchSuppor.getDoctorListParam().getQuerySentence())) {
                queryWord = doctorListSearchSuppor.getDoctorListParam().getQuerySentence();
            }

            // 构建查询入参
            List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams = doctorInfoDtoMap.values().stream().map(doctorInfoDTO-> {
                DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
                doctorDiseaseLabelParam.setDoctorId(doctorInfoDTO.getDoctorId());
                doctorDiseaseLabelParam.setTenantId(doctorInfoDTO.getTenantId());
                return doctorDiseaseLabelParam;
            } ).collect(Collectors.toList());

            List<DoctorDiseaseLabelClientDTO> doctorDiseaseLabels = doctorEvaluationRemoteService.queryDoctorDiseaseLabel(doctorDiseaseLabelParams);
            if (CollectionUtils.isEmpty(doctorDiseaseLabels)) {
                return;
            }
            Map<Long,DoctorDiseaseLabelClientDTO> diseaseLabelClientDTOMap = doctorDiseaseLabels.stream().collect(Collectors.toMap(DoctorDiseaseLabelClientDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
            for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
                DiseaseLabelInfoDTO diseaseLabelInfoDto = new DiseaseLabelInfoDTO();
                DoctorDiseaseLabelClientDTO doctorDiseaseLabel = diseaseLabelClientDTOMap.get(doctorListItemDto.getDoctorId());
                if(Objects.isNull(doctorDiseaseLabel) || Objects.isNull(doctorDiseaseLabel.getDiseaseLabelClientDTOS())){
                    continue;
                }
                List<DiseaseLabelClientDTO> diseaseLabels = doctorDiseaseLabel.getDiseaseLabelClientDTOS().stream().filter(d
                        -> d.getCount() != null && !"全部".equals(d.getDisease())).sorted(Comparator.comparingInt(DiseaseLabelClientDTO::getCount)
                        .reversed()).collect(Collectors.toList());

                diseaseLabels = diseaseLabels.size() > showSize ? diseaseLabels.subList(0, showSize) : diseaseLabels;
                List<DiseaseLabelDTO> diseaseLabelDtos = Lists.newArrayListWithCapacity(diseaseLabels.size());
                for (DiseaseLabelClientDTO diseaseLabel : diseaseLabels) {
                    DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
                    diseaseLabelDTO.setDisease(diseaseLabel.getDisease());
                    String countStr;
                    if (Objects.nonNull(diseaseLabel.getCount()) && diseaseLabel.getCount() > 10000) {
                        countStr = BigDecimal.valueOf((float)diseaseLabel.getCount()/10000).setScale(1, BigDecimal.ROUND_HALF_UP)+"万";
                    } else {
                        countStr = Objects.nonNull(diseaseLabel.getCount()) ? diseaseLabel.getCount().toString() : "0";
                    }
                    diseaseLabelDTO.setCount(countStr+numberUnit);
                    diseaseLabelDTO.setHighlight((StringUtil.isNotEmpty(queryWord) && diseaseLabel.getDisease().contains(queryWord)) ? 1 : 0);
                    diseaseLabelDtos.add(diseaseLabelDTO);
                }
                // query词命中逻辑，将命中的query词放到前面
                List<DiseaseLabelDTO> sortDiseaseLabelDtos = diseaseLabelDtos.stream().sorted(Comparator.comparing(DiseaseLabelDTO::getHighlight).reversed()).collect(Collectors.toList());
                diseaseLabelInfoDto.setDiseaseLabels(sortDiseaseLabelDtos);
                if (!dontShowDoctorIds.contains(doctorListItemDto.getDoctorId())) {
                    doctorListItemDto.setDiseaseLabelInfo(diseaseLabelInfoDto);
                }
            }
            log.info("doctor_list_frame_diseaseLabels -> end={}, doctorListItemDtos={}", System.currentTimeMillis(), JsonUtil.toJSONString(doctorListItemDtos));
        } catch (Exception e) {
            log.error("doctor_list_frame_diseaseLabels error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DOCTOR_LIST_FRAME_DISEASE_LABELS_ERROR,
                    String.format("医生列表组件diseaseLabels出现异常，log=%s, userPin=%s", MDC.get(SystemConstant.RX_LOGID),doctorListSearchSuppor.getPin()));
        }
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_diseaseLabels", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        log.info("doctor_list_frame_diseaseLabels -> componentExecute-> userPin={}", doctorListSearchSuppor.getPin());
        try {
            // 获取不显示疾病标签的医生配置
            Map<String, Object> diseaseLabelsConfig = new HashMap<>(16);
            if (Objects.nonNull(doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DISEASE_LABELS_CONFIG))) {
                diseaseLabelsConfig = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DISEASE_LABELS_CONFIG);
            }
            List<Long> dontShowDoctorIds = new ArrayList<>();
            if (MapUtils.isNotEmpty(diseaseLabelsConfig) && Objects.nonNull(diseaseLabelsConfig.get(DoctorListConfigConstants.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID))) {
                dontShowDoctorIds = (List<Long>) diseaseLabelsConfig.get(DoctorListConfigConstants.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID);
            }
            // 获取疾病标签展示数量配置
            Integer showSize = 3;
            if (MapUtils.isNotEmpty(diseaseLabelsConfig) && Objects.nonNull(diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_SIZE))) {
                showSize = (Integer) diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_SIZE);
            }
            // 获取疾病数量单位
            String numberUnit = "";
            if (MapUtils.isNotEmpty(diseaseLabelsConfig) && Objects.nonNull(diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_NUMBER_UNIT))) {
                numberUnit = (String) diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_NUMBER_UNIT);
            }

            // 获取query词
            String queryWord = "";
            if (Objects.nonNull(doctorListSearchSuppor.getQueryDoctorListParam()) && Objects.nonNull(doctorListSearchSuppor.getQueryDoctorListParam().getQuerySentence())) {
                queryWord = doctorListSearchSuppor.getQueryDoctorListParam().getQuerySentence();
            }

            // 构建查询入参
            List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams = doctorInfoMap.values().stream().map(doctorInfoDTO-> {
                DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
                doctorDiseaseLabelParam.setDoctorId(doctorInfoDTO.getDoctorId());
                doctorDiseaseLabelParam.setTenantId(doctorInfoDTO.getTenantId());
                return doctorDiseaseLabelParam;
            } ).collect(Collectors.toList());

            List<DoctorDiseaseLabelClientDTO> doctorDiseaseLabels = doctorEvaluationRemoteService.queryDoctorDiseaseLabel(doctorDiseaseLabelParams);
            if (CollectionUtils.isEmpty(doctorDiseaseLabels)) {
                return;
            }
            Map<Long,DoctorDiseaseLabelClientDTO> diseaseLabelClientDTOMap = doctorDiseaseLabels.stream().collect(Collectors.toMap(DoctorDiseaseLabelClientDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
            for (DoctorListItemDTO doctorListItemDto : doctorItemList) {
                DiseaseLabelInfoDTO diseaseLabelInfoDto = new DiseaseLabelInfoDTO();
                DoctorDiseaseLabelClientDTO doctorDiseaseLabel = diseaseLabelClientDTOMap.get(doctorListItemDto.getDoctorId());
                if(Objects.isNull(doctorDiseaseLabel) || Objects.isNull(doctorDiseaseLabel.getDiseaseLabelClientDTOS())){
                    continue;
                }
                List<DiseaseLabelClientDTO> diseaseLabels = doctorDiseaseLabel.getDiseaseLabelClientDTOS().stream().filter(d
                        -> d.getCount() != null && !"全部".equals(d.getDisease())).sorted(Comparator.comparingInt(DiseaseLabelClientDTO::getCount)
                        .reversed()).collect(Collectors.toList());

                diseaseLabels = diseaseLabels.size() > showSize ? diseaseLabels.subList(0, showSize) : diseaseLabels;
                List<DiseaseLabelDTO> diseaseLabelDtos = Lists.newArrayListWithCapacity(diseaseLabels.size());
                for (DiseaseLabelClientDTO diseaseLabel : diseaseLabels) {
                    DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
                    diseaseLabelDTO.setDisease(diseaseLabel.getDisease());
                    String countStr;
                    if (Objects.nonNull(diseaseLabel.getCount()) && diseaseLabel.getCount() > 10000) {
                        countStr = BigDecimal.valueOf((float)diseaseLabel.getCount()/10000).setScale(1, BigDecimal.ROUND_HALF_UP)+"万";
                    } else {
                        countStr = Objects.nonNull(diseaseLabel.getCount()) ? diseaseLabel.getCount().toString() : "0";
                    }
                    diseaseLabelDTO.setCount(countStr+numberUnit);
                    diseaseLabelDTO.setHighlight((StringUtil.isNotEmpty(queryWord) && diseaseLabel.getDisease().contains(queryWord)) ? 1 : 0);
                    diseaseLabelDtos.add(diseaseLabelDTO);
                }
                // query词命中逻辑，将命中的query词放到前面
                List<DiseaseLabelDTO> sortDiseaseLabelDtos = diseaseLabelDtos.stream().sorted(Comparator.comparing(DiseaseLabelDTO::getHighlight).reversed()).collect(Collectors.toList());
                diseaseLabelInfoDto.setDiseaseLabels(sortDiseaseLabelDtos);
                if (!dontShowDoctorIds.contains(doctorListItemDto.getDoctorId())) {
                    doctorListItemDto.setDiseaseLabelInfo(diseaseLabelInfoDto);
                }
            }
            log.info("doctor_list_frame_diseaseLabels -> componentExecute-> end={}, doctorItemList={}", System.currentTimeMillis(), JsonUtil.toJSONString(doctorItemList));
        } catch (Exception e) {
            log.error("doctor_list_frame_diseaseLabels componentExecute-> error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DOCTOR_LIST_FRAME_DISEASE_LABELS_ERROR,
                    String.format("医生列表组件diseaseLabels出现异常，log=%s, userPin=%s", MDC.get(SystemConstant.RX_LOGID),doctorListSearchSuppor.getPin()));
        }
    }
}
