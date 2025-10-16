package com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.enums.ChatbotSseResponseEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotSseApiResponseData;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ai助手流式实现
 */
@Slf4j
public class ChatbotStreamEventSourceListener extends AbstractChatbotStreamListener {

    // 主要成员变量
    private volatile int currentOutputIndex = 0;
    private final Map<Integer, Boolean> finishedMap = new ConcurrentHashMap<>();
    private final Map<Integer, List<ChatbotSseApiResponseData>> bufferMap = new ConcurrentHashMap<>();
    private volatile int totalCount = 1;



    public ChatbotStreamEventSourceListener(ScreenItemInfo screenItemInfo,
                                            ChatbotStreamRequestParam param,
                                            String traceId){
        super(screenItemInfo, param, traceId);
    }

    // 启用多路有序buffer，业务层在发起多路流前调用
    @Override
    public synchronized void enableMultiBuffer(int totalCount) {
        this.totalCount = totalCount;
        this.currentOutputIndex = 0;
        bufferMap.clear();
        finishedMap.clear();
    }

    // 某个流结束时调用
    @Override
    public synchronized void markFinished(int index) {
        finishedMap.put(index, true);
        // 推进currentOutputIndex，依次处理后续流
        while (currentOutputIndex < totalCount && Boolean.TRUE.equals(finishedMap.get(currentOutputIndex))) {
            currentOutputIndex++;
            // flush下一个index的缓存（如果有）
            List<ChatbotSseApiResponseData> list = bufferMap.get(currentOutputIndex);
            if (list != null) {
                for (ChatbotSseApiResponseData d : list) {
                    queue.add(d);
                }
                bufferMap.remove(currentOutputIndex);
            }
        }
    }





    public synchronized void onIndexEvent(int index, ChatbotSseApiResponseData data) {
        if (index == currentOutputIndex) {
            queue.add(data);
        } else {
            bufferMap.computeIfAbsent(index, k -> new ArrayList<>()).add(data);
        }
    }

    // 每个流式事件都带上index
    @Override
    public void onIndexLLmTextEvent(int index, String text) {
        log.info("ChatbotStreamEventSourceListener.onIndexLLmTextEvent traceId={}, text:{}", traceId,text);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData(text,null,TEXT_RESPONSE_TYPE,false,false);
        onIndexEvent(index,endData);
    }



