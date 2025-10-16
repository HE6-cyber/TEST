package com.jd.newnethp.diag.front.center.service.vega;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.vega.core.VegaEngine;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import com.jd.newnethp.diag.front.center.service.utils.VegaExceptionUtil;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * vega
 *
 * @author zhaobaolin1
 * @date 2023-01-05 3:15 下午
 **/
@Service
public class VegaServiceImpl implements VegaService {
    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(VegaServiceImpl.class);

    /**
     * vegaEngine
     */
    @Autowired
    private VegaEngine vegaEngine;
    @Resource
    private DuccUtil duccUtil;

    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public Object getData(String beanName, Map param) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.VEGA_GET_DATA + beanName);
        try {
            logger.info("VegaServiceImpl->getData,beanName={}", beanName);
            //使用userPin替换ScriptId
            VegaEngineRequest vegaRequest = new VegaEngineRequest.Builder()
                    .scriptId(beanName)
                    .addVariable("param", param)
                    .build();
            Object evaluate = vegaEngine.evaluate(vegaRequest);
            logger.info("VegaServiceImpl->getData,beanName={},evaluate={}", beanName, JsonUtil.toJSONString(evaluate));
            return evaluate;
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("VegaServiceImpl->getData,error,beanName={}", beanName, e);
            //上线稳定后开关可去掉
            Boolean getPrescriptionClinicSceneSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_PRESCRIPTION_CLINIC_SCENE_SWITCH, false);
            if(getPrescriptionClinicSceneSwitch){
                throwException(e);
            }
            return null;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    @Override
    public Object executeScript(String scriptName, Map<String, Object> param) {
        long startTime = System.currentTimeMillis();
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.VEGA_SERVICE_EXECUTE_SCRIPT);
        try {
            logger.info("VegaServiceImpl->executeScript, scriptName={}", scriptName);
            if (StringUtil.isBlank(scriptName)) {
                logger.error("VegaServiceImpl->executeScript, scriptName isBlank");
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR,String.format("execute faas scriptName isBlank, logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                return null;
            }
            VegaEngineRequest.Builder builder = new VegaEngineRequest.Builder().scriptId(scriptName);
            param.forEach(builder::addVariable);
            Object evaluateResult = vegaEngine.evaluate(builder.build());
            logger.info("VegaServiceImpl->executeScript scriptName={}, evaluateResult={}", scriptName, JsonUtil.toJSONString(evaluateResult));
            this.reportBiMonitor(startTime, scriptName, param, evaluateResult);
            return evaluateResult;
        } catch (Throwable e) {
            logger.error("VegaServiceImpl->executeScript error, scriptName={}", scriptName, e);
            this.reportBiMonitor(startTime, scriptName, param, null);
            boolean ignoreScript = duccUtil.hasConfigByValue(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.EXECUTE_SCRIPT_IGNORE_SCRIPT, scriptName);
            Map<String, String> ownerMap = duccUtil.getObjectConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.FAAS_SCRIPT_OWNER_CONFIG, Map.class, Maps.newHashMap());
            BusinessException businessException = VegaExceptionUtil.getBusinessException(e);
            if(Objects.isNull(businessException) && !ignoreScript){
                UmpUtil.getInstance().error(callerInfo);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR,String.format("execute faas script【%s】error, owner【%s】, logId=%s, error info=%s", scriptName, ownerMap.get(scriptName), MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                throw e;
            }
            assert businessException != null;
            boolean ignoreScriptNameJoinErrorCode = duccUtil.hasConfigByValue(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.EXECUTE_SCRIPT_IGNORE_SCRIPT_JOIN_ERROR_CODE, scriptName+businessException.getErrorCode().getCode());
            boolean ignoreCode = duccUtil.hasConfigByValue(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.EXECUTE_SCRIPT_IGNORE_ERROR_CODE, businessException.getErrorCode().getCode());
            if (!ignoreCode && !ignoreScript && !ignoreScriptNameJoinErrorCode){
                UmpUtil.getInstance().error(callerInfo);
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR,String.format("execute faas script【%s】business error, owner【%s】, logId=%s, error info=%s", scriptName, ownerMap.get(scriptName), MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
            }
            throw businessException;
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    private void reportBiMonitor(long startTime, String scriptName, Map<String, Object> param, Object evaluateResult) {
        try {
            Boolean monitorSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "execute_script_monitor_switch", true);
            if (!monitorSwitch) {
                logger.info("VegaServiceImpl->executeScript->reportBiMonitor->上报BI监控数据降级！");
                return;
            }
            String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            CompletableFuture.runAsync(() -> {
                Map<String, String> ownerMap = duccUtil.getObjectConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.FAAS_SCRIPT_OWNER_CONFIG, Map.class, Maps.newHashMap());
                Map<String, Object> businessData = new HashMap<>();
                businessData.put("scriptName", scriptName);
                businessData.put("scriptOwner", ownerMap.get(scriptName));
                businessData.put("evaluateResult", evaluateResult);
                businessData.put("scriptElapsedTime", System.currentTimeMillis() - startTime);
                if (Objects.nonNull(evaluateResult)) {
                    businessData.put("resultCode", 200);
                } else {
                    businessData.put("resultCode", 500);
                }
                businessData.putAll(param);
                monitor.infoBusiness(BusiTagMonitor.builder()
                        .classMethods("VegaServiceImpl.executeScript")
                        .businessData(businessData)
                        .extendExt(null)
                        .level("2")
                        .userPin(Objects.isNull(param.get("pin")) ? "" : param.get("pin").toString())
                        .businessQuota("脚本执行监控")
                        .traceId(traceLogId)
                        .build());
            });
        } catch (Exception e) {
            logger.error("VegaServiceImpl->executeScript->reportBiMonitor error=", e);
        }
    }

    /**
     * Fass接口抛异常
     * @param e
     */
    void throwException(Throwable e){
        BusinessException businessException = VegaExceptionUtil.getBusinessException(e);
        if(Objects.isNull(businessException)){
            return;
        }
        Boolean containErrorCode = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.FASS_EXCEPTION_CODE_CONFIG, businessException.getErrorCode().getCode());
        if(containErrorCode){
            throw businessException;
        }
    }

}
