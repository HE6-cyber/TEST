package com.jd.newnethp.diag.front.center.service.script.coupon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.newnethp.cps.center.export.dto.inspection.InspectSheetCouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDoctorPinDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.InspectionQueryService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 根据sku查询可以使用的优惠券
 * @author liuxiaoye9
 */
public class FrontFassQueryCanUseCouponBySkuScript extends SingletonScript {

    /**
     * 查询活动系统优惠券信息
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 通用券列表服务
     */
    @Resource
    private CouponInfoService couponInfoService;

    /**
     * 检验单服务
     */
    @Resource
    private InspectionQueryService inspectionQueryService;

    /**
     * 缓存
     */
    @Resource
    private JimRedisService jimRedisService;

    /**
     * 没有新人券缓存key
     */
    private static final String NOT_DETAIL_COUPON_NEW_USER_COUPON = "notDetailCouponNewUserCoupon_";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassQueryCanUseCouponBySkuScript.run-binding={}",JSONObject.toJSONString(binding));
        // 返回值
        Map<String,Object> doctorDetailCoupon= new HashMap<>();
        try {
            // 获取用户PIN和要查询的活动类型
            String userPin="";
            if (binding.hasVariable("pin")){
                userPin = (String) binding.getVariable("pin");
            }
            List<Integer> activityTypeList = new ArrayList<>();
            if (binding.hasVariable("activityTypeList")) {
                activityTypeList = (List<Integer>) binding.getVariable("activityTypeList");
            }
            if (StringUtil.isEmpty(userPin) || CollectionUtils.isEmpty(activityTypeList)) {
                logger.error("FrontFassQueryCanUseCouponBySkuScript->->userpin或者活动类型为空为空直接返回");
                return null;
            }

            List<CouponForSkuDTO> componentSkuList = new ArrayList<>();
            if (binding.hasVariable("couponForSkuDTOList")) {
                componentSkuList = (List<CouponForSkuDTO>) binding.getVariable("couponForSkuDTOList");
            }
            // 因为检验单卡片上的sku是动态变的，所以需要后端实时查询
            if (binding.hasVariable("inspectionSheetId")){
                Long  inspectionSheetId = (Long) binding.getVariable("inspectionSheetId");
                InspectSheetCouponDTO inspectSheetCouponDTO = inspectionQueryService.querySkuBySheetIdForCoupon(userPin,inspectionSheetId);
                if (Objects.nonNull(inspectSheetCouponDTO) && CollectionUtils.isNotEmpty(inspectSheetCouponDTO.getSkus())
                        && null!=inspectSheetCouponDTO.getDoctorId()){
                    CouponForSkuDTO couponForSkuDTO = new CouponForSkuDTO();
                    couponForSkuDTO.setPin(userPin);
                    couponForSkuDTO.setDoctorId(inspectSheetCouponDTO.getDoctorId());
                    couponForSkuDTO.setSkus(inspectSheetCouponDTO.getSkus());
                    componentSkuList.add(couponForSkuDTO);
                }
            }
            if (CollectionUtils.isEmpty(componentSkuList)) {
                logger.error("FrontFassQueryCanUseCouponBySkuScript->->couponForSkuDTOList为空直接返回");
                return null;
            }
            // 获取租户
            String tenantId = Objects.isNull(binding.getVariable("tenantId")) ? TenantTypeEnum.JD_JD.getCode() : binding.getVariable("tenantId").toString();

            StringBuilder doctorIdStr= new StringBuilder();
            if(CollectionUtils.isNotEmpty(componentSkuList)) {
                for (CouponForSkuDTO couponForSkuDTO : componentSkuList) {
                    doctorIdStr.append(couponForSkuDTO.getDoctorId());
                }
            }
            // 判断是否命中没有新人优惠券缓存
            String cacheKey = NOT_DETAIL_COUPON_NEW_USER_COUPON+userPin+doctorIdStr;
            String notNewUserCouponCache = jimRedisService.get(cacheKey);
            if (StringUtil.isNotEmpty(notNewUserCouponCache)) {
                logger.info("FrontFassQueryCanUseCouponBySkuScript->existActivityCouponFuture->命中没有新人优惠券缓存，直接返回，userpin={}", userPin);
                return null;
            }

            // 最终要返回的优惠券信息
            List<ActivityAttendDetailDTO> activityAttendDetails = new ArrayList<>();
            ActivityAttendDetailQueryParam activityAttendDetailQueryParam = new ActivityAttendDetailQueryParam();
//            List<Integer> activityTypeList = new ArrayList<>();
//            activityTypeList.add(104);
//            activityTypeList.add(105);
//            activityTypeList.add(106);
            activityAttendDetailQueryParam.setActivityTypeList(activityTypeList);
            activityAttendDetailQueryParam.setUserPin(userPin);
            // 根据活动类型查询所有的活动参与明细
            LinkedHashMap<Integer,List<ActivityAttendDetailDTO>> activityAttendDetailDTOS = deductionInfoRpc.getActivityAttendDetailByActivityTypeList(activityAttendDetailQueryParam);
            if(null == activityAttendDetailDTOS){
                logger.info("FrontFassQueryCanUseCouponBySkuScript->existActivityCouponFuture->设置没有新人优惠券缓存userpin={}", userPin);
                jimRedisService.setEx(cacheKey, "yes", 10, TimeUnit.SECONDS);
                return null;
            }

            // 查询医生下sku能使用的优惠券
            logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,componentSkuList:{}", JsonUtil.toJSONString(componentSkuList));
            List<Long> couponIdList = new ArrayList<>();
            if(CollectionUtils.isNotEmpty(componentSkuList)){
                List<CouponForSkuDTO> componentSkuListNew = new ArrayList<>();
                for (CouponForSkuDTO couponForSkuDTO : componentSkuList){
                    CouponForSkuDTO couponForSkuDTO1 = new CouponForSkuDTO();
                    couponForSkuDTO1.setPin(userPin);
                    couponForSkuDTO1.setDoctorId(couponForSkuDTO.getDoctorId());
                    List<Long> skus = new ArrayList<>();
                    for (Long sku: couponForSkuDTO.getSkus()){
                        skus.add(sku);
                    }
                    couponForSkuDTO1.setSkus(skus);
                    componentSkuListNew.add(couponForSkuDTO1);
                }
                // 查询sku可用的优惠券 todo 这个方法没问题的话到时候替换到 FrontFassDoctorDetailCouponExtendScript
                List<CouponDoctorPinDTO> couponDoctorPinVOS = couponInfoService.queryCanUseCouponsBySkus(componentSkuListNew,activityTypeList,tenantId);
                if(CollectionUtils.isNotEmpty(couponDoctorPinVOS)){
                    for (CouponDoctorPinDTO couponDoctorPinDTO : couponDoctorPinVOS){
                        if(CollectionUtils.isNotEmpty(couponDoctorPinDTO.getCoupons())){
                            couponIdList = couponDoctorPinDTO.getCoupons().stream()
                                    .map(CouponDTO::getCouponId)
                                    .collect(Collectors.toList());
                        }
                    }
                }
                // 如果医生没有能用的sku使用优惠券 直接返回
                if(CollectionUtils.isEmpty(couponIdList)){
                    logger.info("FrontFassQueryCanUseCouponBySkuScript->existActivityCouponFuture->设置没有新人优惠券缓存userpin={}", userPin);
                    jimRedisService.setEx(cacheKey, "yes", 10, TimeUnit.SECONDS);
                    return null;
                }
            }
            logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,couponIdList:{}", JsonUtil.toJSONString(couponIdList));
            // 初始优惠金额 用来做比较
            AtomicReference<BigDecimal> bd = new AtomicReference<>(new BigDecimal(0));
            AtomicReference<BigDecimal> quota = new AtomicReference<>(new BigDecimal(0));
            // 优惠券类型
            AtomicReference<Integer> couponStyle = new AtomicReference<>();
//            outerLoop:
            for (Integer key : activityAttendDetailDTOS.keySet()) {
                List<ActivityAttendDetailDTO> activityAttendDetailDTOList = activityAttendDetailDTOS.get(key);
                Map<String, Map<String, Object>> activityAttendDetail = new HashMap<>();
                // 查询主站发券记录，获取发送成功的券  返回的是每个batchId的优惠券状态
                activityAttendDetail = couponInfoService.filterCouponStatusByCouponIds(activityAttendDetailDTOList, activityAttendDetail,userPin);
                logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,activityAttendDetail:{}", JsonUtil.toJSONString(activityAttendDetail));
                if(MapUtils.isEmpty(activityAttendDetail)){
                    continue;
                }
                for (String key1 : activityAttendDetail.keySet()) {
                    Map<String, Object> objectMap = activityAttendDetail.get(key1);
                    // 过滤已使用和已过期的优惠券 如果还有有效优惠券，则展示这个券
                    if(objectMap.get("couponState") != null && !Objects.equals(objectMap.get("couponState"),3)&& !Objects.equals(objectMap.get("couponState"),4)){
//                        activityAttendDetails.addAll(activityAttendDetailDTOList);

                        List<String> couponIds = new ArrayList<>();
                        if(CollectionUtils.isNotEmpty(couponIdList)){
                            List<ActivityAttendDetailDTO> activityAttendDetailsNew = new ArrayList<>();
                            for (ActivityAttendDetailDTO activityAttendDetailDTO : activityAttendDetailDTOList){
                                logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,activityAttendDetailDTO:{}", JsonUtil.toJSONString(activityAttendDetailDTO));
                                if (CollectionUtils.isEmpty(activityAttendDetailDTO.getResultData())) {
                                    continue;
                                }
                                logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,activityAttendDetailDTO.getResultData():{}", JsonUtil.toJSONString(activityAttendDetailDTO.getResultData()));
                                boolean judgeFlag = false;
                                List<Map<String, Object>> resultData = activityAttendDetailDTO.getResultData();
                                logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,activityAttendDetailDTO.resultData():{}", JsonUtil.toJSONString(resultData));
                                for (Map<String, Object> map : resultData){
                                    logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,activityAttendDetailDTO.map():{}", JsonUtil.toJSONString(map));
                                    if (map.containsKey("couponId")) {
                                        String couponIdStr = (String) map.get("couponId");
                                        Long couponId = Long.valueOf(couponIdStr);
                                        logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,activityAttendDetailDTO.couponIdStr():{}", couponIdStr);
                                        if (couponIdList.contains(couponId)) {
                                            judgeFlag = true;
                                            break;
                                        }
                                    }
                                }
                                logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,judgeFlag{}",judgeFlag);
                                if(judgeFlag){
                                    activityAttendDetailsNew.add(activityAttendDetailDTO);
                                    break;
                                }
                            }
                            logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,activityAttendDetailsNew:{}", JsonUtil.toJSONString(activityAttendDetailsNew));
//                            activityAttendDetails = new ArrayList<>();
                            activityAttendDetails.addAll(activityAttendDetailsNew);
                        }
                        if(CollectionUtils.isEmpty(activityAttendDetails)){
                            continue ;
                        }
                        activityAttendDetails.stream().forEach(p -> {
                            if (CollectionUtils.isEmpty(p.getResultData())) {
                                return;
                            }
                            p.getResultData().stream().filter(q -> q.get("couponId") != null && q.get("endTime") != null && (long)
                                    q.get("endTime") > System.currentTimeMillis()).forEach(q -> {
                                BigDecimal bd1 = new BigDecimal(String.valueOf(q.get("discount")));
                                // 获取最大的优惠金额
                                if(bd1.compareTo(bd.get()) > 0){
                                    couponStyle.set(Integer.parseInt(q.get("style").toString()));
                                    bd.set(bd1);
                                    quota.set(new BigDecimal(String.valueOf(q.get("quota"))));
                                }
                                couponIds.add(q.get("couponId").toString());
                            });
                        });
                        if (CollectionUtils.isEmpty(couponIds)) {
                            logger.info("FrontFassDoctorDetailCouponExtendScript.getGeneralCouponByCouponId1.userPin:{}没有可用的新人券写入缓存", userPin);
//                            // 没有可用的新人券，写入长时间缓存中
//                            jimRedisService.setEx(cacheKey, "yes", 5, TimeUnit.SECONDS);
                            continue ;
                        }
                        break;
//                        // 跳出最外层循环
//                        break outerLoop;
                    }
                }
            }

            logger.info("CouponInfoServiceImpl->queryNewUserCouponList->activityAttendDetails={}", JsonUtil.toJSONString(activityAttendDetails));
            if(CollectionUtils.isEmpty(activityAttendDetails)){
                logger.info("FrontFassQueryCanUseCouponBySkuScript->userPin={}queryNewUserCouponList->activityAttendDetails为空", userPin);
                return null;
            }
            // 判断有没有可用的优惠券
            ActivityAttendDetailDTO activityAttendDetailDTO = activityAttendDetails.get(0);
            List<Map<String, Object>> resultData = activityAttendDetailDTO.getResultData();
            if(CollectionUtils.isEmpty(resultData)){
                logger.info("FrontFassQueryCanUseCouponBySkuScript->existActivityCouponFuture->设置没有新人优惠券缓存userpin={}", userPin);
                jimRedisService.setEx(cacheKey, "yes", 10, TimeUnit.SECONDS);
                return null;
            }
            // 获取到优惠金额最大的优惠券信息
            doctorDetailCoupon.put("maxDiscount",formatBigDecimal(bd.get()));
            if(1==couponStyle.get()){
                // 如果是立减券
                doctorDetailCoupon.put("maxDiscountDesc","立减"+formatBigDecimal(bd.get())+"元");
            }
            // 如果是折扣券，就计算出来折扣返回给前端
            if(3==couponStyle.get()){
                //计算出折扣
                BigDecimal d = (quota.get().subtract(bd.get())).divide(quota.get()).multiply(BigDecimal.valueOf(10)) ;
                BigDecimal bigDecimal = new BigDecimal(String.valueOf(d));
                double zheKou = bigDecimal.setScale(1, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().doubleValue();
                doctorDetailCoupon.put("maxDiscountDesc","立享"+zheKou+"折");
            }

            doctorDetailCoupon.put("activityAttendDetails", activityAttendDetails);
            logger.info("FrontFassQueryCanUseCouponBySkuScript.getGeneralCouponByCouponId.userPin:{},doctorDetailCoupon:{}", userPin, JsonUtil.toJSONString(doctorDetailCoupon));
            return doctorDetailCoupon;

        } catch (Exception e) {
            logger.error("FrontFassQueryCanUseCouponBySkuScript run error", e);
        }
        return doctorDetailCoupon;
    }

    public static String formatBigDecimal(BigDecimal bd) {
        // 去除尾随的零
        bd = bd.stripTrailingZeros();
        // 检查是否为整数
        if (bd.scale() <= 0) {
            return bd.toPlainString(); // 如果是整数，返回整数部分
        } else {
            return bd.toPlainString(); // 如果不是整数，返回原始小数
        }
    }

}
