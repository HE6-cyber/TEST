package com.jd.newnethp.diag.front.center.service.script.plusexchange;

import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc;
import com.jd.newnethp.diag.common.exchange.service.beneficial.BeneficialJdPlus;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.trade.AssetInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.asset.AssetInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.ExchangedAssetParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * plus问诊权益兑换弹窗信息
 * 接口文档：https://joyspace.jd.com/pages/CycxmQYztwIhJtXjmlfO
 *
 * @author pengdeman
 */
public class FrontFassPlusExchangePopupsInfo extends SingletonScript {

    @Autowired
    private AssetInfoQueryExportRpc assetInfoQueryExportRpc;
    @Autowired
    private UserAccountForAppRpc userAccountForAppRpc;
    @Autowired
    private BeneficialJdPlus beneficialJdPlus;

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("FrontFassPlusExchangePopupsInfo-》pin={}, param={}", binding.getVariable("pin"), JsonUtil.toJSONString(binding));
            if (Objects.isNull(binding.getVariable("pin"))) {
                logger.error("FrontFassPlusExchangePopupsInfo->用户pin为空！");
                throw BusinessException.asBusinessException(BusinessErrorCode.PIN_IS_NULL);
            }
            if (Objects.isNull(binding.getVariable("submitOrderScene"))) {
                logger.error("FrontFassPlusExchangePopupsInfo->submitOrderScene为空！");
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String pin = (String) binding.getVariable("pin");
            Integer orderScene = (Integer) binding.getVariable("submitOrderScene");
            ExchangedAssetParam exchangedAssetParam = new ExchangedAssetParam();
            exchangedAssetParam.setAssetProvider("JDH");
            exchangedAssetParam.setUserPin(pin);
            exchangedAssetParam.setAssetType(10001);
            exchangedAssetParam.setBusinessScene(orderScene);
            Map<String, Object> extFieldMap = Maps.newHashMapWithExpectedSize(16);
            List<UserServicePackageAllFieldDTO> userServicePackageAllField = userAccountForAppRpc.queryBeneficialListWithPackage(this.getUserServicePackageCommonParam(pin));
            UserRightItemAllFieldDTO userBeneficial = this.getUserBeneficialDTOS(userServicePackageAllField);
            if (Objects.isNull(userBeneficial) || Objects.isNull(userBeneficial.getBusinessUserRightItemId())) {
                Profiler.businessAlarm("FrontFassPlusExchangePopupsInfoNotBeneficial", String.format("用户【%s】没有查到对应的plus兑换所需要的权益信息！，logid:%s", pin, MDC.get(SystemConstant.RX_LOGID)));
                logger.error("FrontFassPlusExchangePopupsInfo->用户【{}】没有查到对应的plus兑换所需要的权益信息！", pin);
                return null;
            }
            extFieldMap.put("beneficialId", userBeneficial.getBusinessUserRightItemId());
            exchangedAssetParam.setExtFieldMap(extFieldMap);
            AssetInfoDTO assetInfo = new AssetInfoDTO();
            try {
                assetInfo = assetInfoQueryExportRpc.queryExchangedAsset("FrontFassPlusExchangePopupsInfo", exchangedAssetParam);
            } catch (Exception e) {
                logger.error("FrontFassPlusExchangePopupsInfo assetInfoQueryExportRpc.queryExchangedAsset发生异常自动降级！", e);
            }
            if (Objects.isNull(assetInfo) || Objects.isNull(assetInfo.getAmount())) {
                logger.error("FrontFassPlusExchangePopupsInfo->用户【{}】获取兑换虚拟资产信息失败！", pin);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExchangePopupsInfo_error, String.format("兑换弹窗信息获取兑换虚拟资产信息失败！ pin=%s, logId=%s, exchangedAssetParam=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(exchangedAssetParam)));
                return null;
            }

            Integer plusRemain = beneficialJdPlus.getJdPlusBeneficialSurplusCount(pin);
            if (java.util.Objects.isNull(plusRemain) || plusRemain <= 0) {
                logger.error("FrontFassPlusExchangePopupsInfo->用户【{}】对应的plus问诊权益次数为空！", pin);
                return null;
            }

            Map<String, Object> plusExchangePopupsInfo = Maps.newHashMapWithExpectedSize(16);
            Map<String, Object> afterUseCouponNotBestPricePopup = new HashMap<>();
            afterUseCouponNotBestPricePopup.put("title", "您有PLUS问诊权益可抵"+ assetInfo.getAmount() +"元");
            Map<String, String> buttonText = new HashMap<>();
            buttonText.put("returnButtonText", "暂不兑换");
            buttonText.put("confirmButtonText", "确认兑换");
            afterUseCouponNotBestPricePopup.put("buttonText", buttonText);
            afterUseCouponNotBestPricePopup.put("bottomText", "本次将使用1次问诊权益抵扣￥10（剩"+plusRemain+"次）");
            afterUseCouponNotBestPricePopup.put("backGroundImg", "https://img11.360buyimg.com/imagetools/jfs/t1/222295/9/26948/81273/6476d1a2F681791e8/f3ee1af78fbb814c.png");
            afterUseCouponNotBestPricePopup.put("photoUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/179840/15/45746/59976/662df372F18509d7f/2eca679c60978c07.png");
            plusExchangePopupsInfo.put("afterUseCouponNotBestPricePopup", afterUseCouponNotBestPricePopup);
            Map<String, Object> unusedCouponToPayPopup = new HashMap<>();
            unusedCouponToPayPopup.put("title", "您有PLUS问诊权益可抵"+ assetInfo.getAmount() +"元");
            Map<String, String> buttonText2 = new HashMap<>();
            buttonText2.put("returnButtonText", "暂不兑换");
            buttonText2.put("confirmButtonText", "确认兑换");
            unusedCouponToPayPopup.put("buttonText", buttonText2);
            unusedCouponToPayPopup.put("bottomText", "本次将使用1次问诊权益抵扣￥10（剩"+plusRemain+"次）");
            unusedCouponToPayPopup.put("backGroundImg", "https://img11.360buyimg.com/imagetools/jfs/t1/222295/9/26948/81273/6476d1a2F681791e8/f3ee1af78fbb814c.png");
            unusedCouponToPayPopup.put("photoUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/179840/15/45746/59976/662df372F18509d7f/2eca679c60978c07.png");
            plusExchangePopupsInfo.put("unusedCouponToPayPopup", unusedCouponToPayPopup);
            plusExchangePopupsInfo.put("beneficialId", userBeneficial.getBusinessUserRightItemId());
            plusExchangePopupsInfo.put("plusBeneficialRemain", plusRemain);
            logger.info("FrontFassPlusExchangePopupsInfo-》pin={}, plusExchangePopupsInfo={}", binding.getVariable("pin"), JsonUtil.toJSONString(plusExchangePopupsInfo));
            return plusExchangePopupsInfo;
        } catch (Exception e) {
            logger.error("FrontFassPlusExchangePopupsInfo 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExchangePopupsInfo_error, String.format("plus兑换弹窗脚本异常, pin=%s, logId=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    private UserServicePackageCommonParam getUserServicePackageCommonParam(String userPin) {
        UserServicePackageCommonParam userServicePackageCommonParam = new UserServicePackageCommonParam();
        List<ServicePackageStatusExportEnum> packageStatusExportEnumList = new ArrayList<>();
        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.EXCHANGED);
        userServicePackageCommonParam.setUserPin(userPin);
        userServicePackageCommonParam.setIsQueryVirtualRight(Boolean.TRUE);
        userServicePackageCommonParam.setServicePackageStatusExportEnums(packageStatusExportEnumList);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnums = new ArrayList<>();
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.JD_PLUS);
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.NEW_JD_PLUS);
        userServicePackageCommonParam.setBeneficialProviderExportEnums(beneficialProviderExportEnums);
        return userServicePackageCommonParam;
    }

