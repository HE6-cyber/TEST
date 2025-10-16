package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.cjgexpress.utils.StringUtils;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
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

/**
 * 康康场景专用预问诊步骤能力
 */
public class preDiagKangKangAutomationProcessAbility extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding){

        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        List<String> process = null;
        String diseaseDesc = null;
        try {
            diseaseDesc = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DEFAULT_DISEASE_DESC, String.class);
            logger.info("preDiagKangKangAutomationProcessAbility->run->diseaseDesc:{}", diseaseDesc);
        }catch (Exception e){
        }
        IntHosPatientInfoDTO intHosPatientInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, IntHosPatientInfoDTO.class);
        logger.info("preDiagKangKangAutomationProcessAbility->diseaseDesc={},intHosPatientInfoDTO", diseaseDesc, JsonUtil.toJSONString(intHosPatientInfoDTO));
        Map drugInfoMap = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DRUG_INFO_MAP, Map.class);
        logger.info("preDiagKangKangAutomationProcessAbility->drugInfoMap={}",JsonUtil.toJSONString(drugInfoMap));
        if (Objects.nonNull(intHosPatientInfoDTO) && StringUtils.isNotEmpty(diseaseDesc)){
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptom",
                    "aiUploadImg",
                    "autoSelectPatient",
                    "addDiagRecordRemind",
                    "psychiatryDepartmentRemind",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }else if(Objects.nonNull(intHosPatientInfoDTO)){
            process = Lists.newArrayList(
                    "greeting",
                    "symptom",
                    "autoSelectPatient",
                    "addDiagRecordRemind",
                    "psychiatryDepartmentRemind",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }else if(Objects.nonNull(diseaseDesc)){
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptom",
                    "selectPatient",
                    "addDiagRecordRemind",
                    "psychiatryDepartmentRemind",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        }else {
            process = Lists.newArrayList(
                    "greeting",
                    "symptom",
                    "aiUploadImg",
                    "selectPatient",
                    "addDiagRecordRemind",
                    "psychiatryDepartmentRemind",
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
