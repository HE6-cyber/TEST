package com.jd.newnethp.diag.front.center.service.label.impl;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorLabelConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccSwitchConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.label.LabelService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.hospital.EntityTagRelationExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagRelationClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.tag.HospitalTagDTO;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoBaseQueryClientParam;
import com.jdh.nethp.doctor.base.client.param.hospital.HospitalInfoListQueryClientParam;
import com.jdh.nethp.doctor.base.client.param.hospital.tag.HospitalTagQueryParam;
import com.jdh.nethp.doctor.base.client.param.relation.EntityTagRelationParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 标签处理
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class LabelServiceImpl implements LabelService {

    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Autowired
    private EntityTagRelationExportServiceRpc entityTagRelationExportServiceRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Value("${ducc-env}")
    private String env;
    @Autowired
    private VegaService vegaService;

    @Override
    public Map<Long, Integer> getHospitalSortTopByIds(List<Long> hospitalIdList) {
        try {
            if (CollectionUtil.isEmpty(hospitalIdList)) {
                return new HashMap<>();
            }
            if (hospitalIdList.size() == 1) {
                HospitalInfoBaseQueryClientParam param = new HospitalInfoBaseQueryClientParam();
                param.setHospitalId(hospitalIdList.get(0));
                HospitalDetailInfoClientDTO hospitalDto = hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(param);
                if (Objects.nonNull(hospitalDto) && Objects.nonNull(hospitalDto.getHospitalId()) && Objects.nonNull(hospitalDto.getHospitalSortTop())) {
                    Map<Long, Integer> result = new HashMap();
                    result.put(hospitalDto.getHospitalId(), hospitalDto.getHospitalSortTop());
                    return result;
                }
            } else {
                HospitalInfoListQueryClientParam param = new HospitalInfoListQueryClientParam();
                param.setPageIndex(1);
                param.setPageSize(100);
                param.setHospitalIdSet(new HashSet<>(hospitalIdList));
                List<HospitalDetailInfoClientDTO> hospitalDetailInfoClients = hospitalInfoSearchExportClientRpc.queryHospitalInfoListFromEs(param);

                if (CollectionUtil.isNotEmpty(hospitalDetailInfoClients)){
                    return hospitalDetailInfoClients.stream().filter(hospitalDetailInfo -> (Objects.nonNull(hospitalDetailInfo.getHospitalId()) && Objects.nonNull(hospitalDetailInfo.getHospitalSortTop())))
                            .collect(Collectors.toMap(HospitalDetailInfoClientDTO::getHospitalId, HospitalDetailInfoClientDTO::getHospitalSortTop, (key1, key2) -> key2));
                }
            }
        } catch (Exception e) {
            log.error("LabelServiceImpl->getHospitalSortTopByIds->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_LABEL_SERVICE_GET_HOSPITAL_SORT_TOP_BY_IDS, String.format("通过医院id查询医院排名异常，logid:%s, 异常信息：%s",MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return new HashMap<>();
    }

    @Override
    public List<HospitalTagDTO> getHospitalDepartTagList(Long hospitalId, String secondDepartId) {
        List<HospitalTagDTO> hospitalTagList = null;
        try {
            if (Objects.isNull(hospitalId) || Objects.isNull(secondDepartId)) {
                return hospitalTagList;
            }
            HospitalTagQueryParam param = new HospitalTagQueryParam();
            param.setHospitalId(hospitalId);
            //1=科室标签
            param.setTagType(1);
            param.setRelationId(secondDepartId);
            List<HospitalTagDTO> hospitalTags = hospitalInfoSearchExportClientRpc.queryHospitalTagList(param);
            if (CollectionUtil.isNotEmpty(hospitalTags)){
                if(FrontConstant.PRODUCTION_ENV.equals(env)){
                    hospitalTagList = hospitalTags.stream().filter(v -> Integer.valueOf(1).equals(v.getStatus()) && v.getEnvFlag() != null && v.getEnvFlag() == 2).collect(Collectors.toList());
                }else {
                    hospitalTagList = hospitalTags.stream().filter(v -> Integer.valueOf(1).equals(v.getStatus()) && v.getEnvFlag() != null && v.getEnvFlag() == 1).collect(Collectors.toList());
                }
            }
        } catch (Exception e){
            log.error("LabelServiceImpl->getHospitalDepartTagList->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_LABEL_SERVICE_GET_HOSPITAL_DEPART_TAG_LIST, String.format("获取医院科室标签异常，logid:%s, 异常信息：%s",MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return hospitalTagList;
    }

    @Override
    public Map<String, Map<Integer, List<EntityTagInfoClientDTO>>> getDoctorTagInfoMap(String usageScenario, List<Long> doctorIdList) {
        Map<String, Map<Integer, List<EntityTagInfoClientDTO>>> doctorTagInfoMap = new HashMap<>();
        // 降级
        Boolean doctorTagDegraded = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccSwitchConstant.DOCTOR_TAG_DEGRADED, false);
        if (doctorTagDegraded) {
            log.info("LabelServiceImpl->getDoctorTagInfoMap->doctorTag Degraded!");
            return doctorTagInfoMap;
        }
        if (StringUtil.isBlank(usageScenario)) {
            log.error("LabelServiceImpl->getDoctorTagInfoMap->使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (CollectionUtils.isEmpty(doctorIdList)) {
            log.info("LabelServiceImpl->getDoctorTagInfoMap->doctorIdList is null!");
            return doctorTagInfoMap;
        }
        EntityTagRelationParam entityTagRelationParam = new EntityTagRelationParam();
        entityTagRelationParam.setEntityType(2);
        entityTagRelationParam.setTagType(3);
        entityTagRelationParam.setEntityIdList(doctorIdList.stream().map(String::valueOf).collect(Collectors.toList()));
        List<EntityTagRelationClientDTO> entityTagRelationList = entityTagRelationExportServiceRpc.queryEntityTagInfoList(usageScenario, entityTagRelationParam);
        if (CollectionUtils.isEmpty(entityTagRelationList)) {
            log.info("LabelServiceImpl->getDoctorTagInfoMap->未查到标签信息，医生id集合={}", JsonUtil.toJSONString(doctorIdList));
            return doctorTagInfoMap;
        }
        for (EntityTagRelationClientDTO entityTagRelation : entityTagRelationList) {
            doctorTagInfoMap.put(entityTagRelation.getEntityId(), entityTagRelation.getEntityTagDTOMap());
        }
        log.info("LabelServiceImpl->getDoctorTagInfoMap->doctorTagInfoMap={}", JsonUtil.toJSONString(doctorTagInfoMap));
        return doctorTagInfoMap;
    }

    @Override
    public List<DoctorTagDTO> doctorLabelBuilder(Map<Integer, List<EntityTagInfoClientDTO>> tagInfoMap, String configKey) {
        log.info("LabelServiceImpl->doctorLabelBuilder->tagInfoMap={}, configKey={}", JsonUtil.toJSONString(tagInfoMap), configKey);
        if (MapUtils.isEmpty(tagInfoMap)) {
            log.info("LabelServiceImpl->doctorLabelBuilder->configKey {} tagInfo is null", configKey);
            return null;
        }
        try {
            List<DoctorTagDTO> result = Lists.newArrayListWithCapacity(tagInfoMap.size());
            Map<String, Object> param = new HashMap<>();
            param.put("tagInfoMap", tagInfoMap);
            param.put("configKey", configKey);
            param.put("result", result);
            vegaService.executeScript("FrontFassDoctorLabelBuilder", param);
            log.info("LabelServiceImpl->doctorLabelBuilder->result={}", JsonUtil.toJSONString(result));
            return result;
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_TAG_PROCESS_ERROR, "LabelServiceImpl->doctorLabelBuilder error：" + e.getMessage());
            log.error("LabelServiceImpl->doctorLabelBuilder error", e);
        }
        return null;
    }
}
