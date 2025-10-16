package com.jd.newnethp.diag.front.center.service.script.recommend;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.jdh.algorithm.engineering.system.center.proxy.dto.ProxyRequestDTO;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityDetailResponse;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityRequest;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityResponse;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DiseaseDomain;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryRecommendDoctorParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.AggDomain;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiseaseDomainDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.RecommendDoctorListResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.FinalPriceCouponDTO;
import com.jd.newnethp.diag.front.center.export.recommend.dto.DoctorQuickRecommendDTO;
import com.jd.newnethp.diag.front.center.export.recommend.dto.PreInquiryRecommendDoctorParam;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.AreaService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.recommend.RecommendService;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.ProxyServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain.*;
import com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance.InsuranceExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 预问诊推荐医生脚本
 * @Author liliting1
 * @Date 2024/1/29
 * @Description:
 * @Version 1.0
 */
public class FrontFassRecommendDoctorScript extends SingletonScript {
    @Resource
    private ProxyServiceExportRpc proxyServiceExportRpc;
    @Autowired
    private AreaService areaService;
    @Resource
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;
    @Resource
    private DuccUtil duccUtil;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private DoctorListService doctorListService;
    @Resource
    private GrayscaleService grayscaleService;
    @Resource
    private RecommendService recommendService;
    /**
     * 查准时保服务
     */
    @Autowired
    private InsuranceExportServiceRpc insuranceExportServiceRpc;

    @Autowired
    private VegaService vegaService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;

    /**
     * 默认的sceneCode
     */
    private static final  String DEFAULT_SCENECODE = "preInquiry";
    /**
     * 默认的排序方式sortType
     */
    private static final  String DEFAULT_SORTTYPE = "default";

    private static final List<AggDomain> aggList = new ArrayList<>();
    static {
        aggList.add(new AggDomain("综合排序","preInquiry","default",false));
        aggList.add(new AggDomain("本地医生","preInquiryLocal","default",false));
        aggList.add(new AggDomain("好评优先","preInquiry","goodCommetsDesc",false));
        aggList.add(new AggDomain("回复极速","preInquiry","replyTimeAsc",false));
        aggList.add(new AggDomain("知名专家","preInquiryFamous","default",false));
    }

    private static final Set<String> testResult =
            Sets.newHashSet("base","old1","old2","new1","new2","new3","new4","new5");
//            Sets.newHashSet("xiugai");

    @Override
    public Object run(Binding binding) {
        logger.info("RecommendDoctorScript->binding={}", JsonUtil.toJSONString(binding));
        if (Objects.isNull(binding.getVariable("queryRecommendDoctorParam"))) {
            return null;
        }
        QueryRecommendDoctorParam queryRecommendDoctorParam = buildParam(binding);
        Map result = new HashMap();
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName("qianrenDoctorDetail");
        pageABTestDTO.setPin(queryRecommendDoctorParam.getPin());
        pageABTestDTO.setBoolDefaultValue(false);
        PageTouchstoneResult pageTouchstoneResultQianren = grayscaleService.pageTouchstone(pageABTestDTO);
        result.put("qianRenQianJiaAbTest",pageTouchstoneResultQianren);
        if (testResult.contains(pageTouchstoneResultQianren.getGrayscaleResultString())) {
            result.put("isQianRenQianJia",true);
        }
        PageTouchstoneResult pageTouchstoneResult = pageCut(queryRecommendDoctorParam.getPin());
        result.putAll(JsonUtil.parseObject(JsonUtil.toJSONString(pageTouchstoneResult), Map.class));
        if (pageTouchstoneResult != null && pageTouchstoneResult.getGrayscaleResultBool()){
            queryRecommendDoctorParam.setPageSize(10);
            result = this.queryRecommendDoctorList(queryRecommendDoctorParam,result);
            return result;
        }
        logger.info("RecommendDoctorScript->queryRecommendDoctorParam={}", JsonUtil.toJSONString(queryRecommendDoctorParam));
        return this.queryRecommendDoctorListOld(queryRecommendDoctorParam,result);
    }

    private QueryRecommendDoctorParam buildParam(Binding binding){
        QueryRecommendDoctorParam queryRecommendDoctorParam = JsonUtil.parseObject(binding.getVariable("queryRecommendDoctorParam").toString(),QueryRecommendDoctorParam.class);
        String pin =(String) binding.getVariable("pin");
        queryRecommendDoctorParam.setPin(pin);
        if (StringUtil.isEmpty(queryRecommendDoctorParam.getSceneCode())){
            queryRecommendDoctorParam.setSceneCode(DEFAULT_SCENECODE);
        }
        if (StringUtil.isEmpty(queryRecommendDoctorParam.getSortType())){
            queryRecommendDoctorParam.setSortType(DEFAULT_SORTTYPE);
        }
        //对sceneCode 进行转化
        //如果用户即选择了查询场景又选择了疾病标签，需要对sceneCode做一下转化
        if (CollectionUtil.isNotEmpty(queryRecommendDoctorParam.getDiseaseSet())){
            if (queryRecommendDoctorParam.getSceneCode().equals(DEFAULT_SCENECODE) ){
                queryRecommendDoctorParam.setSceneCode("preInquiryDis");
            }
            if (queryRecommendDoctorParam.getSceneCode().equals("preInquiryLocal") ){
                queryRecommendDoctorParam.setSceneCode("preInquiryLocalDis");
            }
            if (queryRecommendDoctorParam.getSceneCode().equals("preInquiryFamous")){
                queryRecommendDoctorParam.setSceneCode("preInquiryFamousDis");
            }
        }
        return queryRecommendDoctorParam;
    }


