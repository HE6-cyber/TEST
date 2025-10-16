package com.jd.newnethp.diag.front.center.service.screenTool;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.jdbc.common.util.CollectionUtils;
import com.jd.jmq.client.producer.MessageProducer;
import com.jd.jmq.common.exception.JMQException;
import com.jd.jmq.common.message.Message;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.constants.MqConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.RobotChatQueryInfoParam;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemConfigInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ChatStreamResponseTool {
    /**
     * log
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Value("${chat.stream.url}")
    private String chatStreamUrl;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Resource
    private MessageProducer messageProducerFrontCore;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private FassExecuteService fassExecuteService;


    @Autowired
    private ScreenItemConfigInfoCacheService screenItemConfigInfoCacheService;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private DuccUtil duccUtil;
    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    private static final String ERROR_TEXT = "哎呀，不好意思，网络开小差了，请稍后再试试吧。";
    private static String MSGBACK_SOURCE = "msgBackSource";

    /**
     * 发送智能助手提问回答消息
     *
     * @param param
     */
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool.sendChatStreamContentMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void sendChatStreamContentMessage(ChatStreamParam param) {
        //校验必填参数
        param.checkMustParam();
        //线程池处理
        streamChatThreadPoolTaskExecutor.submit(() -> {
            doSendOperate(param, chatStreamUrl);
        });
    }

    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool.sendChatStreamContentMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void sendChatStreamContentMessage(ChatStreamParam param, String url) {
        //校验必填参数
        param.checkMustParam();
        if (StringUtil.isBlank(url)) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        //线程池处理
        streamChatThreadPoolTaskExecutor.submit(() -> {
            doSendOperate(param, url);
        });
    }

    private void doSendOperate(ChatStreamParam param, String url) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.CHATSTREAMRESPONSETOOL_DOSENDOPERATE);
        long startTime = System.currentTimeMillis();
        String aiUseTimeUmpKey = UmpKeyConstant.CHATSTREAMRESPONSETOOL_DOSENDOPERATE_FIRSTCHAR_PREFIX + param.getSceneCode();
        CallerInfo aiCaller = UmpUtil.getInstance().start(aiUseTimeUmpKey);
        Boolean firstUmpEnd = false;
        //线程池处理
        BufferedReader reader = null;
        CloseableHttpClient httpClient = HttpClients.createDefault();
        StringBuilder builder = new StringBuilder();
        try {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setHeader("Content-type", "application/json;charset=utf-8");
            httpPost.setHeader("accept", "text/event-stream");
            StringEntity entity = new StringEntity(JsonUtil.toJSONString(param), StandardCharsets.UTF_8);
            entity.setContentEncoding("UTF-8");
            entity.setContentType("application/json");
            httpPost.setEntity(entity);
            RequestConfig config = RequestConfig.custom().setConnectTimeout(5000).setSocketTimeout(10000).setConnectionRequestTimeout(8000).build();
            httpPost.setConfig(config);
            HttpResponse httpResponse = httpClient.execute(httpPost);
            reader = new BufferedReader(new InputStreamReader(httpResponse.getEntity().getContent()));
            CharBuffer bos = CharBuffer.allocate(20);
            while (reader.read(bos) != -1) {
                //翻转这个缓冲区。限制设置为当前位置且设置为零
                bos.flip();
                //设置缓冲区的限制
                bos.limit(bos.length());
                String s = bos.toString();
                builder.append(s);
                //清空缓冲区
                bos.clear();
                param.setContent(builder.toString());
                param.setBusinessTime(System.currentTimeMillis());
                param.setIsEnd(0);
                if (StringUtil.isBlank(s)) {
                    continue;
                } else {
                    if (!firstUmpEnd) {
                        UmpUtil.getInstance().end(aiCaller);
                        firstUmpEnd = true;
                    }
                }
                String substring = s.substring(s.length() - 1);
                if (substring.contains("$")) {
                    //单次文本末端出现$,暂停发送。
                    continue;
                }
                sendMessage(param);
            }
//            //发送结束消息
            String s = builder.toString();
            if (StringUtil.isBlank(s)) {
                s = "网络异常，请稍后重试...";
            }
            param.setContent(s);
            param.setBusinessTime(System.currentTimeMillis());
            param.setIsEnd(1);
            sendMessage(param);
            logger.info("ChatStreamResponseTool.sendChatStreamContentMessage，invoke time: {} ms", System.currentTimeMillis() - startTime);
        } catch (Exception e) {
            logger.error("ChatStreamResponseTool.sendChatStreamContentMessage 读取ai内容异常：url={},param={}", url, JsonUtil.toJSONString(param), e);
            //发送结束消息
            String s = builder.toString();
            if (StringUtil.isBlank(s)) {
                s = "网络异常，请稍后重试...";
            }
            param.setContent(s);
            param.setBusinessTime(System.currentTimeMillis());
            param.setIsEnd(1);
            sendMessage(param);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            try {
                if (Objects.nonNull(reader)) {
                    reader.close();
                }
                httpClient.close();
            } catch (IOException e) {
                logger.error("BufferedReader 关闭失败：", e);
            }
            UmpUtil.getInstance().end(callerInfo);
        }
    }


    /**
     * 获取实时消息缓存key
     *
     * @param userPin
     * @param businessScene
     * @param businessId
     * @param chatId
     * @return
     */
    public static String getRealTimeMsgkey(String userPin, String businessScene, String businessId, String chatId) {
        String s = "realTimeMsg_" + userPin + "_" + businessScene + "_" + businessId + "_" + chatId;
        return s.toLowerCase();
    }

    public static String getRealTimeSseMsgkey(String userPin, String businessScene, String chatId) {
        String s = "realTimeMsg_" + userPin + "_" + businessScene + "_" + chatId;
        return s.toLowerCase();
    }


    /**
     * 发送消息
     *
     * @param param
     */
    private void sendMessage(ChatStreamParam param) {
        if (Objects.isNull(param)) {
            return;
        }
        //构建消息对象
        logger.info("ChatStreamResponseTool.sendMessage message : {}", JsonUtil.toJSONString(param));
        Message message = new Message();
        message.setTopic(MqConstant.DIAGFRONT_STREAM_CHAT_TOPIC);
        message.setBusinessId(param.getBusinessId());
        message.setText(JsonUtil.toJSONString(param));
        try {
            messageProducerFrontCore.send(message);
        } catch (JMQException e) {
            logger.error("ChatStreamResponseTool->sendMessage,error", e);
        }
    }

    public void sendChatStreamContentMessage(String url, ChatModelParam streamParam, CommonChatMessage chatMessage) {
        //线程池处理
        streamChatThreadPoolTaskExecutor.submit(() -> llmSseChatCompletions(url, streamParam, chatMessage));
    }


    public void llmSseChatCompletions(String url, ChatModelParam streamParam, CommonChatMessage chatMessage) {
        logger.info("ChatStreamResponseTool -> llmCommonSseGateway | url:{},requestParam:{}", url, JSON.toJSONString(streamParam));
        if (StringUtil.isBlank(url) || Objects.isNull(streamParam)) {
            return;
        }
        //将内部参数取出后清除
        Map internalParams = new HashMap();
        if (MapUtils.isNotEmpty(streamParam.getInternalParamters())) {
            internalParams.putAll(streamParam.getInternalParamters());
            streamParam.setInternalParamters(null);
        }
        //监控点
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_LLMSSECHATCOMPLETIONS + "_" + streamParam.getScreenItemId());
        //构造自定义参数，在导购算法回调搜索商品接口时使用
        Map<String,Object> simpleParam = new HashMap<>();
        simpleParam.put("screenItemId",streamParam.getScreenItemId());
        simpleParam.put("screenRecordId",Long.valueOf(streamParam.getBusinessId()));
        simpleParam.put("streamChatId",streamParam.getStreamChatId());
        streamParam.getParameter().set__proxy_simple_param(simpleParam);

        Map<String, Object> bizData = new HashMap<>();
        bizData.put("startTime", System.currentTimeMillis());
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("X-Request-Id", streamParam.getStreamChatId());
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");
        httpPost.setHeader("accept", "text/event-stream");
        Integer streamChatHttpSocketTimeoutSecond = duccUtil.getIntegerConfig(DuccResource.SCREENTOOL_CONFIG, "stream_chat_http_socket_timeout_second", 20000);
        RequestConfig config = RequestConfig.custom().setConnectTimeout(5000).setSocketTimeout(streamChatHttpSocketTimeoutSecond * 1000).setConnectionRequestTimeout(8000).build();
        httpPost.setConfig(config);

        StringEntity entity = new StringEntity(JSON.toJSONString(streamParam), StandardCharsets.UTF_8);
        entity.setContentEncoding("UTF-8");
        entity.setContentType("application/json");
        httpPost.setEntity(entity);
        CloseableHttpResponse httpResponse;
        StringBuilder contentBuilder = new StringBuilder();
        List<Object> llmResponse = new ArrayList<>();
        ChatStreamParam chatStreamParam = this.convertChatStreamParam(streamParam);
        String llmResponseId = "";
        try {
            List<String> attachmentTypeWhiteList = duccUtil.getListConfig(DuccResource.SCREENTOOL_CONFIG,"attachment_type_white_list",String.class);

            boolean firstFlag = true;
            CallerInfo callerInfoFirstChar = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_LLMSSECHATCOMPLETIONS_FIRST_CHAR + "_" + streamParam.getScreenItemId());
            CallerInfo methodCallerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_LLMSSECHATCOMPLETIONS + "_" + streamParam.getParameter().getOperation_method());
            httpResponse = httpClient.execute(httpPost);
            BufferedReader reader = new BufferedReader(new InputStreamReader(httpResponse.getEntity().getContent()));
            String line;
            outLabel:
            while ((line = reader.readLine()) != null) {
                if (StringUtils.isEmpty(line)) {
                    continue;
                }
                if (line.startsWith("data: ")) {
                    line = line.substring(6);
                }
                if (Objects.equals(line, "[DONE]")) {
                    logger.info("ChatStreamResponseTool -> llmCommonSseGateway | 流式返回结束");
                    chatStreamParam.setIsEnd(1);
                    break;
                }
                logger.info("ChatStreamResponseTool -> llmCommonSseGateway | line:{}", line);
                ChatModelStreamingResponse streamingResponse = JsonUtil.parseObject(line, ChatModelStreamingResponse.class);
                if (!Objects.equals(streamingResponse.getCode(), 0)) {
                    processExceptionText(contentBuilder, streamingResponse);
                }
                List<ChatModelStreamingResponse.Choice> choices = streamingResponse.getChoices();
                if (CollectionUtil.isEmpty(choices)) {
                    continue;
                }
                //当前算法只会返回一个choice
                for (ChatModelStreamingResponse.Choice choice : choices) {
                    ChatModelStreamingResponse.Delta delta = choice.getDelta();
                    if (Objects.nonNull(delta)) {
                        //第一个有效字符返回结束监控点
                        if (firstFlag && StringUtil.isNotBlank(delta.getContent())) {
                            firstFlag = false;
                            UmpUtil.getInstance().end(callerInfoFirstChar);
                            UmpUtil.getInstance().end(methodCallerInfo);
                        }
                        llmResponseId = streamingResponse.getId();
                        contentBuilder.append(delta.getContent());
                        //意图返回,当前算法只会返回一个attachment
                        if (CollectionUtil.isNotEmpty(delta.getAttachment())) {
                            //暂存推荐内容
                            String redisKey = "robot4_attachment_redis_key_" + streamParam.getStreamChatId();
                            for (ChatModelStreamingResponse.Attachment attachment : delta.getAttachment()) {
                                //过滤算法返回的type，仅接收白名单内的type
                                if (CollectionUtil.isNotEmpty(attachmentTypeWhiteList) && !attachmentTypeWhiteList.contains(attachment.getType())) {
                                    continue;
                                }
                                llmResponse.add(attachment);
                                //算法返回指定附件标识，追加模型回复内容，当前算法会再大模型之前返回
                                String appendText = this.appendAnswerText(streamParam, attachment);
                                if(StringUtil.isNotEmpty(appendText)) {
                                    contentBuilder.append(appendText);
                                    continue;
                                }
                                logger.info("ChatStreamResponseTool.llmCommonSseGateway attachment:{}", JSON.toJSONString(attachment));
                                if (Objects.equals(attachment.getType(), "business_signal")) {
                                    //问诊结束
                                    logger.info("ChatStreamResponseTool business_signal push:{}", JSON.toJSONString(attachment));
                                    jimRedisService.lPush(redisKey, JSON.toJSONString(attachment));
                                    JSONArray contentJson = JSON.parseArray(attachment.getContent());
                                    if (!contentJson.isEmpty()) {
                                        for (Object json : contentJson) {
                                            Boolean inquiryEndSignal = JSON.parseObject(JSON.toJSONString(json)).getBoolean("inquiry_end_signal");
                                            if (inquiryEndSignal != null && inquiryEndSignal) {
                                                contentBuilder = new StringBuilder();
                                                contentBuilder.append(streamParam.getConfigMessage());
                                                chatStreamParam.setIsEnd(1);
                                                jimRedisService.setEx("robot4_attachment_business_signal_redis_key_" + streamParam.getStreamChatId(), "1", 3, TimeUnit.DAYS);
                                            }
                                        }
                                    }
                                } else {
                                    boolean intentLimit = false;
                                    //拍照提问第一轮，只露出猜你追问
                                    if (MapUtils.isNotEmpty(internalParams) && ChatbotBizCodeEnum.PICTURE_QUESTION.getCode().equals(internalParams.get("bizCode"))) {
                                        if (internalParams.containsKey("round") && (Integer) internalParams.get("round") == 1) {
                                            if (!"guess_trace_ask".equals(attachment.getType())) {
                                                intentLimit = true;
                                            }
                                        }
                                    }
                                    if (MapUtils.isNotEmpty(internalParams) && ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode().equals(internalParams.get("bizCode"))) {
                                        intentLimit = true;
                                        //隐藏本条消息的评价按钮
                                        chatStreamParam.setIsCustomText(1);
                                    }
                                    if (!intentLimit) {
                                        jimRedisService.lPush(redisKey, JSON.toJSONString(attachment));
                                    }
                                }

                                //处理人工意图文案，算法一次返回所有数据
                                if (Objects.equals(attachment.getType(), "card_chief")) {
                                    final Object o = JSON.parseArray(attachment.getContent()).get(0);
                                    final JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(o));
                                    final JSONArray intentArray = jsonObject.getJSONArray("intent");
                                    if (CollectionUtil.isNotEmpty(intentArray)) {
                                        String currentIntent = (String) intentArray.get(0);
                                        //用于showend时，根据意图设置消息参数
                                        chatStreamParam.setIntent(currentIntent);
                                        //执行脚本
                                        Map<String, Object> checkParam = Maps.newHashMap();
                                        checkParam.put("streamParam", streamParam);
                                        checkParam.put("attachmentItem", jsonObject);
                                        final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotManualIntentTextVega"));
                                        //返回一段文案
                                        String customText = (String) resMap.get("customText");
                                        if (StringUtil.isNoneBlank(customText)) {
                                            contentBuilder = new StringBuilder();
                                            contentBuilder.append(customText);
                                            chatStreamParam.setIsCustomText(1);
                                            chatStreamParam.setIsEnd(1);
                                            //直接打断流程
                                            break outLabel;
                                        }
                                    }
                                }
                            }
                            jimRedisService.expire(redisKey, 60 * 60 * 24 * 3);
                        }
                    }
                }
                if (contentBuilder.length() > 0) {
                    chatStreamParam.setContent(contentBuilder.toString());
                    resetBusinessTimeValue(chatStreamParam);
                    sendMessage(chatStreamParam);
                }
            }
            //以上循环中，如果业务中断，补充发送消息
            if (contentBuilder.length() > 0) {
                chatStreamParam.setContent(contentBuilder.toString());
                resetBusinessTimeValue(chatStreamParam);
            } else {
                logger.error("ChatStreamResponseTool -> llmCommonSseGateway | llm answer text is empty!");
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            sendMessage(chatStreamParam);
            logger.info("ChatStreamResponseTool -> llmCommonSseGateway | finish");

        } catch (Exception e) {
            logger.error("ChatStreamResponseTool -> llmCommonSseGateway | 读取ai内容异常：url={},param={}", url, JsonUtil.toJSONString(streamParam), e);
            UmpUtil.getInstance().error(callerInfo);
            //发送结束消息
            String s = contentBuilder.toString();
            if (StringUtil.isBlank(s)) {
                s = ERROR_TEXT;
            }

            if (MapUtils.isNotEmpty(internalParams) && ChatbotBizCodeEnum.PICTURE_QUESTION.getCode().equals(internalParams.get("bizCode"))) {
                if (internalParams.containsKey("round") && (Integer) internalParams.get("round") == 1) {
                    s = ScreenRecordConstant.CHATBOT_PICTUREQUESTION_ERROR_TEXT;
                }
            }
            chatStreamParam.setContent(s);
            chatStreamParam.setIsEnd(1);
            chatStreamParam.setIsError(true);
            resetBusinessTimeValue(chatStreamParam);
            sendMessage(chatStreamParam);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
            try {
                httpClient.close();
            } catch (IOException e) {
                logger.error("httpClient 关闭失败：", e);
            }
            bizData.put("endTime", System.currentTimeMillis());
            bizData.put("streamParam", streamParam);
            bizData.put("llmResponse", llmResponse);
            bizData.put("content", contentBuilder.toString());
            bizData.put("llmResponseId", llmResponseId);
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("ChatStreamResponseTool.llmSseChatCompletions")
                    .businessData(bizData)
                    .orderId(streamParam.getBusinessId())
                    .diagId(streamParam.getScreenItemId().toString())
                    .traceId(PfinderContext.getInstance().traceId())
                    .userPin(streamParam.getUserPin())
                    .businessQuota("调用算法对话接口").level("1").build());
        }
    }

    /**
     * 动态拼接文案
     * @param streamParam
     * @param attachment
     * @return
     */
    private String appendAnswerText(ChatModelParam streamParam, ChatModelStreamingResponse.Attachment attachment) {
        Map<String, Object> param = Maps.newHashMap();
        param.put("streamParam", streamParam);
        param.put("attachment", attachment);
        final Map resMap = fassExecuteService.executeFaasScriptList(param, Collections.singletonList("RobotChatCustomPrefixTextVega"));
        if (MapUtils.isEmpty(resMap)) {
            return "";
        }
        String customText = (String) resMap.get("customText");
        if (StringUtil.isBlank(customText)) {
            return "";
        }
        return customText;
    }

    private void processExceptionText(StringBuilder contentBuilder, ChatModelStreamingResponse streamingResponse) {
        String llmRiskText = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robotLlmRiskTextConfig", "{}");
        if (StringUtil.isBlank(llmRiskText)) {
            contentBuilder.append(ERROR_TEXT);
            return;
        }
        final JSONObject jsonObject = JSON.parseObject(llmRiskText);
        final String text = jsonObject.getString(String.valueOf(streamingResponse.getCode()));
        if (StringUtil.isNotBlank(text)) {
            contentBuilder.append(text);
        } else {
            final String defaultText = jsonObject.getString("default");
            contentBuilder.append(defaultText);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    private void resetBusinessTimeValue(ChatStreamParam chatStreamParam) {
        chatStreamParam.setBusinessTime(System.currentTimeMillis());
        HashMap<String, Object> infoMap = new HashMap<>();
        infoMap.put("streamChatId", chatStreamParam.getChatId());
        infoMap.put("screenRecordId", chatStreamParam.getBusinessId());
        infoMap.put("businessTime", chatStreamParam.getBusinessTime());
        chatStreamParam.setInfo(infoMap);
    }

    private ChatStreamParam convertChatStreamParam(ChatModelParam streamParam) {
        ChatStreamParam chatStreamParam = new ChatStreamParam();
        chatStreamParam.setSceneCode(streamParam.getScene_code());
        chatStreamParam.setUserPin(streamParam.getUserPin());
        chatStreamParam.setSessionId(streamParam.getSessionId());
        chatStreamParam.setPreMessageId(streamParam.getPreMessageId());
        chatStreamParam.setInput(streamParam.getMessages().get(0).getContent().toString());
        chatStreamParam.setChatBotPin(streamParam.getChatBotPin());
        if (CollectionUtil.isNotEmpty(streamParam.getParameter().getSku_info_list())) {
            chatStreamParam.setSkuIdList(streamParam.getParameter().getSku_info_list().stream().map(ChatModelParam.Sku::getSku_id).collect(Collectors.toList()));
        }

        chatStreamParam.setBusinessId(streamParam.getBusinessId());
        chatStreamParam.setChatId(streamParam.getStreamChatId());

        final HashMap<String, Object> infoMap = new HashMap<>();
        infoMap.put("streamChatId", streamParam.getStreamChatId());
        infoMap.put("screenRecordId", streamParam.getBusinessId());
        infoMap.put("businessTime", chatStreamParam.getBusinessTime());
        chatStreamParam.setInfo(infoMap);

        logger.info("ChatStreamResponseTool -> convertChatStreamParam | chatStreamParam:{}", JSON.toJSONString(chatStreamParam));
        return chatStreamParam;
    }


    public void llmSseChatCompletions2(String url, ChatModelParam streamParam, StreamEventSourceListener listener, ScreenItemInfo screenItemInfo) {
        logger.info("ChatStreamResponseTool -> llmSseChatCompletions2 | url:{},requestParam:{}", url, JSON.toJSONString(streamParam));
        if (StringUtil.isBlank(url) || Objects.isNull(streamParam)) {
            return;
        }
        Map<String, Object> monitorInfo = ChatBotMonitorContextHolder.getMonitorInfo();
        long startTime =System.currentTimeMillis();
        monitorInfo.put("llmStartTime",startTime);

        //监控点
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_LLMSSECHATCOMPLETIONS + "_" + streamParam.getScreenItemId());

        //将内部参数取出后清除
        Map internalParams = new HashMap();
        if (MapUtils.isNotEmpty(streamParam.getInternalParamters())) {
            internalParams.putAll(streamParam.getInternalParamters());
            streamParam.setInternalParamters(null);
        }

        Map<String, Object> bizData = new HashMap<>();
        bizData.put("startTime", System.currentTimeMillis());
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("X-Request-Id", streamParam.getStreamChatId());
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");
        httpPost.setHeader("accept", "text/event-stream");
        Integer streamChatHttpSocketTimeoutSecond = duccUtil.getIntegerConfig(DuccResource.SCREENTOOL_CONFIG, "stream_chat_http_socket_timeout_second", 20000);
        RequestConfig config = RequestConfig.custom().setConnectTimeout(5000).setSocketTimeout(streamChatHttpSocketTimeoutSecond * 1000).setConnectionRequestTimeout(8000).build();
        httpPost.setConfig(config);

        StringEntity entity = new StringEntity(JSON.toJSONString(streamParam), StandardCharsets.UTF_8);
        entity.setContentEncoding("UTF-8");
        entity.setContentType("application/json");
        httpPost.setEntity(entity);
        CloseableHttpResponse httpResponse;
        StringBuilder contentBuilder = new StringBuilder();
        List<ChatModelStreamingResponse.Attachment> llmResponse = new ArrayList<>();
        String llmResponseId = "";
        List<String> attachmentTypeWhiteList = duccUtil.getListConfig(DuccResource.SCREENTOOL_CONFIG, "attachment_type_white_list", String.class);
        Long screenItemId = screenItemInfo.getScreenItemId();
        ScreenItemInfo templateScreenInfo = screenItemConfigInfoCacheService.getScreenItemConfig(screenItemId);

        try {
            boolean isFirstAttachment = true;
            boolean firstFlag = true;
            CallerInfo callerInfoFirstChar = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_LLMSSECHATCOMPLETIONS_FIRST_CHAR + "_" + streamParam.getScreenItemId());
            CallerInfo methodCallerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_LLMSSECHATCOMPLETIONS + "_" + streamParam.getParameter().getOperation_method());
            httpResponse = httpClient.execute(httpPost);
            BufferedReader reader = new BufferedReader(new InputStreamReader(httpResponse.getEntity().getContent()));
            String line;
            //暂存Attachment内容
            String attachmentRedisKey = RobotRedisKeyUtil.getCurrentStreamChatAttachmentRedisKey(streamParam.getStreamChatId());
            // 用于跟踪 index=0 是否完成
            boolean index0Completed = false;
            Map<Integer, List<String>> pendingContentMap = new TreeMap<>();
            Set<Integer> newlineAddedIndexes = new HashSet<>(); // 用于跟踪已添加换行符的 index
            boolean emptyContentCheck = true;
            outLabel:
            while ((line = reader.readLine()) != null) {
                if (StringUtils.isEmpty(line)) {
                    continue;
                }
                logger.info("ChatStreamResponseTool -> llmCommonSseGateway2 | line:{}", line);
                if (line.startsWith("data: ")) {
                    line = line.substring(6);
                }
                if (Objects.equals(line, "[DONE]")) {
                    logger.info("ChatStreamResponseTool -> llmCommonSseGateway2 | 流式返回结束");
                    // 在 [DONE] 时，确保已输出所有内容, 只有index0 完成输出，才会处理后面的index
                    if (index0Completed){
                        logger.info("ChatStreamResponseTool -> llmCommonSseGateway2 index0 流式数据响应完成后处理其他index pendingContentMap={}",JsonUtil.toJSONString(pendingContentMap));
                        for (Map.Entry<Integer, List<String>> entry : pendingContentMap.entrySet()) {
                            int index = entry.getKey();
                            if (index != 0 && !newlineAddedIndexes.contains(index)) {
                                listener.onLLmTextEvent("\n\n");
                                contentBuilder.append("\n\n");
                                newlineAddedIndexes.add(index);
                            }
                            for (String content : entry.getValue()) {
                                listener.onLLmTextEvent(content);
                                contentBuilder.append(content);
                            }
                        }
                    }
                    break;
                }
                ChatModelStreamingResponse streamingResponse = JsonUtil.parseObject(line, ChatModelStreamingResponse.class);
                if (!Objects.equals(streamingResponse.getCode(), 0)) {
                    processExceptionText(contentBuilder, streamingResponse);
                }
                llmResponseId = streamingResponse.getId();
                List<ChatModelStreamingResponse.Choice> choices = streamingResponse.getChoices();
                if (CollectionUtil.isEmpty(choices)) {
                    continue;
                }
                //当前算法只会返回一个choice
                for (ChatModelStreamingResponse.Choice choice : choices) {
                    ChatModelStreamingResponse.Delta delta = choice.getDelta();
                    if (Objects.isNull(delta)) {
                        continue;
                    }
                    int index = choice.getIndex();

                    //第一个有效字符返回结束监控点
                    if (index==0 && firstFlag && StringUtil.isNotBlank(delta.getContent())) {
                        firstFlag = false;
                        monitorInfo.put("llmFirstTokenTime",System.currentTimeMillis());
                        monitorInfo.put("llmFirstTokenCostTime",System.currentTimeMillis()-startTime);
                        UmpUtil.getInstance().end(callerInfoFirstChar);
                        UmpUtil.getInstance().end(methodCallerInfo);
                        // 增加首token的逻辑
                        this.handlerFirstTokenBusiness(listener,templateScreenInfo,llmResponse);
                    }
                    if (index == 0) {
                        // 实时输出 index=0 的内容
                        listener.onLLmTextEvent(delta.getContent());
                        contentBuilder.append(delta.getContent());
                        // 如果 index=0 的 finish_reason 是 stop，标记为完成
                        if ("stop".equals(choice.getFinish_reason())) {
                            index0Completed = true;
                            logger.info("ChatStreamResponseTool -> llmCommonSseGateway2 index0输出完成  index0Completed=true");
                        }
                    } else {
                        // 将非 index=0 的内容暂存
                        pendingContentMap.computeIfAbsent(index, k -> new ArrayList<>()).add(delta.getContent());
                    }
                    //意图返回,当前算法只会返回一个attachment
                    if (CollectionUtil.isNotEmpty(delta.getAttachment())) {
                        //算法首先返回意图
                        if (isFirstAttachment) {
                            isFirstAttachment = false;
                            // 增加首意图的其他业务逻辑处理
                            this.handlerSingleIntentBusiness(listener,delta.getAttachment(),templateScreenInfo);
                        }
                        for (ChatModelStreamingResponse.Attachment attachment : delta.getAttachment()) {
                            //过滤算法返回的type，仅接收白名单内的type
                            if (CollectionUtil.isNotEmpty(attachmentTypeWhiteList) && !attachmentTypeWhiteList.contains(attachment.getType())) {
                                continue;
                            }
                            llmResponse.add(attachment);
                            listener.onIntentAttachment(attachment);

                            // 接入自定义的业务逻辑脚本
                            Map<String,Object> customMap = this.handlerCustomBusiness(streamParam, attachment,listener,templateScreenInfo);
                            if(MapUtils.isNotEmpty(customMap) && (boolean)customMap.getOrDefault("isFinish",false)) {
                                emptyContentCheck = false;
                                break outLabel;
                            }

                            logger.info("ChatStreamResponseTool.llmCommonSseGateway2 attachment:{}", JSON.toJSONString(attachment));
                            jimRedisService.lPush(attachmentRedisKey, JSON.toJSONString(attachment));
                            //处理人工意图文案，算法一次返回所有数据
                            if (Objects.equals(attachment.getType(), "card_chief")) {
                                if (processManualIntentText(streamParam, listener, attachment, contentBuilder)) {
                                    break outLabel;
                                }
                            }
                        }
                    }
                }
                // 如果 index=0 已完成，按照 index 顺序输出所有其他内容
                if (index0Completed) {
                    logger.info("ChatStreamResponseTool -> llmCommonSseGateway2  index0Completed完成后，开始其他的index输出 pendingContentMap={}",JsonUtil.toJSONString(pendingContentMap));
                    Iterator<Map.Entry<Integer, List<String>>> iterator = pendingContentMap.entrySet().iterator();

                    while (iterator.hasNext()) {
                        Map.Entry<Integer, List<String>> entry = iterator.next();
                        int index = entry.getKey();
                        // 首次输出非 index=0 的内容前添加换行符
                        if (!newlineAddedIndexes.contains(index)) {
                            listener.onLLmTextEvent("\n\n");
                            contentBuilder.append("\n\n");
                            newlineAddedIndexes.add(index);
                        }
                        for (String content : entry.getValue()) {
                            listener.onLLmTextEvent(content);
                            contentBuilder.append(content);
                        }
                        iterator.remove();  // 输出后移除该 index 的内容
                    }
                }
            }
            jimRedisService.expire(attachmentRedisKey, 60 * 60 * 24);
            if (StringUtil.isBlank(contentBuilder) && emptyContentCheck) {
                logger.error("ChatStreamResponseTool -> llmCommonSseGateway2 | llm answer text is empty!");
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            // 这里在之前先设置进去，要不然在callback后面的埋点数据拿不到
            monitorInfo.put("llmContent",contentBuilder.toString());
            monitorInfo.put("llmResponseIntent",llmResponse);
            logger.info("ChatStreamResponseTool -> llmCommonSseGateway2 | finish");
            listener.putVariable("llmTextResponse",contentBuilder.toString());
            callBackStreamChatFinish(streamParam, screenItemInfo, listener, internalParams,templateScreenInfo);
            logger.info("ChatStreamResponseTool -> llmCommonSseGateway2 | callBackStreamChatFinish | finish");

        } catch (Exception e) {
            logger.error("ChatStreamResponseTool -> llmCommonSseGateway2 | 读取ai内容异常：url={},param={}", url, JsonUtil.toJSONString(streamParam), e);
            UmpUtil.getInstance().error(callerInfo);
            monitorInfo.put("llmError",true);
            if (Objects.nonNull(e.getMessage())){
                monitorInfo.put("llmErrMsg",e.getMessage());
            }
            //发送结束消息
            String s = contentBuilder.toString();
            if (StringUtil.isBlank(s)) {
                monitorInfo.put("llmErrMsg","算法没有返回流式文案");
                s = ERROR_TEXT;
            }
            listener.onLLmTextEvent(s, true);
            listener.onEndEvent();
        } finally {
            UmpUtil.getInstance().end(callerInfo);
            monitorInfo.put("llmContent",contentBuilder.toString());
            monitorInfo.put("llmResponseId",llmResponseId);
            monitorInfo.put("llmResponseIntent",llmResponse);
            monitorInfo.put("llmEndTime",System.currentTimeMillis());
            monitorInfo.put("llmTotalTime",System.currentTimeMillis()-startTime);
            try {
                bizData.put("endTime", System.currentTimeMillis());
                bizData.put("streamParam", streamParam);
                bizData.put("llmResponse", llmResponse);
                bizData.put("content", contentBuilder.toString());
                bizData.put("llmResponseId", llmResponseId);
                monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                        .classMethods("ChatStreamResponseTool.llmSseChatCompletions")
                        .businessData(bizData)
                        .orderId(streamParam.getBusinessId())
                        .diagId(streamParam.getScreenItemId().toString())
                        .traceId(PfinderContext.getInstance().traceId())
                        .userPin(streamParam.getUserPin())
                        .businessQuota("调用算法对话接口").level("1").build());

                httpClient.close();
            } catch (IOException e) {
                logger.error("ChatStreamResponseTool -> llmCommonSseGateway2 | httpClient 关闭失败：", e);
            }
        }
    }

    /**
     * 首意图的业务逻辑处理
     * @param listener
     * @param templateScreenInfo
     * @param attachment
     */
    private void handlerSingleIntentBusiness(StreamEventSourceListener listener, List<ChatModelStreamingResponse.Attachment> attachment,ScreenItemInfo templateScreenInfo) {
        try {
            logger.info("screenTool.ChatStreamResponseTool.handlerSingleIntentBusiness start attachment={}",JsonUtil.toJSONString(attachment));
            if (Objects.isNull(templateScreenInfo)) {
               return;
            }
            Map<String, Object> fassParam = Maps.newHashMap();
            fassParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
            fassParam.put("attachment",attachment);

            Map<String, Object> filterAttachmentMap = templateScreenInfo.getScreenDetailsExt().get("singleIntentBusinessHandlerFass");
            if (CollectionUtils.isEmpty(filterAttachmentMap)){
                return;
            }
            String executeVega = filterAttachmentMap.keySet().iterator().next();
            Object object = vegaService.executeScript(executeVega, fassParam);
            logger.info("screenTool.ChatStreamResponseTool.handlerSingleIntentBusiness.resultMap={}",JsonUtil.toJSONString(object));
        }catch (Throwable ex){
            logger.error("screenTool.ChatStreamResponseTool.handlerSingleIntentBusiness ex",ex);
        }
    }


    /**
     * 首意图的业务逻辑处理
     * @param listener
     * @param templateScreenInfo
     * @param attachment
     */
    private void handlerFirstTokenBusiness(StreamEventSourceListener listener,ScreenItemInfo templateScreenInfo, List<ChatModelStreamingResponse.Attachment> attachment) {
        try {
            logger.info("screenTool.ChatStreamResponseTool.handlerFirstTokenBusiness start attachment={}",JsonUtil.toJSONString(attachment));
            if (Objects.isNull(templateScreenInfo)) {
                return;
            }
            Map<String, Object> fassParam = Maps.newHashMap();
            fassParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
            fassParam.put("attachment",attachment);

            Map<String, Object> filterAttachmentMap = templateScreenInfo.getScreenDetailsExt().get("firstTokenBusinessHandlerFass");
            if (CollectionUtils.isEmpty(filterAttachmentMap)){
                return;
            }
            String executeVega = filterAttachmentMap.keySet().iterator().next();
            Object object = vegaService.executeScript(executeVega, fassParam);
            logger.info("screenTool.ChatStreamResponseTool.handlerFirstTokenBusiness.resultMap={}",JsonUtil.toJSONString(object));
        }catch (Throwable ex){
            logger.error("screenTool.ChatStreamResponseTool.handlerFirstTokenBusiness ex",ex);
        }
    }


    /**
     * 处理自定义业务
     * @param streamParam
     * @param attachment
     * @param listener
     * @param templateScreenInfo
     * @return
     */
    private Map<String,Object> handlerCustomBusiness(ChatModelParam streamParam, ChatModelStreamingResponse.Attachment attachment,
                                         StreamEventSourceListener listener,ScreenItemInfo templateScreenInfo) {
        try {
            if (Objects.isNull(templateScreenInfo)){
                return new HashMap<>();
            }
            Map<String, Object> param = Maps.newHashMap();
            param.put("streamParam", streamParam);
            param.put("attachment", attachment);
            param.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
            Map<String, Object> filterAttachmentMap = templateScreenInfo.getScreenDetailsExt().get("customAttachmentBusinessHandlerFass");
            if (CollectionUtils.isEmpty(filterAttachmentMap)){
                return new HashMap<>();
            }
            String type = attachment.getType();
            String  executeVega = null;
            for (Map.Entry<String, Object> entry : filterAttachmentMap.entrySet()) {
                String key =  entry.getKey();
                String value = (String) entry.getValue();
                if (StringUtil.isNotBlank(value)){
                    List<String>  intentAttachmentList = Arrays.asList(value.split(","));
                    if (intentAttachmentList.contains(type)){
                        executeVega = key;
                        break;
                    }
                }
            }
            if (StringUtil.isBlank(executeVega)){
                return new HashMap<>();
            }

            Object object = vegaService.executeScript(executeVega, param);
            if (Objects.isNull(object)){
                return new HashMap<>();
            }
            return (Map) object;
        }catch (Throwable ex){
            logger.error("ChatStreamResponseTool.handlerCustomBusiness ex",ex);
            return new HashMap<>();
        }
    }

    /**
     * 跑数使用
     * @param url
     * @param streamParam
     * @param queryInfoParam
     */
    public void llmChatCompletions(String url, ChatModelParam streamParam, RobotChatQueryInfoParam queryInfoParam) {
        String taskBatchId = streamParam.getStreamChatId();
        queryInfoParam.setRequestId(UuidUtils.getUUID().toLowerCase());
        logger.info("ChatStreamResponseTool -> llmChatCompletions | url:{},taskBatchId:{},requestParam:{}", url, taskBatchId, JSON.toJSONString(streamParam));
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("X-Request-Id", queryInfoParam.getRequestId());
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");
        httpPost.setHeader("accept", "text/event-stream");
        Integer streamChatHttpSocketTimeoutSecond = duccUtil.getIntegerConfig(DuccResource.SCREENTOOL_CONFIG, "stream_chat_http_socket_timeout_second", 20000);
        List<String> attachmentTypeWhiteList = duccUtil.getListConfig(DuccResource.SCREENTOOL_CONFIG,"rerun_task_attachment_type_white_list",String.class);
        RequestConfig config = RequestConfig.custom().setConnectTimeout(5000).setSocketTimeout(streamChatHttpSocketTimeoutSecond * 1000).setConnectionRequestTimeout(8000).build();
        httpPost.setConfig(config);

        StringEntity entity = new StringEntity(JSON.toJSONString(streamParam), StandardCharsets.UTF_8);
        entity.setContentEncoding("UTF-8");
        entity.setContentType("application/json");
        httpPost.setEntity(entity);
        CloseableHttpResponse httpResponse;
        StringBuilder contentBuilder = new StringBuilder();
        List<ChatModelStreamingResponse.Attachment> attachmentList = new ArrayList<>();
        try {
            httpResponse = httpClient.execute(httpPost);
            BufferedReader reader = new BufferedReader(new InputStreamReader(httpResponse.getEntity().getContent()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (StringUtils.isEmpty(line)) {
                    continue;
                }
                logger.info("ChatStreamResponseTool -> llmChatCompletions | line:{}", line);
                if (line.startsWith("data: ")) {
                    line = line.substring(6);
                }
                if (Objects.equals(line, "[DONE]")) {
                    logger.info("ChatStreamResponseTool -> llmChatCompletions | 流式返回结束");
                    break;
                }
                ChatModelStreamingResponse streamingResponse = JsonUtil.parseObject(line, ChatModelStreamingResponse.class);
                List<ChatModelStreamingResponse.Choice> choices = streamingResponse.getChoices();
                if (CollectionUtil.isEmpty(choices)) {
                    continue;
                }
                //当前算法只会返回一个choice
                for (ChatModelStreamingResponse.Choice choice : choices) {
                    ChatModelStreamingResponse.Delta delta = choice.getDelta();
                    if (Objects.isNull(delta)) {
                        continue;
                    }
                    contentBuilder.append(delta.getContent());
                    //意图返回
                    if (CollectionUtil.isNotEmpty(delta.getAttachment())) {
                        for (ChatModelStreamingResponse.Attachment attachment : delta.getAttachment()) {
                            //过滤算法返回的type，仅接收白名单内的type
                            if (CollectionUtil.isNotEmpty(attachmentTypeWhiteList) && !attachmentTypeWhiteList.contains(attachment.getType())) {
                                continue;
                            }
                            attachmentList.add(attachment);
                        }
                    }
                }
            }
            if (StringUtil.isBlank(contentBuilder)) {
                logger.error("ChatStreamResponseTool -> llmChatCompletions | llm answer text is empty!");
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            queryInfoParam.setAgentResult(JSON.toJSONString(attachmentList));
            queryInfoParam.setLlmAnswerText(contentBuilder.toString());
            logger.info("ChatStreamResponseTool -> llmChatCompletions | callBackStreamChatFinish | finish");
        } catch (Exception e) {
            logger.error("ChatStreamResponseTool -> llmChatCompletions | 读取ai内容异常：url={},param={}", url, JsonUtil.toJSONString(streamParam), e);
            if (StringUtil.isBlank(contentBuilder)) {
                queryInfoParam.setErrorInfo("大模型返回空内容");
            } else {
                queryInfoParam.setErrorInfo(e.getMessage());
            }
        }
        jimRedisService.lPush(taskBatchId, JsonUtil.toJSONString(queryInfoParam));
        jimRedisService.expire(taskBatchId, RedisConstant.ONE_DAYS_IN_SECOND);
    }

    public ChatModelStreamingResponse llmChatCompletion(String url, ChatModelParam streamParam) {
        logger.info("ChatStreamResponseTool -> llmChatCompletion | url:{},requestParam:{}", url, JSON.toJSONString(streamParam));
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("X-Request-Id", UuidUtils.getUUID().toLowerCase());
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");
        httpPost.setHeader("accept", "text/event-stream");
        Integer streamChatHttpSocketTimeoutSecond = duccUtil.getIntegerConfig(DuccResource.SCREENTOOL_CONFIG, "stream_chat_http_socket_timeout_second", 20000);
        RequestConfig config = RequestConfig.custom().setConnectTimeout(5000).setSocketTimeout(streamChatHttpSocketTimeoutSecond * 1000).setConnectionRequestTimeout(8000).build();
        httpPost.setConfig(config);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SCREENTOOL_LLM_CHAT_COMPLETION);
        StringEntity entity = new StringEntity(JSON.toJSONString(streamParam), StandardCharsets.UTF_8);
        entity.setContentEncoding("UTF-8");
        entity.setContentType("application/json");
        httpPost.setEntity(entity);
        CloseableHttpResponse httpResponse;
        StringBuilder contentBuilder = new StringBuilder();
        ChatModelStreamingResponse response = new ChatModelStreamingResponse();
        List<String> attachmentTypeWhiteList = duccUtil.getListConfig(DuccResource.SCREENTOOL_CONFIG, "attachment_type_white_list", String.class);
        try {
            httpResponse = httpClient.execute(httpPost);
            BufferedReader reader = new BufferedReader(new InputStreamReader(httpResponse.getEntity().getContent()));
            String line;
            List<ChatModelStreamingResponse.Attachment> attachmentList = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                if (StringUtils.isEmpty(line)) {
                    continue;
                }
                logger.info("ChatStreamResponseTool -> llmChatCompletion | line:{}", line);
                if (line.startsWith("data: ")) {
                    line = line.substring(6);
                }
                if (Objects.equals(line, "[DONE]")) {
                    logger.info("ChatStreamResponseTool -> llmChatCompletion | 流式返回结束");
                    break;
                }
                ChatModelStreamingResponse streamingResponse = JsonUtil.parseObject(line, ChatModelStreamingResponse.class);
                List<ChatModelStreamingResponse.Choice> choices = streamingResponse.getChoices();
                if (CollectionUtil.isEmpty(choices)) {
                    continue;
                }
                //当前算法只会返回一个choice
                for (ChatModelStreamingResponse.Choice choice : choices) {
                    ChatModelStreamingResponse.Delta delta = choice.getDelta();
                    if (Objects.isNull(delta)) {
                        continue;
                    }
                    contentBuilder.append(delta.getContent());
                    if (CollectionUtil.isNotEmpty(delta.getAttachment())) {
                        //暂存推荐内容
                        for (ChatModelStreamingResponse.Attachment attachment : delta.getAttachment()) {
                            if (CollectionUtil.isNotEmpty(attachmentTypeWhiteList) && !attachmentTypeWhiteList.contains(attachment.getType())) {
                                continue;
                            }
                            attachmentList.add(attachment);
                        }
                    }
                }
            }
            ChatModelStreamingResponse.Choice choice = new ChatModelStreamingResponse.Choice();
            ChatModelStreamingResponse.Delta delta = new ChatModelStreamingResponse.Delta();
            delta.setContent(contentBuilder.toString());
            delta.setAttachment(attachmentList);
            choice.setDelta(delta);
            response.setChoices(Collections.singletonList(choice));
            logger.info("ChatStreamResponseTool -> llmChatCompletion | callBackStreamChatFinish | finish");
        } catch (Exception e) {
            logger.error("ChatStreamResponseTool -> llmChatCompletion | 读取ai内容异常：url={},param={}", url, JsonUtil.toJSONString(streamParam), e);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return response;
    }
    private boolean processManualIntentText(ChatModelParam streamParam, StreamEventSourceListener listener, ChatModelStreamingResponse.Attachment attachment, StringBuilder contentBuilder) {
        final Object o = JSON.parseArray(attachment.getContent()).get(0);
        final JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(o));
        final JSONArray intentArray = jsonObject.getJSONArray("intent");
        if (CollectionUtil.isNotEmpty(intentArray)) {
            //执行脚本
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("streamParam", streamParam);
            checkParam.put("attachmentItem", jsonObject);
            final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotManualIntentTextVega"));
            //返回一段文案
            String customText = (String) resMap.get("customText");
            if (StringUtil.isNoneBlank(customText)) {
                listener.onLLmTextEvent(customText);
                contentBuilder.append(customText);
                //直接打断流程
                return true;
            }
        }
        return false;
    }

    private void callBackStreamChatFinish(ChatModelParam streamParam, ScreenItemInfo screenItemInfo, StreamEventSourceListener listener, Map internalParams,ScreenItemInfo templateScreenInfo) {
        try {
            if (Objects.isNull(templateScreenInfo)){
                return;
            }
            Map<String, Object> map = templateScreenInfo.getScreenDetailsExt().get("SseStreamChatEndCallbackVega");
            List<String> chatEndCallbackVega = Collections.singletonList("RobotChatbotSseStreamChatEndCallbackVega");
            if (CollectionUtils.isNotEmpty(map)){
                chatEndCallbackVega =  new ArrayList<>(map.keySet());
            }

            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", screenItemInfo);
            faasParam.put("streamChatFinish", streamParam.getStreamChatId());
            faasParam.put("internalParams", internalParams);
            faasParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
            vegaService.executeScript(chatEndCallbackVega.get(0),faasParam);
        }catch (Throwable ex){
            logger.error("ChatStreamResponseTool.callBackStreamChatFinish ex",ex);
        }

    }

}

