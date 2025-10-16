package com.jd.newnethp.diag.front.center.script.screen.sse._181;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenChatManageService;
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
 *
 */
public class RobotChatbotSseChatPreProcessor_181Vega extends SingletonScript {

    @Autowired
    private VegaService vegaService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ScreenChatManageService screenChatManageService;
    @Autowired
    private FassExecuteService fassExecuteService;

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        try {
            logger.info("RobotChatbotSseChatPreProcessor_181Vega.run binding={}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                logger.error("RobotChatbotSseChatPreProcessor_181Vega.run listener为空");
                return resultMap;
            }
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) chatbotSseListener;

            JSONObject attachmentPreWords = new JSONObject();
            attachmentPreWords.put("code", "loading");
            attachmentPreWords.put("position", "process");
            Map<String, Object> wordsMap = new HashMap<>();
            wordsMap.put("text", "正在分析您的问题");
            wordsMap.put("processText", "思考");
            attachmentPreWords.put("data", wordsMap);
            listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));

            resultMap.put("isFinish", false);
            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseChatPreProcessor_181Vega.run ex", ex);
            return resultMap;
        }

    }
}
