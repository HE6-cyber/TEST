package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.cjgexpress.utils.StringUtils;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

public class preDiagAutomationProcessAbilityReviewInDiag extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding){

        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
//        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
//        if(Objects.isNull(adviceAssociateDTO)){
//            return null;
//        }
        List<String> process = null;
        String diseaseDesc = null;
        try {
            diseaseDesc = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DEFAULT_DISEASE_DESC, String.class);
            logger.info("preDiagAutomationProcessAbilityNew->run->diseaseDesc:{}", diseaseDesc);
        }catch (Exception e){
        }
        IntHosPatientInfoDTO intHosPatientInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, IntHosPatientInfoDTO.class);
        logger.info("PreDiagAutomationProcessAbility_Script->diseaseDesc={},intHosPatientInfoDTO={}", diseaseDesc, JsonUtil.toJSONString(intHosPatientInfoDTO));
        PatientInfoListItemDTO patientInfo = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, PatientInfoListItemDTO.class);
        logger.info("PreDiagAutomationProcessAbility_Script->patientInfo={}", JsonUtil.toJSONString(patientInfo));
        Map drugInfoMap = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DRUG_INFO_MAP, Map.class);
        logger.info("PreDiagAutomationProcessAbility_Script->drugInfoMap={}",JsonUtil.toJSONString(drugInfoMap));
        if ((Objects.nonNull(patientInfo) || Objects.nonNull(intHosPatientInfoDTO)) && StringUtils.isNotEmpty(diseaseDesc)){
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptom",
                    "autoSelectPatient",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }else if(Objects.nonNull(patientInfo) && Objects.nonNull(intHosPatientInfoDTO)){
            process = Lists.newArrayList(
                    "greeting",
                    "symptom",
                    "autoSelectPatient",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        } else if(Objects.nonNull(diseaseDesc)){
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptom",
                    "selectPatient",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }else {
            process = Lists.newArrayList(
                    "greeting",
                    "symptom",
                    "selectPatient",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }

        if(CollectionUtil.isNotEmpty(process)){
            abilityMap.put("process",process);
            return abilityMap;
        }
        return null;
    }
}
