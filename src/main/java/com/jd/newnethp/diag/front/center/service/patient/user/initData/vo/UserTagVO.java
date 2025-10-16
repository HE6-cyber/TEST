package com.jd.newnethp.diag.front.center.service.patient.user.initData.vo;


/**
 * 用户标签vo
 */
public class UserTagVO {

    /**
     * 用户默认图片地址
     */
    private String iconUrl;

    /**
     * 用户标签名称
     */
    private String name;

    /**
     * 用户标签类型 0 普通 1 PLUS 2 新人
     */
    private Integer tagType;

    public Integer getTagType() {
        return tagType;
    }

    public void setTagType(Integer tagType) {
        this.tagType = tagType;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
