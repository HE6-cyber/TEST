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
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.NethpDiagInfoRpc;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.PlusRightsExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserDirectionalDiagServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserQuickDiagServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.DirectionalDiagNewUserDataDTO;
import com.jd.newnethp.diag.review.center.export.dto.QuickDiagNewUserDataDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * 首页弹窗领券(极速新+定向新)
 * @author pengdeman
 */
public class FrontFassSendCouponForHomePageSendCouponAndPopScript extends SingletonScript {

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
    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {
        if (!binding.hasVariable("userPin")) {
            logger.error("FrontFassSendCouponForHomePageSendCouponAndPopScript->userPin is null!");
            return null;
        }
        UmpUtil.getInstance().startAndEnd("ump_FrontFassSendCouponForHomePageSendCouponAndPopScript_count");
        String userPin = (String) binding.getVariable("userPin");
        String PFTID = MDC.get("PFTID");

        List<CompletableFuture<?>> futureList = Lists.newLinkedList();
        // 试金石切量
        CompletableFuture<PageTouchstoneResult> pageTouchstoneFuture = CompletableFuture.supplyAsync(() -> {
            return grayscaleService.pageTouchstone(userPin, "JDHNethpPatient_75798", null, null);
        }, newUserThreadPoolTaskExecutor);
        futureList.add(pageTouchstoneFuture);
        // 是否是极速新人
        CompletableFuture<Boolean> isQuickDiagNewUserFuture = CompletableFuture.supplyAsync(() -> {
            QuickDiagNewUserDataDTO rpcParam = new QuickDiagNewUserDataDTO();
            rpcParam.setUserPin(userPin);
            QuickDiagNewUserDataDTO quickDiagNewUserData = newUserQuickDiagServiceExportRpc.queryNotQuickDiagNewUserInfo("GetNewUserLabelForQuickDiagNewUserScript", rpcParam);
            return Objects.isNull(quickDiagNewUserData) || Objects.isNull(quickDiagNewUserData.getDiagId());
        }, newUserThreadPoolTaskExecutor);
        futureList.add(isQuickDiagNewUserFuture);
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
        // 查询用户已领取的新人券列表
        CompletableFuture<List<String>> receiveCouponFuture = CompletableFuture.supplyAsync(() -> {
            List<String> couponIdList = new ArrayList<>();
            ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
            param.setActivityType(4);
            param.setUserPin(userPin);
            List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
            if (CollectionUtil.isEmpty(activityAttendDetails)) {
                logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->用户未领取极速新人券！！！userPin={}, PFTID={}", userPin, PFTID);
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
        futureList.add(receiveCouponFuture);
        // 查询用户已领取的104定向新人券列表
        CompletableFuture<List<String>> receive104DirectionalCouponFuture = CompletableFuture.supplyAsync(() -> {
            List<String> couponIdList = new ArrayList<>();
            ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
            param.setActivityType(104);
            param.setUserPin(userPin);
            List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
            if (CollectionUtil.isEmpty(activityAttendDetails)) {
                logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->用户未领取104定向新人券！！！userPin={}, PFTID={}", userPin, PFTID);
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
                logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->用户未领取105定向新人券！！！userPin={}, PFTID={}", userPin, PFTID);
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

        Boolean isQuickDiagNewUser = isQuickDiagNewUserFuture.getNow(false);
        Boolean isDirectionalDiagNewUser = isDirectionalDiagNewUserFuture.getNow(false);
        Boolean isPlus = isPlusFuture.getNow(true);
        List<String> receiveFastNewUserCouponIdList = receiveCouponFuture.getNow(new ArrayList<>());
        List<String> receive104DirectionalCouponIdList = receive104DirectionalCouponFuture.getNow(new ArrayList<>());
        List<String> receive105DirectionalCouponIdList = receive105DirectionalCouponFuture.getNow(new ArrayList<>());

        // 是否领取过极速新人券
        boolean isReceiveNewCoupon = false;
        // 是否领取过104定向新人券
        boolean isReceive104DirectionalCoupon = false;
        // 是否领取过105定向新人券
        boolean isReceive105DirectionalCoupon = false;
        // 是否使用过极速新人券
        boolean isUseNewCoupon = false;
        // 是否使用过104定向新人券
        boolean isUse104NewCoupon = false;
        // 是否使用过105定向新人券
        boolean isUse105NewCoupon = false;
        List<CouponGeneral> fastDiagNewUserCouponGenerals = new ArrayList<>();
        List<CouponGeneral> directional104CouponGenerals = new ArrayList<>();
        List<CouponGeneral> directional105CouponGenerals = new ArrayList<>();

        // 合并查询优惠券状态集合
        List<String> receiveCouponIdList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(receiveFastNewUserCouponIdList)) {
            receiveCouponIdList.addAll(receiveFastNewUserCouponIdList);
        }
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
                    if (receiveFastNewUserCouponIdList.contains(couponGeneral.getCouponId())) {
                        fastDiagNewUserCouponGenerals.add(couponGeneral);
                    }
                    if (receive104DirectionalCouponIdList.contains(couponGeneral.getCouponId())) {
                        directional104CouponGenerals.add(couponGeneral);
                    }
                    if (receive105DirectionalCouponIdList.contains(couponGeneral.getCouponId())) {
                        directional105CouponGenerals.add(couponGeneral);
                    }
                }
                logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->用户领取的极速新人券={}, 104定向新人券={}, 105定向新人券={}", JsonUtil.toJSONString(fastDiagNewUserCouponGenerals), JsonUtil.toJSONString(directional104CouponGenerals), JsonUtil.toJSONString(directional105CouponGenerals));
            }
        }

        // 以下代码判断用户是否使用过或者领取过对应活动的券，满足一个则不发放对应的券
        if (CollectionUtil.isNotEmpty(fastDiagNewUserCouponGenerals)) {
            for (CouponGeneral couponGeneral : fastDiagNewUserCouponGenerals) {
                // 标记是否使用过
                if (Objects.equals(couponGeneral.getState(),3)) {
                    isUseNewCoupon = true;
                    break;
                }
                // 标记是否有领取未过期的券
                if (Objects.equals(couponGeneral.getState(),2) && couponGeneral.getEndTime().after(new Date())) {
                    isReceiveNewCoupon = true;
                    break;
                }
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
        logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->判断条件打印：userPin={}, 是否极速新人={}, 是否定向新人={}, 是否plus={}, 是否领取过极速新人券={}, 是否领取过104定向新人券={}, 是否领取过105定向新人券={}, 是否使用过极速新人券={}, 是否使用过104定向新人券={}, 是否使用过105定向新人券={}", userPin, isQuickDiagNewUser, isDirectionalDiagNewUser, isPlus, isReceiveNewCoupon, isReceive104DirectionalCoupon, isReceive105DirectionalCoupon, isUseNewCoupon, isUse104NewCoupon, isUse105NewCoupon);

        // 是否发送极速新人券
        Boolean isSendFastDiagNewUserCoupon = false;
        // 是否发送定向新人券
        Boolean isSendDirectionalNewUserCoupon = false;
        Boolean showFastDiagNewUserLabel = false;
        if (isQuickDiagNewUser && !isPlus && !isReceiveNewCoupon && !isUseNewCoupon) {
            logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->用户为极速新人且不是PLUS用户且没有领取过极速新人券-》发送极速新人券, userPin={}", userPin);
            isSendFastDiagNewUserCoupon = true;
            newUserThreadPoolTaskExecutor.execute(() -> {
                ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
                activityExecuteParam.setActivityType(4);
                activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
                activityExecuteParam.setUserPin(userPin);
                ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
                if (Objects.isNull(activityResultDTO) || !"200".equals(activityResultDTO.getCode())) {
                    logger.error("FrontFassSendCouponForHomePageSendCouponAndPopScript->首页领券逻辑, 领取极速新人优惠券异常，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    Profiler.businessAlarm("UmpCustom_getNewUserLabel_error", "首页领券逻辑, 领取极速新人优惠券异常，入参="+JsonUtil.toJSONString(activityExecuteParam)+", 返回结果="+JsonUtil.toJSONString(activityResultDTO)+", PFTID="+PFTID);
                } else {
                    logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->领取极速新人优惠券成功，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    // 领取成功发送短信
                    Map<String, Object> params = new HashMap<>();
                    params.put("userPin", userPin);
                    vegaService.executeScript("NewUserCouponSendSmsScript", params);
                }
            });
            showFastDiagNewUserLabel = true;
        }
        if (!isPlus && isReceiveNewCoupon) {
            showFastDiagNewUserLabel = true;
        }
        if (isDirectionalDiagNewUser && !isPlus && !isReceive104DirectionalCoupon && !isUse104NewCoupon) {
            logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->用户为104定向新人且不是PLUS用户且没有领取过104定向新人券-》发送104定向新人券, userPin={}", userPin);
            isSendDirectionalNewUserCoupon = true;
            newUserThreadPoolTaskExecutor.execute(() -> {
                ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
                activityExecuteParam.setActivityType(104);
                activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
                activityExecuteParam.setUserPin(userPin);
                ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
                if (Objects.isNull(activityResultDTO) || !"200".equals(activityResultDTO.getCode())) {
                    logger.error("FrontFassSendCouponForHomePageSendCouponAndPopScript->首页领券逻辑, 领取104定向新人优惠券异常，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    Profiler.businessAlarm("UmpCustom_getNewUserLabel_error", "首页领券逻辑, 领取104定向新人优惠券异常，入参="+JsonUtil.toJSONString(activityExecuteParam)+", 返回结果="+JsonUtil.toJSONString(activityResultDTO));
                } else {
                    logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->领取104定向新人优惠券成功，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    // 领取成功发送短信
                    Map<String, Object> params = new HashMap<>();
                    params.put("userPin", userPin);
                    vegaService.executeScript("NewUserCouponSendSmsScript", params);
                }
            });
        }
        if (isDirectionalDiagNewUser && !isPlus && !isReceive105DirectionalCoupon && !isUse105NewCoupon) {
            logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->用户为105定向新人且不是PLUS用户且没有领取过105定向新人券-》发送105定向新人券, userPin={}", userPin);
            isSendDirectionalNewUserCoupon = true;
            newUserThreadPoolTaskExecutor.execute(() -> {
                ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
                activityExecuteParam.setActivityType(105);
                activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
                activityExecuteParam.setUserPin(userPin);
                ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
                if (Objects.isNull(activityResultDTO) || !"200".equals(activityResultDTO.getCode())) {
                    logger.error("FrontFassSendCouponForHomePageSendCouponAndPopScript->首页领券逻辑, 领取105定向新人优惠券异常，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    if (!Objects.equals("400", activityResultDTO.getCode())) {
                        // 400状态码代表已参加过活动，不需要报警
                        Profiler.businessAlarm("UmpCustom_getNewUserLabel_error", "首页领券逻辑, 领取105定向新人优惠券异常，入参="+JsonUtil.toJSONString(activityExecuteParam)+", 返回结果="+JsonUtil.toJSONString(activityResultDTO));
                    }
                } else {
                    logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->领取105定向新人优惠券成功，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                    // 领取成功发送短信
                    Map<String, Object> params = new HashMap<>();
                    params.put("userPin", userPin);
                    vegaService.executeScript("NewUserCouponSendSmsScript", params);
                }
            });
        }
        PageTouchstoneResult pageTouchstoneResult = pageTouchstoneFuture.getNow(null);
        // 返回弹窗信息
        Map<String, Object> result = new HashMap<>();
        result.put("pageTouchstoneResult", pageTouchstoneResult);
        // 互医首页新人券弹窗切逻辑标志字段
        result.put("newUserCouponPopFlag", true);
        result.put("popUpFlag", false);
        result.put("showFastDiagNewUserLabel", showFastDiagNewUserLabel);
        if (isSendFastDiagNewUserCoupon && isSendDirectionalNewUserCoupon) {
            logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->满足发放极速新人和定向新人券场景！userPin={}", userPin);
            result.put("popUpFlag", true);
            result.put("img", "https://img12.360buyimg.com/imagetools/jfs/t1/308682/40/17463/278100/68773efaFf068f2d3/c754cbd54af1a259.png");
            result.put("jumpUrl", "https://pro.m.jd.com/mall/active/4XbDAHo6xidb8c7TDU3N7zzpfeqP/index.html?babelChannel=ttt1");
            result.put("popType", "1");
        } else if (isSendFastDiagNewUserCoupon) {
            logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->满足发放极速新人券场景！userPin={}", userPin);
            result.put("popUpFlag", true);
            result.put("img", "https://img13.360buyimg.com/imagetools/jfs/t1/288582/32/11520/242922/6846d2ebFc2ad9090/4b1f65f69dcc260d.png");
            result.put("jumpUrl", "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&saveSession=true&sourceId=1&pageFrom=NewHomeJisu");
            result.put("popType", "2");
        } else if (isSendDirectionalNewUserCoupon) {
            logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->满足发放定向新人券场景！userPin={}", userPin);
            result.put("popUpFlag", true);
            result.put("img", "https://img11.360buyimg.com/imagetools/jfs/t1/313880/12/17637/240730/68773e68F21ea35ac/515fe9328da94517.png");
            result.put("jumpUrl", "https://pro.m.jd.com/mall/active/3ucGK2X4e7nrcadAqrqJsrE6nznQ/index.html");
            result.put("popType", "3");
        } else {
            logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->不满足弹窗场景！userPin={}", userPin);
        }

        logger.info("FrontFassSendCouponForHomePageSendCouponAndPopScript->首页领券逻辑结束, userPin={}, 返回结果={}", userPin, JsonUtil.toJSONString(result));
        return result;
    }
}
