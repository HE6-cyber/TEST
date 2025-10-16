package com.jd.newnethp.diag.front.center.service.commonlist.constants;

/**
 * 列表查询业务线枚举
 * @author chenweixu3
 * @date 2023/3/23 10:24 AM
 **/
public enum BusinessLineEnum {

    DIAG_LIST("diagList", "问诊单列表"),
    DOC_MAIN_PAGE_DIAG_LIST("docMainPageDiagList", "医生主页问诊单列表"),
    SESSION_LIST("sessionList", "会话列表"),

    ;

    /**
     * 业务线
     */
    private String businessLine;
    /**
     * 描述
     */
    private String desc;

    BusinessLineEnum(String businessLine, String desc) {
        this.businessLine = businessLine;
        this.desc = desc;
    }

    public String getBusinessLine() {
        return businessLine;
    }

    public void setBusinessLine(String businessLine) {
        this.businessLine = businessLine;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

}