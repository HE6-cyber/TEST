package com.jd.newnethp.diag.front.center.service.patient.healthfile.enums;

/**
 * 隐私设置状态
 */
public enum PrivacySettingEnum {
    ALL_DEPARTMENT_DISABLE(1,"全部科室医生可见"),
    PART_DEPARTMENT_DISABLE(0,"部分科室医生可见"),
    ;

    private Integer status;
    
    private String desc;

    PrivacySettingEnum(Integer status,String desc){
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