    @Override
    public boolean onLLmTextEvent(String text) {
        log.info("ChatbotStreamEventSourceListener.onLLmTextEvent traceId={}, text:{}", traceId,text);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData(text,null,TEXT_RESPONSE_TYPE,false,false);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onLLmEvaluateTextEvent(String text, boolean evaluate) {
        log.info("ChatbotStreamEventSourceListener.onLLmEvaluateTextEvent traceId={}, text:{}，evaluate={}", traceId,text,evaluate);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData(text,null,TEXT_RESPONSE_TYPE,false,false);
        endData.setEvaluate(evaluate);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onLLmTextEvent(String text, boolean isError) {
        log.info("ChatbotStreamEventSourceListener.onLLmTextEvent traceId={}, text:{}，isError={}", traceId,text,isError);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData(text,null,TEXT_RESPONSE_TYPE,false,isError);
        queue.add(endData);
        return true;
    }

    /**
     *
     * @param attachment  这个attachment是一个list的形式
     * @return
     */
    @Override
    public boolean onAttachmentEvent(Object attachment) {
        log.info("ChatbotStreamEventSourceListener.onAttachmentEvent traceId={}, attachment:{}", traceId,ChatbotJsonUtils.toJSONString(attachment));
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData("",attachment,CARD_RESPONSE_TYPE,false,false);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onEndEvent() {
        log.info("ChatbotStreamEventSourceListener.onAttachmentEvent onEndEvent traceId={}",traceId);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData("",null,TEXT_RESPONSE_TYPE,true,false);
        queue.add(endData);
        isEnd.set(true);
        return true;
    }

    @Override
    public boolean onIntentAttachment(Object attachment) {
        log.info("ChatbotStreamEventSourceListener.onIntentAttachment traceId={}",traceId);
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData("",attachment, ChatbotSseResponseEnum.INTENT_ATTACHMENT.getType(), false,false);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onCustomBizDataEvent(Map<String,Object> customBizData) {
        log.info("ChatbotStreamEventSourceListener.onCustomBizDataEvent onEndEvent traceId={},customBizData={}",traceId, JsonUtil.toJSONString(customBizData));
        if (CollectionUtils.isEmpty(customBizData)){
            return true;
        }
        ChatbotSseApiResponseData endData = getChatbotSseApiCustomBizResponseData(TEXT_RESPONSE_TYPE,false,customBizData);
        queue.add(endData);
        return true;
    }


    @Override
    public boolean onTokenAfterAttachmentEvent(Object attachment) {
        log.info("ChatbotStreamEventSourceListener.onTokenAfterAttachmentEvent onEndEvent traceId={},attachment={}", traceId, JsonUtil.toJSONString(attachment));
        if (Objects.isNull(attachment)){
            return false;
        }
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData("",attachment,CARD_RESPONSE_TYPE,false,false);
        endData.setTokenAfterResponse(true);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onCallBackEvent(Map<String, Object> callBackEventData) {
        log.info("ChatbotStreamEventSourceListener.onCustomBizDataEvent onCallBackEvent traceId={},callBackEventData={}",traceId, JsonUtil.toJSONString(callBackEventData));
        if (CollectionUtils.isEmpty(callBackEventData)){
            return true;
        }
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData("",null,CALL_BACK_EVENT_TYPE,false,false);
        endData.setEventData(callBackEventData);
        queue.add(endData);
        return true;
    }

    @Override
    public boolean onTokenBeforeAttachmentEvent(Object attachment) {
        log.info("ChatbotStreamEventSourceListener.onTokenBeforeAttachmentEvent onEndEvent traceId={},attachment={}", traceId, JsonUtil.toJSONString(attachment));
        if (Objects.isNull(attachment)){
            return false;
        }
        ChatbotSseApiResponseData endData = getChatbotSseApiResponseData("",attachment,CARD_RESPONSE_TYPE,false,false);
        endData.setTokenBeforeResponse(true);
        queue.add(endData);
        return true;
    }

    @Override
    public void onWaitResponseAttachmentEvent(String code, Object attachment) {
        log.info("ChatbotStreamEventSourceListener.onWaitResponseAttachmentEvent onEndEvent code={},attachment={}", code, JsonUtil.toJSONString(attachment));
        if (StringUtil.isBlank(code) ||Objects.isNull(attachment)){
            return;
        }
        ChatbotSseApiResponseData data = getChatbotSseApiResponseData("",attachment,CARD_RESPONSE_TYPE,false,false);super.onWaitResponseAttachmentEvent(code, attachment);
        attachmentCacheMap.put(code, data);
    }

    @Override
    public void enableWaitAttachmentResponse() {
        allowWaitAttachmentResponse.set(true);
        log.info("ChatbotStreamEventSourceListener.onWaitResponseAttachmentEvent enableWaitAttachmentResponse attachmentCacheMap={}",JsonUtil.toJSONString(attachmentCacheMap));
        synchronized (attachmentCacheMap) {
            for (Iterator<Map.Entry<String, ChatbotSseApiResponseData>> it = attachmentCacheMap.entrySet().iterator(); it.hasNext(); ) {
                Map.Entry<String, ChatbotSseApiResponseData> entry = it.next();
                queue.add(entry.getValue());
                it.remove();
            }
        }
    }

    @Override
    public void clearWaitAttachmentCache() {
        log.info("ChatbotStreamEventSourceListener.clearWaitAttachmentCache enableWaitAttachmentResponse attachmentCacheMap={}",JsonUtil.toJSONString(attachmentCacheMap));
        attachmentCacheMap.clear();
    }
}
