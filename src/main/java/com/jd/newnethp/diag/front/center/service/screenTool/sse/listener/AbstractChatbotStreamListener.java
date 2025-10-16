package com.jd.newnethp.diag.front.center.service.screenTool.sse.listener;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.enums.ChatbotSseResponseEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotSseApiResponseData;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.convert.ChatbotSseResponseDataConvert;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @ClassName AbstractChatbotStreamListener
 * @Author gaoyanguo3
 * @Description
 * @Date 20:53 2025/4/14
 **/
@Slf4j
public  abstract  class AbstractChatbotStreamListener implements StreamEventSourceListener{

    protected final BlockingDeque<ChatbotSseApiResponseData> queue = new LinkedBlockingDeque<>();
    // 缓存卡片数据，key为code,这类的如果业务上不设置输出，则会丢弃
    // 插入顺序线程安全的Map
    protected final Map<String, ChatbotSseApiResponseData> attachmentCacheMap = Collections.synchronizedMap(new LinkedHashMap<>());
    protected final ScreenItemInfo screenItemInfo;
    protected final ChatbotStreamRequestParam param;
    protected final String traceId;
    protected final Map<String, Object> variablePoolMap = new ConcurrentHashMap<>();
    protected AtomicBoolean  isEnd = new AtomicBoolean(false);
    // 控制是否允许卡片响应
    protected final AtomicBoolean allowWaitAttachmentResponse = new AtomicBoolean(false);


    protected static final String TEXT_RESPONSE_TYPE = ChatbotSseResponseEnum.TEXT.getType();
    protected static final String CARD_RESPONSE_TYPE = ChatbotSseResponseEnum.ATTACHMENT.getType();
    protected static final String CALL_BACK_EVENT_TYPE = ChatbotSseResponseEnum.EVENT.getType();

    //最终会放到咚咚的customJsonData
    protected final Map<String, Object> CUSTOM_JSON_DATA_FIELDS = new ConcurrentHashMap<>();
    public enum CustomJsonDataFieldsName{
        download,
        hideMessageTool,
        share,
        streamQuery
    }

    public AbstractChatbotStreamListener(ScreenItemInfo screenItemInfo,
                                         ChatbotStreamRequestParam param,
                                         String traceId) {
        this.screenItemInfo = screenItemInfo;
        this.param = param;
        this.traceId = traceId;
    }

    @Override
    public ChatbotSseApiResponseData getData(long timeout, TimeUnit unit) throws InterruptedException {
        return queue.poll(timeout, unit);
    }

    @Override
    public ChatbotStreamRequestParam getParam() {
        return param;
    }

    @Override
    public ScreenItemInfo getScreenItemInfo() {
        return screenItemInfo;
    }

    @Override
    public String getStreamChatId() {
        return param.getStreamChatId();
    }

    @Override
    public String getTraceId() {
        return traceId;
    }

    @Override
    public Map<String, Object> getAllVariable() {
        return variablePoolMap;
    }

    @Override
    public <T> T getVariable(String key, Class<T> clazz) {
        Object value = variablePoolMap.get(key);
        if (Objects.nonNull(value) && clazz.isInstance(value)) {
            return clazz.cast(value);
        }
        return null;
    }

    @Override
    public void putVariable(String key, Object value) {
        variablePoolMap.put(key, value);
    }

    @Override
    public void putJsonObjectVariable(JSONObject jsonObject) {
        if (jsonObject == null) {
            return;
        }
        for (String key : jsonObject.keySet()) {
            Object value = jsonObject.get(key);
            variablePoolMap.put(key, value);
        }
    }
    //获取消息体重customJsonData字段中的key值
    @Override
    public <T> T getCustomJsonDataVariable(String key, Class<T> clazz) {
        ChatbotStreamQueryParam query = param.getQuery();
        if (Objects.isNull(query)) {
            return null;
        }
        try {
            String customJsonData = query.getCustomJsonData();
            if (StringUtil.isBlank(customJsonData)) {
                return null;
            }
            Map map = JsonUtil.parseObject(customJsonData, Map.class);
            Object value = map.get(key);
            if (Objects.nonNull(value) && clazz.isInstance(value)) {
                return clazz.cast(value);
            }
            return null;
        } catch (Throwable ex) {
            log.error("AbstractChatbotStreamListener.getCustomJsonDataVariable===>获取参数异常 ex", ex);
            return null;
        }
    }

