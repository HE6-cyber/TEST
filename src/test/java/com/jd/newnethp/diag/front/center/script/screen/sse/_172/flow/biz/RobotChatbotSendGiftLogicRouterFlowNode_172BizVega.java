package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.biz;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.coupon.soa.business.client.result.component.ComponentCanUseCouponResult;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.GiftPlanSkuCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RobotGiftPlanSkuDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeCellVectorSearchDto;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @ClassName RobotChatbotSendGiftLogicRouterFlowNode_172BizVega
 * @Author gaoyanguo3
 * @Description 送礼神器节点 node=0 业务节点 包含路由的功能
 * @Date 15:29 2025/7/15
 **/
public class RobotChatbotSendGiftLogicRouterFlowNode_172BizVega extends SingletonScript {


    @Resource
    private DuccUtil duccUtil;

    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Resource
    private CommentExportRpc commentExportRpc;

    @Resource
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Resource
    private GiftPlanSkuCacheService giftPlanSkuCacheService;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;

    private static final Map<String, List<Integer>> priceTextRange = new HashMap<>();
    private static final Map<String, List<String>> guessWantQuestionsMap = new HashMap<>();


    static {
        guessWantQuestionsMap.put("default", Arrays.asList("点此拆盲盒，享优惠大礼！", "天气渐暖，预防感冒小技巧", "初夏胃肠疾病如何预防?", "如何预防花粉过敏？", "运动后如何快速补充电解质？", "如何缓解季节性鼻炎？", "夏季减肥保健品如何选？"));
        guessWantQuestionsMap.put("148", Arrays.asList("运动后如何快速补充电解质？", "秋季呼吸道养护怎么选？", "提升免疫力的保健品有哪些？", "蛋白粉如何挑选？", "哪些保健品利于心血管健康？", "如何补充蛋白质？", "不同类型维生素的作用是？"));
        priceTextRange.put("无要求", Arrays.asList(0, 10000));
        priceTextRange.put("500元以下", Arrays.asList(0, 500));
        priceTextRange.put("500-1000元", Arrays.asList(500, 1000));
        priceTextRange.put("1000元以上", Arrays.asList(1000, 10000));

    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            //识别是第一轮 推送补充信息卡片
            JSONObject bizCodeObj = listener.getVariable("customBiz",JSONObject.class);
            logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->run bizCodeObj={}", JsonUtil.toJSONString(bizCodeObj));
            JSONObject customJsonData = JsonUtil.parseObject(listener.getParam().getQuery().getCustomJsonData());
            logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->run customJsonData={}", JsonUtil.toJSONString(customJsonData));
            //获取业务标识
            String round = bizCodeObj.getString("round");
            String bizCode = bizCodeObj.getString("bizCode");
            if (StringUtil.isNotEmpty(round)) {
                String bizData = customJsonData.getString("bizData");
                logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->run bizData={}", bizData);
                if (round.equals("0")) {
                    buildRoleOptionCard(screenItemInfo, resultMap, listener);
                }
                if (round.equals("1")) {
                    //解析选择的对象
                    if (StringUtil.isNotEmpty(bizData)) {
                        JSONObject bizDataObj = JsonUtil.parseObject(bizData);
                        buildConditionCard(resultMap, bizDataObj, listener);
                    }
                }
                if (round.equals("2") ) {
                    logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->run round=2,streamChatId={}", listener.getStreamChatId());
                    String msgStreamChatId = listener.getStreamChatId();
                    //解析选择的条件
                    if (StringUtil.isNotEmpty(bizData)) {
                        streamChatThreadPoolTaskExecutor.submit(() -> {
                            buildGiftCard(listener, screenItemInfo, msgStreamChatId, bizData);
                        });
                    }
                    // 调用流式模型
                    invokeStreamLlm(listener,processContext);
                }
            }
        } catch (Exception e) {
            logger.error("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega#run error", e);
            Profiler.businessAlarm("UMPCUSTOM_ROBOTSENDGIFTVEGA_ERROR", String.format("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return resultMap;
    }

    private void buildGiftCard(StreamEventSourceListener listener, ScreenItemInfo screenItemInfo, String streamChatId, String bizData) {
        List<Map> bizDataObj = JsonUtil.parseArray(bizData, Map.class);
        String gender = "";
        String price = "";
        String demand = "";
        String role = "";
        for (Map selected : bizDataObj) {
            if (selected.containsKey("title")) {
                String values = selected.get("values").toString();
                if ("无要求".equals(values)) {
                    values = "";
                }
                switch (selected.get("title").toString()) {
                    case "性别":
                        gender = values;
                        break;
                    case "送礼对象":
                        role = values;
                        break;
                    case "预算区间":
                        price = values;
                        break;
                    case "核心需求":
                        demand = values;
                        break;
                }
            }
        }
        Map giftPlan = getGiftPlan(role, gender, demand);
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->run giftPlan={}", JsonUtil.toJSONString(giftPlan));
        if (MapUtils.isNotEmpty(giftPlan)) {
            List<Integer> priceRange = priceTextRange.get(price);
            if (CollectionUtil.isEmpty(priceRange)) {
                priceRange = priceTextRange.get("无要求");
            }
            buildGiftPlanSku(giftPlan, screenItemInfo.getPin(), priceRange);
            JSONObject cardObj = new JSONObject();
            cardObj.put("data", buildGiftPlanCard(role, gender, giftPlan, screenItemInfo.getPin()));
            cardObj.put("position", "suffix");
            cardObj.put("code", "00010246");
            logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->run giftPlan result={}", JsonUtil.toJSONString(cardObj));
            listener.onTokenAfterAttachmentEvent(Collections.singletonList(cardObj));
        }
    }

    private void buildConditionCard(Map<String, Object> resultMap, JSONObject bizDataObj, StreamEventSourceListener listener) {
        if (bizDataObj.containsKey("role")) {
            String role = bizDataObj.getString("role");
            List<Map> giftPlans = getGiftPlan(role);
            if (CollectionUtil.isNotEmpty(giftPlans)) {
                //第一轮生成消息，参数中不带入streamChatId
                Map conditionCard = buildConditionCard(giftPlans, role);
                //返回卡片消息内容
                String msgText = "您可以在下方选择预算、核心需求等信息，我会为您精心推荐最适合的营养送礼方案。";
                listener.onLLmEvaluateTextEvent(msgText,false);
                listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.hideMessageTool,true);
                JSONObject cardObj = new JSONObject();
                cardObj.put("data", conditionCard);
                cardObj.put("position", "suffix");
                cardObj.put("code", "00010245");
                cardObj.put("lastEnd", true);
                Map<String, Object> bizData = new HashMap<>();
                bizData.put("bizCode", "sendGift");
                bizData.put("round", "2");
                cardObj.put("customBiz", bizData);
                listener.onAttachmentEvent(Collections.singletonList(cardObj));
                resultMap.put("isFinish", true);
            }
        }
    }

    private List<Map> getGiftPlan(String role) {
        String robotGiftPlan = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robot_gift_plan", "");
        if (StringUtil.isNotEmpty(robotGiftPlan)) {
            JSONObject robotGiftPlanObj = JsonUtil.parseObject(robotGiftPlan);
            if (robotGiftPlanObj.containsKey(role)) {
                String rolePlan = robotGiftPlanObj.getString(role);
                logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->getGiftPlan rolePlan={}", rolePlan);
                return JsonUtil.parseArray(rolePlan, Map.class);
            }
        }
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->getGiftPlan rolePlan is null, role={}", role);
        return null;
    }

    private Map getGiftPlan(String role, String gender, String demand) {
        String robotGiftPlan = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robot_gift_plan", "");
        if (StringUtil.isNotEmpty(robotGiftPlan)) {
            JSONObject robotGiftPlanObj = JsonUtil.parseObject(robotGiftPlan);
            if (robotGiftPlanObj.containsKey(role)) {
                String rolePlan = robotGiftPlanObj.getString(role);
                logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->getGiftPlan rolePlan={}", rolePlan);
                List<Map> plans = JsonUtil.parseArray(rolePlan, Map.class);
                List<Map> matchPlans = new ArrayList<>();
                for (Map plan : plans) {
                    if (StringUtil.isNotEmpty(gender)) {
                        if (plan.containsKey("gender")) {
                            if (StringUtil.isNotEmpty(plan.get("gender").toString())) {
                                if (!gender.equals(plan.get("gender").toString())) {
                                    continue;
                                }
                            }
                        }
                    }
                    if (StringUtil.isNotEmpty(demand) && plan.containsKey("demand")) {
                        if (!demand.equals(plan.get("demand").toString())) {
                            continue;
                        }
                    }
                    matchPlans.add(plan);
                }
                Collections.shuffle(matchPlans);
                if (CollectionUtil.isNotEmpty(matchPlans)) {
                    return matchPlans.get(0);
                }
            }
        }
        return null;
    }

    private JSONObject buildConditionCard(List<Map> giftPlans, String role) {
        List<Map> cardData = new ArrayList<>();
        List<String> maleDemand = new ArrayList<>();
        List<String> femaleDemand = new ArrayList<>();
        List<String> demand = new ArrayList<>();
        boolean hasMale = false;
        boolean hasFemale = false;
        for (Map giftPlan : giftPlans) {
            String gender = (String) giftPlan.get("gender");
            demand.add(giftPlan.get("demand").toString());
            if ("男性".equals(gender)) {
                maleDemand.add(giftPlan.get("demand").toString());
                hasMale = true;
            } else if ("女性".equals(gender)) {
                femaleDemand.add(giftPlan.get("demand").toString());
                hasFemale = true;
            } else {
                maleDemand.add(giftPlan.get("demand").toString());
                femaleDemand.add(giftPlan.get("demand").toString());
            }
        }
        demand.add(0, "无要求");
        if (hasMale || hasFemale) {
            Map<String, Object> genderMap = new HashMap<>();
            genderMap.put("title", "性别");
            genderMap.put("values", Arrays.asList("男性", "女性"));
            genderMap.put("type", 1);
            cardData.add(genderMap);
            maleDemand.add(0, "无要求");
            femaleDemand.add(0, "无要求");
        }
        Map<String, Object> priceMap = new HashMap<>();
        priceMap.put("title", "预算区间");
        priceMap.put("values", Arrays.asList("无要求", "500元以下", "500-1000元", "1000元以上"));
        priceMap.put("type", 1);
        cardData.add(priceMap);

        Map<String, Object> demandMap = new HashMap<>();
        demandMap.put("title", "核心需求");
        demandMap.put("values", demand);
        demandMap.put("type", 1);
        cardData.add(demandMap);

        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->buildConditionCard cardData={}", JsonUtil.toJSONString(cardData));
        JSONObject templateData = new JSONObject();
        Map header = new HashMap();
        header.put("title", "补充信息");
        header.put("subTitle", "补充更多送礼需求，获取更精准的送礼方案");
        templateData.put("header", header);
        templateData.put("content", cardData);
        Map<String, Object> roleMap = new HashMap<>();
        roleMap.put("title", "送礼对象");
        roleMap.put("values", role);
        templateData.put("role", roleMap);
        if (hasMale || hasFemale) {
            templateData.put("男性", maleDemand);
            templateData.put("女性", femaleDemand);
        }

        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->buildConditionCard templateData={}", JsonUtil.toJSONString(templateData));
        return templateData;
    }

    private void buildGiftPlanSku(Map giftPlan, String userPin, List<Integer> priceRange) {
        List<String> skuIds = new ArrayList<>();
        List<Map> products = JsonUtil.parseArray(JsonUtil.toJSONString(giftPlan.get("products")), Map.class);
        for (Map product : products) {
            String skuKey = giftPlan.get("code").toString() + "_" + product.get("title").toString();
            List<RobotGiftPlanSkuDTO> giftPlanSkuDTOS = giftPlanSkuCacheService.getGiftPlanSkuDTOs(skuKey);
            logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->buildGiftPlanSku skuKey={},giftPlanSkuDTOS={}", skuKey, JsonUtil.toJSONString(giftPlanSkuDTOS));
            if (CollectionUtil.isNotEmpty(giftPlanSkuDTOS)) {
                skuIds.addAll(giftPlanSkuDTOS.stream().map(RobotGiftPlanSkuDTO::getSkuId).collect(Collectors.toList()));
                product.put("skus", giftPlanSkuDTOS);
            }
        }
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(skuIds, userPin);
        findSkuGroup(products, priceRange, productInfoBySkuIds);
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->getGiftPlanSku products={}", JsonUtil.toJSONString(products));
        giftPlan.put("productWithSku", products);
    }

    private void findSkuGroup(List<Map> products, List<Integer> priceRange, Map<String, ProductInfo> productInfoBySkuIds) {
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->findSkuGroup priceRange={}", JsonUtil.toJSONString(priceRange));
        if (MapUtils.isEmpty(productInfoBySkuIds)) {
            return;
        }
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->findSkuGroup productInfoBySkuIds={}", JsonUtil.toJSONString(productInfoBySkuIds));
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->findSkuGroup products={}", JsonUtil.toJSONString(products));
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->findSkuGroup start={}", System.currentTimeMillis());
        Integer onlineStatus = Integer.valueOf(1);
        for (Map product : products) {
            if (product.containsKey("skus")) {
                for (String skuId : productInfoBySkuIds.keySet()) {
                    List<RobotGiftPlanSkuDTO> giftPlanSkuDTOS = (List<RobotGiftPlanSkuDTO>) product.get("skus");
                    Optional<RobotGiftPlanSkuDTO> skuDTO = giftPlanSkuDTOS.stream().filter(s -> s.getSkuId().equals(skuId)).findFirst();
                    if (skuDTO.isPresent()) {
                        ProductInfo productInfo = productInfoBySkuIds.get(skuId);
                        if (!onlineStatus.equals(productInfo.getSkuStatus())) {
                            giftPlanSkuDTOS.remove(skuDTO.get());
                        }
                        if (StringUtil.isNotEmpty(productInfo.getShowPrice())) {
                            skuDTO.get().setShowPrice(Double.parseDouble(productInfo.getShowPrice()));
                        } else if (StringUtil.isNotEmpty(productInfo.getJdPrice())) {
                            skuDTO.get().setShowPrice(Double.parseDouble(productInfo.getJdPrice()));
                        }
                        if (Objects.isNull(skuDTO.get().getShowPrice())) {
                            giftPlanSkuDTOS.remove(skuDTO.get());
                        }
                    }
                }
            }
        }
        boolean isFinish = false;
        List<List<RobotGiftPlanSkuDTO>> skuDTOGroups = new ArrayList<>();
        for (Map product : products) {
            if (product.containsKey("skus")) {
                List<RobotGiftPlanSkuDTO> skuDTOS = (List<RobotGiftPlanSkuDTO>) product.get("skus");
                if (CollectionUtil.isNotEmpty(skuDTOS)) {
                    skuDTOGroups.add(skuDTOS);
                }
            }
        }
        if (skuDTOGroups.size() == 0 || skuDTOGroups.size() > 3) {
            return;
        }
        int lowPrice = priceRange.get(0);
        int highPrice = priceRange.get(1);
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->findSkuGroup skuDTOGroups={}", JsonUtil.toJSONString(skuDTOGroups));
        List<RobotGiftPlanSkuDTO> groupResult = new ArrayList<>();
        if (skuDTOGroups.size() == 1) {
            List<RobotGiftPlanSkuDTO> skuDTOS = skuDTOGroups.get(0);
            Collections.shuffle(skuDTOS);
            Optional<RobotGiftPlanSkuDTO> skuDTO = skuDTOS.stream().filter(s -> s.getShowPrice() > lowPrice && s.getShowPrice() <= highPrice)
                    .findFirst();
            if (skuDTO.isPresent()) {
                isFinish = true;
                groupResult.add(skuDTO.get());
            }
            if (!isFinish) {
                skuDTOS = skuDTOS.stream().sorted(Comparator.comparingDouble(RobotGiftPlanSkuDTO::getShowPrice)).collect(Collectors.toList());
                groupResult.add(skuDTOS.get(0));
            }
        }
        if (skuDTOGroups.size() == 2) {
            List<RobotGiftPlanSkuDTO> skuDTOS0 = skuDTOGroups.get(0);
            List<RobotGiftPlanSkuDTO> skuDTOS1 = skuDTOGroups.get(1);
            Collections.shuffle(skuDTOS0);
            Collections.shuffle(skuDTOS1);
            for (RobotGiftPlanSkuDTO robotGiftPlanSkuDTO : skuDTOS0) {
                if (isFinish) {
                    break;
                }
                for (RobotGiftPlanSkuDTO giftPlanSkuDTO : skuDTOS1) {
                    double totalPrice = robotGiftPlanSkuDTO.getShowPrice() + giftPlanSkuDTO.getShowPrice();
                    if (totalPrice > lowPrice && totalPrice <= highPrice) {
                        groupResult.add(giftPlanSkuDTO);
                        groupResult.add(robotGiftPlanSkuDTO);
                        isFinish = true;
                        break;
                    }
                }
            }
            if (!isFinish) {
                skuDTOS0 = skuDTOS0.stream().sorted(Comparator.comparingDouble(RobotGiftPlanSkuDTO::getShowPrice)).collect(Collectors.toList());
                skuDTOS1 = skuDTOS1.stream().sorted(Comparator.comparingDouble(RobotGiftPlanSkuDTO::getShowPrice)).collect(Collectors.toList());
                groupResult.add(skuDTOS0.get(0));
                groupResult.add(skuDTOS1.get(0));
            }
        }
        if (skuDTOGroups.size() == 3) {
            List<RobotGiftPlanSkuDTO> giftPlanSkuDTOS1 = skuDTOGroups.get(0);
            List<RobotGiftPlanSkuDTO> giftPlanSkuDTOS2 = skuDTOGroups.get(1);
            List<RobotGiftPlanSkuDTO> giftPlanSkuDTOS3 = skuDTOGroups.get(2);
            Collections.shuffle(giftPlanSkuDTOS1);
            Collections.shuffle(giftPlanSkuDTOS2);
            Collections.shuffle(giftPlanSkuDTOS3);
            for (RobotGiftPlanSkuDTO robotGiftPlanSkuDTO : giftPlanSkuDTOS1) {
                if (isFinish) {
                    break;
                }
                int left = 0;
                int right = giftPlanSkuDTOS3.size() - 1;
                while (left < giftPlanSkuDTOS2.size() && right >= 0) {
                    double sum = robotGiftPlanSkuDTO.getShowPrice() + giftPlanSkuDTOS2.get(left).getShowPrice() + giftPlanSkuDTOS3.get(right).getShowPrice();
                    if (sum > highPrice) {
                        right--;
                    } else if (sum <= lowPrice) {
                        left++;
                    } else {
                        groupResult.add(robotGiftPlanSkuDTO);
                        groupResult.add(giftPlanSkuDTOS2.get(left));
                        groupResult.add(giftPlanSkuDTOS3.get(right));
                        isFinish = true;
                        break;
                    }
                }
            }
            if (!isFinish) {
                giftPlanSkuDTOS1 = giftPlanSkuDTOS1.stream().sorted(Comparator.comparingDouble(RobotGiftPlanSkuDTO::getShowPrice)).collect(Collectors.toList());
                giftPlanSkuDTOS2 = giftPlanSkuDTOS2.stream().sorted(Comparator.comparingDouble(RobotGiftPlanSkuDTO::getShowPrice)).collect(Collectors.toList());
                giftPlanSkuDTOS3 = giftPlanSkuDTOS3.stream().sorted(Comparator.comparingDouble(RobotGiftPlanSkuDTO::getShowPrice)).collect(Collectors.toList());
                groupResult.add(giftPlanSkuDTOS1.get(0));
                groupResult.add(giftPlanSkuDTOS2.get(0));
                groupResult.add(giftPlanSkuDTOS3.get(0));
            }
        }
        if (CollectionUtil.isNotEmpty(groupResult)) {
            for (Map product : products) {
                if (product.containsKey("skus")) {
                    String title = product.get("title").toString();
                    Optional<RobotGiftPlanSkuDTO> skuDTOOptional = groupResult.stream().filter(s -> s.getTitle().equals(title)).findFirst();
                    if (skuDTOOptional.isPresent()) {
                        product.put("sku", skuDTOOptional.get());
                        product.put("skuInfo", productInfoBySkuIds.get(skuDTOOptional.get().getSkuId()));
                    }
                }
            }
        }
        logger.info("RobotChatbotSendGiftLogicRouterFlowNode_172BizVega-->findSkuGroup end={}", System.currentTimeMillis());
    }

    private Map buildGiftPlanCard(String role, String gender, Map giftPlan, String pin) {
        List<Map> skuList = new ArrayList<>();
        if (!giftPlan.containsKey("productWithSku")) {
            return null;
        }
        List<Map> products = (List<Map>) giftPlan.get("productWithSku");
        List<Long> skuIds = new ArrayList<>();
        for (Map product : products) {
            if (product.containsKey("sku")) {
                skuIds.add(Long.parseLong(((RobotGiftPlanSkuDTO) product.get("sku")).getSkuId()));
            }
        }
        List<ProductInfo> skuInfos = new ArrayList<>();
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(skuIds);
        for (Map product : products) {
            Map<String, Object> skuMap = new HashMap<>();
            skuMap.put("title", product.get("title").toString());
            skuMap.put("descTitle", "[推荐理由]");
            skuMap.put("desc", product.get("desc").toString());
            if (product.containsKey("sku")) {
                RobotGiftPlanSkuDTO sku = (RobotGiftPlanSkuDTO) product.get("sku");
                Long skuId = Long.parseLong(sku.getSkuId());
                //自营标识
                try {
                    int goodsType = goodsTypeDiscerner.discern(skuId);
                    // 返回结果就是识别出的商品类型   10：自营
                    skuMap.put("iconText", goodsType == 10 ? "自营" : null);
                } catch (NumberFormatException e) {
                }
                ProductInfo productInfo = (ProductInfo) product.get("skuInfo");
                skuInfos.add(productInfo);
                skuMap.put("skuImg", productInfo.getImgDfsUrl());
                skuMap.put("skuId", productInfo.getSkuId());
                skuMap.put("skuName", productInfo.getSkuName());
                skuMap.put("skuPrice", productInfo.getJdPrice());
                skuMap.put("showPrice", productInfo.getShowPrice());
                skuMap.put("linePrice", productInfo.getLinePrice());
                String skuLabel = sku.getDesc();
                //好评
                if (MapUtils.isNotEmpty(commentSummarys) && commentSummarys.containsKey(skuId)) {
                    Map map1 = commentSummarys.get(skuId);
                    Object commentCountStr = map1.get("commentCountStr");
                    Object goodRateShow = map1.get("goodRateShow");
                    if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                        skuLabel += "，" + goodRateShow + "%好评";
                    }
                }
                skuMap.put("skuLabel", skuLabel);
                //跳转链接
                String s = "https://item.jd.com/" + skuId + ".html";
                skuMap.put("linkUrl", s);
                if (skuMap.containsKey("linkUrl")) {
                    skuMap.put("clickType", "link");
                }
            }
            skuList.add(skuMap);
        }
        String cardTitle = "";
        if (!"自己".equals(role)) {
            cardTitle += StringUtil.isNotEmpty(gender) ? gender : giftPlan.get("gender").toString();
        }
        cardTitle += role;
        cardTitle += giftPlan.get("demand").toString();

        Map templateData = new HashMap();
        Map content = new HashMap();
        content.put("skuList", skuList);
        //如果没有按钮则不显示底部按钮
        if (CollectionUtil.isNotEmpty(skuIds)) {
            //底部按钮
            List skuBtnList = new ArrayList();
            Map btn1 = new HashMap();
            btn1.put("text", "一键加购");
            btn1.put("linkUrl", "");
            btn1.put("clickType", "addToCar");
            skuBtnList.add(btn1);
            Map btn2 = new HashMap();
            btn2.put("text", "一键购买");
            btn2.put("linkUrl", "");
            btn2.put("clickType", "toBuy");
            //获取优惠券标记
            ComponentCanUseCouponResult canUseCoupons = couponGeneralServiceRpc.findCanUseCoupons(pin, skuInfos);
            if (Objects.nonNull(canUseCoupons)) {
                btn2.put("couponLabel", "惊喜神券");
            }
            skuBtnList.add(btn2);
            content.put("skuBtnList", skuBtnList);
        }

        Map header = new HashMap();
        header.put("title", cardTitle);
        String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        header.put("leftIcon", leftIcon);

        templateData.put("header", header);
        templateData.put("content", content);
        String bgImg = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
        return templateData;
    }

