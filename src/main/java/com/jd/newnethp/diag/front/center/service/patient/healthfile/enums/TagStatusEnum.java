package com.jd.newnethp.diag.front.center.service.patient.healthfile.enums;

public enum TagStatusEnum {
    SELECTED(1,"选中"),
    N_SELECTED(0,"未选中"),
    ;
    private Integer status;
    
    private String desc;

    TagStatusEnum(Integer status,String desc){
        this.status=status;
        this.desc=desc;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
