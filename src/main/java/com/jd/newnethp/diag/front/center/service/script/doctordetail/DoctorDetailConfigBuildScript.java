package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.monitor.MonitorDataHolder;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;

import javax.annotation.Resource;
import java.util.*;

/**
 * 医生主页配置信息构建脚本
 * @author pengdeman
 */
public class DoctorDetailConfigBuildScript extends SingletonScript {

    @Resource
    private DuccUtil duccUtil;
    @Resource
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {
        DoctorDetailModuleDTO moduleDTO = new DoctorDetailModuleDTO();
        if (Objects.isNull(binding.getVariable("queryDoctorDetailParam")) || Objects.isNull(binding.getVariable("doctorInfoDetailClientDTO"))) {
            logger.error("DoctorDetailConfigBuildScript->入参queryDoctorDetailParam或者doctorInfoDetailClientDTO为空！");
            return moduleDTO;
        }
        QueryDoctorDetailParam queryDoctorDetailParam = (QueryDoctorDetailParam) binding.getVariable("queryDoctorDetailParam");
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = (DoctorInfoDetailClientDTO) binding.getVariable("doctorInfoDetailClientDTO");
        String doctorDetailConfigKey = DuccConstant.DOCTOR_DETAIL_CONFIG;
        // 权益长图文特殊处理
        if (Objects.nonNull(queryDoctorDetailParam.getBenefitId())) {
            doctorDetailConfigKey = DuccConstant.DOCTOR_DETAIL_BENEFIT_CONFIG;
        }
        // 支持不同场景配置
        if (StringUtil.isNotBlank(queryDoctorDetailParam.getDoctorDetailScence())) {
            doctorDetailConfigKey = doctorDetailConfigKey + "_" + queryDoctorDetailParam.getDoctorDetailScence();
        }
        // 支持不同租户配置
        List<String> tenantIds = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.SPECIAL_TENANT_ID, String.class);
        if (StringUtils.isNotBlank(doctorInfoDetailClientDTO.getTenantId()) && CollectionUtils.isNotEmpty(tenantIds) && tenantIds.contains(doctorInfoDetailClientDTO.getTenantId())) {
            doctorDetailConfigKey = doctorDetailConfigKey + "_" + doctorInfoDetailClientDTO.getTenantId();
        }
        // 咨询师配置key处理
        doctorDetailConfigKey = getDoctorDetailConfigKey(queryDoctorDetailParam, doctorInfoDetailClientDTO, doctorDetailConfigKey);
        logger.info("DoctorDetailConfigBuildScript->final doctor detail config key is = {}", doctorDetailConfigKey);
        MonitorDataHolder.addEvent("医生详情配置key为=" + doctorDetailConfigKey);
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, doctorDetailConfigKey, "");
        if (StringUtil.isNotEmpty(stringConfig)) {
            try {
                Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
                moduleDTO.setDoctorDetailConfig(configMap);
                if (MapUtils.isNotEmpty(configMap)) {
                    List<String> floorConfig = (List<String>) configMap.get(DuccConstant.DETAIL_SERVICE_FLOOR);
                    if (CollectionUtils.isEmpty(floorConfig)) {
                        logger.error("floor值为空，出现异常需要处理。floorConfig val={}", JsonUtil.toJSONString(floorConfig));
                    }
                    moduleDTO.setDoctorModuleList(floorConfig);
                    if (Objects.nonNull(configMap.get(DuccConstant.AFTER_BUILD))) {
                        List<String> afterComponentConfig = (List<String>) configMap.get(DuccConstant.AFTER_BUILD);
                        moduleDTO.setDoctorAfterComponentList(afterComponentConfig);
                    }
                    if (Objects.nonNull(configMap.get(DuccConstant.BEFORE_BUILD))) {
                        List<String> beforeComponentConfig = (List<String>) configMap.get(DuccConstant.BEFORE_BUILD);
                        moduleDTO.setDoctorBeforeComponentList(beforeComponentConfig);
                    }
                }
            } catch (Exception ex) {
                logger.error("DoctorBasicServiceImpl->initModule error", ex);
            }
        } else {
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生详情配置key不存在! configKey=%s", doctorDetailConfigKey));
        }
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            moduleDTO.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        moduleDTO.setPin(queryDoctorDetailParam.getPin());
        moduleDTO.setChannel(queryDoctorDetailParam.getChannel());
        moduleDTO.setComponentSkuList(queryDoctorDetailParam.getComponentSkuList());
        return moduleDTO;
    }

    /**
     * 咨询师主页配置特殊处理
     * @param queryDoctorDetailParam 接口入参
     * @param doctorInfoDetailClientDTO 医生详情信息
     * @param doctorDetailConfigKey 配置key
     * @return 配置key
     */
    private String getDoctorDetailConfigKey(QueryDoctorDetailParam queryDoctorDetailParam, DoctorInfoDetailClientDTO doctorInfoDetailClientDTO, String doctorDetailConfigKey) {
        try {
            if (Objects.equals(queryDoctorDetailParam.getDoctorDetailScence(),"main") || Objects.equals(doctorDetailConfigKey, DuccConstant.DOCTOR_DETAIL_CONFIG)){
                //心理咨询师-6    心理治疗师=17
                List<ProfessionInfoClientDTO> professionInfoList = doctorInfoDetailClientDTO.getProfessionInfoList();
                logger.info("DoctorDetailConfigBuildScript->getDoctorDetailConfigKey->run,doctorId={},professionInfoList={}",doctorInfoDetailClientDTO.getDoctorId(), JsonUtil.toJSONString(professionInfoList));
                if (CollectionUtil.isNotEmpty(professionInfoList) && professionInfoList.size()>0) {
                    ProfessionInfoClientDTO professionInfoClientDTO = professionInfoList.get(0);
                    if (ProfessionTypeEnum.PROFESSION_COUNSELORS.getType() == professionInfoClientDTO.getProfessionType()
                            || professionInfoClientDTO.getProfessionType() == 17) {
                        //是否是展示新页面的咨询师
                        //Boolean isNew = whiteList.contains(doctorInfoDetailClientDTO.getDoctorId());
                        //if (isNew) {
                            logger.info("DoctorDetailConfigBuildScript->getDoctorDetailConfigKey->run=3");
                            PageTouchstoneResult pageTouchstoneResult = pageGrayResult(queryDoctorDetailParam.getPin());
                            if (pageTouchstoneResult.getGrayscaleResultBool()) {
                                doctorDetailConfigKey = DuccConstant.DOCTOR_DETAIL_CONFIG + "_" + DuccConstant.PROFESSION_COUNSELORS_SCENE;
                            }
                        //}
                        logger.info("DoctorDetailConfigBuildScript->getDoctorDetailConfigKey->run,doctorDetailConfigKey={}", doctorDetailConfigKey);
                    }
                }
            }
            if (Objects.equals(queryDoctorDetailParam.getBusinessSource(),"fuHeHealth")) {
                logger.info("DoctorDetailConfigBuildScript->getDoctorDetailConfigKey->run,fuHeHealth doctorDetailConfigKey={}", doctorDetailConfigKey);
                doctorDetailConfigKey = DuccConstant.DOCTOR_DETAIL_CONFIG + "_external_h5_fuHeHealth";
            }
        }catch (Exception e){
            logger.error("DoctorDetailConfigBuildScript->getDoctorDetailConfigKey->error",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR, String.format("处理doctorDetail配置异常,logId=%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return doctorDetailConfigKey;
    }

    /**
     * 咨询师主页 满足返回true
     * @param userPin
     * @return
     */
    private PageTouchstoneResult pageGrayResult(String userPin){
        if (Objects.isNull(userPin)){
            PageTouchstoneResult grayResult = new PageTouchstoneResult();
            grayResult.setGrayscaleResultBool(true);
            return grayResult;
        }
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName(GrayscaleConstants.CONSULTANT_MAIN_PAGE);
        dto.setPin(userPin==null?GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        return  grayResult;
    }
}
