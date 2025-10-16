package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.paramprocessor;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.commoncomponent.AbstractFAASCommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorConstant;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorContext;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SubmitOrderCardParamProcessorVegaComponent extends AbstractFAASCommonComponentExecute<SubmitOrderCardParamProcessorContext> {

    private static final Logger logger = LoggerFactory.getLogger(SubmitOrderCardParamProcessorVegaComponent.class);

    private static final String NAME= "submitOrderCardParamProcessorVegaComponent";

    @Override
    protected VegaEngineRequest getVegaEngineRequest(SubmitOrderCardParamProcessorContext componentBaseContext, ComponentExecuteParam componentExecuteParam) {
        logger.info("提单卡片入参处理器vega组件-->组件名:{},functionId:{},组件描述:{}",name(),componentExecuteParam.getFunctionId(),desc());
        Map<String, Object> executeParam = componentExecuteParam.getExecuteParam();
        JSONObject nodeConfig = null;
        if(MapUtils.isNotEmpty(executeParam)){
            nodeConfig = (JSONObject) executeParam.get("config");
        }
        return new VegaEngineRequest.Builder()
                .scriptId(componentExecuteParam.getFunctionId())
                .addVariable(SubmitOrderCardParamProcessorConstant.CONTEXT_PARAM_KEY, componentBaseContext)
                .addVariable(SubmitOrderCardParamProcessorConstant.VEGA_CONFIG_PARAM_KEY,nodeConfig)
                .build();
    }

    @Override
    protected void virtualExecute(SubmitOrderCardParamProcessorContext componentBaseContext, ComponentExecuteParam componentExecuteParam, Object faasResult) {

    }

    @Override
    public String id() {
        return "submit_order_card_param_processor_1";
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public String desc() {
        return "提单卡入参处理器组件vega实现";
    }

    @Override
    public BusinessModuleEnum businessModule() {
        return BusinessModuleEnum.SUBMIT_ORDER_CARD_PARAM_PROCESSOR;
    }
}
