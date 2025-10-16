package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.biz;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatPatientInfoForSelectComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryDocument;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryQueryParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 拍照提问
 */

public class RobotChatPictureQuestionFlowNode_172BizVega extends SingletonScript {

    @Autowired
    private AiChatPatientInfoForSelectComponent aiChatPatientInfoForSelectComponent;

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;

    // 全局静态Map，类加载时初始化
    private static final Map<String, String> BizMAP = new HashMap<>();

    static {
        BizMAP.put("physicalRecordExplain", "nutrition_picture_Physical");
        BizMAP.put("analysisReportExplain", "nutrition_picture_Assay");
        BizMAP.put("imageReportExplain", "nutrition_picture_Imaging");
        BizMAP.put("foodAnalysis", "nutrition_picture_Food");
        BizMAP.put("testHairLoss", "nutrition_picture_Hair");
        BizMAP.put("photographSkin", "nutrition_picture_Skin");
        BizMAP.put("takePhoto", "nutrition_picture");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatPictureQuestionFlowNode_172BizVega -> run | binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);

        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        logger.info("RobotChatPictureQuestionFlowNode_172BizVega -> run | listener={}", JsonUtil.toJSONString(listener));
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        logger.info("RobotChatPictureQuestionFlowNode_172BizVega -> run | processContext={}", JsonUtil.toJSONString(processContext));

        try {

            // 对话上文
            List<ChatMessageDTO> chatMessageDTOS = getAiChatSessionMessage(processContext, listener);
            logger.info("RobotChatPictureQuestionFlowNode_172BizVega -> run | chatMessageDTOS={}", JSONObject.toJSONString(chatMessageDTOS));
            if (CollectionUtil.isNotEmpty(chatMessageDTOS)) {
                processContext.putShanHeLLmVariable("history", chatMessageDTOS);
            }

            /*
              说明书已装填---取自 processContext.getShanHeLLmVariable("nutrition_instructions")
             */

            invokePictureQuestionModel(listener, processContext, result);

        } catch (Throwable e) {
            logger.error("RobotChatbotGeneralStreamTextGenerationFlowNode_172Vega.run  ex", e);
            result.put("success", false);
        }

        return result;
    }

    private boolean handlerHistoryMemory(String userPin, StreamEventSourceListener listener, Long pid, ChatbotFlowProcessContext processContext) {
        boolean haveHistory = false;
        // 查询历史-回顾历史用
        try {
            HistoryMsgSummaryQueryParam historyMsgSummaryQueryParam =new HistoryMsgSummaryQueryParam();
            historyMsgSummaryQueryParam.setUserPin(userPin);
            historyMsgSummaryQueryParam.setScreenItemId(listener.getScreenItemInfo().getScreenItemId());
            historyMsgSummaryQueryParam.setPid(pid);
            historyMsgSummaryQueryParam.setPageNo(1);
            historyMsgSummaryQueryParam.setPageSize(10);
            Pagination<HistoryMsgSummaryDocument> historyMsgSummaryDocumentPagination = screenToolExportRpc.queryChatHistoryMsgSumByES(historyMsgSummaryQueryParam);
            if (Objects.nonNull(historyMsgSummaryDocumentPagination) && !CollectionUtils.isEmpty(historyMsgSummaryDocumentPagination.getData())) {
                List<HistoryMsgSummaryDocument> data = historyMsgSummaryDocumentPagination.getData();
                List<Map<String, Object>> historyDataList = new ArrayList<>();
                for (HistoryMsgSummaryDocument datum : data) {
                    Map<String, Object> map =new HashMap<>();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日");
                    String startTime = sdf.format(datum.getStartTime());
                    map.put("咨询时间", startTime);
                    map.put("咨询内容", datum.getSummaryContent());
                    historyDataList.add(map);
                }
                if (CollectionUtil.isNotEmpty(historyDataList)) {
                    haveHistory = true;
                    processContext.putShanHeLLmVariable("memory", historyDataList);
                }
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega 查询历史失败 ex",ex);
        }
        return haveHistory;
    }

    /**
     * 提取上下文
     * @param processContext
     * @param listener
     * @return
     */
    private List<ChatMessageDTO> getAiChatSessionMessage(ChatbotFlowProcessContext processContext, StreamEventSourceListener listener) {
        // 提取会话上下文
        Map<String,Object>  environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if (Objects.isNull(environmentInfo)){
            environmentInfo =new HashMap<>();
        }
        GetChatMessageParamDTO paramDTO = new GetChatMessageParamDTO();
        paramDTO.setMemoryId((String) environmentInfo.getOrDefault("sessionMemoryId",null));
        paramDTO.setMessageNums((Integer) environmentInfo.getOrDefault("sessionMemoryRounds",20));
        paramDTO.setWithExtraMessage((boolean) environmentInfo.getOrDefault("withExtraMessage",false));
        String businessScene = (String) environmentInfo.getOrDefault("businessScene",RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
        paramDTO.setBusinessScene(businessScene);
        paramDTO.setPin(listener.getScreenItemInfo().getPin());

        // 提取会话上下文
        return aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(paramDTO);
    }

    private void invokePictureQuestionModel(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext, Map<String, Object> resultMap) {
        Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        // 调用山河模型---流式输出回复文案
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);

        // 获取BizCode
        String bizCode;
        String bizType = null;
        ChatbotStreamQueryParam query = listener.getParam().getQuery();
        String customJsonDataStr = query.getCustomJsonData();
        JSONObject customJsonData = JsonUtil.parseObject(customJsonDataStr);
        logger.info("RobotChatPictureQuestionFlowNode_172BizVega -> run | customJsonData={}", JSONObject.toJSONString(customJsonData));
        if (customJsonData.containsKey("pictureAiType")) {
            bizType = customJsonData.getString("pictureAiType");
        }
        bizCode = BizMAP.get(bizType);

        chatModelParam.setRouterCode("chatbot.nutritionist.picture");
        chatModelParam.setBizCode(bizCode);
        chatModelParam.setUserInputs(shanHeVariable);
        String paramQuery = chatModelParam.getQuery();
        if (Objects.isNull(paramQuery)){
            chatModelParam.setQuery("");
        }
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
        Boolean success = (Boolean) llmResult.getOrDefault("success", false);
        resultMap.put("success", success);
        if (success) {
            String textResponse = (String) llmResult.get("textResponse");
            processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, textResponse);
        } else {
            resultMap.put("isFinish",true);
        }
    }

}
