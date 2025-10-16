package com.jd.newnethp.diag.front.center.service.patient.healthfile.enums;

/**
 * 权限范围
 */
public enum AuthorityRangeEnum {
    MYSELF(99,"本人"),
    ALL(1,"所有人"),
    TENANT(2,"租房"),
    BUSINESS_LINE(3,"业务线"),
    HOSPITAL(4,"医院"),
    DEPARTMENT(5,"科室"),
    PERSON(6,"个人"),
    ;

    AuthorityRangeEnum(int code,String desc){
        this.code=code;
        this.desc=desc;
    }
    private int code;

    private String desc;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