    private PageTouchstoneResult abStone (String userPin){
        try {
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPin(userPin);
            pageABTestDTO.setPageName("preInquiryRecommendAB");
            //试金石判断走哪个页面
            PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
            logger.info("RecommendDoctorScript pageCut userPin={},result={}",userPin,JsonUtil.toJSONString(result));
            return result;
        }catch (Exception e){
            logger.error("RecommendDoctorScript pageCut error ",e);
        }
        return null;
    }

    /**
     * 切量
     * @param userPin
     * @return
     */
    private PageTouchstoneResult pageCut (String userPin){
        try {
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPin(userPin);
            pageABTestDTO.setPageName("rapidDiagPreInquiryRecommendAB");
            //试金石判断走哪个页面
            PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
            logger.info("RecommendDoctorScript pageCut userPin={},result={}",userPin,JsonUtil.toJSONString(result));
            return result;
        }catch (Exception e){
            logger.error("RecommendDoctorScript pageCut error ",e);
        }
        return null;
    }

    private Map queryRecommendDoctorList(QueryRecommendDoctorParam queryRecommendDoctorParam, Map result){
        ProxyRequestDTO proxyRequestDTO = this.buildRequestDTO(queryRecommendDoctorParam);
        AlgorithmRecommendDTO algorithmRecommendDTO = proxyServiceExportRpc.proxy("RecommendDoctorScript", queryRecommendDoctorParam.getSceneCode(), proxyRequestDTO);
        if (algorithmRecommendDTO == null){
            return null;
        }
        //增加测试医生,方便测试
        String testDocId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_TEST_ID_LIST);
        if(StringUtil.isNotEmpty(testDocId)){
            List<AlgorithmRecommendDoctorDTO> commonList = algorithmRecommendDTO.getContent();
            if(CollectionUtil.isNotEmpty(commonList)){
                commonList.addAll(0, Arrays.stream(testDocId.split(FrontConstant.SYMBAL_COMMA)).map(item->{
                    AlgorithmRecommendDoctorDTO docDto = new AlgorithmRecommendDoctorDTO();
                    docDto.setDoctorId(Long.valueOf(item));
                    return docDto;
                }).collect(Collectors.toList()));
            }
        }

        //获取返回结果里的去重后的dockerId
        Set<Long> doctorIdSet = Sets.newHashSet();
        List<DoctorListItemDTO> doctorListItemList = Lists.newLinkedList();
        String traceId = null;

        Set<Long> longSet = algorithmRecommendDTO.getContent().stream().map(AlgorithmRecommendDoctorDTO::getDoctorId).collect(Collectors.toSet());
        doctorIdSet.addAll(longSet);
        if (StringUtil.isNotBlank(algorithmRecommendDTO.getTraceId())) {
            traceId = algorithmRecommendDTO.getTraceId();
        }
        //调用批量查询医生接口
        List<DoctorInfoClientDTO> doctorInfoList = doctorSearchRpc.queryDoctorInfoByIdList(Lists.newArrayList(doctorIdSet), TenantTypeEnum.JD_JD.getCode());
        logger.info("RecommendDoctorScript->doctorInfoList:{}，traceId={}", JsonUtil.toJSONString(doctorInfoList),traceId);
        if (CollectionUtil.isEmpty(doctorInfoList)) {
            logger.error("RecommendDoctorScript->通过医生id未查询到医生信息!!!!");
            return null;
        }

        DoctorListSearchSupportDTO doctorListSearchSupport = new DoctorListSearchSupportDTO();
        doctorListSearchSupport.setChannel(queryRecommendDoctorParam.getChannel());
        doctorListSearchSupport.setPin(queryRecommendDoctorParam.getPin());
        doctorListSearchSupport.putParamContextObject(DoctorCompConstants.PARAM_USER_LAT, queryRecommendDoctorParam.getLat());
        doctorListSearchSupport.putParamContextObject(DoctorCompConstants.PARAM_USER_LNG, queryRecommendDoctorParam.getLon());

