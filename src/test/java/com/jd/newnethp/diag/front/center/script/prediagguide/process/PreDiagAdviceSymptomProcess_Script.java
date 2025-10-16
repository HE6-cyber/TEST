package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import groovy.lang.Binding;
import groovy.lang.Script;

import java.util.Objects;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagAdviceSymptomProcess_Script extends Script {
    @Override
    public Object run(){
        Binding binding = this.getBinding();
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(nodeConfig.getString(PreDiagGuideConstant.TEXT))
                .build();
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);

        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (Objects.nonNull(adviceAssociateDTO)) {
            Boolean guessAsk = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Boolean.class);
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Objects.equals(guessAsk,Boolean.TRUE) ? Boolean.TRUE.toString() : Boolean.FALSE.toString());
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, String.class));
        }
        processComponentModel.putAllExtendData(extendData);
        return processComponentModel;
    }

    private String  getAction(JSONObject config) {
        if (config == null) {
            return "";
        }
        return config.getString(PreDiagGuideConstant.ACTION);
    }
}