package com.jd.newnethp.diag.front.center.service.newuser.impl.script;

import com.alibaba.fastjson.JSONObject;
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
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.PlusRightsExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserQuickDiagServiceExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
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
 * 获取极速新人标签+满足规则领新人券
 * @author pengdeman
 */
public class GetNewUserLabelForQuickDiagNewUserScript extends SingletonScript {

    @Autowired
    private NewUserQuickDiagServiceExportRpc newUserQuickDiagServiceExportRpc;
    @Autowired
    private PlusRightsExportServiceRpc plusRightsExportServiceRpc;
    @Autowired
    private DeductionInfoRpc deductionInfoRpc;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private ExecutorService newUserThreadPoolTaskExecutor;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        if (!binding.hasVariable("bodyJson")) {
            logger.error("GetNewUserLabelForQuickDiagNewUserScript->脚本入参为空！！！");
            return null;
        }
        String PFTID = MDC.get("PFTID");
        JSONObject bodyJson = (JSONObject) binding.getVariable("bodyJson");
        String userPin = bodyJson.getString("userPin");
        String sourcePage = bodyJson.getString("sourcePage");
        logger.info("GetNewUserLabelForQuickDiagNewUserScript->userPin={},sourcePage={}", userPin, sourcePage);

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
        // 是否是plus用户
        CompletableFuture<Boolean> isPlusFuture = CompletableFuture.supplyAsync(() -> {
            try {
                PlusRightsParam param = new PlusRightsParam();
                param.setUserPin(userPin);
                param.setIsQueryVirtualRight(true);
                ExpectPlusBeneficialRemainDTO remainDTO = plusRightsExportServiceRpc.queryExpectPlusRightsRemain(param);
                return Objects.nonNull(remainDTO) && Objects.nonNull(remainDTO.getTotalCount()) && remainDTO.getTotalCount() > 0;
            } catch (Exception e) {
                logger.error("GetNewUserLabelForQuickDiagNewUserScript->查询plus权益异常！", e);
            }
            return false;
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
                logger.info("GetNewUserLabelForQuickDiagNewUserScript->用户未领取新人券！！！userPin={}, PFTID={}", userPin, PFTID);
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
        // 获取并行执行结果
        CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();

        PageTouchstoneResult pageTouchstoneResult = pageTouchstoneFuture.getNow(null);
        if (Objects.isNull(pageTouchstoneResult) || Objects.isNull(pageTouchstoneResult.getGrayscaleResultString()) || !Objects.equals("new1", pageTouchstoneResult.getGrayscaleResultString())) {
            logger.error("GetNewUserLabelForQuickDiagNewUserScript->试金石没有命中新桶！userPin={}", userPin);
            Map<String, Object> labelInfo = new HashMap<>();
            labelInfo.put("pageTouchstoneResult", pageTouchstoneResult);
            return labelInfo;
        }

        Boolean isQuickDiagNewUser = isQuickDiagNewUserFuture.getNow(false);
        Boolean isPlus = isPlusFuture.getNow(true);
        List<String> receiveCouponIdList = receiveCouponFuture.getNow(new ArrayList<>());

        // 是否使用过极速新人券
        boolean isUseNewCoupon = false;
        // 是否领取过极速新人券
        boolean haveNotUseNewCoupon = false;
        // 判断账户下有没有极速新人券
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
                    if (Objects.equals(3, couponGeneral.getState())) {
                        logger.info("GetNewUserLabelForQuickDiagNewUserScript->用户已经使用过极速新人券了！！！userPin={}, couponGeneral={}", userPin, JsonUtil.toJSONString(couponGeneral));
                        isUseNewCoupon = true;
                        break;
                    }
                    if (Objects.equals(2, couponGeneral.getState()) && couponGeneral.getEndTime().after(new Date())) {
                        logger.info("GetNewUserLabelForQuickDiagNewUserScript->用户账户存在未使用的极速新人券！！！userPin={}, couponGeneral={}", userPin, JsonUtil.toJSONString(couponGeneral));
                        haveNotUseNewCoupon = true;
                        break;
                    }
                }
            }
        }
        logger.info("GetNewUserLabelForQuickDiagNewUserScript->判断条件打印：userPin={}, 是否极速新人={}, 是否plus={}, 是否使用过新人券={}, 是否有未使用的新人券={}", userPin, isQuickDiagNewUser, isPlus, isUseNewCoupon, haveNotUseNewCoupon);

        if (isQuickDiagNewUser && !isPlus && !haveNotUseNewCoupon && !isUseNewCoupon) {
            logger.info("GetNewUserLabelForQuickDiagNewUserScript->用户为极速新人 & 不是PLUS用户 & 账户没有领取但未使用的新人券 & 未使用过新人券-》无感发券+展示标识, userPin={}", userPin);
            // 首页极速新人标签不发券，通过首页弹层发券
            if (!Objects.equals("home", sourcePage)) {
                newUserThreadPoolTaskExecutor.execute(() -> {
                    ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
                    activityExecuteParam.setActivityType(4);
                    activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
                    activityExecuteParam.setUserPin(userPin);
                    ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);
                    if (Objects.isNull(activityResultDTO) || !"200".equals(activityResultDTO.getCode())) {
                        logger.error("GetNewUserLabelForQuickDiagNewUserScript->获取新人标签,领取新人优惠券异常，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                        if (!"600".equals(activityResultDTO.getCode())) {
                            // 600状态码代表一定时间内多次领券造成的抢锁失败，这种情况代表已经有领券操作在执行，属于正常情况，不报警
                            Profiler.businessAlarm("UmpCustom_getNewUserLabel_error", "获取新人标签,领取新人优惠券异常，, PFTID="+PFTID+" 入参="+JsonUtil.toJSONString(activityExecuteParam)+", 返回结果="+JsonUtil.toJSONString(activityResultDTO));
                        }
                    } else {
                        logger.info("GetNewUserLabelForQuickDiagNewUserScript->获取新人标签,领取新人优惠券成功，入参={}, 返回结果={}, PFTID={}", JsonUtil.toJSONString(activityExecuteParam), JsonUtil.toJSONString(activityResultDTO), PFTID);
                        // 领取成功发送短信
                        Map<String, Object> params = new HashMap<>();
                        params.put("userPin", userPin);
                        vegaService.executeScript("NewUserCouponSendSmsScript", params);
                    }
                });
            }
            return buildNewLabel(sourcePage, pageTouchstoneResult);
        }

        if (!isPlus && haveNotUseNewCoupon) {
            logger.info("GetNewUserLabelForQuickDiagNewUserScript->用户已有新人券且未使用新人券-》展示标识, userPin={}", userPin);
            return buildNewLabel(sourcePage, pageTouchstoneResult);
        }

        // 测试pin返回mock数据
