package com.jd.newnethp.diag.front.center.script.screen.sse._173;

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
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 173 模型参数个性化构建脚本
 */
public class RobotChatbotSseChatModelParamBuild_173Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Autowired
    private ABTestService abTestService;

    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_173Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_173Vega chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);
        Map<String, Object> bizRound = new HashMap<>();
        if (binding.hasVariable("bizRound")) {
            bizRound = (Map<String, Object>) binding.getVariable("bizRound");
        }
        chatModelParam.setPreMessageId(chatMessage.getMid().toString());
        String bizCode = null;
        String bizType = null;
        int round = 1;
        chatModelParam.setApp_key("369eb8ca-018a-4306-b5f1-f0919c016a5e");
        ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
        String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
        JSONObject customJsonData = new JSONObject();
        if (StringUtil.isNotBlank(customJsonData1)) {
            customJsonData = JsonUtil.parseObject(customJsonData1);
        }
        logger.info("RobotChatbotSseChatModelParamBuild_173Vega.buildStreamParam msg customJsonData：{}", customJsonData1);
        //症状自查标识
        Integer selfCheckFlag = null;
        if (Objects.nonNull(customJsonData)) {
            selfCheckFlag = customJsonData.getInteger(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode());
        }
        logger.info("RobotChatbotSseChatModelParamBuild_173Vega.buildStreamParam selfCheckFlag：{}", selfCheckFlag);
        if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 1)) {
            ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
            procedureId.setLlm_response("144");
            procedureId.setAttachments(Collections.singletonList("145"));
            parameter.setProcedure_id(procedureId);
            parameter.setOperation_method("self_check");
        }
        final Boolean markdown = templateItemInfo.getMarkdown();
        if (markdown) {
            parameter.setMarkdown_mode(true);
        }

        if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 2)) {
            ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
            procedureId.setLlm_response("446");

            parameter.setProcedure_id(procedureId);
            parameter.setOperation_method("label");
            parameter.setIntent("symptom_consult");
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
        }

        String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        //营养师商详、器械商详，补充说明书和QA作为参数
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
                if (StringUtil.isBlank(parameter.getNutrition_instructions()) && skuParamObj.containsKey("sku_raw_knowledge")) {
                    final Object o = skuParamObj.get("sku_raw_knowledge");
                    parameter.setNutrition_instructions(JSON.toJSONString(o));
                }
                if (skuParamObj.containsKey("similar_QA_knowledges")) {
                    parameter.setSimilar_QA_knowledges(skuParamObj.get("similar_QA_knowledges"));
                }
            }
        }

        if (CollectionUtil.isEmpty(chatModelParam.getMessages())) {
            ChatModelParam.Message message = getMessage(chatMessage, selfCheckFlag, bizRound);
            chatModelParam.setMessages(Collections.singletonList(message));
        }
        String recordBizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        if (StringUtil.isBlank(recordBizCode)) {
            //泛场景使用这个
            chatModelParam.setRouter_code("PetRobot.Default");
        } else {
            //商详场
            chatModelParam.setRouter_code("PetRobot.sxy");
        }
        setCidRouterCode(chatModelParam, screenItemInfo, lastSkuId);
        chatModelParam.setParameter(parameter);

        logger.info("RobotChatbotSseChatModelParamBuild_173Vega.run chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        return chatModelParam;
    }


    private void setCidRouterCode(ChatModelParam chatModelParam, ScreenItemInfo screenItemInfo, String skuId) {
        if (StringUtil.isBlank(skuId)) {
            return;
        }
        //skuRedisKey 查询skuId，拿到三级类目id
        SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);
        if (skuInfoDTO == null) {
            return;
        }
        //调用试金石
        UserInfo userInfo = new UserInfo();
        userInfo.setUserPin(screenItemInfo.getPin());
        ExpLabel label = abTestService.getExpLabelInfo(userInfo, "JDHNethpPatient_99144", "old");
        Boolean grayscaleResultBool = abTestService.getBooleanValue("JDHNethpPatient_99144", label.getLabel(), "result", false);
        // 根据Cid获取配置
        if (Objects.nonNull(skuInfoDTO.getCid()) && Objects.equals(skuInfoDTO.getCid(), 31459)) {
            chatModelParam.setRouter_code("PetRobot.QC2.sxy");
        }
        if (Objects.nonNull(skuInfoDTO.getCid()) && Objects.equals(skuInfoDTO.getCid(), 31452)) {
            //true-实验组
            if (grayscaleResultBool) {
                chatModelParam.setRouter_code("PetRobot.sxy.WG");
            } else {
                chatModelParam.setRouter_code("PetRobot.sxy");
            }
        }
        if (Objects.nonNull(skuInfoDTO.getCid()) && Objects.equals(skuInfoDTO.getCid(), 31453)) {
            //true-实验组
            if (grayscaleResultBool) {
                chatModelParam.setRouter_code("PetRobot.PF.sxy");
            } else {
                chatModelParam.setRouter_code("PetRobot.sxy");
            }
        }
    }


    private String buildskuInstructions(Map skuProperty) {
        if (MapUtils.isEmpty(skuProperty)) {
            return null;
        }
        List<String> sortedProNames = Arrays.asList("产品名", "品牌名", "适宜对象", "不适宜对象", "产品功能", "功效", "成分", "产品卖点", "用法用量", "注意事项",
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


    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage, Integer selfCheckFlag, Map<String, Object> bizRound) {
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
            default:
                break;
        }
        logger.info("RobotChatbotSseChatModelParamBuild_173Vega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }


}
