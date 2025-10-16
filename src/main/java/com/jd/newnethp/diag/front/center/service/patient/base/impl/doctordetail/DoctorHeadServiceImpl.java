package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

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
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceDataDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorAuthenticationConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailTagConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 不建议使用此组件，已将该组件拆分为多个信息组件
 * 建议使用：医生基本信息组件DoctorHeadNewServiceImpl+医生服务统计数据组件DoctorServiceDataServiceImpl+医生标签组件DoctorTagServiceImpl替换该组件
 */
@Slf4j
@Component("doctorHead")
@Deprecated
public class DoctorHeadServiceImpl implements DoctorDetailServiceUnit {

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private DoctorBasicService doctorBasicService;
    @Autowired
    private DoctorFeedbackInfoService doctorFeedbackInfoService;
    @Autowired
    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;
    /**
     * 组装医生头部信息
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorHead", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse,
                                      DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        log.info("doctor_detail_frame_doctorHead->start");
        //转换基础属性
        convertTODoctorDetailConfig(doctorDetail, doctorDetailResponse);
        Object doctorHeadConfig = doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_HEAD_CONFIG_KEY);
        if (ObjectUtils.isEmpty(doctorHeadConfig)) {
            log.info("doctor_detail_frame_doctorHead->doctorHeadConfig is null");
            return;
        }
        DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(doctorHeadConfig.toString(), DoctorDetailHeadConfig.class);
        log.info("doctor_detail_frame_doctorHead->doctorDetailHeadConfig:{}", JsonUtil.toJSONString(doctorDetailHeadConfig));
        //设置普通标签信息
        setTags(doctorDetail, doctorDetailResponse, doctorDetailHeadConfig);
        //设置名医标签信息
        setFamousTags(doctorDetail, doctorDetailResponse, doctorDetailHeadConfig);
        // 处理医生打标标签【医生主页】
        boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SELF_SUPPORT_DOCTOR_MARK_SWITCH,true);
        if (flag) {
            List<DoctorTagDTO> doctorTag = doctorBasicService.processDoctorTag(doctorDetail.getDoctorTagDTOMap(), DuccConstant.DOCTOR_TAG_SHOW_CONFIG);
            if (CollectionUtil.isNotEmpty(doctorTag)) {
                List<DoctorTagDTO> doctorTagList = CollectionUtil.isNotEmpty(doctorDetailResponse.getDoctorTagList()) ? doctorDetailResponse.getDoctorTagList() : new ArrayList<>();
                doctorTagList.addAll(doctorTag);
                doctorTagList = doctorTagList.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());
                doctorDetailResponse.setDoctorTagList(doctorTagList);
            }
        }
        //设置医生服务统计数据（好评率、接诊人数）
        setDoctorServiceData(doctorDetail, doctorDetailResponse, doctorDetailHeadConfig);
        // 新的响应时长属性
        Double averageResponseTime = doctorDetail.getAverageResponseTime();
        if (averageResponseTime != null) {
            DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(doctorDetail.getDoctorId());
            doctorDetailResponse.setAverageResponseTimeDTO(responseTimeDTO);
        }
        //设置医生认证信息
        setDoctorAuthentication(doctorDetail, doctorDetailResponse, doctorDetailHeadConfig);
        log.info("doctor_detail_frame_doctorHead->end");
    }

    /**
     * 转换DoctorDetailConfigDTO基础属性
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     */
    private void convertTODoctorDetailConfig(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse) {
        doctorDetailResponse.setDoctorId(doctorDetail.getDoctorId());
        doctorDetailResponse.setDoctorPin(doctorDetail.getDoctorPin());
        doctorDetailResponse.setName(doctorDetail.getDoctorName());
        doctorDetailResponse.setImageUrl(doctorDetail.getDoctorHeadPic());
        doctorDetailResponse.setTeacherId(doctorDetail.getDoctorTitleId().longValue());
        doctorDetailResponse.setTeacherTitle(doctorDetail.getDoctorTitleName());
        doctorDetailResponse.setHospitalName(doctorDetail.getHospitalName());
        doctorDetailResponse.setSectionName(doctorDetail.getSecondDepartName());
        doctorDetailResponse.setSecondDepartName(doctorDetail.getSecondDepartName());
        doctorDetailResponse.setDepartmentId(doctorDetail.getDepartmentId());
        doctorDetailResponse.setSecondDepartId(doctorDetail.getSecondDepartId());
        doctorDetailResponse.setRiskDoctor(doctorDetail.getRiskDoctor());
        doctorDetailResponse.setHospitalId(doctorDetail.getHospitalId());
        doctorDetailResponse.setFamous(doctorDetail.getFamous());
        doctorDetailResponse.setFastRx(doctorDetail.getFastRx());
        doctorDetailResponse.setTenantId(doctorDetail.getTenantId());
        doctorDetailResponse.setFictitiousFlag(doctorDetail.getFictitiousFlag());
        if(CollectionUtil.isNotEmpty(doctorDetail.getProfessionInfoList()) && doctorDetail.getProfessionInfoList().get(0) != null) {
            doctorDetailResponse.setProfessionType(doctorDetail.getProfessionInfoList().get(0).getProfessionType());
            doctorDetailResponse.setProfessionName(doctorDetail.getProfessionInfoList().get(0).getProfessionName());
        }

        List<Long> doctorList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.FIRST_PRACTICE_INSTITUTION_FOLD_LIST,Long.class);
        Boolean firstPracticeInstitutionSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FIRST_PRACTICE_INSTITUTION_SWITCH, false);
        if(firstPracticeInstitutionSwitch){
            //按照产品的医生名单来折叠医生的第一执业地点
            if (CollectionUtil.isNotEmpty(doctorList)){
                Set set = new HashSet(doctorList);
                if(set.contains(doctorDetail.getDoctorId())){
                    log.info("DoctorHeadServiceImpl-->buildDoctorDetailInfo, appoint doctorId:{}", doctorDetail.getDoctorId());
                    doctorDetailResponse.setOriginalPracticePlace(doctorDetail.getFirstPracticeInstitution());
                }
            }
        }else {
            //按照产品的医生名单来折叠医生的第一执业地点
            if (CollectionUtil.isNotEmpty(doctorList) && doctorList.contains(doctorDetail.getDoctorId())){
                doctorDetailResponse.setOriginalPracticePlace(doctorDetail.getFirstPracticeInstitution());
            }
        }

        //判断是否医生职业
        if (CollectionUtil.isNotEmpty(doctorDetail.getProfessionInfoList())) {
            boolean doctorProfession = doctorDetail.getProfessionInfoList().stream().anyMatch(a -> a.getProfessionType().equals(DoctorDetailConstant.DOCTOR_PROFESSION));
            doctorDetailResponse.setDoctorProfession(doctorProfession);
        }
        doctorDetailResponse.setStatus(doctorDetail.getStatus());
    }

    /**
     * 设置标签
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setTags(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailHeadConfig doctorDetailHeadConfig) {
        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getTag())) {
            log.info("doctor_detail_frame_doctorHead->setTags, tagConfig is null");
            return;
        }
        List<DoctorTagDTO> doctorTagList = new ArrayList<>();
        Map<String, Object> tagParamMap = new HashMap<>();
        tagParamMap.put("doctor", doctorDetail);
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
            log.error("doctor_detail_frame_doctorHead->setTags, error:{}", e.getMessage());
        }
        log.info("doctor_detail_frame_doctorHead->setTags, doctorTagList:{}", JsonUtil.toJSONString(doctorTagList));
        doctorDetailResponse.setDoctorTagList(doctorTagList);
    }

    /**
     * 设置名医相关标签
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setFamousTags(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailHeadConfig doctorDetailHeadConfig) {
        //获取名医、专科中心带头人相关数据配置
        String famousDoctorData = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAMOUS_DOCTOR_DATA_CONFIG, "");
        //条件校验
        if (!setFamousTagCheck(doctorDetail, doctorDetailResponse, doctorDetailHeadConfig, famousDoctorData)) {
            log.info("doctor_detail_frame_doctorHead->setFamousTag, check false");
            return;
        }
        //获取医生营销标签集合
        List<DoctorTagClientDTO> doctorTagMarkting = doctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING);
        Set<Long> tagIdSet = new HashSet<>();
        doctorTagMarkting.forEach(tags -> tagIdSet.add(tags.getDictionaryId()));
        Map<String, String> famousDoctorDataMap = JsonUtil.parseObject(famousDoctorData, Map.class);
        List<DoctorTagDTO> doctorTagList;
        if (CollectionUtils.isEmpty(doctorDetailResponse.getDoctorTagList())) {
            doctorTagList = new ArrayList<>();
        } else {
            doctorTagList = doctorDetailResponse.getDoctorTagList();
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
            String dataKey = String.format("%s-%s", doctorDetail.getDoctorId().toString(), doctorDetailTagConfig.getTagId().toString());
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
        log.info("doctor_detail_frame_doctorHead->setFampusTags, doctorTagList:{}", JsonUtil.toJSONString(doctorTagList));
        doctorDetailResponse.setDoctorTagList(doctorTagList);
    }

    /**
     * 设置名医天团相关标签校验条件
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     * @param famousDoctorData 名医数据配置
     * @return
     */
    private boolean setFamousTagCheck(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailHeadConfig doctorDetailHeadConfig, String famousDoctorData) {
        //判断ducc名医标签配置是否为空
        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getFamousTag())) {
            log.info("doctor_detail_frame_doctorHead->setFamousTagCheck, famousTagConfig is null");
            return false;
        }
        //判断主数据接口返回医生营销标签集合是否为空
        if (doctorDetail.getDoctorTagDTOMap() == null || CollectionUtils.isEmpty(doctorDetail.getDoctorTagDTOMap().get(FrontConstant.DOCTOR_TAG_MARKETING))) {
            log.info("doctor_detail_frame_doctorHead->setFamousTagCheck, doctorTagMarktingMap is null");
            return false;
        }
        if (StringUtils.isBlank(famousDoctorData)) {
            log.info("doctor_detail_frame_doctorHead->setFamousTagCheck, famousDoctorData is null");
            return false;
        }

        return true;
    }

    /**
     * 设置医生服务数据展示信息（好评率、接诊人数、响应时长等）
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setDoctorServiceData(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailHeadConfig doctorDetailHeadConfig) {
        if (ObjectUtils.isEmpty(doctorDetailHeadConfig.getDoctorServiceDataConfig())) {
            log.info("doctor_detail_frame_doctorHead->setDoctorServiceData, serviceDataConfig is null");
            return;
        }
        if (!doctorDetailHeadConfig.getDoctorServiceDataConfig().getShowFlag()) {
            log.info("doctor_detail_frame_doctorHead->setDoctorServiceData, showFlag is false");
            return;
        }

        List<DoctorServiceDataDTO> doctorServiceDataList = new ArrayList<>();
        if (Objects.nonNull(doctorDetail.getPatientEvaluationRate())) {
            doctorServiceDataList.add(new DoctorServiceDataDTO("好评率", doctorFeedbackInfoService.patientEvaluationRateProcess(doctorDetail.getPatientEvaluationRate())));
        }

        if (Objects.nonNull(doctorDetail.getReceivePatientNum())) {
            String receivePatientNum = doctorFeedbackInfoService.receivePatientNumProcess(doctorDetail.getReceivePatientNum());
            String professionName = "接诊量";
            if (CollectionUtil.isNotEmpty(doctorDetail.getProfessionInfoList()) && Objects.nonNull(doctorDetail.getProfessionInfoList().get(0))
                    && doctorDetail.getProfessionInfoList().get(0).getProfessionType() != 1) {
                professionName = "咨询量";
            }
            doctorServiceDataList.add(new DoctorServiceDataDTO(professionName, receivePatientNum));
        }

        // 待废弃，前端逻辑存在问题，这的平均等待时长虽然预警不使用了，但是不能删除，等前端改造后可删除
        if (Objects.nonNull(doctorDetail.getAverageResponseTime())) {
            doctorServiceDataList.add(new DoctorServiceDataDTO("平均等待", "30", "分钟"));
        }

        log.info("doctor_detail_frame_doctorHead->setDoctorServiceData, doctorServiceDataList:{}", JsonUtil.toJSONString(doctorServiceDataList));
        doctorDetailResponse.setDoctorServiceDataList(doctorServiceDataList);
    }

    /**
     * 设置医生认证信息
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setDoctorAuthentication(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailHeadConfig doctorDetailHeadConfig) {

        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getAuthentications())) {
            log.info("doctor_detail_frame_doctorHead->setDoctorAuthentication, authenticationConfig is null");
            return;
        }
        List<DoctorAuthenticationDTO> doctorAuthenticationList = new ArrayList<>();
        doctorDetailResponse.setDoctorAuthenticationList(doctorAuthenticationList);
        Map<String, Object> authenticationParamMap = new HashMap<>();
        //设置认证参数
        Map<String, Object> authenticationMap =setAuthenticationMap(doctorDetail);
        String variateParamString = JsonUtil.toJSONString(authenticationMap);
        authenticationParamMap.put("authentication", authenticationMap);
        try {
            for (DoctorAuthenticationConfig doctorAuthenticationConfig : doctorDetailHeadConfig.getAuthentications()) {
                //使用认证参数进行展示校验，不通过则校验则不添加该认证信息，直接跳出循环
                boolean isShow = (Boolean) AviatorEvaluator.execute(doctorAuthenticationConfig.getShowRuleNew(), authenticationParamMap, true);
//                boolean isShow = ParseParamterUtil.elExpressHandle(doctorAuthenticationConfig.getShowRuleNew(), JsonUtil.toJSONString(authenticationParamMap));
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
            log.error("doctor_detail_frame_doctorHead->setDoctorAuthentication, error:{}", e.getMessage());
        }
    }

    /**
     * 根据数据属性设置认证参数
     * @param doctorDetail 医生详情
     * @return
     */
    private Map<String, Object> setAuthenticationMap(DoctorInfoDetailClientDTO doctorDetail) {
        //设置认证参数
        Map<String, Object> authenticationMap = new HashMap<>();
        if (StringUtil.isNotBlank(doctorDetail.getPracticeCode()) && doctorDetail.getPracticeCode().length() > 3) {
            //执业证书编号只展示前4位与后2位
            String practiceCode = doctorDetail.getPracticeCode().substring(0, 4) + "******"
                    + doctorDetail.getPracticeCode().substring(doctorDetail.getPracticeCode().length()-2);
            authenticationMap.put("practiceCode", practiceCode);
        }
        if (StringUtil.isNotBlank(doctorDetail.getQualificationsCode())) {
            authenticationMap.put("qualifications", true);
        }
        if (StringUtil.isNotBlank(doctorDetail.getPracticeCode())) {
            authenticationMap.put("practice", true);
        }
        Map<Integer, List<DoctorTagClientDTO>> tagMap = doctorDetail.getDoctorTagDTOMap();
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
