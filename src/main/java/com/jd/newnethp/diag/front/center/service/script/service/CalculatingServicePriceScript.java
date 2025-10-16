package com.jd.newnethp.diag.front.center.service.script.service;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.service.beneficial.BeneficialJdPlus;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.tp.common.utils.Objects;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.NethpPlatformDiagFeeDTO;
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceFeeItemParam;
import com.jdh.nethp.doctor.base.client.param.doctorservice.DoctorServiceFeeParam;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 计算基础图文服务价格
 * 先查询医生定向服务费明细接口获取平台服务费的加价金额
 * 查询医生定向服务费明细接口文档：http://nethp.document.jd.com/docs/home/1346350057249157/1448141384365828
 * 再查询算法接口计算价格
 * 算法接口文档：
 * https://joyspace.jd.com/pages/CFh8GQvaLIY84sHpwRDh
 * https://joyspace.jd.com/pages/HbA6gx9FsRbiAO4M2hmz
 * @author pengdeman
 */
public class CalculatingServicePriceScript extends SingletonScript {

    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;
    @Autowired
    AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private BeneficialJdPlus beneficialJdPlus;

    /**
     * 患者pin
     */
    private static final String PATIENT_PIN = "patientPin";
    /**
     * 医生集合信息，内部包括doctorId、skuId、servicePrice
     */
    private static final String DOCTOR_INFO_LIST = "doctorInfoList";

    @Override
    public Object run(Binding binding) {
        logger.info("CalculatingServicePriceScript->binding={}", JsonUtil.toJSONString(binding));
        Map<String, Map<String, Object>> servicePriceInfo = new HashMap<>();
        // 降级
        if (false) {
            return servicePriceInfo;
        }
        if (!binding.hasVariable(PATIENT_PIN) || !binding.hasVariable(DOCTOR_INFO_LIST)) {
            logger.error("CalculatingServicePriceScript->入参不对！！binding={}", JsonUtil.toJSONString(binding));
            return servicePriceInfo;
        }
        String pageFlag = (String)binding.getVariable("pageFlag");
        String platformDiscountChainName = (String)binding.getVariable("platformDiscountChainName");
        List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) binding.getVariable(DOCTOR_INFO_LIST);
        Map<String, Map<String, Object>> doctorInfoMap = doctorInfoList.stream().collect(Collectors.toMap(doctorInfo -> doctorInfo.get("doctorId") + "_" + doctorInfo.get("skuId"), Function.identity(), (key1, key2) -> key2));
        String patientPin = (String) binding.getVariable(PATIENT_PIN);
        Integer plusBeneficialRemain = beneficialJdPlus.getJdPlusBeneficialSurplusCount(patientPin);

        // 批量查询平台服务费
        DoctorServiceFeeParam doctorServiceFeeParam = new DoctorServiceFeeParam();
        List<DoctorServiceFeeItemParam> itemParams = Lists.newArrayList();
        for(Map<String, Object> doctorInfo : doctorInfoList){
            DoctorServiceFeeItemParam item = new DoctorServiceFeeItemParam();
            item.setDoctorId((Long) doctorInfo.get("doctorId"));
            item.setFeeType("platformFee");
            item.setExtraType("image");
            item.setUserIdentity(plusBeneficialRemain > 0 ? "plus" : "user");
            item.setSkuId(Long.valueOf((String)doctorInfo.get("skuId")));
            itemParams.add(item);

        }
        doctorServiceFeeParam.setDoctorServiceFeeItemParams(itemParams);
//        List<NethpPlatformDiagFeeDTO> platformDiagFees = doctorInfoSearchExportClientServiceRpc.queryDoctorDiagFeeInfo(doctorServiceFeeParam);
//        if (CollectionUtil.isEmpty(platformDiagFees)) {
//            logger.error("CalculatingServicePriceScript->没有查到平台服务费信息！！doctorServiceFeeParam={}", JsonUtil.toJSONString(doctorServiceFeeParam));
//            return servicePriceInfo;
//        }

//        Map<String, NethpPlatformDiagFeeDTO> platformFeeMap = platformDiagFees.stream().collect(Collectors.toMap(e -> new StringBuilder().append(e.getDoctorId()).append("_").append(e.getSkuId()).toString(), e -> e, (key1, key2) -> key2));

