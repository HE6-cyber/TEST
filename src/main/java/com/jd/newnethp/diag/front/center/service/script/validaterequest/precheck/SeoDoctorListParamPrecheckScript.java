package com.jd.newnethp.diag.front.center.service.script.validaterequest.precheck;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.tp.common.utils.Objects;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

/**
 * SEO医生列表前置参数校验
 * @author pengdeman
 */
public class SeoDoctorListParamPrecheckScript extends SingletonScript {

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
    private static final int MAX_PAGE_SIZE = 40;

    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        result.put("checkResult", Boolean.TRUE);
        try {
            logger.info("SeoDoctorListParamPrecheckScript->param={}", JsonUtil.toJSONString(binding));

            // 根据pin限制速率处理逻辑
            if (binding.hasVariable("pin") && Boolean.TRUE) {
                logger.info("SeoDoctorListParamPrecheckScript->pin={}", binding.hasVariable("pin"));
                String pin = (String) binding.getVariable("pin");
                if (Objects.equals("hyonline060", pin)) {
                    return result;
                }
                // 限制某个用户访问次数
                String oneMinuteKey = "seo_doctor_list_one_minute_rate_limit_pin:"+pin;
                Boolean checkResult1 = this.checkRateLimit(oneMinuteKey, 60L, ONE_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult1) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，用户【%s】请求频率过高触发限制【每分钟限制请求%s次】, logId=%s", pin, ONE_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult();
                }
                String tenMinuteKey = "seo_doctor_list_ten_minute_rate_limit_pin:"+pin;
                Boolean checkResult2 = this.checkRateLimit(tenMinuteKey, 60*10L, TEN_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult2) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，用户【%s】请求频率过高触发限制【每10分钟限制请求%s次】, logId=%s", pin, TEN_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult();
                }
                String oneHourKey = "seo_doctor_list_one_hour_rate_limit_pin:"+pin;
                Boolean checkResult3 = this.checkRateLimit(oneHourKey, 60*60L, ONE_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult3) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，用户【%s】请求频率过高触发限制【每1小时限制请求%s次】, logId=%s", pin, ONE_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult();
                }
                String fourHourKey = "seo_doctor_list_four_hour_rate_limit_pin:"+pin;
                Boolean checkResult4 = this.checkRateLimit(fourHourKey, 60*60*4L, FOUR_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult4) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，用户【%s】请求频率过高触发限制【每4小时限制请求%s次】, logId=%s", pin, FOUR_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult();
                }
            }

            // 根据ip限制速率处理逻辑
            if (binding.hasVariable("ip") && Boolean.TRUE) {
                logger.info("SeoDoctorListParamPrecheckScript->ip={}", binding.hasVariable("ip"));
                String ip = (String) binding.getVariable("ip");
                // 限制某个用户访问次数
                String oneMinuteKey = "seo_doctor_list_one_minute_rate_limit_ip:"+ip;
                Boolean checkResult1 = this.checkRateLimit(oneMinuteKey, 60L, ONE_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult1) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，ip【%s】请求频率过高触发限制【每分钟限制请求%s次】, logId=%s", ip, ONE_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult();
                }
                String tenMinuteKey = "seo_doctor_list_ten_minute_rate_limit_ip:"+ip;
                Boolean checkResult2 = this.checkRateLimit(tenMinuteKey, 60*10L, TEN_MINUTE_MAX_REQUEST_COUNT);
                if (!checkResult2) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，ip【%s】请求频率过高触发限制【每10分钟限制请求%s次】, logId=%s", ip, TEN_MINUTE_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult();
                }
                String oneHourKey = "seo_doctor_list_one_hour_rate_limit_ip:"+ip;
                Boolean checkResult3 = this.checkRateLimit(oneHourKey, 60*60L, ONE_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult3) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，ip【%s】请求频率过高触发限制【每1小时限制请求%s次】, logId=%s", ip, ONE_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult();
                }
                String fourHourKey = "seo_doctor_list_four_hour_rate_limit_ip:"+ip;
                Boolean checkResult4 = this.checkRateLimit(fourHourKey, 60*60*4L, FOUR_HOUR_MAX_REQUEST_COUNT);
                if (!checkResult4) {
                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，ip【%s】请求频率过高触发限制【每4小时限制请求%s次】, logId=%s", ip, FOUR_HOUR_MAX_REQUEST_COUNT, MDC.get(SystemConstant.RX_LOGID)));
                    return this.buildRateLimitResult();
                }
            }

            // pageIndex和pageSize限制处理逻辑
            if (binding.hasVariable("body")) {
                JSONObject jsonObject = JsonUtil.parseObject(binding.getVariable("body").toString());
                if (jsonObject.containsKey("pageIndex") && Boolean.TRUE) {
                    Integer pageIndex = jsonObject.getInteger("pageIndex");
                    if (pageIndex > MAX_PAGE_INDEX) {
                        result.put("checkResult", Boolean.FALSE);
                        result.put("resultInfo", JsfResultUtil.buildJsfResult(AppBusinessErrorCode.HAVE_NO_DATA));
                        logger.error("SeoDoctorListParamPrecheckScript->pageIndex查询页码过大！pageIndex={} ", pageIndex);
                        Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，查询页码过大触发限制, 当前请求页码%s, 限制最大支持%s，pin=%s, logId=%s", pageIndex, MAX_PAGE_INDEX, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                        return result;
                    }
                }
                if (jsonObject.containsKey("pageSize") && Boolean.TRUE) {
                    Integer pageSize = jsonObject.getInteger("pageSize");
                    if (pageSize > MAX_PAGE_SIZE) {
                        result.put("checkResult", Boolean.FALSE);
                        result.put("resultInfo", JsfResultUtil.buildJsfResult(AppBusinessErrorCode.HAVE_NO_DATA));
                        logger.error("SeoDoctorListParamPrecheckScript->pageSize查询每页条数过大！pageSize={} ", pageSize);
                        Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SEO医生列表接口，查询每页条数过大触发限制, 当前请求每页条数%s, 限制最大支持%s，pin=%s, logId=%s", pageSize, MAX_PAGE_SIZE, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                        return result;
                    }
                }
            }
        } catch (Exception e) {
            logger.error("SeoDoctorListParamPrecheckScript error=", e);
            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("SeoDoctorListParamPrecheckScript脚本异常, pin=%s, ip=%s, logId=%s", binding.getVariable("pin"), binding.getVariable("ip"), MDC.get(SystemConstant.RX_LOGID)));
        }
        return result;
    }

    /**
     * 构建限速结果
     * @return
     */
    private Map<String, Object> buildRateLimitResult() {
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
            logger.error("SeoDoctorListParamPrecheckScript->请求频率过高！rateLimitKey={} ", rateLimitKey);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }
}
