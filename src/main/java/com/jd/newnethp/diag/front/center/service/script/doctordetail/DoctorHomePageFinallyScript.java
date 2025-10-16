package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.monitor.MonitorDataHolder;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.SendBotMsgUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 医生主页finally处理逻辑脚本
 *
 * @author pengdeman
 */
public class DoctorHomePageFinallyScript extends SingletonScript {

    private static final BusinessMonitor MONITOR = BusiLoggerFactory.getLogger();

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {

        String pin;
        Long doctorId;
        QueryDoctorDetailParam queryDoctorDetailParam;
        DoctorDetailConfigDTO doctorDetail;
        if (binding.hasVariable("pin")) {
            pin = binding.getVariable("pin").toString();
        } else {
            pin = null;
        }
        if (binding.hasVariable("doctorId")) {
            doctorId = Long.valueOf(binding.getVariable("doctorId").toString());
        } else {
            doctorId = null;
        }
        if (binding.hasVariable("queryDoctorDetailParam")) {
            queryDoctorDetailParam = (QueryDoctorDetailParam) binding.getVariable("queryDoctorDetailParam");
        } else {
            queryDoctorDetailParam = null;
        }
        if (binding.hasVariable("doctorDetail")) {
            doctorDetail = (DoctorDetailConfigDTO) binding.getVariable("doctorDetail");
        } else {
            doctorDetail = null;
        }
        long startTime = (long) binding.getVariable("startTime");
        Map gatewayMap = (Map) binding.getVariable("gatewayMap");
        String rxLogId = MDC.get(SystemConstant.RX_LOGID);
        String nhpTraceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);

        long elapsedTime = System.currentTimeMillis() - startTime;
        int elapsedTimeAlarmConfig = duccUtil.getIntegerConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "doctor_detail_elapsed_time_alarm_config", 500);
        if (elapsedTime > elapsedTimeAlarmConfig) {
            String msg = "医生主页耗时超过"+elapsedTimeAlarmConfig+"ms报警！本次耗时"+elapsedTime+"ms! 注意关注！logId="+ nhpTraceLogId+"_"+rxLogId+"，pin = "+ pin +", doctorId = "+ doctorId;
            SendBotMsgUtil.sendBotMsg(msg, null, "pengdeman", null);
        }
        MonitorDataHolder.addMonitorInfo("elapsedTime", elapsedTime);
        MonitorDataHolder.addMonitorInfo("logId", nhpTraceLogId+"_"+rxLogId);
        this.reportBiMonitor(gatewayMap, queryDoctorDetailParam, doctorDetail);
        MonitorDataHolder.clear();
        return null;
    }

    /**
     * 上报BI监控数据，用于分析医生主页
     * @param gatewayMap 接口网关参数
     * @param queryDoctorDetailParam 接口入参对象
     * @param doctorDetailDTO 接口返回对象
     */
    private void reportBiMonitor(Map gatewayMap, QueryDoctorDetailParam queryDoctorDetailParam, DoctorDetailConfigDTO doctorDetailDTO) {
        try {
            long startTime = System.currentTimeMillis();
            Boolean monitorSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "doctor_detail_monitor_switch", true);
            if (!monitorSwitch) {
                logger.info("DoctorHomePageFinallyScript->reportBiMonitor->上报BI监控数据降级！");
                return;
            }
            MonitorDataHolder.addEvent("医生主页接口执行完毕！耗时："+MonitorDataHolder.getMonitorInfo().get("elapsedTime")+"ms");
            MonitorDataHolder.addMonitorInfo("eventList", MonitorDataHolder.getEventList());
            String userPin = (Objects.nonNull(queryDoctorDetailParam) && StringUtil.isNotBlank(queryDoctorDetailParam.getPin())) ? queryDoctorDetailParam.getPin() : "未登录";
            Map result = new HashMap<>(MonitorDataHolder.getMonitorInfo());
            if (Objects.nonNull(doctorDetailDTO)) {
                ObjectMapper mapper = new ObjectMapper();
                Map response = mapper.convertValue(doctorDetailDTO, Map.class);
                result.putAll(response);
                result.put("response", "接口正常返回");
            } else {
                result.put("response", "接口返回为空");
            }
            MONITOR.infoBusiness(BusiTagMonitor.builder()
                    .classMethods("DoctorHomePageFinallyScript.reportBiMonitor")
                    .businessData(result)
                    .extendExt(gatewayMap)
                    .level("2")
                    .userPin(userPin)
                    .businessQuota("医生主页监控")
                    .traceId(TraceUtils.getTraceId())
                    .build());
            logger.info("DoctorHomePageFinallyScript.reportBiMonitor->耗时：{}ms", System.currentTimeMillis() - startTime);
        } catch (Exception e) {
            logger.error("DoctorHomePageFinallyScript->reportBiMonitor->monitor error=", e);
        }
    }
}
