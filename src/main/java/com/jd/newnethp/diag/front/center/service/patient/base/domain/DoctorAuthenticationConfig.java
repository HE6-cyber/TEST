package com.jd.newnethp.diag.front.center.service.patient.base.domain;

/**
 * 医生认证信息配置
 *
 * @author dupenglun
 * @date 2021-08-30 10:19
 */
public class DoctorAuthenticationConfig {

    /**
     * 认证名称
     */
    private String authenticationName;

    /**
     * 认证展示内容
     */
    private String content;

    /**
     * 认证icon
     */
    private String icon;

    /**
     * 展示校验规则
     */
    private String showRule;

    /**
     * 认证类型
     */
    private String type;

    /**
     * 展示校验规则-新
     */
    private String showRuleNew;

    public String getAuthenticationName() {
        return authenticationName;
    }

    public void setAuthenticationName(String authenticationName) {
        this.authenticationName = authenticationName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getShowRule() {
        return showRule;
    }

    public void setShowRule(String showRule) {
        this.showRule = showRule;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getShowRuleNew() {
        return showRuleNew;
    }

    public void setShowRuleNew(String showRuleNew) {
        this.showRuleNew = showRuleNew;
    }
}
