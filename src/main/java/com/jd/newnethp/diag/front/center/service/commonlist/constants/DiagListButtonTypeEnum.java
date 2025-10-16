package com.jd.newnethp.diag.front.center.service.commonlist.constants;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/7/31 21:50
 */
public enum DiagListButtonTypeEnum {
    JUMP_URL(1,"跳链接(直接跳)"),
    JUMP_URL_FRONT_LOGIC(2,"跳链接(前端根据自身逻辑跳转)"),
    FRONT_LOGIC(3,"跳链接(前端根据自身逻辑跳转)"),
    ;
    /**
     * 类型 1：跳链接（直接跳） 2：跳链接（前端根据自身逻辑跳转）3：无需跳转，前端自己走交互
     */
    private Integer type;
    /**
     * 描述
     */
    private String desc;

    DiagListButtonTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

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
}
