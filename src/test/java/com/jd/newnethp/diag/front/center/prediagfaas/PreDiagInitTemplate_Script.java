package com.jd.newnethp.diag.front.center.prediagfaas;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import groovy.lang.Binding;
import groovy.lang.Script;

import java.util.concurrent.ConcurrentMap;

/**
 * @author
 * @date
 */
public class PreDiagInitTemplate_Script extends Script {

    @Override
    public Object run(){
        Binding binding = this.getBinding();
        // userPin
        String userPin = (String) binding.getVariable("userPin");
        // 上线文参数
        PreDiagGuideBaseParam param = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_INIT_PARAM_KEY);
        // 将初始化的数据放入contextMap
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();

        return contextMap;
    }
}