package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import groovy.lang.Script;

import java.util.Map;
import java.util.Objects;

/**
 * @author zhangkai317
 * @date 2023-02-09 14:57
 */
public class PreDiagDefaultGreetingProcess_Script extends SingletonScript {

    /**
     * 是plus 有权益次数
     */
    private static final String PLUS_HAVE_COUNT = "plusHaveCount";
    /**
     * 是plus 没有权益次数
     */
    private static final String PLUS_NON_COUNT = "plusNonCount";
    /**
     * 新人
     */
    private static final String NEW_USER = "newUser";
    /**
     * 默认身份
     */
    private static final String DEFAULT_TEXT = "default";

    @Override
    public Object run(Binding binding) {
        // 上下文参数
        PreDiagGuideBaseParam preDiagGuideContext= (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY);
        // 配置参数
        JSONObject nodeConfig = (JSONObject) binding.getVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY);

        String action = getAction(nodeConfig);
        JSONObject attrConfig = getAttrConfig(nodeConfig);
        Boolean isNewUser = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON, Boolean.class);
        Boolean isPlus = preDiagGuideContext.findContextVal(PreDiagGuideConstant.IS_PLUS, Boolean.class);
        UserBeneficialDTO plusInfo = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);

        String text = null;
        String uploadImgStatus = preDiagGuideContext.findParamVal("uploadImgStatus", String.class);
        if(Objects.equals(uploadImgStatus,"2") || Objects.equals(uploadImgStatus,"1")){
            text = attrConfig.getString("skin");
        }else{
            if(Objects.nonNull(plusInfo) && Objects.equals(isPlus,Boolean.TRUE)){
                // 是plus 有次数
                String plusHaveCountText = attrConfig.getString(PLUS_HAVE_COUNT);
                Map<String, Object> tmpMap = Maps.newHashMap();
                tmpMap.put(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL,plusInfo);
                text = (String) AviatorEvaluator.execute(plusHaveCountText,tmpMap, true);
            }else if(Objects.equals(isNewUser,Boolean.TRUE)){
                // 是新人
                text = attrConfig.getString(NEW_USER);
            }else if (Objects.equals(isPlus,Boolean.TRUE)){
                // 是plus
                text = attrConfig.getString(PLUS_NON_COUNT);
            }else{
                // 啥也没有
                text = attrConfig.getString(DEFAULT_TEXT);
            }
        }
        ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                .action(action)
                .text(text)
                .build();
        JSONObject extendData = nodeConfig.getJSONObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA);
        processComponentModel.putAllExtendData(extendData);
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