package com.jd.newnethp.diag.front.center.service.patient.coupon.domain;

import java.io.Serializable;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2019-11-21 09:55
 */
public class LrjSyncDataParam implements Serializable {

    /**
     * 操作类型，固定值 “activate”:权益卡激活、 “bind” ：子女与父母绑定、“unbind” ：子女与父母解绑
     */
    private String opType;

    /**
     * 激活码
     */
    private String rightsNo;

    /**
     * 激活手机号
     */
    private String phoneNo;

    /**
     * 老人手机号
     */
    private String oldManPhoneNo;

    /**
     * 子女手机号
     */
    private String childrenPhoneNo;

    /**
     * 子女 openId
     */
    private String childrenOpenId;

    public String getOpType() {
        return opType;
    }

    public void setOpType(String opType) {
        this.opType = opType;
    }

    public String getRightsNo() {
        return rightsNo;
    }

    public void setRightsNo(String rightsNo) {
        this.rightsNo = rightsNo;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getOldManPhoneNo() {
        return oldManPhoneNo;
    }

    public void setOldManPhoneNo(String oldManPhoneNo) {
        this.oldManPhoneNo = oldManPhoneNo;
    }

    public String getChildrenPhoneNo() {
        return childrenPhoneNo;
    }

    public void setChildrenPhoneNo(String childrenPhoneNo) {
        this.childrenPhoneNo = childrenPhoneNo;
    }

    public String getChildrenOpenId() {
        return childrenOpenId;
    }

    public void setChildrenOpenId(String childrenOpenId) {
        this.childrenOpenId = childrenOpenId;
    }
}
