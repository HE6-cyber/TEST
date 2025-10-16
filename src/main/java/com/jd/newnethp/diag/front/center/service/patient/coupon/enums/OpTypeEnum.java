package com.jd.newnethp.diag.front.center.service.patient.coupon.enums;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2019-11-21 10:18
 */
public enum OpTypeEnum {

    ACTIVATE("activate", "权益卡激活"),
    BIND("bind", "子女与父母绑定"),
    UNBIND("unbind", "子女与父母解绑"),
    ;
    private String opType;
    private String desc;

    OpTypeEnum(String opType, String desc){
        this.opType = opType;
        this.desc = desc;
    }

    public static OpTypeEnum fromId(String opType) {

        if (null == opType) {
            return null;
        }

        for(OpTypeEnum opTypeEnum : OpTypeEnum.values()) {
            if (opTypeEnum.getOpType().equals(opType)) {
                return opTypeEnum;
            }
        }

        return null;
    }

    public String getOpType() {
        return opType;
    }

    public void setOpType(String opType) {
        this.opType = opType;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
