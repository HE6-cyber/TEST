package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotChatbotPreProcessFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 172流程开始节点
 * @Date 15:23 2025/6/16
 **/
public class RobotChatbotPreProcessFlowNode_170Vega extends SingletonScript {




    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotPreProcessFlowNode_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object>  result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            JSONObject attachmentPreWords = new JSONObject();
            attachmentPreWords.put("code", "loading");
            attachmentPreWords.put("position", "process");
            Map<String,Object> wordsMap = new HashMap<>();
            wordsMap.put("text","正在分析您的问题");
            wordsMap.put("processText","思考");
            attachmentPreWords.put("data",wordsMap);
            listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));

            JSONObject bizDataObj = listener.getVariable("customBiz",JSONObject.class);

            // 处理切换档案的，patientId可以作为模型的占位符号
            Long patientId = null;

            processContext.putShanHeLLmVariable("inputmode","2");
            if (Objects.nonNull(bizDataObj)){
                boolean isHealthyRecordPatientSelectBizCode = bizDataObj.containsKey("patientId");
                if (isHealthyRecordPatientSelectBizCode) {
                    if (bizDataObj.containsKey("patientId")) {
                        patientId = bizDataObj.getLong("patientId");
                    }
                }
                String  intent = bizDataObj.getString("intent_key");
                String  subcommand = bizDataObj.getString("subcommand_key");
                if (StringUtil.isNotBlank(intent)){
                    listener.putVariable("chatBotIntent",intent);
                }
                if (StringUtil.isNotBlank(subcommand)){
                    listener.putVariable("chatBotSubcommand",subcommand);
                }
                String infoCollectId = bizDataObj.getString("infoCollectId");
                if (StringUtil.isNotBlank(infoCollectId)){
                    listener.putVariable("infoCollectId",infoCollectId);
                }
                if (bizDataObj.containsKey("isClickCard")){
                    processContext.putShanHeLLmVariable("inputmode",bizDataObj.getString("isClickCard"));
                }
            }
            if (Objects.nonNull(patientId)) {
                listener.putVariable("selectPatientId", patientId);
            }

        }catch (Throwable ex){
            logger.error("RobotChatbotPreProcessFlowNode_170Vega.run ex",ex);
            result.put("success",false);
        }
        return result;
    }
}
