package com.jd.newnethp.diag.front.center.script.screen.common;

import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotChatbotHandlerDetailedQaMonitorInfoVega
 * @Author gaoyanguo3
 * @Description 详细问诊过程的监控上报
 * @Date 15:05 2025/5/20
 **/
public class RobotChatbotHandlerDetailedQaMonitorInfoVega  extends SingletonScript {

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();


    @Override
    public Object run(Binding binding) {
        Map<String,Object> resMap =new HashMap<>();
        logger.info("RobotChatbotHandlerDetailedQaMonitorInfoVega.binding={}", ChatbotJsonUtils.toJSONString(binding));
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        ChatBotDetailQaInfo chatBotDetailQaInfo = (ChatBotDetailQaInfo) binding.getVariable("chatBotDetailQaInfo");
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable("listener");
        Long  screenRecord = (Long) binding.getVariable("screenRecordId");
        try {
            if (Objects.isNull(screenItemInfo)){
                logger.error("RobotChatbotHandlerDetailedQaMonitorInfoVega screenItemInfo 为空");
                return resMap;
            }
            if (Objects.isNull(chatBotDetailQaInfo)){
                logger.error("RobotChatbotHandlerDetailedQaMonitorInfoVega chatBotDetailQaInfo 为空");
                return resMap;
            }

            Map<String,Object>  monitorMap = new HashMap<>();
            monitorMap.put("screen_item_id",screenItemInfo.getScreenItemId());
            monitorMap.put("user_pin",screenItemInfo.getPin());
            monitorMap.put("screen_record_id",screenItemInfo.getScreenRecordId());
            if (Objects.nonNull(listener)){
                String streamChatId = listener.getStreamChatId();
                monitorMap.put("stream_chat_id",streamChatId);
                Map detailedDiagTriageResult =listener.getVariable("detailedDiagTriageResult",Map.class);
                monitorMap.put("triage_result",detailedDiagTriageResult);
            }
            Map<String, Object> monitorInfo = ChatBotMonitorContextHolder.getMonitorInfo();
            logger.info("RobotChatbotHandlerDetailedQaMonitorInfoVega chatBotDetailQaInfo monitorInfo={}",ChatbotJsonUtils.toJSONString(monitorInfo));
            if (Objects.nonNull(monitorInfo)){
                monitorMap.put("llm_response_text",monitorInfo.getOrDefault("llmContent",""));
                monitorMap.put("llm_response_attachments",monitorInfo.getOrDefault("llmResponseIntent",""));
                monitorMap.put("source_type",monitorInfo.getOrDefault("sourceType",""));
            }

            monitorMap.put("diag_id",chatBotDetailQaInfo.getDiagId());
            monitorMap.put("order_id",chatBotDetailQaInfo.getOrderId());
            monitorMap.put("user_stop_scene",chatBotDetailQaInfo.getUserStopScene());
            monitorMap.put("patient_id",chatBotDetailQaInfo.getPatientId());
            monitorMap.put("detailed_id",chatBotDetailQaInfo.getDetailedQaId());
            if (Objects.equals(chatBotDetailQaInfo.getDetailedAaStatus(),"-1")){
                monitorMap.put("detailed_qa_status","end");
            }else {
                Boolean isDetailedQaStart = listener.getVariable("isDetailedQaStart", Boolean.class);
                monitorMap.put("detailed_qa_status",chatBotDetailQaInfo.getDetailedAaStatus());
                if (isDetailedQaStart){
                    monitorMap.put("detailed_qa_status","start");
                }
            }
            Map<String, Object> extInfo = chatBotDetailQaInfo.getExtInfo();
            monitorMap.putAll(extInfo);
            monitorMap.put("detailed_qa_query",chatBotDetailQaInfo.getQuery());
            monitorMap.put("remaining_rounds",chatBotDetailQaInfo.getRemainingRound());
            monitorMap.put("detailed_end_time",chatBotDetailQaInfo.getDetailedEndTime());
            monitorMap.put("detailed_start_time",chatBotDetailQaInfo.getDetailedStartTime());
            monitorMap.put("diag_create_time",chatBotDetailQaInfo.getDiagCreateTime());
            monitorMap.put("diag_end_time",chatBotDetailQaInfo.getDiagEndTime());
            monitorMap.put("llm_intent",chatBotDetailQaInfo.getIntent());
            monitorMap.put("llm_subcommand",chatBotDetailQaInfo.getSubcommand());
            monitorMap.put("current_rounds",chatBotDetailQaInfo.getCurrentRounds());
            long startTime = (long) monitorInfo.getOrDefault("startTime", System.currentTimeMillis());
            monitorMap.put("start_time",startTime);
            monitorMap.put("end_time",System.currentTimeMillis());
            logger.info("RobotChatbotHandlerDetailedQaMonitorInfoVega.run  monitorMap={}", ChatbotJsonUtils.toJSONString(monitorMap));
            if (Objects.isNull(screenRecord)){
                screenRecord = screenItemInfo.getScreenRecordId();
            }
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("RobotChatbotHandlerCancelDiagBusinessVega")
                    .businessData(monitorMap)
                    .orderId(String.valueOf(screenRecord))
                    .diagId(String.valueOf(screenItemInfo.getScreenItemId()))
                    .traceId(TraceUtils.getTraceId())
                    .userPin(screenItemInfo.getPin())
                    .businessQuota("详细问诊流程").level("1").build());
            resMap.put("success",true);
            return resMap;
        }catch (Throwable ex){
            logger.error("RobotChatbotHandlerDetailedQaMonitorInfoVega.run ex",ex);
            return resMap;
        }finally {
            logger.info("RobotChatbotHandlerDetailedQaMonitorInfoVega.run  end");
        }
    }
}
