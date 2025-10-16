package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorLabelDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.label.LabelService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.hospital.EntityTagRelationExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.entity.EntityTagRelationClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.relation.EntityTagRelationParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 新版医生列表标签处理脚本
 *
 * @author pengdeman
 */
public class FrontFassDoctorListLabelScript extends SingletonScript {


    @Autowired
    private LbsServiceRpc lbsServiceRpc;

    @Autowired
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGwExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private LabelService labelService;

    @Autowired
    private EntityTagRelationExportServiceRpc entityTagRelationExportServiceRpc;

    @Override
    public Object run(Binding binding) {

        if (!binding.hasVariable("doctorInfoMap") || !binding.hasVariable("doctorListSearchSuppor") || !binding.hasVariable("doctorItemList")) {
            logger.info("FrontFassDoctorListLabelScript->入参为空！");
            return null;
        }

        Map<Long, DoctorDetailInfoDTO> doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("doctorInfoMap");
        DoctorListSearchSupportDTO doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
        List<DoctorListItemDTO> doctorItemList = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
        String env = binding.hasVariable("env") ? String.valueOf(binding.getVariable("env")) : "production";

        // 获取是否本地医生标签
        Map<Long, Boolean> localLabelYn = this.judgeLocalLabel(doctorInfoMap, doctorListSearchSuppor, doctorItemList);

        // 批量查询医院排名信息
        List<Long> hospitalIdList = doctorInfoMap.values().stream().map(DoctorDetailInfoDTO::getHospitalId).collect(Collectors.toList());
        Map<Long, Integer> hospitalSortTopMap = labelService.getHospitalSortTopByIds(hospitalIdList);
        logger.info("FrontFassDoctorListLabelScript->hospitalSortTopMap={}", JsonUtil.toJSONString(hospitalSortTopMap));

        // 批量查询科室标签
        Map<String, List<EntityTagRelationClientDTO>> entityTagRelationMap = this.getEntityTagRelationMap(hospitalIdList, env);

        // 批量查询医生标签
        List<Long> doctorIdList = doctorInfoMap.values().stream().map(DoctorDetailInfoDTO::getDoctorId).collect(Collectors.toList());
        Map<String, Map<Integer, List<EntityTagInfoClientDTO>>> doctorTagInfoMap = labelService.getDoctorTagInfoMap("FrontFassDoctorListLabelScript", doctorIdList);

        // 解析通用标签配置
        Map<String, Object> commonLabelConfig = this.parseCommonLabelConfig();

        for (DoctorListItemDTO doctorListItem : doctorItemList) {
            try {
                DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(doctorListItem.getDoctorId());
                if (Objects.isNull(doctorInfoDto)) {
                    continue;
                }
                this.doctorLabelBuilder(doctorInfoDto, commonLabelConfig, localLabelYn, hospitalSortTopMap, entityTagRelationMap, doctorTagInfoMap, doctorListItem);
                if (doctorListSearchSuppor != null && doctorListSearchSuppor.getQueryDoctorListParam() != null && "specialistOnlineDoctorSearchV2".equals(doctorListSearchSuppor.getQueryDoctorListParam().getSceneCode())){
                    doctorListItem.setBackgroundImg("https://img11.360buyimg.com/imagetools/jfs/t1/160410/14/40108/5772/64dc8064Fcc1abf2e/0d1dc1d789648e01.png");
                }
            } catch (Exception e) {
                logger.error("FrontFassDoctorListLabelScript->componentExecute->doctorListLabel error=", e);
                Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表组件【%s】处理医生标签异常，logid:%s", "doctorListLabel", MDC.get(SystemConstant.RX_LOGID)));
            }
        }

        return null;
    }

