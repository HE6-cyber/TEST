package com.jd.newnethp.diag.front.center.service.script.validaterequest.precheck;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.SendBotMsgUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * 医生列表前置参数校验
 * @author pengdeman
 */
public class DoctorListParamPrecheckScript extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 1分钟内限制最大请求数
     */
    private static final int ONE_MINUTE_MAX_REQUEST_COUNT = 50;
    /**
     * 10分钟内限制最大请求数
     */
    private static final int TEN_MINUTE_MAX_REQUEST_COUNT = 100;
    /**
     * 1小时内限制最大请求数
     */
    private static final int ONE_HOUR_MAX_REQUEST_COUNT = 150;
    /**
     * 4小时内限制最大请求数
     */
    private static final int FOUR_HOUR_MAX_REQUEST_COUNT = 200;
    /**
     * 最大页码
     */
    private static final int MAX_PAGE_INDEX = 50;
    /**
     * 最大每页条数
     */
    private static final int MAX_PAGE_SIZE = 30;

    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        result.put("checkResult", Boolean.TRUE);
        try {
            logger.info("DoctorListParamPrecheckScript->param={}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable("cookie")) {
                result.put("checkResult", Boolean.FALSE);
                result.put("resultInfo", JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID));
                this.monitorUp(binding.getVariables());
                return result;
            }
            // 黑名单配置
            if (binding.hasVariable("ip")) {
                String ip = (String) binding.getVariable("ip");
                if (Objects.equals(ip, "111.17.69.210") || Objects.equals(ip, "60.208.111.197")
                        || Objects.equals(ip, "221.214.90.140") || Objects.equals(ip, "2001:da8:d805:27:7489:8a29:5699:2ffb")) {
                    logger.info("DoctorListParamPrecheckScript->黑名单请求！ip={}", ip);
                    return this.buildRateLimitResult(binding.getVariables());
                }
            }
            // 白名单配置
            if (binding.hasVariable("agent")) {
                String agent = (String) binding.getVariable("agent");
                if (agent.contains("http://seo.jd.com") || agent.contains("jdhapp") || agent.contains("jdapp")
                        || agent.contains("jdmall") || agent.contains("iPhone OS")) {
                    logger.info("DoctorListParamPrecheckScript->白名单请求！agent={}", agent);
                    return result;
                }
            }
            // 根据pin限制速率处理逻辑
            if (binding.hasVariable("pin") && Boolean.TRUE) {
                logger.info("DoctorListParamPrecheckScript->pin={}", binding.hasVariable("pin"));
                String pin = (String) binding.getVariable("pin");
                if (Objects.equals("hyonline060", pin) || Objects.equals("hyonline777", pin)
                        || Objects.equals("jd_42d3de6914536", pin) || Objects.equals("shanw129", pin)
                        || Objects.equals("hyxinren212", pin) || Objects.equals("hyxinren214", pin)) {
                    return result;
                }
                // 限制某个用户访问次数
                String oneMinuteKey = "doctor_list_one_minute_rate_limit_pin:"+pin;
                Boolean checkResult1 = this.checkRateLimit(oneMinuteKey, 60L, ONE_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult1) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，用户【%s】请求频率过高触发限制【每分钟限制请求%s次】, logId=%s", pin, ONE_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String tenMinuteKey = "doctor_list_ten_minute_rate_limit_pin:"+pin;
                Boolean checkResult2 = this.checkRateLimit(tenMinuteKey, 60*10L, TEN_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult2) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，用户【%s】请求频率过高触发限制【每10分钟限制请求%s次】, logId=%s", pin, TEN_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String oneHourKey = "doctor_list_one_hour_rate_limit_pin:"+pin;
                Boolean checkResult3 = this.checkRateLimit(oneHourKey, 60*60L, ONE_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult3) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，用户【%s】请求频率过高触发限制【每1小时限制请求%s次】, logId=%s", pin, ONE_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String fourHourKey = "doctor_list_four_hour_rate_limit_pin:"+pin;
                Boolean checkResult4 = this.checkRateLimit(fourHourKey, 60*60*4L, FOUR_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult4) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，用户【%s】请求频率过高触发限制【每4小时限制请求%s次】, logId=%s", pin, FOUR_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
            }

            // 根据ip限制速率处理逻辑
            if (binding.hasVariable("ip") && Boolean.TRUE) {
                logger.info("DoctorListParamPrecheckScript->ip={}", binding.hasVariable("ip"));
                String ip = (String) binding.getVariable("ip");
                // 限制某个用户访问次数
                String oneMinuteKey = "doctor_list_one_minute_rate_limit_ip:"+ip;
                Boolean checkResult1 = this.checkRateLimit(oneMinuteKey, 60L, ONE_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult1) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，ip【%s】请求频率过高触发限制【每分钟限制请求%s次】, logId=%s", ip, ONE_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String tenMinuteKey = "doctor_list_ten_minute_rate_limit_ip:"+ip;
                Boolean checkResult2 = this.checkRateLimit(tenMinuteKey, 60*10L, TEN_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult2) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，ip【%s】请求频率过高触发限制【每10分钟限制请求%s次】, logId=%s", ip, TEN_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String oneHourKey = "doctor_list_one_hour_rate_limit_ip:"+ip;
                Boolean checkResult3 = this.checkRateLimit(oneHourKey, 60*60L, ONE_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult3) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，ip【%s】请求频率过高触发限制【每1小时限制请求%s次】, logId=%s", ip, ONE_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
                String fourHourKey = "doctor_list_four_hour_rate_limit_ip:"+ip;
                Boolean checkResult4 = this.checkRateLimit(fourHourKey, 60*60*4L, FOUR_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult4) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，ip【%s】请求频率过高触发限制【每4小时限制请求%s次】, logId=%s", ip, FOUR_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult(binding.getVariables());
                }
            }

            // pageIndex和pageSize限制处理逻辑
            if (binding.hasVariable("body")) {
                JSONObject jsonObject = new JSONObject();
                try {
                    jsonObject = JsonUtil.parseObject(binding.getVariable("body").toString());
                } catch (Exception e) {
                    result.put("checkResult", Boolean.FALSE);
                    result.put("resultInfo", JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID));
                    logger.error("DoctorListParamPrecheckScript->body参数解析异常！body={}", binding.getVariable("body"));
                    SendBotMsgUtil.sendBotMsg("医生列表参数解析异常！body="+binding.getVariable("body"), null, "pengdeman", null);
                    this.monitorUp(binding.getVariables());
                    return result;
                }
                if (jsonObject.containsKey("uuid") && Boolean.TRUE) {
                    String uuid = jsonObject.getString("uuid");
                    if (Objects.equals("98075014.17338097434721505326342.1733809743.1733809743.1733809743.1", uuid)) {
                        result.put("checkResult", Boolean.FALSE);
                        result.put("resultInfo", JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID));
                        this.monitorUp(binding.getVariables());
                        return result;
                    }
                }
                if (jsonObject.containsKey("pageIndex") && Boolean.TRUE) {
                    Integer pageIndex = jsonObject.getInteger("pageIndex");
                    if (pageIndex > MAX_PAGE_INDEX) {
                        result.put("checkResult", Boolean.FALSE);
                        result.put("resultInfo", JsfResultUtil.buildJsfResult(AppBusinessErrorCode.HAVE_NO_DATA));
                        logger.error("DoctorListParamPrecheckScript->pageIndex查询页码过大！pageIndex={} ", pageIndex);
                        Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，查询页码过大触发限制, 当前请求页码%s, 限制最大支持%s，pin=%s, logId=%s", pageIndex, MAX_PAGE_INDEX, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                        this.monitorUp(binding.getVariables());
                        return result;
                    }
                }
                if (jsonObject.containsKey("pageSize") && Boolean.TRUE) {
                    Integer pageSize = jsonObject.getInteger("pageSize");
                    if (pageSize > MAX_PAGE_SIZE) {
                        result.put("checkResult", Boolean.FALSE);
                        result.put("resultInfo", JsfResultUtil.buildJsfResult(AppBusinessErrorCode.HAVE_NO_DATA));
                        logger.error("DoctorListParamPrecheckScript->pageSize查询每页条数过大！pageSize={} ", pageSize);
                        Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生列表接口，查询每页条数过大触发限制, 当前请求每页条数%s, 限制最大支持%s，pin=%s, logId=%s", pageSize, MAX_PAGE_SIZE, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                        this.monitorUp(binding.getVariables());
                        return result;
                    }
                }
            }

        } catch (Exception e) {
            logger.error("DoctorListParamPrecheckScript error=", e);
            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("DoctorListParamPrecheckScript脚本异常, pin=%s, ip=%s, logId=%s", binding.getVariable("pin"), binding.getVariable("ip"), MDC.get(SystemConstant.RX_LOGID)));
        }
        return result;
    }

    /**
     * 构建限速结果
     * @return
     */
    private Map<String, Object> buildRateLimitResult(Map params) {
        this.monitorUp(params);
        Map<String, Object> result = new HashMap<>();
        result.put("checkResult", Boolean.FALSE);
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode("202000");
        jsfResult.setMsg("请求过于频繁");
        result.put("resultInfo", jsfResult);
        return result;
    }

    /**
     * 校验频率限制
     * @param rateLimitKey
     * @return
     */
    private Boolean checkRateLimit(String rateLimitKey, Long expiredTime, int maxRequestCount) {
        Long currentRequests = jimRedisService.inc(rateLimitKey);
        if (currentRequests == 1) {
            // 首次设置过期时间
            jimRedisService.expire(rateLimitKey, expiredTime);
        }
        if (currentRequests > maxRequestCount) {
            logger.error("DoctorListParamPrecheckScript->请求频率过高！rateLimitKey={} ", rateLimitKey);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    private void monitorUp(Map params) {
        try {
            logger.info("DoctorListParamPrecheckScript->monitor upupup!");
            CompletableFuture.runAsync(() -> monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("DoctorListParamPrecheckScript")
                    .businessData(params)
                    .level("2")
                    .userPin(Objects.isNull(params.get("pin")) ? "" : params.get("pin").toString())
                    .businessQuota("恶意请求趋势监控")
                    .traceId(TraceUtils.getTraceId())
                    .build()));
        } catch (Exception e) {
            logger.error("DoctorListParamPrecheckScript->monitorUp->error=", e);
        }
    }
}
