package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.label.LabelService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.hospital.EntityTagRelationExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagRelationClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.relation.EntityTagRelationParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生标签组件
 * 存在两种标签：
 *      1、为医生详情属性标签，如三甲、名医、力荐、本地等，使用通用标签配置common_label_config作为标签配置化
 *      2、为医生标签对象需要解析doctorInfoDto.getDoctorTagSearchDTOMap，如自营医生、专科带头人等，使用营销标签配置marketing_label_config
 *
 * @author pengdeman
 */
@Slf4j
@Component("doctorLabel")
public class DoctorLabelUnitImpl implements DoctorListSearchServiceUnit {

    @Autowired
    private LbsServiceRpc lbsServiceRpc;

    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGwExportRpc;

    @Autowired
    private DoctorBasicService doctorBasicService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private LabelService labelService;

    @Autowired
    private EntityTagRelationExportServiceRpc entityTagRelationExportServiceRpc;

    @Value("${ducc-env}")
    private String env;


    @Override
    @JProfiler(jKey = "doctor_list_frame_doctorLabel_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos, DoctorListSearchSupportDTO doctorListSearchSuppor) {

        log.info("doctor_list_frame_doctorLabel->userPin={}", doctorListSearchSuppor.getPin());

        Map<String, Object> doctorLabelConfig = new HashMap<>(16);
        if (Objects.nonNull(doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DOCTOR_LABEL))) {
            doctorLabelConfig = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DOCTOR_LABEL);
        }
        // 营销标签保留数量配置
        Integer marketingLabelSize = 3;
        if (MapUtils.isNotEmpty(doctorLabelConfig) && Objects.nonNull(doctorLabelConfig.get(DoctorListConfigConstants.MARKETING_LABEL_SIZE))) {
            marketingLabelSize = (Integer) doctorLabelConfig.get(DoctorListConfigConstants.MARKETING_LABEL_SIZE);
        }
        // 本地标签排除私立医院配置
        List<String> excluedHospitals = new ArrayList<>();
        if (MapUtils.isNotEmpty(doctorLabelConfig) && Objects.nonNull(doctorLabelConfig.get(DoctorListConfigConstants.EXCLUED_HOSPITALS))) {
            excluedHospitals = (List<String>) doctorLabelConfig.get(DoctorListConfigConstants.EXCLUED_HOSPITALS);
        }

        // 获取是否本地医生标签
        Map<Long, Boolean> localLabelYn = this.judgeLocalLabel(doctorInfoDtoMap, doctorListSearchSuppor, doctorListItemDtos, excluedHospitals);

        // 解析通用标签配置
        Map<String, Object> commonLabelConfig = this.parseCommonLabelConfig();

        Integer finalMarketingLabelSize = marketingLabelSize;
        doctorListItemDtos.forEach(doctorListItemDto -> {
            try {
                DoctorInfoDTO doctorInfoDto = doctorInfoDtoMap.get(doctorListItemDto.getDoctorId());
                if (Objects.isNull(doctorInfoDto)) {
                    return;
                }
                // 营销标签集合
                List<DoctorTagDTO> marketingLabel = this.buildMarketingLabel(doctorInfoDto, commonLabelConfig, finalMarketingLabelSize);
                // 一般标签集合
                List<DoctorTagDTO> generalLabel = this.buildGeneralLabel(doctorInfoDto, commonLabelConfig, localLabelYn);

//                DoctorLabelDTO doctorLabel = new DoctorLabelDTO();
//                doctorLabel.setMarketingLabel(marketingLabel);
//                doctorLabel.setGeneralLabel(generalLabel);
                doctorListItemDto.getDoctorLabel().setGeneralLabel(generalLabel);
                doctorListItemDto.getDoctorLabel().setMarketingLabel(marketingLabel);

                log.info("doctor_list_frame_doctorLabel->doctorLabel={}", JsonUtil.toJSONString(doctorListItemDto.getDoctorLabel()));
            } catch (Exception e) {
                log.error("doctor_list_frame_doctorLabel->doctorLabel error=", e);
                Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表组件【%s】处理医生标签异常，logid:%s", "doctorLabel", MDC.get(SystemConstant.RX_LOGID)));
            }
        });
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_doctorLabel", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        log.info("doctor_list_frame_doctorLabel->componentExecute->userPin={}", doctorListSearchSuppor.getPin());

        Map<String, Object> doctorLabelConfig = new HashMap<>(16);
        if (Objects.nonNull(doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DOCTOR_LABEL))) {
            doctorLabelConfig = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DOCTOR_LABEL);
        }
        // 本地标签排除私立医院配置
        List<String> excluedHospitals = new ArrayList<>();
        if (MapUtils.isNotEmpty(doctorLabelConfig) && Objects.nonNull(doctorLabelConfig.get(DoctorListConfigConstants.EXCLUED_HOSPITALS))) {
            excluedHospitals = (List<String>) doctorLabelConfig.get(DoctorListConfigConstants.EXCLUED_HOSPITALS);
        }

        // 获取是否本地医生标签
        Map<Long, Boolean> localLabelYn = this.judgeLocalLabelNew(doctorInfoMap, doctorListSearchSuppor, doctorItemList, excluedHospitals);

        // 批量查询医院排名信息
        List<Long> hospitalIdList = doctorInfoMap.values().stream().map(DoctorDetailInfoDTO::getHospitalId).collect(Collectors.toList());
        Map<Long, Integer> hospitalSortTopMap = labelService.getHospitalSortTopByIds(hospitalIdList);

        //批量查询科室标签
        Map<String, List<EntityTagRelationClientDTO>> entityTagRelationMap = this.getEntityTagRelationMap(hospitalIdList);

        // 解析通用标签配置
        Map<String, Object> commonLabelConfig = this.parseCommonLabelConfig();
        doctorItemList.forEach(doctorListItemDto -> {
            try {
                DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(doctorListItemDto.getDoctorId());
                if (Objects.isNull(doctorInfoDto)) {
                    return;
                }
                Map<String, Object> param = new HashMap<>(8);
                param.put("doctorDetail", doctorInfoDto);
                param.put("commonLabelConfig", commonLabelConfig);
                param.put("localLabelYn", localLabelYn);
                param.put("doctorListItem", doctorListItemDto);
                param.put("hospitalSortTopMap", hospitalSortTopMap);
                param.put("entityTagRelationMap", entityTagRelationMap);
                vegaService.executeScript("DoctorListLabelScript", param);
                log.info("doctor_list_frame_doctorLabel->componentExecute->doctorLabel={}", JsonUtil.toJSONString(doctorListItemDto.getDoctorLabel()));
            } catch (Exception e) {
                log.error("doctor_list_frame_doctorLabel->componentExecute->doctorLabel error=", e);
                Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表组件【%s】处理医生标签异常，logid:%s", "doctorLabel", MDC.get(SystemConstant.RX_LOGID)));
            }
        });
    }

    /**
     * 批量查询科室标签信息
     * key：医院id_科室id
     *
     * @param hospitalIdList 医生id
     * @return 科室标签信息
     */
    private Map<String, List<EntityTagRelationClientDTO>> getEntityTagRelationMap(List<Long> hospitalIdList) {
        Map<String, List<EntityTagRelationClientDTO>> entityTagRelationMap = new HashMap<>();

        // 批量查科室降级
        Boolean departmentLabelDegraded = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccSwitchConstant.DEPARTMENT_LABEL_DEGRADED, false);
        if (departmentLabelDegraded) {
            return entityTagRelationMap;
        }

        if (CollectionUtils.isEmpty(hospitalIdList)) {
            return entityTagRelationMap;
        }
        EntityTagRelationParam entityTagRelationParam = new EntityTagRelationParam();
        entityTagRelationParam.setEntityType(1);
        entityTagRelationParam.setTagType(1);
        entityTagRelationParam.setEntityIdList(hospitalIdList.stream().map(String::valueOf).collect(Collectors.toList()));
        List<EntityTagRelationClientDTO> entityTagRelationList = entityTagRelationExportServiceRpc.queryEntityTagInfoList("DoctorLabelUnitImpl", entityTagRelationParam);
        if (CollectionUtils.isEmpty(entityTagRelationList)) {
            log.info("getEntityTagRelationDTOMap->未查到实体标签信息，医生id集合={}", JsonUtil.toJSONString(hospitalIdList));
            return entityTagRelationMap;
        }
        // 过滤有效状态
        entityTagRelationList = entityTagRelationList.stream().filter(e -> e.getStatus() == 1).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(entityTagRelationList)) {
            log.info("getEntityTagRelationDTOMap->没有有效状态的实体标签记录");
            return entityTagRelationMap;
        }
        // 过滤环境标识
        if (FrontConstant.PRODUCTION_ENV.equals(env)) {
            entityTagRelationList = entityTagRelationList.stream().filter(e -> (Objects.nonNull(e.getEnvFlag()) && e.getEnvFlag() == 2)).collect(Collectors.toList());
        } else {
            entityTagRelationList = entityTagRelationList.stream().filter(e -> (Objects.nonNull(e.getEnvFlag()) && e.getEnvFlag() == 1)).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(entityTagRelationList)) {
            log.info("getEntityTagRelationDTOMap->没有当前环境标识的实体标签记录");
            return entityTagRelationMap;
        }
        for (EntityTagRelationClientDTO entityTagRelation : entityTagRelationList) {
            String key = entityTagRelation.getEntityId()+"_"+entityTagRelation.getRelationId();
            entityTagRelationMap.computeIfAbsent(key, e -> new ArrayList<>()).add(entityTagRelation);
        }
        log.info("getEntityTagRelationDTOMap->entityTagRelationDTOMap={}", JsonUtil.toJSONString(entityTagRelationMap));
        return entityTagRelationMap;
    }

    private Map<Long, Boolean> judgeLocalLabelNew(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList, List<String> excluedHospitals) {
        Map<Long, Boolean> localLabelYn = Maps.newHashMapWithExpectedSize(doctorItemList.size());

        // 本地标签降级
        Boolean localLabelDegraded = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccSwitchConstant.LOCAL_LABEL_DEGRADED, false);
        if (localLabelDegraded) {
            return localLabelYn;
        }

        try {
            // 获取当前用户的省市code
            Division userDivison = this.getDivison(doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LNG),doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LAT));
            // 查询医院信息，判断是否是本地医生
            Map<Long, HospitalDetailInfoClientDTO> hospiatalMap = (userDivison==null) ? Collections.emptyMap() : hospitalBaseSearchGwExportRpc.queryHospitalInfoMapById(doctorInfoMap.values().stream().map(DoctorDetailInfoDTO::getHospitalId).distinct().collect(Collectors.toList()));

            doctorItemList.forEach(itemDTO -> {
                DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(itemDTO.getDoctorId());
                //判断是否是本地医生，用户的省份code 和医院的省份code是一样，并排除几个私立医院
                boolean isExclueHospital = excluedHospitals.contains(String.valueOf(doctorInfoDto.getHospitalId()));
                HospitalDetailInfoClientDTO hospital = hospiatalMap.get(doctorInfoDto.getHospitalId());
                boolean isLocalDoctor = !isExclueHospital && hospital != null && hospital.getProvinceId() != null && userDivison != null && String.valueOf(hospital.getProvinceId()).equals(userDivison.getProvinceId());
                localLabelYn.put(itemDTO.getDoctorId(), isLocalDoctor);
            });
        } catch (Exception e) {
            log.error("doctor_list_frame_doctorLabel->judgeLocalLabelNew->error=", e);
        }

        log.info("doctor_list_frame_doctorLabel->judgeLocalLabelNew->localLabelYn={}", JsonUtil.toJSONString(localLabelYn));
        return localLabelYn;
    }

    /**
     * 判断是否为本地标签
     * 可以降级不展示本地标签
     * 内部调用了两个RPC：
     *  1、根据经纬度查询地址：lbsServiceRpc.getDivisionByP2p
     *  2、根据医院id查医院信息：hospitalBaseSearchGwExportRpc.queryHospitalInfoMapById
     *
     * @param doctorInfoDtoMap 医生信息
     * @param doctorListSearchSuppor 扩展参数
     * @param doctorListItemDtos 医生列表
     * @param excluedHospitals 本地标签排除私立医院
     * @return 是否本地标签
     */
    private Map<Long, Boolean> judgeLocalLabel(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorListItemDtos, List<String> excluedHospitals) {

        Map<Long, Boolean> localLabelYn = Maps.newHashMapWithExpectedSize(doctorListItemDtos.size());

        // 本地标签降级
        Boolean localLabelDegraded = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccSwitchConstant.LOCAL_LABEL_DEGRADED, false);
        if (localLabelDegraded) {
            return localLabelYn;
        }

        try {
            // 获取当前用户的省市code
            Division userDivison = this.getDivison(doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LNG),doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LAT));
            // 查询医院信息，判断是否是本地医生
            Map<Long, HospitalDetailInfoClientDTO> hospiatalMap = (userDivison==null) ? Collections.emptyMap() : hospitalBaseSearchGwExportRpc.queryHospitalInfoMapById(doctorInfoDtoMap.values().stream().map(DoctorInfoDTO::getHospitalId).distinct().collect(Collectors.toList()));

            doctorListItemDtos.forEach(itemDTO -> {
                DoctorInfoDTO doctorInfoDto = doctorInfoDtoMap.get(itemDTO.getDoctorId());
                //判断是否是本地医生，用户的省份code 和医院的省份code是一样，并排除几个私立医院
                boolean isExclueHospital = excluedHospitals.contains(String.valueOf(doctorInfoDto.getHospitalId()));
                HospitalDetailInfoClientDTO hospital = hospiatalMap.get(doctorInfoDto.getHospitalId());
                boolean isLocalDoctor = !isExclueHospital && hospital != null && hospital.getProvinceId() != null && userDivison != null && String.valueOf(hospital.getProvinceId()).equals(userDivison.getProvinceId());
                localLabelYn.put(itemDTO.getDoctorId(), isLocalDoctor);
            });
        } catch (Exception e) {
            log.error("doctor_list_frame_doctorLabel->judgeLocalLabel->error=", e);
        }

        log.info("doctor_list_frame_doctorLabel->judgeLocalLabel->localLabelYn={}", JsonUtil.toJSONString(localLabelYn));
        return localLabelYn;
    }

    /**
     * 获取用户省份
     *
     * @param lng 经度
     * @param lat 纬度
     * @return 地址信息
     */
    public Division getDivison(Object lng,Object lat){
        if(Objects.isNull(lng) || Objects.isNull(lat)){
            return null;
        }
        double lngConv;
        double latConv;
        try{
            lngConv= Double.parseDouble(lng.toString());
            latConv= Double.parseDouble(lat.toString());
        }catch (Exception e){
            log.error("doctor_list_frame_doctorLabel->getDivison,经纬度 格式不对:{},{}",lng,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }

    /**
     * 解析普通标签配置
     *
     * @return 普通标签
     */
    private Map<String, Object> parseCommonLabelConfig() {
        Map<String, Object> commonLabelConfig = Maps.newHashMapWithExpectedSize(16);
        try {
            String commonLabelConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorLabelConstants.COMMON_LABEL_CONFIG);
            if (StringUtil.isEmpty(commonLabelConfigString)) {
                return commonLabelConfig;
            }
            commonLabelConfig = JSON.parseObject(commonLabelConfigString, Map.class);
            log.info("doctor_list_frame_doctorLabel->parseCommonLabelConfig->commonLabelConfig={}", JsonUtil.toJSONString(commonLabelConfig));
            return commonLabelConfig;
        } catch (Exception e) {
            log.error("doctor_list_frame_doctorLabel->parseCommonLabelConfig->error=", e);
        }
        return commonLabelConfig;
    }

    /**
     * 构建营销标签
     *  ①、专科中心带头人 > 名医 > 力荐（后续计划改成京选医生） > 自营医生最多展示两个
     *  ②、可处方 不可处方常显
     *
     * @param doctorInfoDto 医生信息
     * @param commonLabelConfig 通用标签配置
     * @return 医生营销标签
     */
    private List<DoctorTagDTO> buildMarketingLabel(DoctorInfoDTO doctorInfoDto, Map<String, Object> commonLabelConfig, Integer marketingLabelSize) {
        List<DoctorTagDTO> marketingLabel = new LinkedList<>();
        // 获取医生营销标签信息
        Map<Integer, List<DoctorTagSearchDTO>> tagMap = doctorInfoDto.getDoctorTagSearchDTOMap();
        if (MapUtils.isNotEmpty(tagMap)) {
            // 自营医生+专科中心带头人
            Map<Integer, List<DoctorTagClientDTO>> convertResult = doctorBasicService.doctorTagBeanConvert(tagMap);
            if (MapUtils.isNotEmpty(convertResult)) {
                List<DoctorTagDTO> doctorLabel = doctorBasicService.processDoctorTag(convertResult, DoctorListConfigConstants.MARKETING_LABEL_CONFIG);
                if (CollectionUtils.isNotEmpty(doctorLabel)) {
                    marketingLabel.addAll(doctorLabel);
                }
            }
        }
        // 名医标签
        if (Objects.nonNull(doctorInfoDto.getFamous()) && doctorInfoDto.getFamous() && Objects.nonNull(commonLabelConfig.get(DoctorListConfigConstants.FAMOUS_DOCTOR))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorListConfigConstants.FAMOUS_DOCTOR).toString(), DoctorTagDTO.class));
        }
        // 力荐标签
        if (Objects.nonNull(doctorInfoDto.getFullRecommend()) && doctorInfoDto.getFullRecommend() && Objects.nonNull(commonLabelConfig.get(DoctorListConfigConstants.FULL_RECOMMEND_DOCTOR))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorListConfigConstants.FULL_RECOMMEND_DOCTOR).toString(),  DoctorTagDTO.class));
        }
        // 开方标签
        if(Objects.nonNull(doctorInfoDto.getOpenRx()) && doctorInfoDto.getOpenRx() && Objects.nonNull(commonLabelConfig.get(DoctorListConfigConstants.OPEN_RX))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorListConfigConstants.OPEN_RX).toString(), DoctorTagDTO.class));
        }
        if(Objects.nonNull(doctorInfoDto.getOpenRx()) && !doctorInfoDto.getOpenRx() && Objects.nonNull(commonLabelConfig.get(DoctorListConfigConstants.NOT_OPEN_RX))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorListConfigConstants.NOT_OPEN_RX).toString(), DoctorTagDTO.class));
        }

        // 标签排序
        marketingLabel = marketingLabel.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort)).collect(Collectors.toList());
        // 标签截取
        if (marketingLabel.size() > marketingLabelSize) {
            marketingLabel = marketingLabel.subList(0, marketingLabelSize);
        }
        return marketingLabel;
    }

    /**
     * 构建一般标签
     *
     * @param doctorInfoDto 医生信息
     * @param commonLabelConfig 通用标签配置
     * @return 医生一般标签
     */
    private List<DoctorTagDTO> buildGeneralLabel(DoctorInfoDTO doctorInfoDto, Map<String, Object> commonLabelConfig, Map<Long, Boolean> localLabelYn) {
        List<DoctorTagDTO> generalLabel = new LinkedList<>();

        // 三甲标签
        if(Objects.nonNull(doctorInfoDto.getHospitalGradeId()) && doctorInfoDto.getHospitalGradeId() == 3 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS))){
            generalLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS).toString(), DoctorTagDTO.class));
        }

        // 本地标签
//        if (MapUtils.isNotEmpty(localLabelYn) && Objects.nonNull(localLabelYn.get(doctorInfoDto.getDoctorId())) && localLabelYn.get(doctorInfoDto.getDoctorId())) {
//            generalLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.LOCAL_DOCTOR).toString(), DoctorTagDTO.class));
//        }

        return generalLabel;
    }
}
