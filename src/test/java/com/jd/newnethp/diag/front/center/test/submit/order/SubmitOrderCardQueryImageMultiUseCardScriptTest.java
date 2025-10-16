package com.jd.newnethp.diag.front.center.test.submit.order;

import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.ServicePackageInfoDTO;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.common.exchange.rpc.HmpCommonServicePackageApiServiceRpc;
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.script.submitordercard.initdata.SubmitOrderCardQueryImageMultiUseCardScript;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam;
import groovy.lang.Binding;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 查询次卡服务配置信息
 * @author liliting1
 * @data 2025年08月28日
 */
@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({MockUtil.class})
public class SubmitOrderCardQueryImageMultiUseCardScriptTest  {
    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardQueryImageMultiUseCardScriptTest.class);

    @InjectMocks
    private UserAccountForAppRpc userAccountForAppRpc;

    @InjectMocks
    private HmpCommonServicePackageApiServiceRpc hmpCommonServicePackageApiServiceRpc;

    @InjectMocks
    private DuccUtil duccUtil;

    @InjectMocks
    private GrayscaleService grayscaleService;

    @InjectMocks
    private FinalPriceExportRpc finalPriceExportRpc;

    @InjectMocks
    private VegaService vegaService;


    @InjectMocks
    SubmitOrderCardQueryImageMultiUseCardScript submitOrderCardQueryImageMultiUseCardScript;


    @Test
    public  void test1(){
        Binding binding = new Binding();
        binding.setProperty("userPin", "plus-154");
        binding.setProperty("tenantType", "JD8888");
        binding.setProperty("patientId", 13476349244197l);
        binding.setProperty("businessScene", 118);
        binding.setProperty("channel", 2);
        binding.setProperty("departmentCode", 7300035);
        binding.setProperty("firstDepartmentCode", 4);
        binding.setProperty("diseaseDesc", "秒问京医猜你想问1");
        Map<String,Object> map = new HashMap<>();
        map.put("systemId","ios");
        map.put("hy_entry","Myservice_MyJDAskDoc");
        binding.setProperty("extendedParam",map);
        //{"businessScene":118,"channel":2,"departmentCode":7300035,"diseaseDesc":"秒问京医猜你想问1"
        // ,"extendedParam":{"systemId":"ios","hy_entry":"Myservice_MyJDAskDoc"},
        // "firstDepartmentCode":4,"patientId":13476349244197,"tenantType":"JD8888","userPin":"plus-154"}

        submitOrderCardQueryImageMultiUseCardScript.run(binding);
    }
    /**
     * 提单卡展示次卡逻辑
     * 1、已购买的，展示次卡剩余次数
     * 2、没有购买的，展示次卡服务包
     * @param binding
     * @return
     */

    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = (SubmitOrderCardInitDataContext) binding.getVariable("context");
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        logger.info("SubmitOrderCardQueryImageMultiUseCardScript->run-inter|paramVal={}",JsonUtil.toJSONString(paramVal));

        String userPin = context.getUserPin();
        Map<String,Object> result = Maps.newConcurrentMap();
        Map<String,Object> timesCardServicePackageInfoMap = new HashMap();
        // plus 权益
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("plusBeneficial", UserBeneficialDTO.class);

        /* ===============================================购后-start （存在多次卡）==============================================*/
        // 查询用户的次卡服务包，如果存在次卡服务包，展示次卡剩余次数等
        List<UserServicePackageAllFieldDTO> userServicePackageAllField = userAccountForAppRpc.queryBeneficialListWithPackage(this.getUserServicePackageCommonParam(userPin));
        // 如果次卡服务包配置不为null
        if (CollectionUtils.isNotEmpty(userServicePackageAllField)) {
            Set<UserServicePackageAllFieldDTO> imageTimesCardServicePackage = userServicePackageAllField.stream().filter(this::checkConfig).collect(Collectors.toSet());
            //对剩余次数求和
            if (CollectionUtils.isNotEmpty(imageTimesCardServicePackage)){
                Integer sum = imageTimesCardServicePackage.stream().map(e -> e.getRemainingNum()).reduce(Integer::sum).get();
                logger.info("SubmitOrderCardQueryImageMultiUseCardScript->run|图文次卡服务不为null,pin={},sum={}",userPin,sum);
                if (sum  > 0){
                    result.put("hasImageMultiUseCard",true);
                    UserServicePackageAllFieldDTO userServicePackageAllFieldDTO = userServicePackageAllField.get(0);
                    List<UserRightItemAllFieldDTO> rightItems = userServicePackageAllFieldDTO.getRightItems();
                    UserRightItemAllFieldDTO userRightItemAllFieldDTO = rightItems.get(0);
                    Long businessRightItemId = userRightItemAllFieldDTO.getBusinessRightItemId();
                    Long recordId = userRightItemAllFieldDTO.getRecordId();
                    timesCardServicePackageInfoMap.put("servicePackageRecordId",recordId);
                    timesCardServicePackageInfoMap.put("beneficialId",businessRightItemId);
                    timesCardServicePackageInfoMap.put("hasBuyMultiUseCard",true);
                    timesCardServicePackageInfoMap.put("multiUseCardRemainNum",sum);
                    timesCardServicePackageInfoMap.put("cardTag","多次卡");
                    timesCardServicePackageInfoMap.put("cardTag2","免费问");
                    timesCardServicePackageInfoMap.put("isPlus",true);
                    if (Objects.isNull(userBeneficialDTO)){
                        //如果不是plus用户，提单卡不露出次卡服务，而是在弹层漏出
                        //给前端下发
                        timesCardServicePackageInfoMap.put("isPlus",false);
                        result.put("submitOrderFeeFloatWindow","show");
                    }
                }
            }
            result.put("imageTimesCardServicePackage",timesCardServicePackageInfoMap);
            return result;
        }
        /* ===============================================购后-end==============================================*/


        if (Objects.isNull(userBeneficialDTO)){
            //如果不是plus用户，提单卡不露出次卡服务，而是在弹层漏出
            //给前端下发
            result.put("submitOrderFeeFloatWindow","show");
        }

        //得到ai分诊 的二级科室
        Long departmentCode = paramVal.getDepartmentCode();
        Map<String,Object> extendedParam = paramVal.getExtendedParam();
        String  inquiryGuideScene = "";
        if (MapUtils.isNotEmpty(extendedParam)){
            if (Objects.isNull(extendedParam.get("inquiryGuideScene"))){
                inquiryGuideScene = "default";
            }else {
                inquiryGuideScene = StringUtil.isNotEmpty(extendedParam.get("inquiryGuideScene").toString())
                        ? extendedParam.get("inquiryGuideScene").toString() : "default";
            }

        }
        String stringConfig = duccUtil.getStringConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP
                , DuccConstant.TIMES_CARD_SHOW_CONFIG, "{}");

        // 走次卡的二级科室、 inquiryGuideScene
        Map map = JsonUtil.parseObject(stringConfig, Map.class);
        String tenantId = paramVal.getTenantType();
        Map<String, Object> paramMap = new HashMap<>();
        if(StringUtil.isBlank(tenantId)){
            tenantId = "JD8888";
        }
        paramMap.put("tenantId", tenantId);
        // 检查当前时间是否处于夜间时段内
        paramMap.put("type", "chechCurrentTimeAtNight");
        Map resultMap = (Map)vegaService.executeScript("GetNightTimePeriod", paramMap);
        Boolean isNight = (Boolean) resultMap.get("result");
        List<Integer> departmentCodeList = (List<Integer>) map.get("departmentCodeList");
        if (isNight){
            departmentCodeList = (List<Integer>) map.get("nightDepartmentCodeList");;
        }

        if (Objects.isNull(departmentCode) || !departmentCodeList.contains(Integer.valueOf(departmentCode.toString()))){
            logger.info("SubmitOrderCardQueryImageMultiUseCardScript->run|不走次卡的科室,code={},isNight={}",departmentCode,isNight);
            return null;
        }
        Set<String> inquiryGuideSceneList = (Set<String>) map.get("inquiryGuideScene");

        if (!inquiryGuideSceneList.contains(inquiryGuideScene)){
            logger.info("SubmitOrderCardQueryImageMultiUseCardScript->run|不走次卡的inquiryGuideScene,inquiryGuideScene={}",inquiryGuideScene);
            return null;
        }
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPin(userPin);
        pageABTestDTO.setPageName("showTimesCard");
        //试金石判断 是否需要展示次卡，如果
        PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("SubmitOrderCardQueryImageMultiUseCardScript->run|pageTouchstone={}",JsonUtil.toJSONString(pageTouchstone));
        result.put("pageTouchstone",pageTouchstone);
        if (StringUtil.equals(pageTouchstone.getLabel(),"new2")
                || StringUtil.equals(pageTouchstone.getLabel(),"new3")){

            ServicePackageInfoDTO servicePackageInfoDTO = null;
            // 如果是plus用户，则用plus的sku查询服务包配置信息
            Object plusTimesCardSkuId = map.get("plusImageTimesCardSkuId");
            Object timesCardSkuId = map.get("imageTimesCardSkuId");
            if (Objects.nonNull(userBeneficialDTO)){
                servicePackageInfoDTO = hmpCommonServicePackageApiServiceRpc.queryServicePackageDetailBySkuNo(plusTimesCardSkuId.toString());
                timesCardServicePackageInfoMap.put("tag","plus专享价");
                timesCardServicePackageInfoMap.put("multiUseCardSkuNo",plusTimesCardSkuId);
                timesCardServicePackageInfoMap.put("isPlus",true);
            }else {
                servicePackageInfoDTO = hmpCommonServicePackageApiServiceRpc.queryServicePackageDetailBySkuNo(timesCardSkuId.toString());
                timesCardServicePackageInfoMap.put("multiUseCardSkuNo",timesCardSkuId);
                timesCardServicePackageInfoMap.put("isPlus",false);
            }
            if (servicePackageInfoDTO == null){
                return null;
            }
            timesCardServicePackageInfoMap.put("cardName",servicePackageInfoDTO.getName());
            timesCardServicePackageInfoMap.put("cardDesc","限时特惠，两单回本");
            timesCardServicePackageInfoMap.put("packageId",servicePackageInfoDTO.getConfigId());
            timesCardServicePackageInfoMap.put("multiUseCardScene",866);

            JdhFinalPriceParam param = new JdhFinalPriceParam();
            param.setUserPin(userPin);
            param.setTenantId(StringUtil.isNotEmpty(paramVal.getTenantType()) ? paramVal.getTenantType() : PatientHallAssembler.TEND_ID);
            param.setFirstCalculate(true);
            param.setChannel(paramVal.getChannel());
            List<JdhFinalPriceSkuParam> skuParamList = new ArrayList<>();
            JdhFinalPriceSkuParam priceSkuParam = new JdhFinalPriceSkuParam();
            if (Objects.nonNull(userBeneficialDTO)){
                priceSkuParam.setSkuId(plusTimesCardSkuId.toString());
            }else {
                priceSkuParam.setSkuId(timesCardSkuId.toString());
            }
            priceSkuParam.setBusinessScene(866);
            /**
             * diag:问诊类sku
             * multiUseCard:多次卡sku
             * scale:量表sku
             */
            priceSkuParam.setSkuType("multiUseCard");
            skuParamList.add(priceSkuParam);
            param.setSkuParamList(skuParamList);
            param.setCalculateType("order");
            JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(param);
            logger.info("SubmitOrderCardQueryMultiUseCardScript.run,param={},result={}",JsonUtil.toJSONString(param),JsonUtil.toJSONString(finalPriceResultDTO));
            Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
            JdhFinalPriceSkuFeeDetailDTO jdhFinalPriceSkuFeeDetailDTO = feeMap.get(priceSkuParam.getSkuId());
            if (Objects.nonNull(jdhFinalPriceSkuFeeDetailDTO)){
                timesCardServicePackageInfoMap.put("price",jdhFinalPriceSkuFeeDetailDTO.getFinalPrice());
                // 划线价，总价值
                timesCardServicePackageInfoMap.put("totalValuePrice",jdhFinalPriceSkuFeeDetailDTO.getTotalValuePrice());
            }else {
                timesCardServicePackageInfoMap.put("price",0.01);
                // 划线价，总价值
                timesCardServicePackageInfoMap.put("totalValuePrice",19.9);
            }

            result.put("hasImageMultiUseCard",false);
            result.put("imageTimesCardServicePackage",timesCardServicePackageInfoMap);
            logger.info("SubmitOrderCardQueryImageMultiUseCardScript->run|result={}",JsonUtil.toJSONString(result));
            return result;
        }

        return null;
    }

    private Boolean checkConfig(UserServicePackageAllFieldDTO packageAllFieldDTO){
        Date now = new Date();
        return  DateUtil.compareDate(packageAllFieldDTO.getServiceEnd(),now) > 0 && packageAllFieldDTO.getRemainingNum() > 0;
    }

    private UserServicePackageCommonParam getUserServicePackageCommonParam(String userPin) {
        UserServicePackageCommonParam userServicePackageCommonParam = new UserServicePackageCommonParam();
        List<ServicePackageStatusExportEnum> packageStatusExportEnumList = new ArrayList<>();
        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.EXCHANGED);
        userServicePackageCommonParam.setUserPin(userPin);
        userServicePackageCommonParam.setIsQueryVirtualRight(Boolean.TRUE);
        userServicePackageCommonParam.setServicePackageStatusExportEnums(packageStatusExportEnumList);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnums = new ArrayList<>();
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.JDDOCTOR_CARD);
        userServicePackageCommonParam.setBeneficialProviderExportEnums(beneficialProviderExportEnums);
        return userServicePackageCommonParam;
    }

}
