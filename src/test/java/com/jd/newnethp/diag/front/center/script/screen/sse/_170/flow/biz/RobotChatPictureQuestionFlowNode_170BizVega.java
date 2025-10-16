package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.biz;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 拍照提问
 */

public class RobotChatPictureQuestionFlowNode_170BizVega extends SingletonScript {


    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;


    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;

    // 全局静态Map，类加载时初始化
    private static final Map<String, String> BizMAP = new HashMap<>();

    static {
        // 检验检查
        BizMAP.put("reportExplain", "picture_examination");
        // 处方
        BizMAP.put("recordsExplain", "picture_prescription");
        // 舌苔
        BizMAP.put("tongueDiagnosis", "picture_tongue");
        // 药盒
        BizMAP.put("medicineExplain", "picture_drug");
        // 脱发
        BizMAP.put("testHairLoss", "picture_hair");
        // 皮肤分析
        BizMAP.put("photographSkin", "picture_skin");
        // 通用o
        BizMAP.put("takePhoto", "picture_general");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatPictureQuestionFlowNode_170BizVega -> run | binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);

        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {

            // 对话上文
            List<ChatMessageDTO> chatMessageDTOS = getAiChatSessionMessage(processContext, listener);
            if (CollectionUtil.isNotEmpty(chatMessageDTOS)) {
                processContext.putShanHeLLmVariable("history", chatMessageDTOS);
            }
            invokePictureQuestionModel(listener, processContext, result);

        } catch (Throwable e) {
            logger.error("RobotChatPictureQuestionFlowNode_170BizVega.run  ex", e);
            result.put("success", false);
        }

        return result;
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
        logger.info("RobotChatPictureQuestionFlowNode_170BizVega -> run | customJsonData={}", JSONObject.toJSONString(customJsonData));
        if (customJsonData.containsKey("pictureAiType")) {
            bizType = customJsonData.getString("pictureAiType");
        }
        bizCode = BizMAP.get(bizType);

        chatModelParam.setRouterCode("C_pharmaist_gen_general");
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
        }else {
            resultMap.put("isFinish",true);
        }
    }

}
