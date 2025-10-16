package com.jd.newnethp.diag.front.center.service.fass.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.utils.VegaExceptionUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.BooleanUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Fass脚本执行业务实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class FassExecuteServiceImpl implements FassExecuteService {

    @Autowired
    private ExecutorService vegaScriptThreadPoolTaskExecutor;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Map executeFaasScript(Map<String, Object> requstBody) {

        Map result = new HashMap();
        String scriptScene = (String) requstBody.get("scriptScene");
        List<String> excuteFassScripts = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.EXCUTE_FASS_SCRIPT_PREFIX + scriptScene, String.class);
        if (CollectionUtil.isEmpty(excuteFassScripts)) {
            Object vegaResult = vegaService.executeScript(DuccConstant.FRONT_FASS_PREFIX + scriptScene, requstBody);
            if (Objects.nonNull(vegaResult)) {
                result.putAll((Map) vegaResult);
            }
            if (Objects.isNull(vegaResult) && duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM,"returnNullVegaName",scriptScene)) {
                return null;
            }
            return result;
        }
        // 多个脚本执行
        List<CompletableFuture<Void>> list = new ArrayList<>();
        excuteFassScripts.forEach(scriptName -> {
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                }
                Object vegaResult = vegaService.executeScript(DuccConstant.FRONT_FASS_PREFIX + scriptName, requstBody);
                if (Objects.nonNull(vegaResult)) {
                    result.putAll((Map) vegaResult);
                }
                return null;
            }, PfinderContext.executorServiceWrapper(vegaScriptThreadPoolTaskExecutor));
            list.add(completableFuture);
        });
        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.FASS_EXECUTE_TIMEOUT, 1000);
        CompletableFuture<Void> completableFuture = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
        try {
            completableFuture.get(timeout, TimeUnit.MILLISECONDS);
        } catch (BusinessException e) {
            log.error("FassExecuteServiceImpl->executeFassScript businessError 执行异常", e);
        } catch (Throwable e) {
            log.error("FassExecuteServiceImpl->executeFassScript error 执行异常", e);
        }

        return result;
    }

    @Override
    public Map executeFaasScriptList(Map<String, Object> param, List<String> scriptList) {
        if (CollectionUtil.isEmpty(scriptList)) {
            log.info("FassExecuteServiceImpl->executeFaasScriptList scriptList is null return!");
            return null;
        }
        Map result = new HashMap();
        List<CompletableFuture<Object>> list = new ArrayList();
        Map<String, Object> scriptParam = param;
        scriptList.forEach(scriptName -> {
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            CompletableFuture<Object> completableFuture = CompletableFuture.supplyAsync(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                }
                Object vegaResult = vegaService.executeScript(scriptName, scriptParam);
                if (Objects.nonNull(vegaResult)) {
                    result.putAll((Map) vegaResult);
                }
                return null;
            }, PfinderContext.executorServiceWrapper(vegaScriptThreadPoolTaskExecutor));
            list.add(completableFuture);
        });
        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.FASS_EXECUTE_TIMEOUT, 1000);
        CompletableFuture<Void> completableFuture = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
        try {
            completableFuture.get(timeout, TimeUnit.MILLISECONDS);
        } catch (BusinessException e) {
            log.error("FassExecuteServiceImpl->executeFaasScriptList businessError 执行异常", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FASSEXECUTESERVICEIMPL_EXECUTEFAASSCRIPTLIST_ERROR, String.format("FassExecuteServiceImpl.executeFaasScriptList businessError, logId=%s, scriptList=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(scriptList), JsonUtil.toJSONString(e)));
        } catch (Throwable e) {
            log.error("FassExecuteServiceImpl->executeFaasScriptList error 执行异常", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FASSEXECUTESERVICEIMPL_EXECUTEFAASSCRIPTLIST_ERROR, String.format("FassExecuteServiceImpl.executeFaasScriptList error, logId=%s, scriptList=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(scriptList),  JsonUtil.toJSONString(e)));
        }
        //为防止当前线程修改上下文，导致后续业务中共享变量发生变更，特此对当前批次脚本的执行结果进行copy后重置上下文
        Map<String, Object> stringObjectMap = JsonUtil.parseObject(JsonUtil.toJSONString(param), Map.class);
        param = stringObjectMap;
        return result;
    }

    @Override
    public boolean checkFaasScriptList(Map<String, Object> param, List<String> scriptList) {
        if (CollectionUtil.isEmpty(scriptList)) {
            return true;
        }
        List<CompletableFuture<Object>> list = new ArrayList();
        Map<String, Object> scriptParam = param;
        scriptList.forEach(scriptName -> {
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            CompletableFuture<Object> completableFuture = CompletableFuture.supplyAsync(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                }
                return vegaService.executeScript(scriptName, scriptParam);
            }, PfinderContext.executorServiceWrapper(vegaScriptThreadPoolTaskExecutor));
            list.add(completableFuture);
        });
        Integer timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.FASS_EXECUTE_TIMEOUT, 1000);
        try {
            for (CompletableFuture<Object> future : list) {
                Object o = future.get(timeout,TimeUnit.MILLISECONDS);
                if (o instanceof Boolean){
                    Boolean o1 = (Boolean) o;
                    if (!BooleanUtils.isTrue(o1)){
                        return false;
                    }
                }
            }
        } catch (Throwable e) {
            log.error("FassExecuteServiceImpl->checkFaasScriptList error 执行异常", e);
            BusinessException businessException = VegaExceptionUtil.getBusinessException(e);
            throw  businessException;
        }
        return true;
    }
}
