package com.jd.newnethp.diag.front.center.service.pagesupport.impl.abutils;

import com.alibaba.fastjson.JSON;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * AB ducc配置参数
 */
public class ABDuccConfig implements Serializable {

    /**
     * ab切量开关
     */
    private boolean abSwitch = false;

    /**
     * 用户pin黑名单
     */
    private Set<String>  blackList;

    /**
     * 用户pin 白名单
     */
    private Set<String>  whiteList;

    /**
     *  流量 “0”=关闭，“100”=全量，“0-50”=hash uuid 在 0-50之间的，闭区间
     */
    private String  abRatio;

    /**
     * 白名单开关
     */
    private Boolean abWhiteSwitch = false;

    public ABDuccConfig() {
    }

    public ABDuccConfig(boolean abSwitch, Set<String> blackList, Set<String> whiteList, String abRatio) {
        this.abSwitch = abSwitch;
        this.blackList = blackList;
        this.whiteList = whiteList;
        this.abRatio = abRatio;
    }

    public boolean isAbSwitch() {
        return abSwitch;
    }

    public void setAbSwitch(boolean abSwitch) {
        this.abSwitch = abSwitch;
    }

    public Set<String> getBlackList() {
        return blackList;
    }

    public void setBlackList(Set<String> blackList) {
        this.blackList = blackList;
    }

    public Set<String> getWhiteList() {
        return whiteList;
    }

    public void setWhiteList(Set<String> whiteList) {
        this.whiteList = whiteList;
    }

    public String getAbRatio() {
        return abRatio;
    }

    public void setAbRatio(String abRatio) {
        this.abRatio = abRatio;
    }

    public Boolean getAbWhiteSwitch() {
        return abWhiteSwitch;
    }

    public void setAbWhiteSwitch(Boolean abWhiteSwitch) {
        this.abWhiteSwitch = abWhiteSwitch;
    }

    @Override
    public String toString() {
        return "ABDuccParam{" +
                "abSwitch=" + abSwitch +
                ", blackList=" + blackList +
                ", whiteList=" + whiteList +
                ", abRatio='" + abRatio + '\'' +
                '}';
    }

    public static void main(String[] args) {
        ABDuccConfig abDuccConfig = new ABDuccConfig();
        Set<String>  blackList = new HashSet<>();
        blackList.add("aaa");
        blackList.add("bbb");
        Set<String>  whiteList = new HashSet<>();
        blackList.add("cc");
        blackList.add("dd");
        String abRatio = "0";
        abDuccConfig.setAbRatio(abRatio);
        abDuccConfig.setBlackList(blackList);
        abDuccConfig.setWhiteList(whiteList);
        System.out.println(JSON.toJSONString(abDuccConfig));
    }
}
