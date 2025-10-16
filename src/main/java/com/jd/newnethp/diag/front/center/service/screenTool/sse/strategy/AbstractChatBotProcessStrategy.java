package com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy;

import cn.hutool.core.map.MapUtil;
import com.google.common.collect.Maps;
import com.jd.jdbc.common.util.CollectionUtils;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemConfigInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.enums.ChatbotSseResponseEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotSseApiResponseData;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.convert.ChatbotSseResponseDataConvert;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.flow.ChatbotFlowOrchestrationExecutionService;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotCompletionsEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotCommonChatMessageBuildUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotShuntRuleUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.ump.profiler.CallerInfo;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName AbstractChatBotProcessStrategy
 * @Author gaoyanguo3
 * @Description
 * @Date 13:30 2025/4/14
 **/
@Slf4j
public abstract class AbstractChatBotProcessStrategy implements ChatbotProcessStrategy {

    @Autowired
    private ChatbotShuntRuleUtils chatbotShuntRuleUtils;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private ScreenItemConfigInfoCacheService screenItemConfigInfoCacheService;

    @Autowired
    private ChatbotFlowOrchestrationExecutionService chatbotFlowOrchestrationExecutionService;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    @Autowired
    private JimRedisService jimRedisService;


    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();


    @Override
    public void process(ChatbotStreamRequestParam requestParam, HttpServletResponse response) {
        log.info("ChatBotStreamingProcessServiceImpl.chatbotStreamHandler  start");
        ProcessContext context = new ProcessContext(requestParam);
        Long streamItemId = context.getScreenItemId();
        CallerInfo callerInfo = UmpUtil.getInstance().start("ChatBotStreamingProcessService.chatbotStreamHandler.sse");
        CallerInfo itemIdcallerInfo = UmpUtil.getInstance().start("ChatBotStreamingProcessService.chatbotStreamHandler.sse_"+streamItemId);
        CallerInfo sseFirstCharItemIdCallerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREEN_TOOL_SSE_FIRST_CHAR+"_"+streamItemId);
        context.setSseFirstCharItemIdCallerInfo(sseFirstCharItemIdCallerInfo);

