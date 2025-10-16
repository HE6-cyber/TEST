package com.jd.newnethp.diag.front.center.service.screenTool.event;

import lombok.Data;

import java.io.Serializable;

@Data
public class ChatbotCompletionsResponseData implements Serializable {

    private Boolean success;
    /**
     * 文本
     */
    private String  text;
    /**
     * 业务数据，包含卡片等
     */
    private Object  attachmentList;
    /**
     * 算法返回的原始意图列表
     */
    private Object  intentAttachmentList;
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

    private String unionId;

    private String groupId;

    private Long screenItemId;


}
