package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.FinalPriceCouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDoctorPinDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 医生主页优惠券拓展脚本
 * @author liuxiaoye9
 */
public class FrontFassDoctorDetailCouponExtendScript extends SingletonScript {

    /**
     * 查询活动系统优惠券信息
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 通用券列表服务
     */
    @Resource
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    /**
     * 通用券列表服务
     */
    @Resource
    private CouponInfoService couponInfoService;

    /**
     * 缓存
     */
    @Resource
    private JimRedisService jimRedisService;

    /**
     * 医生基本信息
     */
    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;

    /**
     * 没有新人券缓存key
     */
    private static final String NOT_DETAIL_COUPON_NEW_USER_COUPON = "notDetailCouponNewUserCoupon_";

    /**
     * 倒计时到期时间缓存key
     */
    private static final String NEW_USER_COUNT_DOWN_END_TIME_KEY = "new_user_count_down_end_time_key";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassDoctorDetailCouponExtendScript.run-binding={}",JSONObject.toJSONString(binding));
        // 返回值
        Map<String,Object> doctorDetailCoupon= new HashMap<>();
        try {
            List<FinalPriceCouponDTO> unrepeatedFinalPriceCouponList = (List<FinalPriceCouponDTO>) binding.getVariable("unrepeatedFinalPriceCouponList");
            if (CollectionUtils.isNotEmpty(unrepeatedFinalPriceCouponList)) {
                doctorDetailCoupon.put("couponType","plus");
                // 按quota倒序排序
                unrepeatedFinalPriceCouponList.sort(new Comparator<FinalPriceCouponDTO>() {
                    @Override
                    public int compare(FinalPriceCouponDTO o1, FinalPriceCouponDTO o2) {
                        return new BigDecimal(o2.getQuota()).compareTo(new BigDecimal(o1.getQuota()));
                    }
                });
                List<String> discountTextList = new ArrayList<>();
                for (FinalPriceCouponDTO couponDTO : unrepeatedFinalPriceCouponList) {
                    String discountText = "满" + couponDTO.getQuota() + "减" + couponDTO.getDiscount();
                    discountTextList.add(discountText);
                }
                if (unrepeatedFinalPriceCouponList.size() > 1) {
                    doctorDetailCoupon.put("couponDesc","抵10或20元");
                } else {
                    // 说明只有一个PLUS券，此时只可能是满25减10元券，此时文案是PLUS抵10元
                    doctorDetailCoupon.put("couponDesc","抵10元");
                }
                String join = String.join("、", discountTextList);
                String couponToast = "PLUS积分/权益兑换，可享部分服务" + join;
                doctorDetailCoupon.put("couponToast", couponToast);
                doctorDetailCoupon.put("plusCouponDetailUrl", "https://pro.m.jd.com/mall/active/33AxdSgVg3dKayL5nzPABeoHU3NW/index.html");
                return doctorDetailCoupon;
            }

            String userPin;
            if (binding.hasVariable("pin")){
                userPin = (String) binding.getVariable("pin");
            } else {
                userPin = "";
            }
            List<CouponForSkuDTO> componentSkuList = new ArrayList<>();
            if (binding.hasVariable("componentSkuList")) {
                componentSkuList = (List<CouponForSkuDTO>) binding.getVariable("componentSkuList");
            }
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
                logger.info("FrontFassDoctorDetailCouponExtendScript->existActivityCouponFuture->命中没有新人优惠券缓存，直接返回，userpin={}", userPin);
                return null;
            }

