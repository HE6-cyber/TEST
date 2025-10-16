package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.PurchaseMainResDTO;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.PurchaseMainResDoctorInfo;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.PurchaseMainResNavigationInfo;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.PurchaseMainResSurveyInfo;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.SkuExtraImage;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SkuExtraImageDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 构建服务主要数据
 *
 * @author wufeifan5
 * @date 2022-09-21 16:48
 */
@Slf4j
@Service("serviceMain")
public class SurveySkuDetailServiceMainDataBuilder extends SurveySkuDetailModeDataBuilder{

    @Override
    public Object buildModeData(Map paramMap, JSONObject config) {
        log.info("SurveySkuDetailServiceMainDataBuilder#buildModeData -> start");
        Integer entryCode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        PurchaseMainResDTO purchaseMainResDTO = new PurchaseMainResDTO();
        // entryCode=4(权益随访模版)场景无医生信息无需组装，其他场景构建医生信息
        if (!SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(entryCode)) {
            //构建医生主要信息
            buildPurchaseMainDoctorInfo(purchaseMainResDTO, paramMap, config);
        }
        // 构建随访信息
        buildPurchaseMainSurveyInfoData(purchaseMainResDTO, paramMap, config);
        // 构建导航目录
        buildNavigations(purchaseMainResDTO, config);
        log.info("SurveySkuDetailServiceMainDataBuilder#buildModeData -> result:{}", JsonUtil.toJSONString(purchaseMainResDTO));
        return purchaseMainResDTO;
    }

    /**
     * 构建随访信息
     * @param purchaseMainResDTO
     * @param paramMap
     * @param config
     */
    private void buildPurchaseMainSurveyInfoData(PurchaseMainResDTO purchaseMainResDTO, Map paramMap, JSONObject config) {
        Integer entryCode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        PurchaseMainResSurveyInfo purchaseMainResSurveyInfo = null;
        if (SurveyDataTypeEnum.SKU.getCode().equals(entryCode)) {
            // 获取随访模板数据
            SurveyTemplateDTO surveyTemplateDTO = (SurveyTemplateDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE);
            //构建随访信息
            purchaseMainResSurveyInfo = buildSurveyInfoByTemplate(surveyTemplateDTO,paramMap ,config);
            //构建医生额外的信息
            buildDoctorExtendInfoByTemplate(purchaseMainResDTO,surveyTemplateDTO,config);
        }else if (SurveyDataTypeEnum.TASK_GROUP.getCode().equals(entryCode)){
            //根据taskGroupId 查询任务组信息
            SurveyTaskGroupDTO surveyTaskGroupDTO = (SurveyTaskGroupDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_GROUP);
            // 构建随访信息
            purchaseMainResSurveyInfo = buildSurveyInfoByTaskGroup(surveyTaskGroupDTO, config);
            // 构建医生额外的信息
            buildDoctorExtendInfoByTaskGroup(purchaseMainResDTO, surveyTaskGroupDTO, config);
        }else if (SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(entryCode)){
            // 获取随访模板数据
            SurveyTemplateDTO surveyTemplateDTO = (SurveyTemplateDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE);
            //构建随访信息
            purchaseMainResSurveyInfo = buildSurveyByTemplateWihtBeneficial(surveyTemplateDTO ,config);
        }
        // 构建额外的随访信息
        if (!SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(entryCode)){
            buildSurveyExtendInfo(purchaseMainResSurveyInfo, paramMap);
        }
        purchaseMainResDTO.setPurchaseMainResSurveyInfo(purchaseMainResSurveyInfo);
    }

