package com.jd.newnethp.diag.front.center.script.screen.sse._172;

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
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 168 模型参数个性化构建脚本
 */
public class RobotChatbotSseChatModelParamBuild_172Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;
    @Autowired
    private VegaService vegaService;

    private static final String caringWords = "需要在输出回复的最后进行晚间关怀，即输出类似于\"注意到现在时间已经XXX了，这么晚还在照顾宝宝，真是辛苦啦，自己也要注意好好休息呀~\"或者“需要的时候我一直在，现在先和宝宝一起闭上眼睛数星星吧✨”等内容（请你结合实际场景进行发挥，不要直接输出此示例原文）";

    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_172Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_172Vega chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);
        ScreenRecordDTO screenRecord = (ScreenRecordDTO) binding.getVariable("screenRecord");
        if (screenRecord == null) {
            logger.error("RobotChatbotSseChatModelParamBuild_172Vega -> run | screenRecord is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        chatModelParam.setPreMessageId(chatMessage.getMid().toString());
        String bizCode = null;
        int round = 1;
        String node = null;
        String bizType = null;
        ChatModelParam.Parameter parameter = null;
        if (Objects.nonNull(chatModelParam.getParameter())) {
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
        logger.info("RobotChatbotSseChatModelParamBuild_172Vega.buildStreamParam msg customJsonData：{}", customJsonData1);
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
        logger.info("RobotChatbotSseChatModelParamBuild_172Vega cardSelectedFlag={}", cardSelectedFlag);
        if (cardSelectedFlag) {
            parameter.setOperation_method("label");
        }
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

        JSONObject bizDataObj = RobotMsgParseUtil.parseBizDataObj(chatMessage);
        // 更换健康档案
        Long patientId = null;
        boolean isHealthyRecordPatientSelectBizCode = customJsonData.containsKey("patientId");
        logger.info("RobotChatbotSseChatModelParamBuild_172Vega.buildStreamParam isHealthyRecordPatientSelectBizCode={}", isHealthyRecordPatientSelectBizCode);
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
        setRouterCode(screenItemInfo, screenRecord, chatModelParam, bizDataObj);
        String bizCodeFromUrl = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
        logger.info("RobotChatbotSseChatModelParamBuild_172Vega.buildStreamParam bizCodeFromUrl：{}", bizCodeFromUrl);
        String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        //营养师商详、器械商详，补充说明书和QA作为参数
        if (StringUtil.isNotEmpty(bizCodeFromUrl) && ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode().equals(bizCodeFromUrl)) {
            String lastSkuId = jimRedisService.get(skuRedisKey);
            String skuParamsCacheKey = RobotRedisKeyUtil.getStreamChatSkuParamsCacheKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin(), lastSkuId);
            if (StringUtil.isNotEmpty(lastSkuId)) {
                String skuParams = jimRedisService.get(skuParamsCacheKey);
                if (StringUtil.isNotEmpty(skuParams)) {
                    Map skuParamObj = JsonUtil.parseObject(skuParams, Map.class);
                    if (skuParamObj.containsKey("nutrition_instructions")) {
                        String skuInstructions = buildskuInstructions((Map) skuParamObj.get("nutrition_instructions"));
                        if (StringUtil.isNotEmpty(skuInstructions)) {
                            parameter.setNutrition_instructions(skuInstructions);
                        }
                    }
                    if (skuParamObj.containsKey("similar_QA_knowledges")) {
                        parameter.setSimilar_QA_knowledges(skuParamObj.get("similar_QA_knowledges"));
                    }
                }
            }
        }
        Map<String, Object> simpleParam = new HashMap<>();
        if (Objects.nonNull(parameter.get__proxy_simple_param())) {
            simpleParam = parameter.get__proxy_simple_param();
        }
        simpleParam.put("screenItemId", chatModelParam.getScreenItemId());
        simpleParam.put("screenRecordId", Long.valueOf(chatModelParam.getBusinessId()));
        simpleParam.put("streamChatId", chatModelParam.getStreamChatId());
        parameter.set__proxy_simple_param(simpleParam);
        setPromptVars(parameter, screenItemInfo.getPin());
        logger.info("RobotChatbotSseChatModelParamBuild_172Vega.run chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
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
                JSONObject bizCodeObj = RobotMsgParseUtil.parseBizDataObj(chatMessage);
                if (Objects.nonNull(bizCodeObj) && "sendGift".equals(bizCodeObj.getString("bizCode"))) {
                    //送礼神器第二轮
                    if (bizCodeObj.containsKey("round") && "2".equals(bizCodeObj.getString("round"))) {
                        if (StringUtil.isNotBlank(chatMessage.getBody().getChatinfo().getCustomJsonData())) {
                            JSONObject customJsonData = JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData());
                            if (customJsonData.containsKey("bizData")) {
                                String bizData = customJsonData.getString("bizData");
                                List<Map> bizDataObj = JsonUtil.parseArray(bizData, Map.class);
                                String gender = "";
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
                                            case "核心需求":
                                                demand = values;
                                                break;
                                        }
                                    }
                                }
                                List<Map> msgList = new ArrayList<>();
                                Map txtMsg = new HashMap();
                                txtMsg.put("type", "text");
                                txtMsg.put("text", "给" + gender + role + "送" + demand + "的营养品");
                                msgList.add(txtMsg);
                                message.setContent(msgList);
                                message.setContent(msgList);
                            }
                        }
                    }
                } else if (Objects.nonNull(bizCodeObj) && ChatbotBizCodeEnum.PERSONAL_NUTRITION_PLAN.getCode().equals(bizCodeObj.getString("bizCode"))) {
                    // 定制方案第二轮解析卡片参数
                    if (bizCodeObj.containsKey("node") && "2".equals(bizCodeObj.getString("node"))) {
                        // 根据不同补充信息卡片类型，获得message
                        if (bizCodeObj.containsKey("cardType")) {
                            if ("customCard".equals(bizCodeObj.getString("cardType"))) {
                                if (StringUtil.isNotBlank(chatMessage.getBody().getChatinfo().getCustomJsonData())) {
                                    JSONObject customJsonData = JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData());
                                    if (customJsonData.containsKey("bizData")) {
                                        String bizData = customJsonData.getString("bizData");
                                        List<Map> bizDataObj = JsonUtil.parseArray(bizData, Map.class);
                                        StringBuilder text = new StringBuilder();
                                        for (Map selected : bizDataObj) {
                                            if (selected.containsKey("title")) {
                                                String title = selected.get("title").toString();
                                                String values = selected.get("values").toString();
                                                if ("无要求".equals(values)) {
                                                    values = "";
                                                }
                                                text.append(title).append("：").append(values).append("\n");
                                            }
                                        }
                                        List<Map> msgList = new ArrayList<>();
                                        Map txtMsg = new HashMap();
                                        txtMsg.put("type", "text");
                                        txtMsg.put("text", text.toString());
                                        msgList.add(txtMsg);
                                        message.setContent(msgList);
                                    }
                                }
                            }
                            if ("addMoreInfoCard".equals(bizCodeObj.getString("cardType"))) {
                                if (StringUtil.isNotBlank(chatMessage.getBody().getContent())) {
                                    JSONObject content = JSON.parseObject(chatMessage.getBody().getContent());
                                    List<Map> msgList = new ArrayList<>();
                                    Map txtMsg = new HashMap();
                                    txtMsg.put("type", "text");
                                    txtMsg.put("text", content.getString("text"));
                                    msgList.add(txtMsg);
                                    message.setContent(msgList);
                                }
                            }
                        }
                    }
                }
                break;
            default:
                break;
        }
        logger.info("RobotChatbotSseChatModelParamBuild_172Vega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }

    private void setRouterCode(ScreenItemInfo screenItemInfo, ScreenRecordDTO screenRecord, ChatModelParam chatModelParam, JSONObject bizDataObj) {
        String bizCode = "";
        String node = null;
        if (Objects.nonNull(bizDataObj)) {
            bizCode = bizDataObj.getString("bizCode");
            if (bizDataObj.containsKey("node")) {
                node = bizDataObj.getString("node");
            }
            //设置意图参数
            if (bizDataObj.containsKey("intent")) {
                chatModelParam.getParameter().setIntent(bizDataObj.getString("intent"));
            }
            if (bizDataObj.containsKey("subcommand")) {
                chatModelParam.getParameter().setSubcommand(bizDataObj.getString("subcommand"));
            }
        }
        chatModelParam.setRouter_code("chatbot.nutritionist.general");
        String bizCodeFromUrl = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
        if (StringUtil.isNotEmpty(bizCodeFromUrl)) {
            if (bizCodeFromUrl.equals(ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode())) {
                chatModelParam.setRouter_code("chatbot.nutritionist.sxy");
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
        if (ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode().equals(bizCode)) {
            chatModelParam.getParameter().setEntrance_source(4);
            chatModelParam.setBiz_code("山河-352");
        }
        chatModelParam.getParameter().setSource_router_code(chatModelParam.getRouter_code());
        if (ChatbotBizCodeEnum.PERSONAL_NUTRITION_PLAN.getCode().equals(bizCode)) {
            //如果用户没在页面选择就诊人，但是之前选过就诊人，则传入选择的就诊人
            if (Objects.isNull(chatModelParam.getParameter().getPatient_id())) {
                Long pid = screenItemInfo.getPid();
                String pin = screenItemInfo.getPin();
                PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(pin, pid);
                if (Objects.nonNull(patientBaseInfoDTO)) {
                    chatModelParam.getParameter().setPatient_id(String.valueOf(pid));
                }
            }
            if (StringUtil.isBlank(chatModelParam.getParameter().getIntent()) && StringUtil.isBlank(chatModelParam.getParameter().getSubcommand())) {
                // 配置定制方案的routerCode和bizCode
                chatModelParam.setRouter_code("chatbot.nutritionist.plan");
                if ("1".equals(node)) {
                    chatModelParam.setBiz_code("nutrition_plan_First");
                } else if ("2".equals(node)) {
                    chatModelParam.setBiz_code("nutrition_plan_Depth");
                } else if ("3".equals(node)) {
                    chatModelParam.setBiz_code("nutrition_plan_productDesc");
                }
                chatModelParam.getParameter().setEntrance_source(3);
                chatModelParam.getParameter().setNode(node);
            }
            if (bizDataObj.containsKey("inputType")) {
                chatModelParam.getParameter().setOperation_method(bizDataObj.getString("inputType"));
            }
        }
        if (ChatbotBizCodeEnum.GIFT_SELECT.getCode().equals(bizCode)) {
            chatModelParam.setRouter_code("chatbot.nutritionist.pick");
            Integer nodeInt = bizDataObj.getIntValue("node");
            if (Objects.nonNull(nodeInt) && nodeInt <= 5) {
                chatModelParam.getParameter().setEntrance_source(2);
                chatModelParam.getParameter().setNode(bizDataObj.getString("node"));
                if (bizDataObj.containsKey("inputType")) {
                    chatModelParam.getParameter().setOperation_method(bizDataObj.getString("inputType"));
                }
            }
        }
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

    /**
     * (22:30 - 5:00]，传入参数值
     *
     * @param parameter
     */
    private void setPromptVars(ChatModelParam.Parameter parameter, String userPin) {
        //每个自然日只带入一次
        String caringWordsFlagKey = "robot_prompt_var_caring_words_" + userPin;
        String caringWordsFlag = jimRedisService.get(caringWordsFlagKey);
        if ("1".equals(caringWordsFlag)) {
            return;
        }
        LocalTime now = LocalTime.now();
        LocalTime start = LocalTime.of(5, 0);   // 05:00
        LocalTime end = LocalTime.of(22, 30);   // 22:30
        if (!now.isAfter(start) || now.isAfter(end)) {
            parameter.setCaring_words(caringWords);
            end = LocalTime.of(23, 59, 59);
            long seconds = Duration.between(now, end).getSeconds();
            logger.info("RobotChatbotSseChatModelParamBuild_172Vega.run setPromptVars seconds={}", seconds);
            jimRedisService.setEx(caringWordsFlagKey, "1", seconds, TimeUnit.SECONDS);
        }
    }
}
