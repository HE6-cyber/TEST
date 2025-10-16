package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

public class PreDiagAutomationProcessAbility4Seo extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(PreDiagAutomationProcessAbility4Seo.class);

    @Override
    public Object run(Binding binding) {
        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        List<String> process = null;
        String diseaseDesc = null;
        try {
            Map map = preDiagGuideContext.findContextVal("originalParam", Map.class);
            if (Objects.nonNull(map)) {
                diseaseDesc = (String) map.get("urlDiseaseDesc");
            }
        } catch (Exception e) {
            // 异常无需处理
        }
        logger.info("preDiagAutomationProcessAbility4Seo->diseaseDesc={}", diseaseDesc);
        if (StringUtil.isNotBlank(diseaseDesc)) {
            process = Lists.newArrayList(
                    "greeting",
                    "autosymptom",
                    "selectPatient",
                    "addDiagRecordRemind",
                    "psychiatryDepartmentRemind",
                    "protocolZhiqingSysMsg",
                    "selectDepartment",
                    "recommendService");
        } else {
            process = Lists.newArrayList(
                    "greeting",
                    "symptom",
                    "selectPatient",
                    "addDiagRecordRemind",
                    "psychiatryDepartmentRemind",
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
