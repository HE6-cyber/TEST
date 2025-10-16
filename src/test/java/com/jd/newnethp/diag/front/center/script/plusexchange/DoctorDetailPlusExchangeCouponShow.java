package com.jd.newnethp.diag.front.center.script.plusexchange;

import com.google.common.collect.Lists;
import com.jd.coupon.soa.business.client.result.component.ComponentMatchCouponResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.param.ActivityBatchQueryParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.common.exchange.rpc.DeductionInfoExportServiceRpc;
import com.jd.newnethp.diag.common.exchange.service.beneficial.BeneficialJdPlus;
import com.jd.newnethp.diag.common.exchange.service.coupon.CouponService;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 医生主页plus兑换券入口展示校验
 *
 * 满足以下规则后展示入口：
 * 1、医生主页服务sku在plus权益兑换券的规则内
 * 2、定向服务价格必须大于60元
 * 3、服务是上架状态
 * 4、定向服务没有参与过义诊
 * 5、满足兑换优惠券的使用门槛值
 *
 */
public class DoctorDetailPlusExchangeCouponShow extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private CouponService couponService;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private BeneficialJdPlus beneficialJdPlus;
    @Autowired
    private ThreadPoolExecutor asyncThreadPoolTaskExecutor;
    @Autowired
    private DeductionInfoExportServiceRpc deductionInfoExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorDetailPlusExchangeCouponShow->binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("showPlusExchangeCoupon", false);

        try {
            // 判断入参skuId集合、医生id、pin非空
            if (Objects.isNull(binding.getVariable("skuIds")) || Objects.isNull(binding.getVariable("pin"))
                    || Objects.isNull(binding.getVariable("doctorId")) || Objects.equals("", binding.getVariable("doctorId").toString())) {
                logger.error("DoctorDetailPlusExchangeCouponShow->skuIds或者pin或者doctorId为空了！！！");
                return result;
            }
            String tenantId = Objects.isNull(binding.getVariable("tenantId")) ? TenantTypeEnum.JD_JD.getCode() : binding.getVariable("tenantId").toString();

            Integer plusRemain = beneficialJdPlus.getJdPlusBeneficialSurplusCount(binding.getVariable("pin").toString());
            if (null == plusRemain || plusRemain <= 0) {
                return result;
            }

            // 通过医生id查询医生详情，过滤医生服务
            CompletableFuture<List<DoctorServiceInfoClientDTO>> doctorServiceInfoFutrue = CompletableFuture.supplyAsync(() -> this.queryDoctorServiceList((Long) binding.getVariable("doctorId"), (List<Long>) binding.getVariable("skuIds"), tenantId), asyncThreadPoolTaskExecutor);
            // 通过医生id查询义诊活动信息
            CompletableFuture<Map<String, ActivitySkuDTO>> doctorActivityInfoFutrue = CompletableFuture.supplyAsync(() -> activityService.getDoctorActivityInfo(Lists.newArrayList((Long) binding.getVariable("doctorId"))), asyncThreadPoolTaskExecutor);
            CompletableFuture.allOf(doctorServiceInfoFutrue, doctorActivityInfoFutrue);

            Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "DoctorDetailPlusExchangeCouponShow_timeout",1000);
            List<DoctorServiceInfoClientDTO> doctorServiceInfoClients = doctorServiceInfoFutrue.get(timeout, TimeUnit.MILLISECONDS);
            if (CollectionUtil.isEmpty(doctorServiceInfoClients)) {
                logger.info("DoctorDetailPlusExchangeCouponShow->没有满足过滤条件的服务！！！");
                return result;
            }

            // 获取plus权益兑换定向服务配置
            Map<String, Integer> directedInquiryMapping = this.getDirectedInquiryMapping();
            if (Objects.isNull(directedInquiryMapping)) {
                return result;
            }

            // 筛选符合配置服务组id的服务集合
            List<DoctorServiceInfoClientDTO> filterServiceGroupIdServiceList = new ArrayList<>();
            doctorServiceInfoClients.forEach(doctorServiceInfo -> {
                if (directedInquiryMapping.containsKey(doctorServiceInfo.getServiceGroupId().toString())) {
                    filterServiceGroupIdServiceList.add(doctorServiceInfo);
                }
            });
            if (CollectionUtil.isEmpty(filterServiceGroupIdServiceList)) {
                logger.info("DoctorDetailPlusExchangeCouponShow->未查询到医生详情里的服务存在有配置的服务组id！！！");
                return result;
            }

            // 判断没有参与义诊的服务集合
            Map<String, ActivitySkuDTO> doctorActivityInfo = doctorActivityInfoFutrue.get(timeout, TimeUnit.MILLISECONDS);
            List<DoctorServiceInfoClientDTO> filterActivityServiceList = new ArrayList<>();
            filterServiceGroupIdServiceList.forEach(filterServiceGroupIdService -> {
                String skuActivityKey = binding.getVariable("doctorId").toString()+"-"+filterServiceGroupIdService.getSkuId();
                if (!doctorActivityInfo.containsKey(skuActivityKey)) {
                    filterActivityServiceList.add(filterServiceGroupIdService);
                }
            });
            if (CollectionUtil.isEmpty(filterActivityServiceList)) {
                logger.info("DoctorDetailPlusExchangeCouponShow->判断参加义诊活动后数据为空！！！");
                return result;
            }

            // 存储活动类型和sku价格信息
            Map<String, BigDecimal> activityAndSkuPrice = new HashMap<>();
            // 存储活动类型和sku信息
            Map<String, Long> activityAndSku = new HashMap<>();
            // 存储活动类型和batchId信息
            Map<String, String> activityAndBatchId = new HashMap<>();
            // 批量查询活动信息
            ActivityBatchQueryParam activityBatchQueryParam = new ActivityBatchQueryParam();
            List<ActivityQueryParam> paramList = new ArrayList<>();
            filterActivityServiceList.forEach(filterActivityService -> {
                if (Objects.nonNull(directedInquiryMapping.get(filterActivityService.getServiceGroupId().toString()))) {
                    activityAndSkuPrice.put(directedInquiryMapping.get(filterActivityService.getServiceGroupId().toString()).toString(), filterActivityService.getJdPrice());
                    activityAndSku.put(directedInquiryMapping.get(filterActivityService.getServiceGroupId().toString()).toString(), filterActivityService.getSkuId());
                    ActivityQueryParam activityQueryParam = new ActivityQueryParam();
                    activityQueryParam.setActivityType(directedInquiryMapping.get(filterActivityService.getServiceGroupId().toString()));
                    activityQueryParam.setTenement(tenantId);
                    paramList.add(activityQueryParam);
                }
            });
            activityBatchQueryParam.setParamList(paramList);
            List<ActivityInfoDTO> activityInfoDTOList = deductionInfoExportServiceRpc.getActivityByTypes(activityBatchQueryParam);
            if (CollectionUtil.isEmpty(activityInfoDTOList)) {
                logger.error("DoctorDetailPlusExchangeCouponShow->没有查到活动信息！！！");
                return result;
            }

            // 判断是否满足券门槛
            boolean meetQuote = this.judgeCouponMeetQuote(activityInfoDTOList, activityAndSkuPrice, activityAndSku, activityAndBatchId);
            if (!meetQuote) {
                logger.info("DoctorDetailPlusExchangeCouponShow->不满足优惠券门槛校验！！！");
                return result;
            }

            // 判断sku是否绑定了plus权益兑换券
            boolean couponBindSku = this.judgeSkuBindCoupon(activityAndSku, activityAndBatchId, binding.getVariable("pin").toString(), timeout);
            if (!couponBindSku) {
                logger.info("DoctorDetailPlusExchangeCouponShow->不满足sku是否绑定了plus权益兑换券校验！！！");
                return result;
            }

            result.put("showPlusExchangeCoupon", true);
            result.put("plusExchangeLabel", "https://img13.360buyimg.com/imagetools/jfs/t1/102107/36/35094/4043/64759c04F99d74b9c/91b45adc7b52ecb5.png");
            result.put("plusExchangeLabelText", "部分电话服务满60抵10");
            logger.info("DoctorDetailPlusExchangeCouponShow->result={}", JsonUtil.toJSONString(result));
        }catch (Exception e) {
            logger.error("DoctorDetailPlusExchangeCouponShow 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassDoctorDetailPlusExchangeCouponShow_ERROR, String.format("查询医生主页plus权益兑换券漏出方法异常, pin=%s, doctorId=%s, logId=%s", binding.getVariable("pin"), binding.getVariable("doctorId"), MDC.get(SystemConstant.RX_LOGID)));
        }

        return result;
    }

    /**
     * 通过医生id和租户id查询医生服务集合
     *
     * @param doctorId 医生id
     * @param tenantId 租户id
     * @return 服务集合
     */
    private List<DoctorServiceInfoClientDTO> queryDoctorServiceList(Long doctorId, List<Long> doctorPageHomeskuIds, String tenantId) {
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(doctorId);
        doctorDetailClientParam.setStatus(-1);
        List<Integer> businessTypeList = new ArrayList<>();
        businessTypeList.add(BusinessTypeEnum.COMMON.getType());
        businessTypeList.add(BusinessTypeEnum.FAMILY_SERVICE_PACK.getType());
        businessTypeList.add(BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType());
        businessTypeList.add(BusinessTypeEnum.PLUS_SIGN_DIAG.getType());
        businessTypeList.add(BusinessTypeEnum.SLOW_DISEASE_SERVICE.getType());
        businessTypeList.add(BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType());
        doctorDetailClientParam.setBusinessTypeList(businessTypeList);
        doctorDetailClientParam.setTenantId(tenantId);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (Objects.isNull(doctorInfoDetailClientDTO) || CollectionUtil.isEmpty(doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO())) {
            logger.error("DoctorDetailPlusExchangeCouponShow->未查询到医生详情或服务信息！！！");
            return null;
        }
        // 过滤掉不是医生主页服务+服务组id为空+服务下架+金额小于60的服务，主数据反馈定向服务服务组id不为空
        List<DoctorServiceInfoClientDTO> doctorServiceInfoClients = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO().stream()
                .filter(serviceInfo -> (Objects.equals(serviceInfo.getOnSellStatus(), 8)
                        && Objects.nonNull(serviceInfo.getServiceGroupId()))).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(doctorServiceInfoClients)) {
            logger.error("DoctorDetailPlusExchangeCouponShow->不存在上架sku或者主数据没有返回服务组id");
            return null;
        }

        Integer thresholdPrice = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "plus_exchange_threshold", 60);
        doctorServiceInfoClients = doctorServiceInfoClients.stream()
                .filter(serviceInfo -> serviceInfo.getJdPrice().compareTo(BigDecimal.valueOf(thresholdPrice)) >= 0).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(doctorServiceInfoClients)) {
            logger.warn("DoctorDetailPlusExchangeCouponShow->不存在大于或者等于60元的服务");
            return null;
        }
        logger.info("DoctorDetailPlusExchangeCouponShow->doctorPageHomeskuIds={}", JsonUtil.toJSONString(doctorPageHomeskuIds));
        List<String> skuIds = doctorPageHomeskuIds.stream().map(Object::toString).collect(Collectors.toList());
        doctorServiceInfoClients = doctorServiceInfoClients.stream()
                .filter(serviceInfo -> skuIds.contains(serviceInfo.getSkuId().toString())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(doctorServiceInfoClients)) {
            logger.error("DoctorDetailPlusExchangeCouponShow->不存在医生主页的skuId");
            return null;
        }
        return doctorServiceInfoClients;
    }

    /**
     * 获取plus权益兑换定向服务配置
     *
     * @return 服务组ID，活动类型
     */
    private Map<String, Integer> getDirectedInquiryMapping() {
        // 判断医生主页服务sku是否在在plus权益兑换券的规则内
        String skuActivityMapping = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SKU_ACTIVITY_MAPPING, "");
        if (StringUtils.isBlank(skuActivityMapping)) {
            logger.error("DoctorDetailPlusExchangeCouponShow->plus兑换券未配置sku！！！");
            return null;
        }
        Map<String, Object> mappingMap = JsonUtil.parseObject(skuActivityMapping, Map.class);
        if (Objects.isNull(mappingMap.get("directedInquiryMapping"))) {
            logger.info("DoctorDetailPlusExchangeCouponShow->plus兑换券未配置定向服务匹配关系！！！");
            return null;
        }
        Map<String, Integer> directedInquiryMapping = JsonUtil.parseObject(mappingMap.get("directedInquiryMapping").toString(), Map.class);
        logger.info("DoctorDetailPlusExchangeCouponShow->directedInquiryMapping={}", JsonUtil.toJSONString(directedInquiryMapping));
        return directedInquiryMapping;
    }

    /**
     * 判断是否有符合券门槛值的服务
     *
     * @param activityInfoDTOList 活动信息集合
     * @param activityAndSkuPrice 活动类型和sku价格信息
     * @param activityAndSku 活动类型和sku信息
     * @return判断结果 true存在符合的数据 false 没有
     */
    private boolean judgeCouponMeetQuote( List<ActivityInfoDTO> activityInfoDTOList, Map<String, BigDecimal> activityAndSkuPrice,
                                          Map<String, Long> activityAndSku, Map<String, String> activityAndBatchId) {
        boolean meetQuote = false;
        for (ActivityInfoDTO activityInfoDTO : activityInfoDTOList) {
            if (CollectionUtil.isNotEmpty(activityInfoDTO.getCouponTemplates()) && Objects.nonNull(activityInfoDTO.getCouponTemplates().get(0).getQuota())
                    && Objects.nonNull(activityAndSkuPrice.get(activityInfoDTO.getActivityType().toString()))) {
                // 活动类型
                String activityType = activityInfoDTO.getActivityType().toString();
                activityAndBatchId.put(activityType, activityInfoDTO.getCouponTemplates().get(0).getBatchId().toString());
                // 门槛值
                BigDecimal quota = BigDecimal.valueOf(activityInfoDTO.getCouponTemplates().get(0).getQuota());
                // sku金额
                BigDecimal skuPrice = activityAndSkuPrice.get(activityType);
                if (skuPrice.compareTo(quota) >= 0) {
                    logger.info("DoctorDetailPlusExchangeCouponShow->sku=【{}】价格=【{}】满足活动类型=【{}】的门槛值=【{}】！！！", activityAndSku.get(activityType), skuPrice, activityType, quota);
                    meetQuote = true;
                    break;
                }
            }
        }
        return meetQuote;
    }

    /**
     * 判断sku是否绑定券
     *
     * @param activityAndSku 活动类型和sku匹配关系
     * @param activityAndBatchId 活动类型和券批次id匹配关系
     * @param userPin 用户pin
     * @param timeout 超时时间
     * @return 判断结果
     */
    private boolean judgeSkuBindCoupon(Map<String, Long> activityAndSku, Map<String, String> activityAndBatchId, String userPin, Integer timeout) {
        List<CompletableFuture<ComponentMatchCouponResult>> futures = new ArrayList<>();
        activityAndSku.forEach((activityType, skuId) -> {
            try {
                String batchId = activityAndBatchId.get(activityType);
                if (Objects.isNull(batchId) || Objects.isNull(skuId)) {
                    return;
                }
                CompletableFuture<ComponentMatchCouponResult> completableFuture = CompletableFuture.supplyAsync(() ->
                        couponService.queryMatchCouponInfo(skuId, batchId, userPin), PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));
                futures.add(completableFuture);
            } catch (Exception e) {
                logger.error("DoctorDetailPlusExchangeCouponShow judgeCouponBindSku 执行异常, 活动类型={}, sku={}, batchId={}", activityType, skuId, activityAndBatchId.get(activityType), e);
            }
        });
        for (CompletableFuture<ComponentMatchCouponResult> future : futures) {
            try{
                if (Objects.nonNull(future)){
                    ComponentMatchCouponResult futureResult = future.get(timeout, TimeUnit.MILLISECONDS);
                    if (Objects.nonNull(futureResult)) {
                        logger.info("DoctorDetailPlusExchangeCouponShow->judgeCouponBindSku success! futureResult={}", JsonUtil.toJSONString(futureResult));
                        return true;
                    }
                }
            } catch (Exception e){
                logger.error("DoctorDetailPlusExchangeCouponShow->judgeCouponBindSku error 执行异常",e);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassDoctorDetailPlusExchangeCouponShow_ERROR, String.format("DoctorDetailPlusExchangeCouponShow->judgeCouponBindSku error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                return false;
            }
        }
        return false;
    }
}
