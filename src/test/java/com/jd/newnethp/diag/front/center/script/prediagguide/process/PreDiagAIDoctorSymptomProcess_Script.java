package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import java.util.Objects;

/**
 * 数字人预问诊主诉处理
 * @author zhangkai317
 * @date 2025年04月24日
 */
public class PreDiagAIDoctorSymptomProcess_Script extends SingletonScript {
    @Override
    public Object run(Binding binding){
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideBaseParam= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(nodeConfig.getString(PreDiagGuideConstant.TEXT))
                .build();
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);

        processComponentModel.putAllExtendData(extendData);
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (Objects.nonNull(adviceAssociateDTO)) {
            Boolean guessAsk = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Boolean.class);
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_HAVE_GUESS_ASK, Objects.equals(guessAsk,Boolean.TRUE) ? Boolean.TRUE.toString() : Boolean.FALSE.toString());
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_GUESS_ASK_QUERY_TYPE, String.class));
        }
        Boolean isDay = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.IS_DAY, Boolean.class);

        if(MapUtils.isNotEmpty(attrConfig)){
            String videoUrl = null;
            if(Objects.equals(isDay,Boolean.FALSE)){
                videoUrl = attrConfig.getString(PreDiagGuideConstant.ATTR_NIGHT_VIDEO_URL_PREFIX);
            }else{
                videoUrl = attrConfig.getString(PreDiagGuideConstant.ATTR_DAY_VIDEO_URL_PREFIX);
            }
            if(StringUtil.isNotBlank(videoUrl)){
                processComponentModel.putExtendData(PreDiagGuideConstant.PARAM_AI_DOCTOR_VIODE_TARGET_PATH,videoUrl);
            }
        }

        return processComponentModel;
    }

    private String  getAction(JSONObject config) {
        if (config == null) {
            return "";
        }
        return config.getString(PreDiagGuideConstant.ACTION);
    }

    private JSONObject getAttrConfig(JSONObject config) {
        if (config == null) {
            return new JSONObject();
        }
        return config.getJSONObject(PreDiagGuideConstant.PROCESS_ATTR);
    }
}