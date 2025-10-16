package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import groovy.lang.Script;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @author liliting1
 * @date 2023-08-24 14:57
 */
public class PreDiagMedicalReportProcessAbility_Script extends SingletonScript {



    @Override
    public Object run(Binding binding){
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if(Objects.isNull(adviceAssociateDTO)){
            return null;
        }
        List<String> process = null;
        process = Lists.newArrayList(
                            "greeting",
                            "medicialReportDiseaseDesc",
                            "triageDepartment",
                            "defaultPatient",
                            "recommendService");

        if(CollectionUtil.isNotEmpty(process)){
            // 有头图不展示引导语
            if(StringUtil.isNotBlank(adviceAssociateDTO.getIntroduceCardUrl())){
                process.remove("greeting");
            }
            abilityMap.put("process",process);
            return abilityMap;
        }
        return null;
    }
}