    protected ChatbotSseApiResponseData getChatbotSseApiResponseData(String text, Object attachment,
                                                                     String responseType, boolean isEnd, boolean isError) {
        if (!isError) {
            return ChatbotSseResponseDataConvert.getSuccessChatbotSseApiResponseData(
                    text, attachment, responseType, isEnd, param.getStreamChatId(), traceId,
                    screenItemInfo.getScreenRecordId(), screenItemInfo.getSid());
        } else {
            return ChatbotSseResponseDataConvert.getErrorSseApiResponseData(
                    text, param.getStreamChatId(), traceId,
                    screenItemInfo.getScreenRecordId(), screenItemInfo.getSid(), text, isEnd);
        }
    }


    protected ChatbotSseApiResponseData  getChatbotSseApiCustomBizResponseData(String responseType,boolean isEnd,Map<String,Object> customBizData){
        ChatbotSseApiResponseData responseData = ChatbotSseResponseDataConvert.
                getSuccessChatbotSseApiResponseData("",null,responseType,isEnd,param.getStreamChatId(),traceId,
                        screenItemInfo.getScreenRecordId(),screenItemInfo.getSid());
        responseData.setCustomBiz(customBizData);
        responseData.setTokenAfterResponse(true);
        return responseData;
    }

    @Override
    public boolean haveEnd() {
        return isEnd.get();
    }

    @Override
    public void enableMultiBuffer(int totalCount) {

    }

    @Override
    public void markFinished(int index) {

    }

    @Override
    public void onIndexLLmTextEvent(int index, String text) {

    }

    @Override
    public void onWaitResponseAttachmentEvent(String code, Object attachment) {

    }

    @Override
    public void enableWaitAttachmentResponse() {

    }

    @Override
    public void clearWaitAttachmentCache() {

    }

    @Override
    public JSONObject getCustomBizData(){
        ChatbotStreamQueryParam query = param.getQuery();
        if (Objects.isNull(query)) {
            return null;
        }
        try {
            String customJsonData = query.getCustomJsonData();
            if (StringUtil.isBlank(customJsonData)) {
                return null;
            }
            JSONObject customJsonDataObj = JsonUtil.parseObject(customJsonData);
            //获取业务标识
            if (customJsonDataObj.containsKey("customBiz")) {
                String msgBizData = customJsonDataObj.getString("customBiz");
                if (StringUtil.isNotEmpty(msgBizData)) {
                    return JsonUtil.parseObject(msgBizData);
                }
            }
            return null;
        } catch (Throwable ex) {
            log.error("AbstractChatbotStreamListener.getCustomBizData===>获取参数异常 ex", ex);
            return null;
        }
    }

    /**
     * 传入咚咚消息标记
     * @param key
     * @param value
     */
    @Override
    public void putToCustomJsonDataFields(CustomJsonDataFieldsName key, Object value) {
        CUSTOM_JSON_DATA_FIELDS.put(key.name(), value);
    }

    /**
     * 获取咚咚消息标记
     * @param key
     * @param clazz
     * @return
     * @param <T>
     */
    @Override
    public <T> T getCustomJsonDataFields(CustomJsonDataFieldsName key, Class<T> clazz) {
        Object value = CUSTOM_JSON_DATA_FIELDS.get(key);
        if (Objects.nonNull(value) && clazz.isInstance(value)) {
            return clazz.cast(value);
        }
        return null;
    }

    /**
     * 获取咚咚消息标记
     */
    @Override
    public Map<String, Object> getCustomJsonDataFields() {
        return CUSTOM_JSON_DATA_FIELDS;
    }
}
