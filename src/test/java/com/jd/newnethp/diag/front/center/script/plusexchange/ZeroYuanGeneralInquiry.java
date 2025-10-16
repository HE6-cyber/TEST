package com.jd.newnethp.diag.front.center.script.plusexchange;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.newnethp.diag.common.exchange.rpc.BeneficialJdPlusRpc;
import com.jd.newnethp.diag.common.exchange.service.activity.ActivityInfoService;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 预问诊提单卡片下单环节，0元普通医生卡片升级京东医生服务处理脚本
 * 接口文档：https://joyspace.jd.com/pages/pRGqpGVvVnm4zZBMPVJB
 * 1、入参pin和skuId非空强校验
 * 2、入参skuId必须为普通医生skuId，预发：9074347 生产：9071344
 * 3、必须配置了不同场景对应升级目标的京东医生服务skuId，ducc配置：plus_exchange_jd_doctor_sku_id
 * 4、用户必须有puls免费问诊权益
 * 5、通过升级目标的京东医生服务skuId查询是否参与了plus兑换活动，必须有参与的活动，并且活动的优惠券是可用的
 * @author pengdeman
 * @date 2023-05-22 17：45
 */
@Deprecated
public class ZeroYuanGeneralInquiry extends SingletonScript {

    @Autowired
    BeneficialJdPlusRpc beneficialJdPlusRpc;
    @Autowired
    CouponInfoService couponInfoService;
    @Autowired
    ActivityInfoService activityInfoService;
    @Autowired
    DeductionInfoRpc deductionInfoRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ThreadPoolExecutor asyncThreadPoolTaskExecutor;
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 生产plus极速问诊sku常量
     */
    private static final Long production_plus_quick_inquiry_sku = 9071344L;
    /**
     * 预发plus极速问诊sku常量
     */
    private static final Long yfb_plus_quick_inquiry_sku = 9074347L;
    /**
     * 皮肤科
     */
    private static final List<Long> skinSecondDeptList = Arrays.asList(7300035L, 7300239L, 7300036L, 7300099L, 7300043L);
    /**
     * 心理科
     */
    private static final List<Long> psychologyDeptList = Arrays.asList(7300087L, 7300088L, 7300138L, 7300221L, 7300222L, 7300223L);
    /**
     * 中医专科卡片场景
     */
    private static final List<Integer> zyBusinessSceneList = Arrays.asList(113, 141);

