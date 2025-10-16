package com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils;

/**
 * 限流参数
 *
 * @author liyong528
 * @create 2021-08-18 3:38 下午
 **/
public class DuccShuntParam {
    /**
     * 限流开关
     **/
    private boolean switchStatus;
    /**
     * 限流白名单-pin
     **/
    private String pinWhiteList;
    /**
     * 限流白名单-case
     **/
    private String caseWhiteList;
    /**
     * 限流黑名单
     **/
    private String pinBlackList;
    /**
     * 限流比例
     **/
    private String shuntProportion;

    public boolean isSwitchStatus() {
        return switchStatus;
    }

    public void setSwitchStatus(boolean switchStatus) {
        this.switchStatus = switchStatus;
    }

    public String getPinWhiteList() {
        return pinWhiteList;
    }

    public void setPinWhiteList(String pinWhiteList) {
        this.pinWhiteList = pinWhiteList;
    }

    public String getCaseWhiteList() {
        return caseWhiteList;
    }

    public void setCaseWhiteList(String caseWhiteList) {
        this.caseWhiteList = caseWhiteList;
    }

    public String getPinBlackList() {
        return pinBlackList;
    }

    public void setPinBlackList(String pinBlackList) {
        this.pinBlackList = pinBlackList;
    }

    public String getShuntProportion() {
        return shuntProportion;
    }

    public void setShuntProportion(String shuntProportion) {
        this.shuntProportion = shuntProportion;
    }
}
