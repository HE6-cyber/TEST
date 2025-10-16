package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

public class PreDiagBeneficialProcessAbility_Script extends Script {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object run(){
        Binding binding = this.getBinding();
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        List<Long> deptCodeList = preDiagGuideContext.findContextVal(PreDiagGuideConstant.BENEFICIAL_DEPARTMENT_LIST, List.class);
        List<String> process = null;
        if(CollectionUtil.isEmpty(deptCodeList)){
            process = Lists.newArrayList(
                    "greeting",
                    "symptom",
                    "selectPatient",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }else {
            process = Lists.newArrayList(
                    "beneficialBindDepTip",
                    "greeting",
                    "symptom",
                    "selectPatient",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
//                    "reminderToPay",
                    "recommendService");
        }
//        UserBeneficialDTO userBeneficialDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.USER_BENEFICIAL, UserBeneficialDTO.class);
//        if(Objects.nonNull(userBeneficialDTO)){
//            abilityMap.put("cardBusinessScene",168);
//        }else{
//            abilityMap.put("cardBusinessScene",169);
//        }
        if(CollectionUtil.isNotEmpty(process)){
            abilityMap.put("process",process);
            return abilityMap;
        }
        return null;
    }
}