        String duccKey = DoctorListConfigConstants.DOCTOR_LIST_PRE_DIAG_RECOMMEND_DOCTOR_LIST;
        String stringConfig = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, duccKey, "");
        if (StringUtil.isEmpty(stringConfig)) {
            logger.error("RecommendDoctorScript->config is null!!!!");
            return null;
        }
        Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
        if (MapUtils.isEmpty(configMap) || Objects.isNull(configMap.get(DoctorListConfigConstants.FLOOR_SHOW))) {
            logger.error("RecommendDoctorScript->config floorShow is null!!!!");
            return null;
        }
        List<String> doctorListComponentList = (List<String>) configMap.get(DoctorListConfigConstants.FLOOR_SHOW);
        doctorListSearchSupport.setDoctorListConfig(configMap);
        doctorListSearchSupport.setDoctorModuleList(doctorListComponentList);
        doctorInfoList.forEach(doctorInfo -> {
            DoctorListItemDTO doctorListItem = new DoctorListItemDTO();
            doctorListItem.setDoctorId(doctorInfo.getDocId());
            doctorListItem.setExtendInfo(new ConcurrentHashMap<>());
            // 判断准时保的skuId
            List<Long> timelyShieldSkuId = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(doctorInfo.getDoctorServiceInfoList())) {
                List<Services> servicesList = new ArrayList<>();
                doctorInfo.getDoctorServiceInfoList().forEach(doctorServiceInfoClientDTO -> {
                    Services serviceInfo = new Services();
                    BeanUtil.copyProperties(doctorServiceInfoClientDTO, serviceInfo);
                    serviceInfo.setJdPrice(doctorServiceInfoClientDTO.getJdPrice().toString());
                    serviceInfo.setCurrentPrice(doctorServiceInfoClientDTO.getCurrentPrice().toString());
                    servicesList.add(serviceInfo);
                    // 获取到定向图文的skuId
                    if(null!=doctorServiceInfoClientDTO.getServiceTypeId() && doctorServiceInfoClientDTO.getServiceTypeId().equals(1) && doctorServiceInfoClientDTO.getBusinessTypeId()==0 &&doctorServiceInfoClientDTO.getSceneCode().equals("basic")){
                        timelyShieldSkuId.add(doctorServiceInfoClientDTO.getSkuId());
                    }
                    // 获取到限次图文127的skuId
                    if(null!=doctorServiceInfoClientDTO.getServiceGroupId() && doctorServiceInfoClientDTO.getServiceGroupId().equals(1009) && Objects.equals(doctorServiceInfoClientDTO.getOnSellStatus(), 8)){
                        timelyShieldSkuId.add(doctorServiceInfoClientDTO.getSkuId());
                    }
                });
                doctorListItem.setServiceList(servicesList);
            }
            if (CollectionUtil.isNotEmpty(timelyShieldSkuId)) {
                // 判断是否有准时保服务
                List<CheckPolicyEligibilityRequest> checkPolicyEligibilityRequestList = new ArrayList<>();
                timelyShieldSkuId.stream().forEach(skuId->{
                    // 封装入参
                    CheckPolicyEligibilityRequest checkPolicyEligibilityRequest = new CheckPolicyEligibilityRequest();
                    checkPolicyEligibilityRequest.setUserPin(queryRecommendDoctorParam.getPin());
                    checkPolicyEligibilityRequest.setSkuId(skuId);
                    checkPolicyEligibilityRequest.setPolicyTypeId("timelyShield");
                    checkPolicyEligibilityRequestList.add(checkPolicyEligibilityRequest);
                });
                List<CheckPolicyEligibilityDetailResponse> checkPolicyEligibilityDetailResponses = insuranceExportServiceRpc.batchCheckPolicyEligibility(checkPolicyEligibilityRequestList);
                Map<String, Object> extendInfo = new HashMap<>();
                if(areAnyEligible(checkPolicyEligibilityDetailResponses)){
                    extendInfo.put("isOnTimeInsuranceFlag", Boolean.TRUE);
                    extendInfo.put("isOnTimeInsuranceUrl", "https://pro.m.jd.com/mall/active/BU7FEWvhhysMD6pMM5AbZqmW2kF/index.html?showhead=no");
                }
                // extendInfo设置准时保信息
                doctorListItem.setExtendInfo(extendInfo);
            }
            doctorListItemList.add(doctorListItem);
        });
        doctorListService.multithreadExecuteComponent(doctorListComponentList, doctorInfoList, doctorListSearchSupport, doctorListItemList);
        if (CollectionUtil.isEmpty(doctorListItemList)) {
            return null;
        }
        RecommendDoctorListResultDTO recommendDoctorListResultDTO = new RecommendDoctorListResultDTO();
        recommendDoctorListResultDTO.setTraceId(algorithmRecommendDTO.getTraceId());
        PageTouchstoneResult pageTouchstoneResult = abStone(queryRecommendDoctorParam.getPin());
        Set<String> reportABSet = algorithmRecommendDTO.getReportABSet();
        if (Objects.isNull(reportABSet)){
            reportABSet = new HashSet<>();
        }
        reportABSet.add(pageTouchstoneResult.getBuriedStr());
        recommendDoctorListResultDTO.setReportABSet(reportABSet);
        //单个标签返回对象
        //单个标签推荐医生列表-不改变列表顺序
        List<DoctorListItemDTO> imRecommendDoctorListItemList = Lists.newLinkedList();
        List<AlgorithmRecommendDoctorDTO> itemDoctorInfoList = algorithmRecommendDTO.getContent();
        List<Long> itemDoctorIds = itemDoctorInfoList.stream().map(AlgorithmRecommendDoctorDTO::getDoctorId).collect(Collectors.toList());

        // 为你优选&预问诊医生推荐融合需求改动 https://joyspace.jd.com/pages/IfxFYtWjC7mGiRF3aBbE
        Boolean isPreferredForYou = Objects.nonNull(queryRecommendDoctorParam.getRecommendDoctorType()) && Objects.equals(queryRecommendDoctorParam.getRecommendDoctorType(), "preferredForYou");

        Map<Long, DoctorListItemDTO> mapRecommendDoctor = new HashMap();
        logger.info("FrontFassRecommendDoctorScript->doctorListItemList={}", JsonUtil.toJSONString(doctorListItemList));
        for (DoctorListItemDTO doctorListItemDTO : doctorListItemList) {
            if (CollectionUtil.isEmpty(doctorListItemDTO.getServiceList())) {
                logger.info("FrontFassRecommendDoctorScript->医生{}没有图文服务不做展示！", doctorListItemDTO.getDoctorId());
                continue;
            }
            DoctorListItemDTO doctorListItem = new DoctorListItemDTO();
            BeanUtil.copyProperties(doctorListItemDTO, doctorListItem);
            doctorListItem.setTraceId(traceId);
            if (isPreferredForYou) {
                String goodAtStr = "";
                if (Objects.nonNull(doctorListItem.getGoodAtInfo())) {
                    goodAtStr = doctorListItem.getGoodAtInfo().getDoctorGoodAt();
                    doctorListItem.getGoodAtInfo().setDoctorGoodIcon("https://img13.360buyimg.com/imagetools/jfs/t1/93025/12/35094/2897/647dde8aF9e9c5c08/742ce6073e829a14.png");
                }
                if (CollectionUtil.isNotEmpty(algorithmRecommendDTO.getDiseaseDomainList()) || CollectionUtil.isNotEmpty(queryRecommendDoctorParam.getDiseaseNameList())) {
                    // 第一次疾病方向从搜索接口获取，后面从前段获取疾病方向
                    List<String> originDiseaseNameList;
                    if (CollectionUtil.isNotEmpty(queryRecommendDoctorParam.getDiseaseNameList())) {
                        originDiseaseNameList = queryRecommendDoctorParam.getDiseaseNameList();
                    } else {
                        originDiseaseNameList = algorithmRecommendDTO.getDiseaseDomainList().stream().map(DiseaseDomainDTO::getDiseaseDomainName).collect(Collectors.toList());
                    }
                    logger.info("RecommendDoctorScript->originDiseaseNameList={}", JsonUtil.toJSONString(originDiseaseNameList));
                    // 如果存在疾病方向词才处理【线上帮助】文案逻辑
                    if (CollectionUtil.isNotEmpty(originDiseaseNameList)) {
                        // 先判断疾病方向是不是同时在主诉和擅长中，在的话只拼接这一个词
                        String finalDiseaseName = "";
                        for (String diseaseNameStr : originDiseaseNameList) {
                            if (Objects.nonNull(queryRecommendDoctorParam.getDiseaseDesc()) && queryRecommendDoctorParam.getDiseaseDesc().contains(diseaseNameStr) && goodAtStr.contains(diseaseNameStr)) {
                                finalDiseaseName = diseaseNameStr;
                                break;
                            }
                        }
                        // 如果没有同时存在，则判断疾病方向在不在主诉中，在的话取第一个
//                        if (StringUtil.isBlank(finalDiseaseName)) {
//                            for (String diseaseNameStr : originDiseaseNameList) {
//                                if (Objects.nonNull(queryRecommendDoctorParam.getDiseaseDesc()) && queryRecommendDoctorParam.getDiseaseDesc().contains(diseaseNameStr)) {
//                                    finalDiseaseName = diseaseNameStr;
//                                    break;
//                                }
//                            }
//                        }
                        // 如果主诉中不存在，则判断疾病方向在不在擅长中，在的话取第一个
                        if (StringUtil.isBlank(finalDiseaseName)) {
                            for (String diseaseNameStr : originDiseaseNameList) {
                                if (goodAtStr.contains(diseaseNameStr)) {
                                    finalDiseaseName = diseaseNameStr;
                                    break;
                                }
                            }
                        }
                        // 如果都没有，就取第一个疾病方向词
//                        if (StringUtil.isBlank(finalDiseaseName) && CollectionUtil.isNotEmpty(queryRecommendDoctorParam.getDiseaseNameList())) {
//                            finalDiseaseName = queryRecommendDoctorParam.getDiseaseNameList().get(0);
//                        }
//                        if (StringUtil.isBlank(finalDiseaseName) && CollectionUtil.isNotEmpty(algorithmRecommendDTO.getDiseaseDomainList())) {
//                            finalDiseaseName = algorithmRecommendDTO.getDiseaseDomainList().get(0).getDiseaseDomainName();
//                        }
                        if (StringUtil.isBlank(finalDiseaseName)) {
                            finalDiseaseName = queryRecommendDoctorParam.getSecondDepartmentName();
                        }
                        if (CollectionUtil.isNotEmpty(queryRecommendDoctorParam.getDiseaseNameList()) || CollectionUtil.isNotEmpty(algorithmRecommendDTO.getDiseaseDomainList())) {
                            Map patientSelection = new HashMap<>();
                            String diseaseNameListStr;
                            if (Objects.nonNull(doctorListItem.getFeedbackInfo()) && Objects.nonNull(doctorListItem.getFeedbackInfo().getReceivePatientNum()) && !Objects.equals("-", doctorListItem.getFeedbackInfo().getReceivePatientNum())) {
                                diseaseNameListStr = "线上帮助过" + doctorListItem.getFeedbackInfo().getReceivePatientNum() + "名" + finalDiseaseName + "患者";
                            } else {
                                diseaseNameListStr = "擅长处理" + finalDiseaseName + "问题";
                            }
                            patientSelection.put("patientSelectionContent", diseaseNameListStr);
                            patientSelection.put("patientSelectionIcon", "https://img13.360buyimg.com/imagetools/jfs/t1/93025/12/35094/2897/647dde8aF9e9c5c08/742ce6073e829a14.png");
                            doctorListItem.getExtendInfo().put("patientSelection", patientSelection);
                        }
                    }
                }
            }
            mapRecommendDoctor.put(doctorListItemDTO.getDoctorId(), doctorListItem);
        }
        for (Long doctorId : itemDoctorIds) {
            if (mapRecommendDoctor.containsKey(doctorId)) {
                imRecommendDoctorListItemList.add(mapRecommendDoctor.get(doctorId));
            }
        }

        recommendDoctorListResultDTO.setDoctorList(imRecommendDoctorListItemList);

        if (queryRecommendDoctorParam.getNeedOption()) {
            aggList.stream().forEach(e -> {
                if (Objects.equals(e.getSceneCode(), queryRecommendDoctorParam.getSceneCode())
                        && Objects.equals(e.getSortType(), queryRecommendDoctorParam.getSortType())) {
                    e.setDefault(true);
                }
            });
            recommendDoctorListResultDTO.setAggList(aggList);
        }
        //recommendDoctorListResultDTO.setDiseaseDomainList(new ArrayList<>());
        //产品想放开疾病标签
        recommendDoctorListResultDTO.setDiseaseDomainList(algorithmRecommendDTO.getDiseaseDomainList());
        recommendDoctorListResultDTO.setHasNext(algorithmRecommendDTO.getHasNext());