    @Override
    public Object run(Binding binding) {
        logger.info("ZeroYuanGeneralInquiry.run param:{}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        try {
            if (Objects.isNull(binding.getVariable("pin")) || Objects.isNull(binding.getVariable("skuId"))) {
                logger.info("ZeroYuanGeneralInquiry->skuId为空或userPin为空了！！！");
                return result;
            }
            Long skuId = (Long) binding.getVariable("skuId");
            if (!Objects.equals(skuId, production_plus_quick_inquiry_sku) && !Objects.equals(skuId, yfb_plus_quick_inquiry_sku)) {
                logger.error("ZeroYuanGeneralInquiry->skuId不是plus极速问诊sku，不弹窗！！！");
                return result;
            }
            String userPin = binding.getVariable("pin").toString();
            String tenantId = Objects.nonNull(binding.getVariable("tenantId")) ? binding.getVariable("tenantId").toString() : "JD8888";
            Long secondDeptId = Objects.nonNull(binding.getVariable("secondDeptId")) ? Long.parseLong(binding.getVariable("secondDeptId").toString()):null;
            Integer businessScene = Objects.nonNull(binding.getVariable("businessScene")) ? Integer.valueOf(binding.getVariable("businessScene").toString()):null;

            // 获取不同场景对应的升级的目标京东医生服务skuid
            String jdDoctorSkuIdStrJson = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "plus_exchange_jd_doctor_sku_id", "");
            if (StringUtil.isBlank(jdDoctorSkuIdStrJson)) {
                logger.error("ZeroYuanGeneralInquiry->jdDoctorSkuIdStrJson config is null");
                return result;
            }
            JSONObject skuIdStrJson = JSONObject.parseObject(jdDoctorSkuIdStrJson);
            String typeBySecondDept;
            PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(userPin, "serviceUpgradePopupsAb", null, null);
            if (!"old".equals(pageTouchstone.getGrayscaleResultString())) {
                typeBySecondDept = getTypeBySecondDeptAndBusinessSceneNew(secondDeptId, businessScene);
            } else {
                typeBySecondDept = getTypeBySecondDeptAndBusinessScene(secondDeptId, businessScene);
            }
            // 通过场景类型获取对应的升级服务skuid
            String jdDoctorSkuIdStr = null;
            if (typeBySecondDept.equals("skin")) {
                jdDoctorSkuIdStr = (String) skuIdStrJson.get("skin");
            }else {
                jdDoctorSkuIdStr = (String) skuIdStrJson.get("basic");
            }
            if (StringUtil.isBlank(jdDoctorSkuIdStr)) {
                logger.error("ZeroYuanGeneralInquiry->typeBySecondDept ={} config is null", typeBySecondDept);
                return result;
            }
            Long jdDoctorSkuId = Long.valueOf(jdDoctorSkuIdStr);

            // 查询plus权益次数
            CompletableFuture<PlusBeneficialRemainDTO> plusBeneficialRemainFuture = CompletableFuture.supplyAsync(() -> this.queryPlusBeneficialRemain(userPin), asyncThreadPoolTaskExecutor);
            // 查询sku可用券列表接口
            CompletableFuture<CouponResultVO> couponResultVOFuture = CompletableFuture.supplyAsync(() -> this.getCouponResultVO(jdDoctorSkuId, userPin), asyncThreadPoolTaskExecutor);
            // 通过医生服务sku查询plus权益兑换对应的活动类型
            CompletableFuture<Integer> activityTypeFuture = CompletableFuture.supplyAsync(() -> activityInfoService.queryActivityTypeBySku(jdDoctorSkuId, tenantId == null ? "JD8888" : tenantId), asyncThreadPoolTaskExecutor);
            CompletableFuture.allOf(plusBeneficialRemainFuture,couponResultVOFuture,activityTypeFuture);
            Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "ZeroYuanGeneralInquiry_timeout",1000);

            // 校验权益次数
            PlusBeneficialRemainDTO plusBeneficialRemainDTO = plusBeneficialRemainFuture.get(timeout, TimeUnit.MILLISECONDS);
            logger.info("ZeroYuanGeneralInquiry->plusBeneficialRemainDTO:{}", JsonUtil.toJSONString(plusBeneficialRemainDTO));
            if (Objects.isNull(plusBeneficialRemainDTO) || plusBeneficialRemainDTO.getCount() == 0) {
                logger.info("ZeroYuanGeneralInquiry->该用户没有plus权益次数了！！！");
                return result;
            }

            // 校验活动信息
            Integer activityType = activityTypeFuture.get(timeout, TimeUnit.MILLISECONDS);
            List<ActivityInfoDTO> activityInfoDTOList = this.getActivityInfoDTOS(activityType);
            logger.info("ZeroYuanGeneralInquiry->activityInfoDTOList:{}", JsonUtil.toJSONString(activityInfoDTOList));
            if (CollectionUtil.isEmpty(activityInfoDTOList)) {
                logger.info("ZeroYuanGeneralInquiry->没有查到活动信息！！！");
                return result;
            }
            if (CollectionUtil.isEmpty(activityInfoDTOList.get(0).getCouponTemplates())) {
                logger.info("ZeroYuanGeneralInquiry->没有查到活动信息！！！");
                return result;
            }
            CouponTemplateDTO couponTemplateDTO = activityInfoDTOList.get(0).getCouponTemplates().get(0);

            CouponResultVO couponResultVO = couponResultVOFuture.get(timeout, TimeUnit.MILLISECONDS);
            logger.info("ZeroYuanGeneralInquiry->couponResultVO:{}", JsonUtil.toJSONString(couponResultVO));

            // 如果是皮肤走原来弹窗逻辑，如果是其他的走新弹窗逻辑
            //if (typeBySecondDept.equals("skin")) {
            //    this.oldPopupsBuild(couponResultVO, couponTemplateDTO, secondDeptId, jdDoctorSkuId, result, businessScene);
            //}else {
                this.newPopupsBuild(plusBeneficialRemainDTO, couponResultVO, couponTemplateDTO, secondDeptId, businessScene, jdDoctorSkuId, userPin, result);
            //}

