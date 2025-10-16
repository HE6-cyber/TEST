package com.jd.newnethp.diag.front.center.service.messageframe.enums;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;

/**
 * 消息归档消息细类枚举
 *
 * @author chenweixu3
 */
public enum OpLogObjectIdEnum {

    /**
     * 问诊单
     */
    DIAG("diag", "diagId", "问诊单-问诊单号"),
    /**
     * 健管履约
     */
    HM_FULFIL("hm_fulfil", "orderId", "健管履约-订单号"),
    /**
     * 微信小程序自动回复
     */
    WECHAT_MINI("wechat", "openId", "微信小程序自动回复-openId"),
    /**
     * 复诊事件
     */
    REVIEW(MessageConstants.MSG_EVENT_REVIEW, MessageConstants.MSG_PARAM_DIAG_ID, "复诊事件"),
    /**
     * 新人权益
     */
    NEW_USER("new_user", "userPhone", "新人权益"),

    ;

    /**
     * event
     */
    private String event;
    /**
     * keyWord
     */
    private String keyWord;
    /**
     * desc
     */
    private String desc;

    /**
     * @param keyWord
     * @param desc
     */
    OpLogObjectIdEnum(String event, String keyWord, String desc) {
        this.event = event;
        this.keyWord = keyWord;
        this.desc = desc;
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public String getKeyWord() {
        return keyWord;
    }

    public void setKeyWord(String keyWord) {
        this.keyWord = keyWord;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static OpLogObjectIdEnum getOpLogObjectIdEnumByEvent(String event) {
        if (StringUtil.isNotBlank(event)) {
            for (OpLogObjectIdEnum item : values()) {
                if (event.equals(item.getEvent())) {
                    return item;
                }
            }
        }
        return null;
    }

}