package com.jd.newnethp.diag.front.center.service.screenTool.enums;

/**
 * sse响应模式
 */
public enum ChatbotSseResponseModeEnum {

    ORIGIN_LINE_MODE("originLineDataMode", "原始sse数据"),
    COMPLETE_SENTENCES_MODE("completeSentencesMode", "按照完整的标点符号输出"),
    ;

    /**
     * 类型
     */
    private String type;

    /**
     * 描述
     */
    private String desc;

    ChatbotSseResponseModeEnum(String type, String desc) {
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
