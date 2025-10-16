package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagModicalRecordWellcomeProcess_Script extends SingletonScript {


    @Autowired
    private ContentReplacementUtil contentReplacementUtil;

    @Override
    public Object run(Binding binding){
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);

        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO, DoctorBaseInfoClientDTO.class);
        Map<String,Object> paramMap = Maps.newHashMap();
        paramMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO,doctorBaseInfoClientDTO);
        String text = contentReplacementUtil.getContentByScript(paramMap, nodeConfig.getString(PreDiagGuideConstant.TEXT));
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .role(nodeConfig.getString("role"))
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
}