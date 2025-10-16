package com.jd.newnethp.diag.front.center.service.screenTool.sse.listener;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import org.apache.poi.ss.formula.functions.T;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 流式事件监听器
 */
public interface StreamEventSourceListener {

    /**
     * 大模型文本消息
     * @param text
     * @return
     */
    boolean  onLLmTextEvent(String text);

    /**
     * 多个流模型并行的时候输出规则
     * @param index
     * @param text
     */
    void onIndexLLmTextEvent(int index, String text);

    /**
     * 大模型文本消息,
     * @param text
     * @param evaluate true: 代表支持评价 false： 不支持
     * @return
     */
    boolean  onLLmEvaluateTextEvent(String text,boolean evaluate);

    /**
     * 大模型文本消息
     * @param text
     * @param isError
     * @return
     */
    boolean  onLLmTextEvent(String text,boolean isError);

    /**
     * 卡片消息
     * @param attachment
     * @return
     */
    boolean  onAttachmentEvent(Object attachment);

    /**
     * sse结束
     * @return
     */
    boolean  onEndEvent();

    /**
     * 意图
     * @param attachment
     * @return
     */
    boolean  onIntentAttachment(Object attachment);

    /**
     * 获取数据
     * @param timeout
     * @param unit
     * @return
     * @throws InterruptedException
     */
    Object   getData(long timeout, TimeUnit unit) throws InterruptedException;


    // 变量操作方法
    Map<String, Object> getAllVariable();

    /**
     * 从变量池中获取指定的key
     * @param key
     * @param clazz
     * @return
     * @param <T>
     */
    <T> T getVariable(String key, Class<T> clazz);

    /**
     * 设置变量
     * @param key
     * @param value
     */
    void putVariable(String key, Object value);

    /**
     * 将json 对象拉平放入
     * @param jsonObject
     */
    void putJsonObjectVariable(JSONObject jsonObject);

    /**
     * 获取自定义数据
     * @param key
     * @param clazz
     * @return
     * @param <T>
     */
    <T> T getCustomJsonDataVariable(String key, Class<T> clazz);

    // 获取参数方法
    ChatbotStreamRequestParam getParam();

    /**
     * 获取流程Id
     * @return
     */
    ScreenItemInfo getScreenItemInfo();

    /**
     * 获取streamChatId
     * @return
     */
    String getStreamChatId();

    String getTraceId();


    /**
     * sse中和前端约定的其他扩展数据
     * @param customBizData
     * @return
     */
    boolean onCustomBizDataEvent(Map<String,Object> customBizData);


    /**
     * 卡片消息-在文本后输出
     * @param attachment
     * @return
     */
    boolean  onTokenAfterAttachmentEvent(Object attachment);

    /**
     * 前端事件消息 sse实时数据，不写入咚咚
     * @param callBackEventData
     * @return
     */
    boolean  onCallBackEvent(Map<String,Object> callBackEventData);


    /**
     * 卡片消息-在前端文本要输出之前输出
     * @param attachment
     * @return
     */
    boolean  onTokenBeforeAttachmentEvent(Object attachment);

    boolean  haveEnd();

    void enableMultiBuffer(int totalCount);

    void markFinished(int index);

    /**
     * 等待响应卡片消息 这种的先设置上，如果需要输出，则业务上通过下面的方法调用
     * @param code
     * @param attachment
     */
    void onWaitResponseAttachmentEvent(String code,Object attachment);

    void enableWaitAttachmentResponse();

    void clearWaitAttachmentCache();

    JSONObject getCustomBizData();

    void putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName key, Object value);
    <T> T getCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName key, Class<T> clazz);
    Map<String, Object> getCustomJsonDataFields();
}
