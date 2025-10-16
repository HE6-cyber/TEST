package com.jd.newnethp.diag.front.center.script.doctordetail;


import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PrivateDoctorServiceDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 新私人医生服务
 * author zhangshaodi
 *
 * @date 2023/5/10 20:03
 */
public class DoctorDetailVegaNewPrivateDoctorService extends SingletonScript {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;
    /**
     * 优惠券接口
     */
    @Autowired
    CouponInfoService couponInfoService;
    @Autowired
    private ThreadPoolExecutor asyncThreadPoolTaskExecutor;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;

    /**
     * 一个月的秒数
     */
    private static final Integer MONTH_SECOND = 60*60*24*30;

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorDetailVegaNewPrivateDoctorService 进入");
        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            logger.info("DoctorDetailVegaNewPrivateDoctorService script originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        }

        logger.info("DoctorDetailVegaNewPrivateDoctorService originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }
        if (Objects.isNull(originalDoctorDetail.getDoctorServiceInfoClientDTO())) {
            logger.info("DoctorDetailVegaNewPrivateDoctorService script doctorServiceInfoClientDTO is null");
            return result;
        }

        QueryDoctorDetailParam requestParam = null;
        if (Objects.nonNull(binding.getVariable("requestParam"))) {
            requestParam = (QueryDoctorDetailParam) binding.getVariable("requestParam");
            logger.info("DoctorDetailVegaDoctorBaseInfo script requestParam = {}", JsonUtil.toJSONString(requestParam));
        }

        //获取医生服务配置
        String privateServiceConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorDetailConstant.PRIVATE_DOCTOR_SERVICE_CONFIG);
        if (StringUtil.isEmpty(privateServiceConfig)) {
            logger.info("DoctorDetailVegaNewPrivateDoctorService script privateServiceConfig is null");
            return result;
        }
        Map<String, PrivateDoctorServiceDTO> privateDoctorServiceMap = JsonUtil.parseObject(privateServiceConfig,new TypeReference<Map<String,PrivateDoctorServiceDTO>>(){});
        logger.info("DoctorDetailVegaNewPrivateDoctorService script->privateDoctorServiceMap:{}", JsonUtil.toJSONString(privateDoctorServiceMap));
        if(MapUtils.isEmpty(privateDoctorServiceMap)){
            logger.info("DoctorDetailVegaNewPrivateDoctorService script privateDoctorServiceMap is null");
            return result;
        }

        Long doctorId = originalDoctorDetail.getDoctorId();
        logger.info("DoctorDetailVegaNewPrivateDoctorService script doctorId={}",doctorId);
        //医生服务信息
        List<DoctorServiceInfoClientDTO> doctorServiceInfoList = originalDoctorDetail.getDoctorServiceInfoClientDTO();
        if(CollectionUtil.isEmpty(doctorServiceInfoList)){
            logger.info("DoctorDetailVegaNewPrivateDoctorService script doctorServiceInfoList is null");
            return result;
        }
        Set<String> sceneKeys = privateDoctorServiceMap.keySet();
        // 小的在前,越小越靠前
        Map<Integer, List<DoctorServiceInfoClientDTO>> map = Maps.newHashMap();
        for (DoctorServiceInfoClientDTO ds : doctorServiceInfoList) {
            String serviceKey = ds.getServiceTypeId() + "-" + ds.getBusinessTypeId() + "-" + ds.getSceneCode();
            if (sceneKeys.contains(serviceKey) && Objects.equals(ds.getOnSellStatus(),8)){
                PrivateDoctorServiceDTO privateDoctorServiceDTO = privateDoctorServiceMap.get(serviceKey);
                map.computeIfAbsent(privateDoctorServiceDTO.getGroupOrder(), k -> new ArrayList<>()).add(ds);
            }
        }

        if (map.isEmpty()) {
            return result;
        }
        List<Integer> groupOrder = new ArrayList<>(map.keySet());
        Collections.sort(groupOrder);
        List<DoctorServiceInfoClientDTO> list = map.get(groupOrder.get(0));
        // 构建私人医生服务
        List<PrivateDoctorServiceDTO> privateDoctorServiceList = buildPrivateDoctorService(privateDoctorServiceMap,list);
        PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(requestParam.getPin());
        if (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
            // 走plusv2逻辑，计算到手价
            dealFinalPrice(list, privateDoctorServiceMap, requestParam);
        } else {
            //异步查优惠券
            asyCouponedAmount(privateDoctorServiceList, requestParam);
        }
        removeLinePrice(privateDoctorServiceList);
        //对服务按月排序
        privateDoctorServiceList.sort(Comparator.comparingInt(PrivateDoctorServiceDTO::getDuration));
        result.put("serviceTimeList",privateDoctorServiceList);
        logger.info("DoctorDetailVegaNewPrivateDoctorService script result= {}", JsonUtil.toJSONString(result));
        return result;
    }

