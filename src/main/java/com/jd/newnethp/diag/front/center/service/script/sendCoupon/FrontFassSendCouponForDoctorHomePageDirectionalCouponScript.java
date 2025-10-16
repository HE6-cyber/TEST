package com.jd.newnethp.diag.front.center.service.script.sendCoupon;

import com.google.common.collect.Lists;
import com.jd.health.management.platform.employee.export.dto.ExpectPlusBeneficialRemainDTO;
import com.jd.health.management.platform.employee.export.param.PlusRightsParam;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.PlusRightsExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserDirectionalDiagServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserQuickDiagServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.DirectionalDiagNewUserDataDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * 医生主页发送定向新人券并弹窗
 * @author pengdeman
 */
public class FrontFassSendCouponForDoctorHomePageDirectionalCouponScript extends SingletonScript {

    @Autowired
    private ExecutorService newUserThreadPoolTaskExecutor;
    @Autowired
    private NewUserQuickDiagServiceExportRpc newUserQuickDiagServiceExportRpc;
    @Autowired
    private PlusRightsExportServiceRpc plusRightsExportServiceRpc;
    @Autowired
    private DeductionInfoRpc deductionInfoRpc;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private NewUserDirectionalDiagServiceExportRpc newUserDirectionalDiagServiceExportRpc;
    @Autowired
    private NethpDiagInfoRpc nethpDiagInfoRpc;
    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        if (!binding.hasVariable("userPin")) {
            logger.error("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->userPin is null!");
            return null;
        }
        String userPin = (String) binding.getVariable("userPin");
        logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->进入医生主页发定向新人券脚本 ,userPin={}", userPin);
        String PFTID = MDC.get("PFTID");

        List<CompletableFuture<?>> futureList = Lists.newLinkedList();
        // 是否定向新人
        CompletableFuture<Boolean> isDirectionalDiagNewUserFuture = CompletableFuture.supplyAsync(() -> {
            DirectionalDiagNewUserDataDTO rpcParam = new DirectionalDiagNewUserDataDTO();
            rpcParam.setUserPin(userPin);
            DirectionalDiagNewUserDataDTO directionalDiagNewUserData = newUserDirectionalDiagServiceExportRpc.queryDirectionalDiagInfoByUserPin(rpcParam);
            return Objects.isNull(directionalDiagNewUserData) || Objects.isNull(directionalDiagNewUserData.getDiagId());
        }, newUserThreadPoolTaskExecutor);
        futureList.add(isDirectionalDiagNewUserFuture);
        // 是否是plus用户
        CompletableFuture<Boolean> isPlusFuture = CompletableFuture.supplyAsync(() -> {
            PlusRightsParam param = new PlusRightsParam();
            param.setUserPin(userPin);
            param.setIsQueryVirtualRight(true);
            ExpectPlusBeneficialRemainDTO remainDTO = plusRightsExportServiceRpc.queryExpectPlusRightsRemain(param);
            return  Objects.nonNull(remainDTO) && Objects.nonNull(remainDTO.getTotalCount()) && remainDTO.getTotalCount() > 0;
        }, newUserThreadPoolTaskExecutor);
        futureList.add(isPlusFuture);
        // 查询用户已领取的104定向新人券列表
        CompletableFuture<List<String>> receive104DirectionalCouponFuture = CompletableFuture.supplyAsync(() -> {
            List<String> couponIdList = new ArrayList<>();
            ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
            param.setActivityType(104);
            param.setUserPin(userPin);
            List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
            if (CollectionUtil.isEmpty(activityAttendDetails)) {
                logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->用户未领取104定向新人券！！！userPin={}, PFTID={}", userPin, PFTID);
                return couponIdList;
            }
            List<Map<String, Object>> couponInfos = Lists.newArrayListWithCapacity(activityAttendDetails.size());
            // 过滤出发送成功的优惠券
            activityAttendDetails.stream().filter(activityAttendDetail -> (Objects.nonNull(activityAttendDetail.getResultCode())
                            && "999".equals(activityAttendDetail.getResultCode()) && CollectionUtil.isNotEmpty(activityAttendDetail.getResultData())))
                    .forEach(activityAttendDetail -> couponInfos.addAll(activityAttendDetail.getResultData()));
            for (Map<String, Object> map : couponInfos) {
                couponIdList.add((String) map.get("couponId"));
            }
            return couponIdList;
        }, newUserThreadPoolTaskExecutor);
        futureList.add(receive104DirectionalCouponFuture);
        // 查询用户已领取的105定向新人券列表
        CompletableFuture<List<String>> receive105DirectionalCouponFuture = CompletableFuture.supplyAsync(() -> {
            List<String> couponIdList = new ArrayList<>();
            ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
            param.setActivityType(105);
            param.setUserPin(userPin);
            List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
            if (CollectionUtil.isEmpty(activityAttendDetails)) {
                logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->用户未领取105定向新人券！！！userPin={}, PFTID={}", userPin, PFTID);
                return couponIdList;
            }
            List<Map<String, Object>> couponInfos = Lists.newArrayListWithCapacity(activityAttendDetails.size());
            // 过滤出发送成功的优惠券
            activityAttendDetails.stream().filter(activityAttendDetail -> (Objects.nonNull(activityAttendDetail.getResultCode())
                            && "999".equals(activityAttendDetail.getResultCode()) && CollectionUtil.isNotEmpty(activityAttendDetail.getResultData())))
                    .forEach(activityAttendDetail -> couponInfos.addAll(activityAttendDetail.getResultData()));
            for (Map<String, Object> map : couponInfos) {
                couponIdList.add((String) map.get("couponId"));
            }
            return couponIdList;
        }, newUserThreadPoolTaskExecutor);
        futureList.add(receive105DirectionalCouponFuture);
        // 获取并行执行结果
        CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();

