package com.jd.newnethp.diag.front.center.service.script.plusexchange;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc;
import com.jd.newnethp.diag.common.exchange.service.beneficial.BeneficialJdPlus;
import com.jd.newnethp.diag.export.triage.param.QueryJdDoctorParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuCouponDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.TopThreeParam;
import com.jd.newnethp.diag.front.center.service.rpc.trade.AssetInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageDiagLimitExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.asset.AssetInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.ExchangedAssetParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam;
import groovy.lang.Binding;
import io.swagger.models.auth.In;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;

/**
 * plus兑换0元服务升级
 * 接口文档：https://joyspace.jd.com/pages/jU9ypsJucz3AKXORe8HO
 *
 * 前端历史逻辑（全部废弃，后端控制）
 * 1、cardExtendInfo.cardUseScence为['skinHospital'、'checkAlertHike'、'dayDiag']
 * 2、showSkuInfoDTO.sence为115、476
 * 3、showSkuInfoDTO.price为0元
 * 4、showSkuInfoDTO.rightsResidueNum > 0
 * 5、showSkuInfoDTO.extendsInfo.cardStyle为[2,3,'2','3',undefined]
 *
 * @author pengdeman
 */
public class FrontFassPlusExChangeZeroYuanServiceUpgrade extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private BeneficialJdPlus beneficialJdPlus;
    @Autowired
    private AssetInfoQueryExportRpc assetInfoQueryExportRpc;
    @Autowired
    private UserAccountForAppRpc userAccountForAppRpc;
    @Autowired
    private TriageDiagLimitExportRpc triageDiagLimitExportRpc;
    @Autowired
    private GrayscaleService grayscaleService;
    // @Autowired
    // private FinalPriceExportRpc finalPriceExportRpc;
    /**
     * 生产0元服务sku集合
     */
    private static final List<Long> PRO_ZERO_SERVICE_SKU_ID_LIST = Arrays.asList(9071344L,100126932130L);
    /**
     * 预发0元服务sku集合
     */
    private static final List<Long> YFB_ZERO_SERVICE_SKU_ID_LIST = Arrays.asList(9074347L,100126932048L);
    /**
     * 皮肤科
     */
    private static final List<Long> SKIN_SECOND_DEPT_LIST = Arrays.asList(7300035L, 7300239L, 7300036L, 7300099L, 7300043L);
    /**
     * 心理科
     */
    private static final List<Long> PSYCHOLOGY_DEPT_LIST = Arrays.asList(7300087L, 7300088L, 7300138L, 7300221L, 7300222L, 7300223L);
    /**
     * 中医专科卡片场景，这种场景不走皮肤场景
     * 140卡片场景值：对应48预问诊场景值
     */
    private static final List<Integer> ZY_BUSINESS_SCENE_LIST = Arrays.asList(113, 141, 140,190,195);
    /**
     * 互联网医院首页-》皮肤医院入口的服务卡片场景为132
     */
    private static final Integer PAGE_HOME_SKIN_HOSPITAL_SCENE = 132;
    private static final List<Integer> SKIN_ADD_BUY_SCENE_LIST = Arrays.asList(121, 132,118);

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassPlusExChangeZeroYuanServiceUpgrade-》pin={}, param={}", binding.getVariable("pin"), JsonUtil.toJSONString(binding));
        Map<String, Object> result = Maps.newHashMapWithExpectedSize(16);
        try {
            if (Objects.isNull(binding.getVariable("pin")) || Objects.isNull(binding.getVariable("skuId")) || Objects.isNull(binding.getVariable("secondDeptId"))) {
                logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】skuId为空或secondDeptId为空了！！！", binding.getVariable("pin"));
                return result;
            }
            Long skuId = (Long) binding.getVariable("skuId");
            String pin = (String) binding.getVariable("pin");
            Long secondDeptId = Objects.nonNull(binding.getVariable("secondDeptId")) ? Long.parseLong(binding.getVariable("secondDeptId").toString()) : null;
            Integer businessScene = Objects.nonNull(binding.getVariable("businessScene")) ? Integer.valueOf(binding.getVariable("businessScene").toString()) : null;
            Map param = binding.getVariables();

            //是否用新卡片

            PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(pin, "JDHNethpPatient_77451", null, null);
            logger.info("FrontFassPlusExChangeZeroYuanServiceUpgrade->pageTouchstone={}",JSONObject.toJSONString(pageTouchstone));

            boolean isNewCard = Objects.equals("skinAddPrice",pageTouchstone.getGrayscaleResultString());

            Integer plusRemain = beneficialJdPlus.getJdPlusBeneficialSurplusCount(pin);
            if (Objects.isNull(plusRemain) || plusRemain <= 0) {
                logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】对应的plus问诊权益次数为空！", pin);
                return result;
            }
            if (!PRO_ZERO_SERVICE_SKU_ID_LIST.contains(skuId) && !YFB_ZERO_SERVICE_SKU_ID_LIST.contains(skuId)) {
                logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】对应的skuId【{}】不是配置的0元升级skuId，不弹窗！！！", pin,skuId);
                return result;
            }
            String sceneType = this.getTypeBySecondDeptAndBusinessScene(secondDeptId, businessScene);

            // 皮肤加价购的场景，使用新升级方案
            if(isNewCard && SKIN_ADD_BUY_SCENE_LIST.contains(businessScene) && "skin".equals(sceneType)){
                result.put("style", "B");
                Map<String, List<Map<String, Object>>> scenceUpgradeSkuMapping = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "plus_exchange_scene_order_scene_upgrade_sku_new_mapping", Map.class, Maps.newHashMap());
                if (Objects.isNull(scenceUpgradeSkuMapping.get(sceneType))) {
                    logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】场景【{}】没有找对对应的升级skuId或者提单场景值！！！scenceUpgradeSkuMapping={}", pin, sceneType, JsonUtil.toJSONString(scenceUpgradeSkuMapping));
                    return result;
                }
                List<Map<String, Object>> skuInfoLIst = scenceUpgradeSkuMapping.get(sceneType);
                if(CollectionUtil.isEmpty(skuInfoLIst)){
                    return result;
                }
                for (Map<String, Object> skuInfo : skuInfoLIst) {
                    if (Objects.isNull(skuInfo) ||Objects.isNull(skuInfo.get("upgradeSkuId")) || Objects.isNull(skuInfo.get("orderScene"))) {
                        logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】场景【{}】没有找对对应的升级skuId或者提单场景值！！！skuInfo={}", pin, sceneType, JsonUtil.toJSONString(skuInfo));
                        continue;
                    }
                    Map card = resultBuild(pin,plusRemain,skuInfo,sceneType,secondDeptId,isNewCard,param,businessScene);
                    boolean isGeneralDoctor = Objects.isNull(skuInfo.get("isGeneralDoctor")) ? false : (boolean) skuInfo.get("isGeneralDoctor");
                    // 京医卡片放在最外层
                    if(!isGeneralDoctor){
                        result.putAll(card);
                    }else{
                        // 普通医生升级卡片
                        result.put("generalDoctorCard",card);
                        result.put("style", "E");
                    }
                }
            }else {
                // 场景和升级sku对应关系
                Map<String, Map<String, Object>> scenceUpgradeSkuMapping = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "plus_exchange_scene_order_scene_upgrade_sku_mapping", Map.class, Maps.newHashMap());
                if (Objects.isNull(scenceUpgradeSkuMapping.get(sceneType)) || Objects.isNull(scenceUpgradeSkuMapping.get(sceneType).get("upgradeSkuId"))
                        || Objects.isNull(scenceUpgradeSkuMapping.get(sceneType).get("orderScene"))) {
                    logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】场景【{}】没有找对对应的升级skuId或者提单场景值！！！scenceUpgradeSkuMapping={}", pin, sceneType, JsonUtil.toJSONString(scenceUpgradeSkuMapping));
                    return result;
                }
                Map<String, Object> mappingItem = scenceUpgradeSkuMapping.get(sceneType);
                result = resultBuild(pin,plusRemain,mappingItem,sceneType,secondDeptId,isNewCard,param,businessScene);
                if (result != null) {
                    result.put("style", "B");
                }
            }
            if(Objects.equals(businessScene,653)){
                result.remove("forgoingUpgradeBottomText");
            }
        } catch (Exception e) {
            logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExChangeZeroYuanServiceUpgrade_error, String.format("plus兑换0元服务升级脚本异常, pin=%s, logId=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
        }
        logger.info("FrontFassPlusExChangeZeroYuanServiceUpgrade-》pin={}, result={}", binding.getVariable("pin"), JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 卡片构造
     * @param pin
     * @param plusRemain
     * @param mappingItem
     * @param sceneType
     * @param secondDeptId
     * @param isNewCard
     * @param param
     * @param businessScene
     * @return
     */
    private Map<String, Object> resultBuild(String pin,Integer plusRemain,Map<String, Object> mappingItem,String sceneType,Long secondDeptId,Boolean isNewCard,Map<String, Object> param,Integer businessScene) {
        Map<String, Object> result = new HashMap<>();
        Long upgradeSkuId = (Long) mappingItem.get("upgradeSkuId");
        Integer orderScene = (Integer) mappingItem.get("orderScene");
        logger.info("FrontFassPlusExChangeZeroYuanServiceUpgrade-》用户【{}】sceneType={}, upgradeSkuId={}, orderScene={}", pin, sceneType, upgradeSkuId, orderScene);

        ExchangedAssetParam exchangedAssetParam = new ExchangedAssetParam();
        exchangedAssetParam.setAssetProvider("JDH");
        exchangedAssetParam.setUserPin(pin);
        exchangedAssetParam.setAssetType(10001);
        exchangedAssetParam.setBusinessScene(orderScene);
        Map<String, Object> extFieldMap = Maps.newHashMapWithExpectedSize(16);
        List<UserServicePackageAllFieldDTO> userServicePackageAllField = userAccountForAppRpc.queryBeneficialListWithPackage(this.getUserServicePackageCommonParam(pin));
        UserRightItemAllFieldDTO userBeneficial = this.getUserBeneficialDTOS(userServicePackageAllField);
        if (Objects.isNull(userBeneficial) || Objects.isNull(userBeneficial.getBusinessUserRightItemId())) {
            Profiler.businessAlarm("FrontFassPlusExChangeZeroYuanServiceUpgradeNotBeneficial", String.format("用户【%s】没有查到对应的plus兑换所需要的权益信息！，logid:%s", pin, MDC.get(SystemConstant.RX_LOGID)));
            logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】没有查到对应的plus兑换所需要的权益信息！", pin);
            return null;
        }
        extFieldMap.put("beneficialId", userBeneficial.getBusinessUserRightItemId());
        exchangedAssetParam.setExtFieldMap(extFieldMap);
        result.put("submitOrderScene", orderScene);
        result.put("plusBeneficialRemain", plusRemain);
        result.put("skuId", upgradeSkuId);
        result.put("beneficialId", userBeneficial.getBusinessUserRightItemId());

        this.popupsInfoBuild(exchangedAssetParam, result,userBeneficial,isNewCard,mappingItem,param,upgradeSkuId,businessScene,pin,secondDeptId,sceneType);
        return result;
    }
    private String getTypeBySecondDeptAndBusinessScene(Long secondDeptId, Integer businessScene) {
        if(Objects.equals(businessScene,653)){
            return "tongue";
        }
        if (Objects.isNull(secondDeptId)) {
            //兜底线上皮肤科不传科室
            return "skin";
        }
        //中医皮肤科 在默认融合场景中被划分为皮肤科用皮肤科专用的skuid， 但在中医专科中被划分为普通skuid，所以此处通过判断场景来源将中医专科独立阻断为普通大盘skuid
        // plus加价购在大盘中分诊为皮肤科时是升级到29.9元的皮肤京东医生sku，而在大盘其他科室或中医专属场景中是升级到19.9元的普通京东医生sku，当分诊是皮肤科且场景是中医场景时，这里要返回19.9元的sku，否则前端对不上sku，加价购兑换优惠券会报错
        if (SKIN_SECOND_DEPT_LIST.contains(secondDeptId) && Objects.nonNull(businessScene) && ZY_BUSINESS_SCENE_LIST.contains(businessScene)) {
            return "common";
        }
        if (SKIN_SECOND_DEPT_LIST.contains(secondDeptId) || (Objects.nonNull(businessScene) && businessScene.equals(PAGE_HOME_SKIN_HOSPITAL_SCENE))) {
            return "skin";
        }
        if (PSYCHOLOGY_DEPT_LIST.contains(secondDeptId)) {
            return "psychology";
        }
        return "common";
    }

    /**
     * 构建弹窗信息
     *
     * @param result 弹窗信息
     */
    private void popupsInfoBuild(ExchangedAssetParam exchangedAssetParam, Map<String, Object> result,UserRightItemAllFieldDTO userBeneficial,boolean isNewCard,Map<String, Object> mappingItem,Map<String, Object> param,Long skuId,Integer businessScene,String pin,Long secondDeptId,String sceneType) {
        // 是否是二甲医生 二甲医生卡片特殊处理
        boolean isGeneralDoctor = Objects.isNull(mappingItem.get("isGeneralDoctor")) ? false : (boolean) mappingItem.get("isGeneralDoctor");
        if(isNewCard && isGeneralDoctor && SKIN_ADD_BUY_SCENE_LIST.contains(businessScene) && "skin".equals(sceneType)){
            generalDoctorTextBuild(result,userBeneficial,param,skuId,businessScene);
            logger.info("FrontFassPlusExChangeZeroYuanServiceUpgrade->popupsInfoBuild,result={}",JSONObject.toJSONString(result));

        }else if(isNewCard && SKIN_ADD_BUY_SCENE_LIST.contains(businessScene) && "skin".equals(sceneType)){
            buildTxtV2(result, userBeneficial,pin,secondDeptId,exchangedAssetParam);
        }else {
            buildNewTxt(result, userBeneficial,pin,secondDeptId,exchangedAssetParam);
        }
    }
    private void generalDoctorTextBuild(Map<String, Object> result, UserRightItemAllFieldDTO userBeneficial,Map<String, Object> param,Long skuId,Integer businessScene){
        // BigDecimal price= priceCalculation(param,skuId,businessScene);
        result.put("upgradeTitle", "继续选择二甲医生");
        result.put("notUseBenefitUpGradeTitle", "不使用PLUS问诊权益");
        result.put("notUseBenefitUpGradeSubtitle", "低至{price}元问诊");
        Integer remainingNum = userBeneficial.getRemainingNum();
        result.put("UseBenefitUpGradeTitle", "使用1次PLUS问诊权益");
        String extend = userBeneficial.getExtend();
        if(StringUtil.isNotBlank(extend)){
            try {
                JSONObject ex = JsonUtil.parseObject(extend);
                if(Objects.equals("virtualRight",ex.getString("specialFlag"))){
                    result.put("UseBenefitUpGradeTitle", "需要1PLUS积分兑换问诊权益");
                }
            }catch (Exception e){

            }
        }
        result.put("UseBenefitUpGradeSubtitle", "还剩" + remainingNum + "次");

    }

    // /**
    //  * 计算医生sku到手价
    //  * @param param
    //  * @param skuId
    //  * @param businessScene
    //  * @return
    //  */
    // private BigDecimal priceCalculation( Map<String, Object> param,Long skuId,Integer businessScene) {
    //     JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
    //     jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
    //     jdhFinalPriceParam.setChannel((Integer) param.get("channel"));
    //     jdhFinalPriceParam.setUserPin((String) param.get("pin"));
    //     jdhFinalPriceParam.setTenantId((String) param.get("tenantId"));
    //     jdhFinalPriceParam.setCalculateType("order");
    //     if (param.get("patientId") != null) {
    //         jdhFinalPriceParam.setPatientId(String.valueOf(param.get("patientId")));
    //     }
    //     jdhFinalPriceParam.setDiseaseDesc((String) param.get("diseaseDesc"));
    //     if (param.get("departmentCode") != null) {
    //         jdhFinalPriceParam.setSecondDepartmentId(Integer.valueOf(String.valueOf(param.get("departmentCode"))));
    //     }
    //     List<JdhFinalPriceSkuParam> skuParamList = Lists.newArrayList();
    //     JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam();
    //     jdhFinalPriceSkuParam.setSkuId(skuId.toString());
    //     jdhFinalPriceSkuParam.setBusinessScene(businessScene);
    //     skuParamList.add(jdhFinalPriceSkuParam);
    //     jdhFinalPriceParam.setSkuParamList(skuParamList);
    //     JdhFinalPriceResultDTO jdhFinalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
    //     if(Objects.nonNull(jdhFinalPriceResultDTO) &&
    //             org.apache.commons.collections.MapUtils.isNotEmpty(jdhFinalPriceResultDTO.getFeeMap()) &&
    //             Objects.nonNull(jdhFinalPriceResultDTO.getFeeMap().get(String.valueOf(skuId)))){
    //         JdhFinalPriceSkuFeeDetailDTO finalPrice = jdhFinalPriceResultDTO.getFeeMap().get(String.valueOf(skuId));
    //         return finalPrice.getFinalPrice();
    //     }
    //     return null;
    // }

    private void buildOldTxt(Map<String, Object> result, BigDecimal amount) {
        result.put("popupsTitle", "服务升级询问");
        result.put("jdUpgradeTitle", "升级至京东医生");
        result.put("jdUpgradeSubTitle", "精选三甲医院医生");
        result.put("jdUpgradeSubTitle2", "或京东自营全职医生");
        result.put("jdUpgradeApplauseRate", "服务好评率99.99%");
        result.put("jdUpgradePeopleCounting", "已有10万+人选择升级");
        result.put("jdUpgradeRedeemCouponsBottomText", "本次将使用1次问诊权益抵扣￥" + amount);
        result.put("jdUpgradeIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/233367/18/13558/5096/65e6dc3aF28f854bd/57161c2fe941f330.png");
        result.put("forgoingUpgradeTitle", "放弃升级");
        result.put("forgoingUpgradeSubTitle", "二甲医院医生");
        result.put("forgoingUpgradeApplauseRate", "服务好评率97%");
        result.put("forgoingUpgradeBottomText", "本次将使用1次问诊权益免费问诊");
        result.put("forgoingUpgradeIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/107718/27/38015/2654/65e6dc39Fd83e034c/9d4dbfcd9723b615.png");
    }
    private void buildNewTxt(Map<String, Object> result, UserRightItemAllFieldDTO userBeneficial,String pin,Long secondDeptId,ExchangedAssetParam exchangedAssetParam) {
        // 校验科室是否有服务能力
        result.put("departmentDoctor", Boolean.TRUE);
        try {
            String paramConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JDDOCTOR_CONFIG_PARAM, "{\"doctorCount\":1}");
            TopThreeParam topThreeParam = JsonUtil.parseObject(paramConfig, TopThreeParam.class);
            QueryJdDoctorParam doctorCapabilityParam = new QueryJdDoctorParam();
            doctorCapabilityParam.setSecondDepartmentCode(secondDeptId);
            doctorCapabilityParam.setTenantType("JD8888");
            Integer doctorCount = triageDiagLimitExportRpc.checkJdDoctorCapability(doctorCapabilityParam);
            result.put("departmentDoctor", doctorCount >= topThreeParam.getDoctorCount());
            result.put("popupsSubTitle", "升级服务，医生更专业，主动关怀更贴心");
            if (doctorCount < topThreeParam.getDoctorCount()) {
                result.put("popupsSubTitle", "当前京东医生繁忙，暂不可升级服务");
            }
        } catch (Exception e) {
            logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】校验科室是否有服务能力发生异常", pin, e);
        }
        AssetInfoDTO assetInfo = new AssetInfoDTO();
        try {
            assetInfo = assetInfoQueryExportRpc.queryExchangedAsset("FrontFassPlusExChangeZeroYuanServiceUpgrade", exchangedAssetParam);
        } catch (Exception e) {
            logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade assetInfoQueryExportRpc.queryExchangedAsset发生异常自动降级！", e);
        }
        if (Objects.isNull(assetInfo) || Objects.isNull(assetInfo.getAmount())) {
            logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】获取兑换虚拟资产信息失败！", pin);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExChangeZeroYuanServiceUpgrade_error, String.format("0元升级卡片信息获取兑换虚拟资产信息失败！ pin=%s, logId=%s", pin, MDC.get(SystemConstant.RX_LOGID)));
            return;
        }
        result.put("popupsTitle", "您有优惠可用，请选择是否升级？");
        result.put("jdUpgradeTitle", "升级至京东医生");
        result.put("jdUpgradeSubTitle", "服务好评率99.99%");
        result.put("jdUpgradeSubTitle2", "或京东自营全职医生");
        result.put("jdUpgradeApplauseRate", "精选三甲及自营医生");
        result.put("jdUpgradePeopleCounting", "已有10万+人选择升级");
        result.put("jdUpgradeRedeemCouponsBottomText", "本次将使用1次问诊权益抵扣￥" + assetInfo.getAmount());
        result.put("jdUpgradeIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/233367/18/13558/5096/65e6dc3aF28f854bd/57161c2fe941f330.png");
        result.put("forgoingUpgradeTitle", "放弃升级");
        result.put("forgoingUpgradeSubTitle", "二甲医院医生");
        result.put("forgoingUpgradeBottomText", "本次将使用1次问诊权益免费问诊");
        result.put("forgoingUpgradeIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/107718/27/38015/2654/65e6dc39Fd83e034c/9d4dbfcd9723b615.png");
        result.put("jdUpgradePlusText", "PLUS优惠￥10");
        result.put("integralExchangeStatus",1);
        String extend = userBeneficial.getExtend();
        if(StringUtil.isNotBlank(extend)){
            try {
                JSONObject ex = JsonUtil.parseObject(extend);
                if(Objects.equals("virtualRight",ex.getString("specialFlag"))){
                    result.put("integralExchangeStatus",2);
                    result.put("jdUpgradeRedeemCouponsBottomText", "积分抵10元");
                    result.put("forgoingUpgradeBottomText", "积分兑换本单免费");
                }
            }catch (Exception e){

            }
        }

    }
    private void buildTxtV2(Map<String, Object> result, UserRightItemAllFieldDTO userBeneficial,String pin,Long secondDeptId,ExchangedAssetParam exchangedAssetParam) {
        // 校验科室是否有服务能力
        result.put("departmentDoctor", Boolean.TRUE);
        try {
            String paramConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JDDOCTOR_CONFIG_PARAM, "{\"doctorCount\":1}");
            TopThreeParam topThreeParam = JsonUtil.parseObject(paramConfig, TopThreeParam.class);
            QueryJdDoctorParam doctorCapabilityParam = new QueryJdDoctorParam();
            doctorCapabilityParam.setSecondDepartmentCode(secondDeptId);
            doctorCapabilityParam.setTenantType("JD8888");
            Integer doctorCount = triageDiagLimitExportRpc.checkJdDoctorCapability(doctorCapabilityParam);
            result.put("departmentDoctor", doctorCount >= topThreeParam.getDoctorCount());
            result.put("popupsSubTitle", "升级服务，秒级响应，好评99%");
            if (doctorCount < topThreeParam.getDoctorCount()) {
                result.put("popupsSubTitle", "当前京东医生繁忙，暂不可升级服务");
            }
        } catch (Exception e) {
            logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】校验科室是否有服务能力发生异常", pin, e);
        }
        AssetInfoDTO assetInfo = new AssetInfoDTO();
        try {
            assetInfo = assetInfoQueryExportRpc.queryExchangedAsset("FrontFassPlusExChangeZeroYuanServiceUpgrade", exchangedAssetParam);
        } catch (Exception e) {
            logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade assetInfoQueryExportRpc.queryExchangedAsset发生异常自动降级！", e);
        }
        if (Objects.isNull(assetInfo) || Objects.isNull(assetInfo.getAmount())) {
            logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->用户【{}】获取兑换虚拟资产信息失败！", pin);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExChangeZeroYuanServiceUpgrade_error, String.format("0元升级卡片信息获取兑换虚拟资产信息失败！ pin=%s, logId=%s", pin, MDC.get(SystemConstant.RX_LOGID)));
            return;
        }
        result.put("popupsTitle", "请选择是否升级服务？");
        result.put("jdUpgradeTitle", "升级至京东医生");
        result.put("jdUpgradeSubTitle", "30秒接诊·不限次沟通");
        result.put("jdUpgradeSubTitle2", "或京东自营全职医生");
        result.put("jdUpgradeApplauseRate", "精选三甲及自营医生");
        result.put("jdUpgradePeopleCounting", "已有10万+人选择升级");
        result.put("jdUpgradeRedeemCouponsBottomText", "本次将使用1次问诊权益免费问诊");
        result.put("jdUpgradeIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/233367/18/13558/5096/65e6dc3aF28f854bd/57161c2fe941f330.png");
        result.put("forgoingUpgradeTitle", "放弃升级");
        result.put("forgoingUpgradeSubTitle", "二甲医院医生");
        result.put("forgoingUpgradeBottomText", "本次将使用1次问诊权益免费问诊");
        result.put("forgoingUpgradeIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/107718/27/38015/2654/65e6dc39Fd83e034c/9d4dbfcd9723b615.png");
        result.put("jdUpgradePlusText", "PLUS优惠￥10");
        result.put("integralExchangeStatus",1);
        String extend = userBeneficial.getExtend();
        if(StringUtil.isNotBlank(extend)){
            try {
                JSONObject ex = JsonUtil.parseObject(extend);
                if(Objects.equals("virtualRight",ex.getString("specialFlag"))){
                    result.put("integralExchangeStatus",2);
                    result.put("jdUpgradeRedeemCouponsBottomText", "兑换积分抵10元");
                    result.put("forgoingUpgradeBottomText", "兑换积分本单免费");
                }
            }catch (Exception e){

            }
        }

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
                String extend = userRightItemAllFieldDTO.getExtend();
                if(StringUtil.isNotBlank(extend)){
                    try {
                        JSONObject ex = JsonUtil.parseObject(extend);
                        ex.put("specialFlag",userServicePackageAllFieldDTO.getSpecialFlag());
                        userRightItemAllFieldDTO.setExtend(ex.toJSONString());
                    }catch (Exception e){
                        logger.error("FrontFassPlusExChangeZeroYuanServiceUpgrade->getUserBeneficialDTOS->业务异常, userServicePackageAllFieldDTOS",e);
                    }
                }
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
