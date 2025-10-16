package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

public class PreDiagDigitalSymptomProcess_Script  extends SingletonScript {

    @Autowired
    private ContentReplacementUtil contentReplacementUtil;


    @Override
    public Object run(Binding binding) {
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        ProfessionInfoClientDTO professionInfoClient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, ProfessionInfoClientDTO.class);
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        if(MapUtils.isEmpty(extendData)){
            extendData = new JSONObject();
        }
        String example = attrConfig.getString("example");
        if (professionInfoClient != null) {
            Map<String, Object> textEnvMap = Maps.newHashMap();
            textEnvMap.put("professionInfo",professionInfoClient);
            String contentByScript = contentReplacementUtil.getContentByScript(textEnvMap, example);
            extendData.put("example", contentByScript);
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
