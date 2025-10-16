package com.jd.newnethp.diag.front.center.script.screen.sse._179;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 177 模型参数个性化构建脚本
 */
public class RobotChatbotSseChatModelParamBuild_179Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;
    @Autowired
    private JimRedisService jimRedisService;

    private static final String notWantToAnswer = "直接给我解答建议";

    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_179Vega chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        ScreenRecordDTO screenRecord = (ScreenRecordDTO) binding.getVariable("screenRecord");
        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable("listener");
        Map<String, Object> bizRound = new HashMap<>();
        if (binding.hasVariable("bizRound")) {
            bizRound = (Map<String, Object>) binding.getVariable("bizRound");
        }
        chatModelParam.setPreMessageId(chatMessage.getMid().toString());
        String bizCode = null;
        String bizType = null;
        int round = 1;
        int currentRounds = 1;

        ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();

        //医生数字人专属逻辑：都带着医生信息
        Map ext = screenItemInfo.getExtInfo();
        if (ext.containsKey("name")) {
            parameter.setName(ext.get("name").toString());
        }
        if (ext.containsKey("occupation")) {
            parameter.setOccupation(ext.get("occupation").toString());
        }
        if (ext.containsKey("department")) {
            parameter.setDepartment(ext.get("department").toString());
        }
        if (ext.containsKey("adopt")) {
            parameter.setAdopt(ext.get("adopt").toString());
        }
        if (ext.containsKey("service")) {
            parameter.setService(JsonUtil.toJSONStringWithDateFormat(ext.get("service")));
        }
        if (ext.containsKey("introduction")) {
            parameter.setIntroduction(ext.get("introduction").toString());
        }
