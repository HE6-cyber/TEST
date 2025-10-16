package com.jd.newnethp.diag.front.center.prediagfaas;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import groovy.lang.Binding;
import groovy.lang.Script;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagProcessTemplate_Script extends Script {

    @Override
    public Object run(){
        Binding binding = this.getBinding();
        // userPin
        String userPin = (String) binding.getVariable("userPin");
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 执行参数
        ComponentExecuteParam componentExecuteParam= (ComponentExecuteParam) binding.getVariable(PreDiagGuideConstant.FAAS_EXECUTE_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        // 流程反参
        ProcessComponentModel processComponentModel = null;
        // todo
        return processComponentModel;
    }
}