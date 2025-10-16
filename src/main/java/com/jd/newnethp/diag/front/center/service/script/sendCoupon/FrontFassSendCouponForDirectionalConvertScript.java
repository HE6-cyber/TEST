package com.jd.newnethp.diag.front.center.service.script.sendCoupon;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.common.exchange.rpc.DeductionInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveNewUserRightDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.newuser.dto.NewUserCheckRequirementDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 根据sceneCode调用灌定向转换券的脚本 直接灌券 不参加活动了 相当于活动类型 活动 还有relation都设定好了 activityType
 * 新人判断底数大数据给推，是黑名单，不灌券的，然后实时监听问诊单事件，如果是人医付费定向的问诊单 或者诊后报道的 已支付事件就写入黑名单
 * 新人服务：定向转换券的脚本
 * @author liuxiaoye9
 */
public class FrontFassSendCouponForDirectionalConvertScript extends SingletonScript {

    /**
     * 领取优惠券活动
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 根据活动类型查询活动信息
     */
    @Resource
    private DeductionInfoExportServiceRpc deductionInfoExportServiceRpc;

    /**
     * 试金石
     */
    @Resource
    private GrayscaleService grayscaleService;

    @Resource
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    private static final String DOCTOR_DETAIL_RECENT_REDIS_KEY_PREFIX = "doctor_detail_recent_redis_key_prefix_";
    private static final String CONVERT_COUPON_COUNT_REDIS_KEY_PREFIX = "convert_coupon_count_redis_key_prefix_";

    @Resource
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSendCouponForDirectionalConvertScript->入参为={}", JsonUtil.toJSONString(binding));
        // 判断场景和用户PIN是否为空
        if (Objects.isNull(binding.getVariable("sceneCode")) || Objects.isNull(binding.getVariable("userPin"))|| Objects.isNull(binding.getVariable("sendType"))) {
            logger.error("FrontFassSendCouponForDirectionalConvertScript->没有传sceneCode业务新人场景，不处理！");
            return null;
        }
        String userPin = (String) binding.getVariable("userPin");
        // 获取调用发送的类型
        Integer sendType = (Integer) binding.getVariable("sendType");
        logger.info("FrontFassSendCouponForDirectionalDiagScript->userPin={},sendType:{}",userPin, sendType);
        // 返回结果
        ReceiveNewUserRightDTO receiveNewUserRightDTO = new ReceiveNewUserRightDTO();
        // 默认不弹窗
        receiveNewUserRightDTO.setPopUpFlag(false);
        // 如果是4 {B}浏览医生主页>{C}个 (后端判断是否符合，符合会自动灌券，并返回popUpFlag=true，不符合返回false)
        if(4==sendType){
            String redisKey = DOCTOR_DETAIL_RECENT_REDIS_KEY_PREFIX + userPin;
            Long accessSize = jimRedisService.zCard(redisKey);
            logger.info("FrontFassSendCouponForDirectionalDiagScript->userPin={} accessSize:{}",userPin, accessSize);
            // 判断用户访问是否达到6次
            if(accessSize<6){
                return receiveNewUserRightDTO;
            }
            // 获取用户的最近6次访问时间
            Set<String> accessTimes = jimRedisService.zRange(redisKey, accessSize-6, -1);
            logger.info("DoctorBasicExportImpl-->reportRecentRedisHistory-Time difference between accessTimes={} ", JSONObject.toJSONString(accessTimes));
            // 将 HashSet 转换为 TreeSet（TreeSet 会自动排序）
            TreeSet<String> sortedAccessTimes = new TreeSet<>(accessTimes);
            // 获取最小值和最大值
            String minValue = sortedAccessTimes.first();
            String maxValue = sortedAccessTimes.last();
            long prevTime = Long.parseLong(minValue);
            long currTime = Long.parseLong(maxValue);
            Duration duration = Duration.ofMillis(currTime - prevTime);
            logger.info("DoctorBasicExportImpl-->reportRecentRedisHistory-Time difference between access={} ", duration);
            if(duration.toMinutes()>60){
                logger.info("FrontFassSendCouponForDirectionalConvertScript->duration={}用户访问主页次数虽然6次以上，但是超过60分钟，不发转化券={}",duration, JsonUtil.toJSONString(binding));
                return receiveNewUserRightDTO;
            }
        }