    private void buildRoleOptionCard(ScreenItemInfo screenItemInfo, Map<String, Object> resultMap, StreamEventSourceListener listener) {
        String SEND_GIFT_TEXT = "Hi，欢迎来到【送礼神器】，营养品选品我最在行，一定送到TA的心趴上。请您先选择送礼对象吧~";
        listener.onLLmTextEvent(SEND_GIFT_TEXT);

        JSONObject cardObj = new JSONObject();
        cardObj.put("data", buildTemplate());
        cardObj.put("position", "suffix");
        cardObj.put("code", "00010209");
        listener.onAttachmentEvent(Collections.singletonList(cardObj));

        resultMap.put("isFinish", true);
    }

    private JSONObject buildTemplate() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("title", "营养送礼神器");
        jsonObject.put("subTitle", "营养品送礼怎么选？100%解救选择困难症");
        jsonObject.put("text", "请选择送礼对象");
        jsonObject.put("themeType", "sendGift");
        jsonObject.put("names", Arrays.asList("自己", "孕妇", "哺乳期", "孩子", "朋友", "爱侣", "长辈", "客户"));
        jsonObject.put("textTemplate", "给##送营养品");
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "sendGift");
        bizData.put("round", "1");
        jsonObject.put("customBiz", bizData);
        return jsonObject;
    }



    /**
     * 调用流式模型请求
     * @param listener
     */
    private  Map<String,Object>  invokeStreamLlm(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext){
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);


        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(),environmentInfo);
        chatModelParam.setBizCode("nutrition_gift_text");
        // 知识库变量信息
        String query = chatModelParam.getQuery();
        List<String> sendGiftKnowledgeInfo = getSendGiftKnowledgeInfo(query);
        Map<String, Object> userInputs = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
        if (MapUtil.isEmpty(userInputs)){
            userInputs =new HashMap<>();
        }
        userInputs.put("",sendGiftKnowledgeInfo);

        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
        if (StringUtil.isNotBlank((String)llmResult.get("textResponse"))){
            processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT,llmResult.get("textResponse"));
        }
        return llmResult;
    }



    private List<String> getSendGiftKnowledgeInfo(String keyword) {
        if (StringUtil.isBlank(keyword)){
            return null;
        }
        KnowledgeCellSearchParam knowledgeCellSearchParam = new KnowledgeCellSearchParam();
        Long[] kbIds = new Long[1];
        kbIds[0] = 72L;
        knowledgeCellSearchParam.setKnowledgeId(kbIds);
        knowledgeCellSearchParam.setContent(keyword);
        knowledgeCellSearchParam.setMinScore(0.3);
        knowledgeCellSearchParam.setMaxNums(5);
        knowledgeCellSearchParam.setTopK(5);
        List<KnowledgeCellVectorSearchDto> knowledgeCellVectorSearchDtos = knowledgeBaseInfoClientRpc.searchKnowledgeInfo(knowledgeCellSearchParam);
        List<String> knowledgeList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(knowledgeCellVectorSearchDtos)) {
            for (KnowledgeCellVectorSearchDto knowledgeCellVectorSearchDto : knowledgeCellVectorSearchDtos) {
                knowledgeList.add(knowledgeCellVectorSearchDto.getContent());
            }
        }
        return knowledgeList;
    }
}
