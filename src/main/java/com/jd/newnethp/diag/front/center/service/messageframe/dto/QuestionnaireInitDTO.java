package com.jd.newnethp.diag.front.center.service.messageframe.dto;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/11 17:55
 */
public class QuestionnaireInitDTO {

    private int month;
    private String questionnaireUrl;
    private Long timestamp;

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public String getQuestionnaireUrl() {
        return questionnaireUrl;
    }

    public void setQuestionnaireUrl(String questionnaireUrl) {
        this.questionnaireUrl = questionnaireUrl;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }
}
