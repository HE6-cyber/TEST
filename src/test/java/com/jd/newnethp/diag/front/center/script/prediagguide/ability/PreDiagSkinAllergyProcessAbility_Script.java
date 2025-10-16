package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

public class PreDiagSkinAllergyProcessAbility_Script extends Script {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object run(){
        Binding binding = this.getBinding();
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        // 问诊单
        DiagInfoDTO diagInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,DiagInfoDTO.class);

        UserBeneficialDTO userBeneficialDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.USER_BENEFICIAL,UserBeneficialDTO.class);
        // 患者档案
        IntHosPatientInfoDTO intHosPatientInfoDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT,IntHosPatientInfoDTO.class);
        List<String> process = Lists.newArrayList(
                "aiUploadImg",
                "greeting",
                "symptom",
                "selectPatient",
                "protocolZhiqingSysMsg",
                "recommendService");

        if(Objects.nonNull(intHosPatientInfoDTO) && Objects.nonNull(diagInfoDTO)){
            process = Lists.newArrayList(
                    "aiUploadImg",
                    "greeting",
                    "autosymptom",
                    "autoSelectPatient",
                    "protocolZhiqingSysMsg",
                    "recommendService");
            //替换步骤
        }else if(Objects.isNull(intHosPatientInfoDTO) && Objects.nonNull(diagInfoDTO)){
            process = Lists.newArrayList(
                    "aiUploadImg",
                    "greeting",
                    "autosymptom",
                    "selectPatient",
                    "protocolZhiqingSysMsg",
                    "recommendService");
        }
        if(Objects.nonNull(userBeneficialDTO)){
            abilityMap.put("isSuiXinWenFree",true);
        }

        if(CollectionUtil.isNotEmpty(process)){
            abilityMap.put("process",process);
            return abilityMap;
        }
        return null;
    }
}
