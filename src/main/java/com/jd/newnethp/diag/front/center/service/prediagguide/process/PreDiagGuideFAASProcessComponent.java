package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.commoncomponent.AbstractFAASCommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 预问诊虚拟组件
 * @author zhangkai317
 * @date 2023年02月02日
 */
@Component(PreDiagGuideFAASProcessComponent.NAME)
public class PreDiagGuideFAASProcessComponent extends AbstractFAASCommonComponentExecute<PreDiagGuideContext> {

    public static final String NAME = "preDiagGuideFAASProcessComponent";

    private static final Logger logger = LoggerFactory.getLogger(PreDiagGuideFAASProcessComponent.class);


    @Override
    protected VegaEngineRequest getVegaEngineRequest(PreDiagGuideContext preDiagGuideContext, ComponentExecuteParam componentExecuteParam) {
        PreDiagGuideBaseParam param = PreDiagGuideBaseParam.builder()
                .contextParam(preDiagGuideContext.getContextParam())
                .paramMap(preDiagGuideContext.getParamMap())
                .userPin(preDiagGuideContext.getUserPin())
                .scene(preDiagGuideContext.getScene())
                .build();
        Map<String, Object> executeParam = componentExecuteParam.getExecuteParam();
        JSONObject nodeConfig = null;
        if(MapUtils.isNotEmpty(executeParam)){
            nodeConfig = (JSONObject) executeParam.get(PreDiagGuideConstant.COMPONENT_CONFIG);
        }
        return new VegaEngineRequest.Builder()
                .scriptId(componentExecuteParam.getFunctionId())
                .addVariable("userPin",preDiagGuideContext.getUserPin())
                .addVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY, param)
                .addVariable(PreDiagGuideConstant.FAAS_EXECUTE_PARAM_KEY,componentExecuteParam)
                .addVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY,nodeConfig)
                .build();
    }

    @Override
    public void virtualExecute(PreDiagGuideContext preDiagGuideContext, ComponentExecuteParam componentExecuteParam,Object faasResult) {
        logger.info("预问诊FAAS流程组件运行结果,组件名:{},functionId:{},processData:{}",name(),componentExecuteParam.getFunctionId(),JsonUtil.toJSONString(faasResult));
        if(Objects.isNull(faasResult)){
            return;
        }
        preDiagGuideContext.putPreDiagGuideProcess((ProcessComponentModel) faasResult);
    }

    @Override
    public String id() {
        return "preDiag_virtual_process";
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public String desc() {
        return "预问诊faas流程组件";
    }

    @Override
    public BusinessModuleEnum businessModule() {
        return BusinessModuleEnum.PRE_DIAG;
    }
}
