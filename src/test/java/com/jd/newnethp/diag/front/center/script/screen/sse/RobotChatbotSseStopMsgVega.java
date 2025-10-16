package com.jd.newnethp.diag.front.center.script.screen.sse;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCommonConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgObjUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 对话机器人 sse版本 stop
 */

public class RobotChatbotSseStopMsgVega extends SingletonScript {


    private static final List<Long>  need_detailed_item_id=Arrays.asList(165L);

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Autowired
    private JdhChatLlmService jdhChatLlmService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ThreadPoolExecutor asyncThreadPoolTaskExecutor;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSseStopMsgVega-->binding={}", JsonUtil.toJSONString(binding));
        Object param = binding.getVariable("param");
        if (Objects.isNull(param)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
        String streamChatId = binding.getVariable("streamChatId").toString();
        String userPin = binding.getVariable("userPin").toString();
        Long screenRecordId = (Long) binding.getVariable("screenRecordId");
        String content = binding.getVariable("content").toString();
        Long diagId = (Long) binding.getVariable("diagId");

        // 从缓存中获取数据
        String chatbotTextCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STREAM_CHAT_ID_TEXT_KEY, userPin, screenRecordId, streamChatId);
        String chatbotAttachmentCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STREAM_CHAT_ID_ATTACHMENT_KEY, userPin, screenRecordId, streamChatId);
        Map<String, Object> map = new HashMap<>();
        map.put("success", true);
        List<Object> attachmentCacheList = new ArrayList<>();
        String textCacheValue = jimRedisService.get(chatbotTextCacheKey);
        if (StringUtil.isNotBlank(textCacheValue)) {
            String chatbotAttachmentCacheValue = jimRedisService.get(chatbotAttachmentCacheKey);
            if (StringUtil.isNotBlank(chatbotAttachmentCacheValue)) {
                // 获取card
                attachmentCacheList = JsonUtil.parseArray(chatbotAttachmentCacheValue, Object.class);
            }
        }else {
            if (StringUtil.isBlank(content)){
                Map sseConfig = screenItemInfo.getSseConfig();
                textCacheValue = (String) sseConfig.getOrDefault("errorMsg", ChatbotCommonConstants.DEFAULT_ERROR_MSG);
            }else {
                textCacheValue = content;
            }
        }
        String screenChatSortMsgBackVega = ScreenItemInfoUtil.getScreenChatSortMsgBackVega(screenItemInfo);
        // 写咚咚逻辑
        Map<String,Object>  faasParam = new HashMap<>(32);
        faasParam.put("userPin",userPin);
        faasParam.put("screenRecordId", screenRecordId);
        faasParam.put("streamChatId", streamChatId);
        faasParam.put("screenItemInfo",screenItemInfo);
        faasParam.put("text",textCacheValue);
        faasParam.put("attachment", attachmentCacheList);
        faasParam.put("msgBackSource",screenChatSortMsgBackVega);
        faasParam.put("msgOrigin","stop");
        faasParam.put("diagId",diagId);
        if (need_detailed_item_id.contains(screenItemInfo.getScreenItemId())){
            ChatBotDetailQaInfo detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecordId);
            faasParam.put("chatBotDetailQaInfo",detailedQaInfoCache);
        }
        fassExecuteService.executeFaasScriptList(faasParam,Arrays.asList("RobotChatbotSseSendDongDongMsgVega"));

        String stopKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STOP_KEY, userPin, screenRecordId, streamChatId);
        logger.info("RobotChatbotSseStopMsgVega-->run stopKey={}", stopKey);
        jimRedisService.setEx(stopKey, "stop", 2, TimeUnit.DAYS);
        try {
            //添加信息到上下文
            addContentMsg(streamChatId, screenItemInfo, textCacheValue);

            Thread.sleep(500);
        }catch (Throwable dx){
            logger.error("RobotChatbotSseStopMsgVega-->run  threadSleep ex",dx);
        }

        return map;
    }

    private void addContentMsg(String streamChatId, ScreenItemInfo screenItemInfo, String textCacheValue) {
        CompletableFuture.supplyAsync(() -> {
            try {
                // 查询活动优惠券和sku匹配关系
                String sseUserQueryParamKey = RobotRedisKeyUtil.getSseUserQueryParamKey(streamChatId);
                String queryCache = jimRedisService.get(sseUserQueryParamKey);
                logger.info("RobotChatbotSseStopMsgVega-->run,查询的患者缓存信息为:{}",queryCache);
                if (StringUtil.isNotBlank(queryCache)) {
                    ChatbotStreamQueryParam chatbotStreamQueryParam = JsonUtil.parseObject(queryCache, ChatbotStreamQueryParam.class);
                    //将缓存中的对象转为openAI message格式
                    Map<String, Object> userMap = ChatbotSseQuery2MsgObjUtils.query2ChatMessageObj(chatbotStreamQueryParam);
                    Map paramMap = buildJdhChatLlmBaseReqDto(screenItemInfo,userMap, textCacheValue);
                    logger.info("RobotChatbotSseStopMsgVega-->run,调用算法的参数为:{}",JsonUtil.toJSONString(paramMap));
                    if (MapUtils.isNotEmpty(paramMap)) {
                        boolean addChatMessages = jdhChatLlmService.addChatMessages(paramMap);
                        logger.info("RobotChatbotSseStopMsgVega-->run,调用算法的结果为:{}",addChatMessages);
                    }
                }
             } catch (Throwable e){
                logger.error("RobotChatbotSseStopMsgVega-->run error 执行异常", e);
            } finally {
                MDC.put(SystemConstant.RX_LOGID, null);
                MDC.put(SystemConstant.NHP_TRACE_LOGID, null);
            }
            return null;
        }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));
    }

    /**
     * 构建上下文参数
     * @param screenItemInfo
     * @param query
     * @param textCacheValue
     * @return
     */
    private Map buildJdhChatLlmBaseReqDto(ScreenItemInfo screenItemInfo, Map<String, Object> query, String textCacheValue) {
        try {
            ScreenRecordParam param = new ScreenRecordParam();
            param.setScreenRecordId(screenItemInfo.getScreenRecordId());
            param.setUserPin(screenItemInfo.getPin());
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
            if (screenRecord == null || StringUtil.isBlank(screenRecord.getExtInfo())) {
                logger.error("RobotChatbotSseStopMsgVega -> run | screenRecord is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final JSONObject extIn = JSON.parseObject(screenRecord.getExtInfo());
            final Object chatCode = extIn.get("chatCode");
            if (Objects.isNull(chatCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Map paramMap = new HashMap();
            paramMap.put("pin",screenItemInfo.getPin());
            paramMap.put("scene_code",sceneCode);
            paramMap.put("chat_code",(String) chatCode);
            paramMap.put("keep_first_round",false);
            List<Map> messageList = new ArrayList<>();
            messageList.add(query);
            Map doctorMap = new HashMap();
            doctorMap.put("role","assistant");
            doctorMap.put("content",textCacheValue);
            messageList.add(doctorMap);
            paramMap.put("message_list",messageList);
            return paramMap;
        } catch (Exception e) {
            logger.error("RobotChatbotSseStopMsgVega -> run | screenRecord error",e);
        }
        return null;
    }
}