    /**
     * 根据taskGroup  构建医生额外信息
     * @param purchaseMainResDTO
     * @param surveyTaskGroupDTO
     * @param config
     */
    private void buildDoctorExtendInfoByTaskGroup(PurchaseMainResDTO purchaseMainResDTO, SurveyTaskGroupDTO surveyTaskGroupDTO, JSONObject config) {
        PurchaseMainResDoctorInfo purchaseMainResDoctorInfo = purchaseMainResDTO.getPurchaseMainResDoctorInfo();
        // 设置医生留言
        purchaseMainResDoctorInfo.setDoctorLeaveMsg(StringUtil.isNotBlank(surveyTaskGroupDTO.getDoctorLeaveMsg()) ? surveyTaskGroupDTO.getDoctorLeaveMsg() : config.getString("defaultDoctorLeaveMsg"));
        if (StringUtil.isBlank(surveyTaskGroupDTO.getDoctorVoiceMsgUrl())) {
            return;
        }
        // 设置医生语音
        purchaseMainResDoctorInfo.setDoctorVoiceMsgUrl(surveyTaskGroupDTO.getDoctorVoiceMsgUrl());
        // 产品规则：分分 : 秒秒 ；小时不进位
        if (Objects.isNull(surveyTaskGroupDTO.getDoctorVoiceMsgSeconds())) {
            purchaseMainResDoctorInfo.setDoctorVoiceMsgSeconds("05:00");
            return;
        }
        int doctorVoiceMsgSeconds = surveyTaskGroupDTO.getDoctorVoiceMsgSeconds() >= 3600 ? 3599 : surveyTaskGroupDTO.getDoctorVoiceMsgSeconds();
        int minute = doctorVoiceMsgSeconds / 60;
        int seconds = doctorVoiceMsgSeconds % 60;
        String minuteStr = "00";
        String secondsStr = "00";
        if (minute != 0) {
            if (minute < 10) {
                minuteStr = "0" + minute;
            } else {
                minuteStr = "" + minute;
            }
        }
        if (seconds != 0) {
            if (seconds < 10) {
                secondsStr = "0" + seconds;
            } else {
                secondsStr = "" + seconds;
            }
        }
        purchaseMainResDoctorInfo.setDoctorVoiceMsgSeconds(minuteStr + ":" + secondsStr);
    }

    /**
     * 根据taskGroup 构建随访信息
     * @param surveyTaskGroupDTO
     * @param config
     * @return
     */
    private PurchaseMainResSurveyInfo buildSurveyInfoByTaskGroup(SurveyTaskGroupDTO surveyTaskGroupDTO, JSONObject config) {
        // 构建随访主要信息
        PurchaseMainResSurveyInfo purchaseMainResSurveyInfo = new PurchaseMainResSurveyInfo();
        purchaseMainResSurveyInfo.setTaskGroupId(surveyTaskGroupDTO.getTaskGroupId());
        purchaseMainResSurveyInfo.setTaskGroupName(surveyTaskGroupDTO.getTaskGroupName());
        purchaseMainResSurveyInfo.setTemplateId(surveyTaskGroupDTO.getTemplatePlanId());
        purchaseMainResSurveyInfo.setTemplateName(surveyTaskGroupDTO.getTaskGroupName());
        purchaseMainResSurveyInfo.setSkuId(surveyTaskGroupDTO.getSkuId());
        purchaseMainResSurveyInfo.setSkuPrice(surveyTaskGroupDTO.getSkuPrice());
        purchaseMainResSurveyInfo.setCouponPrice(surveyTaskGroupDTO.getSkuPrice());
        purchaseMainResSurveyInfo.setSkuImgUrl(config.getString("defaultMainImage"));
        purchaseMainResSurveyInfo.setCheckExpire(true);
        if (surveyTaskGroupDTO.getCreated() != null && surveyTaskGroupDTO.getBuyExpireDate() != null) {
            purchaseMainResSurveyInfo.setExpireDate(DateUtil.formatDate(surveyTaskGroupDTO.getCreated(), "yyyy.MM.dd") + " - " + DateUtil.formatDate(surveyTaskGroupDTO.getBuyExpireDate(), "yyyy.MM.dd"));
        }
        // 问诊单提单场景值 308
        purchaseMainResSurveyInfo.setBusinessScene(config.getInteger(SurveyPlanSkuConstants.KEYWORD_BUSINESS_SCENE));
        return purchaseMainResSurveyInfo;
    }

    /**
     * 根据template构建医生额外信息
     * @param purchaseMainResDTO
     * @param surveyTemplateDTO
     * @param config
     */
    private void buildDoctorExtendInfoByTemplate(PurchaseMainResDTO purchaseMainResDTO, SurveyTemplateDTO surveyTemplateDTO, JSONObject config) {
        PurchaseMainResDoctorInfo purchaseMainResDoctorInfo = purchaseMainResDTO.getPurchaseMainResDoctorInfo();
        purchaseMainResDoctorInfo.setDoctorLeaveMsg(StringUtil.isNotBlank(surveyTemplateDTO.getDoctorLeaveMsg()) ? surveyTemplateDTO.getDoctorLeaveMsg() : config.getString("defaultDoctorLeaveMsg"));
    }

