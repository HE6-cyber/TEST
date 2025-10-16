package com.jd.newnethp.diag.front.center.script.multiUseCard

import com.alibaba.fastjson.JSON
import com.google.common.collect.Maps
import com.jd.health.management.platform.employee.export.dto.GroupRightPackageDTO
import com.jd.health.management.platform.employee.export.dto.ServicePackageInfoDTO
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum
import com.jd.medicine.base.common.util.DateUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.common.exchange.rpc.HmpCommonServicePackageApiServiceRpc
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor

import javax.annotation.Resource
import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
/**
 * 次卡主页
 * 次卡服务包落地页
 * author liliting1
 * TimesCardMainPage
 * prd：https://joyspace.jd.com/pages/OgSYHRgMIi5yEgZbmTrP
 * 接口文档：https://joyspace.jd.com/pages/VEOKXUDQiOWAlroKnErt
 * @date 2025/7/30 17:23
 */
public class MultiUseCardMainPage extends SingletonScript{

    @Autowired
    private HmpCommonServicePackageApiServiceRpc hmpCommonServicePackageApiServiceRpc;


    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;


    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;


    @Override
    public Object run(Binding binding) {
        logger.info("MultiUseCardMainPage -> run:{}", JSON.toJSONString(binding));
        String userPin = binding.getVariable("pin") as String;
        String skuNo = binding.getVariable("skuNo") as String;
        Long diagId = binding.getVariable("diagId") as Long;
        if (StringUtil.isEmpty(skuNo) || StringUtil.isEmpty(userPin)) {
            return null
        }
        String tenantType = binding.getVariable("tenantType") as String;

        Map<String, Object> result = Maps.newHashMap();

        CompletableFuture<ServicePackageInfoDTO> servicePackageInfoDTOCompletableFuture =
                CompletableFuture.supplyAsync(() -> hmpCommonServicePackageApiServiceRpc.queryServicePackageDetailBySkuNo(skuNo), threadPoolTaskExecutor);


        ServicePackageInfoDTO servicePackageInfoDTO = servicePackageInfoDTOCompletableFuture.get(1000, TimeUnit.MILLISECONDS);
        if (Objects.isNull(servicePackageInfoDTO)){
            return null;
        }
        List<GroupRightPackageDTO>  groups = servicePackageInfoDTO.getGroups();
//        if (CollectionUtil.isEmpty(groups)){
//            return null;
//        }
        if (Objects.nonNull(diagId)){
            DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(userPin, diagId);
            if (Objects.nonNull(diagInfoDTO)){
                Date date = null;
                if ( DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())
                        && CancelStatusEnum.DEFAULT.getCancelStatus().equals(diagInfoDTO.getCancelStatus())){
                    Date diagnoseEndTime = diagInfoDTO.getDiagnoseEndTime();
                    date = diagnoseEndTime;
                }else if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus())){
                    // 问诊取消超过一小时，不展示次卡
                    Date cancelTime = diagInfoDTO.getCancelTime();
                    date = cancelTime;
                }
                Date diagAfterOneHourDate = DateUtil.addHours(date, 1);
                long remainTime = diagAfterOneHourDate.getTime() - System.currentTimeMillis();
                if (remainTime < 0){
                    remainTime = 30 * 60 * 1000;
                }
                result.put("remainTime",remainTime);
            }
        }

        //卡片标题部分
        result.put("pageTitle","多次卡服务套餐")
        Map<String, Object> cardMap = Maps.newHashMap()
        cardMap.put("cardTitle",servicePackageInfoDTO.getName());
        cardMap.put("subTitleIcon","");
        if (BeneficialProviderExportEnum.JDDOCTOR_CARD.getCode() == servicePackageInfoDTO.getRightProvider()) {
            cardMap.put("cardSubTitle1","精选三甲及京东全职医生，两单回本");
            result.put("useScope","适用于京东医生图文问诊");

        }else {
            cardMap.put("cardSubTitle1","面对面视频沟通，两单回本");
            result.put("useScope","适用于极速视频问诊");
        }


        /** （YEAR(1, "年") QUARTER(2, "季"),MONTH(3, "月"),DAY(4, "天"),）*/
        Integer type = servicePackageInfoDTO.getShowValidityType();
        Integer period = servicePackageInfoDTO.getShowValidityPeriod();
        Date nowDate = new Date();
        Date endDate = new Date();


        if(type == 1){
            endDate = DateUtil.addYears(nowDate,period);
        } else if (type == 2){
            endDate = DateUtil.addMonths(nowDate,period * 3);
        }else if (type == 3){
            endDate = DateUtil.addMonths(nowDate,period);
        }else if(type == 4){
            endDate = DateUtil.addDays(nowDate,period);
        }
        // 计算服务包到服务包有效时间的天数
        period = Duration.ofMillis(endDate.getTime() - nowDate.getTime() ).toDays() ;

        result.put("multiUseCardServiceDesc","1、京东医生多次卡仅可适用于抵扣京东医生图文问诊产生的咨询费用；极速视频多次卡仅可适用于抵扣极速视频的咨询费用\n" +
                "2、多次卡"+period+"天内有效，请在有效期内使用。" +
                "3、购买后您可在下次问诊时直接使用也可在“京东APP-我的服务”查看并使用\n" +
                "4、其他适用问题，请<a href=\"\">联系客服</a>");


        cardMap.put("cardSubTitle2","24小时可用，购后"+period+"天内有效");

        //卡片价格部分
//        JdhFinalPriceParam param = new JdhFinalPriceParam();
//        param.setUserPin(userPin);
//        param.setTenantId(StringUtil.isNotEmpty(tenantType) ? tenantType : PatientHallAssembler.TEND_ID);
//        param.setFirstCalculate(true);
//        param.setChannel(channel);
//        List<JdhFinalPriceSkuParam> skuParamList = new ArrayList<>();
//        JdhFinalPriceSkuParam priceSkuParam = new JdhFinalPriceSkuParam();
//        priceSkuParam.setSkuId(skuNo);
//        priceSkuParam.setSkuType("multiUseCard");
//        priceSkuParam.setBusinessScene(115);
//        //todo 服务包的价格 priceSkuParam  需要等锋哥确认，目前还没有
//        skuParamList.add(priceSkuParam);
//        param.setSkuParamList(skuParamList);
//        param.setCalculateType("order");
//        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(param);
//        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
//        // 循环设定价格、优惠券
//        for (JdhFinalPriceSkuParam itemDTO : skuParamList) {
//            JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(itemDTO.getSkuId()));
//            if (Objects.isNull(feeDetailDTO)) {
//                continue;
//            }
//            //services.setPlatformDiscountChainName("predictBatch_00");
//            //services.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
//            cardMap.put("jdhFinalPriceFlag","jdhFinalPrice");
//            cardMap.put("currentPrice",feeDetailDTO.getFinalPrice().toPlainString());
//            cardMap.put("jdPrice",feeDetailDTO.getSkuPrice().toPlainString());
//            GroupRightPackageDTO groupRightPackageDTO = groups.get(0);
//            Integer num = groupRightPackageDTO.getTotalNum();
//            BigDecimal skuPrice = feeDetailDTO.getSkuPrice();
//            cardMap.put("linePrice",(skuPrice * num));
//            cardMap.put("pricePrefix","¥");
//            //费用明细
//            result.put("timesCardPrice",feeDetailDTO.getFinalPrice().toPlainString());
//            result.put("timesCardCouponList",feeDetailDTO.getCanUseCouponList());
//
//        }
        result.put("multiCard",cardMap);
        return result
    }
}
