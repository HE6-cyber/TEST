package com.jd.newnethp.diag.front.center.service.commoncomponent.dependency;

/**
 * 依赖解析 ————业务模块枚举
 * @author songyuntong1
 * @date 2023-01-09 12:47
 */
public enum BusinessModuleEnum {

    PRE_DIAG("preDiag","预问诊"),
    SUBMIT_ORDER_CARD_PARAM_PROCESSOR("submitOrderCardParamProcessor","提单卡片入参处理"),
    SUBMIT_ORDER_CARD_INIT_DATA("submitOrderCardInitData","提单卡初始化"),
    CURRENCY("currency","通用"),
    MESSAGE("message","消息"),
    PAGE_SUPPORT("pageSupport","按钮"),
    SUBMIT_ORDER("submitOrder","提单"),
    ;
    /**
     * 业务模块标识
     */
    private String businessModule;
    /**
     * 业务模块标识描述(预问诊、按钮、消息等)
     */
    private String businessModuleDesc;

    BusinessModuleEnum(String businessModule, String businessModuleDesc) {
        this.businessModule = businessModule;
        this.businessModuleDesc = businessModuleDesc;
    }

    public String getBusinessModule() {
        return businessModule;
    }

    public void setBusinessModule(String businessModule) {
        this.businessModule = businessModule;
    }

    public String getBusinessModuleDesc() {
        return businessModuleDesc;
    }

    public void setBusinessModuleDesc(String businessModuleDesc) {
        this.businessModuleDesc = businessModuleDesc;
    }
}
