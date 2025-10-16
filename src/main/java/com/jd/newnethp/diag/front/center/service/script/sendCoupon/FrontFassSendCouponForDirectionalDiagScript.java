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
import com.jd.newnethp.diag.front.center.service.newuser.dto.NewUserCheckRequirementDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 根据sceneCode调用灌定向优惠券的脚本 直接灌券 不参加活动了 相当于活动类型 活动 还有relation都设定好了 activityType
 * 新人判断底数大数据给推，是黑名单，不灌券的，然后实时监听问诊单事件，如果是人医付费定向的问诊单 或者诊后报道的 已支付事件就写入黑名单
 * 新人服务：定向问诊发券的脚本
 * @author liuxiaoye9
 */
public class FrontFassSendCouponForDirectionalDiagScript extends SingletonScript {

    /**
     * 领取优惠券活动
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 缓存
     */
    @Resource
    private JimRedisService jimRedisService;

    /**
     * 根据活动类型查询活动信息
     */
    @Resource
    private DeductionInfoExportServiceRpc deductionInfoExportServiceRpc;

    @Resource
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Autowired
    private VegaService vegaService;

    private static final String DIRECTION_COUPON_COUNT_REDIS_KEY_PREFIX = "direction_coupon_count_redis_key_prefix_";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSendCouponForDirectionalDiagScript->入参为={}", JsonUtil.toJSONString(binding));
        // 判断场景和用户PIN是否为空
        if (Objects.isNull(binding.getVariable("sceneCode")) || Objects.isNull(binding.getVariable("userPin"))) {
            logger.error("FrontFassSendCouponForDirectionalDiagScript->没有传sceneCode业务新人场景，不处理！");
            return null;
        }
        String userPin = (String) binding.getVariable("userPin");
        // 先根据活动类型查询活动信息
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        Object object =  binding.getVariable("newUserCheckRequirementDTO");
        NewUserCheckRequirementDTO newUserCheckRequirementDTO = JSONObject.parseObject((String) object,NewUserCheckRequirementDTO.class);
        Integer activityType = newUserCheckRequirementDTO.getActivityType();
        List<Integer> activityTypeList = newUserCheckRequirementDTO.getActivityTypeList();
        if(null == activityType && CollectionUtil.isEmpty(activityTypeList)){
            logger.error("FrontFassSendCouponForDirectionalDiagScript->activityType或者activityTypeList为空，不处理！");
            return null;
        }
        // 返回结果
        ActivityResultDTO activityResultDTO = new ActivityResultDTO();
        // 判断是单活动类型发送，还是多活动类型发送
        if(CollectionUtil.isNotEmpty(activityTypeList)){
            for (Integer activityType1 : activityTypeList){
                activityResultDTO =getActivityByTypeAndExecuteMarketingActivity(activityQueryParam,activityType1,userPin);
            }
        }else{
            activityResultDTO = getActivityByTypeAndExecuteMarketingActivity(activityQueryParam,activityType,userPin);
        }
        return activityResultDTO;
    }

    /**
     * 根据活动类型和用户Pin码执行营销活动并获取结果。
     * @param activityQueryParam 活动查询参数对象
     * @param activityType 活动类型
     * @param userPin 用户Pin码
     * @return 营销活动执行结果DTO对象，若执行失败则返回null
     */
    private ActivityResultDTO getActivityByTypeAndExecuteMarketingActivity(ActivityQueryParam activityQueryParam, Integer activityType,String userPin) {
        activityQueryParam.setActivityType(activityType);
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoExportServiceRpc.getActivityByType(activityQueryParam);
        if(CollectionUtil.isEmpty(activityInfoDTOList)){
            return null;
        }
        // 查询活动优惠券领取详情
        String cacheKey = "haveOnTimeActivityAttendDetails"+userPin;
        String haveOnTimeActivityAttendDetailsCache = jimRedisService.get(cacheKey);
        if (StringUtil.isNotEmpty(haveOnTimeActivityAttendDetailsCache)) {
            logger.info("FrontFassSendCouponForDirectionalDiagScript->existActivityCouponFuture->命中有新人优惠券缓存，直接返回，userpin={}", userPin);
            return null;
        }
        // 判断是否领取过超过10个优惠券
        String redisKey = DIRECTION_COUPON_COUNT_REDIS_KEY_PREFIX + userPin;
        Long accessSize = jimRedisService.zCard(redisKey);
        logger.info("FrontFassSendCouponForDirectionalDiagScript->accessSize={}",accessSize);
        if(accessSize>10){
            logger.error("FrontFassSendCouponForDirectionalDiagScript->判断领取过超过10个优惠券，不灌券了！");
            return null;
        }
        ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
        param.setActivityType(activityType);
        param.setUserPin(userPin);
        List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
        // 如果有没过期的优惠券 则不灌券了
        if (CollectionUtil.isNotEmpty(activityAttendDetails)){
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
//            if(CollectionUtil.isNotEmpty(couponIdList)) {
                // 查询主站券信息里的状态
                CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
                couponGeneralParam.setCouponIdList(couponIdList);
                UserInfo userInfo = new UserInfo();
                userInfo.setPin(userPin);
                couponGeneralParam.setUserInfo(userInfo);
                logger.info("FrontFassSendCouponForDirectionalDiagScript->查询优惠券状态couponGeneralParam={}", JSONObject.toJSONString(couponGeneralParam));
                List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
                if (CollectionUtil.isNotEmpty(couponGenerals)) {
                    for (CouponGeneral couponGeneral : couponGenerals) {
                        int state = couponGeneral.getState();
                        if (!Objects.equals(state, 3) && !Objects.equals(state, 4)) {
                            logger.info("FrontFassSendCouponForDirectionalDiagScript->initData->存在未过期和未使用的优惠券couponGeneral={}", JSONObject.toJSONString(couponGeneral));
                            return null;
                        }
                    }
                } else {
                    return null;
                }
//            }
        }
        // 根据查到的活动ID领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setActivityType(activityType);
        activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
        activityExecuteParam.setUserPin(userPin);
        activityExecuteParam.setActivityId(activityInfoDTOList.get(0).getActivityId());
        logger.info("FrontFassSendCouponForDirectionalDiagScript->activityType={}",activityType);
        ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
        logger.info("FrontFassSendCouponForDirectionalDiagScript->activityResultDTO={}",JsonUtil.toJSONString(activityResultDTO));
        if (activityResultDTO == null || !"200".equals(activityResultDTO.getCode())) {
            logger.error("FrontFassSendCouponForDirectionalDiagScript->优惠券领取失败(可能用户以及领取过),result={}",JsonUtil.toJSONString(activityResultDTO));
            return null;
        } else {
            logger.info("FrontFassSendCouponForDirectionalDiagScript->定向新人券领取成功！userPin={}", userPin);
            // 领取成功发送短信
            Map<String, Object> params = new HashMap<>();
            params.put("userPin", userPin);
            vegaService.executeScript("NewUserCouponSendSmsScript", params);
        }
        // 统计每天发了多少券
        String cacheCountKey = "cacheCountKey_"+activityType+"_"+ FrontDateUtil.getStringFromDate(new Date());
        String cacheCount = jimRedisService.get(cacheCountKey);
        logger.info("FrontFassSendCouponForDirectionalDiagScript-cacheCountKey={},->cacheCount={}",cacheCountKey,cacheCount);
        if (StringUtil.isNotEmpty(cacheCount)) {
            jimRedisService.incBy(cacheCountKey,1L);
        }else{
            jimRedisService.setEx(cacheCountKey,"1",15,TimeUnit.DAYS) ;
        }

        try{
            // 统计发送成功的PIN和attendId
            if(StringUtil.isNotEmpty(cacheCount)){
                int num = Integer.parseInt(cacheCount) / 100;
                String cacheNumListUserPinKey = "cacheListUserPinKey_"+activityType+"_"+num+ "_"+FrontDateUtil.getStringFromDate(new Date());
                String cacheNumListAttendIdKey = "cacheListAttendIdKey_"+activityType+"_"+num+ "_"+FrontDateUtil.getStringFromDate(new Date());
                String cacheNumListUserPinListStr = jimRedisService.get(cacheNumListUserPinKey);
                String cacheNumListAttendIdListStr = jimRedisService.get(cacheNumListAttendIdKey);
                if(StringUtil.isNotEmpty(cacheNumListUserPinListStr)){
                    List<String> cacheNumListUserPinList = JsonUtil.parseArray(cacheNumListUserPinListStr, String.class);
                    cacheNumListUserPinList.add(userPin);
                    jimRedisService.setEx(cacheNumListUserPinKey,JSONObject.toJSONString(cacheNumListUserPinList),3,TimeUnit.DAYS) ;
                    List<Long> cacheNumListAttendIdList = JsonUtil.parseArray(cacheNumListAttendIdListStr, Long.class);
                    cacheNumListAttendIdList.add(activityResultDTO.getActivityAttendId());
                    jimRedisService.setEx(cacheNumListAttendIdKey,JSONObject.toJSONString(cacheNumListAttendIdList),3,TimeUnit.DAYS) ;
                }else{
                    List<String> userPinList = new ArrayList<>();
                    userPinList.add(userPin);
                    jimRedisService.setEx(cacheNumListUserPinKey,JSONObject.toJSONString(userPinList),3,TimeUnit.DAYS) ;
                    List<Long> AttendIdList = new ArrayList<>();
                    AttendIdList.add(activityResultDTO.getActivityAttendId());
                    jimRedisService.setEx(cacheNumListAttendIdKey,JSONObject.toJSONString(AttendIdList),3,TimeUnit.DAYS) ;
                }
            }
            // 判断用户PIN是否有重复发送的
            String cacheUserCountKey = "cacheUserCountKey_"+activityType+"_"+userPin+ "_"+FrontDateUtil.getStringFromDate(new Date());
            String cacheUserCount = jimRedisService.get(cacheUserCountKey);
            logger.info("FrontFassSendCouponForDirectionalDiagScript-cacheUserCountKey={},->cacheUserCount={}",cacheUserCountKey,cacheUserCount);
            if (StringUtil.isNotEmpty(cacheUserCount)) {
                logger.warn("FrontFassSendCouponForDirectionalDiagScript-cacheUserCountKey={},发送重复了",cacheUserCountKey);
            }else{
                jimRedisService.setEx(cacheUserCountKey,"1",4,TimeUnit.DAYS) ;
            }
        } catch (Exception e) {
            logger.info("FrontFassSendCouponForDirectionalDiagScript-> has error", e);
        }
        // 添加当前时间到用户的访问主页时间列表中
        jimRedisService.zadd(redisKey, Instant.now().toEpochMilli(), String.valueOf(Instant.now().toEpochMilli()));
        // 缓存一天过期
        jimRedisService.expire(redisKey, RedisConstant.ONE_YEAR_IN_SECOND);
        return activityResultDTO;
    }

}
