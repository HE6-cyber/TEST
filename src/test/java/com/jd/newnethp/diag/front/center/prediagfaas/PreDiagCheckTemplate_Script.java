package com.jd.newnethp.diag.front.center.prediagfaas;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import groovy.lang.Binding;
import groovy.lang.Script;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagCheckTemplate_Script extends Script {

    @Override
    public Object run(){
        Binding binding = this.getBinding();
        // userPin
        String userPin = (String) binding.getVariable("userPin");
        // 入参
        Map<String,Object> paramMap = (Map<String,Object>) binding.getVariable(PreDiagGuideConstant.FAAS_CHECK_PARAM_KEY);
        // 上下文参数
        ConcurrentMap<String,Object> contextParam = (ConcurrentMap<String,Object>) binding.getVariable(PreDiagGuideConstant.FAAS_CHECK_CONTEXT_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        // todo
        // 无需返回值,只要check报错即可
        return null;
    }
}