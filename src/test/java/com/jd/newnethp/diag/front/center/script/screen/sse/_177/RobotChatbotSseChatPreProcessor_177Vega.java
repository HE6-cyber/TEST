package com.jd.newnethp.diag.front.center.script.screen.sse._177;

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
 *
 */
public class RobotChatbotSseChatPreProcessor_177Vega extends SingletonScript {

    @Autowired
    private VegaService vegaService;


    @Override
    public Object run(Binding binding) {
        Map<String,Object>  resultMap = new HashMap<>();
        resultMap.put("isFinish",false);
        try {
            logger.info("RobotChatbotSseChatPreProcessor_177Vega.run binding={}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                logger.error("RobotChatbotSseChatPreProcessor_177Vega.run listener为空");
                return resultMap;
            }
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) chatbotSseListener;


//            JSONObject customerJsonData= JsonUtil.parseObject(listener.getParam().getQuery().getCustomJsonData());
//            JSONObject bizResult = customerJsonData.getJSONObject("bizResult");
//            JSONObject customBiz = customerJsonData.getJSONObject("customBiz");
//            Long patientId = null;
//            if(bizResult!=null && bizResult.containsKey("patientId")){
//                patientId = bizResult.getLong("patientId");
//            }else if(customBiz!= null && customBiz.containsKey("patientId")){
//                patientId = customBiz.getLong("patientId");
//            }
//            if(patientId != null ){
                JSONObject attachmentPreWords = new JSONObject();
                attachmentPreWords.put("code", "loading");
                attachmentPreWords.put("position", "process");
                Map<String,Object> wordsMap = new HashMap<>();
                wordsMap.put("text","正在分析您的问题");
                wordsMap.put("processText","思考");
                attachmentPreWords.put("data",wordsMap);
                listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));
                return resultMap;
//            }
//            JSONObject resultAddChat = buildPatientSelectCard(listener);
//            listener.onAttachmentEvent(Collections.singletonList(resultAddChat));
//            resultMap.put("isFinish",true);
//            return resultMap;
        }catch (Throwable ex){
            logger.error("RobotChatbotSseChatPreProcessor_177Vega.run ex",ex);
            return resultMap;
        }

    }

    private JSONObject buildPatientSelectCard(ChatbotStreamEventSourceListener listener) {
        JSONObject resultAddChat = new JSONObject();
        listener.onLLmTextEvent("\n请问您要为哪位患者咨询，正确的患者信息能帮助医生为您提供更有效的建议：");
        resultAddChat.put("code", "symptomConsult_patientSelect");
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "healthyRecordSelect");
        bizData.put("node", "patientSelect");
        String userQuery = listener.getParam().getQuery().getContent();
        bizData.put("lastQuery",userQuery);

        resultAddChat.put("customBiz", bizData);
        resultAddChat.put("position", "list");
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }
}
