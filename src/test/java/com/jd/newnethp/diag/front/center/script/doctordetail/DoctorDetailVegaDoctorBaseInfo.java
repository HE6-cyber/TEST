package com.jd.newnethp.diag.front.center.script.doctordetail;

import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorAuthenticationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceDataDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorAuthenticationConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailTagConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生详情-医生基本信息组件
 */
public class DoctorDetailVegaDoctorBaseInfo extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorBasicService doctorBasicService;
    @Autowired
    private DoctorFeedbackInfoService doctorFeedbackInfoService;
    @Autowired
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;
    @Autowired
    private ContentReplacementUtil contentReplacementUtil;
    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;

    @Override
    public Object run(Binding binding) {

        logger.info("DoctorDetailVegaDoctorBaseInfo script binging={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();

        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            logger.info("DoctorDetailVegaDoctorBaseInfo script originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        }
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }

        QueryDoctorDetailParam requestParam = null;
        if (Objects.nonNull(binding.getVariable("requestParam"))) {
            requestParam = (QueryDoctorDetailParam) binding.getVariable("requestParam");
            logger.info("DoctorDetailVegaDoctorBaseInfo script requestParam = {}", JsonUtil.toJSONString(requestParam));
        }

        //转换基础属性
        this.convertTODoctorDetailConfig(originalDoctorDetail, result);

        // 获取医生头像配置
        String headInfoConfigKey = DoctorDetailConstant.DOCTOR_DETAIL_COMPONENTS_CONFIG_PREFIX+DoctorDetailConstant.DOCTOR_HEAD_CONFIG_KEY;
        String headInfoConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, headInfoConfigKey);
        if (StringUtil.isEmpty(headInfoConfigString)) {
            return result;
        }
        DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(headInfoConfigString, DoctorDetailHeadConfig.class);
        logger.info("DoctorDetailVegaDoctorBaseInfo script->doctorDetailHeadConfig:{}", JsonUtil.toJSONString(doctorDetailHeadConfig));

        //设置普通标签信息
        this.setTags(originalDoctorDetail, result, doctorDetailHeadConfig);
        //设置名医标签信息
        this.setFamousTags(originalDoctorDetail, result, doctorDetailHeadConfig);
        // 处理医生打标标签【医生主页】
        boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SELF_SUPPORT_DOCTOR_MARK_SWITCH,true);
        if (flag) {
            List<DoctorTagDTO> doctorTag = doctorBasicService.processDoctorTag(originalDoctorDetail.getDoctorTagDTOMap(), DuccConstant.DOCTOR_TAG_SHOW_CONFIG);
            if (CollectionUtil.isNotEmpty(doctorTag)) {
                List<DoctorTagDTO> doctorTagList = Objects.nonNull(result.get("doctorTagList")) ? (List<DoctorTagDTO>) result.get("doctorTagList") : new ArrayList<>();
                        doctorTagList.addAll(doctorTag);
                doctorTagList = doctorTagList.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
                result.put("doctorTagList", doctorTagList);
            }
        }
        //设置医生服务统计数据（好评率、接诊人数）
        this.setDoctorServiceData(originalDoctorDetail, result, doctorDetailHeadConfig);
        // 新的响应时长属性
        Double averageResponseTime = originalDoctorDetail.getAverageResponseTime();
        if (averageResponseTime != null) {
            DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(originalDoctorDetail.getDoctorId());
            result.put("averageResponseTimeDTO", responseTimeDTO);
        }
        //设置医生认证信息
        this.setDoctorAuthentication(originalDoctorDetail, result, doctorDetailHeadConfig);
        //医院名称
        hospitalBaseInfoService.replaceHospital(Arrays.asList(result),Arrays.asList("hospitalName"),
                String.valueOf(originalDoctorDetail.getHospitalId()),Map.class);

        logger.info("DoctorDetailVegaDoctorBaseInfo script->result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 基本信息转换
     *
     * @param originalDoctorDetail
     * @param result
     */
    private void convertTODoctorDetailConfig(DoctorInfoDetailClientDTO originalDoctorDetail, Map<String, Object> result) {
        result.put("doctorId", originalDoctorDetail.getDoctorId());
        result.put("setDoctorPin", originalDoctorDetail.getDoctorPin());
        result.put("name", originalDoctorDetail.getDoctorName());
        result.put("imageUrl", originalDoctorDetail.getDoctorHeadPic());
        result.put("teacherId", originalDoctorDetail.getDoctorTitleId().longValue());
        result.put("teacherTitle", originalDoctorDetail.getDoctorTitleName());
        result.put("hospitalName", originalDoctorDetail.getHospitalName());
        result.put("sectionName", originalDoctorDetail.getSecondDepartName());
        result.put("secondDepartName", originalDoctorDetail.getSecondDepartName());
        result.put("departmentId", originalDoctorDetail.getDepartmentId());
        result.put("secondDepartId", originalDoctorDetail.getSecondDepartId());
        result.put("riskDoctor", originalDoctorDetail.getRiskDoctor());
        result.put("hospitalId", originalDoctorDetail.getHospitalId());
        result.put("famous", originalDoctorDetail.getFamous());
        result.put("fastRx", originalDoctorDetail.getFastRx());
        result.put("tenantId", originalDoctorDetail.getTenantId());
        result.put("fictitiousFlag", originalDoctorDetail.getFictitiousFlag());
        result.put("status", originalDoctorDetail.getStatus());
        if(CollectionUtil.isNotEmpty(originalDoctorDetail.getProfessionInfoList()) && originalDoctorDetail.getProfessionInfoList().get(0) != null) {
            result.put("professionType", originalDoctorDetail.getProfessionInfoList().get(0).getProfessionType());
            result.put("professionName", originalDoctorDetail.getProfessionInfoList().get(0).getProfessionName());
        }
        //按照产品的医生名单来折叠医生的第一执业地点
        List<Long> doctorList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.FIRST_PRACTICE_INSTITUTION_FOLD_LIST,Long.class);
        if (CollectionUtil.isNotEmpty(doctorList)){
            Set set = new HashSet(doctorList);
            if(set.contains(originalDoctorDetail.getDoctorId())){
                logger.info("DoctorDetailVegaDoctorBaseInfo script, appoint doctorId:{}", originalDoctorDetail.getDoctorId());
                result.put("originalPracticePlace", originalDoctorDetail.getFirstPracticeInstitution());
            }
        }
        //判断是否医生职业
        if (CollectionUtil.isNotEmpty(originalDoctorDetail.getProfessionInfoList())) {
            boolean doctorProfession = originalDoctorDetail.getProfessionInfoList().stream().anyMatch(a -> a.getProfessionType().equals(DoctorDetailConstant.DOCTOR_PROFESSION));
            logger.info("DoctorDetailVegaDoctorBaseInfo script, doctorProfession={}", doctorProfession);
            result.put("doctorProfession", doctorProfession);
        }
    }

    /**
     * 设置标签信息
     *
     * @param originalDoctorDetail 医生信息
     * @param result 返回结果
     * @param doctorDetailHeadConfig 医生详情基本信息配置
     */
    private void setTags(DoctorInfoDetailClientDTO originalDoctorDetail, Map<String, Object> result, DoctorDetailHeadConfig doctorDetailHeadConfig) {
        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getTag())) {
            logger.info("DoctorDetailVegaDoctorBaseInfo script->setTags, tagConfig is null");
            return;
        }
        List<DoctorTagDTO> doctorTagList = new ArrayList<>();
        Map<String, Object> tagParamMap = new HashMap<>();
        tagParamMap.put("doctor", originalDoctorDetail);
        try {
            for (DoctorDetailTagConfig doctorDetailTagConfig : doctorDetailHeadConfig.getTag()) {
                boolean isShow = (Boolean) AviatorEvaluator.execute(doctorDetailTagConfig.getShowRuleNew(), tagParamMap, true);
                if (!isShow) {
                    continue;
                }
                DoctorTagDTO doctorTag = new DoctorTagDTO();
                doctorTag.setTagContent(doctorDetailTagConfig.getTagContent());
                doctorTag.setTagBackgroundUrl(doctorDetailTagConfig.getTagBackgroundUrl());
                doctorTag.setTagType(doctorDetailTagConfig.getTagType());
                doctorTag.setTagSort(0);
                doctorTagList.add(doctorTag);
            }
        } catch (Exception e) {
            logger.error("DoctorDetailVegaDoctorBaseInfo script->setTags, error:{}", e.getMessage());
        }
        logger.info("DoctorDetailVegaDoctorBaseInfo script->setTags, doctorTagList:{}", JsonUtil.toJSONString(doctorTagList));
        result.put("doctorTagList", doctorTagList);
    }

    /**
     * 设置名医相关标签
     * @param originalDoctorDetail 医生基础信息
     * @param result 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setFamousTags(DoctorInfoDetailClientDTO originalDoctorDetail, Map<String, Object> result, DoctorDetailHeadConfig doctorDetailHeadConfig) {
        //获取名医、专科中心带头人相关数据配置
        String famousDoctorData = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAMOUS_DOCTOR_DATA_CONFIG, "");
        //条件校验
        if (!setFamousTagCheck(originalDoctorDetail, doctorDetailHeadConfig, famousDoctorData)) {
            logger.info("doctorDetailVegaDoctorBaseInfo script->setFamousTag, check false");
            return;
        }
        //获取医生营销标签集合
        List<DoctorTagClientDTO> doctorTagMarkting = originalDoctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING);
        Set<Long> tagIdSet = new HashSet<>();
        doctorTagMarkting.forEach(tags -> tagIdSet.add(tags.getDictionaryId()));
        Map<String, String> famousDoctorDataMap = JsonUtil.parseObject(famousDoctorData, Map.class);
        List<DoctorTagDTO> doctorTagList;
        if (Objects.isNull(result.get("doctorTagList"))) {
            doctorTagList = new ArrayList<>();
        } else {
            doctorTagList = (List<DoctorTagDTO>) result.get("doctorTagList");
        }
        for (DoctorDetailTagConfig doctorDetailTagConfig : doctorDetailHeadConfig.getFamousTag()) {
            if (!tagIdSet.contains(doctorDetailTagConfig.getTagId())) {
                continue;
            }
            //展示标志为false时跳过
            if (!doctorDetailTagConfig.getShowFlag()) {
                continue;
            }
            //医生id与标签id拼接Key值
            String dataKey = String.format("%s-%s", originalDoctorDetail.getDoctorId().toString(), doctorDetailTagConfig.getTagId().toString());
            //名医数据配置中数据为空时跳过
            if (!famousDoctorDataMap.containsKey(dataKey)) {
                continue;
            }
            //属性赋值
            DoctorTagDTO doctorTag = new DoctorTagDTO();
            doctorTag.setTagContent(doctorDetailTagConfig.getTagContent());
            doctorTag.setTagBackgroundUrl(doctorDetailTagConfig.getTagBackgroundUrl());
            doctorTag.setTagType(doctorDetailTagConfig.getTagType());
            doctorTag.setTagUrl(famousDoctorDataMap.get(dataKey));
            doctorTag.setTagSort(0);
            doctorTagList.add(doctorTag);
        }
        logger.info("DoctorDetailVegaDoctorBaseInfo script->setFampusTags, doctorTagList:{}", JsonUtil.toJSONString(doctorTagList));
        result.put("doctorTagList", doctorTagList);
    }

    /**
     * 设置名医天团相关标签校验条件
     * @param doctorDetail 医生基础信息
     * @param doctorDetailHeadConfig 配置信息
     * @param famousDoctorData 名医数据配置
     * @return
     */
    private boolean setFamousTagCheck(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailHeadConfig doctorDetailHeadConfig, String famousDoctorData) {
        //判断ducc名医标签配置是否为空
        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getFamousTag())) {
            logger.info("DoctorDetailVegaDoctorBaseInfo script->setFamousTagCheck, famousTagConfig is null");
            return false;
        }
        //判断主数据接口返回医生营销标签集合是否为空
        if (doctorDetail.getDoctorTagDTOMap() == null || CollectionUtils.isEmpty(doctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING))) {
            logger.info("dDoctorDetailVegaDoctorBaseInfo script->setFamousTagCheck, doctorTagMarktingMap is null");
            return false;
        }
        if (StringUtils.isBlank(famousDoctorData)) {
            logger.info("DoctorDetailVegaDoctorBaseInfo script->setFamousTagCheck, famousDoctorData is null");
            return false;
        }
        return true;
    }

    /**
     * 设置医生服务数据展示信息（好评率、接诊人数、响应时长等）
     *
     * @param originalDoctorDetail 医生基础信息
     * @param result 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setDoctorServiceData(DoctorInfoDetailClientDTO originalDoctorDetail, Map<String, Object> result, DoctorDetailHeadConfig doctorDetailHeadConfig) {
        if (Objects.isNull(doctorDetailHeadConfig.getDoctorServiceDataConfig())) {
            logger.info("dDoctorDetailVegaDoctorBaseInfo script->setDoctorServiceData, serviceDataConfig is null");
            return;
        }
        if (!doctorDetailHeadConfig.getDoctorServiceDataConfig().getShowFlag()) {
            logger.info("DoctorDetailVegaDoctorBaseInfo script->setDoctorServiceData, showFlag is false");
            return;
        }

        List<DoctorServiceDataDTO> doctorServiceDataList = new ArrayList<>();
        if (Objects.nonNull(originalDoctorDetail.getPatientEvaluationRate())) {
            doctorServiceDataList.add(new DoctorServiceDataDTO("好评率", doctorFeedbackInfoService.patientEvaluationRateProcess(originalDoctorDetail.getPatientEvaluationRate())));
        }

        if (Objects.nonNull(originalDoctorDetail.getReceivePatientNum())) {
            String receivePatientNum = doctorFeedbackInfoService.receivePatientNumProcess(originalDoctorDetail.getReceivePatientNum());
            String professionName = "接诊量";
            if (CollectionUtil.isNotEmpty(originalDoctorDetail.getProfessionInfoList()) && Objects.nonNull(originalDoctorDetail.getProfessionInfoList().get(0))
                    && originalDoctorDetail.getProfessionInfoList().get(0).getProfessionType() != 1) {
                professionName = "咨询量";
            }
            doctorServiceDataList.add(new DoctorServiceDataDTO(professionName, receivePatientNum));
        }

        logger.info("DoctorDetailVegaDoctorBaseInfo script->setDoctorServiceData, doctorServiceDataList:{}", JsonUtil.toJSONString(doctorServiceDataList));
        result.put("doctorServiceDataList", doctorServiceDataList);
    }

    /**
     * 设置医生认证信息
     * @param originalDoctorDetail 医生基础信息
     * @param result 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setDoctorAuthentication(DoctorInfoDetailClientDTO originalDoctorDetail, Map<String, Object> result, DoctorDetailHeadConfig doctorDetailHeadConfig) {
        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getAuthentications())) {
            logger.info("DoctorDetailVegaDoctorBaseInfo script->setDoctorAuthentication, authenticationConfig is null");
            return;
        }
        List<DoctorAuthenticationDTO> doctorAuthenticationList = new ArrayList<>();
        result.put("doctorAuthenticationList", doctorAuthenticationList);
        Map<String, Object> authenticationParamMap = new HashMap<>();
        //设置认证参数
        Map<String, Object> authenticationMap =this.setAuthenticationMap(originalDoctorDetail);
        String variateParamString = JsonUtil.toJSONString(authenticationMap);
        authenticationParamMap.put("authentication", authenticationMap);
        try {
            for (DoctorAuthenticationConfig doctorAuthenticationConfig : doctorDetailHeadConfig.getAuthentications()) {
                //使用认证参数进行展示校验，不通过则校验则不添加该认证信息，直接跳出循环
                boolean isShow = (Boolean) AviatorEvaluator.execute(doctorAuthenticationConfig.getShowRuleNew(), authenticationParamMap, true);
                if (!isShow) {
                    continue;
                }
                DoctorAuthenticationDTO doctorAuthenticationDTO = new DoctorAuthenticationDTO();
                BeanUtil.copyProperties(doctorAuthenticationConfig, doctorAuthenticationDTO);
                //使用认证参数替换内容中动态属性值，如证书编号等
                String content = ParseParamterUtil.findParamAndReplace(doctorAuthenticationConfig.getContent(), variateParamString);
                doctorAuthenticationDTO.setContent(content);
                doctorAuthenticationList.add(doctorAuthenticationDTO);
            }
        } catch (Exception e) {
            logger.error("DoctorDetailVegaDoctorBaseInfo script->setDoctorAuthentication, error:{}", e.getMessage());
        }
    }

    /**
     * 根据数据属性设置认证参数
     * @param originalDoctorDetail 医生详情
     * @return 认证参数
     */
    private Map<String, Object> setAuthenticationMap(DoctorInfoDetailClientDTO originalDoctorDetail) {
        //设置认证参数
        Map<String, Object> authenticationMap = new HashMap<>();
        if (StringUtil.isNotBlank(originalDoctorDetail.getPracticeCode()) && originalDoctorDetail.getPracticeCode().length() > 3) {
            //执业证书编号只展示前4位与后2位
            String practiceCode = originalDoctorDetail.getPracticeCode().substring(0, 4)+"******"+originalDoctorDetail.getPracticeCode().substring(originalDoctorDetail.getPracticeCode().length()-2);
            authenticationMap.put("practiceCode", practiceCode);
        }
        if (StringUtil.isNotBlank(originalDoctorDetail.getQualificationsCode())) {
            authenticationMap.put("qualifications", true);
        }
        if (StringUtil.isNotBlank(originalDoctorDetail.getPracticeCode())) {
            authenticationMap.put("practice", true);
        }
        Map<Integer, List<DoctorTagClientDTO>> tagMap = originalDoctorDetail.getDoctorTagDTOMap();
        if (tagMap == null || tagMap.isEmpty()) {
            return authenticationMap;
        }
        //获取医生营销标签分类数据
        List<DoctorTagClientDTO> doctorTagClientDTOS = tagMap.get(DoctorDetailConstant.DOCTOR_TAG_LEVEL_FIRST);
        if (CollectionUtil.isNotEmpty(doctorTagClientDTOS)) {
            //按照标签ID匹配人脸识别认证数据
            Optional<DoctorTagClientDTO> doctorTagClientDTO = doctorTagClientDTOS.stream().filter(item -> item.getDictionaryId()
                    .equals(DoctorDetailConstant.DOCTOR_TAG_FACE_AUTHENTICATION)).findFirst();
            if (doctorTagClientDTO.isPresent()) {
                authenticationMap.put("face", true);
            }
        }
        return authenticationMap;
    }

}
