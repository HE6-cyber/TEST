package com.jd.newnethp.diag.front.center.service.prediagguide.domain;

public enum PreDiagComponentModuleEnum {
    CHECK("check","checkComponent","校验组件"),
    INIT("init",null,"数据初始化组件"),
    PROCESS("process","processComponents","流程组件"),
    ABILITY("ability","abilityComponents","能力组件"),
    RESULT("resultHandle","resultHandleComponents","结果处理组件"),
    ;

    private String module;

    private String configKey;

    private String desc;

    PreDiagComponentModuleEnum(String module,String configKey, String desc) {
        this.module = module;
        this.configKey = configKey;
        this.desc = desc;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getConfigKey() {
        return configKey;
    }

    public void setConfigKey(String configKey) {
        this.configKey = configKey;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
