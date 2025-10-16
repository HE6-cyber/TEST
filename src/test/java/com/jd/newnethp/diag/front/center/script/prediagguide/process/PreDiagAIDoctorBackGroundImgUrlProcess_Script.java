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
 * 数字人预问诊头图处理
 * @author zhangkai317
 * @date 2025年04月24日
 */
public class PreDiagAIDoctorBackGroundImgUrlProcess_Script extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        String text = null;
        Boolean isDay = preDiagGuideContext.findContextVal(PreDiagGuideConstant.IS_DAY, Boolean.class);
        if(Objects.equals(isDay,Boolean.FALSE)){
            text = attrConfig.getString("nightBackgroundUrl");
        }else{
            text = attrConfig.getString("dayBackgroundUrl");
        }
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        if(MapUtils.isNotEmpty(extendData)){
            processComponentModel.putAllExtendData(extendData);
        }
//        processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE_DYNAMIC_INFO, 1);

        // 跑马灯配置
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if(Objects.nonNull(adviceAssociateDTO)){
            Integer dynamicInfo =  adviceAssociateDTO.getDynamicInfo();
            processComponentModel.putExtendData(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE_DYNAMIC_INFO, Objects.isNull(dynamicInfo) ? 1 : dynamicInfo);
        }
        return  processComponentModel;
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