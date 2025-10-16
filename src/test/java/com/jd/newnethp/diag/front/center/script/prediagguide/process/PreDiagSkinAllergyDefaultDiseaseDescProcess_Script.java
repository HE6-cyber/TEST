package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Objects;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagSkinAllergyDefaultDiseaseDescProcess_Script extends SingletonScript {

    @Override
    public Object run(Binding binding){
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        // 问诊单
        DiagInfoDTO diagInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,DiagInfoDTO.class);

        if(Objects.isNull(diagInfoDTO)){
            return null;
        }

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        String text = nodeConfig.getString("text");
        String uploadImgStatus = preDiagGuideContext.findParamVal("uploadImgStatus", String.class);
        if(Objects.equals(uploadImgStatus,"2")){
            text = attrConfig.getString("uploadFail");
        }else if(Objects.equals(uploadImgStatus,"1")){
            text = attrConfig.getString("uploadSuccess");
        }

        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        extendData.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,diagInfoDTO.getDiseaseDesc());
        extendData.put("autoNextStep",true);
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(text)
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