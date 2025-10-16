package com.jd.newnethp.diag.front.center.script.screen.sse._178;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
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
public class RobotChatbotSseChatModelParamBuild_178Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_178Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_178Vega chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);
        ScreenRecordDTO screenRecord = (ScreenRecordDTO) binding.getVariable("screenRecord");
        if (screenRecord == null) {
            logger.error("RobotChatbotSseChatModelParamBuild_178Vega -> run | screenRecord is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        chatModelParam.setPreMessageId(chatMessage.getMid().toString());
        String bizCode = null;
        String node = null;
        int round = 1;
        ChatModelParam.Parameter parameter = null;
        if (Objects.nonNull(chatModelParam.getParameter())){
            parameter = chatModelParam.getParameter();
        } else {
            parameter = new ChatModelParam.Parameter();
        }
        parameter.setScreenItemId(screenItemInfo.getScreenItemId());
        parameter.setSwitch_role(false);
        final Boolean markdown = templateItemInfo.getMarkdown();
        if (markdown) {
            parameter.setMarkdown_mode(true);
        }
        String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
        JSONObject customJsonData = new JSONObject();
        if (StringUtil.isNotBlank(customJsonData1)) {
            customJsonData = JsonUtil.parseObject(customJsonData1);
        }
        logger.info("RobotChatbotSseChatModelParamBuild_178Vega.buildStreamParam msg customJsonData：{}", customJsonData1);
        JSONObject bizCodeObj = RobotMsgParseUtil.parseBizDataObj(chatMessage);
        boolean cardSelectedFlag = false;
        if (Objects.nonNull(bizCodeObj)) {
            cardSelectedFlag = bizCodeObj.getBoolean("cardSelectedFlag");
            // 获取node标识
            if (bizCodeObj.containsKey("node")) {
                node = bizCodeObj.getString("node");
            }
            if (bizCodeObj.containsKey("bizCode")) {
                bizCode = bizCodeObj.getString("bizCode");
            }
        }
        logger.info("RobotChatbotSseChatModelParamBuild_178Vega cardSelectedFlag={}", cardSelectedFlag);
        if(cardSelectedFlag) {
            parameter.setOperation_method("label");
        }
        //获取业务标识
        if (customJsonData.containsKey("bizCode")) {
            bizCode = customJsonData.getString("bizCode");
            if (customJsonData.containsKey("round")) {
                round = customJsonData.getInteger("round");
            }
        }
        ChatbotBizCodeEnum bizCodeEnum = ChatbotBizCodeEnum.fromCode(bizCode);
        if (ChatbotBizCodeEnum.PICTURE_QUESTION.equals(bizCodeEnum)) {
            //获取业务标识
            String bizType = null;
            if (customJsonData.containsKey("pictureAiType")) {
                bizType = customJsonData.getString("pictureAiType");
            }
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

        JSONObject bizDataObj = RobotMsgParseUtil.parseBizDataObj(chatMessage);

        logger.info("RobotChatbotSseChatModelParamBuild_178Vega -> bizDataObj:{}", JSON.toJSONString(bizDataObj));
        // 更换健康档案
        Long patientId = null;
        boolean isHealthyRecordPatientSelectBizCode = customJsonData.containsKey("patientId");
        logger.info("RobotChatbotSseChatModelParamBuild_178Vega.buildStreamParam isHealthyRecordPatientSelectBizCode={}", isHealthyRecordPatientSelectBizCode);
        if (isHealthyRecordPatientSelectBizCode) {
            if (customJsonData.containsKey("patientId")) {
                patientId = customJsonData.getLong("patientId");
            }
            if (Objects.nonNull(patientId)) {
                parameter.setPatient_id(String.valueOf(patientId));
            }
        }
        if (CollectionUtil.isEmpty(chatModelParam.getMessages())) {
            ChatModelParam.Message message;
            if (isHealthyRecordPatientSelectBizCode) {
                message = new ChatModelParam.Message();
                String msgText = "";
                if (Objects.nonNull(bizDataObj)) {
                    msgText = bizDataObj.getString("lastQuery");
                }
                message.setContent(msgText);
            } else {
                message = getMessage(chatMessage);
            }
            chatModelParam.setMessages(Collections.singletonList(message));
        }
        chatModelParam.setParameter(parameter);
        //提前设置parameter，在setRouterCode修改其中的属性值
        setRouterCode(screenItemInfo,screenRecord, chatModelParam, bizDataObj);
        String bizCodeFromUrl = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
        logger.info("RobotChatbotSseChatModelParamBuild_178Vega.buildStreamParam bizCodeFromUrl：{}", bizCodeFromUrl);
        String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        //营养师商详、器械商详，补充说明书和QA作为参数
        if (StringUtil.isNotEmpty(bizCodeFromUrl) && ChatbotUrlBizEnum.TCM_SKUDETAIL.getCode().equals(bizCodeFromUrl)) {
            String lastSkuId = jimRedisService.get(skuRedisKey);
            String skuParamsCacheKey = RobotRedisKeyUtil.getStreamChatSkuParamsCacheKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin(), lastSkuId);
            if (StringUtil.isNotEmpty(lastSkuId)) {
                String skuParams = jimRedisService.get(skuParamsCacheKey);
                if (StringUtil.isNotEmpty(skuParams)) {
                    Map skuParamObj = JsonUtil.parseObject(skuParams, Map.class);
                    if (skuParamObj.containsKey("nutrition_instructions")) {
                        String skuInstructions = buildskuInstructions((Map) skuParamObj.get("nutrition_instructions"));
                        if (StringUtil.isNotEmpty(skuInstructions)) {
                            parameter.setProduct_instructions(skuInstructions);
                        }
                    }
                    if (skuParamObj.containsKey("similar_QA_knowledges")) {
                        parameter.setSimilar_QA_knowledges(skuParamObj.get("similar_QA_knowledges"));
                    }
                }
            }
        }
        Map<String, Object> simpleParam = new HashMap<>();
        if(Objects.nonNull(parameter.get__proxy_simple_param())) {
            simpleParam = parameter.get__proxy_simple_param();
        }
        simpleParam.put("screenItemId", chatModelParam.getScreenItemId());
        simpleParam.put("screenRecordId", Long.valueOf(chatModelParam.getBusinessId()));
        simpleParam.put("streamChatId", chatModelParam.getStreamChatId());
        parameter.set__proxy_simple_param(simpleParam);

        logger.info("RobotChatbotSseChatModelParamBuild_178Vega.run chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        return chatModelParam;
    }

    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage) {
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
            case "template2":
            default:
                break;
        }
        logger.info("RobotChatbotSseChatModelParamBuild_178Vega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }

    private void setRouterCode(ScreenItemInfo screenItemInfo, ScreenRecordDTO screenRecord, ChatModelParam chatModelParam, JSONObject bizDataObj) {
        chatModelParam.setRouter_code("chatbot.tcm.general");
        String bizCodeFromUrl = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
        if (StringUtil.isNotEmpty(bizCodeFromUrl)) {
            if (bizCodeFromUrl.equals(ChatbotUrlBizEnum.TCM_SKUDETAIL.getCode())) {
                chatModelParam.setRouter_code("chatbot.tcm.sxy");
                String drugskuId = ScreenRecordUtil.getStringValueFromExtInfo(screenRecord.getExtInfo(), "drugskuId");
                Map<String, Object> paramsMap = new HashMap<>();
                paramsMap.put("skuId", drugskuId);
                paramsMap.put("userPin", chatModelParam.getUserPin());
                Map<String, Object> routerMap = (Map<String, Object>) vegaService.executeScript("SkuDetailRouterCodeABTestVega", paramsMap);
                if (routerMap.containsKey("routerCode")) {
                    String routerCode = routerMap.get("routerCode").toString();
                    if (StringUtil.isNotEmpty(routerCode)) {
                        chatModelParam.setRouter_code(routerCode);
                    }
                }
            }

        }
        if(Objects.nonNull(bizDataObj)) {
            String bizCode = "";
            String node = null;
            Integer round = 0;
            bizCode = bizDataObj.getString("bizCode");
            if (bizDataObj.containsKey("node")) {
                node = bizDataObj.getString("node");
            }
            if (bizDataObj.containsKey("round")) {
                round = bizDataObj.getInteger("round");
            }
            //判断舌诊bizCode=tongueImgDetection and node=1，设置调用算法参数
            if ("tongueImgDetection".equals(bizCode) && "2".equals(node)) {
                chatModelParam.getParameter().setEntrance_source(5);
                chatModelParam.getParameter().setNode("2");
            }
            //设置意图参数
            if (bizDataObj.containsKey("intent")) {
                chatModelParam.getParameter().setIntent(bizDataObj.getString("intent"));
            }
            if (bizDataObj.containsKey("subcommand")) {
                chatModelParam.getParameter().setSubcommand(bizDataObj.getString("subcommand"));
            }
            //详细问诊终止，不再带入意图
            if("detailed_qa_info".equals(bizCode)){
                if(round >= 3) {
                    chatModelParam.getParameter().setDetailed_qa_status("stop");
                }
            }
        }
        chatModelParam.getParameter().setSource_router_code(chatModelParam.getRouter_code());
    }

    private String buildskuInstructions(Map skuProperty) {
        if (MapUtils.isEmpty(skuProperty)) {
            return null;
        }
        List<String> sortedProNames = Arrays.asList("产品名", "品牌名", "适宜人群", "不适宜人群", "产品功能", "功效", "营养成分", "产品卖点", "用法用量", "注意事项",
                "致敏提示", "主要原料", "辅料", "主要组成与结构", "包装规格", "规格/型号", "产地", "贮藏方法", "保质期", "批准文号");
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
}
