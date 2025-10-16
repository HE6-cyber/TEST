package com.jd.newnethp.diag.front.center.service.patient.base.domain;

import lombok.Data;

/**
 * 医生详情页头部信息标签配置
 *
 * @author dupenglun
 * @date 2021-04-19 14:51
 */
@Data
public class DoctorDetailTagConfig {

    /**
     * 打标签类型
     */
    private Integer tagType;

    /**
     * 标签id
     */
    private Long tagId;

    /**
     * 标签背景图
     */
    private String tagBackgroundUrl;

    /**
     * 标签名称
     */
    private String tagContent;

    /**
     * 展示判断规则
     */
    private String showRule;

    /**
     * 是否展示
     */
    private boolean showFlag;

    /**
     * 展示判断规则-新
     */
    private String showRuleNew;

    /**
     * 标签跳转配置
     */
    private boolean tagUrlConfig;
    /**
     * 排序标识，降序
     */
    private Integer tagSort;

    public Integer getTagType() {
        return tagType;
    }

    public void setTagType(Integer tagType) {
        this.tagType = tagType;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    public String getTagBackgroundUrl() {
        return tagBackgroundUrl;
    }

    public void setTagBackgroundUrl(String tagBackgroundUrl) {
        this.tagBackgroundUrl = tagBackgroundUrl;
    }

    public String getTagContent() {
        return tagContent;
    }

    public void setTagContent(String tagContent) {
        this.tagContent = tagContent;
    }

    public String getShowRule() {
        return showRule;
    }

    public void setShowRule(String showRule) {
        this.showRule = showRule;
    }

    public boolean getShowFlag() {
        return showFlag;
    }

    public void setShowFlag(boolean showFlag) {
        this.showFlag = showFlag;
    }

    public boolean getTagUrlConfig() {
        return tagUrlConfig;
    }

    public void setTagUrlConfig(boolean tagUrlConfig) {
        this.tagUrlConfig = tagUrlConfig;
    }

    public String getShowRuleNew() {
        return showRuleNew;
    }

    public void setShowRuleNew(String showRuleNew) {
        this.showRuleNew = showRuleNew;
    }
}
