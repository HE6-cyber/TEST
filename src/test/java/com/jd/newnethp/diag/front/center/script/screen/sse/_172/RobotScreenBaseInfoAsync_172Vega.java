package com.jd.newnethp.diag.front.center.script.screen.sse._172;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatPatientInfoForSelectComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class RobotScreenBaseInfoAsync_172Vega extends SingletonScript {

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private AiChatPatientInfoForSelectComponent aiChatPatientInfoForSelectComponent;
    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotScreenBaseInfoAsync_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        ScreenItemInfo screenItemInfo = (ScreenItemInfo)binding.getVariable("screenItemInfo");
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        if(ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode().equals(bizCode)){
            String drugskuId = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), "drugskuId");
            if(StringUtil.isNotEmpty(drugskuId)){
                String skuLlmQuestionKey = RobotRedisKeyUtil.getSkuLlmQuestionKey(screenItemInfo.getScreenItemId(), drugskuId, screenItemInfo.getPin());
                if(!jimRedisService.exsits(skuLlmQuestionKey)) {
                    List<Map<String, Object>> patientInfoList = aiChatPatientInfoForSelectComponent.buildAllPatientInfoForModelSelect(screenItemInfo.getPin());
                    Object skuParam = getSkuParams(drugskuId);

                    ShanHeAgentStreamChatModelParam modelParam = new ShanHeAgentStreamChatModelParam();
                    modelParam.setRouterCode("chatbot.nutritionist.suggested_questions");
                    modelParam.setTimeout(5000);
                    modelParam.setBizCode("猜你想问");
                    Map<String, Object> userInputs = new HashMap<>();
                    userInputs.put("health_issues", patientInfoList);
                    userInputs.put("nutrition_instructions", skuParam);
                    modelParam.setUserInputs(userInputs);
                    modelParam.setUserPin(screenItemInfo.getPin());
                    modelParam.setSpaceId(5L);
                    modelParam.setAppToken("491D9B95ABF86D76F2A7E0FF7E74A932");
                    logger.info("RobotScreenBaseInfoAsync_172Vega.run modelParam={}", JsonUtil.toJSONString(modelParam));
                    String llmResponseStr = aiShanHeBigModelServiceComponent.getShanHeLlmCompletionsByRouter(modelParam);
                    logger.info("RobotScreenBaseInfoAsync_172Vega.run llmResponseStr={}", llmResponseStr);
                    if (StringUtil.isNotEmpty(llmResponseStr) && !"000000".equals(llmResponseStr)) {
                        jimRedisService.setEx(skuLlmQuestionKey,llmResponseStr,3600, TimeUnit.SECONDS);
                    }
                }

            }
        }
        return null;
    }

    private Object getSkuParams(String skuId){
        Map<String, Object> knowledgeInfo = getKnowledgeInfo(Long.parseLong(skuId), "nourishment");
        if(MapUtils.isNotEmpty(knowledgeInfo)) {
            return buildSkuProperty(knowledgeInfo);
        }else{
            Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuId(Collections.singletonList(skuId));
            if (!CollectionUtils.isEmpty(productInfoBySkuIds)) {
                logger.info("RobotScreenBaseInfoAsync_172Vega.run getSkuParams productInfoBySkuIds={}", JsonUtil.toJSONString(productInfoBySkuIds));
                ProductInfo productInfo = productInfoBySkuIds.get(skuId);
                if (Objects.nonNull(productInfo)) {
                    logger.info("RobotScreenBaseInfoAsync_172Vega.run getSkuParams productInfo={}", JsonUtil.toJSONString(productInfo));
                    return productInfo.getSkuName();
                }
            }
        }
        return null;
    }

    private Map<String, Object> getKnowledgeInfo(Long skuId, String scene) {
        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(skuId);
        queryParam.setScene(scene);
        Map<String, Object> baseKnowledge = this.knowledgeBaseInfoClientRpc.searchFromBaseKnowledge(queryParam);
        return baseKnowledge;
    }

    private Map<String, String> buildSkuProperty(Map<String, Object> knowledge) {
        Map<String, String> skuPropertyMap = new HashMap<>();
        if (MapUtils.isNotEmpty(knowledge)) {
            // 产品名
            String productName = (String) knowledge.get("productName");
            if (StringUtil.isNotBlank(productName)) {
                skuPropertyMap.put("产品名", productName);
            }
            // 品牌名
            String productBrandName = (String) knowledge.get("productBrandName");
            if (StringUtil.isNotBlank(productBrandName)) {
                skuPropertyMap.put("品牌名", productBrandName);
            }
            // 适宜人群
            String productSuitablePeople = (String) knowledge.get("productSuitablePeople");
            if (StringUtil.isNotBlank(productSuitablePeople)) {
                skuPropertyMap.put("适宜人群", productSuitablePeople);
            }
            // 不适宜人群
            String productNotSuitablePeople = (String) knowledge.get("productNotSuitablePeople");
            if (StringUtil.isNotBlank(productNotSuitablePeople)) {
                skuPropertyMap.put("不适宜人群", productNotSuitablePeople);
            }
            // 产品功能
            String productFeatures = (String) knowledge.get("productFeatures");
            if (StringUtil.isNotBlank(productFeatures)) {
                skuPropertyMap.put("产品功能", productFeatures);
            }
            // 功效
            String productFunction = (String) knowledge.get("productFunction");
            if (StringUtil.isNotBlank(productFunction)) {
                skuPropertyMap.put("功效", productFunction);
            }
            //营养成分
            String productElement = (String) knowledge.get("productElement");
            if (StringUtil.isNotBlank(productElement)) {
                skuPropertyMap.put("营养成分", productElement);
            }
            // 产品卖点
            String productSelling = (String) knowledge.get("productSelling");
            if (StringUtil.isNotBlank(productSelling)) {
                skuPropertyMap.put("产品卖点", productSelling);
            }
            // 用法用量
            String productDosage = (String) knowledge.get("productDosage");
            if (StringUtil.isNotBlank(productDosage)) {
                skuPropertyMap.put("用法用量", productDosage);
            }
            // 注意事项
            String productNotice = (String) knowledge.get("productNotice");
            if (StringUtil.isNotBlank(productNotice)) {
                skuPropertyMap.put("注意事项", productNotice);
            }
            // 致敏提示
            String productAllergy = (String) knowledge.get("productAllergy");
            if (StringUtil.isNotBlank(productAllergy)) {
                skuPropertyMap.put("致敏提示", productAllergy);
            }
            // 主要原料
            String productMaterials = (String) knowledge.get("productMaterials");
            if (StringUtil.isNotBlank(productMaterials)) {
                skuPropertyMap.put("主要原料", productMaterials);
            }
            // 辅料
            String productExcipients = (String) knowledge.get("productExcipients");
            if (StringUtil.isNotBlank(productExcipients)) {
                skuPropertyMap.put("辅料", productExcipients);
            }
            // 主要组成与结构
            String productStructure = (String) knowledge.get("productStructure");
            if (StringUtil.isNotBlank(productStructure)) {
                skuPropertyMap.put("主要组成与结构", productStructure);
            }
            // 产品规格
            String productSpec = (String) knowledge.get("productSpec");
            if (StringUtil.isNotBlank(productSpec)) {
                skuPropertyMap.put("包装规格", productSpec);
            }
            // 规格/型号
            String productModel = (String) knowledge.get("productModel");
            if (StringUtil.isNotBlank(productModel)) {
                skuPropertyMap.put("规格/型号", productModel);
            }
            // 产地
            String productDomesticImported = (String) knowledge.get("productDomesticImported");
            if (StringUtil.isNotBlank(productDomesticImported)) {
                skuPropertyMap.put("产地", productDomesticImported);
            }
            // 贮藏方法
            String productStorage = (String) knowledge.get("productStorage");
            if (StringUtil.isNotBlank(productStorage)) {
                skuPropertyMap.put("贮藏方法", productStorage);
            }
            // 保质期
            String productShelfLife = (String) knowledge.get("productShelfLife");
            if (StringUtil.isNotBlank(productShelfLife)) {
                skuPropertyMap.put("保质期", productShelfLife);
            }
            // 批准文号
            String productApprovalNo = (String) knowledge.get("productApprovalNo");
            if (StringUtil.isNotBlank(productApprovalNo)) {
                skuPropertyMap.put("批准文号", productApprovalNo);
            }
        }
        return skuPropertyMap;
    }
}
