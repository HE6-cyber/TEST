package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName RobotChatbotRiskWordFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description 172前置风险词
 * @Date 14:49 2025/7/15
 **/
public class RobotChatbotRiskWordFlowNode_172Vega  extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private FassExecuteService fassExecuteService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotRiskWordFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            boolean isFinish = interceptRiskWord(listener);
            resultMap.put("isFinish", isFinish);
            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatbotRiskWordFlowNode_172Vega.run ex", ex);
            resultMap.put("success", false);
            return resultMap;
        }
    }


    private boolean interceptRiskWord(StreamEventSourceListener listener) {
        boolean result = false;
        if (!"text".equals(listener.getParam().getQuery().getType())) {
            return result;
        }
        String seriousIllnessWords = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robot_serious_illness_words", "[]");
        List<String> illnessWords = JsonUtil.parseArray(seriousIllnessWords, String.class);
        if (CollectionUtil.isNotEmpty(illnessWords)) {
            String queryContent = listener.getParam().getQuery().getContent();
            if (StringUtil.isNotEmpty(queryContent)) {
                if (illnessWords.stream().anyMatch(queryContent::contains)) {
                    result = true;
                    listener.onLLmTextEvent("了解您的需求，为您推荐优选营养师服务，您可以点击咨询。");

                    String streamChatId = UuidUtils.getUUID();
                    Map<String, Object> checkParam = Maps.newHashMap();
                    checkParam.put("screenItemInfo", listener.getScreenItemInfo());
                    Map<String, Object> cardParams = new HashMap<>();
                    cardParams.put("streamChatId", streamChatId);
                    checkParam.put("cardParams", cardParams);
                    cardParams.put("chief_complaint", queryContent);
                    checkParam.put("cardType", "172");
                    Map cardInfo = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
                    logger.info("RobotChatbotRiskWordFlowNode_172Vega.run cardInfo={}", JsonUtil.toJSONString(cardInfo));
                    if (MapUtils.isNotEmpty(cardInfo)) {
                        JSONObject resultAddChat = new JSONObject();
                        resultAddChat.put("data", cardInfo);
                        resultAddChat.put("position", "list");
                        resultAddChat.put("code", "RealRoleCard");
                        resultAddChat.put("nativeId", "00010169");
                        logger.info("RobotChatbotRiskWordFlowNode_172Vega.run resultAddChat={}", JsonUtil.toJSONString(resultAddChat));
                        listener.onAttachmentEvent(Collections.singletonList(resultAddChat));
                    }
                }
            }
        }
        return result;
    }
}
