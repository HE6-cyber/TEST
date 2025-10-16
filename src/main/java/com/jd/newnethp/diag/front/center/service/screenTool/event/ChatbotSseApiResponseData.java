package com.jd.newnethp.diag.front.center.service.screenTool.event;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
public class ChatbotSseApiResponseData implements Serializable {

    private Boolean success;

    private String  code;

    private String  msg;
    /**
     * 是否结束
     */
    private Boolean isEnd;
    /**
     * 文本
     */
    private String  text;
    /**
     * text: 文本  card： 卡片
     */
    private String responseType;
    /**
     * 业务数据，包含卡片等
     */
    private Object  attachment;
    /**
     * 其他数据
     */
    private Object  metaData;
    /**
     * 日志Id
     */
    private String  logId;

    /**
     * 流式对话Id
     */
    private String streamChatId;
    /**
     * 会话Id
     */
    private String  sid;

    private Long   screenRecordId;
    /**
     * 前端约定的扩展数据
     */
    private Map<String,Object> customBiz;

    private Boolean evaluate = true;

    private Boolean tokenAfterResponse = false;

    private Boolean tokenBeforeResponse;

    private Map<String,Object> eventData;

}
