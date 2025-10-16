package com.jd.newnethp.diag.front.center.service.recommend.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.RecommendResultDto;
import com.jd.nethp.model.center.export.service.RecommendExport;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.param.JudgeSurveyPlanServiceSortParam;
import com.jd.newnethp.diag.front.center.export.recommend.dto.*;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorQuickRecommendExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DoctorQuickRecommend;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.DoctorQuickRecommendDoctorInfo;
import com.jd.newnethp.diag.front.center.service.patient.hospital.PrivateDoctorInfoService;
import com.jd.newnethp.diag.front.center.service.patient.im.recommendservice.CheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.PatientSurveyPlanService;
import com.jd.newnethp.diag.front.center.service.recommend.RecommendService;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryBySkuIdParam;
import com.jd.newnethp.trade.center.export.core.enums.DiagChannelEnum;
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 推荐业务实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class RecommendServiceImpl implements RecommendService {

    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;
    @Autowired
    private PrivateDoctorInfoService privateDoctorInfoService;
    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;
    @Autowired
    private FirstOrderRightsRpc firstOrderRightsRpc;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private CouponInfoService couponInfoService;
    @Autowired
    private Map<String, CheckRuleService> checkRuleServiceMap;
    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;
    @Autowired
    private CouponAmountAsyncService couponAmountAsyncService;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private DoctorQuickRecommendExportRpc doctorQuickRecommendExportRpc;
    @Autowired
    private IntentIdentificationExportRpc intentIdentificationExportRpc;
    @Autowired
    private DoctorListService doctorListService;
    @Autowired
    private PatientSurveyPlanService patientSurveyPlanService;
    @Autowired
    private BusinessSourceService businessSourceService;
    /**
     * 算法猜你想问推荐
     */
    @Resource(name = "guessAskRecommendExport")
    private RecommendExport recommendExport;

    @Override
    public ImRecommendDoctorServiceDTO imRecommendDoctorService(Map<String, Object> paramMap) {

        ImRecommendDoctorServiceDTO imRecommendDoctorService = new ImRecommendDoctorServiceDTO();

        log.info("RecommendServiceImpl->imRecommendDoctorService->paramMap:{}", JsonUtil.toJSONString(paramMap));
        // 分支流程，如果参数中含有report，走公域开检验单的流程
        if (paramMap.containsKey("diagReportType") && (Objects.equals("10001", paramMap.get("diagReportType")) || Objects.equals("10005", paramMap.get("diagReportType")))) {
            paramMap.put("imRecommendDoctorService", imRecommendDoctorService);
            vegaService.executeScript("FrontFassReportImRecommendDoctorServiceScript", paramMap);
            return imRecommendDoctorService;
        }

        // 个性化推荐服务
        if (Objects.nonNull(paramMap.get(RecommendConstants.RECOMMEND_IM_RECOMMEND_DOCTOR_SERVICE_USE_SCENE))) {
            paramMap.put("imRecommendDoctorService", imRecommendDoctorService);
            vegaService.executeScript(paramMap.get(RecommendConstants.RECOMMEND_IM_RECOMMEND_DOCTOR_SERVICE_USE_SCENE).toString(), paramMap);
            return imRecommendDoctorService;
        }

        String duccKey = RecommendConstants.RECOMMEND_IM_RECOMMEND_DOCTOR_SERVICE;
        if(Objects.nonNull(paramMap.get("pageId")) && StringUtil.isNotBlank(paramMap.get("pageId").toString())){
            duccKey = duccKey + "_" + paramMap.get("pageId");
        }
        // 获取推荐服务配置
        String duccConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, duccKey, "{}");
        Map<String, Object> config = JSONObject.parseObject(duccConfig, Map.class);
        if (MapUtils.isEmpty(config) || Objects.isNull(config.get(FrontConstant.SERVICE_LIST)) || Objects.isNull(config.get(FrontConstant.BUSINESS_TYPE_LIST))) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IM_RECOMMEND_DOCTOR_SERVICE_ERROR, String.format("IM推荐医生服务ducc异常，logid:%s， duccConfig:%s", MDC.get(SystemConstant.RX_LOGID), duccConfig));
            return imRecommendDoctorService;
        }

        // 屏蔽指定提单场景不推荐服务【卫材屏蔽】
        List<Integer> noRecommend = Objects.isNull(config.get(FrontConstant.NO_RECOMMEND_DOCTOR_BUSINESS_SCENE)) ? null : (List<Integer>) config.get(FrontConstant.NO_RECOMMEND_DOCTOR_BUSINESS_SCENE);
        if (CollectionUtil.isNotEmpty(noRecommend) && Objects.nonNull(paramMap.get("businessScene")) && noRecommend.contains((Integer) paramMap.get("businessScene"))) {
            return imRecommendDoctorService;
        }

        // 查询医生详情
        DoctorDetailDTO doctorDetail = this.queryDoctorDetail(paramMap, config, imRecommendDoctorService);
        if (Objects.isNull(doctorDetail) || Objects.isNull(doctorDetail.getServiceList())) {
            if (Objects.isNull(config.get(FrontConstant.SUPERADDITION_SERVICE)) || CollectionUtil.isEmpty((List<Map<String, Object>>) config.get(FrontConstant.SUPERADDITION_SERVICE))) {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IM_RECOMMEND_DOCTOR_SERVICE_ERROR, String.format("医生详情未查到服务且未配置固定展示服务，logid:%s", MDC.get(SystemConstant.RX_LOGID)));
                throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
            }
        }
        // 如果满足【未开通指定服务推荐特殊服务】逻辑则直接返回
        if (CollectionUtil.isNotEmpty(imRecommendDoctorService.getNotOpenServiceRecommendServices())) {
            return imRecommendDoctorService;
        }

        // 医生服务过滤规则
        this.filterDoctorService(paramMap, doctorDetail);
        log.info("RecommendServiceImpl->imRecommendDoctorService->serviceList1:{}", JsonUtil.toJSONString(doctorDetail.getServiceList()));
        // 异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
        this.asyncComputeSkuDiscountAmount(paramMap, doctorDetail);
        log.info("RecommendServiceImpl->imRecommendDoctorService->serviceList2:{}", JsonUtil.toJSONString(doctorDetail.getServiceList()));
        // 医生服务展示规则及配置化替换
        // 查询是否为诊后订单, 影响排序
        List<Map<String, Object>> afterOrder = afterPreDiagorderService.queryDiagAfterOrder(paramMap.get("pin").toString(), (Long) paramMap.get("doctorId"));
        boolean existDiagAfter = CollectionUtil.isNotEmpty(afterOrder);
        List<ImRecommendServiceDTO> servicesList = this.buildServiceList(config, doctorDetail, paramMap, existDiagAfter, imRecommendDoctorService);
        log.info("RecommendServiceImpl->imRecommendDoctorService->serviceList3:{}", JsonUtil.toJSONString(servicesList));
        // 服务截取
        Integer subServiceSize = Objects.isNull(config.get(FrontConstant.SUB_SERVICE_SIZE)) ? null : (Integer) config.get(FrontConstant.SUB_SERVICE_SIZE);
        if (Objects.nonNull(subServiceSize) && servicesList.size() > subServiceSize) {
            servicesList = servicesList.subList(0, subServiceSize);
        }
        log.info("RecommendServiceImpl->imRecommendDoctorService->serviceList4:{}", JsonUtil.toJSONString(servicesList));
        // 追加固定服务
        this.superadditionService(config, doctorDetail, servicesList);
        log.info("RecommendServiceImpl->imRecommendDoctorService->serviceList5:{}", JsonUtil.toJSONString(servicesList));
        imRecommendDoctorService.setImRecommendServices(servicesList);
        // 扩展能力
        this.buildExtendAbility(config, paramMap, imRecommendDoctorService);
        log.info("RecommendServiceImpl->imRecommendDoctorService->serviceList7:{}", JsonUtil.toJSONString(servicesList));
        return imRecommendDoctorService;
    }

    private void buildExtendAbility(Map<String, Object> config, Map<String, Object> paramMap, ImRecommendDoctorServiceDTO imRecommendDoctorService) {
        try {
            Map<String, Object> scriptParamMap = new HashMap<>();
            scriptParamMap.put("config", config);
            scriptParamMap.put("paramMap", paramMap);
            scriptParamMap.put("imRecommendDoctorService", imRecommendDoctorService);
            vegaService.executeScript("ImRecommendServiceExtendScript", scriptParamMap);
        } catch (Exception e) {
            log.error("RecommendServiceImpl->buildExtendAbility->error=", e);
        }
    }

    @Override
    public List<DoctorQuickRecommendDTO> rapidDiagPreInquiryRecommendDoctor(PreInquiryRecommendDoctorParam param) {
        log.info("rapidDiagPreInquiryRecommendDoctor->param={}", JsonUtil.toJSONString(param));
        if (!this.checkParam(param)) {
            return null;
        }
        // 后端控制推荐医生数量
        Integer doctorNum = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "recommend_doctor_number", param.getDoctorNum());
        param.setDoctorNum(doctorNum);
        Map paramJson = JsonUtil.parseObject(JsonUtil.toJSONString(param), Map.class);
        // 精神心理科室特殊处理
        this.psychologyProcess(param, paramJson);
        List<DoctorQuickRecommend> rpcResult = doctorQuickRecommendExportRpc.doctorQuickRecommend(param.getSceneCode(), paramJson);
        log.info("rapidDiagPreInquiryRecommendDoctor->rpcResult={}", JsonUtil.toJSONString(rpcResult));
        // [null, null, null, null] ai可能会返回这种结果
        rpcResult = Optional.ofNullable(rpcResult).orElse(Collections.emptyList()).stream().filter(Objects::nonNull).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(rpcResult)) {
            log.error("rapidDiagPreInquiryRecommendDoctor->推荐接口未推出医生!!!!");
            return null;
        }
        //增加测试医生,方便测试
        String testDocId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.DOCTOR_TEST_ID_LIST);
        if(StringUtil.isNotEmpty(testDocId)){
            List<DoctorQuickRecommendDoctorInfo> commonList = rpcResult.get(0).getResult();
            if(CollectionUtil.isNotEmpty(commonList)){
                DoctorQuickRecommendDoctorInfo firstDoc= commonList.get(0);
                commonList.addAll(0, Arrays.stream(testDocId.split(FrontConstant.SYMBAL_COMMA)).map(item->{
                    DoctorQuickRecommendDoctorInfo docDto=new DoctorQuickRecommendDoctorInfo();
                    docDto.setDoctorId(Long.valueOf(item));
                    docDto.setTraceId(firstDoc.getTraceId());
                    return docDto;
                }).collect(Collectors.toList()));
            }
        }

        List<DoctorQuickRecommendDTO> doctorQuickRecommendListResult = new ArrayList<>();
        //获取返回结果里的去重后的dockerId
        Set<Long> doctorIdSet = Sets.newHashSet();
        List<DoctorListItemDTO> doctorListItemList = Lists.newLinkedList();
        String traceId = null;
        for (DoctorQuickRecommend doctorQuickRecommend: rpcResult) {
            if (Objects.isNull(doctorQuickRecommend)) {
                continue;
            }
            List<DoctorQuickRecommendDoctorInfo> doctorQuickList = doctorQuickRecommend.getResult();
            if (CollectionUtils.isEmpty(doctorQuickList)) {
                continue;
            }
            Set<Long> longSet = doctorQuickList.stream().map(DoctorQuickRecommendDoctorInfo::getDoctorId).collect(Collectors.toSet());
            doctorIdSet.addAll(longSet);
            if (StringUtil.isNotBlank(doctorQuickRecommend.getTraceId()) && StringUtil.isBlank(traceId)) {
                traceId = doctorQuickRecommend.getTraceId();
            }
        }
        //调用批量查询医生接口
        List<DoctorInfoClientDTO> doctorInfoList = doctorSearchRpc.queryDoctorInfoByIdList(Lists.newArrayList(doctorIdSet), TenantTypeEnum.JD_JD.getCode());
        log.info("rapidDiagPreInquiryRecommendDoctor->doctorInfoList:{}", JsonUtil.toJSONString(doctorInfoList));
        if (CollectionUtil.isEmpty(doctorInfoList)) {
            log.error("rapidDiagPreInquiryRecommendDoctor->通过医生id未查询到医生信息!!!!");
            return null;
        }

        DoctorListSearchSupportDTO doctorListSearchSupport = new DoctorListSearchSupportDTO();
        doctorListSearchSupport.setPin(param.getPin());
        doctorListSearchSupport.putParamContextObject(DoctorCompConstants.PARAM_USER_LAT, param.getLat());
        doctorListSearchSupport.putParamContextObject(DoctorCompConstants.PARAM_USER_LNG, param.getLon());

        String duccKey = DoctorListConfigConstants.DOCTOR_LIST_PRE_DIAG_RECOMMEND_DOCTOR_LIST;
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, duccKey, "");
        if (StringUtil.isEmpty(stringConfig)) {
            log.error("rapidDiagPreInquiryRecommendDoctor->config is null!!!!");
            return null;
        }
        Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
        if (MapUtils.isEmpty(configMap) || Objects.isNull(configMap.get(DoctorListConfigConstants.FLOOR_SHOW))) {
            log.error("rapidDiagPreInquiryRecommendDoctor->config floorShow is null!!!!");
            return null;
        }
        List<String> doctorListComponentList = (List<String>) configMap.get(DoctorListConfigConstants.FLOOR_SHOW);
        doctorListSearchSupport.setDoctorListConfig(configMap);
        doctorListSearchSupport.setDoctorModuleList(doctorListComponentList);
        doctorInfoList.forEach(doctorInfo -> {
            DoctorListItemDTO doctorListItem = new DoctorListItemDTO();
            doctorListItem.setDoctorId(doctorInfo.getDocId());
            doctorListItem.setExtendInfo(new ConcurrentHashMap<>());
            if (CollectionUtil.isNotEmpty(doctorInfo.getDoctorServiceInfoList())) {
                List<Services> servicesList = new ArrayList<>();
                doctorInfo.getDoctorServiceInfoList().forEach(doctorServiceInfoClientDTO -> {
                    Services serviceInfo = new Services();
                    BeanUtil.copyProperties(doctorServiceInfoClientDTO, serviceInfo);
                    serviceInfo.setJdPrice(doctorServiceInfoClientDTO.getJdPrice().toString());
                    serviceInfo.setCurrentPrice(doctorServiceInfoClientDTO.getCurrentPrice().toString());
                    servicesList.add(serviceInfo);
                });
                doctorListItem.setServiceList(servicesList);
            }
            doctorListItemList.add(doctorListItem);
        });
        doctorListService.multithreadExecuteComponent(doctorListComponentList, doctorInfoList, doctorListSearchSupport, doctorListItemList);
        if (CollectionUtil.isEmpty(doctorListItemList)) {
            return null;
        }

        for (DoctorQuickRecommend doctorQuickRecommend: rpcResult) {
            if (Objects.isNull(doctorQuickRecommend)) {
                continue;
            }
            //单个标签返回对象
            DoctorQuickRecommendDTO doctorQuickRecommendResult = new DoctorQuickRecommendDTO();
            //单个标签推荐医生列表-不改变列表顺序
            List<DoctorListItemDTO> imRecommendDoctorListItemList = Lists.newLinkedList();
            doctorQuickRecommendResult.setCode(doctorQuickRecommend.getCode());
            doctorQuickRecommendResult.setTraceId(doctorQuickRecommend.getTraceId());
            doctorQuickRecommendResult.setName(doctorQuickRecommend.getName());
            doctorQuickRecommendResult.setAbRule(doctorQuickRecommend.getAbRule());
            List<DoctorQuickRecommendDoctorInfo> itemDoctorInfoList = doctorQuickRecommend.getResult();
            List<Long> itemDoctorIds = itemDoctorInfoList.stream().map(DoctorQuickRecommendDoctorInfo::getDoctorId).collect(Collectors.toList());

            Map<Long, DoctorListItemDTO> mapRecommendDoctor = new HashMap();
            for (DoctorListItemDTO doctorListItemDTO : doctorListItemList) {
                if (CollectionUtil.isEmpty(doctorListItemDTO.getServiceList())) {
                    log.info("rapidDiagPreInquiryRecommendDoctor->医生{}没有图文服务不做展示！", doctorListItemDTO.getDoctorId());
                    continue;
                }
                DoctorListItemDTO doctorListItem = new DoctorListItemDTO();
                BeanUtil.copyProperties(doctorListItemDTO, doctorListItem);
                doctorListItem.setTraceId(traceId);
                mapRecommendDoctor.put(doctorListItemDTO.getDoctorId(), doctorListItem);
            }
            for (Long doctorId : itemDoctorIds) {
                if (mapRecommendDoctor.containsKey(doctorId)) {
                    imRecommendDoctorListItemList.add(mapRecommendDoctor.get(doctorId));
                }
            }

            doctorQuickRecommendResult.setImRecommendDoctorListItemList(imRecommendDoctorListItemList);
            doctorQuickRecommendListResult.add(doctorQuickRecommendResult);
        }
        return doctorQuickRecommendListResult;
    }

    /**
     * 参数校验
     *
     * @param param 入参
     * @return 校验结果
     */
    private Boolean checkParam(PreInquiryRecommendDoctorParam param) {
        if (Objects.isNull(param.getUseScene())) {
            log.error("rapidDiagPreInquiryRecommendDoctor->checkParam->极速问诊预问诊推荐医生入参useScene为空!!!");
            return false;
        }
        if (Objects.isNull(param.getSceneCode())) {
            log.error("rapidDiagPreInquiryRecommendDoctor->checkParam->极速问诊预问诊推荐医生入参sceneCode为空!!!");
            return false;
        }
        if (Objects.isNull(param.getPin())) {
            log.error("rapidDiagPreInquiryRecommendDoctor->checkParam->极速问诊预问诊推荐医生入参pin为空!!!");
            return false;
        }
        if (Objects.isNull(param.getPatientId()) && QuickRecommendDoctorSceneCodeEnum.PRE_DIAG_QUICK_RECOMMEND_DOCTOR.getSceneCode().equals(param.getSceneCode())) {
            log.error("rapidDiagPreInquiryRecommendDoctor->checkParam->极速问诊预问诊推荐医生业务场景code为preDiagQuickRecommendDoctor入参patientId为空!!!");
            return false;
        }
        if (Objects.isNull(param.getFirstDepartmentId()) && Objects.isNull(param.getSecondDepartmentId())) {
            log.error("rapidDiagPreInquiryRecommendDoctor->checkParam->极速问诊预问诊推荐医生入参firstDepartmentId和secondDepartmentId均为空!!!");
            return false;
        }
        return true;
    }

    /**
     * 精神心理科特殊处理
     *
     * @param param 入参
     * @param paramJson 推荐接口参数
     */
    private void psychologyProcess(PreInquiryRecommendDoctorParam param, Map paramJson) {
        if (QuickRecommendDoctorSceneCodeEnum.PREPARE_INQUIRY_RECOMMEND_DOCTOR.getSceneCode().equals(param.getSceneCode())
                && QuickRecommendDoctorUseSceneEnum.PRE_INQUIRY_PAGE.getUseScene().equals(param.getUseScene())) {
            List<Long> deptIds = duccUtil.getListConfig(DuccResource.CORE_SYSTEM,DuccConstant.SPECIAL_PREINQUIRY_RECOMMEND_DOCTOR_DEPT_CONFIG, Long.class);
            Long deptId = null;
            if (Objects.nonNull(param.getSecondDepartmentId())) {
                deptId = Long.parseLong(param.getSecondDepartmentId().toString());
            }
            if(CollectionUtil.isEmpty(deptIds) || !deptIds.contains(deptId)){
                return;
            }
            Map<String, Object> aiParamMap = new HashMap<>();
            aiParamMap.put("sceneCode","psychology");
            aiParamMap.put("illnessDescription", param.getDiseaseDesc());
            Map<String,Object> resultMap = intentIdentificationExportRpc.intentIdentification(aiParamMap);
            if(Objects.isNull(resultMap)){
                log.error("推荐医生调用AI算法接口识别主诉异常");
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PSYCHOLOGY_INTENT_IDENTIFICATION_RPC_ERROR,
                        String.format("推荐医生调用AI算法接口识别主诉异常，logid=[%s],sceneCode=%s,illnessDescription=%s", MDC.get(SystemConstant.RX_LOGID), aiParamMap.get("sceneCode"), aiParamMap.get("illnessDescription")));
            } else if (Objects.equals("1", resultMap.get("result"))) {
                paramJson.put("useScene", "psychology");
            }
        }
    }

    /**
     * 查询医生详情
     *
     * @param paramMap 入参
     * @param config ducc配置
     * @param imRecommendDoctorService 推荐服务返回对象
     * @return 医生详情
     */
    private DoctorDetailDTO queryDoctorDetail(Map<String, Object> paramMap, Map<String, Object> config, ImRecommendDoctorServiceDTO imRecommendDoctorService) {
        DoctorDetailParam param = new DoctorDetailParam();
        param.setPin((String) paramMap.get("pin"));
        param.setDoctorId((Long) paramMap.get("doctorId"));
        param.setTenantId((String) paramMap.get("tenantId"));
        List<Integer> businessTypeList = (List<Integer>) config.get(FrontConstant.BUSINESS_TYPE_LIST);
        param.setBusinessTypeList(businessTypeList);

        // 查询医生信息-分为内部和私域医生查询
        DoctorDetailDTO doctorDetail;
        if (Objects.isNull(paramMap.get("venderId")) || "8888".equals(paramMap.get("venderId").toString())) {
            doctorDetail = doctorBaseInfoService.queryDoctorDetail(param, new JSONObject());
            // 查询未开通指定服务之后的推荐服务
            List<NotOpenServiceRecommendServiceDTO> serviceList = this.getServiceRecommendList(doctorDetail, param);
            if (CollectionUtil.isNotEmpty(serviceList)){
                imRecommendDoctorService.setNotOpenServiceRecommendServices(serviceList);
            }
        } else {
            doctorDetail = privateDoctorInfoService.getDoctorHospitalDoctorByVender((Long) paramMap.get("doctorId"), (Long) paramMap.get("venderId"));
        }
        return doctorDetail;
    }

    /**
     * 未开通指定服务推荐的服务-产品guokailin3
     * PRD：https://cf.jd.com/pages/viewpage.action?pageId=1045173722#id-%E5%AE%9A%E5%90%91%E9%97%AE%E8%AF%8A%E8%AE%A2%E5%8D%95%E6%8C%BD%E7%95%99-2%E3%80%81relay%E5%9C%B0%E5%9D%80
     *
     * @param doctorDetailDTO 医生详情信息
     * @param param 查询医生详情入参
     * @return 推荐服务信息
     */
    private List<NotOpenServiceRecommendServiceDTO> getServiceRecommendList(DoctorDetailDTO doctorDetailDTO, DoctorDetailParam param) {
        try {
            Boolean degrade = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "old_logic_degrade_switch", Boolean.TRUE);
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SERVICE_NOT_ACTIVATED_RECOMMENDED_POSITION_CONFIG, "");
            log.info("RecommendServiceImpl->getServiceRecommendList, stringConfig={}, degrade={}", JSON.toJSONString(stringConfig), degrade);
            if (StringUtils.isBlank(stringConfig) || degrade) {
                return null;
            }
            JSONObject configJsonObject = JSON.parseObject(stringConfig);
            List<Integer> serviceTypeList = JsonUtil.parseArray(configJsonObject.getString(BusinessConstants.NONEXISTENT_SERVICE), Integer.class);
            if (CollectionUtil.isEmpty(serviceTypeList)) {
                return null;
            }
            WhetherHaveOrderRightsDTO whetherHaveOrderRightsDTO = new WhetherHaveOrderRightsDTO();
            whetherHaveOrderRightsDTO.setUserPin(param.getPin());
            whetherHaveOrderRightsDTO.setDoctorPin(doctorDetailDTO.getDoctorPin());
            whetherHaveOrderRightsDTO.setDiagType(com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
            Boolean isAfterImage = firstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(whetherHaveOrderRightsDTO);
            if (!isAfterImage){
                return null;
            }
            DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
            doctorServiceQueryClientParam.setDocId(param.getDoctorId());
            doctorServiceQueryClientParam.setTenantId(param.getTenantId());
            List<DoctorOpenServiceClientDTO> doctorOpenServiceClientDTOS = doctorSearchRpc.queryDoctorServiceByDocId(doctorServiceQueryClientParam);
            if (CollectionUtil.isEmpty(doctorOpenServiceClientDTOS)){
                // 不存在定向服务则推对应的推荐位
                return JsonUtil.parseArray(configJsonObject.getString(BusinessConstants.SERVICE_RECOMMEND), NotOpenServiceRecommendServiceDTO.class);
            }
            // 8 OnSellStatus 上架 【bug fix-OnSellStatus有空的情况】
            List<Integer> collect = doctorOpenServiceClientDTOS.stream().filter(dto -> (Objects.nonNull(dto.getOnSellStatus()) && dto.getOnSellStatus().equals(8))).map(DoctorOpenServiceClientDTO::getServiceGroupType).collect(Collectors.toList());
            if (needPushReferralService(collect, serviceTypeList)) {
                return JsonUtil.parseArray(configJsonObject.getString(BusinessConstants.SERVICE_RECOMMEND), NotOpenServiceRecommendServiceDTO.class);
            }
        }catch (Throwable t){
            log.error("RecommendServiceImpl->getServiceRecommendList error=", t);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IM_RECOMMEND_DOCTOR_SERVICE_ERROR, String.format("IM推荐医生服务未开通指定服务推荐的服务异常，复诊接口存在问题，不影响业务自动降级到普通推荐，logid:%s", MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    /**
     * 是否需要推荐服务
     * @param doctorService 医生服务类型
     * @param configServiceTypeList 没有开通的服务列表
     * @return 判断结果
     */
    private static boolean needPushReferralService(List<Integer> doctorService, List<Integer> configServiceTypeList) {
        for (Integer serviceType : doctorService) {
            // 如果配置的所有服务该医生都没有，则需要推送推荐服务(只要该医生的服务有一个在配置里面，就不需要显示推荐的服务)
            if (configServiceTypeList.contains(serviceType)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 医生服务过滤规则
     *
     * @param paramMap 请求入参
     * @param doctorDetail 医生详情
     */
    private void filterDoctorService(Map<String, Object> paramMap, DoctorDetailDTO doctorDetail) {
        if (Objects.isNull(doctorDetail) || Objects.isNull(doctorDetail.getServiceList())) {
            return;
        }

        List<Services> serviceList = doctorDetail.getServiceList();
        log.info("RecommendServiceImpl->filterDoctorService->businessSource:{}", paramMap.get("businessSource"));
        // 如果是外部的，只出图文的电话服务
        if (Objects.nonNull(paramMap.get("businessSource"))) {
            String businessSource = (String) paramMap.get("businessSource");
            QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
            param.setBusinessSource(businessSource);
            Map<String, Object> mapping = businessSourceService.queryBusinessSourceMappingInfo(param);
            if (Objects.nonNull(mapping) && mapping.size() > 0) {
                Map<String, Object> doctorServiceList = (Map<String, Object>) mapping.get("doctorServiceList");
                if (MapUtils.isNotEmpty(doctorServiceList)) {
                    List<Services> collect = serviceList.stream().filter(item -> {
                        String key = new StringBuilder().append(item.getServiceTypeId()).append(FrontConstant.UNDER_LINE)
                                .append(item.getBusinessTypeId()).append(FrontConstant.UNDER_LINE).append(item.getSceneCode()).toString();

                        if (item.getOnSellStatus() == 8 && doctorServiceList.containsKey(key)) {
                            Map<String, Object> serviceConfigMap = (Map<String, Object>) doctorServiceList.get(key);
                            item.setSourceId((Integer) mapping.get("sourceId"));
                            // 设置值的时候不判断当前服务是定向电话，因为在配置ducc时，只有定向电话会配置这两个字段
                            if (Objects.equals(1, doctorDetail.getProfessionType())) {
                                item.setBusinessScene((Integer) serviceConfigMap.get("directPhoneDoctorBusinessScene"));
                            } else {
                                item.setBusinessScene((Integer) serviceConfigMap.get("directPhoneNonDoctorBusinessScene"));
                            }
                            // 设置值的时候不判断当前服务是定向图文，因为在配置ducc时，只有定向图文会配置这个字段
                            item.setInquiryGuideScene((Integer) serviceConfigMap.get("inquiryGuideScene"));
                            return true;
                        }
                        return false;
                    }).collect(Collectors.toList());
                    log.info("RecommendServiceImpl->filterDoctorService->collect:{}", JsonUtil.toJSONString(collect));
                    doctorDetail.setServiceList(collect);
                    return;
                }
            }

        }
        //获取旧私人医生、月度会员、次卡服务中的最低价格服务。
        Services oldPrivateDoctorService = serviceList.stream()
                .filter(item -> item.getServiceTypeId() == 1 && item.getBusinessTypeId() == 8)
                .min(Comparator.comparing(item -> new BigDecimal(item.getJdPrice())))
                .orElse(null);
        Services privateDoctorNew = serviceList.stream()
                .filter(item -> item.getServiceTypeId() == 1 && item.getBusinessTypeId() == 30 && item.getSceneCode().startsWith("privateDoctorNew"))
                .min(Comparator.comparing(item -> new BigDecimal(item.getJdPrice())))
                .orElse(null);
        Services privateDocTimesCard = serviceList.stream()
                .filter(item -> item.getServiceTypeId() == 1 && item.getBusinessTypeId() == 30 && item.getSceneCode().startsWith("privateDocTimesCard"))
                .min(Comparator.comparing(item -> new BigDecimal(item.getJdPrice())))
                .orElse(null);
        List<Services> privateDocAll = serviceList.stream()
                .filter(services -> (services.getServiceTypeId() == 1 && services.getBusinessTypeId() == 8)
                        || (services.getServiceTypeId() == 1 && services.getBusinessTypeId() == 30))
                .collect(Collectors.toList());
        //取私人医生最低价【新私人医生（次卡咨询>月度会员）>老私人医生】
        serviceList.removeAll(privateDocAll);
        if(privateDocTimesCard != null){
            serviceList.add(privateDocTimesCard);
        } else if (privateDoctorNew != null) {
            serviceList.add(privateDoctorNew);
        } else if (oldPrivateDoctorService != null) {
            serviceList.add(oldPrivateDoctorService);
        }
        // 专家团队订单只展示专家团队服务
        if (Objects.nonNull(paramMap.get("diagType")) && DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(Integer.valueOf(paramMap.get("diagType").toString()))) {
            List<Services> teamService = doctorDetail.getServiceList().stream().filter(service -> BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType().equals(service.getBusinessTypeId())).collect(Collectors.toList());
            log.info("RecommendServiceImpl->filterDoctorService->订单为专家团队订单只展示专家团队服务, teamService={}", JsonUtil.toJSONString(teamService));
            doctorDetail.setServiceList(teamService);
        }
        // 小程序不展示视频服务
        Boolean shield = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "imRecommendDoctorServiceShieldVideo", true);
        if (shield && Objects.nonNull(paramMap.get("channel")) && (DiagChannelEnum.SCX.getChannel().equals(Integer.valueOf(paramMap.get("channel").toString())) || DiagChannelEnum.HETHP_SCX.getChannel().equals(Integer.valueOf(paramMap.get("channel").toString())))) {
            List<Services> miniProgramFilterService = doctorDetail.getServiceList().stream().filter(service -> !ServiceTypeEnum.VIDEO.getId().equals(service.getServiceTypeId())).collect(Collectors.toList());
            log.info("RecommendServiceImpl->filterDoctorService->小程序不展示视频服务");
            doctorDetail.setServiceList(miniProgramFilterService);
        }
        log.info("RecommendServiceImpl->filterDoctorService->打印过滤后的服务={}", JsonUtil.toJSONString(doctorDetail.getServiceList()));
    }

    /**
     * 异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
     *
     * @param paramMap 入参
     * @param doctorDetail 医生详情
     */
    private void asyncComputeSkuDiscountAmount(Map<String, Object> paramMap, DoctorDetailDTO doctorDetail) {
        log.info("RecommendServiceImpl -> asyncComputeSkuDiscountAmount param pin={} serviceList={} channel={}", paramMap.get("pin"), JsonUtil.toJSONString(doctorDetail.getServiceList()), paramMap.get("channel"));
        if (CollectionUtil.isEmpty(doctorDetail.getServiceList())) {
            log.info("RecommendServiceImpl -> asyncComputeSkuDiscountAmount 服务列表为空");
            return;
        }
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        for (Services services : doctorDetail.getServiceList()) {
            List<String> notDiscountAmount = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.IMRECOMMEND_OCTOR_SERVICE_NOT_DISCOUNT_AMOUNT, String.class);
            String keySceneCode = services.getServiceTypeId() + "_" + services.getBusinessTypeId() + "_" + services.getMainSceneCode();
            String key = services.getServiceTypeId() + "_" + services.getBusinessTypeId();
            if(notDiscountAmount.contains(keySceneCode) || notDiscountAmount.contains(key)){
                continue;
            }
            //计算医生服务类型sku的所有使用优惠券  并选优惠最大的  计算券后最低价
            Future<Boolean> amountFuture = couponAmountAsyncService.queryCouponedAmount(services, paramMap.get("pin").toString(), (Integer) paramMap.get("channel"), MDC.get(SystemConstant.RX_LOGID), false);
            futuresAmount.add(amountFuture);
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.error("RecommendServiceImpl -> asyncComputeSkuDiscountAmount --> future.get", e);
            }
        }
    }

    /**
     * 构建推荐医生服务列表
     * 校验服务展示规则，配置化组装最终服务数据
     *
     * @param config 接口配置信息
     * @param doctorDetail 医生详情信息
     * @param paramMap 入参
     * @return
     */
    private List<ImRecommendServiceDTO> buildServiceList(Map<String, Object> config, DoctorDetailDTO doctorDetail, Map<String, Object> paramMap, boolean existDiagAfter, ImRecommendDoctorServiceDTO imRecommendDoctorService) {

        List<Services> notCommonZero = doctorDetail.getServiceList().stream().filter(item -> !item.getMainSceneCode().equals("commonZero") && item.getServiceTypeId() == 4 && item.getBusinessTypeId() == 23).collect(Collectors.toList());
        JudgeSurveyPlanServiceSortParam judgeSurveyPlanServiceSortParam = null;
        if(CollectionUtil.isNotEmpty(notCommonZero)){
            judgeSurveyPlanServiceSortParam = new JudgeSurveyPlanServiceSortParam();
            judgeSurveyPlanServiceSortParam.setDoctorId(Long.valueOf(paramMap.get("doctorId").toString()));
            judgeSurveyPlanServiceSortParam.setTenantId(paramMap.get("tenantId").toString());
            judgeSurveyPlanServiceSortParam.setUserPin(paramMap.get("pin").toString());
            judgeSurveyPlanServiceSortParam.setDoctorPin(doctorDetail.getDoctorPin());
            patientSurveyPlanService.judgeSurveyPlanServiceSort("imRecommend", judgeSurveyPlanServiceSortParam);
        }
        // 根据配置顺序排序
        List<Map.Entry<String, Map<String, Object>>> sortServiceList = this.sortService(paramMap, config, judgeSurveyPlanServiceSortParam, existDiagAfter, imRecommendDoctorService);

        // 抽取医生的服务信息
        Map<String, Services> serviceMap = this.buildMapServiceInfo(doctorDetail, config, paramMap, judgeSurveyPlanServiceSortParam);

        // 获取随访服务数量
        long suifangNum = doctorDetail.getServiceList().stream().filter(services -> (services.getServiceTypeId() == 4
                && services.getBusinessTypeId() == 23 && !"commonZero".equals(services.getMainSceneCode()))).count();

        List<ImRecommendServiceDTO> servicesList = new LinkedList<>();

        Map<String,Object> newPrivateDoctorDescMapping = (Map<String,Object>) config.get("newPrivateDoctorDescMapping");
        if(MapUtils.isEmpty(newPrivateDoctorDescMapping)){
            newPrivateDoctorDescMapping = Maps.newHashMap();
            newPrivateDoctorDescMapping.put("privateDoctorNew1","1个月起");
            newPrivateDoctorDescMapping.put("privateDoctorNew3","3个月起");
            newPrivateDoctorDescMapping.put("privateDoctorNew6","6个月起");
            newPrivateDoctorDescMapping.put("privateDoctorNew12","12个月起");
        }
        // 开始循环服务配置，组装返回数据
        for (Map.Entry<String, Map<String, Object>> configServiceInfo : sortServiceList) {
            try {
                Services servicesInfo = serviceMap.get(configServiceInfo.getKey());
                if (Objects.isNull(servicesInfo)) {
                    continue;
                }

                Map<String, Object> configMap = configServiceInfo.getValue();
                // 校验服务配置规则
                if (Objects.nonNull(configMap.get("checkRule"))) {
                    CheckRuleService checkRuleService = checkRuleServiceMap.get(configMap.get("checkRule").toString());
                    if (Objects.nonNull(checkRuleService)) {
                        Boolean checkRuleResult = checkRuleService.imServiceCheckRule(doctorDetail, configMap, paramMap.get("pin").toString());
                        if (!checkRuleResult) {
                            continue;
                        }
                    }
                } else if (Objects.nonNull(configMap.get("vegaCheckRule")) && duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "im_recommend_doctor_service_vega_degraded", false)) {
                    Map<String, Object> vageParamMap = new HashMap();
                    vageParamMap.put("doctorDetail", doctorDetail);
                    vageParamMap.put("configMap", configMap);
                    vageParamMap.put("pin", paramMap.get("pin").toString());
                    vageParamMap.put("paramMap", paramMap);
                    vageParamMap.put("config", config);
                    Object vageResult = vegaService.executeScript(configMap.get("vegaCheckRule").toString(), vageParamMap);
                    log.info("RecommendServiceImpl -> buildServiceList -> vageResult={}", JsonUtil.toJSONString(vageResult));
                    if (Objects.nonNull(vageResult)) {
                        Map<String, Boolean> vageScriptResult = (Map<String, Boolean>) vageResult;
                        if (Objects.nonNull(vageScriptResult.get("doctorServiceCheckResult")) && !vageScriptResult.get("doctorServiceCheckResult")) {
                            continue;
                        }
                    }
                }
                log.info("RecommendServiceImpl -> buildServiceList -> serviceKey={}, servicesInfo={}, configMap={}", configServiceInfo.getKey(), JsonUtil.toJSONString(servicesInfo), JsonUtil.toJSONString(configMap));

                // 开始构建返回对象数据
                ImRecommendServiceDTO imRecommendService = new ImRecommendServiceDTO();
                BeanUtil.copyProperties(servicesInfo, imRecommendService);

                // 服务跳转地址
                if (Objects.nonNull(configMap.get("skuLinkUrl")) && StringUtil.isNotBlank(configMap.get("skuLinkUrl").toString())) {
                    Map<String, Object> contextParam = new HashMap<>();
                    contextParam.put("doctorDetail", doctorDetail);
                    contextParam.put("servicesInfo", servicesInfo);
                    String skuLinkUrl = ParseParamterUtil.findParamAndReplace(JsonUtil.toJSONStringWithDateFormat(configMap.get("skuLinkUrl").toString()), JsonUtil.toJSONStringWithDateFormat(contextParam));
                    log.info("RecommendServiceImpl -> buildServiceList -> skuLinkUrl={}", skuLinkUrl);
                    imRecommendService.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
                }

                // 服务名称
                if (Objects.nonNull(configMap.get("mainTitle")) && StringUtil.isNotBlank(configMap.get("mainTitle").toString())) {
                    if (servicesInfo.getServiceTypeId() == 4 && servicesInfo.getBusinessTypeId() == 23) {
                        if(judgeSurveyPlanServiceSortParam != null && judgeSurveyPlanServiceSortParam.getSkuId() != null){
                            imRecommendService.setServiceTypeName(judgeSurveyPlanServiceSortParam.getTemplateName());
                            imRecommendService.setSurveyLength(judgeSurveyPlanServiceSortParam.getTaskDays());
                        } else {
                            //因为当疾病匹配上后，在点击康复指导卡片后需要默认勾中匹配到的随访模版，但是走兜底逻辑后需要走落地页的勾选逻辑，但是前端是根据接口返回的skuid来判断是否传skuid字段
                            imRecommendService.setSkuId(null);
                            SurveyTemplateDTO surveyTemplateDTO = null;
                            try {
                                TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
                                templateQueryBySkuIdParam.setSkuId(servicesInfo.getSkuId());
                                surveyTemplateDTO = surveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam);
                            } catch (Exception e) {
                                log.error("RecommendServiceImpl -> buildServiceList -> 通过skuId查询随访模板（任务持续天数）RPC接口异常", e);
                                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IM_RECOMMEND_DOCTOR_SERVICE_ERROR, String.format("推荐医生服务，通过skuId查询随访模板（任务持续天数）RPC接口异常，logid:%s", MDC.get(SystemConstant.RX_LOGID)));
                            }
                            if (surveyTemplateDTO == null) {
                                log.error("RecommendServiceImpl -> buildServiceList -> PatientSurveyPlanServiceImpl#buildResultForSurveyPlanPurchaseMain -> 模板随访信息获取失败");
                                imRecommendService.setServiceTypeName(configMap.get("mainTitle").toString());
                            } else {
                                // 随访服务大于1则使用配置的服务名称
                                if (suifangNum > 1) {
                                    imRecommendService.setServiceTypeName(configMap.get("mainTitle").toString());
                                } else {
                                    imRecommendService.setServiceTypeName(surveyTemplateDTO.getTemplateName());
                                    imRecommendService.setSurveyLength(surveyTemplateDTO.getTaskDays());
                                }
                            }
                        }
                    } else {
                        imRecommendService.setServiceTypeName(configMap.get("mainTitle").toString());
                        // 如果职业是非医且非医文案配置不为空
                        if(!Objects.equals(doctorDetail.getProfessionType(), ProfessionTypeEnum.PROFESSION_DOCTOR.getType()) &&
                                Objects.nonNull(configMap.get("mainTitleNonDoctor"))){
                            imRecommendService.setServiceTypeName(configMap.get("mainTitleNonDoctor").toString());
                        }
                    }
                } else {
                    imRecommendService.setServiceTypeName(servicesInfo.getServiceTypeName());
                }

                // 服务描述
                if (Objects.nonNull(configMap.get("secondaryTitle")) && StringUtil.isNotBlank(configMap.get("secondaryTitle").toString())) {
                    String secondaryTitle = configMap.get("secondaryTitle").toString();
                    if(StringUtil.isNotBlank(servicesInfo.getDiagTime()) && secondaryTitle.contains("diagTime")){
                        secondaryTitle = secondaryTitle.replace("diagTime", TimeUtil.minuteToHour(Integer.valueOf(servicesInfo.getDiagTime()) * 60));
                    }
                    imRecommendService.setSecondaryTitle(secondaryTitle);
                }
                if (servicesInfo.getBusinessTypeId() == 20) {
                    imRecommendService.setSecondaryTitle(Objects.nonNull(config.get("chronicDiseaseDesc")) ? config.get("chronicDiseaseDesc").toString() : "");
                }

                // 服务icon图片地址
                if (Objects.nonNull(configMap.get("skuIcon")) && StringUtil.isNotBlank(configMap.get("skuIcon").toString())) {
                    imRecommendService.setSkuIcon(configMap.get("skuIcon").toString());
                }

                // 服务标签
                if (Objects.nonNull(configMap.get("labelList"))) {
                    List<Map> labelList = JsonUtil.parseArray(configMap.get("labelList").toString(), Map.class);
                    if (CollectionUtil.isNotEmpty(labelList)) {
                        List<Map> removeList = Lists.newArrayListWithCapacity(labelList.size());
                        for (Map labelmap : labelList) {
                            if (Objects.nonNull(labelmap.get("labelCode")) && "freeClinic".equals(labelmap.get("labelCode").toString())) {
                                if (Objects.isNull(servicesInfo.getActivityType()) || servicesInfo.getActivityType() != 1
                                        || Objects.isNull(servicesInfo.getActivityRemainingNum()) || servicesInfo.getActivityRemainingNum() <= 0) {
                                    removeList.add(labelmap);
                                }
                            }
                        }
                        if (removeList.size() > 0) {
                            labelList.removeAll(removeList);
                        }
                        imRecommendService.setLabelList(labelList);
                    }
                }

                // 前端需要区分服务的code
                if (Objects.nonNull(configMap.get("frontServiceCode"))) {
                    imRecommendService.setFrontServiceCode(configMap.get("frontServiceCode").toString());
                }

                // 问诊时长
                if (Objects.nonNull(configMap.get("diagTime")) && StringUtil.isNotBlank(configMap.get("diagTime").toString())) {
                    imRecommendService.setDiagTime(configMap.get("diagTime").toString());
                } else if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_TIME_SWITCH, true)) {
                    String diagTime;
                    if((servicesInfo.getServiceTypeId() == 1 || servicesInfo.getServiceTypeId() == 2) && servicesInfo.getBusinessTypeId() == 0){
                        DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
                        clientParam.setSkuId(servicesInfo.getSkuId());
                        clientParam.setTenantId(paramMap.get("tenantId").toString());
                        clientParam.setDocId((Long) paramMap.get("doctorId"));
                        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);
                        if(Objects.isNull(doctorServiceInfoClientDTO)){
                            diagTime = "48小时";
                        }else {
                            Integer serviceLength;
                            if(servicesInfo.getServiceTypeId() == 1){
                                serviceLength = doctorServiceInfoClientDTO.getServiceLength();
                            }else {
                                serviceLength = doctorServiceInfoClientDTO.getTelephoneServiceLength();
                            }
                            if(Objects.isNull(serviceLength) || serviceLength < 300){
                                diagTime = "48小时";
                            } else {
                                diagTime = TimeUtil.minuteToHour(serviceLength);
                                log.info("RecommendServiceImpl -> buildServiceList -> reSetDiagTime -> hour={}", diagTime);
                            }
                        }
                        imRecommendService.setDiagTime(diagTime);
                    }
                    if(Objects.equals(servicesInfo.getServiceTypeId(),1) && Objects.equals(servicesInfo.getBusinessTypeId(),30)){
                        String privateDiagTime = newPrivateDoctorDescMapping.get(servicesInfo.getSceneCode()) != null ? String.valueOf(newPrivateDoctorDescMapping.get(servicesInfo.getSceneCode())) : null;
                        if(StringUtil.isNotBlank(privateDiagTime)){
                            imRecommendService.setDiagTime(privateDiagTime);
                        } else {
                            Integer duration = Objects.isNull(servicesInfo.getDiagTime()) ? 0 : Integer.valueOf(servicesInfo.getDiagTime());
                            Integer month = Objects.equals(0,duration) ? 0 : duration/(60*24*30);
                            imRecommendService.setDiagTime("/" +month +"个月起");
                        }
                    }
                }

                // 便捷复诊功能开关开关
                Boolean fastServiceFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH, true);
                if (fastServiceFlag) {
                    // 根据配置设置轮次信息
                    imRecommendService.setSessionRound((Integer) configMap.get("customSessionRound"));
                }

                servicesList.add(imRecommendService);
            } catch (Throwable e) {
                log.error("RecommendServiceImpl -> buildServiceList -> service process error", e);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_IM_RECOMMEND_DOCTOR_SERVICE_ERROR, String.format("IM推荐医生服务医生服务展示规则及配置化替换逻辑异常，logid:%s", MDC.get(SystemConstant.RX_LOGID)));
            }
        }
        log.info("RecommendServiceImpl->buildServiceList->配置化替换后的服务={}", JsonUtil.toJSONString(servicesList));
        return servicesList;
    }

    /**
     * 服务排序
     *
     * @param paramMap 入参
     * @param config ducc配置
     * @param judgeSurveyPlanServiceSortParam 判断随访服务排序参数
     * @param existDiagAfter 是否存在诊后单
     * @return 服务排序结果
     */
    private List<Map.Entry<String, Map<String, Object>>> sortService(Map<String, Object> paramMap, Map<String, Object> config,
                                                                     JudgeSurveyPlanServiceSortParam judgeSurveyPlanServiceSortParam,
                                                                     boolean existDiagAfter, ImRecommendDoctorServiceDTO imRecommendDoctorService) {
        Boolean imRecommendServiceSortDegradation = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "imRecommendServiceSortDegradation", false);
        if (!imRecommendServiceSortDegradation) {
            Map<String, Object> param = new HashMap<>();
            param.put("paramMap", paramMap);
            param.put("config", config);
            param.put("existDiagAfter", existDiagAfter);
            param.put("judgeSurveyPlanServiceSortParam", judgeSurveyPlanServiceSortParam);
            param.put("imRecommendDoctorService", imRecommendDoctorService);
            List<Map.Entry<String, Map<String, Object>>> sortServiceList = (List<Map.Entry<String, Map<String, Object>>>) vegaService.executeScript("ImRecommendServiceSortScript", param);
            log.info("RecommendServiceImpl->sortService->faas script result sortServiceList={}", JsonUtil.toJSONString(sortServiceList));
            return sortServiceList;
        } else {
            // 对配置服务排序
            Map<String, Map<String, Object>> serviceList = (Map<String, Map<String, Object>>) config.get(FrontConstant.SERVICE_LIST);
            List<Map.Entry<String, Map<String, Object>>> sortServiceList = new ArrayList<>(serviceList.entrySet());
            if (existDiagAfter) {
                log.info("RecommendServiceImpl->sortService->按诊后配置服务顺序排序");
                sortServiceList.sort(Comparator.comparing(o -> Long.valueOf(o.getValue().get("diagAftersort").toString())));
            } else {
                log.info("RecommendServiceImpl->sortService->按正常配置服务顺序排序");
                sortServiceList.sort(Comparator.comparing(o -> Long.valueOf(o.getValue().get("sort").toString())));
                if(judgeSurveyPlanServiceSortParam != null && judgeSurveyPlanServiceSortParam.getSkuId() != null){
                    sortServiceList.sort(Comparator.comparing(o -> o.getValue().get("surveySort") != null ? Long.valueOf(o.getValue().get("surveySort").toString()) : Long.valueOf(o.getValue().get("sort").toString())));
                }
            }
            log.info("RecommendServiceImpl->sortService->sortServiceList={}", JsonUtil.toJSONString(sortServiceList));
            return sortServiceList;
        }
    }

    /**
     * 抽取医生服务信息
     *
     * @param doctorDetail 医生信息
     * @param config ducc配置信息
     * @param paramMap 接口入参信息
     * @return 医生服务数据 Map<医生服务拼接key, 医生服务信息>
     */
    private Map<String, Services> buildMapServiceInfo(DoctorDetailDTO doctorDetail, Map<String, Object> config, Map<String, Object> paramMap, JudgeSurveyPlanServiceSortParam judgeSurveyPlanServiceSortParam) {
        List<Services> serviceList = doctorDetail.getServiceList();
        Map<String, Services> serviceMap = Maps.newHashMapWithExpectedSize(serviceList.size());
        for (Services services : serviceList) {
            List<String> serviceKeyList = (List<String>) config.get(FrontConstant.NO_SCENE_CODE_SERVICE);
            String serviceKey = services.getServiceTypeId() + "_" +services.getBusinessTypeId();
            if (CollectionUtil.isNotEmpty(serviceKeyList) && !serviceKeyList.contains(serviceKey)) {
                serviceKey = services.getServiceTypeId() + "_" +services.getBusinessTypeId()+ "_" +services.getMainSceneCode();
            }
            // 随访服务（2022/8/10 随访2.0需求中，此处需要屏蔽调0元随访服务）：1. 计数 2. 获取最低价服务（券后）
            if (services.getServiceTypeId() == 4 && services.getBusinessTypeId() == 23) {
                if ("commonZero".equals(services.getMainSceneCode())) {
                    continue;
                }
                if(judgeSurveyPlanServiceSortParam != null && judgeSurveyPlanServiceSortParam.getSkuId() != null){
                    if(!judgeSurveyPlanServiceSortParam.getSkuId().equals(services.getSkuId())){
                        //如果judgeSurveyPlanServiceSortParam不是空，表明在走新流程，所以需要continue 不能走到下面else内
                        continue;
                    }
                    serviceMap.put(serviceKey, services);
                } else {
                    try {
                        // 前面已经算过券后价格了，这块有点多余
                        Boolean logicSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "recommend_service_coupon_logic_switch", true);
                        // 获取随访服务券后价
                        if (logicSwitch && Objects.nonNull(services.getSkuId())) {
                            CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
                            couponRequestDTO.setUserPin((String) paramMap.get("pin"));
                            couponRequestDTO.setSkuId(services.getSkuId());
                            couponRequestDTO.setChannel((Integer) paramMap.get("channel"));
                            CouponResultVO couponResultVO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
                            BigDecimal orderSum = Objects.isNull(couponResultVO) ? null : couponResultVO.getOrderSum();
                            log.info("RecommendServiceImpl -> buildMapServiceInfo -> orderSum={}, currentPrice={}", orderSum, services.getCurrentPrice());
                            if (orderSum != null && BigDecimal.ZERO.compareTo(orderSum) != 0) {
                                services.setCurrentPrice(orderSum.stripTrailingZeros().toPlainString());
                                services.setJdPrice(couponResultVO.getOrderDueSum().stripTrailingZeros().toPlainString());
                            }
                        }

                        // 如果map中已有随访服务，比较价格，当次价格低则覆盖
                        if (Objects.nonNull(serviceMap.get(serviceKey))) {
                            Services oldService = serviceMap.get(serviceKey);
                            String oldPrice = oldService.getCurrentPrice();
                            BigDecimal oldBigDecimal = new BigDecimal(oldPrice);
                            String newPrice = services.getCurrentPrice();
                            BigDecimal newBigDecimal = new BigDecimal(newPrice);
                            if (newBigDecimal.compareTo(oldBigDecimal) < 0) {
                                serviceMap.put(serviceKey, services);
                            }
                        } else {
                            serviceMap.put(serviceKey, services);
                        }
                    } catch (Exception e) {
                        log.error("RecommendServiceImpl->buildServiceInfo -> foreach has error, services={}", JsonUtil.toJSONString(services));
                        serviceMap.put(serviceKey, services);
                    }
                }
            } else {
                serviceMap.put(serviceKey, services);
            }
        }
        log.info("RecommendServiceImpl->buildMapServiceInfo->抽取医生详情信息里的服务信息={}", JsonUtil.toJSONString(serviceMap));
        return serviceMap;
    }

    /**
     * 追加固定服务信息
     *
     * @param config 配置信息
     * @param doctorDetail 医生详情
     */
    private void superadditionService(Map<String, Object> config, DoctorDetailDTO doctorDetail, List<ImRecommendServiceDTO> servicesList) {
        if (Objects.nonNull(config.get(FrontConstant.SUPERADDITION_SERVICE))) {
            List<Map<String, Object>> superadditionServiceConfig = (List<Map<String, Object>>) config.get(FrontConstant.SUPERADDITION_SERVICE);
            Map<String, Object> contextParam = new HashMap<>();
            contextParam.put("doctorDetail", doctorDetail);
            superadditionServiceConfig.forEach(serviceConfig -> {
                if (Objects.nonNull(serviceConfig.get("show")) && (Integer) serviceConfig.get("show") == 1) {
                    ImRecommendServiceDTO services = new ImRecommendServiceDTO();
                    services.setServiceTypeName(Objects.isNull(serviceConfig.get("mainTitle")) ? "" : (String) serviceConfig.get("mainTitle"));
                    services.setSecondaryTitle(Objects.isNull(serviceConfig.get("secondaryTitle")) ? "" : (String) serviceConfig.get("secondaryTitle"));
                    services.setSkuIcon(Objects.isNull(serviceConfig.get("skuIcon")) ? "" : (String) serviceConfig.get("skuIcon"));
                    if (Objects.nonNull(serviceConfig.get("skuLinkUrl"))) {
                        String skuLinkUrl = ParseParamterUtil.findParamAndReplace(JsonUtil.toJSONStringWithDateFormat(serviceConfig.get("skuLinkUrl").toString()), JsonUtil.toJSONStringWithDateFormat(contextParam));
                        services.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
                    }
                    if (Objects.nonNull(serviceConfig.get("labelList"))) {
                        List<Map> labelList = JsonUtil.parseArray(serviceConfig.get("labelList").toString(), Map.class);
                        services.setLabelList(labelList);
                    }
                    // 前端需要区分服务的code
                    if (Objects.nonNull(serviceConfig.get("frontServiceCode"))) {
                        services.setFrontServiceCode(serviceConfig.get("frontServiceCode").toString());
                    }
                    if(Objects.nonNull(serviceConfig.get("delimiter"))){
                        services.setDelimiter(String.valueOf(serviceConfig.get("delimiter")));
                    }
                    servicesList.add(services);
                }
            });
        }
        log.info("RecommendServiceImpl->superadditionService->最终返回服务信息={}", JsonUtil.toJSONString(servicesList));
    }


    @Override
    public List<Map<String, Object>> guessAskRecommend(String scene, Map param) {
        log.info("RecommendServiceImpl->guessAskRecommend->scene={},param={}",scene, JsonUtil.toJSONString(param));
        try {
            JsfResult<RecommendResultDto> recommend = recommendExport.recommend(scene,param);
            log.info("RecommendServiceImpl->guessAskRecommend->result,recommend={}", JsonUtil.toJSONString(recommend));
            if (recommend.isSuccess() && Objects.nonNull(recommend.getData())){
                List<Map<String, Object>> recommends = recommend.getData().getRecommends();
                return recommends;
            }
        } catch (Throwable e) {
            log.error("RecommendServiceImpl->guessAskRecommend,error", e);
        }
        return null;
    }
}