//        String doctorId = null;
//        if (ext.containsKey("doctorId")) {
//            parameter.setDoctorId(ext.get("doctorId").toString());
//            doctorId = ext.get("doctorId").toString();
//        }

        String chatCode = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "chatCode");
        if (StringUtil.isNotBlank(chatCode)) {
            String userContentByRecord = RobotRedisKeyUtil.getUserContentListKey(chatCode, screenItemInfo.getPin());
            String userContentListString = jimRedisService.hGet(userContentByRecord, "content");
            logger.info("RobotChatbotSseChatModelParamBuild_177Vega.buildStreamParam userContentByRecord:{},userContentListString：{}", userContentByRecord, userContentListString);
            parameter.setQaDetail(userContentListString);
        }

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
        JSONObject customBiz = customJsonData.getJSONObject("customBiz");
        JSONObject bizResult = customJsonData.getJSONObject("bizResult");
        String subcommand = null;
        String intent = null;
        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.buildStreamParam msg customJsonData：{}", customJsonData.toJSONString());
        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.buildStreamParam customBiz：{}，bizResult：{}", JsonUtil.toJSONString(customBiz), JsonUtil.toJSONString(bizResult));

        if (customBiz != null && customBiz.containsKey("subcommand")) {
            subcommand = customBiz.getString("subcommand");
        }
        if (customBiz != null && customBiz.containsKey("intent")) {
            intent = customBiz.getString("intent");
        }
        //获取业务标识
        if (customJsonData.containsKey("bizCode")) {
            bizCode = customJsonData.getString("bizCode");
            if (customJsonData.containsKey("round")) {
                round = customJsonData.getInteger("round");
            }
        }
        if (customBiz != null && Objects.equals(customBiz.getString("bizCode"), "doctorHomeAgentGraphicService")) {
            bizCode = customBiz.getString("bizCode");
        }
        if (customBiz != null && Objects.equals(customBiz.getString("bizCode"), "stopDetailedQaProcess")) {
            bizCode = customBiz.getString("bizCode");
        }

        //获取业务标识
        if (customJsonData.containsKey("pictureAiType")) {
            bizType = customJsonData.getString("pictureAiType");
        }
        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.buildStreamParam subcommand：{},intent：{},bizCode：{},bizType：{}", subcommand, intent, bizCode, bizType);


        //症状自查标识
        Integer selfCheckFlag = null;
        if (Objects.nonNull(customJsonData)) {
            selfCheckFlag = customJsonData.getInteger(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode());
        }
        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.buildStreamParam selfCheckFlag：{}", selfCheckFlag);
        if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 1)) {
            ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
            procedureId.setLlm_response("144");
            procedureId.setAttachments(Collections.singletonList("145"));
            parameter.setProcedure_id(procedureId);
            parameter.setOperation_method("self_check");
        }

        if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 2)) {
            ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
            procedureId.setLlm_response("446");
            parameter.setProcedure_id(procedureId);
            parameter.setOperation_method("label");
            parameter.setIntent("symptom_consult");
        }

        parameter.setSwitch_role(false);

        // 更换健康档案
        Long patientId = null;
        boolean isHealthyRecordPatientSelectBizCode = Objects.equals(bizCode, "healthyRecordPatientSelect") && customJsonData.containsKey("patientId");
        Long screenRecordId = listener.getScreenItemInfo().getScreenRecordId();
        // 详细问诊标记
        ChatBotDetailQaInfo detailedQaInfoCache = null;

        if (Objects.nonNull(customBiz)) {
            String detailedQaIdStr = customBiz.getString("detailedQaIdStr");
            Long detailedScreenRecordId = customBiz.getLong("screenRecordId");
            if (detailedQaIdStr != null && detailedScreenRecordId != null) {
                detailedQaInfoCache = JsonUtil.parseObject(JsonUtil.toJSONString(customBiz), ChatBotDetailQaInfo.class);
            }
            if (Objects.nonNull(detailedScreenRecordId) && !Objects.equals(detailedScreenRecordId, screenRecordId)) {
                logger.info("RobotChatbotSseChatModelParamBuild_174Vega.run 当前检测Id已经更换");
                detailedQaInfoCache = null;
            }
            if (Objects.nonNull(detailedQaInfoCache) && StringUtil.isNotBlank(detailedQaIdStr)) {
                detailedQaInfoCache.setDetailedQaId(Long.valueOf(detailedQaIdStr));
            }
        }
        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.run detailedQaInfoCache={}", JsonUtil.toJSONString(detailedQaInfoCache));


        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.buildStreamParam isHealthyRecordPatientSelectBizCode={},bizCode:{},patientId:{}", isHealthyRecordPatientSelectBizCode, bizCode, patientId);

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
                //切换档案id,强制给算法传患者id
                patientId = customBiz.getLong("patientId");
                parameter.setPatient_id(String.valueOf(patientId));
            } else {
                message = getMessage(chatMessage, selfCheckFlag, bizRound);
            }
            chatModelParam.setMessages(Collections.singletonList(message));
        }
        List<String> detailedQaStatusEndList = Arrays.asList("end", "-1");

        boolean isMaxRounds = false;
        // 用户手动点击停止
        int configMaxRound = Integer.parseInt(templateItemInfo.getExtInfo().get("maxRound").toString());
        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.run configMaxRound={}", configMaxRound);
        // 如果详细问诊前端回传的已经结束，就不在进行处理
        boolean isDetailedStop = false;
        if (Objects.nonNull(detailedQaInfoCache)) {
            if (detailedQaStatusEndList.contains(detailedQaInfoCache.getDetailedAaStatus())) {
                logger.info("RobotChatbotSseChatModelParamBuild_179Vega.run 当前的详细问诊已经结束");
                detailedQaInfoCache = null;
            } else {
                currentRounds = detailedQaInfoCache.getCurrentRounds();
                logger.info("RobotChatbotSseChatModelParamBuild_179Vega.run currentRounds={}", currentRounds);
                isMaxRounds = ((currentRounds + 1) >= configMaxRound);
                isDetailedStop = (Objects.equals("stopDetailedQaProcess", bizCode) || isMaxRounds);
                if (isDetailedStop) {
                    detailedQaInfoCache.setDetailedAaStatus("stop");
                    detailedQaInfoCache.setUserStopScene("maxRoundLimit");
                    parameter.setDetailed_qa_status("stop");
                }
                listener.putVariable("chatBotDetailQaInfo", detailedQaInfoCache);
            }
        }
        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.run detailedQaInfoCache={}", JsonUtil.toJSONString(detailedQaInfoCache));
        boolean isInDetailedIng = Objects.nonNull(detailedQaInfoCache) && !detailedQaStatusEndList.contains(detailedQaInfoCache.getDetailedAaStatus());
        if (isInDetailedIng) {
            bizCode = null;
            Long detailedPatientId = detailedQaInfoCache.getPatientId();
            if (Objects.nonNull(detailedPatientId)) {
                parameter.setPatient_id(String.valueOf(detailedPatientId));
                parameter.setEntrance_source(0);
            }
        }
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


        if (customBiz != null && Objects.equals(customBiz.getString("bizCode"), "doctorServiceOpeningWelcomeMessage")) {
            parameter.setEntrance_source(6);
            intent = "small_talk";
            subcommand = "开屏欢迎语";
            chatModelParam.setBiz_code("医生欢迎语");
            chatModelParam.getMessages().get(0).setContent(" ");
            listener.putVariable("sendDongDongStop", true);
        }

        if (customBiz != null && Objects.equals(customBiz.getString("bizCode"), "doctorProfileText")) {
            parameter.setEntrance_source(7);
            intent = "small_talk";
            subcommand = "医生介绍";
            chatModelParam.setBiz_code("医生介绍");
            if (ext != null && ext.containsKey("querySentence")) {
                chatModelParam.getMessages().get(0).setContent(ext.getOrDefault("querySentence", " "));
            } else {
                chatModelParam.getMessages().get(0).setContent(" ");
            }
            listener.putVariable("sendDongDongStop", true);
        }

        if (Objects.equals(bizCode, "doctorHomeAgentGraphicService") || Objects.equals(bizCode, "doctorHomeAgentBottomGraphicServicePatientSelect")) {
            intent = "symptom_consult";
            subcommand = "问诊咨询-疾病";
            chatModelParam.setBiz_code("医生智能体-底部图文服务");
            if (Objects.equals(bizCode, "doctorHomeAgentBottomGraphicServicePatientSelect")) {
                String lastQuery = customBiz.getString("lastQuery");
                if (StringUtil.isNotBlank(lastQuery) && Objects.equals(chatMessage.getBody().getType(), "text")) {
                    chatMessage.getBody().setContent(lastQuery);
                    chatModelParam.getMessages().get(0).setContent(lastQuery);
                }
            }
        }
        parameter.setIntent(intent);
        parameter.setSubcommand(subcommand);
        chatModelParam.setParameter(parameter);
        chatModelParam.setRouter_code("doctor.general.default");

        logger.info("RobotChatbotSseChatModelParamBuild_179Vega.run chatModelParam={}", JsonUtil.toJSONString(chatModelParam));
        return chatModelParam;
    }


    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage, Integer
            selfCheckFlag, Map<String, Object> bizRound) {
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
                    List<String> separationImgList = separationImg(imgUrl);
                    for (String url : separationImgList) {
                        Map imgMsg = new HashMap();
                        imgMsg.put("type", "image_url");
                        Map urlMap = new HashMap();
                        urlMap.put("url", url);
                        imgMsg.put("image_url", urlMap);
                        msgList.add(imgMsg);
                    }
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
                    msgList.add(txtMsg);
                    List<String> separationImgList = separationImg(imgUrl1);
                    for (String url : separationImgList) {
                        Map imgMsg = new HashMap();
                        imgMsg.put("type", "image_url");
                        Map urlMap = new HashMap();
                        urlMap.put("url", url);
                        imgMsg.put("image_url", urlMap);
                        msgList.add(imgMsg);
                    }
                    message.setContent(msgList);
                }
            default:
                break;
        }
        logger.info("RobotChatbotSseChatModelParamBuild_179Vega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }


    private List<String> separationImg(String imgUrl) {
        List<String> itemsList = Arrays.stream(imgUrl.split(","))
                .collect(Collectors.toList());
        return itemsList;
    }


}