    /**
     * 医生标签构建
     *
     * @param doctorDetail 医生详情
     * @param commonLabelConfig 通用标签配置
     * @param localLabelYn 是否本地容器
     * @param hospitalSortTopMap 百强医院标签
     * @param entityTagRelationMap 科室前十标签
     * @param doctorListItem 医生列表信息
     */
    private void doctorLabelBuilder(DoctorDetailInfoDTO doctorDetail, Map<String, Object> commonLabelConfig,
                                    Map<Long, Boolean> localLabelYn, Map<Long, Integer> hospitalSortTopMap,
                                    Map<String, List<EntityTagRelationClientDTO>> entityTagRelationMap,
                                    Map<String, Map<Integer, List<EntityTagInfoClientDTO>>> doctorTagInfoMap, DoctorListItemDTO doctorListItem) {

        List<DoctorTagDTO> marketingLabel = new LinkedList<>();
        if(Objects.nonNull(doctorDetail.getOpenRx()) && doctorDetail.getOpenRx() && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.OPEN_RX))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.OPEN_RX).toString(), DoctorTagDTO.class));
        }
        if(Objects.nonNull(doctorDetail.getOpenRx()) && !doctorDetail.getOpenRx() && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.NOT_OPEN_RX))){
            marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.NOT_OPEN_RX).toString(), DoctorTagDTO.class));
        }

        // 年度好医生标签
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
                Map<String, Object> tagListInfoItem = new HashMap<>();
                List<EntityTagInfoClientDTO> tagList = doctorTagInfoItem.get(DoctorLabelConstants.DOCTOR_TAG_YEAR_GOOD_DOCTOR_ID);
                for (EntityTagInfoClientDTO tag : tagList) {
                    tagListInfoItem.put("tagName", tag.getTagName());
                    tagListInfoItem.put("icon", "");
                    tagListInfo.add(tagListInfoItem);
                }
                tagDetail.put("tagList", tagListInfo);
                extendInfo.put("tagDetail", tagDetail);
                goodDoctorTag.setExtendInfo(extendInfo);
                marketingLabel.add(goodDoctorTag);
            }

            // 解析主数据标签【名医】【京东精选】、【院士】、【自营医生】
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
                doctorListItem.setBackgroundImg("https://img11.360buyimg.com/imagetools/jfs/t1/160410/14/40108/5772/64dc8064Fcc1abf2e/0d1dc1d789648e01.png");
                // 如果存在单病种标签则移除名医标签
                marketingLabel = marketingLabel.stream().filter(doctorTagDTO -> !DoctorLabelConstants.FAMOUS_DOCTOR.equals(doctorTagDTO.getTagField())).collect(Collectors.toList());
            }
        } else {
            // 如果存在院士标签则移除名医/单病种标签
            marketingLabel = marketingLabel.stream().filter(doctorTagDTO -> (!DoctorLabelConstants.FAMOUS_DOCTOR.equals(doctorTagDTO.getTagField()) && !DoctorLabelConstants.SINGLE_DISEASE.equals(doctorTagDTO.getTagField()))).collect(Collectors.toList());
        }

        // 处理医院标签
        String hospitalLabelConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorLabelConstants.HOSPITAL_TAG_CONFIG, "");
        if (StringUtil.isNotBlank(hospitalLabelConfig)) {
            Map<String, Object> hospitalLabelConfigMap = JsonUtil.parseObject(hospitalLabelConfig, Map.class);
            if (Objects.nonNull(hospitalLabelConfigMap.get(DoctorLabelConstants.SHOW_LABEL))) {
                Map<String, DoctorTagDTO> hospitalTags = (Map<String, DoctorTagDTO>) hospitalLabelConfigMap.get(DoctorLabelConstants.SHOW_LABEL);
                // 【科室前十】标签和【百强医院】标签互斥，存在科室前十不展示医院排名
                Boolean showHospitalTop = Boolean.TRUE;
                if (Objects.nonNull(doctorDetail.getHospitalId()) && Objects.nonNull(doctorDetail.getSecondDepartId())
                        && entityTagRelationMap.containsKey(doctorDetail.getHospitalId()+"_"+doctorDetail.getSecondDepartId())) {
                    List<EntityTagRelationClientDTO> departLabels = entityTagRelationMap.get(doctorDetail.getHospitalId()+"_"+doctorDetail.getSecondDepartId());
                    for (EntityTagRelationClientDTO departLabel : departLabels) {
                        DoctorTagDTO doctorTagDto = hospitalTags.get(departLabel.getTagId());
                        if (Objects.nonNull(doctorTagDto) && doctorTagDto.getShowFlag()){
                            doctorTagDto.setTagField("topTenDepartment");
                            doctorTagDto.setTagContent(departLabel.getTagName());
                            marketingLabel.add(doctorTagDto);
                            showHospitalTop = Boolean.FALSE;
                        }
                    }
                }
                if (showHospitalTop) {
                    if (Objects.nonNull(hospitalSortTopMap.get(doctorDetail.getHospitalId()))) {
                        DoctorTagDTO doctorTag = hospitalTags.get(hospitalSortTopMap.get(doctorDetail.getHospitalId()).toString());
                        if(Objects.nonNull(doctorTag) && doctorTag.getShowFlag()){
                            doctorTag.setTagField("hospitalTop");
                            marketingLabel.add(doctorTag);
                        }
                    }
                }
            }
        }

        // 标签排序
        marketingLabel = marketingLabel.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());

        // 医院前面的第一行标签
        List<DoctorTagDTO> generalLabel = new LinkedList<>();
        if(Objects.nonNull(doctorDetail.getHospitalGradeId()) && doctorDetail.getHospitalGradeId() == 3 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS))){
            generalLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS).toString(), DoctorTagDTO.class));
        }
