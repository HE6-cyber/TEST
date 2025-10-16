package com.jd.newnethp.diag.front.center.service.patient.healthfile.model;

public class PrivacyTag {
    /**
     * 标签id
     */
    private Long tagId;
    /**
     * 授权id
     */
    private Long dataId;

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    public Long getDataId() {
        return dataId;
    }

    public void setDataId(Long dataId) {
        this.dataId = dataId;
    }
}
