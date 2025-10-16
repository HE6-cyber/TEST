package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.commoncomponent.AbstractFAASCommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 预问诊虚拟组件
 * @author zhangkai317
 * @date 2023年02月02日
 */
@Component(PreDiagGuideFAASInitComponent.NAME)
public class PreDiagGuideFAASInitComponent extends AbstractFAASCommonComponentExecute<PreDiagGuideContext> {

    public static final String NAME = "preDiagGuideFAASInitComponent";

    private static final Logger logger = LoggerFactory.getLogger(PreDiagGuideFAASInitComponent.class);


    @Override
    protected VegaEngineRequest getVegaEngineRequest(PreDiagGuideContext preDiagGuideContext, ComponentExecuteParam componentExecuteParam) {
        PreDiagGuideBaseParam param = PreDiagGuideBaseParam.builder()
                .contextParam(preDiagGuideContext.getContextParam())
                .paramMap(preDiagGuideContext.getParamMap())
                .userPin(preDiagGuideContext.getUserPin())
                .scene(preDiagGuideContext.getScene())
                .build();
        return new VegaEngineRequest.Builder()
                .scriptId(componentExecuteParam.getFunctionId())
                .addVariable("userPin",preDiagGuideContext.getUserPin())
                .addVariable(PreDiagGuideConstant.FAAS_INIT_PARAM_KEY, param)
                .build();
    }

    @Override
    public void virtualExecute(PreDiagGuideContext preDiagGuideContext, ComponentExecuteParam componentExecuteParam,Object faasResult) {
        logger.info("预问诊初FAAS始化组件运行结果,组件名:{},functionId:{},initData:{}",name(),componentExecuteParam.getFunctionId(),JsonUtil.toJSONString(faasResult));
        if(Objects.isNull(faasResult)){
            return;
        }
        preDiagGuideContext.putAllContext((ConcurrentMap<String, Object>) faasResult);
    }

    @Override
    public String id() {
        return "preDiag_virtual_init";
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public String desc() {
        return "预问诊faas初始化组件";
    }

    @Override
    public BusinessModuleEnum businessModule() {
        return BusinessModuleEnum.PRE_DIAG;
    }
}
