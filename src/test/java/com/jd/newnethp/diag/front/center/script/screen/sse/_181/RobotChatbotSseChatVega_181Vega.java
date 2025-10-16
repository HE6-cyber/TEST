package com.jd.newnethp.diag.front.center.script.screen.sse._181;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.jdbc.common.util.CollectionUtils;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.SecurityUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * sse chat主脚本
 */
public class RobotChatbotSseChatVega_181Vega extends SingletonScript {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Resource
    private ExecutorService aiStreamChatTTLThreadPoolTaskExecutor;

    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private ScreenItemInfoCacheService itemInfoCacheService;

    @Autowired
    private VegaService vegaService;

    private static final String ERROR_TEXT = "哎呀，不好意思，网络开小差了，请稍后再试试吧。";

    private static final String SECRET_KEY = "0e7a0c14a0527dbd9c4f2l90z04b01f6";

    /**
     * 监控提报
     */
    private BusinessMonitor monitor = BusiLoggerFactory.getLogger();


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSseChatVega_181Vega-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        StreamEventSourceListener listener = null;
        Map<String, Object> monitorMap = ChatBotMonitorContextHolder.getMonitorInfo();
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("RobotChatbotSseChatVega_181Vega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            String chatCode = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "chatCode");
            logger.info("RobotChatbotSseChatVega_181Vega-->chatCode={}", chatCode);

            //消息体
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            logger.info("RobotChatbotSseChatVega_181Vega.run | chatMessage:{}", JSON.toJSONString(chatMessage));

            if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
                listener = (StreamEventSourceListener) chatbotSseListener;
            }
            Map<String, Object> monitorParams = new HashMap<>();
            String businessQuota = "";
            ChatbotBizCodeEnum bizCodeEnum = null;
            boolean isFinish = false;
            if (chatMessage != null) {
                // 1: 公共逻辑处理
                JSONObject bizDataObj = RobotMsgParseUtil.parseBizDataObj(chatMessage);
                if (Objects.nonNull(bizDataObj)) {
                    listener.putVariable("customBiz", bizDataObj);
                }
                String bizCode = null;
                if (Objects.nonNull(bizDataObj) && bizDataObj.containsKey("bizCode")) {
                    bizCode = bizDataObj.getString("bizCode");
                    logger.info("RobotChatbotSseChatVega_181Vega.run | bizCode:{}", bizCode);
                    bizCodeEnum = ChatbotBizCodeEnum.fromCode(bizCode);
                }

                if (bizCodeEnum == null || !Arrays.asList("sendGift", "openBlindBox", "giftSelect", "personalNutritionPlan").contains(bizCodeEnum.getCode())) {
                    String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNum(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
                    Long inc = jimRedisService.inc(turnNumKey);
                    logger.info("RobotChatbotSseChatVega_181Vega->run,inc={}", inc);
                }
                //记录当前检测记录最后一条用户消息
                String screenRecordLastUserMsgKey = RobotRedisKeyUtil.getScreenRecordLastUserMsgKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin());
                String content = null;
                String msgContent = chatMessage.getBody().getContent();
                if (StringUtil.isNotEmpty(msgContent) && "text".equals(chatMessage.getBody().getType())) {
                    content = msgContent;
                } else if (StringUtil.isNotEmpty(msgContent) && "template2".equals(chatMessage.getBody().getType())) {
                    final JSONObject jsonObject = JSON.parseObject(msgContent);
                    content = jsonObject.getString("text");
                }
                if (Objects.nonNull(content)) {
                    monitorMap.put("userQuery", content);
                }
                if (StringUtil.isNotBlank(content)) {
                    logger.info("RobotChatbotSseChatVega_181Vega.run | screenRecordLastUserMsgKey:{}", screenRecordLastUserMsgKey);
                    jimRedisService.setEx(screenRecordLastUserMsgKey, content, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
                    String lastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
                    jimRedisService.setEx(lastChiefComplaintKey, content, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
                    if (StringUtil.isNotBlank(chatCode) && StringUtil.isBlank(bizCode)) {
                        String userContentByRecord = RobotRedisKeyUtil.getUserContentListKey(chatCode, screenItemInfo.getPin());
                        String userContentListString = jimRedisService.hGet(userContentByRecord, "content");
                        if (StringUtil.isBlank(userContentListString)) {
                            userContentListString = content;
                            jimRedisService.hSet(userContentByRecord, "content", userContentListString);
                            jimRedisService.expire(userContentByRecord, screenItemInfo.getRecordStrategyDurationSecond());
                            logger.info("RobotChatbotSseChatVega_181Vega.run | userContentByRecord:{},userContentListString:{},second:{}", userContentByRecord, userContentListString, screenItemInfo.getRecordStrategyDurationSecond());
                        }
                    }
                }
                // 写消息缓存标记
                String recordUserMsgFlagKey = ScreenItemInfo.getRecordUserMsgFlagKey(screenItemInfo.getPin(), screenItemInfo.getScreenRecordId().toString());
                if (!jimRedisService.exsits(recordUserMsgFlagKey)) {
                    Long duration = screenItemInfo.getRecordStrategyDurationSecond();
                    jimRedisService.setEx(recordUserMsgFlagKey, "1", duration, TimeUnit.SECONDS);
                }

                // 2: 前置处理器
                Map<String, Object> preProcessorMap = screenItemInfo.getScreenDetailsExt().get("ChatbotSseChatPreProcessVega");
                if (MapUtils.isNotEmpty(preProcessorMap)) {
                    Map<String, Object> faasParam = new HashMap<>();
                    faasParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
                    Map preProcessorresultMap = fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(preProcessorMap.keySet()));
                    isFinish = (boolean) preProcessorresultMap.get("isFinish");
                    logger.info("RobotChatbotSseChatVega_181Vega -> run | preProcessorresultMap:{}", JsonUtil.toJSONString(preProcessorresultMap));
                    if (isFinish) {
                        listener.onEndEvent();
                    }
                }

                // 二次获取下bizCode
                if (Objects.isNull(bizCodeEnum)) {
                    bizCode = listener.getVariable("bizCode", String.class);
                    logger.info("RobotChatbotSseChatVega_181Vega -> run | bizCode:{}", bizCode);
                    bizCodeEnum = ChatbotBizCodeEnum.fromCode(bizCode);
                }

                // 3: 进入bizCode前置处理
                String streamChatId = listener.getParam().getStreamChatId();
                if (StringUtil.isBlank(streamChatId)) {
                    streamChatId = UuidUtils.getUUID();
                }
                ChatModelParam chatModelParam = new ChatModelParam();
                if (!isFinish) {
                    logger.info("RobotChatbotSseChatVega_181Vega -> run | isFinish:{}", isFinish);
                    //解析消息中的标记，执行配置的脚本
                    if (Objects.nonNull(bizCodeEnum)) {
                        logger.info("RobotChatbotSseChatVega_181Vega -> run | 执行配置的脚本:{}", bizCodeEnum);
                        if (!bizCodeEnum.getCode().equals(screenItemInfo.getRobotSceneFlag())) {
                            itemInfoCacheService.updateScreenItemInfoCache(screenItemInfo, bizCodeEnum.getCode(), "RobotChatbotSseChatVega_177Vega");
                        }
                        businessQuota = "收到用户消息进入流程" + bizCodeEnum.getName();
                        if (Objects.nonNull(bizCodeEnum.getMsgHandlerScript())) {
                            Map<String, Object> checkParam = Maps.newHashMap();
                            checkParam.put("screenItemInfo", screenItemInfo);
                            checkParam.put("chatMessage", chatMessage);
                            checkParam.put("streamChatId", streamChatId);
                            checkParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
                            List<String> scriptList = new ArrayList<>();
                            //二次映射
                            if ("RobotUserHealthyRecordPatientSelectBizVega".equals(bizCodeEnum.getMsgHandlerScript())) {
                                scriptList.add("RobotUserHealthyRecordPatientSelectBizVega_177");
                            } else {
                                scriptList.add(bizCodeEnum.getMsgHandlerScript());
                            }

                            Map msgResult = fassExecuteService.executeFaasScriptList(checkParam, scriptList);
                            if (MapUtils.isNotEmpty(msgResult) && msgResult.containsKey("isFinish")) {
                                isFinish = (Boolean) msgResult.get("isFinish");
                                if (isFinish) {
                                    listener.onEndEvent();
                                } else {
                                    if (msgResult.containsKey("chatModelParam")) {
                                        chatModelParam = (ChatModelParam) msgResult.get("chatModelParam");
                                    }
                                }
                            }
                        }
                    }
                }

                // 4: 进入大模型流程，大模型流程中有回调
                if (!isFinish) {
                    logger.info("RobotChatbotSseChatVega_181Vega -> run | 进入大模型流程");
                    Map<String, Object> resultAddChat = businessStreamChat(streamChatId, screenItemInfo, chatMessage, listener, chatModelParam);
                    map.put("resultAddChatList", Collections.singletonList(resultAddChat));
                    logger.info("RobotChatbotSseChatVega_181Vega->run,resultAddChatList={}", JsonUtil.toJSONString(resultAddChat));
                    businessQuota = "收到用户消息进入模型回复";
                    monitorMap.put("streamParam", chatModelParam);
                    monitorMap.put("chatMessage", chatMessage);
                }

                monitorParams.put("chatMessage", chatMessage);
                monitorParams.put("resultAddChatList", map.get("resultAddChatList"));
            }
            if (MapUtils.isNotEmpty(monitorParams)) {
                monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                        .classMethods("Robot4SseChatVega.run")
                        .businessData(monitorParams)
                        .orderId(screenItemInfo.getScreenRecordId().toString())
                        .diagId(screenItemInfo.getScreenItemId().toString())
                        .traceId(PfinderContext.getInstance().traceId())
                        .userPin(screenItemInfo.getPin())
                        .businessQuota(businessQuota).level("1").build());
            }
        } catch (Exception e) {
            logger.error("RobotChatbotSseChatVega_181Vega#run error", e);
            monitorMap.put("error", true);
            if (Objects.nonNull(e.getMessage())) {
                monitorMap.put("errorMsg", e.getMessage());
            }
            if (listener != null) {
                listener.onLLmTextEvent(ERROR_TEXT, true);
                listener.onEndEvent();
            }
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_Robot4ChatVega_ERROR, String.format("RobotChatbotSseChatVega_181Vega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        } finally {
            logger.info("RobotChatbotSseChatVega_181Vega#run 主脚本执行结束 end");
        }
        return map;
    }


    /**
     * 业务逻辑封装流式消息发送
     */
    private Map<String, Object> businessStreamChat(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, StreamEventSourceListener listener, ChatModelParam chatModelParam) {
        buildStreamParam(streamChatId, screenItemInfo, chatMessage, chatModelParam);
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        String gatewayUrl = null;
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            gatewayUrl = sceneMap.get("gateway_url");
        }
        if (StringUtil.isBlank(gatewayUrl)) {
            gatewayUrl = propertyUtil.getJdh_model_gateway_url();
        }
        //线程池处理
        String finalGatewayUrl = gatewayUrl;
        logger.info("RobotChatbotSseChatVega_181Vega.businessStreamChat finalGatewayUrl ={}", finalGatewayUrl);
        aiStreamChatTTLThreadPoolTaskExecutor.submit(() -> this.llmSseChatCompletions(finalGatewayUrl, chatModelParam, listener, screenItemInfo));
        return MapUtil.empty();
    }

    private void llmSseChatCompletions(String url, ChatModelParam streamParam, StreamEventSourceListener listener, ScreenItemInfo screenItemInfo) {
        logger.info("RobotChatbotSseChatVega_181Vega -> llmSseChatCompletions | url:{},requestParam:{}", url, JSON.toJSONString(streamParam));
        if (StringUtil.isBlank(url) || Objects.isNull(streamParam)) {
            return;
        }
        Map<String, Object> monitorInfo = ChatBotMonitorContextHolder.getMonitorInfo();
        long startTime = System.currentTimeMillis();
        monitorInfo.put("llmStartTime", startTime);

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

        // 生成安全Token
        String token = SecurityUtil.generateToken(SECRET_KEY);

        // 创建post请求方式实例
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("X-Request-Id", streamParam.getStreamChatId());
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");
        httpPost.setHeader("Accept", "text/event-stream");
        httpPost.setHeader("X-Auth-Token", token); // 在Header中传递Token
        Integer streamChatHttpSocketTimeoutSecond = duccUtil.getIntegerConfig(DuccResource.SCREENTOOL_CONFIG, "stream_chat_http_socket_timeout_second", 20000);
        RequestConfig config = RequestConfig.custom().setConnectTimeout(5000).setSocketTimeout(streamChatHttpSocketTimeoutSecond * 1000).setConnectionRequestTimeout(8000).build();
        httpPost.setConfig(config);

        //构造入参
        StringEntity entity = new StringEntity(JSON.toJSONString(internalParams), StandardCharsets.UTF_8);
        entity.setContentEncoding("UTF-8");
        entity.setContentType("application/json");
        httpPost.setEntity(entity);
        CloseableHttpResponse httpResponse;
        StringBuilder contentBuilder = new StringBuilder();
        JSONObject sseCard = null;

        try {
            httpResponse = httpClient.execute(httpPost);
            BufferedReader reader = new BufferedReader(new InputStreamReader(httpResponse.getEntity().getContent()));
            String line;
            //暂存Attachment内容
            String attachmentRedisKey = RobotRedisKeyUtil.getCurrentStreamChatAttachmentRedisKey(streamParam.getStreamChatId());
            while ((line = reader.readLine()) != null) {
                if (StringUtils.isEmpty(line)) {
                    continue;
                }
                logger.info("RobotChatbotSseChatVega_181Vega -> llmCommonSseGateway | line:{}", line);
                if (line.startsWith("data: ")) {
                    line = line.substring(6);
                }

                JSONObject streamingResponseJson = JsonUtil.parseObject(line);
                //1-文本，2-卡片
                Integer responseType = streamingResponseJson.getInteger("responseType");
                if (Objects.equals(responseType, 1)) {
                    String output = streamingResponseJson.getString("text");
                    listener.onLLmTextEvent(output);
                    contentBuilder.append(output);

                    //发送猜你想问
                    JSONArray guessData = streamingResponseJson.getJSONArray("guessData");
                    if (CollectionUtil.isNotEmpty(guessData)) {
                        JSONObject guessCard = buildGuessTraceAsk(guessData);
                        List<JSONObject> attachmentList = new ArrayList<>();
                        attachmentList.add(guessCard);
                        //发卡片
                        listener.onAttachmentEvent(attachmentList);
                    }
                } else if (Objects.equals(responseType, 2)) {
                    JSONArray cardDTOList = streamingResponseJson.getJSONArray("paperCardDTOList");
                    if (cardDTOList != null) {
                        List<JSONObject> attachmentList = new ArrayList<>();

                        sseCard = cardDTOList.getJSONObject(0);
                        logger.info("RobotChatbotSseChatVega_181Vega -> llmCommonSseGateway | cardDTO:{}", sseCard.toString());
                        //根据场景值确定卡片ID
                        String nativeId = "00010287";
                        String sceneCode = sseCard.getString("sceneCode");
                        if (Objects.equals("aiDrugH5", sceneCode)) {
                            nativeId = "00010288";
                        }
                        JSONObject resultAddChat = new JSONObject();
                        resultAddChat.put("code", nativeId);
                        resultAddChat.put("nativeId", nativeId);
                        resultAddChat.put("position", "list");
                        resultAddChat.put("data", sseCard);
                        resultAddChat.put("lastEnd", false);

                        attachmentList.add(resultAddChat);
                        //发卡片
                        listener.onAttachmentEvent(attachmentList);
                    }
                }
            }
            jimRedisService.expire(attachmentRedisKey, 60 * 60 * 24);
            if (StringUtil.isBlank(contentBuilder)) {
                logger.error("RobotChatbotSseChatVega_181Vega -> llmCommonSseGateway | llm answer text is empty!");
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            // 这里在之前先设置进去，要不然在callback后面的埋点数据拿不到
            monitorInfo.put("llmContent", contentBuilder.toString());
////            monitorInfo.put("llmResponseIntent", llmResponse);
//            logger.info("RobotChatbotSseChatVega_181Vega -> llmCommonSseGateway | finish");
////            callBackStreamChatFinish(streamParam, screenItemInfo, listener, internalParams, templateScreenInfo);
//            logger.info("RobotChatbotSseChatVega_181Vega -> llmCommonSseGateway | callBackStreamChatFinish | finish");

        } catch (Exception e) {
            logger.error("RobotChatbotSseChatVega_181Vega -> llmCommonSseGateway | 读取ai内容异常：url={},param={}", url, JsonUtil.toJSONString(streamParam), e);
            UmpUtil.getInstance().error(callerInfo);
            monitorInfo.put("llmError", true);
            if (Objects.nonNull(e.getMessage())) {
                monitorInfo.put("llmErrMsg", e.getMessage());
            }
            //发送结束消息
            String s = contentBuilder.toString();
            if (StringUtil.isBlank(s)) {
                monitorInfo.put("llmErrMsg", "算法没有返回流式文案");
                s = ERROR_TEXT;
            }
            listener.onLLmTextEvent(s, true);
            listener.onEndEvent();
        } finally {
            UmpUtil.getInstance().end(callerInfo);
            monitorInfo.put("llmContent", contentBuilder.toString());
//            monitorInfo.put("llmResponseId", llmResponseId);
//            monitorInfo.put("llmResponseIntent", llmResponse);
            monitorInfo.put("llmEndTime", System.currentTimeMillis());
            monitorInfo.put("llmTotalTime", System.currentTimeMillis() - startTime);
            try {
                if (sseCard != null) {
                    //处理sse中的引用数据
                    Map<Integer, String> chatKeyWords = new HashMap<>();
                    JSONArray jsonArray = sseCard.getJSONArray("retrieveBOList");
                    for (Object object : jsonArray) {
                        String jumpUrl = ((JSONObject) object).getString("jumpUrl");
                        Integer number = ((JSONObject) object).getInteger("number");
                        chatKeyWords.put(number, jumpUrl);
                    }
                    listener.putVariable("chatKeyWords", chatKeyWords);
                }

                bizData.put("endTime", System.currentTimeMillis());
                bizData.put("streamParam", streamParam);
//                bizData.put("llmResponse", llmResponse);
                bizData.put("content", contentBuilder.toString());
//                bizData.put("llmResponseId", llmResponseId);
                monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                        .classMethods("ChatStreamResponseTool.llmSseChatCompletions")
                        .businessData(bizData)
                        .orderId(streamParam.getBusinessId())
                        .diagId(streamParam.getScreenItemId().toString())
                        .traceId(PfinderContext.getInstance().traceId())
                        .userPin(streamParam.getUserPin())
                        .businessQuota("调用医生服务对话接口").level("1").build());

                httpClient.close();
            } catch (IOException e) {
                logger.error("RobotChatbotSseChatVega_181Vega -> llmCommonSseGateway | httpClient 关闭失败：", e);
            }
            listener.onEndEvent();
        }
    }

    private JSONObject buildGuessTraceAsk(JSONArray guessData) {
        List<String> quesList = guessData.toJavaList(String.class);
        if (CollectionUtil.isEmpty(quesList)) {
            return null;
        }
        List<Map<String, Object>> traceQues = new ArrayList<>();
        for (String ques : quesList) {
            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", ques);
            quesObj.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/314318/36/17722/683/6878ca95Fc4087ad0/9511b7941cce22e4.png");
            traceQues.add(quesObj);
        }
        JSONObject dataObj = new JSONObject();
        dataObj.put("title", "您还可以这样问");
        dataObj.put("list", traceQues);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "guessTrackAsk");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }

    private ChatModelParam buildStreamParam(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, ChatModelParam chatModelParam) {
        logger.info("RobotChatbotSseChatVega_181Vega.buildStreamParam screenItemInfo={}", JsonUtil.toJSONString(screenItemInfo));
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenItemInfo.getScreenRecordId());
        param.setUserPin(screenItemInfo.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord == null) {
            logger.error("buildStreamParam -> run | screenRecord is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final String extInfo = screenRecord.getExtInfo();
        if (StringUtil.isBlank(extInfo)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final JSONObject extIn = JSON.parseObject(extInfo);

        final Object chatCode = extIn.get("chatCode");
        if (Objects.isNull(chatCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final String chatbotPin = extIn.getString("chatbotPin");
        if (Objects.isNull(chatbotPin)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        screenItemInfo.setChatBotPin(chatbotPin);
        chatModelParam.setUserPin(screenItemInfo.getPin());
        chatModelParam.setChatBotPin(screenItemInfo.getChatBotPin());
        chatModelParam.setSessionId(screenItemInfo.getSid());
        chatModelParam.setStreamChatId(streamChatId);
        chatModelParam.setBusinessId(screenItemInfo.getScreenRecordId().toString());
        chatModelParam.setScreenItemId(screenItemInfo.getScreenItemId());
        chatModelParam.setModel("Chatbot");
        chatModelParam.setChat_code((String) chatCode);
        chatModelParam.setStream(true);

        Map internalParams = new HashMap();
        internalParams.put("userPin", screenItemInfo.getPin());
        internalParams.put("sceneCode", "doctor_conversation");
        internalParams.put("businessType", "h5DoctorAides");
        Object query = getMessage(chatMessage).getContent();
        internalParams.put("query", query);
        internalParams.put("chatId", chatCode);
        internalParams.put("sseSource", "common_chat");
        internalParams.put("uuid", UUID.randomUUID());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("query", query);
        internalParams.put("generalInfoRetrieveParam", jsonObject);
        internalParams.put("clientId", "paper_h5");
        internalParams.put("deep", 0);
        chatModelParam.setInternalParamters(internalParams);
        logger.info("RobotChatbotSseChatVega_181Vega -> buildStreamParam | chatModelParam:{}", JSON.toJSONString(chatModelParam));
        return chatModelParam;
    }

    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage) {
        ChatModelParam.Message message = new ChatModelParam.Message();
        String type = chatMessage.getBody().getType();

        switch (type) {
            case "text":
                message.setContent(chatMessage.getBody().getContent());
                break;
            case "image":
//                String imgUrl = chatMessage.getBody().getUrl();
//                if (StringUtil.isNotBlank(imgUrl)) {
//                    List<Map> msgList = new ArrayList<>();
//                    Map imgMsg = new HashMap();
//                    imgMsg.put("type", "image_url");
//                    Map urlMap = new HashMap();
//                    urlMap.put("url", imgUrl);
//                    imgMsg.put("image_url", urlMap);
//                    msgList.add(imgMsg);
//                    message.setContent(msgList);
//                }
            case "template2":
            default:
                break;
        }
        logger.info("RobotChatbotSseChatModelParamBuild_178Vega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }

    private void callBackStreamChatFinish(ChatModelParam streamParam, ScreenItemInfo screenItemInfo, StreamEventSourceListener listener, Map internalParams, ScreenItemInfo templateScreenInfo) {
        try {
            if (Objects.isNull(templateScreenInfo)) {
                return;
            }
            Map<String, Object> map = templateScreenInfo.getScreenDetailsExt().get("SseStreamChatEndCallbackVega");
            List<String> chatEndCallbackVega = Collections.singletonList("RobotChatbotSseStreamChatEndCallbackVega");
            if (CollectionUtils.isNotEmpty(map)) {
                chatEndCallbackVega = new ArrayList<>(map.keySet());
            }

            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", screenItemInfo);
            faasParam.put("streamChatFinish", streamParam.getStreamChatId());
            faasParam.put("internalParams", internalParams);
            faasParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
            vegaService.executeScript(chatEndCallbackVega.get(0), faasParam);
        } catch (Throwable ex) {
            logger.error("ChatStreamResponseTool.callBackStreamChatFinish ex", ex);
        }

    }
}