            // 最终要返回的优惠券信息
            Integer activityType=104;
            List<ActivityAttendDetailDTO> activityAttendDetails = new ArrayList<>();
            ActivityAttendDetailQueryParam activityAttendDetailQueryParam = new ActivityAttendDetailQueryParam();
            List<Integer> activityTypeList = new ArrayList<>();
            activityTypeList.add(104);
            activityTypeList.add(105);
            activityTypeList.add(106);
            activityAttendDetailQueryParam.setActivityTypeList(activityTypeList);
            activityAttendDetailQueryParam.setUserPin(userPin);
            // 根据活动类型查询活动参与明细
            LinkedHashMap<Integer,List<ActivityAttendDetailDTO>> activityAttendDetailDTOS = deductionInfoRpc.getActivityAttendDetailByActivityTypeList(activityAttendDetailQueryParam);
            if(null == activityAttendDetailDTOS){
                logger.info("FrontFassDoctorDetailCouponExtendScript->existActivityCouponFuture->设置没有新人优惠券缓存userpin={}", userPin);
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
                List<CouponDoctorPinDTO> couponDoctorPinVOS = doctorBaseInfoService.queryCouponsBySkus1(componentSkuListNew);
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
                    logger.info("FrontFassDoctorDetailCouponExtendScript->existActivityCouponFuture->设置没有新人优惠券缓存userpin={}", userPin);
                    jimRedisService.setEx(cacheKey, "yes", 10, TimeUnit.SECONDS);
                    return null;
                }
            }
            logger.info("CouponInfoServiceImpl-->queryCouponsBySkus1,couponIdList:{}", JsonUtil.toJSONString(couponIdList));

            // 104的权重》105》106
            outerLoop:
            for (Integer key : activityAttendDetailDTOS.keySet()) {
                List<ActivityAttendDetailDTO> activityAttendDetailDTOList = activityAttendDetailDTOS.get(key);
                Map<Long, Map<String, Object>> activityAttendDetail = new HashMap<>();
                // 查询发券记录，获取发送成功的券 todo 这个是以couponId为key的 后续看下是否正确
                activityAttendDetail = couponInfoService.filterCouponByStatus(activityAttendDetailDTOList, activityAttendDetail,userPin);
                if(MapUtils.isEmpty(activityAttendDetail)){
                    continue;
                }
                for (Long key1 : activityAttendDetail.keySet()) {
                    Map<String, Object> objectMap = activityAttendDetail.get(key1);
                    // 过滤已使用和已过期的优惠券 如果还有其他的有效优惠券，则展示这个券
                    if(objectMap.get("couponState") != null && !Objects.equals(objectMap.get("couponState"),3)&& !Objects.equals(objectMap.get("couponState"),4)){
                        activityAttendDetails.addAll(activityAttendDetailDTOList);
                        activityType =key;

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
                            activityAttendDetails = new ArrayList<>();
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
                                couponIds.add(q.get("couponId").toString());
                            });
                        });
                        if (CollectionUtils.isEmpty(couponIds)) {
                            logger.info("FrontFassDoctorDetailCouponExtendScript.getGeneralCouponByCouponId1.userPin:{}没有可用的新人券写入缓存", userPin);
//                            // 没有可用的新人券，写入长时间缓存中
//                            jimRedisService.setEx(cacheKey, "yes", 5, TimeUnit.SECONDS);
                            continue ;
                        }

                        // 跳出最外层循环
                        break outerLoop;
                    }
                }
            }

            logger.info("CouponInfoServiceImpl->queryNewUserCouponList->activityAttendDetails={}", JsonUtil.toJSONString(activityAttendDetails));



            // todo 提测时候珂瑶说这个和优惠券中台保持一致