//        // 返回值
//        Map<String,Object> doctorDetailCoupon= new HashMap<>();
//        doctorDetailCoupon.put("thresholdAmount",30);
//        doctorDetailCoupon.put("discountAmount",1);
//        // 从缓存获取到期时间的秒数 判断这个用户是否已开启倒计时
//        doctorDetailCoupon.put("limitTimeSecond",83532);
//        doctorDetailCoupon.put("couponDesc","限时专享");
//        doctorDetailCoupon.put("couponJumpUrl","https://pro.m.jd.com/mall/active/44WiydeqiM98siMHYeZDs3eFvZci/index.html?showhead=no");
//        map.put("recommendDoctorCantUseCoupon", doctorDetailCoupon);
        // plusv2实验
        PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(queryRecommendDoctorParam.getPin());
        if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
            result.put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
        }
        if (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
            // 处理到手价
            dealFinalPrice(imRecommendDoctorListItemList, queryRecommendDoctorParam);
        }

        // 去重的plus券
        Set<String> plusCouponDuplicateSet = new HashSet<>();
        List<FinalPriceCouponDTO> unrepeatedFinalPriceCouponList = new ArrayList<>();

        // 执行优惠信息组件脚本
        Map<String, Object> param = new HashMap<>();
        param.put("pin", queryRecommendDoctorParam.getPin());
        List<CouponForSkuDTO> componentSkuList = new ArrayList<>();
        // 由于上一版代码中循环10次就会停止，所以这里重新写一个循环，全部循环结束，找全plus券
        for (DoctorListItemDTO doctorListItemDTO : imRecommendDoctorListItemList) {
            for (Services services : doctorListItemDTO.getServiceList()) {
                List<FinalPriceCouponDTO> canUseCouponList = services.getCanUseCouponList();
                if (CollectionUtil.isNotEmpty(canUseCouponList)) {
                    for (FinalPriceCouponDTO couponDTO : canUseCouponList) {
                        if (Objects.equals(31, couponDTO.getCouponType())) {
                            String plusCouponDuplicateStr = couponDTO.getQuota() + "_" + couponDTO.getDiscount();
                            if (!plusCouponDuplicateSet.contains(plusCouponDuplicateStr)) {
                                plusCouponDuplicateSet.add(plusCouponDuplicateStr);
                                unrepeatedFinalPriceCouponList.add(couponDTO);
                            }
                        }
                        if (plusCouponDuplicateSet.size() == 2) {
                            // 目前plus券最多有2张，够了就停止循环
                            break;
                        }
                    }
                }
                if (plusCouponDuplicateSet.size() == 2) {
                    // 目前plus券最多有2张，够了就停止循环
                    break;
                }
            }
            if (plusCouponDuplicateSet.size() == 2) {
                // 目前plus券最多有2张，够了就停止循环
                break;
            }
        }
        for (DoctorListItemDTO doctorListItemDTO : imRecommendDoctorListItemList) {
            CouponForSkuDTO couponForSkuDTO = new CouponForSkuDTO();
            couponForSkuDTO.setDoctorId(doctorListItemDTO.getDoctorId());
            List<Long> skus = new ArrayList<>();
            if(CollectionUtil.isEmpty(doctorListItemDTO.getServiceList())){
                continue;
            }
            for (Services services : doctorListItemDTO.getServiceList()){
                skus.add(services.getSkuId());
            }
            couponForSkuDTO.setPin(queryRecommendDoctorParam.getPin());
            couponForSkuDTO.setSkus(skus);
            componentSkuList.add(couponForSkuDTO);
            // 为什么这里限制10个?
            if (componentSkuList.size() >= 10) {
                break;
            }
        }
        param.put("unrepeatedFinalPriceCouponList", unrepeatedFinalPriceCouponList);
        param.put("componentSkuList", componentSkuList);
        logger.info("FrontFassRecommendDoctorScript->execute-FrontFassDoctorDetailCouponExtendScript-param={}", JsonUtil.toJSONString(param));
        // 调用优惠信息组件
        Object res = vegaService.executeScript("FrontFassDoctorDetailCouponExtendScript", param);
        logger.info("FrontFassRecommendDoctorScript->execute-FrontFassDoctorDetailCouponExtendScript-res={}", JsonUtil.toJSONString(res));
        Map map = JsonUtil.parseObject(JsonUtil.toJSONString(recommendDoctorListResultDTO), Map.class);
        logger.info("FrontFassRecommendDoctorScript->queryRecommendDoctorList,map:{}", JsonUtil.toJSONString(map));
        map.put("apiType","newApi");
        if (isPreferredForYou) {
            map.put("recommendDoctorTitle", "为您优选");
            map.put("recommendDoctorDescription", "为您优选"+(Objects.nonNull(queryRecommendDoctorParam.getSecondDepartmentName()) ? queryRecommendDoctorParam.getSecondDepartmentName()+"专家的48小时图文沟通" : "专家的48小时图文沟通"));
            map.put("recommendDoctorAreaTitle", "根据您的症状描述，为你优选更多专家医生");
        }
        if (Objects.nonNull(res)) {
            Map<String,Object> resMap = (Map<String, Object>) res;
            map.put("recommendDoctorCantUseCoupon", resMap);
        }
        result.putAll(map);
        logger.info("FrontFassRecommendDoctorScript->result={}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 处理到手价
     *
     * @param imRecommendDoctorListItemList
     * @param queryRecommendDoctorParam
     */
    private void dealFinalPrice(List<DoctorListItemDTO> imRecommendDoctorListItemList, QueryRecommendDoctorParam queryRecommendDoctorParam) {
        try {
            if (StringUtil.isBlank(queryRecommendDoctorParam.getPin())) {
                // 无pin无法计算到手价，直接return
                return;
            }
            // 调用到手价接口
            JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
            jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
            jdhFinalPriceParam.setChannel(queryRecommendDoctorParam.getChannel());
            jdhFinalPriceParam.setUserPin(queryRecommendDoctorParam.getPin());
            jdhFinalPriceParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
            jdhFinalPriceParam.setCalculateType("show");
            List<JdhFinalPriceSkuParam> skuParamList = new ArrayList<>();
            for (DoctorListItemDTO itemDTO : imRecommendDoctorListItemList) {
                for (Services services : itemDTO.getServiceList()) {
                    if (Objects.isNull(services.getSkuId())) {
                        continue;
                    }
                    JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                    skuParam.setSkuId(String.valueOf(services.getSkuId()));
                    Integer businessScene = getBusinessScene(services.getServiceTypeId(), services.getBusinessTypeId(), services.getSceneCode(), TenantTypeEnum.JD_JD.getCode(), null, services.getIsJdVolunteer());
                    skuParam.setBusinessScene(services.getBusinessScene());
                    if (Objects.isNull(services.getBusinessScene())) {
                        skuParam.setBusinessScene(businessScene);
                        services.setBusinessScene(businessScene);
                    } else if (!Objects.equals(services.getBusinessScene(), businessScene)){
                        logger.error("FrontFassRecommendDoctorScript->dealFinalPrice-businessScene不一致,businessScene={}, services:{}", businessScene, JsonUtil.toJSONString(services));
                        String msg = "问诊单场景和通过SkuAndBusinessSceneScript脚本获取到的问诊单场景不一致，请检查！,traceId=" + MDC.get(SystemConstant.NHP_TRACE_LOGID);
                        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_BUSINESS_SCENE_NOT_EQUAL_ERROR, msg);
                    }
                    skuParam.setPlatformDiscountChainName("predictBatch_00");
                    skuParamList.add(skuParam);
                }
            }
            if (CollectionUtils.isEmpty(skuParamList)) {
                logger.info("准备调用到手价接口，无sku，不再调用,FrontFassRecommendDoctorScript.dealFinalPrice.579");
                return;
            }
            jdhFinalPriceParam.setSkuParamList(skuParamList);
            logger.info("调用到手价接口,FrontFassRecommendDoctorScript.dealFinalPrice.545");
            // rpc查询到手价
            JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
            Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
            // 循环设定价格、优惠券
            for (DoctorListItemDTO itemDTO : imRecommendDoctorListItemList) {
                for (Services services : itemDTO.getServiceList()) {
                    JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(services.getSkuId()));
                    if (Objects.isNull(feeDetailDTO)) {
                        continue;
                    }
                    services.setCurrentPrice(feeDetailDTO.getFinalPrice().toPlainString());
                    services.setJdPrice(feeDetailDTO.getSkuPrice().toPlainString());
                    services.setOriginPrice(services.getJdPrice());
                    services.setPlatformDiscountChainName("predictBatch_00");
                    services.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
                    services.setFinalPriceFlag("jdhFinalPrice");
                }
            }
        } catch (Exception e) {
            logger.error("FrontFassRecommendDoctorScript->dealFinalPrice-error", e);
        }
    }

    public Map queryRecommendDoctorListOld(QueryRecommendDoctorParam queryRecommendDoctorParam,Map result){
        PreInquiryRecommendDoctorParam preInquiryRecommendDoctorParam = new PreInquiryRecommendDoctorParam();
        BeanUtil.copyProperties(queryRecommendDoctorParam,preInquiryRecommendDoctorParam);
        preInquiryRecommendDoctorParam.setSceneCode("prepareInquiryRecommendDoctor");
        preInquiryRecommendDoctorParam.setUseScene("preInquiryPage");
        preInquiryRecommendDoctorParam.setFirstDepartmentId(Integer.valueOf(queryRecommendDoctorParam.getFirstDepartmentId().toString()));
        if (Objects.nonNull(queryRecommendDoctorParam.getSecondDepartmentId())){
            preInquiryRecommendDoctorParam.setSecondDepartmentId(Integer.valueOf(queryRecommendDoctorParam.getSecondDepartmentId().toString()));
        }
        preInquiryRecommendDoctorParam.setDoctorNum(Objects.isNull(preInquiryRecommendDoctorParam.getDoctorNum()) ? 10 : preInquiryRecommendDoctorParam.getDoctorNum());
        preInquiryRecommendDoctorParam.setFilterFlag(Objects.isNull(preInquiryRecommendDoctorParam.getFilterFlag()) ? 0 : preInquiryRecommendDoctorParam.getFilterFlag());
        List<DoctorQuickRecommendDTO> recommendDoctor = recommendService.rapidDiagPreInquiryRecommendDoctor(preInquiryRecommendDoctorParam);
        result.put("apiType","oldApi");
        result.put("doctorList",JsonUtil.toJSONStringWithDateFormat(recommendDoctor));
        return result;
    }

    private ProxyRequestDTO buildRequestDTO(QueryRecommendDoctorParam param){
        ProxyRequestDTO proxyRequestDTO = new ProxyRequestDTO();
        proxyRequestDTO.setPvId(param.getPvId());
        proxyRequestDTO.setPageSize(param.getPageSize());
        proxyRequestDTO.setDeviceId(param.getDeviceId());
        proxyRequestDTO.setPin(param.getPin());
        if (CollectionUtil.isNotEmpty(param.getDiseaseSet())){
            Map<String, Object> filterMap = new HashMap();
            Set<Integer> integerSet = param.getDiseaseSet().stream().map(DiseaseDomain::getDiseaseDomainId).collect(Collectors.toSet());
            filterMap.put("diseaseDomainIds",integerSet);
            proxyRequestDTO.setFilterMap(filterMap);
        }
        Map<String, Object> extMap = new HashMap();
        extMap.put("templateCode", this.getTemplateCode(param));
        Boolean isPreferredForYou = Objects.nonNull(param.getRecommendDoctorType()) && Objects.equals(param.getRecommendDoctorType(), "preferredForYou");
        if (isPreferredForYou) {
            extMap.put("abVersionCode", "qrqj_1.8");
        }
        extMap.put("logId",param.getLogId());
        extMap.put("diseaseDesc",param.getDiseaseDesc());
        extMap.put("sortType",param.getSortType());
        try {
            PatientInfoParam patientInfoParam = new PatientInfoParam();
            patientInfoParam.setPatientId(param.getPatientId());
            patientInfoParam.setUserPin(param.getPin());
            patientInfoParam.setTenantId(FrontConstant.JD_TENANT_ID);
            PatientInfoDTO patientInfoDTO = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
            if (patientInfoDTO != null){
                AlgorithmPatientInfo newPatientInfoDTO = new AlgorithmPatientInfo();
                newPatientInfoDTO.setAge(AgeUtil.getAge(patientInfoDTO.getBirthday()));
                //主数据的是【1男，2女】 算法的是 0男 1女
                newPatientInfoDTO.setSex(patientInfoDTO.getSex() == 1 ? 0: 1);
                newPatientInfoDTO.setPatientId(patientInfoDTO.getPatientId());
                extMap.put("patientInfo",newPatientInfoDTO);
            }
        } catch (Exception e) {
            logger.error("RecommendDoctorScript->queryPatientInfo is error=", e);
        }
        if (param.getLon()!=null && param.getLon()!=null){
            Division division = areaService.getDivison(param.getLon(),param.getLat());
            if (division != null){
                AlgorithmAreaId areaId = new AlgorithmAreaId();
                areaId.setProvinceId(division.getProvinceId());
                areaId.setCityId(division.getCityId());
                areaId.setCountyId(division.getDistrictId());
                areaId.setTownId(division.getTownId());
                extMap.put("areaIds",areaId);
            }
            HashMap latlon = new HashMap();
            latlon.put("latitude",param.getLat());
            latlon.put("longitude",param.getLon());
            extMap.put("latlon",latlon);
        }

        AlgorithmTriageDepartInfo triageDepartInfo = new AlgorithmTriageDepartInfo();
        triageDepartInfo.setFirstDepartmentId(param.getFirstDepartmentId());
        triageDepartInfo.setSecondDepartmentId(param.getSecondDepartmentId());

        extMap.put("triageDepartInfo",triageDepartInfo);
        extMap.put("diseaseDomainAgg",param.getNeedOption()?1:0);

        proxyRequestDTO.setExtMap(extMap);
        return  proxyRequestDTO;
    }

    /**
     * 通过hu_entry获取推荐模板code
     * @param param 入参
     * @return templateCode
     */
    private Object getTemplateCode(QueryRecommendDoctorParam param) {
        try {
            if (StringUtil.isEmpty(param.getHyEntry())) {
                logger.info("RecommendDoctorScript->getTemplateCode->入参没有hyEntry走默认模版code！pin={} ", param.getPin());
                return "prediag_mainEntry";
            }
            Map<String, Object> mapping = duccUtil.getObjectConfig(DuccResource.YUN_YING_CONFIG,"pre_inquiry_recommend_doctor_hyentry_template_mapping", Map.class, Maps.newHashMap());
            if (MapUtils.isEmpty(mapping) || Objects.isNull(mapping.get("hyEntryTemplateMappingList"))) {
                logger.info("RecommendDoctorScript->getTemplateCode->ducc配置不存在或存在问题！pin={} ", param.getPin());
                return "prediag_mainEntry";
            }
            List<Map<String, String>> hyEntryTemplateMappingList = (List<Map<String, String>>) mapping.get("hyEntryTemplateMappingList");
            if (CollectionUtil.isEmpty(hyEntryTemplateMappingList)) {
                logger.info("RecommendDoctorScript->getTemplateCode->ducc配置内容为空！pin={} ", param.getPin());
                return "prediag_mainEntry";
            }
            for (Map<String, String> hyEntryTemplateMapping : hyEntryTemplateMappingList) {
                if (StringUtil.isEmpty(hyEntryTemplateMapping.get("hyEntry")) || StringUtil.isEmpty(hyEntryTemplateMapping.get("template"))) {
                    continue;
                }
                if (hyEntryTemplateMapping.get("hyEntry").equals(param.getHyEntry())) {
                    logger.info("RecommendDoctorScript->getTemplateCode->匹配成功！pin={} hyEntry={} template={}", param.getPin(), param.getHyEntry(), hyEntryTemplateMapping.get("template"));
                    return hyEntryTemplateMapping.get("template");
                }
            }
            logger.info("RecommendDoctorScript->getTemplateCode->没有匹配到对应的模版code！pin={} hyEntry={}", param.getPin(), param.getHyEntry());
        } catch (Exception e) {
            logger.error("RecommendDoctorScript->getTemplateCode->匹配逻辑出现异常！pin={} ", param.getPin(), e);
        }
        return "prediag_mainEntry";
    }
    public static boolean areAnyEligible(List<CheckPolicyEligibilityDetailResponse> checkPolicyEligibilityDetailResponses) {
        if (CollectionUtils.isEmpty(checkPolicyEligibilityDetailResponses)) {
            return false;
        }

        return checkPolicyEligibilityDetailResponses.stream()
                .anyMatch(response -> "timelyShield".equals(response.getPolicyTypeId()) && Objects.equals(response.isEligible(),Boolean.TRUE));
    }

    /**
     * plus v2.0实验
     * @param userPin
     * @return
     */
    private PageTouchstoneResult grayOfPlusV2(String userPin){
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName("plusv2");
        dto.setPin(userPin==null? GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        logger.info("FrontFassGetDoctorTeamList.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }

    private Integer getBusinessScene(Integer serviceType, Integer businessType, String sceneCode, String tenantId, String businessSource, Boolean isYiZhen) {
        Map<String, Object> param = new HashMap<>();
        param.put("serviceType", serviceType);
        param.put("businessType", businessType);
        param.put("sceneCode", sceneCode);
        param.put("tenantId", tenantId);
        param.put("businessSource", businessSource);
        param.put("isYiZhen", isYiZhen);
        Integer businessScene = (Integer) vegaService.executeScript("SkuAndBusinessSceneScript", param);
        return businessScene;
    }
}
