package com.jd.newnethp.diag.front.center.script.screen.sse;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotExcelUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 将运营数据写入缓存
 *
 */
public class RobotOperateConfigCacheToolVega extends SingletonScript {
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotOperateConfigCacheToolVega binding:{}", JsonUtil.toJSONString(binding));
        Object operateCode = binding.getVariable("operateCode");
        if (Objects.isNull(operateCode)) {
            logger.error("RobotOperateConfigCacheToolVega operateCode is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject result = new JSONObject();
        switch (operateCode.toString()) {
            case "tongueDetectionSkuConfig":
                //178舌诊结果商品运营库
                tongueOperationSkuCache(binding, result);
                break;
            case "robotCidQaConfig":
                //当前是营养师商详场类目对应问题配置
                robotCidQaConfig(binding, result);
                break;
            case "nutritionistOpSkuConfig":
                //当前是营养师商详场类目对应问题配置，key：产品类型，value：[skuId]
                nutritionistOpSkuConfig(binding, result);
                break;
            case "doctorDiseaseTestItemSkuConfig":
                //大为：疾病、快检skuId和快检项目的配置运营库；用于在大为详细问诊商卡中展示单独的tab
                //使用以下公式，将快检项目idx列拼接成1列，快检项目id："["&TEXTJOIN(",",TRUE,TRIM(D2:G2))&"]"
                doctorDiseaseTestItemSkuConfig(binding,result);
                break;
            case "123":
                Map<String, Object> modelParameter = new HashMap<>();
                modelParameter.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
                modelParameter.put("method", "jdh.component.summary.comment_summary");
                Map<String, Object> parameter1 = new HashMap<>();

                Map<String, Object> input = new HashMap<>();

                Map<String, Object> message_communicate = new HashMap<>();
                message_communicate.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
                message_communicate.put("x_request_id", UUID.randomUUID().toString());
                JSONObject parameter2 = new JSONObject();
                List<JSONObject> sku_info_list = new ArrayList<>();
                JSONObject skuO = new JSONObject();
                skuO.put("sku_id", "100000430886");
                sku_info_list.add(skuO);
                parameter2.put("sku_info_list", sku_info_list);
                message_communicate.put("parameter", parameter2);

                input.put("message_communicate", message_communicate);
                parameter1.put("input", input);
                modelParameter.put("parameter", parameter1);
                modelParameter.put("x_request_id", UUID.randomUUID().toString());
                List<JSONObject> skuCommentSummary = algorithmicAtomicInterfaceComponent.getSkuCommentSummary(modelParameter, propertyUtil.getJdh_model_gateway_url() + "/biz/router");
                result.put("skuCommentSummary",skuCommentSummary);
                break;
            default:
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        return result;
    }

    private void tongueOperationSkuCache(Binding binding, JSONObject result) {
        //舌诊结果商品运营品
        Object excelUrl = binding.getVariable("excelUrl");
        if (Objects.isNull(excelUrl)) {
            logger.error("RobotOperateConfigCacheToolVega tongueDetectionSkuConfig excelUrl is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<Map<String, String>> productList = ChatbotExcelUtils.parseMapFromFile(excelUrl.toString());
        if (CollectionUtil.isEmpty(productList)) {
            logger.error("RobotOperateConfigCacheToolVega tongueDetectionSkuConfig excel data is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        logger.info("RobotOperateConfigCacheToolVega tongueDetectionSkuConfig productList size:{}", productList.size());
        logger.info("RobotOperateConfigCacheToolVega tongueDetectionSkuConfig productList:{}", JsonUtil.toJSONString(productList));
        if (productList.stream().anyMatch(p -> StringUtil.isEmpty(p.get("产品名")) || StringUtil.isEmpty(p.get("skuId")) || StringUtil.isEmpty(p.get("做法")))) {
            logger.error("RobotOperateConfigCacheToolVega tongueDetectionSkuConfig field empty");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (productList.stream().anyMatch(p -> p.get("skuId").contains("，"))) {
            logger.error("RobotOperateConfigCacheToolVega tongueDetectionSkuConfig skuId '，' error");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<String> productNames = productList.stream().map(p -> p.get("产品名").trim()).distinct().collect(Collectors.toList());
        if (productNames.size() < productList.size()) {
            List<String> duplicateNames = productList.stream().filter(p -> !productNames.contains(p.get("产品名").trim())).map(p -> p.get("产品名").trim()).collect(Collectors.toList());
            logger.error("RobotOperateConfigCacheToolVega tongueDetectionSkuConfig productName duplicate,{}", JsonUtil.toJSONString(duplicateNames));
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String tongueSkusPoolKey = RobotRedisKeyUtil.getTongueDetectionSkusPoolKey();
        //先删除再初始化
        jimRedisService.del(tongueSkusPoolKey);
        result.put("productCount", productList.size());
        productList.forEach(productExcel -> {
            JSONObject productObj = new JSONObject();
            productObj.put("productName", productExcel.get("产品名").trim());
            productObj.put("skuId", productExcel.get("skuId").trim());
            productObj.put("preparationMethod", productExcel.get("做法").trim());
            jimRedisService.hSet(tongueSkusPoolKey, productObj.getString("productName"), productObj.toJSONString());
            logger.info("RobotOperateConfigCacheToolVega tongueDetectionSkuConfig product:{}", JsonUtil.toJSONString(productExcel));
        });
    }

    private void robotCidQaConfig(Binding binding, JSONObject result) {
        if (!binding.hasVariable("cidQaConfig") || !binding.hasVariable("screenItemId")) {
            logger.error("RobotOperateConfigCacheToolVega robotCidQaConfig cidQaConfig or screenItemId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String cidQaConfig = binding.getVariable("cidQaConfig").toString();
        Long screenItemId = (Long) binding.getVariable("screenItemId");
        JSONObject cidQas = JsonUtil.parseObject(cidQaConfig);
        if (Objects.nonNull(cidQas)) {
            String robotCidQaPoolKey = RobotRedisKeyUtil.getRobotCidQaPoolKey(screenItemId);
            //先删除再初始化
            jimRedisService.del(robotCidQaPoolKey);
            result.put("cidCount", cidQas.keySet().size());
            for (Map.Entry<String, Object> cidQa : cidQas.entrySet()) {
                jimRedisService.hSet(robotCidQaPoolKey, cidQa.getKey(), JsonUtil.toJSONString(cidQa.getValue()));
                logger.info("RobotOperateConfigCacheToolVega robotCidQaConfig cidQa:{}", JsonUtil.toJSONString(cidQa));
            }
        }
    }

    private void nutritionistOpSkuConfig(Binding binding, JSONObject result) {
        //舌诊结果商品运营品
        Object excelUrl = binding.getVariable("excelUrl");
        if (Objects.isNull(excelUrl)) {
            logger.error("RobotOperateConfigCacheToolVega nutritionistOpSkuConfig excelUrl is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<Map<String, String>> productList = ChatbotExcelUtils.parseMapFromFile(excelUrl.toString());
        if (CollectionUtil.isEmpty(productList)) {
            logger.error("RobotOperateConfigCacheToolVega nutritionistOpSkuConfig excel data is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        logger.info("RobotOperateConfigCacheToolVega nutritionistOpSkuConfig productList size:{}", productList.size());
        if (productList.stream().anyMatch(p -> StringUtil.isEmpty(p.get("产品类型")) || StringUtil.isEmpty(p.get("item_sku_id")))) {
            logger.error("RobotOperateConfigCacheToolVega nutritionistOpSkuConfig field empty");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, List<Map<String, String>>> productGroups = productList.stream().collect(Collectors.groupingBy(p -> p.get("产品类型")));
        String nutritionistOpSkuKey = RobotRedisKeyUtil.getNutritionistOpSkuHKey();
        //先删除再初始化
        jimRedisService.del(nutritionistOpSkuKey);
        result.put("productGroups", productGroups.size());
        productGroups.forEach((k, v) -> {
            List<JSONObject> skus = new ArrayList<>();
            for (Map<String, String> sku : v) {
                JSONObject product = new JSONObject();
                product.put("pName", k);
                if (StringUtil.isNotEmpty(sku.get("人生阶段"))) {
                    product.put("group", sku.get("人生阶段").split("，"));
                } else {
                    product.put("group", new ArrayList<String>());
                }
                if (StringUtil.isNotEmpty(sku.get("性别"))) {
                    product.put("sex", sku.get("性别").split("，"));
                } else {
                    product.put("sex", new ArrayList<String>());
                }
                product.put("skuid", sku.get("item_sku_id"));
                skus.add(product);
            }
            //产品类型、人生阶段、性别、item_sku_id
            jimRedisService.hSet(nutritionistOpSkuKey, k, JsonUtil.toJSONString(skus));
            logger.info("RobotOperateConfigCacheToolVega nutritionistOpSkuConfig cache，k:{},v:{}", k, JsonUtil.toJSONString(skus));
        });
    }

    private void doctorDiseaseTestItemSkuConfig(Binding binding, JSONObject result) {
        //舌诊结果商品运营品
        Object excelUrl = binding.getVariable("excelUrl");
        if (Objects.isNull(excelUrl)) {
            logger.error("RobotOperateConfigCacheToolVega doctorDiseaseTestItemSkuConfig excelUrl is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<Map<String, String>> diseaseList = ChatbotExcelUtils.parseMapFromFile(excelUrl.toString());
        if (CollectionUtil.isEmpty(diseaseList)) {
            logger.error("RobotOperateConfigCacheToolVega doctorDiseaseTestItemSkuConfig excel data is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        logger.info("RobotOperateConfigCacheToolVega doctorDiseaseTestItemSkuConfig diseaseList size:{}", diseaseList.size());
        if (diseaseList.stream().anyMatch(p -> StringUtil.isEmpty(p.get("ICD-10诊断名称")) || StringUtil.isEmpty(p.get("sku")) || StringUtil.isEmpty("快检项目id"))) {
            logger.error("RobotOperateConfigCacheToolVega doctorDiseaseTestItemSkuConfig field is error");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        //todo 测试
//        String doctorDiseaseTestItemSkuPoolKey = RobotRedisKeyUtil.getRobotDoctorDiseaseTestItemSkuPoolKey();
        String doctorDiseaseTestItemSkuPoolKey = "robot_doctor_disease_test_item_sku_pool";
        //先删除再初始化
        jimRedisService.del(doctorDiseaseTestItemSkuPoolKey);
        result.put("diseaseList", diseaseList.size());
        for (Map<String, String> disease : diseaseList) {
            JSONObject item = new JSONObject();
            String diseaseName = disease.get("ICD-10诊断名称");
            item.put("disease", diseaseName);
            item.put("skuName", disease.get("套餐名称"));
            item.put("skuId", disease.get("sku"));
            item.put("testItemIds", disease.get("快检项目id"));
            jimRedisService.hSet(doctorDiseaseTestItemSkuPoolKey, diseaseName, JsonUtil.toJSONString(item));
            logger.info("RobotOperateConfigCacheToolVega doctorDiseaseTestItemSkuConfig cache，k:{},v:{}", diseaseName, JsonUtil.toJSONString(item));
        }
    }
}

