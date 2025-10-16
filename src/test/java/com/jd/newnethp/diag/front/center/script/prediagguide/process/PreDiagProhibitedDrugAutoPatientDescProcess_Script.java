package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import groovy.lang.Script;

import java.util.concurrent.ConcurrentMap;

/**
 * 自动主诉
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagProhibitedDrugAutoPatientDescProcess_Script extends SingletonScript {

    @Override
    public Object run(Binding binding){
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        // 流程反参
        String genericName = preDiagGuideContext.findParamVal("genericName", String.class);
        ProcessComponentModel componentModel = ProcessComponentModel.builder()
                .action(nodeConfig.getString("action"))
                .build();
        ConcurrentMap<String,Object> extendData = nodeConfig.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        extendData.put("content","医生您好，我想购买"+genericName);
        componentModel.putAllExtendData(extendData);
        return componentModel;
    }
}
