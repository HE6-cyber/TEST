package com.jd.newnethp.diag.front.center.service.screenTool.enums;

import java.util.Objects;

/**
 * @ClassName ChatBotProcessModeServiceEnum
 * @Author gaoyanguo3
 * @Description
 * @Date 10:25 2025/4/15
 **/
public enum ChatBotProcessModeServiceEnum {

    /**
     * AI助手-业务
     */
    AI_ASSISTANT_BIZ("100001", ExecuteModeServiceName.AI_ASSISTANT_BIZ, "AI助手-业务"),

    /**
     * AI助手-企微模式
     */
    AI_QI_WEI("200001", ExecuteModeServiceName.AI_QI_WEI, "AI助手-企微模式"),

    /**
     * AI助手-数据
     */
    AI_ASSISTANT_DATA("300001", ExecuteModeServiceName.AI_ASSISTANT_DATA, "AI助手-数据"),


    ;

    private String code;
    private String service;
    private String desc;


    ChatBotProcessModeServiceEnum(String code, String service, String desc) {
        this.code = code;
        this.service = service;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getService() {
        return service;
    }

    public String getDesc() {
        return desc;
    }

    public static String getServiceByCode(String code) {
        for (ChatBotProcessModeServiceEnum type : ChatBotProcessModeServiceEnum.values()) {
            if (Objects.equals(type.getCode(),code)) {
                return type.getService();
            }
        }
        return null;
    }

    /**
     * 执行模式服务名称
     */
    public class ExecuteModeServiceName {

        public static final String AI_ASSISTANT_BIZ = "streamingChatBotProcessStrategy";
        public static final String AI_QI_WEI = "qiWeiChatBotProcessStrategy";
        public static final String AI_ASSISTANT_DATA = "completionsDataChatBotProcessStrategy";
    }
}
