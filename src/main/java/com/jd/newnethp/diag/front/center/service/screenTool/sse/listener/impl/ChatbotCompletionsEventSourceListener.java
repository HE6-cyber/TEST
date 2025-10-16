package com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.enums.ChatbotSseResponseEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotSseApiResponseData;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.Map;

/**
 * @ClassName ChatbotCompletionsEventSourceListener
 * @Author gaoyanguo3
 * @Description 非流listener实现
 * @Date 15:24 2025/4/14
 **/
@Slf4j
public class ChatbotCompletionsEventSourceListener extends AbstractChatbotStreamListener {


    public ChatbotCompletionsEventSourceListener(ScreenItemInfo screenItemInfo, ChatbotStreamRequestParam param, String traceId) {
        super(screenItemInfo, param, traceId);
    }


    @Override
    public boolean onLLmTextEvent(String text) {
        log.info("ChatbotCompletionsEventSourceListener.onLLmTextEvent traceId={}, text:{}", traceId, text);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData(text, null, TEXT_RESPONSE_TYPE, false, false);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onLLmEvaluateTextEvent(String text, boolean evaluate) {
        return false;
    }

    @Override
    public boolean onLLmTextEvent(String text, boolean isError) {
        log.info("ChatbotCompletionsEventSourceListener.onLLmTextEvent traceId={}, text:{}，isError={}", traceId, text, isError);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData(text, null, TEXT_RESPONSE_TYPE, false, isError);
        queue.add(endData);
        return true;
    }

    /**
     * @param attachment 这个attachment是一个list的形式
     * @return
     */
    @Override
    public boolean onAttachmentEvent(Object attachment) {
        log.info("ChatbotCompletionsEventSourceListener.onAttachmentEvent traceId={}, attachment:{}", traceId, ChatbotJsonUtils.toJSONString(attachment));
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData("", attachment, CARD_RESPONSE_TYPE, false, false);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onEndEvent() {
        log.info("ChatbotCompletionsEventSourceListener.onAttachmentEvent onEndEvent traceId={}", traceId);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData("", null, TEXT_RESPONSE_TYPE, true, false);
        queue.add(endData);
        isEnd.set(true);
        return true;
    }

    @Override
    public boolean onIntentAttachment(Object attachment) {
        log.info("ChatbotCompletionsEventSourceListener.onIntentAttachment traceId={}", traceId);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData("", attachment, ChatbotSseResponseEnum.INTENT_ATTACHMENT.getType(), false, false);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onCustomBizDataEvent(Map<String,Object> customBizData) {
        log.info("ChatbotCompletionsEventSourceListener.onCustomBizDataEvent onEndEvent traceId={},customBizData={}", traceId, JsonUtil.toJSONString(customBizData));
        if (CollectionUtils.isEmpty(customBizData)) {
            return true;
        }
        ChatbotSseApiResponseData endData = getChatbotSseApiCustomBizResponseData(TEXT_RESPONSE_TYPE, false, customBizData);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onTokenAfterAttachmentEvent(Object attachment) {
        log.info("ChatbotCompletionsEventSourceListener.onTokenAfterAttachmentEvent onEndEvent traceId={},attachment={}", traceId, JsonUtil.toJSONString(attachment));
        return false;
    }

    @Override
    public boolean onCallBackEvent(Map<String, Object> callBackEventData) {
        return false;
    }

    @Override
    public boolean onTokenBeforeAttachmentEvent(Object attachment) {
        return false;
    }
}
