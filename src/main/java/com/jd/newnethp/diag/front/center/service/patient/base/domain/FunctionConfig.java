package com.jd.newnethp.diag.front.center.service.patient.base.domain;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2021-08-23 14:50
 */
public class FunctionConfig {

    /* app_name */
    private Integer appName;
    /* 方法id */
    private String functionid;
    /* 登录类型 1：登录；2：不登录；3：可登录，可不登录 */
    private Integer loginType;
    /* 请求类型 1：GET；2：POST； */
    private Integer requestType;
    /* 发布环境 1:预发 2:生产 3:测试*/
    private Integer envType;

    /**
     * 调用平台 PlatCodeEnum
     */
    private String platcode;

    /* 版本号 */
    private String versionid;
    /* Url */
    private String url;

    /**
     * jsf调用 接口
     */
    private String jsfInterfaceId;

    /**
     * jsf调用 方法
     */
    private String jsfMethod;

    /**
     * jsf调用 别名
     */
    private String jsfAlias;

    /**
     * jsf调用 token
     */
    private String jsfToken;


    /* 超时时间 */
    private Integer timeOut;
    /* 错误码 默认前缀为30*/
    private String errorCode;
    /* 功能描述 */
    private String funcdesc;

    /* 限流策略 PIN:0001   IP:0010  DEVICEID:0100 ,使用二进制组合位表达使用哪个属性限流*/
    private Integer limitType = 0; //默认表示不启用限流

    /* 单策略(functionid+limitType)限流QPS */
    private Integer singleLimit = 0;

    /* 集群策略(functionid)限流QPS */
    private Integer clusterLimit = 0 ;


    public Integer getAppName() {
        return appName;
    }

    public void setAppName(Integer appName) {
        this.appName = appName;
    }

    public String getFunctionid() {
        return functionid;
    }

    public void setFunctionid(String functionid) {
        this.functionid = functionid;
    }

    public Integer getLoginType() {
        return loginType;
    }

    public void setLoginType(Integer loginType) {
        this.loginType = loginType;
    }

    public Integer getRequestType() {
        return requestType;
    }

    public void setRequestType(Integer requestType) {
        this.requestType = requestType;
    }

    public Integer getEnvType() {
        return envType;
    }

    public void setEnvType(Integer envType) {
        this.envType = envType;
    }

    public String getPlatcode() {
        return platcode;
    }

    public void setPlatcode(String platcode) {
        this.platcode = platcode;
    }

    public String getVersionid() {
        return versionid;
    }

    public void setVersionid(String versionid) {
        this.versionid = versionid;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getJsfInterfaceId() {
        return jsfInterfaceId;
    }

    public void setJsfInterfaceId(String jsfInterfaceId) {
        this.jsfInterfaceId = jsfInterfaceId;
    }

    public String getJsfMethod() {
        return jsfMethod;
    }

    public void setJsfMethod(String jsfMethod) {
        this.jsfMethod = jsfMethod;
    }

    public String getJsfAlias() {
        return jsfAlias;
    }

    public void setJsfAlias(String jsfAlias) {
        this.jsfAlias = jsfAlias;
    }

    public String getJsfToken() {
        return jsfToken;
    }

    public void setJsfToken(String jsfToken) {
        this.jsfToken = jsfToken;
    }

    public Integer getTimeOut() {
        return timeOut;
    }

    public void setTimeOut(Integer timeOut) {
        this.timeOut = timeOut;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getFuncdesc() {
        return funcdesc;
    }

    public void setFuncdesc(String funcdesc) {
        this.funcdesc = funcdesc;
    }

    public Integer getLimitType() {
        return limitType;
    }

    public void setLimitType(Integer limitType) {
        this.limitType = limitType;
    }

    public Integer getSingleLimit() {
        return singleLimit;
    }

    public void setSingleLimit(Integer singleLimit) {
        this.singleLimit = singleLimit;
    }

    public Integer getClusterLimit() {
        return clusterLimit;
    }

    public void setClusterLimit(Integer clusterLimit) {
        this.clusterLimit = clusterLimit;
    }
}