//        if (Objects.equals("铸剑书生", userPin)) {
//            Map<String, Object> mock = buildNewLabel(sourcePage, pageTouchstoneResult);
//            logger.info("GetNewUserLabelForQuickDiagNewUserScript->测试pin返回mock数据, userPin={}, mock={}", userPin, JsonUtil.toJSONString(mock));
//            return mock;
//        }
        return null;
    }

    private Map<String, Object> buildNewLabel(String sourcePage, PageTouchstoneResult pageTouchstoneResult) {
        Map<String, Object> labelInfo = new HashMap<>();
        labelInfo.put("pageTouchstoneResult", pageTouchstoneResult);
        labelInfo.put("labelCode", "fastDiagNewUser");
        if (Objects.equals(sourcePage, "rxDetail")) {
            labelInfo.put("labelUrl", "https://img10.360buyimg.com/imagetools/jfs/t1/310006/5/778/4506/682450a0F14fe3b58/4e07541333493b1c.png");
            labelInfo.put("labelText", "立减10");
        } else if (Objects.equals(sourcePage, "orderDetail")) {
            labelInfo.put("labelUrl", "https://img10.360buyimg.com/imagetools/jfs/t1/310006/5/778/4506/682450a0F14fe3b58/4e07541333493b1c.png");
            labelInfo.put("labelText", "");
        } else if (Objects.equals(sourcePage, "oneToTwo")) {
            labelInfo.put("labelUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/315665/23/145/5099/6821c33fF20de62bb/30606e641ed8b787.png");
            labelInfo.put("labelText", "新人立减10");
        } else if (Objects.equals(sourcePage, "im")) {
            labelInfo.put("labelUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/315665/23/145/5099/6821c33fF20de62bb/30606e641ed8b787.png");
            labelInfo.put("labelText", "新人立减10");
        } else if (Objects.equals(sourcePage, "jdSiteSearchTopCard")) {
            labelInfo.put("labelUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/315665/23/145/5099/6821c33fF20de62bb/30606e641ed8b787.png");
            labelInfo.put("labelText", "新人立减10");
        } else if (Objects.equals(sourcePage, "preInquiry")) {
            labelInfo.put("labelUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/317268/14/574/4230/68245176F1c418241/94db9a359f369745.png");
            labelInfo.put("labelText", "已抵10");
        } else if (Objects.equals(sourcePage, "home")) {
            labelInfo.put("labelUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/315665/23/145/5099/6821c33fF20de62bb/30606e641ed8b787.png");
            labelInfo.put("labelText", "新人立减10");
        }
        return labelInfo;
    }
}
