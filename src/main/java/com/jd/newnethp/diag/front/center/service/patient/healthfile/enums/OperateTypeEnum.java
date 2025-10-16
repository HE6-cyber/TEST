package com.jd.newnethp.diag.front.center.service.patient.healthfile.enums;

/**
 * 操作类型枚举
 */
public enum OperateTypeEnum {
    VIEW(1,"查看"),
    INSERT(2,"新增"),
    EDIT(3,"编辑"),
    DELETE(4,"删除"),
    ;

    OperateTypeEnum(int code,String desc){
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
