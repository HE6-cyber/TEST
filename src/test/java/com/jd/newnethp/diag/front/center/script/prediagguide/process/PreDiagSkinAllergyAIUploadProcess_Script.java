package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;

import java.util.Objects;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagSkinAllergyAIUploadProcess_Script extends SingletonScript {

    @Override
    public Object run(Binding binding){
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 问诊单
        DiagInfoDTO diagInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,DiagInfoDTO.class);
        // 患者档案
        IntHosPatientInfoDTO intHosPatientInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT,IntHosPatientInfoDTO.class);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);


        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(nodeConfig.getString(PreDiagGuideConstant.TEXT))
                .build();
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);

        // 查看是否有患者档案
        if(Objects.nonNull(intHosPatientInfoDTO) && Objects.nonNull(diagInfoDTO)){
            //替换步骤
            setProcess(extendData,"uploadBtn",true,true);
            setProcess(extendData,"skipBtn",true,true);
        }else if(Objects.isNull(intHosPatientInfoDTO) && Objects.nonNull(diagInfoDTO)){
            setProcess(extendData,"uploadBtn",false,true);
            setProcess(extendData,"skipBtn",false,true);
        }

        processComponentModel.putAllExtendData(extendData);

        return processComponentModel;
    }

    private void setProcess(JSONObject extendData,String btnName,Boolean autoSelectPatient,Boolean autoSymptom) {
        JSONArray process = extendData
                .getJSONObject(btnName)
                .getJSONArray("process");
        for (int i = 0; i < process.size(); i++) {
            if(autoSelectPatient){
                if ("selectPatient".equals(process.getString(i))) {
                    process.set(i, "autoSelectPatient");
                }
            }
            if(autoSymptom){
                if ("symptom".equals(process.getString(i))) {
                    process.set(i, "autosymptom");
                }
            }
        }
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