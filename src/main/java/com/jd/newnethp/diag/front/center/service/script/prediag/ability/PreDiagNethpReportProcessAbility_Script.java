package com.jd.newnethp.diag.front.center.service.script.prediag.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;
import groovy.lang.Script;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * guoyi
 * 健康体检报告解读
 * url传入reportId 和 pid
 */
public class PreDiagNethpReportProcessAbility_Script extends Script {

    @Override
    public Object run() {
        Binding binding = this.getBinding();
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (Objects.isNull(adviceAssociateDTO)) {
            return null;
        }

        IntHosPatientInfoDTO intHosPatientInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, IntHosPatientInfoDTO.class);

        List<String> process = null;
        if (Objects.nonNull(intHosPatientInfoDTO)) {
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptom",
                    "autoSelectPatient",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        } else {
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptom",
                    "selectPatient",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }

        if (CollectionUtil.isNotEmpty(process)) {
            abilityMap.put("process", process);
            return abilityMap;
        }
        return null;
    }
}