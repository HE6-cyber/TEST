package com.jd.newnethp.diag.front.center.service.messageframe.enums;

/**
* @ClassName : DongDongEventEnum
* @Description :  咚咚event类型枚举
* @Author : ext.guoshuai5
* @Date: 2022/6/23 20:01
*/
public enum DongDongMessageEnum {

    /**
     * 咚咚离线消息
     */
    OFFLINE("dongdong", "offline");

    /**
     * opExtraData
     */
    private String eventType;
    /**
     * event
     */
    private String event;

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    /**
     * @param event
     * @param eventType
     */
    DongDongMessageEnum(String event, String eventType) {
        this.event = event;
        this.eventType = eventType;
    }


}