            return result;
        } catch (Exception e) {
            logger.error("PlusExchangeEntrance 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassZeroYuanGeneralInquiry_error, String.format("皮肤专科点击0元普通问诊方法异常, pin=%s, logId=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
        }
        return result;
    }

    /**
     * 新升级弹窗信息
     * @param couponResultVO 兑换京东医生服务可用优惠券信息
     * @param couponTemplateDTO 兑换活动优惠券信息
     * @param secondDeptId 二级科室id
     * @param businessScene 提单卡片场景
     * @param jdDoctorSkuId 兑换京东医生服务skuId
     * @param userPin 用户pin
     * @param result 新弹窗信息
     */
    private void newPopupsBuild(PlusBeneficialRemainDTO plusBeneficialRemainDTO, CouponResultVO couponResultVO, CouponTemplateDTO couponTemplateDTO, Long secondDeptId, Integer businessScene, Long jdDoctorSkuId, String userPin, Map<String, Object> result) {
        PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(userPin, "serviceUpgradePopupsAb", null, null);
        result.put("abResult", pageTouchstone);
        if ("newSelected".equals(pageTouchstone.getGrayscaleResultString())) {
            result.put("version", "newSelected");
            String sceneType = this.getTypeBySecondDeptAndBusinessSceneNew(secondDeptId, businessScene);
            if ("skin".equals(sceneType)) {
                result.put("redeemCouponsBatchId", couponTemplateDTO.getBatchId());
                result.put("plusBeneficialRemain", plusBeneficialRemainDTO.getCount());
                result.put("popupsTitle", "服务升级询问");
                result.put("popupsSubTitle", "升级服务，医生更专业，主动关怀更贴心");
                result.put("jdUpgradeTitle", "升级至京东医生");
                result.put("jdUpgradeSubTitle", "精选三甲医院医生");
                result.put("jdUpgradeSubTitle2", "或京东自营全职医生");
                result.put("jdUpgradeApplauseRate", "服务好评率99.99%");
                result.put("jdUpgradePeopleCounting", "已有10万+人选择升级");
                result.put("jdUpgradeRedeemCouponsBottomText", "本次将使用1次问诊权益抵扣￥"+(Objects.nonNull(couponTemplateDTO.getDiscount()) ? couponTemplateDTO.getDiscount() : 10));
                result.put("jdUpgradeIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/233367/18/13558/5096/65e6dc3aF28f854bd/57161c2fe941f330.png");
                result.put("forgoingUpgradeTitle", "放弃升级");
                result.put("forgoingUpgradeSubTitle", "二甲医院医生");
                result.put("forgoingUpgradeApplauseRate", "服务好评率97%");
                result.put("forgoingUpgradeBottomText", "本次将使用1次问诊权益免费问诊");
                result.put("forgoingUpgradeIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/107718/27/38015/2654/65e6dc39Fd83e034c/9d4dbfcd9723b615.png");
                result.put("skuId", jdDoctorSkuId);
            } else if ("psychology".equals(sceneType)) {
                result.put("redeemCouponsBatchId", couponTemplateDTO.getBatchId());
                result.put("plusBeneficialRemain", plusBeneficialRemainDTO.getCount());
                result.put("popupsTitle", "服务升级询问");
                result.put("popupsSubTitle", "升级服务，医生更专业，主动关怀更贴心");
                result.put("jdUpgradeTitle", "升级至京东医生");
                result.put("jdUpgradeSubTitle", "精选三甲医院医生");
                result.put("jdUpgradeSubTitle2", "或京东自营全职医生");
                result.put("jdUpgradeApplauseRate", "服务好评率99.99%");
                result.put("jdUpgradePeopleCounting", "已有10万+人选择升级");
                result.put("jdUpgradeRedeemCouponsBottomText", "本次将使用1次问诊权益抵扣￥"+(Objects.nonNull(couponTemplateDTO.getDiscount()) ? couponTemplateDTO.getDiscount() : 10));
                result.put("jdUpgradeIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/233367/18/13558/5096/65e6dc3aF28f854bd/57161c2fe941f330.png");
                result.put("forgoingUpgradeTitle", "放弃升级");
                result.put("forgoingUpgradeSubTitle", "二甲医院医生");
                result.put("forgoingUpgradeApplauseRate", "服务好评率97%");
                result.put("forgoingUpgradeBottomText", "本次将使用1次问诊权益免费问诊");
                result.put("forgoingUpgradeIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/107718/27/38015/2654/65e6dc39Fd83e034c/9d4dbfcd9723b615.png");
                result.put("skuId", jdDoctorSkuId);
            } else {
                result.put("redeemCouponsBatchId", couponTemplateDTO.getBatchId());
                result.put("plusBeneficialRemain", plusBeneficialRemainDTO.getCount());
                result.put("popupsTitle", "服务升级询问");
                result.put("popupsSubTitle", "升级服务，医生更专业，主动关怀更贴心");
                result.put("jdUpgradeTitle", "升级至京东医生");
                result.put("jdUpgradeSubTitle", "精选三甲医院医生");
                result.put("jdUpgradeSubTitle2", "或京东自营全职医生");
                result.put("jdUpgradeApplauseRate", "服务好评率99.99%");
                result.put("jdUpgradePeopleCounting", "已有10万+人选择升级");
                result.put("jdUpgradeRedeemCouponsBottomText", "本次将使用1次问诊权益抵扣￥"+(Objects.nonNull(couponTemplateDTO.getDiscount()) ? couponTemplateDTO.getDiscount() : 10));
                result.put("jdUpgradeIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/233367/18/13558/5096/65e6dc3aF28f854bd/57161c2fe941f330.png");
                result.put("forgoingUpgradeTitle", "放弃升级");
                result.put("forgoingUpgradeSubTitle", "二甲医院医生");
                result.put("forgoingUpgradeApplauseRate", "服务好评率97%");
                result.put("forgoingUpgradeBottomText", "本次将使用1次问诊权益免费问诊");
                result.put("forgoingUpgradeIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/107718/27/38015/2654/65e6dc39Fd83e034c/9d4dbfcd9723b615.png");
                result.put("skuId", jdDoctorSkuId);
            }
        } else if ("newNotSelect".equals(pageTouchstone.getGrayscaleResultString())) {
            result.put("version", "newNotSelect");
            String sceneType = this.getTypeBySecondDeptAndBusinessSceneNew(secondDeptId, businessScene);
            if ("skin".equals(sceneType)) {
                result.put("redeemCouponsBatchId", couponTemplateDTO.getBatchId());
                result.put("plusBeneficialRemain", plusBeneficialRemainDTO.getCount());
                result.put("popupsTitle", "服务升级询问");
                result.put("popupsSubTitle", "升级服务，医生更专业，主动关怀更贴心");
                result.put("jdUpgradeTitle", "升级至京东医生");
                result.put("jdUpgradeSubTitle", "精选三甲医院医生");
                result.put("jdUpgradeSubTitle2", "或京东自营全职医生");
                result.put("jdUpgradeApplauseRate", "服务好评率99.99%");
                result.put("jdUpgradePeopleCounting", "已有10万+人选择升级");
                result.put("jdUpgradeRedeemCouponsBottomText", "本次将使用1次问诊权益抵扣￥"+(Objects.nonNull(couponTemplateDTO.getDiscount()) ? couponTemplateDTO.getDiscount() : 10));
                result.put("jdUpgradeIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/233367/18/13558/5096/65e6dc3aF28f854bd/57161c2fe941f330.png");
                result.put("forgoingUpgradeTitle", "放弃升级");
                result.put("forgoingUpgradeSubTitle", "二甲医院医生");
                result.put("forgoingUpgradeApplauseRate", "服务好评率97%");
                result.put("forgoingUpgradeBottomText", "本次将使用1次问诊权益免费问诊");
                result.put("forgoingUpgradeIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/107718/27/38015/2654/65e6dc39Fd83e034c/9d4dbfcd9723b615.png");
                result.put("skuId", jdDoctorSkuId);
            } else if ("psychology".equals(sceneType)) {
                result.put("redeemCouponsBatchId", couponTemplateDTO.getBatchId());
                result.put("plusBeneficialRemain", plusBeneficialRemainDTO.getCount());
                result.put("popupsTitle", "服务升级询问");
                result.put("popupsSubTitle", "升级服务，医生更专业，主动关怀更贴心");
                result.put("jdUpgradeTitle", "升级至京东医生");
                result.put("jdUpgradeSubTitle", "精选三甲医院医生");
                result.put("jdUpgradeSubTitle2", "或京东自营全职医生");
                result.put("jdUpgradeApplauseRate", "服务好评率99.99%");
                result.put("jdUpgradePeopleCounting", "已有10万+人选择升级");
                result.put("jdUpgradeRedeemCouponsBottomText", "本次将使用1次问诊权益抵扣￥"+(Objects.nonNull(couponTemplateDTO.getDiscount()) ? couponTemplateDTO.getDiscount() : 10));
                result.put("jdUpgradeIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/233367/18/13558/5096/65e6dc3aF28f854bd/57161c2fe941f330.png");
                result.put("forgoingUpgradeTitle", "放弃升级");
                result.put("forgoingUpgradeSubTitle", "二甲医院医生");
                result.put("forgoingUpgradeApplauseRate", "服务好评率97%");
                result.put("forgoingUpgradeBottomText", "本次将使用1次问诊权益免费问诊");
                result.put("forgoingUpgradeIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/107718/27/38015/2654/65e6dc39Fd83e034c/9d4dbfcd9723b615.png");
                result.put("skuId", jdDoctorSkuId);
            } else {
                result.put("redeemCouponsBatchId", couponTemplateDTO.getBatchId());
                result.put("plusBeneficialRemain", plusBeneficialRemainDTO.getCount());
                result.put("popupsTitle", "服务升级询问");
                result.put("popupsSubTitle", "升级服务，医生更专业，主动关怀更贴心");
                result.put("jdUpgradeTitle", "升级至京东医生");
                result.put("jdUpgradeSubTitle", "精选三甲医院医生");
                result.put("jdUpgradeSubTitle2", "或京东自营全职医生");
                result.put("jdUpgradeApplauseRate", "服务好评率99.99%");
                result.put("jdUpgradePeopleCounting", "已有10万+人选择升级");
                result.put("jdUpgradeRedeemCouponsBottomText", "本次将使用1次问诊权益抵扣￥"+(Objects.nonNull(couponTemplateDTO.getDiscount()) ? couponTemplateDTO.getDiscount() : 10));
                result.put("jdUpgradeIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/233367/18/13558/5096/65e6dc3aF28f854bd/57161c2fe941f330.png");
                result.put("forgoingUpgradeTitle", "放弃升级");
                result.put("forgoingUpgradeSubTitle", "二甲医院医生");
                result.put("forgoingUpgradeApplauseRate", "服务好评率97%");
                result.put("forgoingUpgradeBottomText", "本次将使用1次问诊权益免费问诊");
                result.put("forgoingUpgradeIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/107718/27/38015/2654/65e6dc39Fd83e034c/9d4dbfcd9723b615.png");
                result.put("skuId", jdDoctorSkuId);
            }
        } else {
            this.oldPopupsBuild(couponResultVO, couponTemplateDTO, secondDeptId, jdDoctorSkuId, result, businessScene);
        }
    }

    /**
     * 老升级弹窗信息
     * @param couponResultVO 兑换京东医生服务可用优惠券信息
     * @param couponTemplateDTO 兑换活动优惠券信息
     * @param secondDeptId 二级科室id
     * @param jdDoctorSkuId 兑换京东医生服务skuId
     * @param result 老弹窗信息
     */
    private void oldPopupsBuild(CouponResultVO couponResultVO, CouponTemplateDTO couponTemplateDTO, Long secondDeptId, Long jdDoctorSkuId, Map<String, Object> result, Integer businessScene) {
        if (Objects.isNull(couponResultVO) || CollectionUtil.isEmpty(couponResultVO.getAvailableCoupons())) {
            logger.info("ZeroYuanGeneralInquiry->查询sku可用券列表为空！！！");
            result.put("version", "old");
            result.put("title", "您有PLUS权益可再抵10元");
            result.put("subTitle", getSubTitle(getTypeBySecondDept(secondDeptId, businessScene)));
            result.put("bottomText", "升级需扣减1次PLUS问诊权益，兑换后不可退");
            result.put("photoUrl", getPhotoUrl(getTypeBySecondDept(secondDeptId, businessScene)));
            result.put("exChangePlusCoupon", false);
            result.put("skuId", jdDoctorSkuId);
            Map<String, String> buttonText = new HashMap<>();
            buttonText.put("noUpgradeButtonText", "暂不升级");
            buttonText.put("upgradeButtonText", "立即升级");
            result.put("buttonText", buttonText);
            return;
        }
        // 如果优惠劵列表包含此活动ID,那么优惠劵已经兑换过
        //List<String> batchIds = couponResultVO.getAvailableCoupons().stream().map(couponInfo -> String.valueOf(couponInfo.getBatchId())).collect(Collectors.toList());
        List<String> batchIds = couponResultVO.getAvailableCoupons().stream().map(CouponInfoDTO::getBatchIdStr).collect(Collectors.toList());
        if (batchIds.contains(couponTemplateDTO.getBatchId().toString())) {
            // plus权益已经兑换过优惠劵且还未使用
            result.put("version", "old");
            result.put("title", "您已兑换优惠券可抵扣10元");
            result.put("subTitle", getSubTitle(getTypeBySecondDept(secondDeptId, businessScene)));
            result.put("bottomText", "优惠券即将到期，请尽快使用");
            result.put("photoUrl", getPhotoUrl(getTypeBySecondDept(secondDeptId, businessScene)));
            result.put("exChangePlusCoupon", true);
            // 生产和预发skuId不同，预发为100047066616，生产为100047066658
            result.put("skuId", jdDoctorSkuId);
            Map<String, String> buttonText = new HashMap<>();
            buttonText.put("noUpgradeButtonText", "暂不升级");
            buttonText.put("upgradeButtonText", "立即升级");
            result.put("buttonText", buttonText);
        } else {
            result.put("version", "old");
            result.put("title", "您有PLUS权益可再抵10元");
            result.put("subTitle", getSubTitle(getTypeBySecondDept(secondDeptId, businessScene)));
            result.put("bottomText", "升级需扣减1次PLUS问诊权益，兑换后不可退");
            result.put("photoUrl", getPhotoUrl(getTypeBySecondDept(secondDeptId, businessScene)));
            result.put("exChangePlusCoupon", false);
            // 生产和预发skuId不同，预发为100047066616，生产为100047066658
            result.put("skuId", jdDoctorSkuId);
            Map<String, String> buttonText = new HashMap<>();
            buttonText.put("noUpgradeButtonText", "暂不升级");
            buttonText.put("upgradeButtonText", "立即升级");
            result.put("buttonText", buttonText);
        }
    }


    /**
     * 查询活动信息
     * @param activityType
     * @return
     */
    private List<ActivityInfoDTO> getActivityInfoDTOS(Integer activityType) {
        ActivityQueryParam queryParam = new ActivityQueryParam();
        queryParam.setActivityType(activityType);
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(queryParam);
        return activityInfoDTOList;
    }

    /**
     * 查询sku可用券列表接口
     * @param skuId
     * @param userPin
     * @return
     */
    private CouponResultVO getCouponResultVO(Long skuId, String userPin) {
        CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
        couponRequestDTO.setSkuId(skuId);
        couponRequestDTO.setUserPin(userPin);
        CouponResultVO couponResultVO = couponInfoService.getCouponsList(couponRequestDTO);
        return couponResultVO;
    }

    /**
     * 查询plus权益次数
     * @param userPin
     * @return
     */
    private PlusBeneficialRemainDTO queryPlusBeneficialRemain(String userPin) {
        PlusBeneficialRemainParamDTO paramDTO = new PlusBeneficialRemainParamDTO();
        paramDTO.setUserPin(userPin);
        List<Integer> beneficialProviderList = new ArrayList<>();
        beneficialProviderList.add(16);
        beneficialProviderList.add(202);
        paramDTO.setBeneficialProviderList(beneficialProviderList);
        PlusBeneficialRemainDTO plusBeneficialRemainDTO = beneficialJdPlusRpc.queryPlusBeneficialRemain(paramDTO);
        return plusBeneficialRemainDTO;
    }

    private String getPhotoUrl (String type) {
        String photoUrl = "https://img13.360buyimg.com/imagetools/jfs/t1/9664/11/24703/421955/6538d30eF7223918d/fe964c834868c8fa.png";
        if (type.equals("skin")) {
            photoUrl = "https://jkimg10.360buyimg.com/imagetools/jfs/t1/159589/37/37740/280352/646de7eaF7448add3/0262bff0732afe6d.png";
        }else if (type.equals("psychology")){
            photoUrl = "https://img11.360buyimg.com/imagetools/jfs/t1/228108/34/960/441010/6538d30fF126d2a10/02f4f0684afa12fa.png";
        }
        return photoUrl;
    }

    private String getSubTitle(String type) {
        String subTitle = "是否升级至京东医生服务";
        if (type.equals("skin")) {
            subTitle = "是否升级至秒问京医服务";
        }else if (type.equals("psychology")){
            subTitle = "是否升级至精神科医生";
        }
        return subTitle;
    }

    /**
     * 根据二级科室ID和提单场景区分升级场景
     *
     * @param secondDeptId 二级科室id
     * @param businessScene 提单场景
     * @return 升级场景 skin：皮肤场景  psychology：精神心理场景  common：普通场景
     */
    private String getTypeBySecondDeptAndBusinessScene(Long secondDeptId, Integer businessScene) {
        if (null == secondDeptId) {
            //兜底线上皮肤科不传科室
            return "skin";
        }
        //中医皮肤科 在默认融合场景中被划分为皮肤科用皮肤科专用的skuid， 但在中医专科中被划分为普通skuid，所以此处通过判断场景来源将中医专科独立阻断为普通大盘skuid
        // plus加价购在大盘中分诊为皮肤科时是升级到29.9元的皮肤京东医生sku，而在大盘其他科室或中医专属场景中是升级到19.9元的普通京东医生sku，当分诊是皮肤科且场景是中医场景时，这里要返回19.9元的sku，否则前端对不上sku，加价购兑换优惠券会报错
        if (skinSecondDeptList.contains(secondDeptId) && null != businessScene &&zyBusinessSceneList.contains(businessScene)) {
            return "common";
        }
        if (!skinSecondDeptList.contains(secondDeptId) && null != businessScene && businessScene.equals(132)) {
            return "skin";
        }
        if (skinSecondDeptList.contains(secondDeptId)) {
            return "skin";
        }
        if (psychologyDeptList.contains(secondDeptId)) {
            return "psychology";
        }
        return "common";
    }

    private String getTypeBySecondDeptAndBusinessSceneNew(Long secondDeptId, Integer businessScene) {
        if (null == secondDeptId) {
            //兜底线上皮肤科不传科室
            return "skin";
        }
        //中医皮肤科 在默认融合场景中被划分为皮肤科用皮肤科专用的skuid， 但在中医专科中被划分为普通skuid，所以此处通过判断场景来源将中医专科独立阻断为普通大盘skuid
        // plus加价购在大盘中分诊为皮肤科时是升级到29.9元的皮肤京东医生sku，而在大盘其他科室或中医专属场景中是升级到19.9元的普通京东医生sku，当分诊是皮肤科且场景是中医场景时，这里要返回19.9元的sku，否则前端对不上sku，加价购兑换优惠券会报错
        if (skinSecondDeptList.contains(secondDeptId) && null != businessScene &&zyBusinessSceneList.contains(businessScene)) {
            return "common";
        }
        // 目前互联网医院首页-》皮肤医院入口的服务卡片场景为132，后期有调整需要同步调整
        if (skinSecondDeptList.contains(secondDeptId) || (null != businessScene && businessScene.equals(132))) {
            return "skin";
        }
        if (psychologyDeptList.contains(secondDeptId)) {
            return "psychology";
        }
        return "common";
    }

    /**
     * 根据科室id区分类型
     * @param secondDeptId
     * @return
     */
    private String getTypeBySecondDept(Long secondDeptId, Integer businessScene) {
        if (null == secondDeptId) {
            //兜底线上皮肤科不传科室
            return "skin";
        }
        if (skinSecondDeptList.contains(secondDeptId) || (null != businessScene && businessScene.equals(132))) {
            return "skin";
        }
        if (psychologyDeptList.contains(secondDeptId)) {
            return "psychology";
        }
        return "common";
    }
}