        Boolean isDirectionalDiagNewUser = isDirectionalDiagNewUserFuture.getNow(false);
        Boolean isPlus = isPlusFuture.getNow(true);
        List<String> receive104DirectionalCouponIdList = receive104DirectionalCouponFuture.getNow(new ArrayList<>());
        List<String> receive105DirectionalCouponIdList = receive105DirectionalCouponFuture.getNow(new ArrayList<>());

        // 是否领取过104定向新人券
        boolean isReceive104DirectionalCoupon = false;
        // 是否领取过105定向新人券
        boolean isReceive105DirectionalCoupon = false;
        // 是否使用过104定向新人券
        boolean isUse104NewCoupon = false;
        // 是否使用过105定向新人券
        boolean isUse105NewCoupon = false;
        List<CouponGeneral> fastDiagNewUserCouponGenerals = new ArrayList<>();
        List<CouponGeneral> directional104CouponGenerals = new ArrayList<>();
        List<CouponGeneral> directional105CouponGenerals = new ArrayList<>();

        // 合并查询优惠券状态集合
        List<String> receiveCouponIdList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(receive104DirectionalCouponIdList)) {
            receiveCouponIdList.addAll(receive104DirectionalCouponIdList);
        }
        if (CollectionUtil.isNotEmpty(receive105DirectionalCouponIdList)) {
            receiveCouponIdList.addAll(receive105DirectionalCouponIdList);
        }
        if (CollectionUtil.isNotEmpty(receiveCouponIdList)) {
            // 查询主站券信息里的状态
            CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
            couponGeneralParam.setCouponIdList(receiveCouponIdList);
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(userPin);
            couponGeneralParam.setUserInfo(userInfo);
            List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
            if (CollectionUtil.isNotEmpty(couponGenerals)) {
                for (CouponGeneral couponGeneral : couponGenerals){
                    if (receive104DirectionalCouponIdList.contains(couponGeneral.getCouponId())) {
                        directional104CouponGenerals.add(couponGeneral);
                    }
                    if (receive105DirectionalCouponIdList.contains(couponGeneral.getCouponId())) {
                        directional105CouponGenerals.add(couponGeneral);
                    }
                }
                logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->用户领取的极速新人券={}, 104定向新人券={}, 105定向新人券={}", JsonUtil.toJSONString(fastDiagNewUserCouponGenerals), JsonUtil.toJSONString(directional104CouponGenerals), JsonUtil.toJSONString(directional105CouponGenerals));
            }
        }

        if (CollectionUtil.isNotEmpty(directional104CouponGenerals)) {
            for (CouponGeneral couponGeneral : directional104CouponGenerals) {
                // 标记是否使用过
                if (Objects.equals(couponGeneral.getState(),3)) {
                    isUse104NewCoupon = true;
                    break;
                }
                // 标记是否有领取未过期的券
                if (Objects.equals(couponGeneral.getState(),2) && couponGeneral.getEndTime().after(new Date())) {
                    isReceive104DirectionalCoupon = true;
                    break;
                }
            }
        }
        if (CollectionUtil.isNotEmpty(directional105CouponGenerals)) {
            for (CouponGeneral couponGeneral : directional105CouponGenerals) {
                // 标记是否使用过
                if (Objects.equals(couponGeneral.getState(),3)) {
                    isUse105NewCoupon = true;
                    break;
                }
                // 标记是否有领取未过期的券
                if (Objects.equals(couponGeneral.getState(),2) && couponGeneral.getEndTime().after(new Date())) {
                    isReceive105DirectionalCoupon = true;
                    break;
                }
            }
        }
        logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->判断条件打印：userPin={}, 是否定向新人={}, 是否plus={}, 是否领取过104定向新人券={}, 是否领取过105定向新人券={}, 是否使用过104定向新人券={}, 是否使用过105定向新人券={}", userPin, isDirectionalDiagNewUser, isPlus, isReceive104DirectionalCoupon, isReceive105DirectionalCoupon, isUse104NewCoupon, isUse105NewCoupon);

        // 是否发送定向新人券
        Boolean isSendDirectionalNewUserCoupon = false;
        if (isDirectionalDiagNewUser && !isPlus && !isUse104NewCoupon && !isReceive104DirectionalCoupon ) {
            logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->用户为104定向新人 && 不是PLUS用户 && 没有使用过104定向新人券 && 没有领取过104定向新人券-》发送104定向新人券, userPin={}", userPin);
            isSendDirectionalNewUserCoupon = true;
            newUserThreadPoolTaskExecutor.execute(() -> {
                ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
                activityExecuteParam.setActivityType(104);
                activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
                activityExecuteParam.setUserPin(userPin);
                ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
                if (Objects.isNull(activityResultDTO) || !"200".equals(activityResultDTO.getCode())) {
                    logger.error("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->医生主页领券逻辑, 领取104定向新人优惠券异常，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    Profiler.businessAlarm("UmpCustom_getNewUserLabel_error", "医生主页领券逻辑, 领取104定向新人优惠券异常，入参="+JsonUtil.toJSONString(activityExecuteParam)+", 返回结果="+JsonUtil.toJSONString(activityResultDTO));
                } else {
                    logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->领取104定向新人优惠券成功，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    // 领取成功发送短信
                    Map<String, Object> params = new HashMap<>();
                    params.put("userPin", userPin);
                    vegaService.executeScript("NewUserCouponSendSmsScript", params);
                }
            });
        }
        if (isDirectionalDiagNewUser && !isPlus && !isUse105NewCoupon && !isReceive105DirectionalCoupon) {
            logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->用户为105定向新人 && 不是PLUS用户 && 没有使用过105定向新人券 && 没有领取过105定向新人券-》发送105定向新人券, userPin={}", userPin);
            isSendDirectionalNewUserCoupon = true;
            newUserThreadPoolTaskExecutor.execute(() -> {
                ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
                activityExecuteParam.setActivityType(105);
                activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
                activityExecuteParam.setUserPin(userPin);
                ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
                if (Objects.isNull(activityResultDTO) || !"200".equals(activityResultDTO.getCode())) {
                    logger.error("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->医生主页领券逻辑, 领取105定向新人优惠券异常，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    Profiler.businessAlarm("UmpCustom_getNewUserLabel_error", "医生主页领券逻辑, 领取105定向新人优惠券异常，入参="+JsonUtil.toJSONString(activityExecuteParam)+", 返回结果="+JsonUtil.toJSONString(activityResultDTO));
                } else {
                    logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->领取105定向新人优惠券成功，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    // 领取成功发送短信
                    Map<String, Object> params = new HashMap<>();
                    params.put("userPin", userPin);
                    vegaService.executeScript("NewUserCouponSendSmsScript", params);
                }
            });
        }

        // 返回弹窗信息
        Map<String, Object> result = new HashMap<>();
        result.put("popUpFlag", false);
        if (isSendDirectionalNewUserCoupon && !Objects.equals("hyonline867", userPin)
                && !Objects.equals("hyonline866", userPin) && !Objects.equals("hyonline864", userPin)
                && !Objects.equals("hyonline863", userPin) && !Objects.equals("hyonline608", userPin)) {
            logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->满足发放定向新人券场景！userPin={}", userPin);
            result.put("popUpFlag", true);
            result.put("img", "https://img12.360buyimg.com/imagetools/jfs/t1/309473/30/17246/87757/68773d6aF7058f073/8c2d03c5beeca2c7.png");
            result.put("jumpUrl", "https://pro.m.jd.com/mall/active/3ucGK2X4e7nrcadAqrqJsrE6nznQ/index.html");
        } else {
            logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->不满足弹窗场景！userPin={}", userPin);
        }

        logger.info("FrontFassSendCouponForDoctorHomePageDirectionalCouponScript->医生主页领券逻辑结束, userPin={}, 返回结果={}", userPin, JsonUtil.toJSONString(result));
        return result;

    }
}
