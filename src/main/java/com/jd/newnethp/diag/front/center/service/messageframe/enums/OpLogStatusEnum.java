package com.jd.newnethp.diag.front.center.service.messageframe.enums;

/**
 * 消息归档状态枚举
 *
 * @author chenweixu3
 */
public enum OpLogStatusEnum {

    /**
     * 消息初始化
     */
    INIT(1, "messageInit", "消息初始化入参："),
    /**
     * 消息发送结果
     */
    RESULT(2, "messageProcess", "消息框架返回结果或异常：");

    /**
     * code
     */
    private Integer opType;
    /**
     * desc
     */
    private String opDesc;
    /**
     * opExtraData
     */
    private String opExtraData;

    /**
     * @param opType
     * @param opDesc
     */
    OpLogStatusEnum(Integer opType, String opDesc, String opExtraData) {
        this.opType = opType;
        this.opDesc = opDesc;
        this.opExtraData = opExtraData;
    }

    public Integer getOpType() {
        return opType;
    }

    public void setOpType(Integer opType) {
        this.opType = opType;
    }

    public String getOpDesc() {
        return opDesc;
    }

    public void setOpDesc(String opDesc) {
        this.opDesc = opDesc;
    }

    public String getOpExtraData() {
        return opExtraData;
    }

    public void setOpExtraData(String opExtraData) {
        this.opExtraData = opExtraData;
    }

}