        // 批量查询算法
        Map<String, Object> param = new HashMap<>();
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> userInf = new HashMap<>();
        userInf.put("userPin", patientPin);
        userInf.put("userIdentify", plusBeneficialRemain > 0 ? "plus" : "user");
        body.put("userInf", userInf);
        List<Map<String, Object>> scenesInfList = new ArrayList<>();
        Map<String, Object> scenesInfItem = new HashMap<>();
        scenesInfItem.put("sceneType", "image");
        List<Map<String, Object>> docsInfList = new ArrayList<>();
        for(Map<String, Object> doctorInfo : doctorInfoList){
            if (Objects.isNull(doctorInfo.get("doctorId"))) {
                continue;
            }
            String key = doctorInfo.get("doctorId") + "_" + doctorInfo.get("skuId");
//            if (Objects.isNull(platformFeeMap.get(key))) {
//                continue;
//            }
//            NethpPlatformDiagFeeDTO nethpPlatformDiagFeeDTO = platformFeeMap.get(key);

            Map<String, Object> docsInfItem = new HashMap<>();
            docsInfItem.put("docId", doctorInfo.get("doctorId").toString());
            docsInfItem.put("docPrice", doctorInfo.get("servicePrice"));
//            docsInfItem.put("platFee", nethpPlatformDiagFeeDTO.getPrice());
            docsInfItem.put("skuId", doctorInfo.get("skuId"));
            docsInfItem.put("pageFlag",pageFlag);
            docsInfItem.put("secondDepartmentId",doctorInfo.get("secondDepartmentId"));
            docsInfList.add(docsInfItem);
        }
        if (CollectionUtil.isEmpty(docsInfList)) {
            logger.error("CalculatingServicePriceScript->查询算法价格入参为空！！停止继续查询！！！");
            return servicePriceInfo;
        }
        scenesInfItem.put("docsInf", docsInfList);
        scenesInfList.add(scenesInfItem);
        body.put("scenesInf", scenesInfList);
        param.put("scene", "individualPrice");
        if(StringUtil.isBlank(platformDiscountChainName)){
            param.put("chainName", "predictBatch");
        }else{
            param.put("chainName", platformDiscountChainName);
        }

        param.put("body", body);
        Object priceInfoObj = algorithmServiceRpc.inferByJsonString(JsonUtil.toJSONString(param));
        // 算法出错时，他的网关接口，也就是inferByJsonString会返回空串，特殊处理一下
        if (Objects.isNull(priceInfoObj) || Objects.equals("", priceInfoObj)) {
            logger.error("CalculatingServicePriceScript->没有查到算法推荐价格！！param={}", JsonUtil.toJSONString(param));
            return servicePriceInfo;
        }
        Map<String, Object> scenesResult = JsonUtil.parseObject(JsonUtil.toJSONString(priceInfoObj), Map.class);
        if (Objects.isNull(scenesResult.get("scenesResult"))) {
            logger.error("CalculatingServicePriceScript->算法推荐价格信息里没有scenesResult！！");
            return servicePriceInfo;
        }
        List<Map<String, Object>> scenesResultList = (List<Map<String, Object>>) scenesResult.get("scenesResult");
        if (CollectionUtil.isEmpty(scenesResultList) || Objects.isNull(scenesResultList.get(0)) || Objects.isNull(scenesResultList.get(0).get("docsResult"))) {
            logger.error("CalculatingServicePriceScript->算法推荐价格信息里scenesResult中没有数据！！");
            return servicePriceInfo;
        }

