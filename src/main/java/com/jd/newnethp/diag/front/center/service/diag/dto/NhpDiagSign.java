package com.jd.newnethp.diag.front.center.service.diag.dto;

import java.io.Serializable;
import java.util.Date;

public class NhpDiagSign implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 问诊单id
     */
    private Long diagId;

    /**
     * 标签名称
     */
    private String tagName;

    /**
     * 标签值
     */
    private String tagValue;

    /**
     * 用户pin
     */
    private String userPin;

    /**
     * 标志组，第一位是是否同步es
     */
    private Integer signGroup;

    /**
     * 记录创建时间
     */
    private Date created;

    /**
     * 修改时间
     */
    private Date modified;

    /**
     * 记录是否有效（1:有效 负数无效）
     */
    private Integer status;
    /**
     * 业务主键
     */
    private Long businessId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDiagId() {
        return diagId;
    }

    public void setDiagId(Long diagId) {
        this.diagId = diagId;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getTagValue() {
        return tagValue;
    }

    public void setTagValue(String tagValue) {
        this.tagValue = tagValue;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Integer getSignGroup() {
        return signGroup;
    }

    public void setSignGroup(Integer signGroup) {
        this.signGroup = signGroup;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getModified() {
        return modified;
    }

    public void setModified(Date modified) {
        this.modified = modified;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public NhpDiagSign() {
    }

    private NhpDiagSign(Builder builder) {
        setId(builder.id);
        setDiagId(builder.diagId);
        setTagName(builder.tagName);
        setTagValue(builder.tagValue);
        setUserPin(builder.userPin);
        setSignGroup(builder.signGroup);
        setCreated(builder.created);
        setModified(builder.modified);
        setStatus(builder.status);
    }

    public static final class Builder {
        private Long id;
        private Long diagId;
        private String tagName;
        private String tagValue;
        private String userPin;
        private Integer signGroup;
        private Date created;
        private Date modified;
        private Integer status;

        public Builder() {
        }

        public Builder id(Long val) {
            id = val;
            return this;
        }

        public Builder diagId(Long val) {
            diagId = val;
            return this;
        }

        public Builder tagName(String val) {
            tagName = val;
            return this;
        }

        public Builder tagValue(String val) {
            tagValue = val;
            return this;
        }

        public Builder userPin(String val) {
            userPin = val;
            return this;
        }

        public Builder signGroup(Integer val) {
            signGroup = val;
            return this;
        }

        public Builder created(Date val) {
            created = val;
            return this;
        }

        public Builder modified(Date val) {
            modified = val;
            return this;
        }

        public Builder status(Integer val) {
            status = val;
            return this;
        }

        public NhpDiagSign build() {
            return new NhpDiagSign(this);
        }
    }

    public Long getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }
}