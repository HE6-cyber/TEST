package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.alibaba.fastjson.JSONObject;
import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 医生列表优惠券拓展脚本（现在老专家在线的用）
 * @author liuxiaoye9
 */
public class FrontFassDoctorListCouponExtendScript extends SingletonScript {

    /**
     * 查询活动系统优惠券信息
     */
    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 通用券列表服务
     */
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    /**
     * 通用券列表服务
     */
    @Resource
    private CouponInfoService couponInfoService;

    /**
     * 缓存
     */
    @Autowired
    private JimRedisService jimRedisService;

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
        logger.info("FrontFassDoctorListCouponExtendScript.run-binding={}",JSONObject.toJSONString(binding));
        Map<String,Object> doctorDetailCoupon= null;
        try {
            String userPin;
            if (binding.hasVariable("pin")){
                userPin = (String) binding.getVariable("pin");
            } else {
                userPin = "";
            }

            String cacheKey = NOT_DETAIL_COUPON_NEW_USER_COUPON+userPin;
            String notNewUserCouponCache = jimRedisService.get(cacheKey);
            if (StringUtil.isNotEmpty(notNewUserCouponCache)) {
                logger.info("FrontFassDoctorListCouponExtendScript->existActivityCouponFuture->命中没有新人优惠券缓存，直接返回，userpin={}", userPin);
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
                        // 跳出最外层循环
                        break outerLoop;
                    }
                }
            }
            logger.info("CouponInfoServiceImpl->queryNewUserCouponList->activityAttendDetails={}", JsonUtil.toJSONString(activityAttendDetails));

            List<String> couponIds = new ArrayList<>();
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
                // 没有可用的新人券，写入长时间缓存中
                jimRedisService.setEx(cacheKey, "yes", 5, TimeUnit.SECONDS);
                return null;
            }
            //查询券未使用状态
            CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
            couponGeneralParam.setCouponIdList(couponIds);
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(userPin);
            couponGeneralParam.setUserInfo(userInfo);
            List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
            logger.info("FrontFassDoctorListCouponExtendScript.getGeneralCouponByCouponId.userPin:{},result:{}", userPin, JsonUtil.toJSONString(couponGenerals));
            if(CollectionUtils.isEmpty(couponGenerals)){
                // 主站未查询到券状态，写入长时间缓存中
                jimRedisService.setEx(cacheKey, "yes", 5, TimeUnit.SECONDS);
                return null;
            }
            boolean existActivityCoupon = couponGenerals.stream().anyMatch(p -> p.getState() == 2);
            if (!existActivityCoupon) {
                // 新人券过期则永久过期，写入长时间缓存中
                jimRedisService.setEx(cacheKey, "yes", 5, TimeUnit.SECONDS);
            }
            // 转换优惠券详情
            ActivityAttendDetailDTO activityAttendDetailDTO = activityAttendDetails.get(0);
            List<Map<String, Object>> resultData = activityAttendDetailDTO.getResultData();
            if(CollectionUtils.isEmpty(resultData)){
                logger.error("CouponInfoServiceImpl->autoFillCouponByActivityType 活动优惠券查询失败，未查询到数据activityAttendDetailDTO={}", JSON.toJSONString(activityAttendDetailDTO));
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
                long remainingSeconds = newUserCountDownEndTimeCache-currentSeconds;
                doctorDetailCoupon.put("limitTimeSecond",remainingSeconds);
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
                doctorDetailCoupon.put("style",3);
                doctorDetailCoupon.put("couponDiscount",(int) Math.floor(couponDiscount));
                doctorDetailCoupon.put("couponDesc","电话视频");
                doctorDetailCoupon.put("couponJumpUrl","https://pro.m.jd.com/mall/active/44WiydeqiM98siMHYeZDs3eFvZci/index.html?showhead=no");
            }else if(106==activityType){
                doctorDetailCoupon.put("couponDesc","限时专享");
            }

            logger.info("FrontFassDoctorListCouponExtendScript.getGeneralCouponByCouponId.userPin:{},doctorDetailCoupon:{}", userPin, JsonUtil.toJSONString(doctorDetailCoupon));
            return doctorDetailCoupon;

        } catch (Exception e) {
            logger.error("FrontFassDoctorListCouponExtendScript run error", e);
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
