package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName RobotChatbotPreProcessFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description 172流程开始节点
 * @Date 15:23 2025/6/16
 **/
public class RobotChatbotPreProcessFlowNode_172Vega extends SingletonScript {




    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotPreProcessFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object>  result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        try {
            JSONObject attachmentPreWords = new JSONObject();
            attachmentPreWords.put("code", "loading");
            attachmentPreWords.put("position", "process");
            Map<String,Object> wordsMap = new HashMap<>();
            wordsMap.put("text","正在分析您的问题");
            wordsMap.put("processText","思考");
            attachmentPreWords.put("data",wordsMap);
            listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));

        }catch (Throwable ex){
            logger.error("RobotChatbotPreProcessFlowNode_172Vega.run ex",ex);
            result.put("success",false);
        }
        return result;
    }
}
