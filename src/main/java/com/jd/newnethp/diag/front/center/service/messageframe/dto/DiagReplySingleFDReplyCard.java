package com.jd.newnethp.diag.front.center.service.messageframe.dto;

public class DiagReplySingleFDReplyCard {

    private String chatInfoSid;
    private Long chatInfoDiagId;
    private Integer chatInfoBeneficialAttribute;

    public String getChatInfoSid() {
        return chatInfoSid;
    }

    public void setChatInfoSid(String chatInfoSid) {
        this.chatInfoSid = chatInfoSid;
    }

    public Long getChatInfoDiagId() {
        return chatInfoDiagId;
    }

    public void setChatInfoDiagId(Long chatInfoDiagId) {
        this.chatInfoDiagId = chatInfoDiagId;
    }

    public Integer getChatInfoBeneficialAttribute() {
        return chatInfoBeneficialAttribute;
    }

    public void setChatInfoBeneficialAttribute(Integer chatInfoBeneficialAttribute) {
        this.chatInfoBeneficialAttribute = chatInfoBeneficialAttribute;
    }

}