    /**
     * 根据template 构建随访数据
     * @param surveyTemplateDTO
     * @param config
     * @return
     */
    private PurchaseMainResSurveyInfo buildSurveyInfoByTemplate(SurveyTemplateDTO surveyTemplateDTO,Map paramMap, JSONObject config) {
        log.info("SurveySkuDetailServiceMainDataBuilder run buildSurveyInfoByTemplate");
        //构建随访主要信息
        PurchaseMainResSurveyInfo purchaseMainResSurveyInfo = new PurchaseMainResSurveyInfo();
        purchaseMainResSurveyInfo.setTemplateId(surveyTemplateDTO.getTemplateId());
        purchaseMainResSurveyInfo.setTemplateName(surveyTemplateDTO.getTemplateName());
        purchaseMainResSurveyInfo.setSkuId(surveyTemplateDTO.getSkuId());
        purchaseMainResSurveyInfo.setSkuPrice(surveyTemplateDTO.getSkuPrice());
        purchaseMainResSurveyInfo.setCouponPrice(surveyTemplateDTO.getSkuPrice());
        purchaseMainResSurveyInfo.setSkuImgUrl(config.getString("defaultMainImage"));
        // 问诊单提单场景值 308
        purchaseMainResSurveyInfo.setBusinessScene(config.getInteger(SurveyPlanSkuConstants.KEYWORD_BUSINESS_SCENE));

        Boolean haveSurveyBeneficial = (Boolean)paramMap.get(SurveyPlanSkuConstants.KEYWORD_HAVE_SURVEY_BENEFICIAL);
        Boolean skuMatched = (Boolean)paramMap.get(SurveyPlanSkuConstants.KEYWORD_MATCHED);
        if(Objects.equals(Boolean.TRUE,haveSurveyBeneficial) && Objects.equals(Boolean.TRUE,skuMatched)){
            purchaseMainResSurveyInfo.setPriceStatus(1);
            purchaseMainResSurveyInfo.setSkuPrice(new BigDecimal(0));
            purchaseMainResSurveyInfo.setBusinessScene(412);
        }
        if(Objects.equals(Boolean.FALSE,haveSurveyBeneficial)){
            purchaseMainResSurveyInfo.setBeneficialToast(config.getString(SurveyPlanSkuConstants.KEYWORD_BUSINESS_TOAST));
        }
        return purchaseMainResSurveyInfo;
    }

    /**
     * 根据template 构建随访数据
     * @param surveyTemplateDTO
     * @param config
     * @return
     */
    private PurchaseMainResSurveyInfo buildSurveyByTemplateWihtBeneficial(SurveyTemplateDTO surveyTemplateDTO, JSONObject config) {
        log.info("SurveySkuDetailServiceMainDataBuilder run buildSurveyByTemplateWihtBeneficial");
        //构建随访主要信息
        PurchaseMainResSurveyInfo purchaseMainResSurveyInfo = new PurchaseMainResSurveyInfo();
        purchaseMainResSurveyInfo.setTemplateId(surveyTemplateDTO.getTemplateId());
        purchaseMainResSurveyInfo.setTemplateName(surveyTemplateDTO.getTemplateName());
        purchaseMainResSurveyInfo.setSkuImgUrl(config.getString("defaultMainImage"));
        purchaseMainResSurveyInfo.setPriceStatus(1);
        purchaseMainResSurveyInfo.setSkuPrice(new BigDecimal(0));
        return purchaseMainResSurveyInfo;
    }

    /**
     * 构建导航数据
     * @param purchaseMainResDTO
     * @param config
     */
    private void buildNavigations(PurchaseMainResDTO purchaseMainResDTO, JSONObject config) {
        List<PurchaseMainResNavigationInfo> navigations = JsonUtil.parseArray(config.getString(SurveyPlanSkuConstants.KEYWORD_NAVIGATION), PurchaseMainResNavigationInfo.class);
        navigations.sort(Comparator.comparing(PurchaseMainResNavigationInfo::getNavigationSort));
        purchaseMainResDTO.setNavigation(navigations);
    }

