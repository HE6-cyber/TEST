package com.jd.newnethp.diag.front.center.service.messageframe.dto;

import java.io.Serializable;

public class WechatMiniProgramMsgDTO implements Serializable {

    private static final long serialVersionUID = 5954262490697960710L;

    /**
     * 微信小程序APPID
     */
    private String appId;
    /**
     * 微信小程序消息MSGID
     */
    private String wechatMsgId;
    /**
     * 用户OPENID
     */
    private String openId;
    /**
     * text
     */
    private String content;
    /**
     * image
     */
    private String mediaId;
    /**
     * link
     */
    private String title;
    /**
     * link
     */
    private String description;
    /**
     * link
     */
    private String url;
    /**
     * link
     */
    private String thumbUrl;
    /**
     * miniprogrampage
     */
    private String miniprogramTitle;
    /**
     * miniprogrampage
     */
    private String pagepath;
    /**
     * miniprogrampage
     */
    private String thumbMediaId;

    public WechatMiniProgramMsgDTO() {
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getWechatMsgId() {
        return wechatMsgId;
    }

    public void setWechatMsgId(String wechatMsgId) {
        this.wechatMsgId = wechatMsgId;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getMediaId() {
        return mediaId;
    }

    public void setMediaId(String mediaId) {
        this.mediaId = mediaId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getThumbUrl() {
        return thumbUrl;
    }

    public void setThumbUrl(String thumbUrl) {
        this.thumbUrl = thumbUrl;
    }

    public String getMiniprogramTitle() {
        return miniprogramTitle;
    }

    public void setMiniprogramTitle(String miniprogramTitle) {
        this.miniprogramTitle = miniprogramTitle;
    }

    public String getPagepath() {
        return pagepath;
    }

    public void setPagepath(String pagepath) {
        this.pagepath = pagepath;
    }

    public String getThumbMediaId() {
        return thumbMediaId;
    }

    public void setThumbMediaId(String thumbMediaId) {
        this.thumbMediaId = thumbMediaId;
    }

}