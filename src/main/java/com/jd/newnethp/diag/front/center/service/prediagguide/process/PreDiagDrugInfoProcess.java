package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

@Component("preDiagDrugInfoProcess")
public class PreDiagDrugInfoProcess extends AbstractPreDiagGuideCodeProcessComponent{
    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_DRUG_INFO_SYMPTOM;
    }


    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        Map drugInfoMap = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.DRUG_INFO_MAP, Map.class);
        if(Objects.isNull(drugInfoMap) || drugInfoMap.isEmpty()){
            return null;
        }
        //主治功能
        Object indications = drugInfoMap.get("indications");
        //简版-主治功能
        Object indicationsBrief = drugInfoMap.get("indicationsBrief");
        //用法用量
        Object dosageAdministration = drugInfoMap.get("dosageAdministration");
        Map drugMap = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        ProcessComponentModel build = ProcessComponentModel.builder()
                .action(getAction(config))
                .text(config.getString(PreDiagGuideConstant.TEXT))
                .build();
        //没有主治功能,只显示用法用量，否则显示其他药品信息
        if (Objects.isNull(indications) && Objects.isNull(indicationsBrief)){
            if (Objects.nonNull(drugInfoMap.get("dosageAdministrationBrief"))){
                drugMap.put("dosageAdministration",drugInfoMap.get("dosageAdministrationBrief"));
            }else if(Objects.nonNull(dosageAdministration)){
                drugMap.put("dosageAdministration",dosageAdministration);
            }
            return build;
        }
        /**
         * 功能主治 indications
         * 用法用量 dosageAdministration
         * 有效期(月) shelfLife
         * 用药禁忌 contraindications
         * 储藏 storage
         * 注意事项  precautions
         * 不良反应 adverseReactions
         * 生产企业 manufacturer
         * 不良反应简版 adverseReactionsBrief、
         * 禁忌简版contraindicationsBrief、
         * 注意事项简版precautionsBrief、
         * 用法用量dosageAdministrationBrief、
         * 适应症简版indicationsBrief
         *其中 功能主治、 用法用量、用药禁忌、注意事项、不良反应 5字段有简洁版优先取简洁版本，否则取默认字段
         */
        //主治功能
        if (Objects.nonNull(indicationsBrief)){
            //如果简短的主治功能不为null 优先取简短版
            drugMap.put("indications",indicationsBrief);
        }else{
           drugMap.put("indications",indications);
        }
        if (Objects.nonNull(drugInfoMap.get("dosageAdministrationBrief"))){
            drugMap.put("dosageAdministration",drugInfoMap.get("dosageAdministrationBrief"));
        }else if(Objects.nonNull(dosageAdministration)){
            drugMap.put("dosageAdministration",dosageAdministration);
        }
        if (Objects.nonNull(drugInfoMap.get("shelfLife"))){
            drugMap.put("shelfLife",drugInfoMap.get("shelfLife")+"月");
        }
        //优先取简短的用药禁忌
        if (Objects.nonNull(drugInfoMap.get("contraindicationsBrief"))){
            drugMap.put("contraindications",drugInfoMap.get("contraindicationsBrief"));
        } else if (Objects.nonNull(drugInfoMap.get("contraindications"))){
            drugMap.put("contraindications",drugInfoMap.get("contraindications"));
        }
        if (Objects.nonNull(drugInfoMap.get("storage"))){
            drugMap.put("storage",drugInfoMap.get("storage"));
        }
        // 优先取简短的 注意事项
        if (Objects.nonNull(drugInfoMap.get("precautionsBrief"))){
            drugMap.put("precautions",drugInfoMap.get("precautionsBrief"));
        } else if (Objects.nonNull(drugInfoMap.get("precautions"))){
            drugMap.put("precautions",drugInfoMap.get("precautions"));
        }
        // 优先取简短的 不良反应
        if (Objects.nonNull(drugInfoMap.get("adverseReactionsBrief"))){
            drugMap.put("adverseReactions",drugInfoMap.get("adverseReactionsBrief"));
        }else if (Objects.nonNull(drugInfoMap.get("adverseReactions"))){
            drugMap.put("adverseReactions",drugInfoMap.get("adverseReactions"));
        }
        if (Objects.nonNull(drugInfoMap.get("manufacturer"))){
            drugMap.put("manufacturer",drugInfoMap.get("manufacturer"));
        }
        build.putAllExtendData(drugMap);
        return build;
    }

}
