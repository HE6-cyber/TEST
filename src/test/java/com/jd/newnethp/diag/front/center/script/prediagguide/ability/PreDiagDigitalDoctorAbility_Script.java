package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

public class PreDiagDigitalDoctorAbility_Script extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideBaseParam= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);
        Boolean hasDoingService = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.HAS_DOING_SERVICE, Boolean.class);
        Boolean cannotSubmitOrder = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CANNOT_SUBMIT_REPEAT_ORDER, Boolean.class);
        if (MapUtils.isNotEmpty(nodeConfig)){
            JSONObject ability = nodeConfig.getJSONObject(PreDiagGuideConstant.ABILITY);
            //能提单才露出输入框
            if (cannotSubmitOrder == null || !cannotSubmitOrder) {
                ability.put("showInput", true);
            } else {
                ability.put("showInput", false);
            }
            abilityMap.putAll(ability);
        }
        List<String> process = Lists.newArrayList();
        process.add("greeting");
        //没有进行中的服务，展示医生介绍步骤
        if (hasDoingService == null || !hasDoingService) {
            process.add("doctorIntroduce");
        }
        process.add("serviceTabs");

        process.add("aiSymptom");
        process.add("selectPatient");
        process.add("submitOrder");
        abilityMap.put("process",process);
        return abilityMap;
    }
}