    private UserRightItemAllFieldDTO getUserBeneficialDTOS(List<UserServicePackageAllFieldDTO> userServicePackageAllFieldDTOS) {
        for (UserServicePackageAllFieldDTO userServicePackageAllFieldDTO : userServicePackageAllFieldDTOS) {
            if (Objects.isNull(userServicePackageAllFieldDTO) || CollectionUtil.isEmpty(userServicePackageAllFieldDTO.getRightItems())){
                continue;
            }
            List<UserRightItemAllFieldDTO> rightItems = userServicePackageAllFieldDTO.getRightItems();
            UserRightItemAllFieldDTO userRightItemAllFieldDTO = rightItems.stream().filter(this::isHumanMedicine).findFirst().orElse(null);
            if (null != userRightItemAllFieldDTO){
                return userRightItemAllFieldDTO;
            }
        }
        return null;
    }

    /**
     * 健管权益 - 是否人医的权益
     * 首先category=2 然后判断categoryType
     * categoryType为空或者为4 代表人医
     * categoryType不为空且为7 代表宠医
     *
     * 另外你们可能还需要做一下兜底：
     * 就是如果category和categoryType  都是空值的情况
     * 你需要判断businessType=405就是人医的
     *
     * @param rightItem
     * @return
     */
    private boolean isHumanMedicine(UserRightItemAllFieldDTO rightItem) {
        if (rightItem.getCategoryType() == null && rightItem.getCategory() == null){
            return rightItem.getBusinessType().equals(405);
        }
        return rightItem.getCategory().equals(2) && (null == rightItem.getCategoryType() || rightItem.getCategoryType().equals(4));
    }
}