    /**
     * 构建医生主要信息
     * @param purchaseMainResDTO
     * @param paramMap
     * @param config
     */
    private void buildPurchaseMainDoctorInfo(PurchaseMainResDTO purchaseMainResDTO, Map<String, Object> paramMap, JSONObject config) {
        DoctorBaseInfoClientDTO doctorBaseInfo = (DoctorBaseInfoClientDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_DOCTOR_BASE_INFO);
        // 构建医生主要信息
        PurchaseMainResDoctorInfo purchaseMainResDoctorInfo = new PurchaseMainResDoctorInfo();
        purchaseMainResDoctorInfo.setDoctorId(doctorBaseInfo.getDoctorId());
        purchaseMainResDoctorInfo.setDoctorPin(doctorBaseInfo.getPin());
        purchaseMainResDoctorInfo.setDoctorHeadPic(doctorBaseInfo.getDoctorHeadPic());
        purchaseMainResDoctorInfo.setDoctorWelcomeWord(doctorBaseInfo.getDocName() + config.getString("welcomeWord"));
        purchaseMainResDoctorInfo.setDocName(doctorBaseInfo.getDocName());
        purchaseMainResDoctorInfo.setDepartId(doctorBaseInfo.getDepartId());
        purchaseMainResDoctorInfo.setDepartName(doctorBaseInfo.getDepartName());
        purchaseMainResDoctorInfo.setSecondDepartId(doctorBaseInfo.getSecondDepartId());
        purchaseMainResDoctorInfo.setSecondDepartName(doctorBaseInfo.getSecondDepartName());
        purchaseMainResDoctorInfo.setProfessionType(doctorBaseInfo.getProfessionType());
        purchaseMainResDoctorInfo.setProfessionTypeName(doctorBaseInfo.getProfessionTypeName());
        purchaseMainResDoctorInfo.setDoctorTitleId(doctorBaseInfo.getDoctorTitleId());
        purchaseMainResDoctorInfo.setDoctorTitleName(doctorBaseInfo.getDoctorTitleName());
        purchaseMainResDoctorInfo.setHospitalId(doctorBaseInfo.getHospitalId());
        purchaseMainResDoctorInfo.setHospitalGrade(doctorBaseInfo.getHospitalGrade());
        purchaseMainResDoctorInfo.setHospitalName(doctorBaseInfo.getHospitalName());
        purchaseMainResDoctorInfo.setDoctorAdvice(config.getString("doctorAdvice"));
        purchaseMainResDTO.setPurchaseMainResDoctorInfo(purchaseMainResDoctorInfo);
    }

    /**
     * 构建额外的随访信息
     * @param purchaseMainResSurveyInfo
     * @param paramMap
     */
    private void buildSurveyExtendInfo(PurchaseMainResSurveyInfo purchaseMainResSurveyInfo, Map<String, Object> paramMap){
        // 随访计划sku信息
        SurveyPlanTemplateSkuDTO templateSku = null;
        if (paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_TEMPLATE_SKU)) {
            templateSku = (SurveyPlanTemplateSkuDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_TEMPLATE_SKU);
        }
        // 查询优惠券信息
        CouponResultVO couponResultDTO = null;
        if (paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_COUPON)) {
            couponResultDTO = (CouponResultVO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_COUPON);
        }
        // 设置sku 图片
        if (Objects.nonNull(templateSku)) {
            if (StringUtil.isNotBlank(templateSku.getSkuImgUrl())) {
                purchaseMainResSurveyInfo.setSkuImgUrl(templateSku.getSkuImgUrl());
            }
            if (!CollectionUtils.isEmpty(templateSku.getSkuExtraImages())) {
                List<SkuExtraImage> skuExtraImages = new ArrayList<>();
                for (SkuExtraImageDTO item : templateSku.getSkuExtraImages()) {
                    SkuExtraImage skuExtraImage = new SkuExtraImage();
                    BeanUtil.copyProperties(item, skuExtraImage);
                    skuExtraImages.add(skuExtraImage);
                }
                purchaseMainResSurveyInfo.setSkuExtraImages(skuExtraImages);
            }
        }
        // 设置sku优惠价格
        if (Objects.nonNull(couponResultDTO)) {
            if (Objects.nonNull(couponResultDTO.getOrderDueSum()) && Objects.nonNull(couponResultDTO.getOrderSum())) {
                purchaseMainResSurveyInfo.setSkuPrice(couponResultDTO.getOrderDueSum());
                purchaseMainResSurveyInfo.setCouponPrice(couponResultDTO.getOrderSum());
            }
        }
    }

}