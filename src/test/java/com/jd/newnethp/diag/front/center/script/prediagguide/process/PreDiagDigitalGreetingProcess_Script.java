package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

public class PreDiagDigitalGreetingProcess_Script extends SingletonScript {

    @Autowired
    private ContentReplacementUtil contentReplacementUtil;

    @Override
    public Object run(Binding binding) {
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, DoctorInfoDetailClientDTO.class);
        if(Objects.isNull(doctorInfoDetailClientDTO)){
            return null;
        }
        String queryWord = preDiagGuideContext.findParamVal("queryWord", String.class);
        Map<String, Object> textEnvMap = Maps.newHashMap();
        textEnvMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO,doctorInfoDetailClientDTO);
        ProfessionInfoClientDTO professionInfoClient = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, ProfessionInfoClientDTO.class);
        textEnvMap.put("professionInfo",professionInfoClient);
        Boolean hasDoingService = preDiagGuideContext.findContextVal(PreDiagGuideConstant.HAS_DOING_SERVICE, Boolean.class);
        Boolean cannotSubmitRepeatOrder = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CANNOT_SUBMIT_REPEAT_ORDER, Boolean.class);
        Long recentDiag = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DOCTOR_PATIENT_RECENT_DIAG, Long.class);
        String greetingText = null;
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        if (hasDoingService != null && hasDoingService) {
            if (cannotSubmitRepeatOrder != null && cannotSubmitRepeatOrder) {
                greetingText = attrConfig.getString(PreDiagGuideConstant.CANNOT_ORDER);
            } else {
                greetingText = attrConfig.getString(PreDiagGuideConstant.CAN_ORDER);
            }
        } else if (recentDiag == null && StringUtil.isEmpty(queryWord)) {
            //无最新单且没有query词
            greetingText = attrConfig.getString(PreDiagGuideConstant.NO_RECENT_DIAG);
        } else {
            extendData.put("queryPrompt", 1);
        }
        String text = contentReplacementUtil.getContentByScript(textEnvMap,greetingText);

        //最新单
        ProcessComponentModel build = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        if (recentDiag != null) {
            extendData.put("diagId", recentDiag);
        }
        build.putAllExtendData(extendData);
        return build;
    }

    protected JSONObject getAttrConfig(JSONObject config) {
        if (config == null) {
            return new JSONObject();
        }
        return config.getJSONObject(PreDiagGuideConstant.PROCESS_ATTR);
    }

    private String  getAction(JSONObject config) {
        if (config == null) {
            return "";
        }
        return config.getString(PreDiagGuideConstant.ACTION);
    }
}
