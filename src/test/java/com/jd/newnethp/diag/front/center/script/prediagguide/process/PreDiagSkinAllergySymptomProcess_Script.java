package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Objects;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagSkinAllergySymptomProcess_Script extends SingletonScript {

    @Override
    public Object run(Binding binding){
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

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
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();

        processComponentModel.putAllExtendData(extendData);
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (adviceAssociateDTO == null) {
            return processComponentModel;
        }else{
            Boolean guessAsk = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Boolean.class);
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Objects.equals(guessAsk,Boolean.TRUE) ? Boolean.TRUE.toString() : Boolean.FALSE.toString());
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, String.class));
        }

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