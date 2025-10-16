package com.jd.newnethp.diag.front.center.service.screenTool.enums;

/**
 *
 */
public enum ChatbotSseResponseEnum {

    TEXT("text", "文本"),
    ATTACHMENT("attachment", "附件/卡片"),
    EVENT("event", "isEnd后，前端文字输出完成，执行该事件"),

    INTENT_ATTACHMENT("intent_attachment", "算法原始意图列表"),
    ;

    /**
     * 类型
     */
    private String type;

    /**
     * 描述
     */
    private String desc;

    ChatbotSseResponseEnum(String type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public String getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}
