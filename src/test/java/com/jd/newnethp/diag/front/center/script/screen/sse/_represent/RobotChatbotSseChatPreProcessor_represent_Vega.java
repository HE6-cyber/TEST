package com.jd.newnethp.diag.front.center.script.screen.sse._represent;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * sse主脚本中的前置处理
 */
public class RobotChatbotSseChatPreProcessor_represent_Vega extends SingletonScript {

    @Autowired
    private VegaService vegaService;


    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        try {
            logger.info("RobotChatbotSseChatPreProcessor_represent_Vega.run binding={}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                logger.error("RobotChatbotSseChatPreProcessor_represent_Vega.run listener为空");
                return resultMap;
            }
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) chatbotSseListener;

            JSONObject attachmentPreWords = new JSONObject();
            attachmentPreWords.put("code", "loading");
            attachmentPreWords.put("position", "process");
            Map<String, Object> wordsMap = new HashMap<>();
            wordsMap.put("text", "正在加速思考中，请稍等哦");
            wordsMap.put("processText", "思考");
            attachmentPreWords.put("data", wordsMap);
            listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));


            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseChatPreProcessor_represent_Vega.run ex", ex);
            return resultMap;
        }

    }
}
