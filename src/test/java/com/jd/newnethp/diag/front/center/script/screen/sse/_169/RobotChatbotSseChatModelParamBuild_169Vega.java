package com.jd.newnethp.diag.front.center.script.screen.sse._169;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 169 模型参数个性化构建脚本
 */
public class RobotChatbotSseChatModelParamBuild_169Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenItemInfoCacheService itemInfoCacheService;

    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_169Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_169Vega chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);
        Map<String, Object> bizRound = new HashMap<>();
        if (binding.hasVariable("bizRound")) {
            bizRound = (Map<String, Object>) binding.getVariable("bizRound");
        }
        ScreenRecordDTO screenRecord = (ScreenRecordDTO) binding.getVariable("screenRecord");

        chatModelParam.setPreMessageId(chatMessage.getMid().toString());
        boolean robotSceneFlagUpdate = false;
        String bizCode = null;
        String bizType = null;
        int round = 1;

        ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
        final Boolean markdown = templateItemInfo.getMarkdown();
        if (markdown) {
            parameter.setMarkdown_mode(true);
            parameter.setOutputFormat("1. 尽可能使用 markdown 格式化段落、列表、表格和引号。\n" +
                    " 2.回答时先以正文形式开始，过程中根据需要使用二级和三级标题分隔回答的分点内容，如\"## 标题\"，禁止以任何标题形式作为整个回答的开头。\n" +
                    " 3.对于分点描述中的标题请使用加粗文本。\n" +
                    " 4.对于分点描述中需要强调的关键词请使用加粗文本，关键词必选是疾病词、症状词、产品词。例如：**阿莫西林胶囊**\n" +
                    " 5.列表使用单个换行符，段落使用双换行符。\n" +
                    " 6.使用 markdown 渲染搜索结果中给出的图像。\n" +
                    " 7.永远不要写 URL 或链接。");
        }

        String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
        JSONObject customJsonData = new JSONObject();
        if (StringUtil.isNotBlank(customJsonData1)) {
            customJsonData = JsonUtil.parseObject(customJsonData1);
        }
        logger.info("RobotChatbotSseChatModelParamBuild_169Vega.buildStreamParam msg customJsonData：{}", customJsonData1);
        boolean isSelfCheck = false;
        //症状自查标识
        Integer selfCheckFlag = null;
        if (Objects.nonNull(customJsonData)) {
            selfCheckFlag = customJsonData.getInteger(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode());
        }
        logger.info("RobotChatbotSseChatModelParamBuild_169Vega.buildStreamParam selfCheckFlag：{}", selfCheckFlag);
        if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 1)) {
            ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
            procedureId.setLlm_response("144");
            procedureId.setAttachments(Collections.singletonList("145"));
            parameter.setProcedure_id(procedureId);
            parameter.setOperation_method("self_check");
            isSelfCheck = true;
        }
        final boolean exsits = jimRedisService.exsits("additional_information_" + screenItemInfo.getPin() + screenItemInfo.getSid());
        if (exsits) {
            isSelfCheck = true;
            parameter.setOperation_method("self_check_second_input");
            jimRedisService.del("additional_information_" + screenItemInfo.getPin() + screenItemInfo.getSid());
        }
        if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 2)) {
            ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
            procedureId.setLlm_response("446");

            parameter.setProcedure_id(procedureId);
            parameter.setOperation_method("label");
            isSelfCheck = true;
            parameter.setIntent("symptom_consult");
        }
        if (!isSelfCheck && ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode().equals(screenItemInfo.getRobotSceneFlag())) {
            screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.JDH_CHATBOT.getCode());
            robotSceneFlagUpdate = true;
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
        //获取业务标识
        if (customJsonData.containsKey("robotSceneFlag")) {
            String robotSceneFlag = customJsonData.getString("robotSceneFlag");
            if (StringUtil.isNotEmpty(robotSceneFlag) && !robotSceneFlag.equals(screenItemInfo.getRobotSceneFlag())) {
                screenItemInfo.setRobotSceneFlag(robotSceneFlag);
                robotSceneFlagUpdate = true;
            }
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

        // 更换健康档案
        Long patientId = null;
        boolean isHealthyRecordPatientSelectBizCode = Objects.equals(bizCode, "healthyRecordPatientSelect") && customJsonData.containsKey("patientId");
        logger.info("RobotChatbotSseChatModelParamBuild_169Vega.buildStreamParam isHealthyRecordPatientSelectBizCode={}", isHealthyRecordPatientSelectBizCode);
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
                JSONObject bizDataObj = RobotMsgParseUtil.parseBizDataObj(chatMessage);
                String msgText = "";
                if (Objects.nonNull(bizDataObj)) {
                    msgText = bizDataObj.getString("lastQuery");
                }
                message.setContent(msgText);
            } else {
                message = getMessage(chatMessage, selfCheckFlag, bizRound);
            }
            chatModelParam.setMessages(Collections.singletonList(message));
        }
        //带入消息参数
        if (MapUtils.isEmpty(chatModelParam.getInternalParamters())) {
            Map internalParamters = new HashMap();
            internalParamters.putAll(bizRound);
            chatModelParam.setInternalParamters(internalParamters);
        }

        if (MapUtils.isEmpty(bizRound)) {
            //退出拍照提问
            if (ChatbotBizCodeEnum.PICTURE_QUESTION.getCode().equals(screenItemInfo.getRobotSceneFlag())) {
                screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.JDH_CHATBOT.getCode());
                robotSceneFlagUpdate = true;
            }
        } else {
            if (!ChatbotBizCodeEnum.PICTURE_QUESTION.getCode().equals(screenItemInfo.getRobotSceneFlag())) {
                screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode());
                robotSceneFlagUpdate = true;
            }
        }

        String bizCodeFromUrl = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
        logger.info("chatModelParam.buildStreamParam bizCodeFromUrl：{}", bizCodeFromUrl);

        chatModelParam.setParameter(parameter);
        if (robotSceneFlagUpdate) {
            itemInfoCacheService.updateScreenItemInfoCache(screenItemInfo, screenItemInfo.getRobotSceneFlag(), "RobotChatbotSseChatVega");
        }
        logger.info("RobotChatbotSseChatModelParamBuild_169Vega.run chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        return chatModelParam;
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
                if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 2)) {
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
                }
                break;
            default:
                break;
        }
        logger.info("RobotChatbotSseChatVega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }

}
