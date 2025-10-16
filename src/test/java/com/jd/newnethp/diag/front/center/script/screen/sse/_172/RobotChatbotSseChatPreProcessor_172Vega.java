package com.jd.newnethp.diag.front.center.script.screen.sse._172;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenChatManageService;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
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
 * sse主脚本中的前置处理
 *
 */
public class RobotChatbotSseChatPreProcessor_172Vega extends SingletonScript {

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
            logger.info("RobotChatbotSseChatPreProcessor_172Vega.run binding={}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                logger.error("RobotChatbotSseChatPreProcessor_172Vega.run listener为空");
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
            boolean isFinish = interceptRiskWord(listener);
            resultMap.put("isFinish", isFinish);
            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseChatPreProcessor_172Vega.run ex", ex);
            return resultMap;
        }

    }

    private boolean interceptRiskWord(ChatbotStreamEventSourceListener listener) {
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
                    logger.info("RobotChatbotSseChatPreProcessor_172Vega.run cardInfo={}", JsonUtil.toJSONString(cardInfo));
                    if (MapUtils.isNotEmpty(cardInfo)) {
                        JSONObject resultAddChat = new JSONObject();
                        resultAddChat.put("data", cardInfo);
                        resultAddChat.put("position", "list");
                        resultAddChat.put("code", "RealRoleCard");
                        resultAddChat.put("nativeId", "00010169");
                        logger.info("RobotChatbotSseChatPreProcessor_172Vega.run resultAddChat={}", JsonUtil.toJSONString(resultAddChat));
                        listener.onAttachmentEvent(Collections.singletonList(resultAddChat));
                    }
                }
            }
        }
        return result;
    }
}
