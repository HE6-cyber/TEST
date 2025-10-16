package com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy.impl;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCommonConstants;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.enums.ChatbotSseResponseEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.enums.ChatbotSseResponseModeEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.event.ChatbotSseApiResponseData;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.strategy.AbstractChatBotProcessStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.JdSsrfCheckUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.CallerInfo;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletResponse;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @ClassName ChatBotStreamingProcessStrategyImpl
 * @Author gaoyanguo3
 * @Description
 * @Date 13:58 2025/4/14
 **/
@Component(value = "streamingChatBotProcessStrategy")
@Slf4j
public class ChatBotStreamingProcessStrategyImpl extends AbstractChatBotProcessStrategy {


    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    @Autowired
    private ThreadPoolExecutor asyncThreadPoolTaskExecutor;

    @Autowired
    private JdSsrfCheckUtil jdSsrfCheckUtil;


    @Override
    protected void checkParam(ProcessContext processContext) {
        log.info("streamingChatBotProcessStrategy.checkParam run ");
        boolean  isValidImage = true;
        try {
            List<String> imageUrlList =new ArrayList<>();
            ChatbotStreamQueryParam query = processContext.getRequestParam().getQuery();
            String type = query.getType();
            if (Objects.equals(type,"image")){
                String url = query.getUrl();
                if (StringUtil.isNotBlank(url)){
                    List<String> imgList = separationImg(url);
                    if (CollectionUtil.isNotEmpty(imgList)){
                        imageUrlList.addAll(imgList);
                    }
                }
            }else if (Objects.equals(type,"template2")){
                final String content = query.getContent();
                final JSONObject jsonObject = JSON.parseObject(content);
                final String url = jsonObject.getString("imgUrl");
                if (StringUtil.isNotBlank(url)){
                    List<String> imgList = separationImg(url);
                    if (CollectionUtil.isNotEmpty(imgList)){
                        imageUrlList.addAll(imgList);
                    }
                }
            }
            if (CollectionUtil.isNotEmpty(imageUrlList)){
                for (String url: imageUrlList) {
                    boolean check = jdSsrfCheckUtil.jdSsrfCheck(url);
                    if (!check){
                        isValidImage =false;
                        break;
                    }
                }
            }
        }catch (Throwable ex){
          log.info("streamingChatBotProcessStrategy.checkParam checkImageUrl ex",ex);
        }
        if (!isValidImage){
            log.info("streamingChatBotProcessStrategy.checkParam checkImageUrl 包含非白名单的图片");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
    }

    @Override
    protected ScreenItemInfo getScreenItemInfo(ProcessContext context) {
        String userPin = context.getUserPin();
        Long   recordId =context.getScreenRecordId();
        final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
        final String str = jimRedisService.get(cacheKey);
        if (StringUtil.isBlank(str)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        log.info("streamingChatBotProcessStrategy.getScreenItemInfo str={}", str);
        ScreenItemInfo screenItemInfo = JsonUtil.parseObject(str, ScreenItemInfo.class);
        ScreenItemInfo templateItemInfo = context.getTemplateItemInfo();
        screenItemInfo.setParameterMap(templateItemInfo.getParameterMap());
        return screenItemInfo;
    }


    @SneakyThrows
    @Override
    protected void doProcess(ProcessContext context) {
        String userPin  =context.getUserPin();
        Long recordId = context.getScreenRecordId();
        String streamChatId = context.getStreamChatId();
        long startTime = context.getStartTime();
        ScreenItemInfo templateItemInfo = context.getTemplateItemInfo();
        Map sseConfig = templateItemInfo.getSseConfig();
        Integer sseTimeout = (Integer) sseConfig.getOrDefault("sseTimeout",120000);
        Integer pullDataTimeout = (Integer) sseConfig.getOrDefault("pullDataTimeout",60000);
        Integer writeCacheLineCount = (Integer) sseConfig.getOrDefault("writeCacheLineCount",5);
        String  errorMsg = (String) sseConfig.getOrDefault("errorMsg",context.getDefaultErrMsg());
        Integer minSseResponseTextCount = (Integer) sseConfig.getOrDefault("minSseResponseTextCount",null);

        context.setDefaultErrMsg(errorMsg);
        StreamEventSourceListener  listener  =context.getListener();
        HttpServletResponse response = context.getResponse();
        ChatbotStreamRequestParam param = context.getRequestParam();
        int  textLineCount = 0;
        String chatbotTextCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STREAM_CHAT_ID_TEXT_KEY,userPin,recordId,streamChatId);
        String chatbotAttachmentCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STREAM_CHAT_ID_ATTACHMENT_KEY,userPin,recordId,streamChatId);

        String chatbotTextCacheValue= jimRedisService.get(chatbotTextCacheKey);
        context.setChatbotTextCacheValue(chatbotTextCacheValue);
        log.info("ChatBotStreamingProcessServiceImpl.doProcess chatbotTextCacheKey={},chatbotTextCacheValue={}",chatbotTextCacheKey,chatbotTextCacheValue);
        if (StringUtil.isNotBlank(chatbotTextCacheValue)){
            context.appendText(chatbotTextCacheValue);
            handlerStreamChatIdExistCacheInfo(param, response, chatbotTextCacheValue, chatbotAttachmentCacheKey);
            return;
        }
        // 用于存储未完成的文本片段
        StringBuilder unfinishedText = new StringBuilder();
        List<Object> attachmentList = new ArrayList<>(32);
        // sse的响应模式。completeSentencesMode:代表每次返回的数据是一个完整的句子。  originLineDataMode: 代表原始输出
        String sseResponseMode = (String) sseConfig.getOrDefault("sseResponseMode","completeSentencesMode");
        List<String> completeSentencesModePunctuationList = (List<String>) sseConfig.getOrDefault("completeSentencesModePunctuation",new ArrayList<>());
        log.info("ChatBotStreamingProcessServiceImpl.doProcess sseResponseMode={},completeSentencesModePunctuationList={}",sseResponseMode,JsonUtil.toJSONString(completeSentencesModePunctuationList));
        Map<String,Object>  monitorMap = ChatBotMonitorContextHolder.getMonitorInfo();
        List<Object> needFirstTokenResponseList = new ArrayList<>(32);
        List<Object> beforeTokenResponseList = new ArrayList<>(8);
        boolean firstFlag = true;
        while (true){
            // 3.0、如果已经停止
            String stopKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STOP_KEY, userPin, recordId, streamChatId);
            boolean exists = jimRedisService.exsits(stopKey);
            if (exists){
                context.setStop(true);
                log.error("ChatBotStreamingProcessStrategyImpl.doProcess  已经停止 stopKey={}", stopKey);
                monitorMap.put("userStop", "是");
                break;
            }
            // 3.1、处理超时
            long currentTime = System.currentTimeMillis();
            boolean isTimeOut= currentTime-startTime>sseTimeout;
            if (isTimeOut){
                log.error("ChatBotStreamingProcessStrategyImpl.doProcess  isTimeOut 超时自动结束 streamChatId={}",streamChatId);
                break;
            }
            // 3.2、获取数据
            Object result = listener.getData(pullDataTimeout, TimeUnit.MILLISECONDS);
            if (Objects.isNull(result)){
                log.error("ChatBotStreamingProcessStrategyImpl.doProcess  listener.getData 超时未收到数据 streamChatId={}",streamChatId);
                context.setError(true);
                monitorMap.put("errorMsg","超时没有获取到响应数据");
                break;
            }
            ChatbotSseApiResponseData data = (ChatbotSseApiResponseData) result;
            // 首token监控
            if (Objects.equals(data.getResponseType(), ChatbotSseResponseEnum.TEXT.getType())){
                CallerInfo sseFirstCharItemIdCallerInfo = context.getSseFirstCharItemIdCallerInfo();
                if (firstFlag && Objects.nonNull(sseFirstCharItemIdCallerInfo)){
                    firstFlag =false;
                    long startTimeSse = context.getStartTime();
                    long sseFirstCharTime = startTimeSse -System.currentTimeMillis();
                    monitorMap.put("sseFirstTokenTime",sseFirstCharTime);
                    UmpUtil.getInstance().end(sseFirstCharItemIdCallerInfo);
                }
            }
            if (Objects.equals(data.getSuccess(),false)){
                context.setSseHaveError(true);
                context.setError(true);
            }
            if (Objects.equals(data.getEvaluate(),false)){
                context.setEvaluate(false);
            }
            if (Objects.equals(data.getResponseType(), ChatbotSseResponseEnum.INTENT_ATTACHMENT.getType())){
                continue;
            }
            // 3.3、如果已经结束，则跳出循环
            if (data.getIsEnd()){
                log.info("ChatBotStreamingProcessStrategyImpl.doProcess data.isEnd() 结束 streamChatId={}",streamChatId);
                if (unfinishedText.length() > 0) {
                    String unfinishedTextStr = unfinishedText.toString();
                    log.info("ChatBotStreamingProcessStrategyImpl.doProcess  completeSentence,unfinishedTextStr=={}",unfinishedTextStr);
                    ChatbotSseApiResponseData sseResponseData = getTextSseResponseData(param,unfinishedTextStr , null, false, ChatbotSseResponseEnum.TEXT.getType());
                    sseResponseJson(response,sseResponseData);
                    if (!context.isFirstToken()){
                        context.setFirstToken(true);
                    }
                }
                // 防止没有输出完
                if (context.isFirstToken()){
                    for (Object object : needFirstTokenResponseList) {
                        sseResponseJson(context.getResponse(),object);
                    }
                }
                // 响应end
                context.setEndData(data);
                break;
            }
            handlerCustomBizMap(data,context);
            Boolean tokenAfterResponse = data.getTokenAfterResponse();
            // 代表含义是，在前端首token输出之前，输出的一些卡片，如关联的档案卡
            Boolean tokenBeforeResponse = data.getTokenBeforeResponse();
            // 如果有customBiz 则直接输出，因为处理文本完整句子的会影响
            if (MapUtil.isNotEmpty(data.getCustomBiz())){
                if (!tokenAfterResponse){
                    sseResponseJson(context.getResponse(), data);
                }else {
                    needFirstTokenResponseList.add(data);
                }
            }
            if (Objects.equals(data.getResponseType(), ChatbotSseResponseEnum.EVENT.getType())){
                sseResponseJson(context.getResponse(), data);
            }
            // 处理卡片数据
            handlerAttachmentList(data,context);
            if (Objects.equals(data.getResponseType(), ChatbotSseResponseEnum.ATTACHMENT.getType())) {
                if (Objects.equals(tokenBeforeResponse,true)){
                    beforeTokenResponseList.add(data);
                }else  if (!tokenAfterResponse){
                    sseResponseJson(context.getResponse(), data);
                }else {
                    needFirstTokenResponseList.add(data);
                }
            }
            if (context.isFirstToken()){
                for (Object object : needFirstTokenResponseList) {
                    sseResponseJson(context.getResponse(),object);
                }
                needFirstTokenResponseList.clear();
            }
            if (Objects.equals(ChatbotSseResponseModeEnum.ORIGIN_LINE_MODE.getType(),sseResponseMode)){
                textLineCount = handlerOriginLineDataResponseMode(response, data, context, textLineCount, writeCacheLineCount, chatbotTextCacheKey, attachmentList);
            }else if (Objects.equals(ChatbotSseResponseModeEnum.COMPLETE_SENTENCES_MODE.getType(),sseResponseMode)){
                unfinishedText = handlerCompleteSentencesMode(response,data, unfinishedText, completeSentencesModePunctuationList, context, chatbotTextCacheKey,param,
                        attachmentList,minSseResponseTextCount,beforeTokenResponseList);
            }
        }

    }


    /**
     * 处理整句模式
     * @param response
     * @param data
     * @param unfinishedText
     * @param completeSentencesModePunctuationList
     * @param context
     * @param chatbotTextCacheKey
     * @param param
     * @param attachmentList
     * @return
     */
    private StringBuilder handlerCompleteSentencesMode(HttpServletResponse response, ChatbotSseApiResponseData data, StringBuilder unfinishedText, List<String> completeSentencesModePunctuationList, ProcessContext context,
                                                       String chatbotTextCacheKey, ChatbotStreamRequestParam param, List<Object> attachmentList,Integer minSseResponseTextCount,List<Object> beforeTokenResponseList) {
       if (Objects.equals(data.getResponseType(),ChatbotSseResponseEnum.TEXT.getType())){
            String text = data.getText();
            if (Objects.equals(data.getSuccess(),true) ){
                if (StringUtil.isNotEmpty(text)){
                    context.appendText(text);
                    String candidateText = unfinishedText.toString() + text;
                    // 检查是否需要进行最小长度限制

                    if (minSseResponseTextCount == null){
                        // 查找最后一个句末标点的位置
                        int lastPunctuationIndex = -1;
                        for (int i = candidateText.length() - 1; i >= 0; i--) {
                            char c = candidateText.charAt(i);
                            if (completeSentencesModePunctuationList.contains(String.valueOf(c))) {
                                lastPunctuationIndex = i;
                                break;
                            }
                        }
                        // 如果找到了句末标点
                        if (lastPunctuationIndex != -1) {
                            if (!context.isFirstToken() && CollectionUtil.isNotEmpty(beforeTokenResponseList)) {
                                for (Object obj : beforeTokenResponseList) {
                                    sseResponseJson(response, obj);
                                }
                                beforeTokenResponseList.clear();
                            }
                            // 提取完整的句子
                            String completeSentence = candidateText.substring(0, lastPunctuationIndex + 1);
                            log.info("ChatBotStreamingProcessServiceImpl.handlerCompleteSentencesMode completeSentence={}", completeSentence);
                            ChatbotSseApiResponseData sseResponseData = getTextSseResponseData(param, completeSentence, null, false, ChatbotSseResponseEnum.TEXT.getType());
                            sseResponseJson(response, sseResponseData);
                            context.setFirstToken(true);
                            // 更新未完成的文本
                            unfinishedText = new StringBuilder(candidateText.substring(lastPunctuationIndex + 1));
                            log.info("ChatBotStreamingProcessServiceImpl.handlerCompleteSentencesMode unfinishedText={}", unfinishedText);
                            // 将完整句子添加到最终文本构建器
                            jimRedisService.setEx(chatbotTextCacheKey, context.getFinalText(), 2, TimeUnit.DAYS);
                        } else {
                            // 没有找到句末标点，保留当前文本作为未完成片段
                            unfinishedText = new StringBuilder(candidateText);
                        }
                    }else if (candidateText.length() >= minSseResponseTextCount){
                        char lastChar = candidateText.charAt(candidateText.length() - 1);
                        if (completeSentencesModePunctuationList.contains(String.valueOf(lastChar))) {
                            if (!context.isFirstToken() && CollectionUtil.isNotEmpty(beforeTokenResponseList)) {
                                for (Object obj : beforeTokenResponseList) {
                                    sseResponseJson(response, obj);
                                }
                                beforeTokenResponseList.clear();
                            }
                            log.info("ChatBotStreamingProcessServiceImpl.handlerCompleteSentencesMode.handlerMinLength completeSentence={}", candidateText);
                            ChatbotSseApiResponseData sseResponseData = getTextSseResponseData(param, candidateText, null, false, ChatbotSseResponseEnum.TEXT.getType());
                            sseResponseJson(response, sseResponseData);
                            context.setFirstToken(true);
                            unfinishedText = new StringBuilder();  // 清空未完成文本
                            jimRedisService.setEx(chatbotTextCacheKey, context.getFinalText(), 2, TimeUnit.DAYS);
                        }else {
                            // 如果不是标点符号，则保留为未完成的文本
                            unfinishedText = new StringBuilder(candidateText);
                        }
                    } else {
                        // 字符数不足配置的最小长度，保留当前文本作为未完成片段
                        unfinishedText = new StringBuilder(candidateText);
                    }
                }
            }else {
                if (StringUtil.isNotBlank(text)) {
                    if (unfinishedText.length() > 0) {
                        // 输出未完成的内容
                        ChatbotSseApiResponseData sseResponseData = getTextSseResponseData(param, unfinishedText.toString(), null, false, ChatbotSseResponseEnum.TEXT.getType());
                        sseResponseJson(response, sseResponseData);
                        unfinishedText = new StringBuilder();
                    }
                    context.appendText(text);
                    sseResponseJson(response, data); // 输出异常响应
                }
            }
        }
        return unfinishedText;
    }

    /**
     * 原始响应模式处理
     * @param response
     * @param data
     * @param context
     * @param textLineCount
     * @param writeCacheLineCount
     * @param chatbotTextCacheKey
     * @param attachmentList
     * @return
     */
    private int handlerOriginLineDataResponseMode(HttpServletResponse response, ChatbotSseApiResponseData data, ProcessContext context, int textLineCount, Integer writeCacheLineCount, String chatbotTextCacheKey, List<Object> attachmentList) {
        // 3.4、处理文本数据
        if (Objects.equals(data.getResponseType(), ChatbotSseResponseEnum.TEXT.getType())){
            // 响应sse
            sseResponseJson(response, data);
            String text = data.getText();
            if (StringUtil.isNotEmpty(text)){
                context.setFirstToken(true);
                context.appendText(text);
                textLineCount++;
                // 大于等于writeCacheLineCount行的时候写缓存
                if (textLineCount >= writeCacheLineCount){
                    jimRedisService.setEx(chatbotTextCacheKey, context.getFinalText(),2,TimeUnit.DAYS);
                    textLineCount = 0;
                }
            }
        }
        return textLineCount;
    }


    /**
     * 处理streamChatId存在的情况下
     * @param param
     * @param response
     * @param chatbotTextCacheValue
     * @param chatbotAttachmentCacheKey
     */
    private void handlerStreamChatIdExistCacheInfo(ChatbotStreamRequestParam param, HttpServletResponse response, String chatbotTextCacheValue, String chatbotAttachmentCacheKey) {
        // 响应文本
        ChatbotSseApiResponseData sseApiResponseData = getTextSseResponseData(param, chatbotTextCacheValue,null,false,ChatbotSseResponseEnum.TEXT.getType());
        sseResponseJson(response,sseApiResponseData);
        String chatbotAttachmentCacheValue= jimRedisService.get(chatbotAttachmentCacheKey);
        if (StringUtil.isNotBlank(chatbotAttachmentCacheValue)){
            // 响应card
            List<Object> attachmentCacheList = JsonUtil.parseArray(chatbotAttachmentCacheValue, Object.class);
            ChatbotSseApiResponseData sseApiCardResponseData = getTextSseResponseData(param,null,attachmentCacheList,false,ChatbotSseResponseEnum.ATTACHMENT.getType());
            sseResponseJson(response,sseApiCardResponseData);
        }
    }



    @Override
    protected void writeCacheAndSessionContext(ProcessContext context) {
        String finalAllLLmText =context.getFinalText();
        String userPin = context.getUserPin();
        Long  recordId  =context.getScreenRecordId();
        String streamChatId = context.getStreamChatId();
        List<Object> attachmentList = context.getAttachments();
        String chatbotTextCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STREAM_CHAT_ID_TEXT_KEY,userPin,recordId,streamChatId);
        String chatbotAttachmentCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STREAM_CHAT_ID_ATTACHMENT_KEY,userPin,recordId,streamChatId);
        if (StringUtil.isNotBlank(finalAllLLmText)){
            jimRedisService.setEx(chatbotTextCacheKey,finalAllLLmText,2,TimeUnit.DAYS);
        }
        if (CollectionUtil.isNotEmpty(attachmentList)){
            jimRedisService.setEx(chatbotAttachmentCacheKey, ChatbotJsonUtils.toJSONString(attachmentList),2,TimeUnit.DAYS);
        }
        // 写上下文
        Map<String,Object> faasMap =new HashMap<>();
        faasMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER,context.getListener());
        faasMap.put(RobotConstants.CHAT_BOT_FLOW_CONTEXT,context.getProcessContext());
        faasMap.put("isError",context.isError());
        faasMap.put("finalAllLLmText",context.getFinalText());
        aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(()->{
            vegaService.executeScript("RobotChatbotAddChatMessagesComponentVega",faasMap);
        });


    }

    @Override
    protected void handlerHighLightWords(ProcessContext context) {
        String finalText = context.getFinalText();
        if (StringUtil.isBlank(finalText)){
            return;
        }
        StreamEventSourceListener listener = context.getListener();
        ScreenItemInfo screenItemInfo = context.getTemplateItemInfo();
        try {
            if (Objects.isNull(listener) || Objects.isNull(screenItemInfo)){
                return ;
            }
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
            checkParam.put("text",finalText);

            Map sseConfig = screenItemInfo.getSseConfig();
            if (CollectionUtils.isEmpty(sseConfig)){
                return;
            }
            String  vegaScript = (String) sseConfig.get("highLightWordsScriptVega");
            if (StringUtil.isBlank(vegaScript)){
                return;
            }
            String  highLightWords = (String) vegaService.executeScript(vegaScript, checkParam);
            context.setFinalHighLightWordsText(highLightWords);
        }catch (Throwable ex) {
            log.error("ChatBotStreamingProcessStrategyImpl.handlerHighLightWords ex", ex);
        }

    }

    @Override
    protected void handlerWriteDongDong(ProcessContext context) {
        String userPin = context.getUserPin();
        Long  recordId  =context.getScreenRecordId();
        String streamChatId = context.getStreamChatId();
        // 写咚咚消息
        String chatbotWriteDongDongCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STREAM_CHAT_ID_WRITE_DONG_DONG_KEY,userPin,recordId,streamChatId);
        boolean exists = jimRedisService.exsits(chatbotWriteDongDongCacheKey);
        if (exists){
            log.info("ChatBotStreamingProcessStrategyImpl.handlerWriteDongDong 已经写过咚咚了 streamChatId={}",streamChatId);
            return;
        }
        Map<String,Object>  faasParam = new HashMap<>(32);
        faasParam.put("userPin", context.getUserPin());
        faasParam.put("screenRecordId", context.getScreenRecordId());
        faasParam.put("streamChatId", context.getStreamChatId());
        faasParam.put("screenItemInfo", context.getScreenItemInfo());
        faasParam.put("text", context.getFinalHighLightWordsText());
        faasParam.put("attachment", context.getAttachments());
        faasParam.put("isError",context.isError());
        faasParam.put("evaluate",context.isEvaluate());
        faasParam.put("customBizData",context.getCustomBizMap());
        faasParam.put("listener",context.getListener());

        Map<String, Map<String, Object>>  screenDetailsExt = context.getTemplateItemInfo().getScreenDetailsExt();
        if (CollectionUtils.isEmpty(screenDetailsExt)){
            return;
        }
        log.info("streamingChatBotProcessStrategy.getScreenItemInfo screenDetailsExt={}", JsonUtil.toJSONString(screenDetailsExt));
        if(screenDetailsExt.containsKey("chatbotSseSendDongDongMsgVega")){
            Map<String, Object> preProcessorMap = screenDetailsExt.get("chatbotSseSendDongDongMsgVega");
            String vegaScript = preProcessorMap.keySet().iterator().next();
            log.info("streamingChatBotProcessStrategy.getScreenItemInfo vegaScript={}", vegaScript);
            if (StringUtil.isBlank(vegaScript)){
                vegaService.executeScript("RobotChatbotSseSendDongDongMsgVega",faasParam);
            }else{
                vegaService.executeScript(vegaScript, faasParam);
            }
        }else{
            vegaService.executeScript("RobotChatbotSseSendDongDongMsgVega",faasParam);
        }
    }

    @Override
    protected void handlerResponseEndData(ProcessContext context) {
        boolean isError = context.isError();
        ChatbotSseApiResponseData endData = context.getEndData();
        HttpServletResponse response = context.getResponse();

        String errorMsg = context.getDefaultErrMsg();
        if (StringUtil.isBlank(errorMsg)){
            errorMsg = ChatbotCommonConstants.DEFAULT_ERROR_MSG;
            context.setDefaultErrMsg(errorMsg);
        }
        ChatbotStreamRequestParam param = context.getRequestParam();
        // 所有的 text
        String finalAllLLmText = context.getFinalText();
        // 所有的 附件
        List<Object> attachments = context.getAttachments();
        List<Object> notLoadingAttachments = new ArrayList<>();
        try {
            if (CollectionUtil.isNotEmpty(attachments)){
                notLoadingAttachments = attachments.stream().filter(a->{
                    JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(a), JSONObject.class);
                    return !Objects.equals(jsonObject.getString("code"),"loading");
                }).collect(Collectors.toList());
            }
        }catch (Throwable ex){
            log.error("sse.strategy.impl.ChatBotStreamingProcessStrategyImpl.handlerResponseEndData ex",ex);
        }

        boolean isEmptyResponse = StringUtil.isBlank(finalAllLLmText) && CollectionUtil.isEmpty(notLoadingAttachments);

        if (isEmptyResponse || isError) {
            if (isEmptyResponse && !isError){
                context.setError(true);
            }
            if (StringUtil.isBlank(context.getFinalText())){
                context.appendText(context.getDefaultErrMsg());
                if (context.isStop()) {
                    endData = getSuccessEndSseResponseData(param, null);
                } else {
                    endData = getErrorEndSseResponseData(param, errorMsg);
                }
            }else {
                endData = getSuccessEndSseResponseData(param, null);
            }
        } else if (Objects.isNull(endData)) {
            // 当 endData 为空且不是 isEmptyResponse 或 isError 的情况下
            endData = getSuccessEndSseResponseData(param, null);
        }
        if (context.isError()){
            context.setEvaluate(false);
        }
        endData.setEvaluate(context.isEvaluate());
        sseResponseJson(response,endData);
    }

    @Override
    protected void handlerCustomPostProcess(ProcessContext context) {
        //异步脚本执行总结
        handleCurrentRoundMessage(context);

    }

    /**
     * 保存总结等信息
     * @param context
     */
    private void handleCurrentRoundMessage(ProcessContext context) {
        try {
            //异步执行
            CompletableFuture.supplyAsync(() -> {
                Map<String, Object> checkParam = Maps.newHashMap();
                //脚本中保存判断
                checkParam.put("finalText",context.getFinalText());
                checkParam.put("isError",context.isError());
                checkParam.put("chatbotSseListener",context.getListener());
                vegaService.executeScript("RobotChatbotSseCurrentRoundProcessorVega", checkParam);
                return true;
            }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));
        } catch (Throwable e){
            log.error("ChatBotStreamingProcessStrategyImpl.handleCurrentRoundMessage.error",e);
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }


    private List<String>   separationImg(String imgUrl){
        List<String> itemsList = Arrays.stream(imgUrl.split(","))
                .collect(Collectors.toList());
        return itemsList;
    }

}
