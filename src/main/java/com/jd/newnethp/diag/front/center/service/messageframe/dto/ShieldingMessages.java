package com.jd.newnethp.diag.front.center.service.messageframe.dto;

/**
 * 根据业务屏蔽消息
 *
 * @author wuzhibiao
 * @date 2020-12-15 17:41
 */
public class ShieldingMessages {
    /**
     * 类名 this.getClass().getName()方法返回结果
     */
    private String className;

    /**
     * 租户类型 {@link com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum}
     */
    private String tenantType;
    /**
     * ducc配置中json第二级key值
     */
    private String tenantTypeKey;

    private String userPin;

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getTenantType() {
        return tenantType;
    }

    public void setTenantType(String tenantType) {
        this.tenantType = tenantType;
    }

    public String getTenantTypeKey() {
        return tenantTypeKey;
    }

    public void setTenantTypeKey(String tenantTypeKey) {
        this.tenantTypeKey = tenantTypeKey;
    }

    @Override
    public String toString() {
        return "ShieldingMessages{" +
                "className='" + className + '\'' +
                ", tenantType='" + tenantType + '\'' +
                '}';
    }
}
