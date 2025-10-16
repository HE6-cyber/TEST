package com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig;

import java.util.List;

/**
 * 问诊单列表按钮基础配置
 * author zhangshaodi
 *
 * @date 2023/7/19 14:53
 */
public class ButtonBaseConfig {
    /**
     * 按钮标识
     */
    private String code;
    /**
     * 按钮名称
     */
    private String desc;
    /**
     * 排序，值越小越靠前
     */
    private Integer sort;
    /**
     * 获取按钮跳转地址的bean
     */
    private String beanName;
    /**
     * 校验规则
     */
    private List<String> checkRule;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getBeanName() {
        return beanName;
    }

    public void setBeanName(String beanName) {
        this.beanName = beanName;
    }

    public List<String> getCheckRule() {
        return checkRule;
    }

    public void setCheckRule(List<String> checkRule) {
        this.checkRule = checkRule;
    }
}
