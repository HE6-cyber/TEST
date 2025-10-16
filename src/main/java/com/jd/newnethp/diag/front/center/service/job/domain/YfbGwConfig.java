package com.jd.newnethp.diag.front.center.service.job.domain;

import java.util.List;

/**
 * yfb网关配置
 *
 * @author liudehui1
 * @date 2019-11-22 10:21
 */
public class YfbGwConfig {
    /**
     * 业务名称
     */
    private String serviceKey;
    /**
     * 配置的用户pin
     */
    private String userPins;
    /**
     * 描述信息
     */
    private String desc;
    /**
     * 业务配置
     */
    private List<YfbServiceConfig> yfbServiceConfigs;
    /**
     * 创建人erp
     */
    private String createErp;
    /**
     * 更新erp
     */
    private String editErp;
    /**
     * 更新时间
     */
    private String editTime;

    /**
     * 0或null-旧版本数据 1-新版本数据
     */
    private Integer dataFlag;

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getUserPins() {
        return userPins;
    }

    public void setUserPins(String userPins) {
        this.userPins = userPins;
    }

    public List<YfbServiceConfig> getYfbServiceConfigs() {
        return yfbServiceConfigs;
    }

    public void setYfbServiceConfigs(List<YfbServiceConfig> yfbServiceConfigs) {
        this.yfbServiceConfigs = yfbServiceConfigs;
    }

    /**
     * 前端展示使用
     */
    public String getViewTitle() {
        return getServiceKey() + getDesc();
    }

    public String getServiceKey() {
        return serviceKey;
    }

    public void setServiceKey(String serviceKey) {
        this.serviceKey = serviceKey;
    }

    public void setCreateErp(String createErp) {
        this.createErp = createErp;
    }

    public String getCreateErp() {
        return createErp;
    }

    public void setEditErp(String editErp) {
        this.editErp = editErp;
    }

    public String getEditErp() {
        return editErp;
    }

    public void setEditTime(String editTime) {
        this.editTime = editTime;
    }

    public String getEditTime() {
        return editTime;
    }


    public Integer getDataFlag() {
        return dataFlag;
    }

    public void setDataFlag(Integer dataFlag) {
        this.dataFlag = dataFlag;
    }
}
