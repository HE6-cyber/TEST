package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityDetailResponse;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityRequest;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.ActivityTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance.InsuranceExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.teamquery.NethpTeamQueryClientRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.SortParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 医生主页服务组件执行脚本扩展点
 *
 * @author pengdeman
 */
public class FrontFassDoctorDetailServiceExtendScript extends SingletonScript {

    @Autowired
    private VegaService vegaService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private NethpTeamQueryClientRpc NethpTeamQueryClientRpc;

    /**
     * 查准时保服务
     */
    @Autowired
    private InsuranceExportServiceRpc insuranceExportServiceRpc;

    private static final String SPLIT_STR = "-";

    /**
     * 初始服务集合数据
     */
    private static final String INITIAL_SERVICE_INFO_LIST = "initialServiceInfoList";
    /**
     * 最终返回的服务集合数据
     */
    private static final String FINAL_SERVICE_INFO_LIST = "finalServiceInfoList";
    /**
     * 主页接口返回对象
     */
    private static final String DOCTOR_DETAIL_RESPONSE = "doctorDetailResponse";
    /**
     * 服务配置列表
     */
    private static final String SERVICE_CONFIG_LIST = "serviceConfigList";

    /**
     * 请求参数
     */
    private static final String REQUEST_PARAM = "queryDoctorDetailParam";

    /**
     * 请求参数
     */
    private static final String QUERYDOCTORSERVICEFROM = "queryDoctorServiceFrom";

    /**
     * 义诊活动信息
     */
    private static final String ACTIVITY_MAP = "activityMap";

    private static final Set<String> testResult = Sets.newHashSet("base","old1","old2","new1","new2","new3","new4","new5");

    private static final Map<String,String> BUTTON_MAP = new HashMap<>();
    {
        BUTTON_MAP.put("1-0-basic","去咨询");
        //1-0-sessionRound 限次图文
        BUTTON_MAP.put("1-0-sessionRound","去咨询");
        //1-0-activityid 义诊图文
        //BUTTON_MAP.put("1-0-activityid","去咨询");
        //1-8/1-30 私人医生
        BUTTON_MAP.put("1-8","去咨询");
        BUTTON_MAP.put("1-30","去咨询");
        //专家团队
        BUTTON_MAP.put("1-13","去咨询");

        //1-0-applyPrescribe开药门诊
        BUTTON_MAP.put("1-0-applyPrescribe","去开药");
        //1-0-examineMinutely 便捷复诊
        BUTTON_MAP.put("1-0-examineMinutely","去复诊");
        //4-23 康复随访
        BUTTON_MAP.put("4-23-basic","去咨询");
        BUTTON_MAP.put("4-23","去咨询");
        BUTTON_MAP.put("3-0-basic","去电话");
        BUTTON_MAP.put("3-0","去电话");

        BUTTON_MAP.put("2-0-basic","去视频");
        BUTTON_MAP.put("2-0","去视频");
        BUTTON_MAP.put("4-19-basic","去加号");
        BUTTON_MAP.put("2-35-videoScheduleDiag","去视频");

    }
    private static final Map<String,String> SERVICE_DESC_MAP = new HashMap<>();
    {

        SERVICE_DESC_MAP.put("1-0-basic","不限次沟通");
        //1-0-sessionRound 限次图文
        SERVICE_DESC_MAP.put("1-0-sessionRound","48小时随时提问");
        //1-0-activityid 义诊图文
        //BUTTON_MAP.put("1-0-activityid","去咨询");
        //1-8/1-30 私人医生
        SERVICE_DESC_MAP.put("1-8","全病程医生陪伴");
        SERVICE_DESC_MAP.put("1-30","全病程医生陪伴");

        //专家团队
        SERVICE_DESC_MAP.put("1-13","多名专家共同服务");

        //1-0-applyPrescribe开药门诊
        SERVICE_DESC_MAP.put("1-0-applyPrescribe","门诊患者便捷购药");
        //1-0-examineMinutely 便捷复诊
        SERVICE_DESC_MAP.put("1-0-examineMinutely","及时调整治疗方案");
        //4-23 康复随访
        SERVICE_DESC_MAP.put("4-23-basic","居家享医生照护");
        SERVICE_DESC_MAP.put("4-23","居家享医生照护");
        SERVICE_DESC_MAP.put("3-0-basic","可传图片 交流充分");
        SERVICE_DESC_MAP.put("3-0","可传图片 交流充分");
        SERVICE_DESC_MAP.put("2-0-basic","面对面沟通");
        SERVICE_DESC_MAP.put("2-0","面对面沟通");
        SERVICE_DESC_MAP.put("4-19-basic","免费预约线下就诊");
        SERVICE_DESC_MAP.put("2-35-videoScheduleDiag","值班门诊，当前可约");

    }


    /**
     * 1分钟秒数
     */
    private final static Integer SECOND_TO_MINUTE = 60;

