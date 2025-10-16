package com.jd.newnethp.diag.front.center.service.patient.assistant.vo;

import java.util.Date;
import java.util.List;

/**
 * 请填写类的描述
 *
 * @author ext.yuanguolei
 * @date 2020-04-24 14:41
 */
public class ConversationVo {
    // 患者pin
    private String userPin;

    // 问诊单ID
    private Long diagId;

    private Date createDate;

    private List<AssistantResultVo> assistantResultVos;
    /**
     * 问题分组id
     */
    private Integer groupId;

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Long getDiagId() {
        return diagId;
    }

    public void setDiagId(Long diagId) {
        this.diagId = diagId;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public List<AssistantResultVo> getAssistantResultVos() {
        return assistantResultVos;
    }

    public void setAssistantResultVos(List<AssistantResultVo> assistantResultVos) {
        this.assistantResultVos = assistantResultVos;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }
}