    private void removeLinePrice(List<PrivateDoctorServiceDTO> privateDoctorServiceList){
        privateDoctorServiceList.forEach(item->{
            if(StringUtil.isNotBlank(item.getLinePrice())){
                BigDecimal skuPrice = new BigDecimal(item.getSkuPrice());
                BigDecimal linePrice = new BigDecimal(item.getLinePrice());
                if(skuPrice.compareTo(linePrice)==0){
                    item.setLinePrice(null);
                }
            }
        });
    }

    /**
     * 构建私人医生服务
     * @param privateDoctorServiceMap
     * @param doctorServiceInfoList
     * @return
     */
    private List<PrivateDoctorServiceDTO> buildPrivateDoctorService(Map<String, PrivateDoctorServiceDTO> privateDoctorServiceMap,List<DoctorServiceInfoClientDTO> doctorServiceInfoList){
        List<PrivateDoctorServiceDTO> privateDoctorServiceList = Lists.newArrayList();
        for(DoctorServiceInfoClientDTO doctorServiceInfoClientDTO : doctorServiceInfoList){
            Integer serviceTypeId = doctorServiceInfoClientDTO.getServiceTypeId();
            Integer businessTypeId = doctorServiceInfoClientDTO.getBusinessTypeId();
            String sceneCode = doctorServiceInfoClientDTO.getSceneCode();
            String serviceKey=serviceTypeId+"-"+businessTypeId+"-"+sceneCode;
            logger.info("DoctorDetailVegaNewPrivateDoctorService serviceKey:{}", serviceKey);
            if(privateDoctorServiceMap.containsKey(serviceKey)){
                logger.info("DoctorDetailVegaNewPrivateDoctorService doctorServiceInfoClientDTO:{}", JsonUtil.toJSONString(doctorServiceInfoClientDTO));
                PrivateDoctorServiceDTO privateDoctorServiceDTO = privateDoctorServiceMap.get(serviceKey);
                privateDoctorServiceDTO.setSkuId(doctorServiceInfoClientDTO.getSkuId());
                logger.info("DoctorDetailVegaNewPrivateDoctorService jdPrice:{}", doctorServiceInfoClientDTO.getJdPrice());
                String jdPrice = processPrice(doctorServiceInfoClientDTO.getJdPrice());
                privateDoctorServiceDTO.setSkuPrice(jdPrice);

                //{"disCount":0.7,"originSkuPrice":1.0,"rightPackageId":139178684186625,"skuPrice":1}
                String extAttr = doctorServiceInfoClientDTO.getExtAttr();
                logger.info("DoctorDetailVegaNewPrivateDoctorService extAttr:{}", extAttr);
                if(StringUtil.isNotBlank(extAttr)){
                    JSONObject jsonObject = JsonUtil.parseObject(extAttr);
                    BigDecimal disCount = jsonObject.getBigDecimal("disCount");
                    logger.info("DoctorDetailVegaNewPrivateDoctorService originSkuPrice:{}", jsonObject.getBigDecimal("originSkuPrice"));
                    //原价
                    String originSkuPrice = processPrice(jsonObject.getBigDecimal("originSkuPrice"));
                    privateDoctorServiceDTO.setLinePrice(originSkuPrice);

                    Long rightPackageId = jsonObject.getLong("rightPackageId");
                    logger.info("DoctorDetailVegaNewPrivateDoctorService rightPackageId:{}", rightPackageId);
                    if(rightPackageId != null){
                        privateDoctorServiceDTO.setRightPackageId(rightPackageId);
                    }
                    if(disCount == null){
                        continue;
                    }
                    //计算折扣
                    BigDecimal multip = new BigDecimal(10);
                    BigDecimal multiply = disCount.multiply(multip);
                    int disCountInt = multiply.intValue();

                    if(disCountInt < 10  && 0 < disCountInt){
                        privateDoctorServiceDTO.setDisCount("限时"+disCountInt +"折");
                    }
                    if(StringUtil.isNotBlank(jsonObject.getString("skuName"))){
                        privateDoctorServiceDTO.setSkuName(jsonObject.getString("skuName"));
                    }
                }
                if(Objects.nonNull(doctorServiceInfoClientDTO.getServiceLength()) && Objects.isNull(privateDoctorServiceDTO.getDuration())){
                    privateDoctorServiceDTO.setDuration(doctorServiceInfoClientDTO.getServiceLength());
                }
                Integer duration = Objects.isNull(privateDoctorServiceDTO.getDuration()) ? 0 : privateDoctorServiceDTO.getDuration();
                Integer month = Objects.equals(0,duration) ? 0 : duration/MONTH_SECOND;
                privateDoctorServiceDTO.setTime(month+"个月");
                privateDoctorServiceList.add(privateDoctorServiceDTO);
            }
        }
        return privateDoctorServiceList;
    }

