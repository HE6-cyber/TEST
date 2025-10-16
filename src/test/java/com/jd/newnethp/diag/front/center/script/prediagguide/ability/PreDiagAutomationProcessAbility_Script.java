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
 * @author liliting1
 * @date 2023-09-19 14:57
 */
public class PreDiagAutomationProcessAbility_Script extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object run(Binding binding ){
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if(Objects.isNull(adviceAssociateDTO)){
            return null;
        }
        List<String> process = null;
        String diseaseDesc = null;
        try {
             diseaseDesc = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DEFAULT_DISEASE_DESC, String.class);
        }catch (Exception e){
        }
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
        logger.info("PreDiagAutomationProcessAbility_Script->diseaseDesc={},intHosPatientInfoDTO", diseaseDesc,JsonUtil.toJSONString(intHosPatientInfoDTO));

        if (Objects.nonNull(intHosPatientInfoDTO) && StringUtils.isNotEmpty(diseaseDesc)){
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptom",
                    "aiUploadImg",
                    "autoSelectPatient",
                    "offlineConsultationConfirm",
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
                    "autosymptom",
                    "offlineConsultationConfirm",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }else {
            process = Lists.newArrayList(
                    "greeting",
                    "symptom",
                    "aiUploadImg",
                    "selectPatient",
                    "offlineConsultationConfirm",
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