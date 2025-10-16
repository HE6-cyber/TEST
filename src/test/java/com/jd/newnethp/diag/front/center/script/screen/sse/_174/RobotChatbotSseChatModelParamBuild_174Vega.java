package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * 174 模型参数个性化构建脚本
 */
public class RobotChatbotSseChatModelParamBuild_174Vega extends SingletonScript {

    private static final String notWantToAnswer = "直接给我解答建议";
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Resource
    private ExecutorService aiStreamChatTTLThreadPoolTaskExecutor;

    @Autowired
    private VegaService vegaService;



    @Override
    public Object run(Binding binding) {

        logger.info("RobotChatbotSseChatModelParamBuild_174Vega.binding={}", JsonUtil.toJSONString(binding));
        ChatModelParam chatModelParam = (ChatModelParam) binding.getVariable("chatModelParam");
        logger.info("RobotChatbotSseChatModelParamBuild_174Vega chatModelParam={}",
                JsonUtil.toJSONString(chatModelParam));
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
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
        final Boolean markdown = templateItemInfo.getMarkdown();
        if (markdown) {
            parameter.setMarkdown_mode(true);
        }

        String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
        JSONObject customJsonData = new JSONObject();
        if (StringUtil.isNotBlank(customJsonData1)) {
            customJsonData = JsonUtil.parseObject(customJsonData1);
        }
        logger.info("RobotChatbotSseChatModelParamBuild_174Vega.buildStreamParam msg customJsonData：{}",
                customJsonData1);
        //症状自查标识
        Integer selfCheckFlag = null;
        if (Objects.nonNull(customJsonData)) {
            selfCheckFlag = customJsonData.getInteger(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode());
        }
        logger.info("RobotChatbotSseChatModelParamBuild_174Vega.buildStreamParam selfCheckFlag：{}", selfCheckFlag);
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
        // 详细问诊标记
        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
        String customBizCode = null;
        if (Objects.nonNull(customBiz)) {
            customBizCode = customBiz.getString("bizCode");
        }
        // 更换健康档案
        Long patientId = null;
        boolean isHealthyRecordPatientSelectBizCode = Objects.equals(customBizCode, "healthyRecordPatientSelect") && customJsonData.containsKey("patientId");
        logger.info("RobotChatbotSseChatModelParamBuild_174Vega.buildStreamParam "
                + "isHealthyRecordPatientSelectBizCode={}", isHealthyRecordPatientSelectBizCode);
        String biz = CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "biz");
        boolean needHandlerSelectPatient = Objects.equals(ChatbotUrlBizEnum.HY_JUMP.getCode(), biz) || Objects.equals(ChatbotUrlBizEnum.DJ_JUMP.getCode(),biz);

