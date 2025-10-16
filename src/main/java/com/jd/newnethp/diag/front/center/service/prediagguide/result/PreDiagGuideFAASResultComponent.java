package com.jd.newnethp.diag.front.center.service.prediagguide.result;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.commoncomponent.AbstractFAASCommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 预问诊虚拟组件
 * @author zhangkai317
 * @date 2023年02月02日
 */
@Component(PreDiagGuideFAASResultComponent.NAME)
public class PreDiagGuideFAASResultComponent extends AbstractFAASCommonComponentExecute<PreDiagGuideContext> {

    public static final String NAME = "preDiagGuideFAASResultComponent";

    private static final Logger logger = LoggerFactory.getLogger(PreDiagGuideFAASResultComponent.class);


    @Override
    protected VegaEngineRequest getVegaEngineRequest(PreDiagGuideContext componentBaseContext, ComponentExecuteParam componentExecuteParam) {
        logger.info("预问诊FAAS反参转换组件开始执行-->组件名:{},functionId:{},组件描述:{}",name(),componentExecuteParam.getFunctionId(),desc());
        Map<String, Object> executeParam = componentExecuteParam.getExecuteParam();
        JSONObject nodeConfig = null;
        if(MapUtils.isNotEmpty(executeParam)){
            nodeConfig = (JSONObject) executeParam.get(PreDiagGuideConstant.COMPONENT_CONFIG);
        }
        return new VegaEngineRequest.Builder()
                .scriptId(componentExecuteParam.getFunctionId())
                .addVariable(PreDiagGuideConstant.FAAS_RESULT_CONTEXT_KEY, componentBaseContext)
                .addVariable(PreDiagGuideConstant.FAAS_EXECUTE_PARAM_KEY,componentExecuteParam)
                .addVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY,nodeConfig)
                .build();
    }

    @Override
    public void virtualExecute(PreDiagGuideContext preDiagGuideContext, ComponentExecuteParam componentExecuteParam,Object faasResult) {
    }

    @Override
    public String id() {
        return "preDiag_virtual_result";
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public String desc() {
        return "预问诊faas反参组件";
    }

    @Override
    public BusinessModuleEnum businessModule() {
        return BusinessModuleEnum.PRE_DIAG;
    }
}
