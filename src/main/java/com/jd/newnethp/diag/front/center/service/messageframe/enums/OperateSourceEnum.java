package com.jd.newnethp.diag.front.center.service.messageframe.enums;

/**
 * 请填写类的描述
 *
 * @author dihuaide
 * @date 2018 -12-27 17:48
 */
public enum OperateSourceEnum {

    /**
     * User operate source enum.
     */
    USER("USER", "用户"),
    /**
     * Kefu operate source enum.
     */
    KEFU("KEFU", "客服"),
    /**
     * Mq operate source enum.
     */
    MQ("MQ", "MQ"),
    /**
     * Worker operate source enum.
     */
    WORKER("WORKER", "WORKER");

    /**
     * code
     */
    private String code;
    /**
     * desc
     */
    private String desc;

    /**
     * @param code
     * @param desc
     */
    OperateSourceEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * Gets code.
     *
     * @return the code
     */
    public String getCode() {
        return code;
    }

    /**
     * Sets code.
     *
     * @param code the code
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Gets desc.
     *
     * @return the desc
     */
    public String getDesc() {
        return desc;
    }

    /**
     * Sets desc.
     *
     * @param desc the desc
     */
    public void setDesc(String desc) {
        this.desc = desc;
    }

}
