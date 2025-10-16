package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;


public class PreDiagDigitalServiceTabsProcess_Script extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        PreDiagGuideBaseParam preDiagGuideBaseParam= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        Boolean hasDoingService = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.HAS_DOING_SERVICE, Boolean.class);
        Boolean hideGuess = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.HIDE_GUESS_QUESTION, Boolean.class);
        String action = getAction(nodeConfig);
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        if(MapUtils.isEmpty(extendData)){
            extendData = new JSONObject();
        }
        //有进行中的服务
        if (hasDoingService != null && hasDoingService) {
            //隐藏大家在问
            extendData.put("type", 2);
        } else {
            //无进行中的服务
            //隐藏大家在问
            if (hideGuess != null && hideGuess) {
                extendData.put("type", 3);
            } else {
                extendData.put("type", 1);
            }
        }
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .build();
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;
    }

    private String  getAction(JSONObject config) {
        if (config == null) {
            return "";
        }
        return config.getString(PreDiagGuideConstant.ACTION);
    }

    private JSONObject getAttrConfig(JSONObject config) {
        if (config == null) {
            return new JSONObject();
        }
        return config.getJSONObject(PreDiagGuideConstant.PROCESS_ATTR);
    }
}
