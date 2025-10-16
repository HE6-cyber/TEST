package com.jd.newnethp.diag.front.center.script.screen.sse._179;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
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
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * sse chat主脚本
 */
public class RobotChatbotSseChatVega_179Vega extends SingletonScript {


    @Autowired
    private ChatStreamResponseTool chatStreamResponseTool;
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


    /**
     * 监控提报
     */
    private BusinessMonitor monitor = BusiLoggerFactory.getLogger();


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSseChatVega_179Vega-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        StreamEventSourceListener listener = null;
        Map<String,Object> monitorMap = ChatBotMonitorContextHolder.getMonitorInfo();
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("RobotChatbotSseChatVega_179Vega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            String chatCode = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "chatCode");
            logger.info("RobotChatbotSseChatVega_179Vega-->chatCode={}", chatCode);

            //消息体
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            logger.info("RobotChatbotSseChatVega_179Vega.run | chatMessage:{}", JSON.toJSONString(chatMessage));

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
                if(Objects.nonNull(bizDataObj)) {
                    listener.putVariable("customBiz", bizDataObj);
                }
                String bizCode = null;
                if (Objects.nonNull(bizDataObj) && bizDataObj.containsKey("bizCode")) {
                    bizCode = bizDataObj.getString("bizCode");
                    logger.info("RobotChatbotSseChatVega_179Vega.run | bizCode:{}", bizCode);
                    bizCodeEnum = ChatbotBizCodeEnum.fromCode(bizCode);
                }
                String doctorId = screenItemInfo.getExtInfo().get("doctorId").toString();

                if (bizCodeEnum == null || !Arrays.asList("sendGift", "openBlindBox", "giftSelect", "personalNutritionPlan").contains(bizCodeEnum.getCode())) {
                    String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNum(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
                    Long inc = jimRedisService.inc(turnNumKey);
                    logger.info("RobotChatbotSseChatVega_179Vega->run,inc={}", inc);
                }
                //记录当前检测记录最后一条用户消息
                String screenRecordLastUserMsgKey = RobotRedisKeyUtil.getScreenRecordLastUserMsgKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin());
                String content = null;
                String msgContent = chatMessage.getBody().getContent();
                if (StringUtil.isNotEmpty(msgContent) && "text".equals(chatMessage.getBody().getType())){
                     content = msgContent;
                }else if (StringUtil.isNotEmpty(msgContent) && "template2".equals(chatMessage.getBody().getType())){
                    final JSONObject jsonObject = JSON.parseObject(msgContent);
                    content = jsonObject.getString("text");
                }
                if(Objects.nonNull(content)) {
                    monitorMap.put("userQuery", content);
                }
                if (StringUtil.isNotBlank(content)) {
                    logger.info("RobotChatbotSseChatVega_179Vega.run | screenRecordLastUserMsgKey:{}", screenRecordLastUserMsgKey);
                    jimRedisService.setEx(screenRecordLastUserMsgKey, content, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
                    String lastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
                    jimRedisService.setEx(lastChiefComplaintKey, content, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
                    if(StringUtil.isNotBlank(chatCode) && StringUtil.isBlank(bizCode)){
                        String userContentByRecord = RobotRedisKeyUtil.getUserContentListKey(chatCode, screenItemInfo.getPin());
                        String userContentListString = jimRedisService.hGet(userContentByRecord,"content");
                        if(StringUtil.isBlank(userContentListString)){
                            userContentListString = content;
                            jimRedisService.hSet(userContentByRecord, "content",userContentListString);
                            jimRedisService.expire( userContentByRecord,screenItemInfo.getRecordStrategyDurationSecond());
                            logger.info("RobotChatbotSseChatVega_179Vega.run | userContentByRecord:{},userContentListString:{},second:{}",userContentByRecord,userContentListString,screenItemInfo.getRecordStrategyDurationSecond());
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
                    if (isFinish) {
                        listener.onEndEvent();
                    }
                }

                // 二次获取下bizCode
                if (Objects.isNull(bizCodeEnum)) {
                    bizCode = listener.getVariable("bizCode", String.class);
                    logger.info("RobotChatbotSseChatVega_179Vega -> run | bizCode:{}", bizCode);
                    bizCodeEnum = ChatbotBizCodeEnum.fromCode(bizCode);
                }

                // 3: 进入bizCode前置处理
                String streamChatId = listener.getParam().getStreamChatId();
                if (StringUtil.isBlank(streamChatId)) {
                    streamChatId = UuidUtils.getUUID();
                }
                ChatModelParam chatModelParam = new ChatModelParam();
                if (!isFinish) {
                    //解析消息中的标记，执行配置的脚本
                    if (Objects.nonNull(bizCodeEnum)) {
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
                            if("RobotUserHealthyRecordPatientSelectBizVega".equals(bizCodeEnum.getMsgHandlerScript())){
                                scriptList.add("RobotUserHealthyRecordPatientSelectBizVega_177");
                            }else{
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
                    Map<String, Object> resultAddChat = businessStreamChat(streamChatId, screenItemInfo, chatMessage, listener, chatModelParam);
                    map.put("resultAddChatList", Collections.singletonList(resultAddChat));
                    logger.info("RobotChatbotSseChatVega_179Vega->run,resultAddChatList={}", JsonUtil.toJSONString(resultAddChat));
                    businessQuota = "收到用户消息进入模型回复";
                    monitorMap.put("streamParam",chatModelParam);
                    monitorMap.put("chatMessage",chatMessage);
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
            logger.error("RobotChatbotSseChatVega_179Vega#run error", e);
            monitorMap.put("error",true);
            if(Objects.nonNull(e.getMessage())) {
                monitorMap.put("errorMsg", e.getMessage());
            }
            if (listener != null) {
                listener.onLLmTextEvent(ERROR_TEXT, true);
                listener.onEndEvent();
            }
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_Robot4ChatVega_ERROR, String.format("RobotChatbotSseChatVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }finally {
            logger.info("RobotChatbotSseChatVega_179Vega#run 主脚本执行结束 end");
        }
        return map;
    }


    /**
     * 业务逻辑封装流式消息发送
     */
    private Map<String, Object> businessStreamChat(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, StreamEventSourceListener listener, ChatModelParam chatModelParam) {
        Map bizRound = new HashMap();
        buildStreamParam(streamChatId, screenItemInfo, chatMessage, bizRound, chatModelParam,listener);
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        String sceneCode = null;
        String gatewayUrl = null;
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            gatewayUrl = sceneMap.get(sceneCode + "_gateway_url");
        }
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        chatModelParam.setScene_code(sceneCode);
        if (StringUtil.isBlank(gatewayUrl)) {
            gatewayUrl = propertyUtil.getJdh_model_gateway_url();
        }
        //线程池处理
        String finalGatewayUrl = gatewayUrl;
        logger.info("RobotChatbotSseChatVega_179Vega.businessStreamChat finalGatewayUrl ={}", finalGatewayUrl);
        aiStreamChatTTLThreadPoolTaskExecutor.submit(() -> chatStreamResponseTool.llmSseChatCompletions2(finalGatewayUrl + "/router/rest", chatModelParam, listener, screenItemInfo));
        return MapUtil.empty();
    }


    private ChatModelParam buildStreamParam(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, Map<String, Object> bizRound, ChatModelParam chatModelParam,StreamEventSourceListener listener) {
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
        chatModelParam.setApp_key(propertyUtil.getJdh_model_gateway_appKey());
        chatModelParam.setMethod("jdh.chatbot.conversational");
        chatModelParam.setChat_code((String) chatCode);
        chatModelParam.setStream(true);

        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);

        Map<String, Object> preProcessorMap = templateItemInfo.getScreenDetailsExt().get("chatbotSseChatChatModelParamVega");
        String executeVega = preProcessorMap.keySet().iterator().next();
        logger.info("RobotChatbotSseChatVega_179Vega -> buildStreamParam executeVega={}", executeVega);

        Map<String, Object> fassMap = new HashMap<>();
        fassMap.put("chatModelParam", chatModelParam);
        fassMap.put("chatMessage", chatMessage);
        fassMap.put("screenItemInfo", screenItemInfo);
        fassMap.put("screenRecord", screenRecord);
        fassMap.put("bizRound", bizRound);
        fassMap.put("listener",listener);

        vegaService.executeScript(executeVega, fassMap);

        logger.info("RobotChatbotSseChatVega_179Vega -> buildStreamParam | chatModelParam:{}", JSON.toJSONString(chatModelParam));
        return chatModelParam;
    }


}