    @Override
    public Object run(Binding binding) {

        PageTouchstoneResult grayOfPlusV2Result = (PageTouchstoneResult) binding.getVariable("plusV2GrayResult");

        if (!binding.hasVariable(INITIAL_SERVICE_INFO_LIST) || Objects.isNull(binding.getVariable(INITIAL_SERVICE_INFO_LIST))) {
            return null;
        }
        List<DoctorServiceInfoClientDTO> initialServiceInfoList = (List<DoctorServiceInfoClientDTO>) binding.getVariable(INITIAL_SERVICE_INFO_LIST);
        if (Objects.isNull(binding.getVariable(FINAL_SERVICE_INFO_LIST))) {
            return null;
        }
        Collection<Services> finalServiceInfoList = (Collection<Services>) binding.getVariable(FINAL_SERVICE_INFO_LIST);
        if (Objects.isNull(binding.getVariable(DOCTOR_DETAIL_RESPONSE))) {
            return null;
        }
        DoctorDetailConfigDTO doctorDetailResponse = (DoctorDetailConfigDTO) binding.getVariable(DOCTOR_DETAIL_RESPONSE);
        logger.info("FrontFassDoctorDetailServiceExtendScript->doctorDetailResponse={}",JsonUtil.toJSONString(doctorDetailResponse));
        if (Objects.isNull(binding.getVariable(SERVICE_CONFIG_LIST))) {
            return null;
        }
        Map<String, ActivitySkuDTO> activityMap = null;
        if (binding.hasVariable(ACTIVITY_MAP)) {
            activityMap = (Map<String, ActivitySkuDTO>) binding.getVariable(ACTIVITY_MAP);
        }
        DoctorInfoDetailClientDTO detailClientDTO = null;
        if (binding.hasVariable("doctorDetail")) {
            detailClientDTO = (DoctorInfoDetailClientDTO) binding.getVariable("doctorDetail");
        }
        QueryDoctorDetailParam requestParam = (QueryDoctorDetailParam) binding.getVariable(REQUEST_PARAM);
        String queryDoctorServiceFrom = (String) binding.getVariable(QUERYDOCTORSERVICEFROM);
        if (Objects.isNull(requestParam)) {
            return null;
        }
        logger.info("FrontFassDoctorDetailServiceExtendScript->requestParam={},queryDoctorServiceFrom={}",JsonUtil.toJSONString(requestParam),queryDoctorServiceFrom);
        DoctorInfoDetailClientDTO doctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("doctorDetail");
        // 服务时长处理
        this.serviceTimeProcesser(initialServiceInfoList, finalServiceInfoList, doctorDetail);

        // 服务卖点处理
        this.serviceDescProcesser(finalServiceInfoList, doctorDetailResponse, activityMap);

        // 处理跳转地址
        this.serviceSkuLinkUrl(requestParam, finalServiceInfoList, doctorDetailResponse, detailClientDTO, activityMap,queryDoctorServiceFrom);

        // 处理服务价格-千人千价，plus v2.0的实验，如果实验是base桶，就走老逻辑计算千人千价，新的已经通过到手价计算过了
        if (Objects.isNull(grayOfPlusV2Result) || (!Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) && !Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString()))) {
            this.servicePriceProcesser(requestParam, finalServiceInfoList, doctorDetail, doctorDetailResponse);
        }

        //处理服务按钮
        this.serviceButtonProcesser(finalServiceInfoList,doctorDetail,activityMap);

        // 处理医生主页挑战地址
        this.doctorHomeUrl(requestParam, doctorDetailResponse);

        // 处理是否有准时保服务
        this.judgeOnTimeInsurance(requestParam,initialServiceInfoList,doctorDetailResponse);

        return null;
    }

    /**
     * 判断是否有准时保服务，并在doctorDetailResponse中添加相应的标志和URL。
     * @param requestParam 查询医生详情的请求参数
     * @param initialServiceInfoList 医生服务信息列表
     * @param doctorDetailResponse 医生详情响应对象
     */
    private void judgeOnTimeInsurance(QueryDoctorDetailParam requestParam, List<DoctorServiceInfoClientDTO> initialServiceInfoList, DoctorDetailConfigDTO doctorDetailResponse) {
        if(CollectionUtil.isEmpty(initialServiceInfoList)){
            return;
        }
        logger.info("FrontFassDoctorDetailServiceExtendScript->initialServiceInfoList={}",JsonUtil.toJSONString(initialServiceInfoList));
        // 如果有义诊服务，就不展示准时保了
//        if(CollectionUtil.isNotEmpty(doctorDetailResponse.getFloatingWindowInfos())){
//            for (FloatingWindowInfoDTO floatingWindowInfoDTO : doctorDetailResponse.getFloatingWindowInfos()){
//                if(FloatingWindowTypeEnum.CHARITY_CLINICS.getTypeKey().equals(floatingWindowInfoDTO.getFloatingWindowType())){
//                    return;
//                }
//            }

//        }
        List<Long> timelyShieldSkuId = new ArrayList<>();
        for (DoctorServiceInfoClientDTO services : initialServiceInfoList){
            // 判断是否有限次的，如果有限次的，就不展示准时保了
            if(null!=services.getServiceGroupId() && services.getServiceGroupId().equals(1009) && Objects.equals(services.getOnSellStatus(), 8)){
                timelyShieldSkuId.add(services.getSkuId());
            }
            // 获取到定向图文的skuId
            if(null!=services.getServiceTypeId() && services.getServiceTypeId().equals(1) && services.getBusinessTypeId()==0 &&services.getSceneCode().equals("basic")){
                timelyShieldSkuId.add(services.getSkuId());
            }
        }
        if(CollectionUtil.isEmpty(timelyShieldSkuId)){
            return;
        }
        // 判断是否有准时保服务
        List<CheckPolicyEligibilityRequest> checkPolicyEligibilityRequestList = new ArrayList<>();
        timelyShieldSkuId.stream().forEach(skuId->{
            // 封装入参
            CheckPolicyEligibilityRequest checkPolicyEligibilityRequest2 = new CheckPolicyEligibilityRequest();
            checkPolicyEligibilityRequest2.setUserPin(requestParam.getPin());
            checkPolicyEligibilityRequest2.setSkuId(skuId);
            checkPolicyEligibilityRequest2.setPolicyTypeId("timelyShield");
            checkPolicyEligibilityRequestList.add(checkPolicyEligibilityRequest2);
        });
        // 判断是否有准时保服务
        List<CheckPolicyEligibilityDetailResponse> checkPolicyEligibilityDetailResponses = insuranceExportServiceRpc.batchCheckPolicyEligibility(checkPolicyEligibilityRequestList);

        if(areAnyEligible(checkPolicyEligibilityDetailResponses)){
            Map<String, Object> extendInfo = doctorDetailResponse.getExtendInfo();
            if (extendInfo == null){
                extendInfo = new HashMap<>();
            }
            extendInfo.put("isOnTimeInsuranceFlag",Boolean.TRUE);
            extendInfo.put("isOnTimeInsuranceUrl", "https://pro.m.jd.com/mall/active/BU7FEWvhhysMD6pMM5AbZqmW2kF/index.html?showhead=no");
            doctorDetailResponse.setExtendInfo(extendInfo);
        }
    }

    public static boolean areAnyEligible(List<CheckPolicyEligibilityDetailResponse> checkPolicyEligibilityDetailResponses) {
        if (CollectionUtil.isEmpty(checkPolicyEligibilityDetailResponses)) {
            return false;
        }
        return checkPolicyEligibilityDetailResponses.stream()
                .anyMatch(response -> "timelyShield".equals(response.getPolicyTypeId()) && Objects.equals(response.isEligible(),Boolean.TRUE));
    }

    private void doctorHomeUrl(QueryDoctorDetailParam requestParam, DoctorDetailConfigDTO doctorDetailResponse) {
        String querySentence = null;
        StringBuilder urlSb = new StringBuilder("https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId="+doctorDetailResponse.getDoctorId());
        try {
            querySentence = requestParam.getQuerySentence();
            if (StringUtils.isNotEmpty(querySentence)){
                urlSb.append("&querySentence=").append(querySentence);
            }
            Map<String, Object> extendInfo = doctorDetailResponse.getExtendInfo();
            if (extendInfo == null){
                extendInfo = new HashMap<>();
            }
            extendInfo.put("doctorHomeUrl",urlSb.toString());
        }catch (Exception e){

        }
    }

    /**
     * 服务按钮和描述处理
     * @param finalServiceInfoList
     */
    private void serviceButtonProcesser(Collection<Services> finalServiceInfoList,DoctorInfoDetailClientDTO doctorInfoDetailClientDTO,Map<String, ActivitySkuDTO> activityMap) {
        logger.info("FrontFassDoctorDetailServiceExtendScript->serviceButtonProcesser->处理按钮和服务描述文按逻辑,finalServiceInfoList={}",JsonUtil.toJSONString(finalServiceInfoList));
        List<ProfessionInfoClientDTO> professionInfoList = doctorInfoDetailClientDTO.getProfessionInfoList();
        if (CollectionUtil.isNotEmpty(professionInfoList)){
            ProfessionInfoClientDTO professionInfoClientDTO = professionInfoList.get(0);
            if (CollectionUtil.isNotEmpty(finalServiceInfoList)){
                for (Services services : finalServiceInfoList) {
                    Map<String, Object> extendInfo = services.getExtendInfo();
                    if (extendInfo == null){
                        extendInfo = new ConcurrentHashMap<>();
                        services.setExtendInfo(extendInfo);
                    }
                    //String key = services.getServiceTypeId() + "-" + services.getBusinessTypeId() + "-" + services.getSceneCode();
                    String button = null;
//                        button = BUTTON_MAP.get(key);
//                        if (StringUtils.isEmpty(button)) {
//                            key = services.getServiceTypeId() + "-" + services.getBusinessTypeId();
//                            button = BUTTON_MAP.get(key);
//                        }
                    Integer professionType = professionInfoClientDTO.getProfessionType();
                    //兜底按钮
                    if (!ProfessionTypeEnum.PROFESSION_DOCTOR.getType().equals(professionType)){
                        button = "去咨询";
                    }else {
                        button = "去问诊";
                    }

                    extendInfo.put("button",button);
                    services.setExtendInfo(extendInfo);

                    String key = services.getServiceTypeId() + "-" + services.getBusinessTypeId() + "-" + services.getSceneCode();
                    String s = "";
                    s = SERVICE_DESC_MAP.get(key);
                    if (StringUtils.isEmpty(s)){
                        key = services.getServiceTypeId() + "-" + services.getBusinessTypeId();
                        s = SERVICE_DESC_MAP.get(key);
                    }
                    //义诊服务特殊处理
                     if ("1-0".equals(services.getServiceTypeId() + "-" + services.getBusinessTypeId()) && ActivityTypeEnum.VOLUNTEER_DIAG.getId().equals(services.getActivityType()) && services.getActivityRemainingNum()>0) {
                        if (MapUtils.isNotEmpty(activityMap)){
                            ActivitySkuDTO activitySkuDTO = activityMap.get(doctorInfoDetailClientDTO.getDoctorId() + SPLIT_STR + services.getSkuId());
                            if (activitySkuDTO != null && activitySkuDTO.getRemainingNum() > 0 && Objects.nonNull(activitySkuDTO.getActivityPrice())
                                    && activitySkuDTO.getActivityPrice().compareTo(new BigDecimal(services.getJdPrice())) < 0){
                                Integer runtimes = Objects.isNull(activitySkuDTO.getRoundTimes()) ? 5 : activitySkuDTO.getRoundTimes();
                                //{X}次随时提问
                                s = runtimes+"次随时提问";
                            }
                        }
                    }
                    //健康管理特殊处理："serviceTypeName":"健康管理"
                    if (StringUtils.isEmpty(s) && "健康管理".equals(services.getServiceTypeName())){
                        s = "定制化健康服务";
                    }
                    //兜底文案
                    if (StringUtils.isEmpty(s)){
                        s = "用心服务 守护健康";
                    }
                    logger.info("FrontFassDoctorDetailServiceExtendScript->serviceButtonProcesser->key={},value={}",key,s);

                    logger.info("FrontFassDoctorDetailServiceExtendScript->serviceButtonProcesser->services={},s={}",JsonUtil.toJSONString( services),s);
                    services.setDesc(s);
                }
            }
        }
    }


    /**
     * 普通图文服务计算平台服务费、算法价格
     * @param requestParam
     * @param finalServiceInfoList
     */
    private void servicePriceProcesser(QueryDoctorDetailParam requestParam, Collection<Services> finalServiceInfoList, DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse) {
        try {
            // 卫材不处理价格
            if (Objects.nonNull(doctorDetail) && Objects.nonNull(doctorDetail.getTenantId()) && Objects.equals("JD1000", doctorDetail.getTenantId())) {
                logger.info("FrontFassDoctorDetailServiceExtendScript->servicePriceProcesser->卫材不处理计算价格逻辑！");
                return;
            }
            // 未登录时不计算平台服务费和平台立减
            if (StringUtil.isBlank(requestParam.getPin())) {
                return;
            }
            Map<String, Object> extendInfo = doctorDetailResponse.getExtendInfo();
            if(Objects.isNull(extendInfo)){
                extendInfo = Maps.newHashMap();
            }
            Map<String,Object> eventTrackin = (Map<String, Object>) extendInfo.get("eventTracking");
            if(Objects.isNull(eventTrackin)){
                eventTrackin = Maps.newHashMap();
            }
            extendInfo.put("eventTracking",eventTrackin);
            PageTouchstoneResult pageTouchstoneResult = signQianrenqianjie(requestParam);

            eventTrackin.put("touchstone_expids",pageTouchstoneResult.getBuriedStr());
            if (!testResult.contains(pageTouchstoneResult.getGrayscaleResultString())) {
                return;
            }
            Map<String, Object> param = new HashMap<>();
            param.put("patientPin", requestParam.getPin());
            List<Map<String, Object>> doctorInfoList = new ArrayList<>();
            // 只有普通图文才进行平台服务费算价
            List<Services> imgTextServiceFilter = finalServiceInfoList.stream()
                    .filter(doctorServiceInfo -> (!Objects.equals(doctorServiceInfo.getActivityType(), NumberUtil.INTEGER_ONE) && doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessTypeId() == 0
                            && (Objects.equals(doctorServiceInfo.getSceneCode(), "basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")))).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(imgTextServiceFilter)) {
                logger.info("FrontFassDoctorDetailServiceExtendScript->servicePriceProcesser->不满足处理规则，imgTextServiceFilter={}", JsonUtil.toJSONString(imgTextServiceFilter));
                return;
            }

            for(Services service : imgTextServiceFilter) {
                Map<String, Object> doctorInfo = new HashMap<>();
                doctorInfo.put("doctorId", requestParam.getDoctorId());
                doctorInfo.put("skuId", service.getSkuId().toString());
                doctorInfo.put("servicePrice", new BigDecimal(service.getCurrentPrice()));
                doctorInfo.put("secondDepartmentId",String.valueOf(doctorDetail.getSecondDepartId()));
                doctorInfoList.add(doctorInfo);
            }

            param.put("doctorInfoList", doctorInfoList);
            param.put("pageFlag","doctor_detail");
            param.put("platformDiscountChainName","predictBatch_00");
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"old1") ||
//                    Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"old2") ||
//                    Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new1") ||
//                    Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new2")){
//                param.put("platformDiscountChainName","predictBatch_6");
//            }
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new3")){
//                param.put("platformDiscountChainName","predictBatch_7");
//            }
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new4")){
//                param.put("platformDiscountChainName","predictBatch_80");
//            }

            Map<String, Map<String, Object>> servicePriceInfo = (Map<String, Map<String, Object>>) vegaService.executeScript("CalculatingServicePriceScript", param);
            if (MapUtils.isEmpty(servicePriceInfo)) {
                logger.info("FrontFassDoctorDetailServiceExtendScript->servicePriceProcesser->没查到这个sku价格 doctorId={}, servicePriceInfo={}", requestParam.getDoctorId(), JsonUtil.toJSONString(servicePriceInfo));
                return;
            }
            for (Services service : finalServiceInfoList) {
                String key = requestParam.getDoctorId()+"_"+service.getSkuId();
                logger.info("FrontFassDoctorDetailServiceExtendScript->servicePriceProcesser->key:{}", key);
                if (MapUtils.isNotEmpty(servicePriceInfo) && Objects.nonNull(servicePriceInfo.get(key))) {
                    Map<String, Object> priceMap = servicePriceInfo.get(key);
                    if (Objects.nonNull(priceMap.get("finalPrice"))) {
                        BigDecimal finalPrice = (BigDecimal) priceMap.get("finalPrice");
                        // 前端逻辑：如果jdPrice和currentPrice不一致，则划线价格展示jdPrice，正常价格展示currentPrice，如果计算后的价格比原价格jdPrice贵会出现划线价格低于展示价格，所以此处特殊处理下，保持两个价格一直则不展示划线价格
                        if (finalPrice.compareTo(new BigDecimal(service.getJdPrice())) >= 0) {
                            service.setJdPrice(finalPrice.stripTrailingZeros().toPlainString());
                        }
                        service.setCurrentPrice(finalPrice.stripTrailingZeros().toPlainString());
                        service.setIndividualPriceId((String)priceMap.get("individualPriceId"));
                        eventTrackin.put("individual_price_id",priceMap.get("individualPriceId"));
                        if (Objects.isNull(doctorDetailResponse.getExtendInfo())) {
                            doctorDetailResponse.setExtendInfo(new HashMap<>());
                        }
                        if (Objects.nonNull(priceMap.get("eventTracking"))) {
                            Map<String, Object> eventTracking = (Map<String, Object>) priceMap.get("eventTracking");
                            if (MapUtils.isNotEmpty(eventTracking)) {
                                doctorDetailResponse.getExtendInfo().put(requestParam.getDoctorId() + "_" + service.getSkuId() + "_eventTracking", eventTracking);
                            }
                        }
                        // 算法立减价格
//                        if (Objects.nonNull(priceMap.get("algorithmPrice"))) {
//                            BigDecimal algorithmPrice = (BigDecimal) priceMap.get("algorithmPrice");
//                            //心理咨询师-6  心理治疗师=17
//                            if (algorithmPrice.compareTo(BigDecimal.ZERO) > 0 && !Objects.equals(doctorDetailResponse.getProfessionType(), 6) && !Objects.equals(doctorDetailResponse.getProfessionType(), 17)) {
//                                doctorDetailResponse.getExtendInfo().put("discountLabelDesc", "立减"+priceMap.get("algorithmPrice"));
//                                doctorDetailResponse.getExtendInfo().put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
//                            }
//                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("FrontFassDoctorDetailServiceExtendScript->servicePriceProcesser->error", e);
        }
    }

    private PageTouchstoneResult signQianrenqianjie(QueryDoctorDetailParam requestParam) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName("qianrenDoctorDetail");
        pageABTestDTO.setPin(requestParam.getPin());
        pageABTestDTO.setBoolDefaultValue(false);
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
        return pageTouchstoneResult;
    }

    /**
     * 根据输入参数生成服务 SKU 的链接 URL，并设置到服务信息中。
     * @param requestParam 查询医生详情的请求参数
     * @param finalServiceInfoList 最终的服务信息列表
     * @param doctorDetailResponse 医生详情的响应数据
     * @param detailClientDTO 医生客户端详细信息
     * @param activityMap 活动 SKU 的映射表
     * @param queryDoctorServiceFrom 查询医生服务的来源
     */
    private void serviceSkuLinkUrl(QueryDoctorDetailParam requestParam, Collection<Services> finalServiceInfoList, DoctorDetailConfigDTO doctorDetailResponse, DoctorInfoDetailClientDTO detailClientDTO, Map<String, ActivitySkuDTO> activityMap,String queryDoctorServiceFrom) {
        Map<String,String> replaceUrlMap = new HashMap<>();
        Services zhuanjia = finalServiceInfoList.stream().filter(s -> s.getServiceTypeId() == 1 && s.getBusinessTypeId() == 13).findFirst().orElse(null);
        if ((zhuanjia != null && zhuanjia.getTeamId() == null) || !processDoctorTeamService(detailClientDTO)){
            replaceUrlMap.put("1-13","list");
        }
        // 查询先支付后预问诊试金石
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(requestParam.getPin(), "doctorDetailPayFirstAb", null, null);
        Boolean isPayFirst = pageTouchstoneResult.getGrayscaleResultBool();
        for(Services services : finalServiceInfoList){
            String urlByTenantId = getUrlByTenantId(doctorDetailResponse.getTenantId(),doctorDetailResponse,services,replaceUrlMap,requestParam);
            // 从NHPFCoreActivity_queryDoctorService查询过来的 ，需要给返回图文的新跳转链接，之前前端自己写死的，现在需要下发
            if(DoctorDetailConstant.QUERY_DOCTOR_SERVICE_FROM_FUNCTION_ID.equals(queryDoctorServiceFrom)){
                if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(services.getServiceTypeId()) && BusinessTypeEnum.COMMON.getType().equals(services.getBusinessTypeId())) {
                    urlByTenantId="https://m.healthjd.com/s/preInquiryNew?doctorId="+services.getDoctorId()+"&inquiryGuideScene=68&serviceTypeId=1&skuId="+services.getSkuId()+"&sourceId=1";
                }
            }
            logger.info("FrontFassDoctorDetailServiceExtendScript->serviceSkuLinkUrl->urlByTenantId={}", urlByTenantId);
            if (StringUtil.isNotBlank(urlByTenantId)){
                String querySentence = null;
                try {
                    querySentence = requestParam.getQuerySentence();
                    if (StringUtils.isNotEmpty(querySentence)){
                        urlByTenantId = urlByTenantId+"&querySentence="+querySentence;
                    }
                }catch (Exception e){

                }
                services.setSkuLinkUrl(urlByTenantId);
            }

            // 先支付后预问诊短支付相关属性
            ActivitySkuDTO activitySkuDTO = null;
            if (MapUtils.isNotEmpty(activityMap)){
                activitySkuDTO = activityMap.get(doctorDetailResponse.getDoctorId() + SPLIT_STR + services.getSkuId());
            }
            // 是否义诊
            Boolean isActivity = activitySkuDTO != null && activitySkuDTO.getRemainingNum() > 0;
            //兼职医生
            if (!Arrays.asList(5,7,19,13,20).contains(requestParam.getChannel()) && Integer.valueOf(1).equals(detailClientDTO.getJobType()) && !isActivity && isPayFirst && Objects.nonNull(services.getExtendInfo()) && services.getServiceTypeId() == 1 && services.getBusinessTypeId() == 0
                    && (Objects.equals(services.getSceneCode(), "basic") || Objects.equals(services.getSceneCode(), "sessionRound")) ) {
                PageTouchstoneResult pageTouchstoneResult1 = signQianrenqianjie(requestParam);
                Map map = new HashMap();
                map.put("costSignAI",true);
                if (pageTouchstoneResult1 != null){
                    if(!testResult.contains(pageTouchstoneResult1.getGrayscaleResultString())){
                        map.put("costSignAI",false);
                    }
                    if(testResult.contains(pageTouchstoneResult1.getGrayscaleResultString())){
                        map.put("platformDiscountChainName","predictBatch_00");
                    }
//                    if(Objects.equals(pageTouchstoneResult1.getGrayscaleResultString(),"new3")){
//                        map.put("platformDiscountChainName","predictBatch_7");
//                    }
//                    if(Objects.equals(pageTouchstoneResult1.getGrayscaleResultString(),"new4")){
//                        map.put("platformDiscountChainName","predictBatch_80");
//                    }
                    map.put("touchstone_expids",pageTouchstoneResult1.getBuriedStr());
                }
                Map extendInfo = new HashMap();
                extendInfo.put("scene",67);
                services.getExtendInfo().put("extendInfo", extendInfo);
                services.getExtendInfo().put("costParam", map);
                services.getExtendInfo().put("infoPost", 1);
                services.getExtendInfo().put("businessScene", 164);
            }
        }
    }


    private boolean processDoctorTeamService( DoctorInfoDetailClientDTO doctorInfoDetail) {
        logger.info("FrontFassDoctorDetailServiceExtendScript->processDoctorTeamService->doctorInfoDetail={}", JsonUtil.toJSONString(doctorInfoDetail));
        DoctorServiceInfoClientDTO minPriceTeamService = new DoctorServiceInfoClientDTO();
        List<DoctorServiceInfoClientDTO> serviceInfoList = doctorInfoDetail.getDoctorServiceInfoClientDTO().stream().filter(serviceInfo -> DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(serviceInfo.getOnSellStatus())).collect(Collectors.toList());
        //医生只有一个自己创建的专家团队标示
        Boolean oneOwnerFlag = false;
        //医生自己创建的团队是否只有一个
        Boolean ownerTeamOneFlag = false;
        //医生加入的团队是否为空
        Boolean joinTeamEmptyFlag = false;
        // 查询该医生创建的专家团队服务
        List<DoctorServiceInfoClientDTO> teamServiceList = serviceInfoList.stream().filter(service -> (service.getServiceTypeId() == 1
                && service.getBusinessTypeId() == 13
                && Objects.equals(DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL,service.getOnSellStatus()))).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(teamServiceList)) {
            if(teamServiceList.size() == 1) {
                ownerTeamOneFlag = true;
            }
            teamServiceList.sort(Comparator.comparing(DoctorServiceInfoClientDTO::getCurrentPrice));
            // 取最低价专家团队服务
            minPriceTeamService = teamServiceList.get(0);
            serviceInfoList.removeAll(teamServiceList);
        }

        try {
            Boolean degraded = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DoctorDetailConstant.DOCTOR_DETAIL_SERVICE_JOIN_TEAM_DEGRADED, false);
            if (!degraded) {
                NethpTeamListQueryParam param = new NethpTeamListQueryParam();
                param.setDoctorId(doctorInfoDetail.getDoctorId());
                param.setOnSellStatus(8);
                // 专家类型 1专家团队；2是基层专家团队（基层保供）
                param.setTeamType(1);
                param.setJoinOnly(true);
                param.setPageIndex(1);
                param.setPageSize(1);
                // 按价格排序
                List<SortParam> sortParams = new ArrayList<>();
                SortParam sortParam = new SortParam();
                sortParam.setSortEnum(1);
                sortParam.setSortColumName("price");
                sortParams.add(sortParam);
                param.setSortParams(sortParams);
                boolean queryDoctorTeamSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.PROCESS_DOCTOR_TEAM_TEAM_QUERY_SWITCH, false);
                if (queryDoctorTeamSwitch) {
                    param.setDoctorStateList(Sets.newHashSet(2));
                    param.setHaveMember(true);
                }
                Pagination<NethpTeamDTO> pagination = NethpTeamQueryClientRpc.getDoctorPageList(param);
                if (Objects.isNull(pagination) || CollectionUtil.isEmpty(pagination.getData() )) {
                    joinTeamEmptyFlag = true;
                }

            }
        } catch (Exception e) {
            logger.error("FrontFassDoctorDetailServiceExtendScript->processDoctorTeamService->error", e);
        }

        //医生只有一个自己创建的专家团队标示 赋值
        if (ownerTeamOneFlag && joinTeamEmptyFlag) {
            oneOwnerFlag = true;
        }
        return oneOwnerFlag;
    }

    /**
     * 根据租户ID、医生信息、服务信息、替换URL映射和查询参数，获取对应的URL。
     * @param tenantId 租户ID
     * @param doctorInfoDto 医生详细信息DTO
     * @param doctorServiceInfo 服务信息
     * @param replaceUrlMap 替换URL映射
     * @param requestParam 查询参数
     * @return 对应的URL
     */
    private String getUrlByTenantId(String tenantId, DoctorDetailConfigDTO doctorInfoDto, Services doctorServiceInfo,
                                    Map<String, String> replaceUrlMap, QueryDoctorDetailParam requestParam) {

        JSONObject linkUrlConfig = getLinkUrlConfig();
        if (MapUtils.isEmpty(linkUrlConfig)){
            logger.info("FrontFassDoctorDetailServiceExtendScript-getLinkUrl 无url配置链接 linkUrlConfig={}",linkUrlConfig);
            return null;
        }
        String key = tenantId+SPLIT_STR+doctorServiceInfo.getServiceTypeId()+SPLIT_STR+doctorServiceInfo.getBusinessTypeId()+SPLIT_STR+doctorServiceInfo.getSceneCode();
        if (!linkUrlConfig.containsKey(key)) {
            key = tenantId+SPLIT_STR+doctorServiceInfo.getServiceTypeId()+SPLIT_STR+doctorServiceInfo.getBusinessTypeId();
        }
        if (!linkUrlConfig.containsKey(key)) {
            key = doctorServiceInfo.getServiceTypeId()+SPLIT_STR+doctorServiceInfo.getBusinessTypeId();
        }

        //同一服务不同跳转url配置
        String  replaceUrlKey = doctorServiceInfo.getServiceTypeId() + SPLIT_STR + doctorServiceInfo.getBusinessTypeId();
        if (MapUtils.isNotEmpty(replaceUrlMap) && replaceUrlMap.containsKey(replaceUrlKey)){
            key = key+replaceUrlMap.get(replaceUrlKey);
        }
        if (!linkUrlConfig.containsKey(key)) {
            logger.info("FrontFassDoctorDetailServiceExtendScript-getLinkUrl 无url配置链接 key={}",key);
            return null;
        }
        String url = linkUrlConfig.getString(key);
        Map<String, Object> map = new HashMap<>();
        map.put("skuId",doctorServiceInfo.getSkuId());
        map.put("doctorId",doctorInfoDto.getDoctorId());
        map.put("serviceTypeId",doctorServiceInfo.getServiceTypeId());
        map.put("businessType",doctorServiceInfo.getBusinessTypeId());
        map.put("secondDepartmentId",doctorInfoDto.getSecondDepartId());
        map.put("doctorName",doctorInfoDto.getName());
        map.put("teamId",doctorServiceInfo.getTeamId());
        if (StringUtil.isNotBlank(requestParam.getUserChiefComplaint())){
            map.put("complaint",requestParam.getUserChiefComplaint());
        }

        url = ParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONStringWithDateFormat(map));
        url = url.replaceAll("\"", "");
        logger.info("FrontFassDoctorDetailServiceExtendScript-getLinkUrl,key={},url={}",key,url);
        // 处理url
        url = removeEmptyDiagid(url);
        logger.info("FrontFassDoctorDetailServiceExtendScript-getLinkUrl-1-url1={}",url);
        return url;

    }

    private String removeEmptyDiagid(String url) {
        try{
            int idx = url.indexOf('?');
            if (idx == -1) return url;
            String base = url.substring(0, idx);
            String queryAndAnchor = url.substring(idx + 1);

            String[] parts = queryAndAnchor.split("#", 2);
            String query = parts[0];
            String anchor = parts.length > 1 ? "#" + parts[1] : "";

            StringBuilder sb = new StringBuilder(base);
            StringBuilder qsb = new StringBuilder();
            for (String param : query.split("&")) {
                // 不加包含 diagid= 的且后面没值的参数
                if (!param.equals("diagId=") && !param.startsWith("diagId=&") && !param.matches("diagId=")) {
                    // 也可以写成  !(param.startsWith("diagid=") && param.length() == "diagid=".length())
                    if (!param.startsWith("diagId=") || param.length() > "diagId=".length()) {
                        if (qsb.length() > 0) qsb.append("&");
                        qsb.append(param);
                    }
                }
            }
            if (qsb.length() > 0) {
                sb.append("?").append(qsb);
            }
            sb.append(anchor);
            return sb.toString();
        } catch (Exception e) {
            logger.error("DoctorListVegaServiceShowNew->removeEmptyDiagid.error=", e);
            return url;
        }
    }

    private JSONObject getLinkUrlConfig() {
        String config = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, "doctorService_jump_url", "{}");
        if (StringUtils.isNotBlank(config)) {
            return JsonUtil.parseObject(config);
        }
        return null;
    };

    /**
     * 服务时长处理，目前只处理视频和电话服务
     *
     * @param initialServiceInfoList 初始服务数据
     * @param finalServiceInfoList 最终返回的服务数据
     */
    private void serviceTimeProcesser(List<DoctorServiceInfoClientDTO> initialServiceInfoList, Collection<Services> finalServiceInfoList, DoctorInfoDetailClientDTO doctorDetail) {

        // 处理电话服务
        List<DoctorServiceInfoClientDTO> initialPhoneService = initialServiceInfoList.stream()
                .filter(initalService -> (initalService.getServiceTypeId() == 3 && initalService.getBusinessTypeId() == 0
                        && (Objects.equals(initalService.getSceneCode(), "customTime") || Objects.equals(initalService.getSceneCode(), "basic")))).collect(Collectors.toList());
        Optional<Services> finalPhoneService = finalServiceInfoList.stream()
                .filter(initalService -> (initalService.getServiceTypeId() == 3 && initalService.getBusinessTypeId() == 0
                        && (Objects.equals(initalService.getSceneCode(), "customTime") || Objects.equals(initalService.getSceneCode(), "basic")))).findFirst();
        finalPhoneService.ifPresent(services -> this.phoneVideoServiceTimeProcess(initialPhoneService, services, doctorDetail));

        // 处理视频服务
        List<DoctorServiceInfoClientDTO> initialVideoService = initialServiceInfoList.stream()
                .filter(initalService -> (initalService.getServiceTypeId() == 2 && initalService.getBusinessTypeId() == 0
                        && (Objects.equals(initalService.getSceneCode(), "customTime") || Objects.equals(initalService.getSceneCode(), "basic")))).collect(Collectors.toList());
        Optional<Services> finalVideoService = finalServiceInfoList.stream()
                .filter(initalService -> (initalService.getServiceTypeId() == 2 && initalService.getBusinessTypeId() == 0
                        && (Objects.equals(initalService.getSceneCode(), "customTime") || Objects.equals(initalService.getSceneCode(), "basic")))).findFirst();
        finalVideoService.ifPresent(services -> this.phoneVideoServiceTimeProcess(initialVideoService, services, doctorDetail));
    }

    /**
     * 电话视频服务时长处理
     * 根据服务数量控制服务时长serviceSceneTime、金额和服务时长分割字符splitChar、金额描述priceDesc
     *
     * @param initialService 初始服务
     * @param finalServiceInfo 最终服务
     */
    private void phoneVideoServiceTimeProcess(List<DoctorServiceInfoClientDTO> initialService, Services finalServiceInfo, DoctorInfoDetailClientDTO doctorDetail) {
        if (CollectionUtil.isNotEmpty(initialService)) {
            if (initialService.size() >= 2) {
                StringBuilder serviceSceneTime = new StringBuilder();
                initialService.stream().filter(service -> Objects.nonNull(service.getTelephoneServiceLength())).forEach(initial -> {
                    int minute = initial.getTelephoneServiceLength() / SECOND_TO_MINUTE;
                    serviceSceneTime.append(minute).append("/");
                });
                if (serviceSceneTime.toString().length() > 0) {
                    serviceSceneTime.deleteCharAt(serviceSceneTime.lastIndexOf("/"));
                    serviceSceneTime.append("分钟");
                    finalServiceInfo.setServiceSceneTime(serviceSceneTime.toString());
                }
                finalServiceInfo.setSplitChar(null);
            } else if (initialService.size() == 1) {
                DoctorServiceInfoClientDTO serviceInfoClientDTO = initialService.get(0);
                if (Objects.nonNull(serviceInfoClientDTO) && Objects.nonNull(serviceInfoClientDTO.getTelephoneServiceLength())) {
                    int minute = serviceInfoClientDTO.getTelephoneServiceLength() / SECOND_TO_MINUTE;
                    finalServiceInfo.setServiceSceneTime(minute+"分钟");
                } else {
                    finalServiceInfo.setServiceSceneTime("15分钟");
                    if (Objects.nonNull(doctorDetail.getTenantId()) && !"JD1000".equals(doctorDetail.getTenantId())) {
                        Profiler.businessAlarm("UmpCustom_not_TelephoneServiceLength", String.format("医生服务没有服务时长，医生id:%s, 服务id:%s, 日志id：%s", serviceInfoClientDTO.getDoctorId(), serviceInfoClientDTO.getSkuId(), MDC.get(SystemConstant.RX_LOGID)));
                    } else {
                        logger.info(String.format("卫材医生服务没有服务时长，医生id:%s, 服务id:%s", serviceInfoClientDTO.getDoctorId(), serviceInfoClientDTO.getSkuId()));
                    }
                }
                finalServiceInfo.setPriceDesc(null);
            }
            logger.info("FrontFassDoctorDetailServiceExtendScript->finalServiceInfo={}", JsonUtil.toJSONString(finalServiceInfo));
        }
    }


    /**
     * 服务卖点描述处理
     *  @param finalServiceInfoList 最终返回的服务列表
     * @param doctorDetailResponse 接口返回对象
     * @param activityMap
     */
    private void serviceDescProcesser(Collection<Services> finalServiceInfoList, DoctorDetailConfigDTO doctorDetailResponse, Map<String, ActivitySkuDTO> activityMap) {
        Optional<Services> finalPhoneService = finalServiceInfoList.stream()
                .filter(initalService -> (initalService.getServiceTypeId() == 3 && initalService.getBusinessTypeId() == 0
                        && (Objects.equals(initalService.getSceneCode(), "customTime") || Objects.equals(initalService.getSceneCode(), "basic")))).findFirst();
        if (finalPhoneService.isPresent()) {
            Services ps = finalPhoneService.get();
            if (Objects.nonNull(doctorDetailResponse.getProfessionType()) && doctorDetailResponse.getProfessionType() == 1) {
                ps.setDesc("可传图片 高效沟通");
                ps.setExtDesc("电话沟通，交流问题更充分");
            } else {
                ps.setDesc("问题沟通更充分");
                if (Objects.nonNull(ps.getServiceSceneTime())) {
                    ps.setExtDesc((ps.getServiceSceneTime().contains("/") ? "沟通时长可选" :"沟通时长最多") +ps.getServiceSceneTime()+ "<br/>问题表达更全面，解决问题更高效");
                } else {
                    ps.setExtDesc("问题表达更全面，解决问题更高效");
                }
            }
        }
        Optional<Services> finalVideoService = finalServiceInfoList.stream()
                .filter(initalService -> (initalService.getServiceTypeId() == 2 && initalService.getBusinessTypeId() == 0
                        && (Objects.equals(initalService.getSceneCode(), "customTime") || Objects.equals(initalService.getSceneCode(), "basic")))).findFirst();
        if (finalVideoService.isPresent()) {
            Services vs = finalVideoService.get();
            if (Objects.nonNull(doctorDetailResponse.getProfessionType()) && doctorDetailResponse.getProfessionType() == 1) {
                vs.setDesc("病情观察更细致");
                vs.setExtDesc("面对面，观察病情更仔细");
            } else {
                vs.setDesc("问题观察更细致");
                vs.setExtDesc((vs.getServiceSceneTime().contains("/") ? "沟通时长可选" :"沟通时长最多") +vs.getServiceSceneTime()+ "<br/>问题观察更细致，看见专家更安心");
            }
        }
        for (Services service : finalServiceInfoList) {
            //图文问诊：适合进行详细、全面的咨询，不限次沟通
            //电话问诊：和医生电话沟通，交流问题更充分
            //视频问诊：和医生面对面沟通，观察病情更仔细
            //门诊加号：医院挂不到，免费来加号
            //私人医生：专属医生会员，全病程医生陪伴
            //康复指导：定时医嘱提醒，居家享医生照护
            //便捷复诊：追踪病情变化，及时调整治疗方案
            if ((service.getServiceTypeId() == 1 && service.getBusinessTypeId() == 0
                    && Objects.equals(service.getSceneCode(), "basic"))){
                service.setExtDesc("不限次沟通，详细全面");
                if (MapUtils.isNotEmpty(activityMap)){
                    ActivitySkuDTO activitySkuDTO = activityMap.get(doctorDetailResponse.getDoctorId() + SPLIT_STR + service.getSkuId());
                    if (activitySkuDTO != null && activitySkuDTO.getRemainingNum() > 0 && Objects.nonNull(activitySkuDTO.getActivityPrice()) && activitySkuDTO.getActivityPrice().compareTo(new BigDecimal(service.getJdPrice())) < 0){
                        Integer runtimes = Objects.isNull(activitySkuDTO.getRoundTimes()) ? 5 : activitySkuDTO.getRoundTimes();
                        //service.setExtDesc("48小时内，"+runtimes+"次随时提问，支持回看");
                        service.setExtDesc(runtimes+"次随时提问，支持回看");
                    }
                }
            }
            if ((service.getServiceTypeId() == 1 && service.getBusinessTypeId() == 0
                    && Objects.equals(service.getSceneCode(), "examineMinutely"))){
                service.setExtDesc("追踪病情，及时调整方案");
                if (MapUtils.isNotEmpty(activityMap)){
                    ActivitySkuDTO activitySkuDTO = activityMap.get(doctorDetailResponse.getDoctorId() + SPLIT_STR + service.getSkuId());
                    if (activitySkuDTO != null && activitySkuDTO.getRemainingNum() > 0 && Objects.nonNull(activitySkuDTO.getActivityPrice()) && activitySkuDTO.getActivityPrice().compareTo(new BigDecimal(service.getJdPrice())) < 0){
                        Integer runtimes = Objects.isNull(activitySkuDTO.getRoundTimes()) ? 5 : activitySkuDTO.getRoundTimes();
                        //service.setExtDesc("48小时内，"+runtimes+"次随时提问，支持回看");
                        service.setExtDesc(runtimes+"次随时提问，支持回看");
                    }
                }
            }
            if ((service.getServiceTypeId() == 1 && service.getBusinessTypeId() == 0
                    && Objects.equals(service.getSceneCode(), "applyPrescribe"))){
                service.setExtDesc("便捷购药，送药到家");
                if (MapUtils.isNotEmpty(activityMap)){
                    ActivitySkuDTO activitySkuDTO = activityMap.get(doctorDetailResponse.getDoctorId() + SPLIT_STR + service.getSkuId());
                    if (activitySkuDTO != null && activitySkuDTO.getRemainingNum() > 0 && Objects.nonNull(activitySkuDTO.getActivityPrice()) && activitySkuDTO.getActivityPrice().compareTo(new BigDecimal(service.getJdPrice())) < 0){
                        Integer runtimes = Objects.isNull(activitySkuDTO.getRoundTimes()) ? 5 : activitySkuDTO.getRoundTimes();
                        service.setExtDesc("48小时内，"+runtimes+"次随时提问，支持回看");
                    }
                }
            }
            if ((service.getServiceTypeId() == 1 && service.getBusinessTypeId() == 13)){
                service.setExtDesc("一次咨询，多名专家服务");
            }
            if ((service.getServiceTypeId() == 1 && service.getBusinessTypeId() == 0
                    && Objects.equals(service.getSceneCode(), "sessionRound"))){
                service.setExtDesc("5次追问机会，支持回看");
                if (MapUtils.isNotEmpty(activityMap)){
                    ActivitySkuDTO activitySkuDTO = activityMap.get(doctorDetailResponse.getDoctorId() + SPLIT_STR + service.getSkuId());
                    if (activitySkuDTO != null && activitySkuDTO.getRemainingNum() > 0 && Objects.nonNull(activitySkuDTO.getActivityPrice()) && activitySkuDTO.getActivityPrice().compareTo(new BigDecimal(service.getJdPrice())) < 0){
                        Integer runtimes = Objects.isNull(activitySkuDTO.getRoundTimes()) ? 5 : activitySkuDTO.getRoundTimes();
                        //service.setExtDesc("48小时内，"+runtimes+"次随时提问，支持回看");
                        service.setExtDesc(runtimes+"次随时提问，支持回看");
                    }
                }
            }
            if ((service.getServiceTypeId() == 4 && service.getBusinessTypeId() == 19)){
                service.setExtDesc("医院挂不到，免费来加号");
            }
            if ((service.getServiceTypeId() == 4 && service.getBusinessTypeId() == 23)){
                service.setExtDesc("定时医嘱提醒，居家享照护");
            }
            if ((service.getServiceTypeId() == 1 && (service.getBusinessTypeId() == 8 || service.getBusinessTypeId() == 30))){
                //心理咨询师-6 心理治疗师=17
                if (Objects.nonNull(doctorDetailResponse.getProfessionType()) && (Objects.equals(6, doctorDetailResponse.getProfessionType()) || Objects.equals(17, doctorDetailResponse.getProfessionType()))) {
                    service.setExtDesc("专属健康方案，全程陪伴");
                } else {
                    service.setExtDesc("专属会员，全病程医生陪伴");
                }
            }
            if (service.getServiceTypeId() == 1 && service.getBusinessTypeId() == 0 && Objects.equals(service.getSceneCode(), "prePsyCounsel")){
                service.setExtDesc("首次咨询，30分钟电话沟通<br/>深入了解，精准评估");
            }
            if (Objects.isNull(service.getServiceTypeId()) && Objects.isNull(service.getBusinessTypeId())) {
                service.setExtDesc("定制化健康服务");
            }
            if(service.getServiceTypeId() == 2 && service.getBusinessTypeId() == 35 && "videoScheduleDiag".equals(service.getSceneCode())){
                service.setExtDesc("晚间在线值班，沟通更高效");
            }
        }
    }
}
