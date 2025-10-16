package com.jd.newnethp.diag.front.center.service.commonlist.handler;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListUmpConstants;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ModuleQueryConfig;
import com.jd.newnethp.diag.front.center.service.commonlist.modulequery.ListDataQuerier;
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
 * 列表数据查询模板
 * @author chenweixu3
 * @date 2023/3/22 5:29 PM
 **/
@Slf4j
@Component
public class DataQueryTemplate extends ExecuteHandler {

    public void ListDataQuery(ListBaseContext context, List<ModuleQueryConfig> moduleQueryConfigList, long timeOut, ExecutorService executorService) {
        if (Objects.isNull(context) || CollectionUtil.isEmpty(moduleQueryConfigList)) {
            return;
        }
        List<CompletableFuture<Void>> list = new ArrayList<>();
        for (ModuleQueryConfig moduleQueryConfig : moduleQueryConfigList) {
            try {
                list.add(asyncExecute(moduleQueryConfig, context, executorService));
            } catch (Exception e) {
                log.info("DataQueryTemplate#ListDataQuery -> batch getBean error", e);
            } catch (Throwable t) {
                log.error("DataQueryTemplate#ListDataQuery -> error 执行异常", t);
            }
        }
        CompletableFuture<Void> f = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
        try {
            f.get(timeOut, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            log.error("DataQueryTemplate#ListDataQuery -> timeOut 执行异常", e);
        } catch (BusinessException e) {
            log.error("DataQueryTemplate#ListDataQuery -> businessError 执行异常", e);
        } catch (Throwable e){
            log.error("DataQueryTemplate#ListDataQuery -> error 执行异常", e);
        }
    }

    private CompletableFuture<Void> asyncExecute(ModuleQueryConfig moduleQueryConfig, ListBaseContext context, ExecutorService executorService){
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, context.getLogId());
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, context.getNhpTraceLogId());
                }
                ListDataQuerier query = super.listDataQuerierMap.get(moduleQueryConfig.getBean().getBeanName());
                if (Objects.nonNull(query)) {
                    query.ListDataQuery(moduleQueryConfig.getBean(), context);
                } else {
                    // 如果代码里获取不到bean，就去Vega脚本中执行
                    VegaEngineRequest vegaRequest = new VegaEngineRequest.Builder()
                            .scriptId(moduleQueryConfig.getBean().getFaasBeanName())
                            .addVariable("beanConfig", moduleQueryConfig.getBean())
                            .addVariable("context", context)
                            .build();
                    super.getVegaData(vegaRequest);
                }
            } catch (BusinessException e) {
                Profiler.businessAlarm(ListUmpConstants.COMMON_LIST_EXECUTE_ERROR, "通用列表组件ListDataQuery执行异常,bean=" + moduleQueryConfig.getBean().getBeanName() + ",fassBean=" + moduleQueryConfig.getBean().getFaasBeanName() + ",logId=" + MDC.get(SystemConstant.RX_LOGID));
                log.error("DataQueryTemplate#asyncExecute -> executeInitBeans businessError 执行异常, errorBean={}, errorFaasBean={}", moduleQueryConfig.getBean().getBeanName(), moduleQueryConfig.getBean().getFaasBeanName(), e);
            } catch (Throwable e){
                Profiler.businessAlarm(ListUmpConstants.COMMON_LIST_EXECUTE_ERROR, "通用列表组件ListDataQuery执行异常,bean=" + moduleQueryConfig.getBean().getBeanName() + ",fassBean=" + moduleQueryConfig.getBean().getFaasBeanName() + ",logId=" + MDC.get(SystemConstant.RX_LOGID));
                log.error("DataQueryTemplate#asyncExecute -> executeInitBeans error 执行异常, errorBean={}, errorFaasBean={}", moduleQueryConfig.getBean().getBeanName(), moduleQueryConfig.getBean().getFaasBeanName(), e);
            } finally {
                MDC.put(SystemConstant.RX_LOGID, null);
                MDC.put(SystemConstant.NHP_TRACE_LOGID, null);
            }
            return null;
        }, PfinderContext.executorServiceWrapper(executorService));
    }

}