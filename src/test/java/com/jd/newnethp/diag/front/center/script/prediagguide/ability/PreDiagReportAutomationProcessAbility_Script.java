package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.cjgexpress.utils.StringUtils;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 检后接极速问诊预问诊process动态配置
 */

 public class PreDiagReportAutomationProcessAbility_Script extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object run(Binding binding){
        logger.info("PreDiagReportAutomationProcessAbility_Script->binding={}",JsonUtil.toJSONString(binding));
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        logger.info("PreDiagReportAutomationProcessAbility_Script->adviceAssociateDTO={}",JsonUtil.toJSONString(adviceAssociateDTO));
        if(Objects.isNull(adviceAssociateDTO)){
            return null;
        }
        List<String> process = null;
        String diseaseDesc = null;
        diseaseDesc = preDiagGuideContext.findContextVal(PreDiagGuideConstant.PRE_DIAG_DISEASE_DESC, String.class);
        logger.info("PreDiagReportAutomationProcessAbility_Script->diseaseDesc={}",JsonUtil.toJSONString(diseaseDesc));
        IntHosPatientInfoDTO intHosPatientInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, IntHosPatientInfoDTO.class);
        //自动主诉步骤：autosymptom
        //自动患者步骤：autoSelectPatient
        // "process": [
        //          "greeting",
        //          "symptom",
        //          "aiUploadImg",
        //          "selectPatient",
        //          "offlineConsultationConfirm",
        //          "protocolZhiqingSysMsg",
        //          "selectDepartment",
        //          "recommendService"
        //        ],
        logger.info("PreDiagReportAutomationProcessAbility_Script->intHosPatientInfoDTO={}", diseaseDesc,JsonUtil.toJSONString(intHosPatientInfoDTO));

        if (Objects.nonNull(intHosPatientInfoDTO) && StringUtils.isNotEmpty(diseaseDesc)){
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptomGreeting",
                    "autosymptom",
                    "autoSelectPatient",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }else if(Objects.nonNull(intHosPatientInfoDTO)){
            process = Lists.newArrayList(
                    "greeting",
                    "symptom",
                    "autoSelectPatient",
                    "offlineConsultationConfirm",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }else if(Objects.nonNull(diseaseDesc)){
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptomGreeting",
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