        // 灌真实的优惠券
        // 先根据活动类型查询活动信息
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        Object object =  binding.getVariable("newUserCheckRequirementDTO");
        NewUserCheckRequirementDTO newUserCheckRequirementDTO = JSONObject.parseObject((String) object,NewUserCheckRequirementDTO.class);
        Integer activityType = newUserCheckRequirementDTO.getActivityType();
        if(null == activityType){
            logger.error("FrontFassSendCouponForDirectionalConvertScript->activityType为空，不处理！");
            return receiveNewUserRightDTO;

        }
        activityQueryParam.setActivityType(activityType);
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoExportServiceRpc.getActivityByType(activityQueryParam);
        if(CollectionUtil.isEmpty(activityInfoDTOList)){
            return receiveNewUserRightDTO;
        }
//        // 查询活动优惠券领取详情
//        ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
//        param.setActivityType(activityType);
//        param.setUserPin((String) binding.getVariable("userPin"));
//        List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
//        if (CollectionUtil.isNotEmpty(activityAttendDetails)){
//            return null;
//        }
        // 判断是否领取过超过10个转化券优惠券
        String redisKey = CONVERT_COUPON_COUNT_REDIS_KEY_PREFIX + binding.getVariable("userPin");
        Long accessSize = jimRedisService.zCard(redisKey);
        logger.info("FrontFassSendCouponForDirectionalConvertScript->accessSize={}",accessSize);
        if(accessSize>10){
            logger.error("FrontFassSendCouponForDirectionalConvertScript->判断领取过超过10个转化券优惠券，不灌券了！");
            return receiveNewUserRightDTO;
        }

        ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
        param.setActivityType(activityType);
        param.setUserPin(userPin);
        List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
        // 如果有没过期的优惠券 则不灌券了
        if (CollectionUtil.isNotEmpty(activityAttendDetails)) {
            List<Map<String, Object>> couponInfos = Lists.newArrayListWithCapacity(activityAttendDetails.size());
            // 过滤出发送成功的优惠券
            activityAttendDetails.stream().filter(activityAttendDetail -> (Objects.nonNull(activityAttendDetail.getResultCode())
                            && "999".equals(activityAttendDetail.getResultCode()) && CollectionUtil.isNotEmpty(activityAttendDetail.getResultData())))
                    .forEach(activityAttendDetail -> couponInfos.addAll(activityAttendDetail.getResultData()));
            List<String> couponIdList = new ArrayList<>();
            for (Map<String, Object> map : couponInfos) {
                if((Long)map.get("endTime") > System.currentTimeMillis()){
                    couponIdList.add((String) map.get("couponId"));
                }
            }
            if(CollectionUtil.isNotEmpty(couponIdList)){
                // 查询主站券信息里的状态
                CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
                couponGeneralParam.setCouponIdList(couponIdList);
                UserInfo userInfo = new UserInfo();
                userInfo.setPin(userPin);
                couponGeneralParam.setUserInfo(userInfo);
                logger.info("FrontFassSendCouponForDirectionalConvertScript->查询优惠券状态couponGeneralParam={}", JSONObject.toJSONString(couponGeneralParam));
                List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
                if (CollectionUtil.isNotEmpty(couponGenerals)) {
                    for (CouponGeneral couponGeneral : couponGenerals){
                        int state = couponGeneral.getState();
                        if(!Objects.equals(state,3)&& !Objects.equals(state,4)){
                            logger.info("FrontFassSendCouponForDirectionalConvertScript->initData->userPin={},存在未过期和未使用的优惠券couponGeneral={}",userPin, JSONObject.toJSONString(couponGeneral));
                            return null;
                        }
                    }
                }
            }
        }

        // 根据查到的活动ID领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setActivityType(activityType);
        activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
        activityExecuteParam.setUserPin((String) binding.getVariable("userPin"));
        activityExecuteParam.setActivityId(activityInfoDTOList.get(0).getActivityId());
        logger.info("FrontFassSendCouponForDirectionalConvertScript->activityType={}",activityType);
        ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
        logger.info("FrontFassSendCouponForDirectionalConvertScript->activityResultDTO={}",JsonUtil.toJSONString(activityResultDTO));
        if (activityResultDTO == null || !"200".equals(activityResultDTO.getCode())) {
            logger.error("sendActivityCoupon->优惠券领取失败(可能用户以及领取过),result={}",JsonUtil.toJSONString(activityResultDTO));
            return receiveNewUserRightDTO;
        }

        // 统计每天发了多少券
        String cacheCountKey = "cacheCountKey_"+activityType+"_"+ FrontDateUtil.getStringFromDate(new Date());
        String cacheCount = jimRedisService.get(cacheCountKey);
        logger.info("FrontFassSendCouponForDirectionalConvertScript-cacheCountKey={},->cacheCount={}",cacheCountKey,cacheCount);
        if (StringUtil.isNotEmpty(cacheCount)) {
            cacheCount = String.valueOf(Integer.parseInt(cacheCount)+1);
            jimRedisService.set(cacheCountKey,cacheCount) ;
        }else{
            jimRedisService.setEx(cacheCountKey,"1",30,TimeUnit.DAYS) ;
        }
        // 统计每天通过4个sendType分别发了多少券
        String cacheCountKey1 = "cacheCountKey1_"+activityType+"_"+sendType+"_"+ FrontDateUtil.getStringFromDate(new Date());
        String cacheCount1 = jimRedisService.get(cacheCountKey1);
        logger.info("FrontFassSendCouponForDirectionalConvertScript-cacheCountKey1={},->cacheCount1={}",cacheCountKey1,cacheCount1);
        setJimRedisCount(cacheCountKey1,cacheCount1);

        // 添加当前时间到用户的访问主页时间列表中
        jimRedisService.zadd(redisKey, Instant.now().toEpochMilli(), String.valueOf(Instant.now().toEpochMilli()));
        // 缓存一年过期
        jimRedisService.expire(redisKey, RedisConstant.ONE_YEAR_IN_SECOND);
        receiveNewUserRightDTO.setPopUpFlag(true);
        receiveNewUserRightDTO.setWindowPicUrl("https://img10.360buyimg.com/imagetools/jfs/t1/254893/17/13701/84701/6788d441F4ebc5a8b/c55392d36e806598.png");
        return receiveNewUserRightDTO;
    }

    private void setJimRedisCount(String cacheCountKey1, String cacheCount1) {
        if (StringUtil.isNotEmpty(cacheCount1)) {
            cacheCount1 = String.valueOf(Integer.parseInt(cacheCount1)+1);
            jimRedisService.set(cacheCountKey1,cacheCount1) ;
        }else{
            jimRedisService.setEx(cacheCountKey1,"1",10,TimeUnit.DAYS) ;
        }
    }

}
