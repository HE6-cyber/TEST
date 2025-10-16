package com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain;

import java.io.Serializable;
import java.util.Map;

/**
 * @author zhuping32
 * @version 1.0.0
 * @Description icon汽泡
 * @createTime 2022年05月11日 15:28:00
 */
public class IconBubbleInfo implements Serializable {

    /**
     * 素材id-对应写手后台素材id
     */
    private Long id;

    /**
     * 汽泡文字
     */
    private String bubble;

    /**
     * 样试类型 1-三甲类型 2-plus类型
     */
    private Integer styleType;

    /**
     * 汽泡规则服务
     */
    private String bubbleRuleService;

    /**
     * 图标地址
     */
    private String iconUrl;

    /**
     * 标签信息，用于一个素材有多个标签配置的情况
     */
    private Map<String, Object> tagInfo;

    /**
     * 坑位id-临时使用
     */
    private Integer pitId;

    public Integer getPitId() {
        return pitId;
    }

    public void setPitId(Integer pitId) {
        this.pitId = pitId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBubble() {
        return bubble;
    }

    public void setBubble(String bubble) {
        this.bubble = bubble;
    }

    public Integer getStyleType() {
        return styleType;
    }

    public void setStyleType(Integer styleType) {
        this.styleType = styleType;
    }

    public String getBubbleRuleService() {
        return bubbleRuleService;
    }

    public void setBubbleRuleService(String bubbleRuleService) {
        this.bubbleRuleService = bubbleRuleService;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public IconBubbleInfo setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
        return this;
    }

    public Map<String, Object> getTagInfo() {
        return tagInfo;
    }

    public void setTagInfo(Map<String, Object> tagInfo) {
        this.tagInfo = tagInfo;
    }
}