    /**
     * 异步查优惠券
     * @param privateDoctorServiceList
     * @param requestParam
     */
    private void asyCouponedAmount(List<PrivateDoctorServiceDTO> privateDoctorServiceList,QueryDoctorDetailParam requestParam){
        String pin = requestParam.getPin();
        Integer channel = requestParam.getChannel();

        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceId = MDC.get(SystemConstant.NHP_TRACE_LOGID);

        // 异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
        List<CompletableFuture<Boolean>> syncResultList = new ArrayList<>();
        privateDoctorServiceList.forEach(item ->{
            CompletableFuture<Boolean> completableFuture = CompletableFuture.supplyAsync(() -> {
                try{
                    LogSDKUtil.setTraceId(logId, traceId);
                    Boolean queryResult = queryCouponedAmount(item,pin,channel);
                    return queryResult;
                }catch (BusinessException e) {
                    logger.error("DoctorDetailVegaNewPrivateDoctorService--> queryCouponedAmount businessError 执行异常",e);
                } catch (Throwable e){
                    logger.error("DoctorDetailVegaNewPrivateDoctorService--> queryCouponedAmount 执行异常",e);
                }finally {
                    LogSDKUtil.setTraceIdNull();
                }
                return false;
            }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));
            syncResultList.add(completableFuture);
        });

        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.EXCHANGE_TIMEOUT,500);
        for (CompletableFuture<Boolean> syncResult : syncResultList) {
            try{
                if (syncResult != null){
                    syncResult.get(timeout, TimeUnit.MILLISECONDS);
                }
            } catch (Exception e){
                logger.error("DoctorDetailVegaNewPrivateDoctorService->asyCouponedAmount error 执行异常",e);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DOCTOR_DETAIL_VEGA_NEW_PRIVATE_DOCTOR_SERVICE_ASY_COUPONED_AMOUNT_ERROR, String.format("octorDetailVegaNewPrivateDoctorService->asyCouponedAmount error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            }
        }
    }


    /**
     * 查sku对应的优惠券价格
     * @param privateDoctorServiceDTO
     * @param pin
     * @param channel
     * @return
     */
    public Boolean queryCouponedAmount(PrivateDoctorServiceDTO privateDoctorServiceDTO, String pin, Integer channel) {
        long id = Thread.currentThread().getId();
        logger.info("DoctorDetailVegaNewPrivateDoctorService coupon computed id={}", id);
        logger.info("DoctorDetailVegaNewPrivateDoctorService coupon computed pin={} channel={}", pin, channel);
        if (Objects.isNull(privateDoctorServiceDTO) || StringUtil.isBlank(pin) || Objects.isNull(channel)) {
            return true;
        }
        try {
            CouponResultVO couponResultVO = this.getOrderSum(privateDoctorServiceDTO.getSkuId(), pin, channel);
            BigDecimal orderSum = Objects.isNull(couponResultVO) ? null : couponResultVO.getOrderSum();
            logger.info("DoctorDetailVegaNewPrivateDoctorService->queryCouponedAmount,orderSum={},skuPrice={}", orderSum, privateDoctorServiceDTO.getSkuPrice());
            if (orderSum != null && BigDecimal.ZERO.compareTo(orderSum) != 0) {
                privateDoctorServiceDTO.setSkuPrice(this.processPrice(couponResultVO.getOrderSum()));
                logger.info("DoctorDetailVegaNewPrivateDoctorService->queryCouponedAmount,privateDoctorServiceDTO={}", JsonUtil.toJSONString(privateDoctorServiceDTO));
            }
        } catch (Exception e) {
            logger.error("DoctorDetailVegaNewPrivateDoctorService 医生主页计算优惠信息系  执行异常", e);
            return false;
        }
        return true;
    }


    /**
     * 获取优惠后的实付金额
     * @return
     */
    private CouponResultVO getOrderSum(Long skuId, String userPin, Integer channel) {
        CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
        couponRequestDTO.setUserPin(userPin);
        couponRequestDTO.setSkuId(skuId);
        couponRequestDTO.setChannel(channel);
        CouponResultVO couponResultVO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
        logger.info("DoctorDetailVegaNewPrivateDoctorService coupon computed couponResultVO={}", JsonUtil.toJSONString(couponResultVO));
        return couponResultVO;
    }

    /**
     * 价格四舍五入，并去掉小数点
     * @param price
     * @return
     */
    private String processPrice(BigDecimal price) {
        if (price == null) {
            return null;
        }
        if (price.equals(BigDecimal.ZERO)) {
            return "0";
        }
        if (new BigDecimal(price.intValue()).compareTo(price) == 0) {
            //是整数
            return price.setScale(0, BigDecimal.ROUND_HALF_UP).toString();
        } else {
            //包含小数
            return price.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        }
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
        logger.info("SubmitOrderCardAssemblyVideoOutpatientDoctorScript.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }

    private void dealFinalPrice(List<DoctorServiceInfoClientDTO> doctorServiceInfoList, Map<String, PrivateDoctorServiceDTO> privateDoctorServiceMap, QueryDoctorDetailParam requestParam) {
        if (StringUtil.isBlank(requestParam.getPin())) {
            // 无pin无法计算到手价，直接返回
            return;
        }
        String tenantId = StringUtil.isBlank(requestParam.getTenantId()) ? TenantTypeEnum.JD_JD.getCode() : requestParam.getTenantId();
        // 调用到手价接口
        JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
        jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
        jdhFinalPriceParam.setChannel(requestParam.getChannel());
        jdhFinalPriceParam.setUserPin(requestParam.getPin());
        jdhFinalPriceParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        jdhFinalPriceParam.setCalculateType("show");
        List<JdhFinalPriceSkuParam> skuParamList = new ArrayList<>();
        for (DoctorServiceInfoClientDTO services : doctorServiceInfoList) {
            if (Objects.isNull(services.getSkuId())) {
                continue;
            }
            JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
            skuParam.setSkuId(String.valueOf(services.getSkuId()));
            Integer businessScene = getBusinessScene(services.getServiceTypeId(), services.getBusinessTypeId(), services.getSceneCode(), tenantId, null, false);
            skuParam.setBusinessScene(businessScene);
            // 私人医生不计算千人千价
//            skuParam.setPlatformDiscountChainName("predictBatch_00");
            skuParamList.add(skuParam);
        }

        if (CollectionUtil.isEmpty(skuParamList)) {
            logger.info("准备调用到手价接口，无sku，不再调用,DoctorDetailVegaNewPrivateDoctorService.dealFinalPrice.390");
            return;
        }
        jdhFinalPriceParam.setSkuParamList(skuParamList);
        logger.info("调用到手价接口,DoctorDetailVegaNewPrivateDoctorService.dealFinalPrice.394");
        // rpc查询到手价
        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);

        for (DoctorServiceInfoClientDTO services : doctorServiceInfoList) {
            if (Objects.isNull(services.getSkuId())) {
                continue;
            }
            Integer serviceTypeId = services.getServiceTypeId();
            Integer businessTypeId = services.getBusinessTypeId();
            String sceneCode = services.getSceneCode();
            String serviceKey=serviceTypeId+"-"+businessTypeId+"-"+sceneCode;
            PrivateDoctorServiceDTO privateDoctorServiceDTO = privateDoctorServiceMap.get(serviceKey);

            JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = finalPriceResultDTO.getFeeMap().get(String.valueOf(services.getSkuId()));
            if (Objects.isNull(feeDetailDTO)) {
                continue;
            }
            // 到手价赋值
            privateDoctorServiceDTO.setSkuPrice(processPrice(feeDetailDTO.getFinalPrice()));

        }

    }

    /**
     * 获取问诊单场景值
     * @param serviceType
     * @param businessType
     * @param sceneCode
     * @param tenantId
     * @param businessSource
     * @param isYiZhen
     * @return
     */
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
