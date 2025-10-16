package com.jd.newnethp.diag.front.center.script.screen.sse._168;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 168 模型参数个性化构建脚本
 */
public class RobotChatbotSseChatModelParamBuild_168Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Autowired
    private ABTestService abTestService;

    private static final String GENERAL_ROUTER_CODE = "chatbot.aidoctorxiaowei.general";
    private static final String SKU_DETAIL_DEFAULT_ROUTER_CODE = "chatbot.aidoctorxiaowei.qixiesxy";

    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_168Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_168Vega chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);
        Map<String, Object> bizRound = new HashMap<>();
        if (binding.hasVariable("bizRound")) {
            bizRound = (Map<String, Object>) binding.getVariable("bizRound");
        }
        try {
            ScreenRecordParam param = new ScreenRecordParam();
            param.setScreenRecordId(screenItemInfo.getScreenRecordId());
            param.setUserPin(screenItemInfo.getPin());
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
            String bizCodeFromUrl = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);

            logger.info("RobotChatbotSseChatModelParamBuild_168Vega.buildStreamParam bizCodeFromUrl：{}", bizCodeFromUrl);

            chatModelParam.setPreMessageId(chatMessage.getMid().toString());
            String bizCode = null;
            String bizType = null;
            int round = 1;

            ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
            parameter.setMarkdown_mode(templateItemInfo.getMarkdown());

            String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
            JSONObject customJsonData = new JSONObject();
            if (StringUtil.isNotBlank(customJsonData1)) {
                customJsonData = JsonUtil.parseObject(customJsonData1);
            }
            logger.info("RobotChatbotSseChatModelParamBuild_168Vega.buildStreamParam msg customJsonData：{}", customJsonData1);
            //获取业务标识
            if (customJsonData.containsKey("bizCode")) {
                bizCode = customJsonData.getString("bizCode");
                if (customJsonData.containsKey("round")) {
                    round = customJsonData.getInteger("round");
                }
            }
            //获取业务标识
            if (customJsonData.containsKey("pictureAiType")) {
                bizType = customJsonData.getString("pictureAiType");
            }
            parameter.setSwitch_role(false);
            if (StringUtil.isNotEmpty(bizCode)) {
                ChatbotBizCodeEnum bizCodeEnum = ChatbotBizCodeEnum.fromCode(bizCode);
                if (Objects.nonNull(bizCodeEnum)) {
                    String chatbotLlmConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_bizType_llm_config", "");
                    if (StringUtil.isNotEmpty(chatbotLlmConfig)) {
                        Map llmConfig = JsonUtil.parseObject(chatbotLlmConfig, Map.class);
                        if (llmConfig.containsKey(bizType)) {
                            JSONArray roundConfigs = (JSONArray) llmConfig.get(bizType);
                            for (int i = 0; i < roundConfigs.size(); i++) {
                                JSONObject roundConfig = (JSONObject) roundConfigs.get(i);
                                if (roundConfig.getInteger("round").equals(round)) {
                                    List<String> strings = JsonUtil.parseArray(JsonUtil.toJSONString(roundConfig.get("shanheId")), String.class);
                                    ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
                                    procedureId.setLlm_response(strings.get(0));
                                    procedureId.setAttachments(Collections.singletonList(strings.get(1)));
                                    parameter.setProcedure_id(procedureId);
                                    parameter.setOperation_method(bizCodeEnum.getAiOperateMethod());
                                }
                            }
                        }
                    }
                }
                bizRound.put("bizCode", bizCode);
                bizRound.put("round", round);
            }
            if (CollectionUtil.isEmpty(chatModelParam.getMessages())) {
                ChatModelParam.Message message = getMessage(chatMessage, bizCodeFromUrl, customJsonData);
                chatModelParam.setMessages(Collections.singletonList(message));
            }
            //带入消息参数
            if (MapUtils.isEmpty(chatModelParam.getInternalParamters())) {
                Map internalParamters = new HashMap();
                internalParamters.putAll(bizRound);
                chatModelParam.setInternalParamters(internalParamters);
            }


            Map<String, Object> simpleParam = new HashMap<>();
            simpleParam.put("screenItemId", chatModelParam.getScreenItemId());
            simpleParam.put("screenRecordId", Long.valueOf(chatModelParam.getBusinessId()));
            simpleParam.put("streamChatId", chatModelParam.getStreamChatId());
            parameter.set__proxy_simple_param(simpleParam);

            //设置意图,传递给算法不进行拆词
            if (customJsonData.containsKey("customBiz") && StringUtil.isNotBlank(customJsonData.getString("customBiz"))) {
                parameter.setSubcommand(customJsonData.getJSONObject("customBiz").getString("subcommand"));
                parameter.setIntent(customJsonData.getJSONObject("customBiz").getString("intent"));
            }

            chatModelParam.setParameter(parameter);
            if (!bizCodeFromUrl.equals(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode())) {
                setGeneralRouterCode(chatModelParam, screenItemInfo);
            }

            //以下是器械商详场景执行逻辑
            if (bizCodeFromUrl.equals(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode())) {

                String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
                String lastSkuId = jimRedisService.get(skuRedisKey);

                //如果skuId为空不执行后续逻辑
                if (StringUtil.isEmpty(lastSkuId)) {
                    logger.info("RobotChatbotSseChatModelParamBuild_168Vega -> run | 咨询skuId为空");
                    return chatModelParam;
                }

                //根据类目设置路由
                setCidRouterCode(chatModelParam, screenItemInfo, lastSkuId);

                //器械商详，补充说明书和QA作为参数
                String skuParamsCacheKey = RobotRedisKeyUtil.getStreamChatSkuParamsCacheKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin(), lastSkuId);
                String skuParams = jimRedisService.get(skuParamsCacheKey);
                if (StringUtil.isNotEmpty(skuParams)) {
                    Map skuParamObj = JsonUtil.parseObject(skuParams, Map.class);
                    if (skuParamObj.containsKey("nutrition_instructions")) {
                        String skuInstructions = buildskuInstructions((Map) skuParamObj.get("nutrition_instructions"));
                        parameter.setProduct_instructions(skuInstructions);
                    } else if (skuParamObj.containsKey("sku_raw_knowledge")) {
                        parameter.setProduct_instructions(JsonUtil.toJSONString(skuParamObj.get("sku_raw_knowledge")));
                    }
                    if (skuParamObj.containsKey("similar_QA_knowledges")) {
                        parameter.setSimilar_QA_knowledges(skuParamObj.get("similar_QA_knowledges"));
                    }
                }
            }


            logger.info("RobotChatbotSseChatModelParamBuild_168Vega.run chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        } catch (Throwable throwable) {
            logger.error("RobotChatbotSseChatModelParamBuild_168Vega -> run | error", throwable);
        }
        return chatModelParam;
    }

    private void setGeneralRouterCode(ChatModelParam chatModelParam, ScreenItemInfo screenItemInfo) {
        chatModelParam.setRouter_code(GENERAL_ROUTER_CODE);
        String routerCoderConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "screenTool_cIdRouterCode_itemId_" + screenItemInfo.getScreenItemId().toString(), "");
        final JSONObject routerCoderConfigJson = JSON.parseObject(routerCoderConfig);
        JSONObject routerConfig = routerCoderConfigJson.getJSONObject("general_default");
        if (Objects.isNull(routerConfig)) {
            return;
        }
        final String abTestId = routerConfig.getString("abTestId");
        final String routerCodeA = routerConfig.getString("routerCodeA");
        final String routerCodeB = routerConfig.getString("routerCodeB");

        //调用试金石
        UserInfo userInfo = new UserInfo();
        userInfo.setUserPin(screenItemInfo.getPin());
        ExpLabel label = abTestService.getExpLabelInfo(userInfo, abTestId, "base1");
        Boolean grayscaleResultBool = abTestService.getBooleanValue(abTestId, label.getLabel(), "result", false);
        if (grayscaleResultBool) {
            chatModelParam.setRouter_code(routerCodeB);
        } else {
            chatModelParam.setRouter_code(routerCodeA);
        }
    }

    private void setCidRouterCode(ChatModelParam chatModelParam, ScreenItemInfo screenItemInfo, String skuId) {
        chatModelParam.setRouter_code(SKU_DETAIL_DEFAULT_ROUTER_CODE);
        //skuRedisKey 查询skuId，拿到三级类目id
        SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);
        if (skuInfoDTO == null) {
            return;
        }
        //获取ducc配置
        String routerCoderConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "screenTool_cIdRouterCode_itemId_" + screenItemInfo.getScreenItemId().toString(), "");
        final JSONObject routerCoderConfigJson = JSON.parseObject(routerCoderConfig);
        // 根据Cid获取配置
        JSONObject cidConfig = null;
        if (Objects.nonNull(skuInfoDTO.getCid())) {
            cidConfig = routerCoderConfigJson.getJSONObject(skuInfoDTO.getCid().toString());
        }
        if (Objects.isNull(cidConfig) && Objects.nonNull(skuInfoDTO.getCid2())) {
            cidConfig = routerCoderConfigJson.getJSONObject(skuInfoDTO.getCid2().toString());
        }
        if (Objects.isNull(cidConfig) && Objects.nonNull(skuInfoDTO.getCid1())) {
            cidConfig = routerCoderConfigJson.getJSONObject(skuInfoDTO.getCid2().toString());
        }
        if (Objects.isNull(cidConfig)) {
            cidConfig = routerCoderConfigJson.getJSONObject("skuDetail_default");
        }
        if (Objects.isNull(cidConfig)) {
            return;
        }
        final String abTestId = cidConfig.getString("abTestId");
        final String routerCodeA = cidConfig.getString("routerCodeA");
        final String routerCodeB = cidConfig.getString("routerCodeB");

        //调用试金石
        UserInfo userInfo = new UserInfo();
        userInfo.setUserPin(screenItemInfo.getPin());
        ExpLabel label = abTestService.getExpLabelInfo(userInfo, abTestId, "old");
        Boolean grayscaleResultBool = abTestService.getBooleanValue(abTestId, label.getLabel(), "result", false);
        //true-实验组
        if (grayscaleResultBool) {
            chatModelParam.setRouter_code(routerCodeB);
        } else {
            chatModelParam.setRouter_code(routerCodeA);
        }
    }


    private String buildskuInstructions(Map skuProperty) {
        if (MapUtils.isEmpty(skuProperty)) {
            return null;
        }
        List<String> sortedProNames = Arrays.asList("产品名", "品牌名", "适宜人群", "不适宜人群", "产品功能", "功效", "营养成分", "产品卖点", "用法用量", "注意事项", "致敏提示", "主要原料", "辅料", "主要组成与结构", "包装规格", "规格/型号", "产地", "贮藏方法", "保质期", "批准文号");
        StringBuilder skuInfo = new StringBuilder();
        for (String proName : sortedProNames) {
            if (skuProperty.containsKey(proName)) {
                skuInfo.append(proName);
                skuInfo.append("：");
                skuInfo.append(skuProperty.get(proName));
                skuInfo.append("；");
            }
        }
        if (skuInfo.length() > 0) {
            skuInfo.deleteCharAt(skuInfo.length() - 1);
        }
        return skuInfo.toString();
    }


    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage, String bizCodeFromUrl, JSONObject customJsonData) {
        ChatModelParam.Message message = new ChatModelParam.Message();
        String type = chatMessage.getBody().getType();

        switch (type) {
            case "text":
                message.setContent(chatMessage.getBody().getContent());
                break;
            case "image":
                String imgUrl = chatMessage.getBody().getUrl();
                if (StringUtil.isNotBlank(imgUrl)) {
                    List<Map> msgList = new ArrayList<>();
                    Map imgMsg = new HashMap();
                    imgMsg.put("type", "image_url");
                    Map urlMap = new HashMap();
                    urlMap.put("url", imgUrl);
                    imgMsg.put("image_url", urlMap);
                    msgList.add(imgMsg);
                    message.setContent(msgList);
                }
                break;
            case "template2":
                final String content = chatMessage.getBody().getContent();
                final JSONObject jsonObject = JSON.parseObject(content);
                final String text = jsonObject.getString("text");
                final String imgUrl1 = jsonObject.getString("imgUrl");
                if (StringUtil.isBlank(imgUrl1)) {
                    message.setContent(text);
                    if (Objects.equals(bizCodeFromUrl, "qxQuery")) {
                        final String queryWord = customJsonData.getJSONObject("customBiz").getString("queryWord");
                        message.setContent("用户咨询导购" + queryWord + "要求如下：" + text);
                    }
                } else {
                    List<Map> msgList = new ArrayList<>();
                    Map txtMsg = new HashMap();
                    txtMsg.put("type", "text");
                    txtMsg.put("text", text);

                    Map imgMsg = new HashMap();
                    imgMsg.put("type", "image_url");
                    Map urlMap = new HashMap();
                    urlMap.put("url", imgUrl1);
                    imgMsg.put("image_url", urlMap);
                    msgList.add(txtMsg);
                    msgList.add(imgMsg);
                    message.setContent(msgList);
                }
                break;
            default:
                break;
        }
        logger.info("RobotChatbotSseChatVega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }

}
