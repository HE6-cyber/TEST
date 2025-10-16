package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.commoncenter.safelog.Logger;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 药品咨询的预问诊流程组装能力组件
 * @author liliting1
 * @date 2023-08-18 14:57
 */
public class PreDiagDrugConsultProcessAbility_Script extends SingletonScript {
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Object run(Binding binding) {
        boolean guessSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.INQUIRYGUIDESCENE55_GUESS_SWITCH , false);
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        Map drugInfoMap = preDiagGuideContext.findContextVal(PreDiagGuideConstant.DRUG_INFO_MAP, Map.class);
        List<String> process = null;
        if(Objects.isNull(drugInfoMap) || drugInfoMap.isEmpty()){
            process = Lists.newArrayList(
                    "consultDrugInfo","nonIndication", "guessAskProcess");
            if(!guessSwitch){
                process = Lists.newArrayList(
                        "consultDrugInfo","nonIndication");
            }
            abilityMap.put("process", process);
            return abilityMap;
        }
        //主治功能
        Object indications = drugInfoMap.get("indications");
        //用法用量
        Object dosageAdministration = drugInfoMap.get("dosageAdministration");

        if (Objects.isNull(indications) || Objects.isNull(dosageAdministration)){
            process = Lists.newArrayList(
                    "consultDrugInfo","nonIndication","guessAskProcess");
            if(!guessSwitch){
                process = Lists.newArrayList(
                        "consultDrugInfo","nonIndication");
            }
            abilityMap.put("process", process);
            return abilityMap;
        }
        Logger.info("PreDiagDrugConsultProcessAbility_Script->run,adviceAssociateDTO={},drugInfoMap={}", JsonUtil.toJSONString(adviceAssociateDTO),JsonUtil.toJSONString(drugInfoMap));
        // 没有命中非医 且没有药品说明
        if (Objects.isNull(adviceAssociateDTO) && Objects.isNull(indications)) {
            process = Lists.newArrayList(
                    "consultDrugInfo",
                    "nonIndication");
            abilityMap.put("process", process);
            return abilityMap;
        }
        //·
        if (Objects.isNull(adviceAssociateDTO)) {
            process = Lists.newArrayList(
                    "consultDrugInfo",
                    "otherQuestion");
            abilityMap.put("process", process);
            return abilityMap;
        }

        //免费
        if (Objects.equals(adviceAssociateDTO.getPayType(), 0)) {
            process = Lists.newArrayList(
                    "consultDrugInfo",
                    "guessAskProcess",
                    "symptom",
                    "protocolZhiqingSysMsg",
                    "feiyiLoadInquiry");
        }else {
            // 收费  "otherQuestion",
            process = Lists.newArrayList(
                    "consultDrugInfo",
                    "guessAskProcess",
                    "symptom",
                    "protocolZhiqingSysMsg",
                    "recommendService",
                    "feiyiNoInquiry"
            );

        }
        if(!guessSwitch){
            process.remove("guessAskProcess");
        }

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