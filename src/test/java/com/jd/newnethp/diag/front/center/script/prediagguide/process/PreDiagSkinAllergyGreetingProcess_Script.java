package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Objects;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagSkinAllergyGreetingProcess_Script extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);

        String text = nodeConfig.getString("text");
        String uploadImgStatus = preDiagGuideContext.findParamVal("uploadImgStatus", String.class);
        if(Objects.equals(uploadImgStatus,"1")){
            text = attrConfig.getString("success");
        }else if(Objects.equals(uploadImgStatus,"2")){
            text = attrConfig.getString("fail");
        }
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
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