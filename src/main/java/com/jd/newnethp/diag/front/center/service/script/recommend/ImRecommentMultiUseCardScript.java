package com.jd.newnethp.diag.front.center.service.script.recommend;

import com.google.common.collect.Lists;
import com.jd.health.management.platform.employee.export.dto.ServicePackageInfoDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.jdbc.common.util.CollectionUtils;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.rpc.HmpCommonServicePackageApiServiceRpc;
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.content.common.util.DateUtils;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * @Author liliting1
 * @Date 2025/7/31
 * @Description:
 * @Version 1.0
 */
public class ImRecommentMultiUseCardScript extends SingletonScript {


    @Autowired
    private UserAccountForAppRpc userAccountForAppRpc;

    @Autowired
    private HmpCommonServicePackageApiServiceRpc hmpCommonServicePackageApiServiceRpc;
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private EnvUtil envUtil;

    @Override
    public Object run(Binding binding) {
        String userPin = (String)binding.getVariable("userPin") ;
        DiagInfoDTO diagInfoDTO = (DiagInfoDTO)binding.getVariable("diagInfoDTO");
        Boolean isPlus = (Boolean )binding.getVariable("isPlus") ;
        Map map = buildTimesCardService(userPin, diagInfoDTO, isPlus);
        return map;
    }

    /**
     *
     * 仅在场景值订单{x}问诊结束/问诊取消后，判断账户内是否有生效中的京东医生多次卡权益，若没有则在{y}内展示。超出{y}后不再露出。
     * x，取问诊单场景值bussinessScene，支持ducc可配
     * y，取问诊结束后计时时长，暂定1h
     * @param userPin
     * @param diagInfoDTO
     * @return
     */

    private Map buildTimesCardService(String userPin, DiagInfoDTO diagInfoDTO,Boolean isPlus) {
        List<Integer> businessLists = Lists.newArrayList(114,115,6,476,297);
        Map<String, Object> extendData = new HashMap<>();
        try {
            Date now = new Date();
            // 查询用户的次卡服务包，如果存在次卡服务包，展示次卡剩余次数等
            List<UserServicePackageAllFieldDTO> userServicePackageAllField = userAccountForAppRpc.queryBeneficialListWithPackage(this.getUserServicePackageCommonParam(userPin));
            // 如果次卡服务包配置不为null 且在生效范围内  则不漏出次卡服务
            if (CollectionUtils.isNotEmpty(userServicePackageAllField)){
                Date serviceEndDate = userServicePackageAllField.get(0).getServiceEnd();
                // 服务包在有效范围内
                if (DateUtil.compareDate(serviceEndDate,now) > 0){
                    logger.info("ImRecommentMultiUseCardScript->buildTimesCardService|存在已购次卡服务，return");
                    return null;
                }
            }
            // 问诊单信息
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);

            if (!businessLists.contains(innerBusinessData.getBusinessScene())){
                return null;
            }
            Date date = null;
            if ( DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())
                    && CancelStatusEnum.DEFAULT.getCancelStatus().equals(diagInfoDTO.getCancelStatus())){
                Date diagnoseEndTime = diagInfoDTO.getDiagnoseEndTime();
                date = diagnoseEndTime;
                // todo 提测后删除
                if (DateUtil.compareDate(DateUtils.addHours(diagnoseEndTime,1),now) < 0){
                    // 问诊结束超过一小时，不展示次卡
                    logger.info("ImRecommentMultiUseCardScript->buildTimesCardService|距离问诊结束已经超过1小时，不展示次卡服务,diagId={}",diagInfoDTO.getPlatformDiagId());
                    return  null;
                }
            }else if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus())){
                // 问诊取消超过一小时，不展示次卡
                Date cancelTime = diagInfoDTO.getCancelTime();
                date = cancelTime;
                logger.info("ImRecommentMultiUseCardScript->buildTimesCardService|cancelTime={}",cancelTime);
                if (DateUtil.compareDate(DateUtils.addHours(cancelTime,1),now) < 0){
                    logger.info("ImRecommentMultiUseCardScript->buildTimesCardService|距离问诊取消已经超过1小时，不展示次卡服务,diagId={}",diagInfoDTO.getPlatformDiagId());
                    return  null;
                }
            }

            String stringConfig = duccUtil.getStringConfig(DuccResource.SUBMIT_ORDER_CARD_GROUP
                    , DuccConstant.TIMES_CARD_SHOW_CONFIG, "{}");
            Map map = new HashMap();

            // 走次卡的二级科室、 inquiryGuideScene
            Map config = JsonUtil.parseObject(stringConfig, Map.class);
            //京东医生次卡
            String imageTextSkuNo = config.get("diagAfterImageTimesCardSkuId").toString();

            if (isPlus){
                imageTextSkuNo = config.get("plusDiagAfterImageTimesCardSkuId").toString();
                map.put("isPlus",true);
            }
            String finalSkuNo = imageTextSkuNo;
            CompletableFuture<ServicePackageInfoDTO> servicePackageInfoDTOCompletableFuture =
                    CompletableFuture.supplyAsync(() -> hmpCommonServicePackageApiServiceRpc.queryServicePackageDetailBySkuNo(finalSkuNo), threadPoolTaskExecutor);


            ServicePackageInfoDTO servicePackageInfoDTO = servicePackageInfoDTOCompletableFuture.get(1000, TimeUnit.MILLISECONDS);

            List list = new ArrayList();

            if (servicePackageInfoDTO != null) {
                map.put("multiUseCardName",servicePackageInfoDTO.getName());
                map.put("multiUseCardDesc","诊后专享");
                String url = "https://laputa.jd.com/multipleBenefit/pages/index/index?skuNo=%s&diagId=%s";
                if (envUtil.isYfb()){
                    url = "https://laputa-yf.jd.com/multipleBenefit/pages/index/index?skuNo=%s&diagId=%s";
                }
                url = String.format(url, finalSkuNo,diagInfoDTO.getPlatformDiagId());
                map.put("jumpUrl",url);
                map.put("multiUseCardSkuNo",finalSkuNo);
                map.put("multiUseCardScene",867);
                Date diagAfterOneHourDate = DateUtil.addHours(date, 1);
                //Date diagAfterOneHourDate = DateUtil.addMinutes(date, 10);
                long remainTime = diagAfterOneHourDate.getTime() - System.currentTimeMillis();
                map.put("remainTime",remainTime);
                map.put("btnText","去购买");
                map.put("packageId",servicePackageInfoDTO.getConfigId());

                logger.info("ImRecommentMultiUseCardScript->buildTimesCardService|map={}",JsonUtil.toJSONString(map));

            }
            if (MapUtils.isNotEmpty(map)){
                list.add(map);
            }
            if (CollectionUtil.isNotEmpty(list)){
                extendData.put("multiUseCardServiceTitle","诊后限时特惠");
                extendData.put("multiUseCardService",list);
            }
        }catch (Throwable e){
            logger.error("ImRecommendServiceExtendScript.businessFastDiagCard",e);
        }

        return extendData;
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
