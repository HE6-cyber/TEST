package com.jd.newnethp.diag.front.center.service.screenTool.domain;


import java.io.Serializable;

public class BusinessAttachment implements Serializable {

    /**
     * 附件类型
     */
    private String  type;
    /**
     * 附件内容
     */
    private String  content;

    private Integer order;

    private String  intent;

    private String  subcommand;

    private String  actionCode;

    private String  newIntentWithCommand;


    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getSubcommand() {
        return subcommand;
    }

    public void setSubcommand(String subcommand) {
        this.subcommand = subcommand;
    }

    public String getActionCode() {
        return actionCode;
    }

    public void setActionCode(String actionCode) {
        this.actionCode = actionCode;
    }

    public String getNewIntentWithCommand() {
        return newIntentWithCommand;
    }

    public void setNewIntentWithCommand(String newIntentWithCommand) {
        this.newIntentWithCommand = newIntentWithCommand;
    }
}