//            boolean existActivityCoupon = couponGenerals.stream().anyMatch(p -> p.getState() == 2);
//            if (!existActivityCoupon) {
//                // 新人券过期则永久过期，写入长时间缓存中
//                jimRedisService.setEx(cacheKey, "yes", 30, TimeUnit.DAYS);
//            }
            if(CollectionUtils.isEmpty(activityAttendDetails)){
                logger.info("FrontFassDoctorDetailCouponExtendScript->userPin={}queryNewUserCouponList->activityAttendDetails为空", userPin);
                return null;
            }
            // 转换优惠券详情
            ActivityAttendDetailDTO activityAttendDetailDTO = activityAttendDetails.get(0);
            List<Map<String, Object>> resultData = activityAttendDetailDTO.getResultData();
            if(CollectionUtils.isEmpty(resultData)){
                logger.info("FrontFassDoctorDetailCouponExtendScript->existActivityCouponFuture->设置没有新人优惠券缓存userpin={}", userPin);
                jimRedisService.setEx(cacheKey, "yes", 10, TimeUnit.SECONDS);
                return null;
            }
            Map<String, Object> couponMap = resultData.get(0);
            if(couponMap.get("quota") != null){
                BigDecimal bd = new BigDecimal(String.valueOf(couponMap.get("quota")));
                doctorDetailCoupon.put("thresholdAmount",formatBigDecimal(bd));
            }else{
                doctorDetailCoupon.put("thresholdAmount", null);
            }
            if(couponMap.get("discount") != null){
                BigDecimal bd = new BigDecimal(String.valueOf(couponMap.get("discount")));
                doctorDetailCoupon.put("discountAmount",formatBigDecimal(bd));
            }else{
                doctorDetailCoupon.put("discountAmount", null);
            }
            // 从缓存获取到期时间的秒数 判断这个用户是否已开启倒计时
            String cacheKeyEndTime = NEW_USER_COUNT_DOWN_END_TIME_KEY+userPin;
            long currentSeconds = Instant.now().getEpochSecond();
            if(StringUtil.isNotBlank(jimRedisService.get(cacheKeyEndTime))){
                long newUserCountDownEndTimeCache = Long.parseLong(jimRedisService.get(cacheKeyEndTime));
                int remainingSeconds = (int) (newUserCountDownEndTimeCache-currentSeconds);
                if(remainingSeconds>0){
                    doctorDetailCoupon.put("limitTimeSecond",remainingSeconds);
                }else{
                    // 倒计时结束，删除缓存
                    jimRedisService.del(cacheKeyEndTime);
                }
            }else{
                // 没有到期时间，证明是用户第一次访问，开始24小时倒计时
                long endTimeSecond = currentSeconds+86400;
                jimRedisService.setEx(cacheKeyEndTime, String.valueOf(endTimeSecond),25,TimeUnit.HOURS);
                doctorDetailCoupon.put("limitTimeSecond",86400);
            }
            if(104==activityType){
                doctorDetailCoupon.put("couponDesc","限时专享");
                doctorDetailCoupon.put("couponJumpUrl","https://pro.m.jd.com/mall/active/44WiydeqiM98siMHYeZDs3eFvZci/index.html?showhead=no");
            }else if(105==activityType){
                doctorDetailCoupon.put("style",3);
                double thresholdAmount = Double.parseDouble((String) doctorDetailCoupon.get("thresholdAmount"));
                double discountAmount = Double.parseDouble((String) doctorDetailCoupon.get("discountAmount"));
                double couponDiscount = ((thresholdAmount - discountAmount) / thresholdAmount) * 10;
                if (couponDiscount == (int) couponDiscount) {
                    doctorDetailCoupon.put("couponDiscount",(int) couponDiscount);
                }else{
                    doctorDetailCoupon.put("couponDiscount",couponDiscount);
                }
                doctorDetailCoupon.put("couponType","phoneVideo");
                doctorDetailCoupon.put("couponDesc","电话视频");
                doctorDetailCoupon.put("couponJumpUrl","https://pro.m.jd.com/mall/active/44WiydeqiM98siMHYeZDs3eFvZci/index.html?showhead=no");
            }else if(106==activityType){
                doctorDetailCoupon.put("couponType","limitedTimeOffer");
                doctorDetailCoupon.put("couponDesc","限时专享");
                doctorDetailCoupon.put("couponJumpUrl","https://pro.m.jd.com/mall/active/44WiydeqiM98siMHYeZDs3eFvZci/index.html?showhead=no");
            }

            logger.info("FrontFassDoctorDetailCouponExtendScript.getGeneralCouponByCouponId.userPin:{},doctorDetailCoupon:{}", userPin, JsonUtil.toJSONString(doctorDetailCoupon));
            if(binding.hasVariable("fromApp")){
                String fromApp = (String) binding.getVariable("fromApp");
                // 从新患者前台请求的，返回带result的
                if(fromApp.equals("jdh-user-front")){
                    Result<Map> executeResult = JsfResultUtil.buildSuccessJsfResult(doctorDetailCoupon);
                    logger.info("FrontFassDoctorDetailCouponExtendScript.getGeneralCouponByCouponId.userPin:{},executeResult:{}", userPin, JsonUtil.toJSONString(executeResult));
                    return executeResult;
                }
            }
            return doctorDetailCoupon;

        } catch (Exception e) {
            logger.error("FrontFassDoctorDetailCouponExtendScript run error", e);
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
