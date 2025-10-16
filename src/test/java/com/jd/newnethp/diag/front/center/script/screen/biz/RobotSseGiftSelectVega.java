package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class RobotSseGiftSelectVega extends SingletonScript {
    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JimRedisService jimRedisService;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private MessageCenterService messageCenterService;
    private static final List<String> guessWantQuestionsMap = new ArrayList<>();

    static {
        guessWantQuestionsMap.add("运动后如何快速补充电解质？");
        guessWantQuestionsMap.add("提升免疫力的保健品有哪些？");
        guessWantQuestionsMap.add("哪些保健品利于心血管健康？");
        guessWantQuestionsMap.add("如何补充蛋白质？");
        guessWantQuestionsMap.add("不同类型维生素的作用是？");
    }
    @Override
    public Object run(Binding binding) {
        logger.info("RobotSseGiftSelectVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        //消息体
        if (!binding.hasVariable("chatMessage") || !binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        String streamChatId = null;
        if (binding.hasVariable("streamChatId")) {
            streamChatId = binding.getVariable("streamChatId").toString();
        }
        try {
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            //识别是第一轮 推送补充信息卡片
            JSONObject bizCodeObj = RobotMsgParseUtil.parseBizDataObj(chatMessage);
            //获取业务标识
            String node = bizCodeObj.getString("node");
            //用户点击进入
            if ("1".equals(node)) {
                String keyword = bizCodeObj.getString("keyword");
                if(StringUtil.isEmpty(keyword)){
                    if(listener.getParam().getQuery().getType().equals("text")) {
                        keyword = listener.getParam().getQuery().getContent();
                    }
                }
                boolean isSelect = false;
                List<String> robotGiftSelectWord = duccUtil.getListConfig(DuccResource.SCREENTOOL_CONFIG, "robot_gift_select_word", String.class);
                if (CollectionUtil.isNotEmpty(robotGiftSelectWord) && robotGiftSelectWord.contains(keyword)) {
                    isSelect = true;
                } else {
                    Future<Boolean> booleanFuture = checkInGiftSelect(keyword);
                    isSelect = booleanFuture.get(2000, TimeUnit.MILLISECONDS);
                }
                if (isSelect) {
                    //走模型流程
                } else {
                    //推欢迎语和卡片
                    listener.onLLmTextEvent("您好，我是AI营养师小晶，随时为您提供营养品咨询、营养方案定制~");
                    listener.onLLmEvaluateTextEvent(null,false);
                    JSONObject cardObj = new JSONObject();
                    cardObj.put("data", hotQuestionCardContent(keyword));
                    cardObj.put("position", "list");
                    cardObj.put("code", "00010216");
                    cardObj.put("nativeId", "00010216");
                    logger.info("RobotSseGiftSelectVega checkInGiftSelect cardObj:{}", JsonUtil.toJSONString(cardObj));
                    listener.onAttachmentEvent(Collections.singletonList(cardObj));
                    resultMap.put("isFinish", true);
                }
            }
        } catch (Exception e) {
            logger.error("RobotSseGiftSelectVega#run error", e);
            Profiler.businessAlarm("UMPCUSTOM_ROBOTSENDGIFTVEGA_ERROR", String.format("RobotSendGiftVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        //识别是第二轮 获取数据
        return resultMap;
    }

    private Future<Boolean> checkInGiftSelect(String keyword) {
        logger.info("RobotSseGiftSelectVega checkInGiftSelect keyword:{}", keyword);
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        Callable<Boolean> opSkuCallable = FrontCallable.get(() -> {
            if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                MDC.put(SystemConstant.RX_LOGID, logId);
            }
            if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
            }
            //大模型找出符合商品
            ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
            completionsRequest.setAppId(579L);
            completionsRequest.setAppToken("9EDB88C1DF2D1D7FFCB45DA5DED12CD2");
            completionsRequest.setQuery(keyword);
            ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
            logger.info("RobotSseGiftSelectVega checkInGiftSelect shanHeLlmCompletionsDto:{}", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
            if (Objects.nonNull(shanHeLlmCompletionsDto) && CollectionUtil.isNotEmpty(shanHeLlmCompletionsDto.getChoices())) {
                if (Objects.nonNull(shanHeLlmCompletionsDto.getChoices().get(0).getMessage())) {
                    String content = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                    if (StringUtil.isNotEmpty(content) && "1".equals(content)) {
                        return true;
                    }
                }
            }
            return false;
        });
        return streamChatThreadPoolTaskExecutor.submit(opSkuCallable);
    }


    private Map hotQuestionCardContent(String keyword) {
        List<String> queList = new ArrayList<>();
        if (StringUtil.isNotEmpty(keyword)) {
            String cacheKey = ChatbotCacheKeyConstants.CHATBOT_JDSEARCH_FOLLOWUP_QUESTION_PREFIX + keyword.toLowerCase();
            String queStr = jimRedisService.get(cacheKey);
            if (StringUtil.isNotEmpty(queStr)) {
                queList = JsonUtil.parseArray(queStr, String.class);
            }
        }
        if (CollectionUtil.isEmpty(queList)) {
            queList.addAll(guessWantQuestionsMap);
            Collections.shuffle(queList);
        } else {
            if (queList.size() < 5) {
                queList.addAll(guessWantQuestionsMap.subList(0, 5 - queList.size()));
                Collections.shuffle(queList);
            } else {
                Collections.shuffle(queList);
                queList = queList.subList(0, 5);
            }
        }
        logger.info("RobotSseGiftSelectVega --> hotQuestionCardContent, keyword:{},queList:{}", keyword, JsonUtil.toJSONString(queList));
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        for (String que : queList) {
            Map map = new HashMap();
            String clickType = "event";
            String rightIcon = "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png";
            map.put("rightIcon", rightIcon);
            map.put("text", que);
            map.put("clickType", clickType);
            healthList.add(map);
        }
        Map content = new HashMap();
        content.put("healthList", healthList);
        content.put("jdSearchWord", keyword);
        Map header = new HashMap();
        header.put("title", "热门问题");
        header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        templateData.put("header", header);
        templateData.put("theme", "green");
        templateData.put("content", content);
        return templateData;
    }
}
