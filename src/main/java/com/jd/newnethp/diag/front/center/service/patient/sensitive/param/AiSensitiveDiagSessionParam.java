package com.jd.newnethp.diag.front.center.service.patient.sensitive.param;

import com.alibaba.fastjson.annotation.JSONField;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2021-12-15 21:24
 */
public class AiSensitiveDiagSessionParam {

    /**
     * 问诊单ID
     */
    private Long diagId;

    /**
     * 消息ID
     */
    private Long messageId;

    private String key;

    /**
     * 消息内容
     */
    private String content;

    @JSONField(name = "diag_id")
    public Long getDiagId() {
        return diagId;
    }

    @JSONField(name = "diag_id")
    public AiSensitiveDiagSessionParam setDiagId(Long diagId) {
        this.diagId = diagId;
        return this;
    }

    @JSONField(name = "message_id")
    public Long getMessageId() {
        return messageId;
    }

    @JSONField(name = "message_id")
    public AiSensitiveDiagSessionParam setMessageId(Long messageId) {
        this.messageId = messageId;
        return this;
    }

    public String getKey() {
        return key;
    }

    public AiSensitiveDiagSessionParam setKey(String key) {
        this.key = key;
        return this;
    }

    public String getContent() {
        return content;
    }

    public AiSensitiveDiagSessionParam setContent(String content) {
        this.content = content;
        return this;
    }
}
