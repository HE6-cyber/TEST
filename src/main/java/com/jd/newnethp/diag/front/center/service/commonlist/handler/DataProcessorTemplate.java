package com.jd.newnethp.diag.front.center.service.commonlist.handler;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListUmpConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ModuleQueryConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.moduleprocesser.ListDataProcess;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 列表数据加工模板
 * @author chenweixu3
 * @date 2023/3/22 5:57 PM
 **/
@Slf4j
@Component
public class DataProcessorTemplate extends ExecuteHandler {

    public void ListDataProcess(ListBaseContext context, List<ModuleQueryConfig> moduleQueryConfigList, long timeOut, ExecutorService executorService) {
        if (Objects.isNull(context) || CollectionUtil.isEmpty(moduleQueryConfigList)) {
            return;
        }
        List<CompletableFuture<Void>> list = new ArrayList<>();
        for (ModuleQueryConfig moduleQueryConfig : moduleQueryConfigList) {
            try {
                list.add(queryBeanExecute(moduleQueryConfig, context, executorService, timeOut));
            } catch (Exception e) {
                log.error("DataProcessorTemplate#ListDataProcess -> batch getBean error", e);
            } catch (Throwable t) {
                log.error("DataProcessorTemplate#ListDataProcess -> error 执行异常", t);
            }
        }
        CompletableFuture<Void> f = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
        try {
            f.get();
        } catch (BusinessException e) {
            log.error("DataProcessorTemplate#ListDataProcess -> businessError 执行异常", e);
        } catch (Throwable t){
            log.error("DataProcessorTemplate#ListDataProcess -> error 执行异常", t);
        }
    }

    private CompletableFuture<Void> queryBeanExecute(ModuleQueryConfig moduleQueryConfig, ListBaseContext context, ExecutorService executorService, long timeOut){
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, context.getLogId());
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, context.getNhpTraceLogId());
                }
                List<List<BeanConfig>> executeBeans = moduleQueryConfig.getProcessorList();
                if (CollectionUtil.isNotEmpty(executeBeans)) {
                    for (List<BeanConfig> sequentialList : executeBeans) {
                        if (CollectionUtil.isNotEmpty(sequentialList)) {
                            List<CompletableFuture<Void>> list = new ArrayList<>();
                            for (BeanConfig beanConfig : sequentialList) {
                                try {
                                    list.add(asyncExecute(moduleQueryConfig, beanConfig, context, executorService));
                                } catch (Exception e) {
                                    log.error("DataProcessorTemplate#queryBeanExecute -> batch getBean error", e);
                                } catch (Throwable t) {
                                    log.error("DataProcessorTemplate#queryBeanExecute -> error 执行异常", t);
                                }
                            }
                            CompletableFuture<Void> f = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
                            try {
                                f.get(timeOut, TimeUnit.MILLISECONDS);
                            } catch (TimeoutException e) {
                                log.error("DataProcessorTemplate#queryBeanExecute -> timeOut 执行异常", e);
                            } catch (BusinessException e) {
                                log.error("DataProcessorTemplate#queryBeanExecute -> businessError 执行异常", e);
                            } catch (Throwable t){
                                log.error("DataProcessorTemplate#queryBeanExecute -> error 执行异常", t);
                            }
                        }
                    }
                }
            } catch (BusinessException e) {
                Profiler.businessAlarm(ListUmpConstants.COMMON_LIST_EXECUTE_ERROR, "通用列表组件ListDataProcess执行异常,bean=" + moduleQueryConfig.getBean().getBeanName() + ",fassBean=" + moduleQueryConfig.getBean().getFaasBeanName() + ",logId=" + MDC.get(SystemConstant.RX_LOGID));
                log.error("DataProcessorTemplate#queryBeanExecute -> executeInitBeans businessError 执行异常", e);
            } catch (Throwable e){
                Profiler.businessAlarm(ListUmpConstants.COMMON_LIST_EXECUTE_ERROR, "通用列表组件ListDataProcess执行异常,bean=" + moduleQueryConfig.getBean().getBeanName() + ",fassBean=" + moduleQueryConfig.getBean().getFaasBeanName() + ",logId=" + MDC.get(SystemConstant.RX_LOGID));
                log.error("DataProcessorTemplate#queryBeanExecute -> executeInitBeans error 执行异常", e);
            } finally {
                MDC.put(SystemConstant.RX_LOGID, null);
                MDC.put(SystemConstant.NHP_TRACE_LOGID, null);
            }
            return null;
        }, PfinderContext.executorServiceWrapper(executorService));
    }

    private CompletableFuture<Void> asyncExecute(ModuleQueryConfig moduleQueryConfig, BeanConfig beanConfig, ListBaseContext context, ExecutorService executorService){
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, context.getLogId());
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, context.getNhpTraceLogId());
                }
                ListDataProcess processor = super.listDataProcessMap.get(beanConfig.getBeanName());
                if (Objects.nonNull(processor)) {
                    processor.process(moduleQueryConfig.getBean().getBeanName(), beanConfig, context);
                } else {
                    // 如果代码里获取不到bean，就去Vega脚本中执行
                    VegaEngineRequest vegaRequest = new VegaEngineRequest.Builder()
                            .scriptId(beanConfig.getFaasBeanName())
                            .addVariable("queryBean", moduleQueryConfig.getBean().getBeanName())
                            .addVariable("beanConfig", beanConfig)
                            .addVariable("context", context)
                            .build();
                    super.getVegaData(vegaRequest);
                }
            } catch (BusinessException e) {
                Profiler.businessAlarm(ListUmpConstants.COMMON_LIST_EXECUTE_ERROR, "通用列表组件ListDataProcess执行异常,bean=" + moduleQueryConfig.getBean().getBeanName() + ",fassBean=" + moduleQueryConfig.getBean().getFaasBeanName() + ",logId=" + MDC.get(SystemConstant.RX_LOGID));
                log.error("DataProcessorTemplate#asyncExecute -> executeInitBeans businessError 执行异常, errorBean={}, errorFaasBean={}", beanConfig.getBeanName(), beanConfig.getFaasBeanName(), e);
            } catch (Throwable e){
                Profiler.businessAlarm(ListUmpConstants.COMMON_LIST_EXECUTE_ERROR, "通用列表组件ListDataProcess执行异常,bean=" + moduleQueryConfig.getBean().getBeanName() + ",fassBean=" + moduleQueryConfig.getBean().getFaasBeanName() + ",logId=" + MDC.get(SystemConstant.RX_LOGID));
                log.error("DataProcessorTemplate#asyncExecute -> executeInitBeans error 执行异常, errorBean={}, errorFaasBean={}", beanConfig.getBeanName(), beanConfig.getFaasBeanName(), e);
            } finally {
                MDC.put(SystemConstant.RX_LOGID, null);
                MDC.put(SystemConstant.NHP_TRACE_LOGID, null);
            }
            return null;
        }, PfinderContext.executorServiceWrapper(executorService));
    }

}