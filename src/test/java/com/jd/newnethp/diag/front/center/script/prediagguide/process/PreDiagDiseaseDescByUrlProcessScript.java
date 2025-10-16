package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;

import java.util.Objects;

/**
 * 从url取主诉
 *
 * @author zhangyafeng1
 * @date 2024-11-01 19:41
 */
public class PreDiagDiseaseDescByUrlProcessScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PreDiagDiseaseDescByUrlProcessScript.class);

    @Override
    public Object run(Binding binding) {
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        String diseaseDesc = preDiagGuideContext.findParamVal("urlDiseaseDesc", String.class);

        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);

        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(attrConfig.getString(PreDiagGuideConstant.TEXT))
                .build();
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        if(StringUtil.isNotBlank(diseaseDesc)){
            extendData.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC, diseaseDesc);
        }
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;
    }

    private String getAction(JSONObject config) {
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
