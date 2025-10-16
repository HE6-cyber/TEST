package com.jd.newnethp.diag.front.center.service.script.validaterequest.precheck;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * 楼层接口前置参数校验，主要处理评价列表
 * @author pengdeman
 */
public class PageFloorParamPrecheckScript extends SingletonScript {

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
    private static final int MAX_PAGE_SIZE = 20;

    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        result.put("checkResult", Boolean.TRUE);
        try {
            logger.info("PageFloorParamPrecheckScript->param={}", JsonUtil.toJSONString(binding));
            // 白名单配置
            if (binding.hasVariable("agent")) {
                String agent = (String) binding.getVariable("agent");
                if (agent.contains("http://seo.jd.com") || agent.contains("jdhapp") || agent.contains("jdapp")) {
                    logger.info("PageFloorParamPrecheckScript->白名单请求！agent={}", agent);
                    return result;
                }
            }
            if (binding.hasVariable("body")) {
                JSONObject jsonObject = JsonUtil.parseObject(binding.getVariable("body").toString());
                // 只处理评价列表
                if (jsonObject.containsKey("floorName") && Objects.equals("comment", jsonObject.getString("floorName"))) {

                    if (!binding.hasVariable("cookie")) {
                        logger.info("PageFloorParamPrecheckScript->黑名单请求！没有cookie！");
                        return this.buildRateLimitResult(binding.getVariables());
                    }
                    // 根据pin限制速率处理逻辑
                    if (binding.hasVariable("pin") && Boolean.TRUE) {
                        logger.info("PageFloorParamPrecheckScript->pin={}", binding.hasVariable("pin"));
                        String pin = (String) binding.getVariable("pin");
                        // 限制某个用户访问次数
                        String oneMinuteKey = "doctor_comment_one_minute_rate_limit_pin:"+pin;
                        Boolean checkResult1 = this.checkRateLimit(oneMinuteKey, 60L, ONE_MINUTE_MAX_REQUEST_COUNT);
                        if (!checkResult1) {
                            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，用户【%s】请求频率过高触发限制【每分钟限制请求%s次】, pin=%s，logId=%s", pin, ONE_MINUTE_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                            return this.buildRateLimitResult(binding.getVariables());
                        }
                        String tenMinuteKey = "doctor_comment_ten_minute_rate_limit_pin:"+pin;
                        Boolean checkResult2 = this.checkRateLimit(tenMinuteKey, 60*10L, TEN_MINUTE_MAX_REQUEST_COUNT);
                        if (!checkResult2) {
                            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，用户【%s】请求频率过高触发限制【每10分钟限制请求%s次】, pin=%s，logId=%s", pin, TEN_MINUTE_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                            return this.buildRateLimitResult(binding.getVariables());
                        }
                        String oneHourKey = "doctor_comment_one_hour_rate_limit_pin:"+pin;
                        Boolean checkResult3 = this.checkRateLimit(oneHourKey, 60*60L, ONE_HOUR_MAX_REQUEST_COUNT);
                        if (!checkResult3) {
                            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，用户【%s】请求频率过高触发限制【每1小时限制请求%s次】, pin=%s，logId=%s", pin, ONE_HOUR_MAX_REQUEST_COUNT, pin, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                            return this.buildRateLimitResult(binding.getVariables());
                        }
                        String fourHourKey = "doctor_comment_four_hour_rate_limit_pin:"+pin;
                        Boolean checkResult4 = this.checkRateLimit(fourHourKey, 60*60*4L, FOUR_HOUR_MAX_REQUEST_COUNT);
                        if (!checkResult4) {
                            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，用户【%s】请求频率过高触发限制【每4小时限制请求%s次】, pin=%s，logId=%s", pin, FOUR_HOUR_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                            return this.buildRateLimitResult(binding.getVariables());
                        }
                    }

                    // 根据ip限制速率处理逻辑
                    if (binding.hasVariable("ip") && Boolean.TRUE) {
                        logger.info("PageFloorParamPrecheckScript->ip={}", binding.hasVariable("ip"));
                        String ip = (String) binding.getVariable("ip");
                        if (Objects.equals("120.245.113.70", ip) || Objects.equals("115.120.220.222", ip)
                                || Objects.equals("121.36.76.175", ip) || Objects.equals("121.36.72.85", ip)
                                || Objects.equals("113.45.14.162", ip) || Objects.equals("113.45.76.207", ip)
                                || Objects.equals("113.44.253.34", ip) || Objects.equals("115.120.202.94", ip)
                                || Objects.equals("120.46.16.141", ip) || Objects.equals("124.70.219.216", ip)) {
                            logger.info("PageFloorParamPrecheckScript->黑名单请求！ip={}", ip);
                            return this.buildRateLimitResult(binding.getVariables());
                        }
                        // 限制某个用户访问次数
                        String oneMinuteKey = "doctor_comment_one_minute_rate_limit_ip:"+ip;
                        Boolean checkResult1 = this.checkRateLimit(oneMinuteKey, 60L, ONE_MINUTE_MAX_REQUEST_COUNT);
                        if (!checkResult1) {
                            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，ip【%s】请求频率过高触发限制【每分钟限制请求%s次】, pin=%s，logId=%s", ip, ONE_MINUTE_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                            return this.buildRateLimitResult(binding.getVariables());
                        }
                        String tenMinuteKey = "doctor_comment_ten_minute_rate_limit_ip:"+ip;
                        Boolean checkResult2 = this.checkRateLimit(tenMinuteKey, 60*10L, TEN_MINUTE_MAX_REQUEST_COUNT);
                        if (!checkResult2) {
                            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，ip【%s】请求频率过高触发限制【每10分钟限制请求%s次】, pin=%s，logId=%s", ip, TEN_MINUTE_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                            return this.buildRateLimitResult(binding.getVariables());
                        }
                        String oneHourKey = "doctor_comment_one_hour_rate_limit_ip:"+ip;
                        Boolean checkResult3 = this.checkRateLimit(oneHourKey, 60*60L, ONE_HOUR_MAX_REQUEST_COUNT);
                        if (!checkResult3) {
                            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，ip【%s】请求频率过高触发限制【每1小时限制请求%s次】, pin=%s，logId=%s", ip, ONE_HOUR_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                            return this.buildRateLimitResult(binding.getVariables());
                        }
                        String fourHourKey = "doctor_comment_four_hour_rate_limit_ip:"+ip;
                        Boolean checkResult4 = this.checkRateLimit(fourHourKey, 60*60*4L, FOUR_HOUR_MAX_REQUEST_COUNT);
                        if (!checkResult4) {
                            Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，ip【%s】请求频率过高触发限制【每4小时限制请求%s次】, pin=%s，logId=%s", ip, FOUR_HOUR_MAX_REQUEST_COUNT, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                            return this.buildRateLimitResult(binding.getVariables());
                        }
                    }

                    // 处理pageNo和pageSize限制
                    if (jsonObject.containsKey("genericParam")) {
                        Map<String, Object> genericParamMap = (Map<String, Object>) jsonObject.get("genericParam");
                        List<Map<String, Object>> queryParamList = (List<Map<String, Object>>) genericParamMap.get("queryParam");
                        if (CollectionUtil.isNotEmpty(queryParamList) && Objects.nonNull(queryParamList.get(0))) {
                            Map<String, Object> queryParam = queryParamList.get(0);

                            if (queryParam.containsKey("pageNo") && Boolean.TRUE) {
                                Integer pageIndex = (Integer) queryParam.get("pageNo");
                                if (pageIndex > MAX_PAGE_INDEX) {
                                    result.put("checkResult", Boolean.FALSE);
                                    result.put("resultInfo", JsfResultUtil.buildJsfResult(AppBusinessErrorCode.HAVE_NO_DATA));
                                    logger.error("PageFloorParamPrecheckScript->pageIndex查询页码过大！pageIndex={} ", pageIndex);
                                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，查询页码过大触发限制, 当前请求页码%s, 限制最大支持%s，pin=%s，logId=%s", pageIndex, MAX_PAGE_INDEX, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                                    return result;
                                }
                            }

                            if (queryParam.containsKey("pageSize") && Boolean.TRUE) {
                                Integer pageSize = (Integer) queryParam.get("pageSize");
                                if (pageSize > MAX_PAGE_SIZE) {
                                    result.put("checkResult", Boolean.FALSE);
                                    result.put("resultInfo", JsfResultUtil.buildJsfResult(AppBusinessErrorCode.HAVE_NO_DATA));
                                    logger.error("PageFloorParamPrecheckScript->pageSize查询每页条数过大！pageSize={} ", pageSize);
                                    Profiler.businessAlarm("UmpCustom_param_pre_check_error", String.format("医生评价列表接口，查询每页条数过大触发限制, 当前请求每页条数%s, 限制最大支持%s，pin=%s，logId=%s", pageSize, MAX_PAGE_SIZE, binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
                                    return result;
                                }
                            }

                        }

                    }

                }
            }
        } catch (Exception e) {
            logger.error("PageFloorParamPrecheckScript error=", e);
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
            logger.error("PageFloorParamPrecheckScript->请求频率过高！rateLimitKey={} ", rateLimitKey);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    private void monitorUp(Map params) {
        try {
            logger.info("PageFloorParamPrecheckScript->monitor upupup!");
            CompletableFuture.runAsync(() -> monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("PageFloorParamPrecheckScript")
                    .businessData(params)
                    .level("2")
                    .userPin(Objects.isNull(params.get("pin")) ? "" : params.get("pin").toString())
                    .businessQuota("恶意请求趋势监控")
                    .traceId(TraceUtils.getTraceId())
                    .build()));
        } catch (Exception e) {
            logger.error("PageFloorParamPrecheckScript->monitorUp->error=", e);
        }
    }
}
