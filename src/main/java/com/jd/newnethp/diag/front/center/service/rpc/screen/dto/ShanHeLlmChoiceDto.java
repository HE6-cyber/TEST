package com.jd.newnethp.diag.front.center.service.rpc.screen.dto;

public class ShanHeLlmChoiceDto {
    private Integer index;

    private String finish_reason;


    private ShanHeLlmMessageDto message;


    private String text;

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public String getFinish_reason() {
        return finish_reason;
    }

    public void setFinish_reason(String finish_reason) {
        this.finish_reason = finish_reason;
    }

    public ShanHeLlmMessageDto getMessage() {
        return message;
    }

    public void setMessage(ShanHeLlmMessageDto message) {
        this.message = message;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
