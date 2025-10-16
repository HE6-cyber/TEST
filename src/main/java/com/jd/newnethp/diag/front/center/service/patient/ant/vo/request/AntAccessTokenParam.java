package com.jd.newnethp.diag.front.center.service.patient.ant.vo.request;

/**
 * @author wangmeng247
 * @date 2019/12/25 16:40:26
 */
public class AntAccessTokenParam {

    /**
     *
     */
    private String appId;
    /**
     *
     */
    private String accessToken;

    public String getAppId() {
        return appId;
    }

    public AntAccessTokenParam setAppId(String appId) {
        this.appId = appId;
        return this;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public AntAccessTokenParam setAccessToken(String accessToken) {
        this.accessToken = accessToken;
        return this;
    }
}
