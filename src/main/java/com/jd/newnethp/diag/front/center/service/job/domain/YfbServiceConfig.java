package com.jd.newnethp.diag.front.center.service.job.domain;

/**
 * 业务---配置
 *
 * @author liudehui1
 * @date 2019-11-22 10:26
 */
public class YfbServiceConfig {
    /**
     * 类型
     * GW    jar包路径、后缀
     * STATIC  ip地址、host
     */
    private String type;
    /**
     * 前缀；
     * /client    /routerjson     /     等
     */
    private String prefixStr;
    /**
     * 网关配置
     */
    private String gwconfig;
    /**
     * ip地址
     */
    private String ipaddr;
    /**
     * 转发host
     */
    private String host;
    /**
     * 请求域名
     */
    private String reqService;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPrefixStr() {
        return prefixStr;
    }

    public void setPrefixStr(String prefixStr) {
        this.prefixStr = prefixStr;
    }

    public String getGwconfig() {
        return gwconfig;
    }

    public void setGwconfig(String gwconfig) {
        this.gwconfig = gwconfig;
    }

    public String getIpaddr() {
        return ipaddr;
    }

    public void setIpaddr(String ipaddr) {
        this.ipaddr = ipaddr;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getReqService() {
        return reqService;
    }

    public void setReqService(String reqService) {
        this.reqService = reqService;
    }
}
