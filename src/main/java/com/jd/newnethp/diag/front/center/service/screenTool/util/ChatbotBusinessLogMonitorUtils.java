package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName ChatbotBusinessLogMonitorUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 15:22 2025/7/18
 **/
@Slf4j
public class ChatbotBusinessLogMonitorUtils {
    /**
     * 监控提报
     */
    private static final BusinessMonitor monitor = BusiLoggerFactory.getLogger();


    public  static void businessMonitorWithNode(StreamEventSourceListener listener, Map<String,Object> businessData,String nodeId){
        businessMonitorLog(listener,businessData,nodeId);
    }



    public static   void businessMonitor(StreamEventSourceListener listener, Map<String,Object> businessData){
        businessMonitorLog(listener,businessData,null);
    }

    private static void  businessMonitorLog(StreamEventSourceListener listener, Map<String,Object> businessData,String nodeId){
        try {
            if (CollectionUtils.isEmpty(businessData)){
                businessData = new HashMap<>();
            }
            businessData.put("nodeId",nodeId);
            businessData.put("streamChatId",listener.getStreamChatId());
            businessData.put("traceId",TraceUtils.getTraceId());
            businessData.put("monitorType","flow_business_exe");
            Long   screenRecordId =listener.getScreenItemInfo().getScreenRecordId();
            String userPin = listener.getScreenItemInfo().getPin();
            Long  screenItemId = listener.getScreenItemInfo().getScreenItemId();
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("process-execution-engine")
                    .businessData(businessData)
                    .orderId(String.valueOf(screenRecordId))
                    .diagId(String.valueOf(screenItemId))
                    .traceId(TraceUtils.getTraceId())
                    .userPin(userPin)
                    .extendExt(System.currentTimeMillis())
                    .businessQuota("流程引擎-节点执行-核心日志").level("1").build());
        }catch (Throwable ex){
            log.error("ChatbotBusinessLogMonitorUtils.monitor error",ex);
        }
    }

}
