package com.jd.newnethp.diag.front.center.service.messageframe.dto;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/14 21:50
 */
public class MedicalWorkersDayBlessingRemindDTO {

    private String userPin;
    private String stringDate;
    private String timeStamp;

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getStringDate() {
        return stringDate;
    }

    public void setStringDate(String stringDate) {
        this.stringDate = stringDate;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }
}