        StreamEventSourceListener listener;
        String traceId = TraceUtils.getTraceId();
        context.setTraceId(traceId);
        context.setStartTime(System.currentTimeMillis());
        context.setResponse(response);
        Map<String,Object>  monitorMap = ChatBotMonitorContextHolder.getMonitorInfo();
        if (MapUtil.isNotEmpty(monitorMap)){
            monitorMap.put("useNewFlow",false);
        }
        try {
            // 娇艳参数
            this.checkParam(context);

            // 1: 查询ducc流程配置
            ScreenItemInfo templateItemInfo = screenItemConfigInfoCacheService.getScreenItemConfig(streamItemId);
            if (Objects.isNull(templateItemInfo)) {
                log.error("AbstractChatBotProcessStrategy.process 流程Id ducc没有配置");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            // 基础的参数校验

            context.setTemplateItemInfo(templateItemInfo);

            // 2: 获取或者校验检测Id信息
            ScreenItemInfo screenItemInfo = this.getScreenItemInfo(context);
            context.setScreenItemInfo(screenItemInfo);

            // 获取listener
            listener = getEventSourceListener(context);
            context.setListener(listener);

            // 3: 调用主脚本
            log.info("ChatBotStreamingProcessServiceImpl.chatbotStreamHandler  RecordExtInfo:{}",screenItemInfo.getRecordExtInfo());
            Object aiFlowObj = ScreenRecordUtil.getFromExtInfo(screenItemInfo.getRecordExtInfo(), "aiFlow");
            log.info("com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy.AbstractChatBotProcessStrategy.executeFlow aiFlowObj={}",aiFlowObj);
            if(Objects.equals(aiFlowObj,true)){
                // 写消息缓存标记
                if (MapUtil.isNotEmpty(monitorMap)){
                    monitorMap.put("useNewFlow",true);
                }
                recordUserMsgFlag(screenItemInfo);
                this.executeFlow(context, listener);
            }else{
                this.executeMainVega(context, listener);
            }

            // 4： 执行核心业务逻辑
            this.doProcess(context);


        } catch (Throwable ex) {
            log.error("AbstractChatBotProcessStrategy.process ex", ex);
            context.setError(true);
            context.setEvaluate(false);
            UmpUtil.getInstance().error(callerInfo);
            UmpUtil.getInstance().error(itemIdcallerInfo);
        } finally {
            try {
                if (context.isSseHaveError() || context.isError()) {
                    UmpUtil.getInstance().error(callerInfo);
                    UmpUtil.getInstance().error(itemIdcallerInfo);
                    context.setEvaluate(false);
                }
                // 响应END
                this.handlerResponseEndData(context);

                // 写缓存
                this.writeCacheAndSessionContext(context);

                this.handlerCustomBeforeProcess(context);
                listener = context.getListener();
                Boolean isEvaluate = listener.getVariable("isEvaluate", Boolean.class);
                if (Objects.nonNull(isEvaluate)) {
                    context.setEvaluate(isEvaluate);
                }
                // 处理高亮词
                context.setFinalHighLightWordsText(context.getFinalText());
                this.handlerHighLightWords(context);

                // 写咚咚
                this.handlerWriteDongDong(context);

                // 自定义后置处理器，只要处理后置扫尾工作
                this.handlerCustomPostProcess(context);
            } finally {
                monitorMap.put("allAttachmentList",context.getAttachments());
                monitorMap.put("customBizMap",context.getCustomBizMap());
                monitorMap.put("finalContext",context.getFinalText());
                monitorMap.put("supportEvaluate",context.isEvaluate());
                monitorMap.put("isError",context.isError());
                reportMonitor(context);
                UmpUtil.getInstance().end(callerInfo);
                UmpUtil.getInstance().end(itemIdcallerInfo);
            }
            log.info("AbstractChatBotProcessStrategy.process finished");
        }
    }

    private void recordUserMsgFlag(ScreenItemInfo screenItemInfo) {
        String recordUserMsgFlagKey = ScreenItemInfo.getRecordUserMsgFlagKey(screenItemInfo.getPin(), screenItemInfo.getScreenRecordId().toString());
        if (!jimRedisService.exsits(recordUserMsgFlagKey)) {
            Long duration = screenItemInfo.getRecordStrategyDurationSecond();
            jimRedisService.setEx(recordUserMsgFlagKey, "1", duration, TimeUnit.SECONDS);
        }
    }

    private void handlerCustomBeforeProcess(ProcessContext context) {
        try {
            StreamEventSourceListener listener = context.getListener();
            boolean evaluate = context.isEvaluate();
            listener.putVariable("isEvaluate",evaluate);
            ScreenItemInfo templateItemInfo = context.getTemplateItemInfo();
            Map<String, Map<String, Object>> screenDetailsExt = templateItemInfo.getScreenDetailsExt();
            Map<String, Object> map = screenDetailsExt.getOrDefault("chatbotHandlerCustomBeforeDongDong", new HashMap<>());
            if (CollectionUtils.isEmpty(map)){
                return;
            }
            String executeVega = map.keySet().iterator().next();
            if (StringUtil.isEmpty(executeVega)){
                return;
            }
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("chatbotSseListener", listener);
            faasParam.put("finalText", context.getFinalText());
            vegaService.executeScript(executeVega, faasParam);
        }catch (Throwable ex) {
            log.error("AbstractChatBotProcessStrategy.handlerCustomBeforeProcess ex", ex);
        }

    }

    private void executeFlow(ProcessContext context, StreamEventSourceListener listener) {
        log.info("com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy.AbstractChatBotProcessStrategy.executeFlow start");
        Map<String, Object> paramMap = Maps.newConcurrentMap();
        if (Objects.nonNull(context.getUserPin())){
            paramMap.put("userPin", context.getUserPin());
        }
        if (Objects.nonNull(context.getScreenItemInfo().getChatBotPin())){
            paramMap.put("chatBotPin", context.getScreenItemInfo().getChatBotPin());
        }
        paramMap.put("chatbotSseListener", listener);
        ChatbotFlowProcessContext chatbotFlowProcessContext =new ChatbotFlowProcessContext();
        context.setProcessContext(chatbotFlowProcessContext);
        paramMap.put("flowContext", chatbotFlowProcessContext);

        aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(()->{
            chatbotFlowOrchestrationExecutionService.chatBotFlowProcess(paramMap);
        });

    }