        List<Map<String, Object>> docsResult = (List<Map<String, Object>>) scenesResultList.get(0).get("docsResult");
        if (CollectionUtil.isEmpty(docsResult)) {
            logger.error("CalculatingServicePriceScript->算法推荐价格信息里scenesResult中的docsResult没有数据！！");
            return servicePriceInfo;
        }

        // 计算最终价格

        for (Map<String, Object> docsResultItem : docsResult) {
            if (Objects.nonNull(docsResultItem.get("docId")) && Objects.nonNull(docsResultItem.get("skuId")) && Objects.nonNull(docsResultItem.get("finalResult"))) {

                // 埋点信息
                Map<String, Object> eventTracking = new HashMap<>();
                eventTracking.put("individual_price_id", docsResultItem.get("individualPriceId"));
                eventTracking.put("unique_id", docsResultItem.get("uniqueId"));

                String key = docsResultItem.get("docId") + "_" + docsResultItem.get("skuId");

                Map<String, Object> doctorInfo = doctorInfoMap.get(key);
                BigDecimal servicePrice = BigDecimal.valueOf(Double.parseDouble(doctorInfo.get("servicePrice").toString()));
                BigDecimal feePrice = BigDecimal.valueOf(Double.parseDouble(docsResultItem.get("platFee").toString()));
//                NethpPlatformDiagFeeDTO nethpPlatformDiagFeeDTO = platformFeeMap.get(key);
//                if (Objects.isNull(nethpPlatformDiagFeeDTO)) {
//                    // 找不到对应的平台服务费，跳过
//                    eventTracking.put("echo", "未查询到平台服务费");
//                    continue;
//                }
                BigDecimal algorithmPrice = BigDecimal.valueOf(Double.parseDouble(docsResultItem.get("finalResult").toString()));
                logger.info("CalculatingServicePriceScript-run->费用明细，key:{},platformFee:{},algorithmPrice:{}",key,feePrice, algorithmPrice);
                if (algorithmPrice.compareTo(feePrice) > 0) {
                    // 平台立减比平台服务费大，强制将平台立减置为平台服务费的值
                    logger.info("CalculatingServicePriceScript->run->平台立减比平台服务费大，platformFee:{}，algorithmPrice:{}", feePrice, algorithmPrice);
                    algorithmPrice = feePrice;
                    eventTracking.put("echo2", "重置立减");
                }
                // 与产品确认保留一位小数
                BigDecimal finalPrice = servicePrice.add(feePrice).subtract(algorithmPrice).setScale(1, BigDecimal.ROUND_HALF_UP).stripTrailingZeros();
                logger.info("CalculatingServicePriceScript->医生:{} sku:{} 原服务价格:{} 平台服务费:{} 算法价格:{} 最终价格:{}", docsResultItem.get("docId"), docsResultItem.get("skuId"), servicePrice, feePrice, algorithmPrice, finalPrice);
                eventTracking.put("finalPrice", finalPrice);
                Map<String, Object> priceMap = new HashMap<>(3);
                priceMap.put("platformServiceFeeUuid", docsResultItem.get("uniqueId"));
                priceMap.put("platformDeductionAssetUuid", docsResultItem.get("uniqueId"));
                priceMap.put("finalPrice", finalPrice);
                // 算法立减价格
                priceMap.put("algorithmPrice", algorithmPrice);
                priceMap.put("individualPriceId", docsResultItem.get("individualPriceId"));
                eventTracking.put("skuPrice", servicePrice);
                eventTracking.put("platformFee", feePrice);
                eventTracking.put("platformDiscount", algorithmPrice);
                priceMap.put("eventTracking", eventTracking);
                servicePriceInfo.put(key, priceMap);
            }
        }

        logger.info("CalculatingServicePriceScript->计算价格最终信息 servicePriceInfo={}", JsonUtil.toJSONString(servicePriceInfo));
        return servicePriceInfo;
    }
}
