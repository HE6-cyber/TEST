package com.jd.newnethp.diag.front.center.service.commoncomponent.template;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.logging.rxlog.RxLogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.constants.FrontQuotaConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.CommonComponentConfigHandel;
import com.jd.newnethp.diag.front.center.service.commoncomponent.CommonComponentConfigHandleImpl;
import com.jd.newnethp.diag.front.center.service.commoncomponent.CommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.ComponentBaseContext;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentTemplateExecuteParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.init.CommonComponentBeanInitialize;
import com.jd.newnethp.diag.front.center.service.prediagguide.config.PreDiagGuideConfigPretreatment;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 抽象模板方法-分片执行
 * @author zhangkai317
 * @date 2023年02月02日
 */
public abstract class AbstractCommonComponentAsyncExecuteTemplate<T extends ComponentBaseContext> implements CommonComponentAsyncExecuteTemplate<T>{


    private final Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private CommonComponentBeanInitialize componentBeanInitialize;

    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Autowired
    private Map<String, CommonComponentConfigHandel> commonComponentConfigHandelMap;

    @Autowired
    private PreDiagGuideConfigPretreatment preDiagGuideConfigPretreatment;

    @Override
    public void executeByConfig(ComponentTemplateExecuteParam<T> param) {

        List<Set<BeanDependencyNode>> executeBeanGroups = param.getExecuteBeanGroups();
        if(CollectionUtil.isEmpty(executeBeanGroups)){
            return;
        }
        T context = param.getComponentBaseContext();
        //初始化全部
        for(Set<BeanDependencyNode> executeBeanSet : executeBeanGroups){
            if(executeBeanSet.size()==1){
                List<BeanDependencyNode> executeBeanList = Lists.newArrayList(executeBeanSet);
                BeanDependencyNode node = executeBeanList.get(0);
                String componentKey = node.getNode()+"_"+node.getFunctionId();
                try {
                    CommonComponentExecute commonComponentExecute = componentBeanInitialize.getComponentImpl(businessModule(),node);
                    if(Objects.nonNull(commonComponentExecute)){
                        commonComponentExecute.execute(param.getComponentBaseContext(),getExecuteParam(node,param.getComponentBaseContext()));
                    }
                } catch (Throwable e){
                    Map data = Maps.newHashMap();
                    data.put("module",businessModule().getBusinessModuleDesc());
                    data.put("scene",context.getScene());
                    data.put("componentName",componentKey);
                    data.put("type","非多线程");
                    data.put("process","new");
                    data.put("errorMsg",e.getMessage());
                    monitor.infoBusiness(BusiTagMonitor.builder()
                            .classMethods("AbstractCommonComponentAsyncExecuteTemplate.executeByConfig")
                            .businessData(data)
                            .level("2")
                            .userPin(context.getUserPin())
                            .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_FRAGMENTATION_EXECUTE_ERROR)
                            .traceId(TraceUtils.getTraceId())
                            .build());
                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRAGMENTATION_EXECUTE_ERROR,
                            String.format("组件发生异常,请关注!! logId[%s], pin:[%s], 模块:[%s], 场景:[%s], 组件:[%s]", RxLogUtil.getCurrentLogid(),context.getUserPin(),
                                    context.getBusinessModuleEnum().getBusinessModule(),context.getScene(),componentKey));
                    if(e instanceof BusinessException){
                        logger.info("AbstractCommonComponentAsyncExe cuteTemplate -> executeByConfig -> single getBean error", e);
                        businessExceptionHandle(componentKey,param,(BusinessException)e);
                    }else{
                        logger.error("AbstractCommonComponentAsyncExecuteTemplate--> executeByConfig error 执行异常",e);
                        throwableHandle(componentKey,param,e);
                    }
                }
            }else{
                Map<String,CompletableFuture<Void>> futureMap = Maps.newHashMap();
                executeBeanSet.forEach(node->{
                    CommonComponentExecute commonComponentExecute = componentBeanInitialize.getComponentImpl(businessModule(),node);
                    if(Objects.nonNull(commonComponentExecute)) {
                        CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                            MDC.put(SystemConstant.RX_LOGID, param.getComponentBaseContext().getLogId());
                            MDC.put(SystemConstant.NHP_TRACE_LOGID,param.getComponentBaseContext().getNhpTraceLogId());
                            commonComponentExecute.execute(param.getComponentBaseContext(),getExecuteParam(node,param.getComponentBaseContext()));
                            return null;
                        }, PfinderContext.executorServiceWrapper(getExecutorService()));
                        completableFuture.exceptionally((e)->{
                            logger.info("AbstractCommonComponentAsyncExecuteTemplate--> executeByConfig component error",e);
                            Map data = Maps.newHashMap();
                            data.put("module",businessModule().getBusinessModuleDesc());
                            data.put("scene",context.getScene());
                            data.put("componentName",node.getNode()+"_"+node.getFunctionId());
                            data.put("type","多线程执行");
                            data.put("errorMsg",e.getMessage());
                            data.put("process","new");
                            monitor.infoBusiness(BusiTagMonitor.builder()
                                    .classMethods("AbstractCommonComponentAsyncExecuteTemplate.executeByConfig")
                                    .businessData(data)
                                    .level("2")
                                    .userPin(context.getUserPin())
                                    .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_FRAGMENTATION_EXECUTE_ERROR)
                                    .traceId(TraceUtils.getTraceId())
                                    .build());
                           return null;
                        });
                        futureMap.put(node.getNode()+"_"+node.getFunctionId(),completableFuture);
                    }
                });

                for (String componentKey : futureMap.keySet()){
                    CompletableFuture<Void> voidCompletableFuture = futureMap.get(componentKey);
                    try{
                        voidCompletableFuture.get(getTimeout(context.getBusinessModuleEnum(),componentKey), TimeUnit.MILLISECONDS);
                    }catch (Throwable e){
                        logger.error("AbstractCommonComponentAsyncExecuteTemplate--> futureMap.getError",e);
                        Map data = Maps.newHashMap();
                        data.put("module",businessModule().getBusinessModuleDesc());
                        data.put("scene",context.getScene());
                        data.put("componentName",componentKey);
                        data.put("type","多线程获取结果");
                        data.put("process","new");
                        data.put("errorMsg",e.getMessage());
                        monitor.infoBusiness(BusiTagMonitor.builder()
                                .classMethods("AbstractCommonComponentAsyncExecuteTemplate.executeByConfig")
                                .businessData(data)
                                .level("2")
                                .userPin(context.getUserPin())
                                .businessQuota(FrontQuotaConstants.QUOTA_PRE_DIAG_FRAGMENTATION_EXECUTE_ERROR)
                                .traceId(TraceUtils.getTraceId())
                                .build());
                        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRAGMENTATION_EXECUTE_ERROR,
                                String.format("组件发生异常,请关注!! logId[%s], pin:[%s], 模块:[%s], 场景:[%s], 组件:[%s]", RxLogUtil.getCurrentLogid(),context.getUserPin(),
                                        context.getBusinessModuleEnum().getBusinessModule(),context.getScene(),componentKey));
                        if(e instanceof BusinessException){
                            logger.error("AbstractCommonComponentAsyncExecuteTemplate--> executeByConfig businessError 执行异常",e);
                            businessExceptionHandle(componentKey,param,(BusinessException)e);
                        }else{
                            logger.error("AbstractCommonComponentAsyncExecuteTemplate--> executeByConfig error 执行异常,pin:{},模块:{},场景:{},组件:{}",context.getUserPin(),context.getBusinessModuleEnum().getBusinessModule(),context.getScene(),componentKey,e);
                            throwableHandle(componentKey,param,e);
                        }
                    }
                }
            }
        }
    }

    protected ComponentExecuteParam getExecuteParam(BeanDependencyNode beanDependencyNode, T context){
        return ComponentExecuteParam.builder()
                .executeBeanName(beanDependencyNode.getNode())
                .functionId(beanDependencyNode.getFunctionId())
                .build();
    }

    protected void businessExceptionHandle(String componentKey,ComponentTemplateExecuteParam param,BusinessException e){
        CommonComponentConfigHandel commonComponentConfigHandel = commonComponentConfigHandelMap.get(CommonComponentConfigHandel.INFO_PREFIX+businessModule().getBusinessModule());
        if(Objects.isNull(commonComponentConfigHandel)){
            commonComponentConfigHandel = commonComponentConfigHandelMap.get(CommonComponentConfigHandel.INFO_PREFIX+ CommonComponentConfigHandleImpl.DEFAULT);
        }
        boolean isIgnoreThrow = commonComponentConfigHandel.isIgnoreThrowError(businessModule().getBusinessModule(),param.getComponentBaseContext().getScene(),componentKey);
        if(isIgnoreThrow){
            return;
        }
        throw e;
    }
    protected void throwableHandle(String componentKey,ComponentTemplateExecuteParam param,Throwable e){
        CommonComponentConfigHandel commonComponentConfigHandel = commonComponentConfigHandelMap.get(CommonComponentConfigHandel.INFO_PREFIX+businessModule().getBusinessModule());
        if(Objects.isNull(commonComponentConfigHandel)){
            commonComponentConfigHandel = commonComponentConfigHandelMap.get(CommonComponentConfigHandel.INFO_PREFIX+ CommonComponentConfigHandleImpl.DEFAULT);
        }
        boolean isIgnoreThrow = commonComponentConfigHandel.isIgnoreThrowError(businessModule().getBusinessModule(),param.getComponentBaseContext().getScene(),componentKey);
        if(isIgnoreThrow){
            return;
        }
        throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
    }

    private long getTimeout(BusinessModuleEnum businessModuleEnum,String componentName){
        return preDiagGuideConfigPretreatment.getTimeout(businessModuleEnum,componentName);
    }
    protected abstract ExecutorService getExecutorService();
}