    protected void reportMonitor(ProcessContext context) {
        // 监控上报逻辑
        try {
            long startTime = context.getStartTime();
            Map<String, Object> monitorParams = new HashMap<>();
            monitorParams.put("param", context.getRequestParam());
            monitorParams.put("text", context.getFinalHighLightWordsText());
            monitorParams.put("attachment", context.getAttachments());
            monitorParams.put("isError", context.isError());
            monitorParams.put("startTime", startTime);
            monitorParams.put("endTime", System.currentTimeMillis());
            monitorParams.put("executeTime", System.currentTimeMillis() - startTime);
            monitorParams.put("streamChatId",context.getStreamChatId());
            Long screenRecordId = context.getScreenRecordId();
            if (Objects.isNull(screenRecordId)) {
                screenRecordId = context.getScreenItemInfo().getScreenRecordId();
            }
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("ChatBotStreamingProcessService.chatbotStreamHandler")
                    .businessData(monitorParams)
                    .orderId(String.valueOf(screenRecordId))
                    .diagId(String.valueOf(context.getScreenItemId()))
                    .traceId(TraceUtils.getTraceId())
                    .userPin(context.getUserPin())
                    .extendExt(System.currentTimeMillis())
                    .businessQuota("SSE-流程结束").level("1").build());
        } catch (Throwable ex) {

        }
    }

    /**
     * 获取要执行的listener
     *
     * @param context
     * @return
     */
    private StreamEventSourceListener getEventSourceListener(ProcessContext context) {
        Boolean isStream = context.getIsStream();
        StreamEventSourceListener listener;
        ScreenItemInfo screenItemInfo = context.getScreenItemInfo();
        ChatbotStreamRequestParam requestParam = context.getRequestParam();
        String traceId = context.getTraceId();

        if (isStream) {
            listener = new ChatbotStreamEventSourceListener(screenItemInfo, requestParam, traceId);
        } else {
            listener = new ChatbotCompletionsEventSourceListener(screenItemInfo, requestParam, traceId);
        }
        return listener;
    }

    /**
     * 获取执行的主脚本
     *
     * @param context
     * @return
     */
    private void executeMainVega(ProcessContext context, StreamEventSourceListener listener) {
        ScreenItemInfo templateItemInfo = context.getTemplateItemInfo();
        Map<String, Map<String, Object>> screenDetailsExt = templateItemInfo.getScreenDetailsExt();
        Map<String, Object> map = screenDetailsExt.getOrDefault("chatbotMainMsgBackSourceVega", new HashMap<>());
        String  executeVega = "RobotChatbotSseChatVega";
        if (!CollectionUtils.isEmpty(map)){
           executeVega = map.keySet().iterator().next();
        }

        log.info("AbstractChatBotProcessStrategy.executeMainVega==executeVega={}",executeVega);

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("param", context.getScreenItemInfo());
        faasParam.put("userPin", context.getUserPin());
        faasParam.put("chatBotPin", context.getScreenItemInfo().getChatBotPin());
        CommonChatMessage chatMessage = ChatbotCommonChatMessageBuildUtil.buildCommonChatMessage(context.getRequestParam());
        faasParam.put("chatMessage", chatMessage);
        faasParam.put("chatbotSseListener", listener);
        vegaService.executeScript(executeVega, faasParam);
    }

    protected abstract void  checkParam(ProcessContext processContext);
    /**
     * 获取或者生成检测id
     *
     * @param context
     * @return
     */
    protected abstract ScreenItemInfo getScreenItemInfo(ProcessContext context);

    /**
     * 业务处理
     *
     * @param context
     */
    protected abstract void doProcess(ProcessContext context);

    /**
     * 写咚咚消息
     *
     * @param context
     */
    protected abstract void writeCacheAndSessionContext(ProcessContext context);

    /**
     * 高亮词处理
     *
     * @param context
     */
    protected abstract void handlerHighLightWords(ProcessContext context);

    /**
     * 处理写咚咚
     *
     * @param context
     */
    protected abstract void handlerWriteDongDong(ProcessContext context);

    /**
     * 处理输出
     *
     * @param context
     */
    protected abstract void handlerResponseEndData(ProcessContext context);



    /**
     * 自定义后置处理
     *
     * @param context
     */
    protected abstract void handlerCustomPostProcess(ProcessContext context);
    /**
     * 构建各种数据
     *
     * @param param
     * @param msg
     * @return
     */
    protected static ChatbotSseApiResponseData getErrorEndSseResponseData(ChatbotStreamRequestParam param, String msg) {
        ChatbotSseApiResponseData responseData = ChatbotSseResponseDataConvert.getErrorChatbotSseApiResponseData(msg, param.getStreamChatId(), TraceUtils.getTraceId(), param.getScreenRecordId(), param.getSid(), msg);
        return responseData;
    }

    protected static ChatbotSseApiResponseData getTextSseResponseData(ChatbotStreamRequestParam param, String text, Object attachment, Boolean isEnd, String responseType) {
        ChatbotSseApiResponseData responseData = ChatbotSseResponseDataConvert.getSuccessChatbotSseApiResponseData(text, attachment, responseType, isEnd,
                param.getStreamChatId(), TraceUtils.getTraceId(), param.getScreenRecordId(), param.getSid());
        return responseData;
    }

    protected static ChatbotSseApiResponseData getSuccessEndSseResponseData(ChatbotStreamRequestParam param, String text) {
        ChatbotSseApiResponseData responseData = ChatbotSseResponseDataConvert.getSuccessChatbotSseApiResponseData(text, null, ChatbotSseResponseEnum.TEXT.getType(), true,
                param.getStreamChatId(), TraceUtils.getTraceId(), param.getScreenRecordId(), param.getSid());
        return responseData;
    }


    /**
     * response 响应
     *
     * @param response
     * @param responseJson
     */
    @SneakyThrows
    protected void sseResponseJson(HttpServletResponse response, Object responseJson) {
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        PrintWriter writer = response.getWriter();
        writer.println("data: " + ChatbotJsonUtils.toJSONString(responseJson));
        // 这里必须是空行，代表是一行消息的结束
        writer.println();
        writer.flush();
    }


    /**
     * 非流式响应
     *
     * @param code
     * @param msg
     * @param response
     */
    @SneakyThrows
    protected void handlerCompletionsResponse(String code, String msg, Object responseData, HttpServletResponse response) {
        JsfResult<Object> jsfResult = new JsfResult<>();
        jsfResult.setCode(code);
        jsfResult.setMsg(msg);
        jsfResult.setData(responseData);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpStatus.OK.value());
        response.getWriter().write(ChatbotJsonUtils.toJSONString(jsfResult));
    }


    protected static void handlerAttachmentList(ChatbotSseApiResponseData data, ProcessContext context) {
        // 3.5、处理卡片数据
        if (Objects.equals(data.getResponseType(), ChatbotSseResponseEnum.ATTACHMENT.getType())) {
            Object attachment = data.getAttachment();
            context.addAttachment(attachment);
        }
    }


    protected static void handlerCustomBizMap(ChatbotSseApiResponseData data, ProcessContext context){
        Map<String,Object> customBiz = data.getCustomBiz();
        if (MapUtils.isNotEmpty(customBiz)){
            context.putCustomBizMap(customBiz);
        }

    }

    protected static void handlerIntentAttachmentList(ChatbotSseApiResponseData data, ProcessContext context) {
        if (Objects.equals(data.getResponseType(), ChatbotSseResponseEnum.INTENT_ATTACHMENT.getType())) {
            Object attachment = data.getAttachment();
            context.addIntentAttachment(attachment);
        }
    }

}
