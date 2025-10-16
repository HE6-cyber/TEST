package com.jd.newnethp.diag.front.center.service.patient.rights.param;

/**
 * 领取新人权益入参
 *
 * @author dupenglun
 * @date 2022-03-11 17:42
 */
public class ReceiveNewUserRightsParam {

    /**
     * 用户pin
     */
    private String userPin;

    /**
     * 页面名称
     */
    private String pageName;

    /**
     * 用户IP
     */
    private String ip;

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getPageName() {
        return pageName;
    }

    public void setPageName(String pageName) {
        this.pageName = pageName;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }
}
