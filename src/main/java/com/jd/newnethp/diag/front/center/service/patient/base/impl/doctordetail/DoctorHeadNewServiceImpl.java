package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorAuthenticationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorAuthenticationConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorDetailHeadConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import javax.annotation.Resource;
import java.util.*;

@Slf4j
@Component("doctorHeadNew")
public class DoctorHeadNewServiceImpl implements DoctorDetailServiceUnit {
    @Resource
    private DuccUtil duccUtil;
    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Resource
    private VegaService vegaService;
    /**
     * 组装医生头部信息
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorHeadNew", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse,
                                      DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        log.info("doctor_detail_frame_doctorHeadNew, start");
        Boolean doctorHeadNewSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "doctorHeadNewSwitch", false);
        if (doctorHeadNewSwitch) {
            Map<String, Object> param = Maps.newHashMapWithExpectedSize(16);
            param.put("doctorDetailResponse", doctorDetailResponse);
            param.put("doctorDetail", doctorDetail);
            param.put("doctorDetailConfigModule", doctorDetailConfigModule);
            param.put("queryDoctorDetailParam", queryDoctorDetailParam);
            vegaService.executeScript("DoctorDetailBaseInfoScript", param);
        } else {
            //转换基础属性
            convertTODoctorDetailConfig(doctorDetail, doctorDetailResponse);
            Object doctorHeadConfig = doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_HEAD_CONFIG_KEY);
            if (ObjectUtils.isEmpty(doctorHeadConfig)) {
                log.info("doctor_detail_frame_doctorHeadNew, doctorHeadConfig is null");
                return;
            }
            DoctorDetailHeadConfig doctorDetailHeadConfig = JsonUtil.parseObject(doctorHeadConfig.toString(), DoctorDetailHeadConfig.class);
            log.info("doctor_detail_frame_doctorHeadNew, doctorDetailHeadConfig:{}", JsonUtil.toJSONString(doctorDetailHeadConfig));
            //设置医生认证信息
            setDoctorAuthentication(doctorDetail, doctorDetailResponse, doctorDetailHeadConfig);
        }
        log.info("doctor_detail_frame_doctorHeadNew, end");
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


        Boolean firstPracticeInstitutionSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FIRST_PRACTICE_INSTITUTION_SWITCH, false);
        if(firstPracticeInstitutionSwitch){
            //按照产品的医生名单来折叠医生的第一执业地点
            List<Long> doctorList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.FIRST_PRACTICE_INSTITUTION_FOLD_LIST,Long.class);
            if (CollectionUtil.isNotEmpty(doctorList)){
                Set set = new HashSet(doctorList);
                if(set.contains(doctorDetail.getDoctorId())){
                    log.info("DoctorHeadNewServiceImpl-->buildDoctorDetailInfo, appoint doctorId:{}", doctorDetail.getDoctorId());
                    doctorDetailResponse.setOriginalPracticePlace(doctorDetail.getFirstPracticeInstitution());
                }
            }
        }else {
            //仅全职医生设置第一执业地点
            if (DoctorDetailConstant.FULL_TIME_DOCTOR.equals(doctorDetail.getJobType())) {
                doctorDetailResponse.setOriginalPracticePlace(doctorDetail.getFirstPracticeInstitution());
            }
        }

        //判断是否医生职业
        if (CollectionUtil.isNotEmpty(doctorDetail.getProfessionInfoList())) {
            boolean doctorProfession = doctorDetail.getProfessionInfoList().stream().anyMatch(a -> a.getProfessionType().equals(DoctorDetailConstant.DOCTOR_PROFESSION));
            doctorDetailResponse.setDoctorProfession(doctorProfession);
        }
        doctorDetailResponse.setStatus(doctorDetail.getStatus());

        //医院替换
        hospitalBaseInfoService.replaceHospital(Arrays.asList(doctorDetailResponse),Arrays.asList("hospitalName"),String.valueOf(doctorDetail.getHospitalId()),doctorDetailResponse.getClass());
        doctorDetailResponse.setHospitalReplace(false);
        if(StringUtil.isNotBlank(doctorDetail.getHospitalName()) && !doctorDetail.getHospitalName().equals(doctorDetailResponse.getHospitalName())) {
            doctorDetailResponse.setHospitalReplace(true);
        }
        doctorDetailResponse.setOfflineDepartName(doctorDetail.getOfflineDepartName());
    }

    /**
     * 设置医生认证信息
     * @param doctorDetail 医生基础信息
     * @param doctorDetailResponse 医生详情返回结果
     * @param doctorDetailHeadConfig 配置信息
     */
    private void setDoctorAuthentication(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailHeadConfig doctorDetailHeadConfig) {

        if (CollectionUtils.isEmpty(doctorDetailHeadConfig.getAuthentications())) {
            log.info("doctor_detail_frame_doctorHeadNew-->setDoctorAuthentication, authenticationConfig is null");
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
            log.error("doctor_detail_frame_doctorHeadNew-->setDoctorAuthentication, error:{}", e.getMessage());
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
