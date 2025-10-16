package com.jd.newnethp.diag.front.center.prediagfaas;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import groovy.lang.Binding;
import groovy.lang.Script;

import java.util.concurrent.ConcurrentMap;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagAbilityTemplate_Script extends Script {

    @Override
    public Object run(){
        Binding binding = this.getBinding();
        // userPin
        String userPin = (String) binding.getVariable("userPin");
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        // 执行参数
        ComponentExecuteParam componentExecuteParam= (ComponentExecuteParam) binding.getVariable(PreDiagGuideConstant.FAAS_EXECUTE_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        // 能力反参
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();

        return abilityMap;
    }
}