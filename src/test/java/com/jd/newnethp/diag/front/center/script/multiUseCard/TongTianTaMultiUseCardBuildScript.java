package com.jd.newnethp.diag.front.center.script.multiUseCard;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.GroupRightPackageDTO;
import com.jd.health.management.platform.employee.export.dto.ServicePackageInfoDTO;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.newnethp.diag.common.exchange.rpc.HmpCommonServicePackageApiServiceRpc;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 通天塔次卡服务构建
 * author liliting1
 * TongTianTaTimesCardBuildScript
 * prd：https://joyspace.jd.com/pages/OgSYHRgMIi5yEgZbmTrP
 * 接口文档：https://joyspace.jd.com/pages/VEOKXUDQiOWAlroKnErt
 * @Version 1.0
 */
public class TongTianTaMultiUseCardBuildScript extends SingletonScript {

    @Autowired
    private HmpCommonServicePackageApiServiceRpc hmpCommonServicePackageApiServiceRpc;


    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;


    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private EnvUtil envUtil;

    @Override
    public Object run(Binding binding) {

        String userPin = (String) binding.getVariable("pin");

        String tenantType = (String) binding.getVariable("tenantType");

        Map<String, Object> result = Maps.newHashMap();
        try {

            // 是否是plus用户
            CompletableFuture<Boolean> isPlusFuture =
                    CompletableFuture.supplyAsync(() -> this.isPlus(userPin), threadPoolTaskExecutor);

            Boolean isPlus = isPlusFuture.get(300, TimeUnit.MILLISECONDS);

            String stringConfig = duccUtil.getStringConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP
                    , DuccConstant.TIMES_CARD_SHOW_CONFIG, "{}");

            // 走次卡的二级科室、 inquiryGuideScene
            Map map = JsonUtil.parseObject(stringConfig, Map.class);
            //京东医生次卡
            String imageTextSkuNo = map.get("imageTimesCardSkuId").toString();
            // 极速视频次卡
            String videoSkuNo = map.get("videoTimesCardSkuId").toString();
            result.put("isPlus",false);
            if (isPlus){
                 imageTextSkuNo = map.get("plusImageTimesCardSkuId").toString();
                 videoSkuNo = map.get("plusVideoTimesCardSkuId").toString();
                 result.put("isPlus",true);
            }

            String finalImageTextSkuNo = imageTextSkuNo;
            CompletableFuture<ServicePackageInfoDTO> imageTextServicePackageInfoDTOCompletableFuture =
                    CompletableFuture.supplyAsync(() -> hmpCommonServicePackageApiServiceRpc.queryServicePackageDetailBySkuNo(finalImageTextSkuNo), threadPoolTaskExecutor);

            String finalVideoSkuNo = videoSkuNo;
            CompletableFuture<ServicePackageInfoDTO> videoServicePackageInfoDTOCompletableFuture =
                    CompletableFuture.supplyAsync(() -> hmpCommonServicePackageApiServiceRpc.queryServicePackageDetailBySkuNo(finalVideoSkuNo), threadPoolTaskExecutor);

            List<CompletableFuture> futureList = new ArrayList<>();
            futureList.add(imageTextServicePackageInfoDTOCompletableFuture);
            futureList.add(videoServicePackageInfoDTOCompletableFuture);

            CompletableFuture<Void> f = CompletableFuture.allOf(futureList.toArray(new CompletableFuture[]{}));

            ServicePackageInfoDTO imageTextServicePackageInfo = null;
            imageTextServicePackageInfo = imageTextServicePackageInfoDTOCompletableFuture.get(1000, TimeUnit.MILLISECONDS);
            ServicePackageInfoDTO videoServicePackageInfoDTO = videoServicePackageInfoDTOCompletableFuture.get(1000, TimeUnit.MILLISECONDS);

            List<GroupRightPackageDTO> groups = imageTextServicePackageInfo.getGroups();
            if (CollectionUtil.isEmpty(groups)){
                return null;
            }
            result.put("pageTitle","多次卡服务套餐");
            result.put("serviceIntroPicUrl","");

            //图文次卡 + 视频次卡
            List<Map> list = new ArrayList<>();
            Map<String,Object> imageMultiUseCard = new HashMap<>();
            Map<String,Object> videoMultiUseCard = new HashMap<>();

            imageMultiUseCard.put("cardName",imageTextServicePackageInfo.getName());
            imageMultiUseCard.put("cardDesc",imageTextServicePackageInfo.getDescription());
            imageMultiUseCard.put("buttonText","立即购买");
            String url = "https://laputa.jd.com/multipleBenefit/pages/index/index?skuNo="+imageTextSkuNo;
            if(envUtil.isYfb()){
                 url = "https://laputa-yf.jd.com/multipleBenefit/pages/index/index?skuNo="+imageTextSkuNo;
            }
            imageMultiUseCard.put("jumpUrl",url);
            imageMultiUseCard.put("cardIcon","https://s2-relay.360buyimg.com/relay/c/cut/7/6970a2673684d618d2094b218b5ede3a");
            imageMultiUseCard.put("skuNo",imageTextSkuNo);
            list.add(imageMultiUseCard);

             url = "https://laputa.jd.com/multipleBenefit/pages/index/index?skuNo="+videoSkuNo;
            if(envUtil.isYfb()){
                url = "https://laputa-yf.jd.com/multipleBenefit/pages/index/index?skuNo="+videoSkuNo;
            }
            videoMultiUseCard.put("cardName",videoServicePackageInfoDTO.getName());
            videoMultiUseCard.put("cardDesc",videoServicePackageInfoDTO.getDescription());
            videoMultiUseCard.put("buttonText","立即购买");
            videoMultiUseCard.put("jumpUrl",url);
            videoMultiUseCard.put("cardIcon","https://img11.360buyimg.com/imagetools/jfs/t1/333518/9/10893/5338/68be984cF0b9bf188/1316c3832fd963cc.png");
            videoMultiUseCard.put("skuNo",videoSkuNo);


            list.add(videoMultiUseCard);
            result.put("multiUseCardList",list);

            /** （YEAR(1, "年") QUARTER(2, "季"),MONTH(3, "月"),DAY(4, "天"),）*/
            Integer type = imageTextServicePackageInfo.getShowValidityType();
            Integer period = imageTextServicePackageInfo.getShowValidityPeriod();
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
            period = Math.toIntExact(Duration.ofMillis(endDate.getTime() - nowDate.getTime() ).toDays());


            // 服务说明
            result.put("multiUseCardServiceDesc","1、京东医生多次卡仅可适用于抵扣京东医生图文问诊产生的咨询费用；极速视频多次卡仅可适用于抵扣极速视频的咨询费用\n" +
                    "2、多次卡"+period+"天内有效，请在有效期内使用。" +
                    "3、购买后您可在下次问诊时直接使用也可在“京东APP-我的服务”查看并使用\n" +
                    "4、其他适用问题，请<a href=\"\">联系客服</a>");


            return result;
        } catch (Exception e) {
            logger.info("TongTianTaMultiUseCardBuildScript->run|error",e);
        }
        return null;
    }

    private Integer isPlusUser(String userPin) {
        PlusBeneficialRemainParamDTO paramDTO = new PlusBeneficialRemainParamDTO();
        paramDTO.setUserPin(userPin);
        paramDTO.setBeneficialProviderList(Lists.newArrayList(16, 202));
        PlusBeneficialRemainDTO dto = beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemainV2(paramDTO);
        if (dto != null){
            return dto.getCount();
        }
        return 0;
    }
    private Boolean isPlus(String userPin) {
        return isPlusUser(userPin) > 0;
    }


}
