package com.jd.newnethp.diag.front.center.service.doctor;

/**
 * 号源性质
 */
public enum RegisterTypeEnum {
    NORMAL(1,"普通"),
    SPECIAL(2,"特需"),
    INTERNATIONAL(3,"国际门诊")
    ;
    RegisterTypeEnum(Integer type,String desc){
        this.type=type;
        this.desc=desc;
    }
    /**
     * 类型
     */
    private Integer type;
    /**
     * 描述
     */
    private String desc;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static String getDescByType(int type) {
        for (RegisterTypeEnum typeEnum : RegisterTypeEnum.values()) {
            if (typeEnum.getType() == type) {
                return typeEnum.getDesc();
            }
        }
        return null;
    }
}