        Long  patientUrlId = null;
        try {
            String patientIdUrlStr = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(),"patientId");
            if (StringUtil.isNotBlank(patientIdUrlStr)){
                patientUrlId =Long.valueOf(patientIdUrlStr);
            }
        }catch (Throwable ex){
            logger.info("RobotChatbotSseChatModelParamBuild_174Vega.buildStreamParam  parsePid ex",ex);
        }



        Long  screenRecordId  = listener.getScreenItemInfo().getScreenRecordId();

        ChatBotDetailQaInfo detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(listener.getScreenItemInfo().getPin(),listener.getScreenItemInfo().getScreenRecordId());
        if (Objects.isNull(detailedQaInfoCache)){
            if (Objects.nonNull(customBiz)) {
                detailedQaInfoCache = JsonUtil.parseObject(JsonUtil.toJSONString(customBiz), ChatBotDetailQaInfo.class);
                String detailedQaIdStr = customBiz.getString("detailedQaIdStr");
                Long  detailedScreenRecordId = customBiz.getLong("screenRecordId");
                if (Objects.nonNull(detailedScreenRecordId) && !Objects.equals(detailedScreenRecordId,screenRecordId)){
                    logger.info("RobotChatbotSseChatModelParamBuild_174Vega.run 当前检测Id已经更换");
                    detailedQaInfoCache = null;
                }
                if (Objects.nonNull(detailedQaInfoCache) && StringUtil.isNotBlank(detailedQaIdStr)){
                    detailedQaInfoCache.setDetailedQaId(Long.valueOf(detailedQaIdStr));
                }
            }
        }
        List<String> detailedQaStatusEndList = Arrays.asList("end", "-1");
        boolean isMaxRounds = false;
        // 用户手动点击停止// 达到最大轮次
        int configMaxRound = Integer.parseInt(templateItemInfo.getExtInfo().get("maxRound").toString());
        Map<String,Object> maxRoundsConfig = (Map<String, Object>) templateItemInfo.getExtInfo().getOrDefault("detailedQaMaxRoundsConfig",new HashMap<>());
        if (maxRoundsConfig.containsKey(biz)){
            configMaxRound = Integer.parseInt(maxRoundsConfig.get(biz).toString());
        }
        logger.info("RobotChatbotSseChatModelParamBuild_174Vega.run configMaxRound={},biz={}", configMaxRound,biz);

        // 如果详细问诊前端回传的已经结束，就不在进行处理
        boolean isDetailedStop= false;
        if (Objects.nonNull(detailedQaInfoCache)) {
            if (detailedQaStatusEndList.contains(detailedQaInfoCache.getDetailedAaStatus())){
                logger.info("RobotChatbotSseChatModelParamBuild_174Vega.run 当前的详细问诊已经结束");
                detailedQaInfoCache = null;
            }else {
                currentRounds = detailedQaInfoCache.getCurrentRounds();
                logger.info("RobotChatbotSseChatModelParamBuild_174Vega.run currentRounds={}", currentRounds);
                isMaxRounds = ((currentRounds+1) >= configMaxRound);
                isDetailedStop= (Objects.equals("stopDetailedQaProcess", customBizCode) || isMaxRounds);
                if (isDetailedStop){
                    detailedQaInfoCache.setDetailedAaStatus("stop");
                    detailedQaInfoCache.setUserStopScene("maxRoundLimit");
                    robotDetailedQaCacheUtils.updateDetailedQaInfoCache(listener.getScreenItemInfo().getPin(),screenRecordId,detailedQaInfoCache);
                }
               listener.putVariable("chatBotDetailQaInfo", detailedQaInfoCache);
            }
        }
        logger.info("RobotChatbotSseChatModelParamBuild_174Vega.run detailedQaInfoCache={}", JsonUtil.toJSONString(detailedQaInfoCache));

        boolean isInDetailedIng = Objects.nonNull(detailedQaInfoCache) && !detailedQaStatusEndList.contains(detailedQaInfoCache.getDetailedAaStatus());
        if (isInDetailedIng) {
            bizCode = null;
            Long detailedPatientId = detailedQaInfoCache.getPatientId();
            if (Objects.nonNull(detailedPatientId)) {
                parameter.setPatient_id(String.valueOf(detailedPatientId));
                listener.putVariable("selectPatientId", detailedPatientId);
                parameter.setEntrance_source(0);
            }
        }
        if (StringUtil.isNotEmpty(bizCode)) {
            ChatbotBizCodeEnum bizCodeEnum = ChatbotBizCodeEnum.fromCode(bizCode);
            if (Objects.nonNull(bizCodeEnum) && Objects.equals(bizCodeEnum.getCode(),ChatbotBizCodeEnum.PICTURE_QUESTION.getCode())) {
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
        if (isHealthyRecordPatientSelectBizCode || needHandlerSelectPatient) {
            if (customJsonData.containsKey("patientId")) {
                patientId = customJsonData.getLong("patientId");
            }
            if (Objects.isNull(patientId) && needHandlerSelectPatient && Objects.nonNull(patientUrlId)) {
                patientId =  patientUrlId;
            }
            if (Objects.nonNull(patientId)) {
                parameter.setPatient_id(String.valueOf(patientId));
                listener.putVariable("selectPatientId", patientId);
            }
            if (isHealthyRecordPatientSelectBizCode) {
                parameter.setEntrance_source(0);
            } else {
                parameter.setEntrance_source(0);
                if (Objects.nonNull(patientId)) {
                    parameter.setEntrance_source(1);
                }
            }

        }

        if (isInDetailedIng) {
            String detailedQaStatus = detailedQaInfoCache.getDetailedAaStatus();
            parameter.setDetailed_qa_status(detailedQaStatus);
            listener.putVariable("isMaxRounds", isMaxRounds);
            if (isDetailedStop) {
                parameter.setDetailed_qa_status("stop");
            }
            parameter.setIntent(detailedQaInfoCache.getIntent());
            parameter.setSubcommand(detailedQaInfoCache.getSubcommand());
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
                message = getMessage(chatMessage, isMaxRounds);
            }
            chatModelParam.setMessages(Collections.singletonList(message));
        }
        chatModelParam.setRouter_code("chatbot.aidoctor.general");


        chatModelParam.setParameter(parameter);

        if (isMaxRounds){
            handlerOverMaxRoundsBusiness(listener,detailedQaInfoCache);
        }

        logger.info("RobotChatbotSseChatModelParamBuild_174Vega.run chatModelParam={}",
                JsonUtil.toJSONString(chatModelParam));
        return chatModelParam;
    }

    private void handlerOverMaxRoundsBusiness(StreamEventSourceListener listener, ChatBotDetailQaInfo detailedQaInfoCache) {
        logger.info("RobotChatbotSseChatModelParamBuild_174Vega.handlerOverMaxRoundsBusiness run");
        // 这个需要发起异步，调用山河 669 进行主诉的生成
        Map<String,Object> faasMap =new HashMap<>();
        faasMap.put("screenItemId",listener.getScreenItemInfo().getScreenItemId());
        faasMap.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
        faasMap.put("userPin",listener.getScreenItemInfo().getPin());
        faasMap.put("patientId",listener.getVariable("selectPatientId",String.class));
        faasMap.put("detailedId",String.valueOf(detailedQaInfoCache.getDetailedQaId()));
        faasMap.put("currentRounds",detailedQaInfoCache.getCurrentRounds());
        faasMap.put("streamChatId",listener.getStreamChatId());
        aiStreamChatTTLThreadPoolTaskExecutor.execute(()->{
            vegaService.executeScript("RobotChatbotGetDetailedChiefComplaint_174Vega",faasMap);
        });
    }


    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage, boolean isMaxRounds) {
        ChatModelParam.Message message = new ChatModelParam.Message();
        String type = chatMessage.getBody().getType();

        switch (type) {
            case "text":
                if (isMaxRounds) {
                    message.setContent(chatMessage.getBody().getContent() + "," + notWantToAnswer);
                } else {
                    message.setContent(chatMessage.getBody().getContent());
                }
                break;
            case "image":
                String imgUrl = chatMessage.getBody().getUrl();
                if (StringUtil.isNotBlank(imgUrl)) {
                    List<Map> msgList = new ArrayList<>();
                    if (isMaxRounds) {
                        Map txtMsg = new HashMap();
                        txtMsg.put("type", "text");
                        txtMsg.put("text", notWantToAnswer);
                        msgList.add(txtMsg);
                    }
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
                final String imgUrl1 = jsonObject.getString("imgUrl");
                String text = jsonObject.getString("text");
                if (isMaxRounds) {
                    text = text + "," + notWantToAnswer;
                }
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
        logger.info("RobotChatbotSseChatModelParamBuild_174Vega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }


    private List<String>   separationImg(String imgUrl){
        List<String> itemsList = Arrays.stream(imgUrl.split(","))
                .collect(Collectors.toList());
        return itemsList;
    }


}