//        if (MapUtils.isNotEmpty(localLabelYn) && Objects.nonNull(localLabelYn.get(doctorDetail.getDoctorId())) && localLabelYn.get(doctorDetail.getDoctorId())) {
//            generalLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.LOCAL_DOCTOR).toString(), DoctorTagDTO.class));
//        }
        generalLabel = generalLabel.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
        DoctorLabelDTO doctorLabel = doctorListItem.getDoctorLabel();
        if (doctorLabel == null){
            //兼容旧方案
            doctorLabel = new DoctorLabelDTO();
        }
//        DoctorLabelDTO doctorLabel = new DoctorLabelDTO();
        doctorLabel.setMarketingLabel(marketingLabel);
        doctorLabel.setGeneralLabel(generalLabel);
        doctorListItem.setDoctorLabel(doctorLabel);
    }

    /**
     * 判断本地标签
     *
     * @param doctorInfoMap 医生详情信息map
     * @param doctorListSearchSuppor 医生列表上下文
     * @param doctorItemList 医生列表
     * @return 判断结果
     */
    private Map<Long, Boolean> judgeLocalLabel(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {

        Map<Long, Boolean> localLabelYn = Maps.newHashMapWithExpectedSize(doctorItemList.size());
        // 本地标签降级
        Boolean localLabelDegraded = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccSwitchConstant.LOCAL_LABEL_DEGRADED, false);
        if (localLabelDegraded) {
            return localLabelYn;
        }

        Map<String, Object> doctorLabelConfig = Maps.newHashMapWithExpectedSize(8);
        if (Objects.nonNull(doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DOCTOR_LABEL))) {
            doctorLabelConfig = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DoctorListConfigConstants.DOCTOR_LABEL);
        }
        // 本地标签排除私立医院配置
        List<String> excluedHospitals = new ArrayList<>();
        if (MapUtils.isNotEmpty(doctorLabelConfig) && Objects.nonNull(doctorLabelConfig.get(DoctorListConfigConstants.EXCLUED_HOSPITALS))) {
            excluedHospitals = (List<String>) doctorLabelConfig.get(DoctorListConfigConstants.EXCLUED_HOSPITALS);
        }

        try {
            // 获取当前用户的省市code
            Division userDivison = this.getDivison(doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LNG),doctorListSearchSuppor.getParamContext().get(DoctorCompConstants.PARAM_USER_LAT));
            // 查询医院信息，判断是否是本地医生
            Map<Long, HospitalDetailInfoClientDTO> hospiatalMap = (userDivison==null) ? Collections.emptyMap() : hospitalBaseSearchGwExportRpc.queryHospitalInfoMapById(doctorInfoMap.values().stream().map(DoctorDetailInfoDTO::getHospitalId).distinct().collect(Collectors.toList()));

            List<String> finalExcluedHospitals = excluedHospitals;
            doctorItemList.forEach(itemDTO -> {
                DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(itemDTO.getDoctorId());
                //判断是否是本地医生，用户的省份code 和医院的省份code是一样，并排除几个私立医院
                boolean isExclueHospital = finalExcluedHospitals.contains(String.valueOf(doctorInfoDto.getHospitalId()));
                HospitalDetailInfoClientDTO hospital = hospiatalMap.get(doctorInfoDto.getHospitalId());
                boolean isLocalDoctor = !isExclueHospital && hospital != null && hospital.getProvinceId() != null && userDivison != null && String.valueOf(hospital.getProvinceId()).equals(userDivison.getProvinceId());
                localLabelYn.put(itemDTO.getDoctorId(), isLocalDoctor);
            });
        } catch (Exception e) {
            logger.error("FrontFassDoctorListLabelScript->judgeLocalLabelNew->error=", e);
        }
        logger.info("FrontFassDoctorListLabelScript->judgeLocalLabelNew->localLabelYn={}", JsonUtil.toJSONString(localLabelYn));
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
            logger.error("FrontFassDoctorListLabelScript->getDivison,经纬度 格式不对:{},{}",lng,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }

    /**
     * 批量查询科室标签信息
     * key：医院id_科室id
     *
     * @param hospitalIdList 医生id
     * @return 科室标签信息
     */
    private Map<String, List<EntityTagRelationClientDTO>> getEntityTagRelationMap(List<Long> hospitalIdList, String env) {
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
        List<EntityTagRelationClientDTO> entityTagRelationList = entityTagRelationExportServiceRpc.queryEntityTagInfoList("FrontFassDoctorListLabelScript", entityTagRelationParam);
        if (CollectionUtils.isEmpty(entityTagRelationList)) {
            logger.info("FrontFassDoctorListLabelScript->getEntityTagRelationDTOMap->未查到实体标签信息，医院id集合={}", JsonUtil.toJSONString(hospitalIdList));
            return entityTagRelationMap;
        }
        // 过滤有效状态
        entityTagRelationList = entityTagRelationList.stream().filter(e -> e.getStatus() == 1).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(entityTagRelationList)) {
            logger.info("FrontFassDoctorListLabelScript->getEntityTagRelationDTOMap->没有有效状态的实体标签记录");
            return entityTagRelationMap;
        }
        // 过滤环境标识
        logger.info("FrontFassDoctorListLabelScript->getEntityTagRelationDTOMap->env={}", env);
        if (FrontConstant.PRODUCTION_ENV.equals(env)) {
            entityTagRelationList = entityTagRelationList.stream().filter(e -> (Objects.nonNull(e.getEnvFlag()) && e.getEnvFlag() == 2)).collect(Collectors.toList());
        } else {
            entityTagRelationList = entityTagRelationList.stream().filter(e -> (Objects.nonNull(e.getEnvFlag()) && e.getEnvFlag() == 1)).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(entityTagRelationList)) {
            logger.info("FrontFassDoctorListLabelScript->getEntityTagRelationDTOMap->没有当前环境标识的实体标签记录");
            return entityTagRelationMap;
        }
        for (EntityTagRelationClientDTO entityTagRelation : entityTagRelationList) {
            String key = entityTagRelation.getEntityId()+"_"+entityTagRelation.getRelationId();
            entityTagRelationMap.computeIfAbsent(key, e -> new ArrayList<>()).add(entityTagRelation);
        }
        logger.info("FrontFassDoctorListLabelScript->getEntityTagRelationDTOMap->entityTagRelationDTOMap={}", JsonUtil.toJSONString(entityTagRelationMap));
        return entityTagRelationMap;
    }

    /**
     * 解析普通标签配置
     *
     * @return 普通标签
     */
    private Map<String, Object> parseCommonLabelConfig() {
        Map<String, Object> commonLabelConfig = Maps.newHashMapWithExpectedSize(16);
        try {
            String commonLabelConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorLabelConstants.COMMON_TAG_CONFIG);
            if (StringUtil.isEmpty(commonLabelConfigString)) {
                return commonLabelConfig;
            }
            commonLabelConfig = JSON.parseObject(commonLabelConfigString, Map.class);
            logger.info("FrontFassDoctorListLabelScript->parseCommonLabelConfig->commonLabelConfig={}", JsonUtil.toJSONString(commonLabelConfig));
            return commonLabelConfig;
        } catch (Exception e) {
            logger.error("FrontFassDoctorListLabelScript->parseCommonLabelConfig->error=", e);
        }
        return commonLabelConfig;
    }
}
