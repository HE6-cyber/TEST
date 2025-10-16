package com.jd.newnethp.diag.front.center.service.commoncomponent;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontQuotaConstants;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.vega.core.VegaEngine;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * faas抽象实现
 * @param <T>
 */
public abstract class AbstractFAASCommonComponentExecute<T extends ComponentBaseContext> implements CommonComponentAttribute,CommonComponentBusinessModule,CommonComponentExecute<T> {

    private static final Logger logger = LoggerFactory.getLogger(AbstractFAASCommonComponentExecute.class);
    @Autowired
    private VegaEngine vegaEngine;

    @Autowired
    private Map<String,CommonComponentConfigHandel> commonComponentConfigHandelMap;

    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    protected AbstractFAASCommonComponentExecute() {
    }

    @Override
    public void execute(T componentBaseContext, ComponentExecuteParam componentExecuteParam) {
        try{
            VegaEngineRequest vegaRequest = getVegaEngineRequest(componentBaseContext,componentExecuteParam);
            Object evaluate = getVegaEngine().evaluate(vegaRequest);
            virtualExecute(componentBaseContext,componentExecuteParam,evaluate);
        } catch (Throwable e){
            Map data = Maps.newHashMap();
            data.put("module",businessModule().getBusinessModuleDesc());
            data.put("componentType","vega");
            data.put("scene",componentBaseContext.getScene());
            data.put("componentName",componentExecuteParam.getFunctionId());
            data.put("errorMsg",e.getMessage());
            monitor.infoBusiness(BusiTagMonitor.builder()
                    .businessData(data)
                    .level("2")
                    .userPin(componentBaseContext.getUserPin())
                    .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_COMPONENT_EXCUTE_ERROR)
                    .build());
            logger.error("FAAS组件执行错误-->pin:{},module:{},scene:{},id:{},name:{},desc:{},functionId:{}",componentBaseContext.getUserPin(),businessModule(),componentBaseContext.getScene(),id(),name(),desc(),componentExecuteParam.getFunctionId(),e);
            CommonComponentConfigHandel commonComponentConfigHandel = commonComponentConfigHandelMap.get(CommonComponentConfigHandel.INFO_PREFIX+businessModule().getBusinessModule());
            if(Objects.isNull(commonComponentConfigHandel)){
                commonComponentConfigHandel = commonComponentConfigHandelMap.get(CommonComponentConfigHandel.INFO_PREFIX+CommonComponentConfigHandleImpl.DEFAULT);
            }
            boolean ignoreVegaComponentAlarm = commonComponentConfigHandel.isIgnoreComponentAlarm(businessModule().getBusinessModule(),componentBaseContext.getScene(),componentExecuteParam.getFunctionId());
            if(!ignoreVegaComponentAlarm){
                Profiler.businessAlarm(UmpCustomKeyConstant.COMMON_ABSTRACT_VEGA_COMPONENT_ERROR, String.format("通用组件异常-【vega】, pin=%s, logId=[%s], 业务模块=%s, 场景=%s, 组件id:%s, 组件名称:%s, 组件描述:%s, functionId:【%s】 error=%s",
                        componentBaseContext.getUserPin(), MDC.get(SystemConstant.RX_LOGID),businessModule().getBusinessModule()+"-"+businessModule().getBusinessModuleDesc(),
                        componentBaseContext.getScene(),id(),name(),desc(),componentExecuteParam.getFunctionId(),e));
            }
            BusinessException businessException = getBusinessException(e);
            if(Objects.nonNull(businessException)){
                throw businessException;
            }
            throw e;
        }
    }

    protected abstract void virtualExecute(T componentBaseContext, ComponentExecuteParam componentExecuteParam,Object faasResult);

    @Override
    public ComponentType componentType() {
        return ComponentType.VIRTUAL_COMPONENT;
    }

    protected VegaEngineRequest getVegaEngineRequest(T componentBaseContext, ComponentExecuteParam componentExecuteParam){
        return new VegaEngineRequest.Builder()
                .scriptId(componentExecuteParam.getFunctionId())
                .addVariable("context", componentBaseContext)
                .addVariable("executeParam",componentExecuteParam)
                .build();
    }

    protected VegaEngine getVegaEngine(){
        return vegaEngine;
    }

    /**
     * 获取 业务异常
     * @param throwable
     * @return
     */
    private BusinessException getBusinessException(Throwable throwable){
        if(Objects.isNull(throwable)){
            return null;
        }
        if(throwable instanceof BusinessException){
            return (BusinessException)throwable;
        }else{
            return getBusinessException(throwable.getCause());
        }
    }

}
