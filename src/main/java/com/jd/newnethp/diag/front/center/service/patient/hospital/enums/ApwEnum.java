package com.jd.newnethp.diag.front.center.service.patient.hospital.enums;

/**
 * 上下午 A上午P下午W晚上Q全天
 *
 * @author madekai
 * @date 2020-02-25 15:53
 */
public enum ApwEnum {

    /**
     *
     */
    A("A", "上午"),

    P("P", "下午"),

    W("W", "晚上"),

    Q("Q", "全天");
            ;
    private String code;
    private String desc;

    ApwEnum(String code, String desc){
        this.code = code;
        this.desc = desc;
    }

    public static ApwEnum fromCode(String code) {
        if (null == code) {
            return null;
        }
        for(ApwEnum apwEnum : ApwEnum.values()) {
            if (apwEnum.getCode().equals(code)) {
                return apwEnum;
            }
        }
        return null;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
