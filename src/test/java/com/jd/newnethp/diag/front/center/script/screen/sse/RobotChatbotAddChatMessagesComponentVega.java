package com.jd.newnethp.diag.front.center.script.screen.sse;

import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.AiChatMemoryServiceClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.AddChatMessageParamDTO;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotLoadChatMsgContextComponentVega
 * @Author gaoyanguo3
 * @Description 新增会话上下文组件
 * @Date 10:54 2025/6/17
 **/
public class RobotChatbotAddChatMessagesComponentVega extends SingletonScript {

    /**
     * 给算法同步会话消息
     */
    private static final String  sync_message_httpUrl = "http://llm-log.jdh.com/sync/v2/message";


    @Autowired
    private AiChatMemoryServiceClientRpc aiChatMemoryServiceClientRpc;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotAddChatMessagesComponentVega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        if(Objects.isNull(listener) || Objects.isNull(processContext)){
            return result;
        }
        Boolean isError = (Boolean) binding.getVariable("isError");
        String  finalAllLLmText = (String) binding.getVariable("finalAllLLmText");
        try {
            Map<String,Object>  environmentConfig = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            if (Objects.isNull(environmentConfig)){
                environmentConfig =new HashMap<>();
            }
            logger.info("RobotChatbotAddChatMessagesComponentVega.run config={}",environmentConfig);
            String memoryId = (String) environmentConfig.getOrDefault("sessionMemoryId",null);
            if (StringUtil.isBlank(memoryId)){
                return result;
            }
            String businessScene = (String) environmentConfig.getOrDefault("businessScene",RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
            AddChatMessageParamDTO params =new AddChatMessageParamDTO();
            params.setMemoryId(memoryId);
            params.setPin(listener.getScreenItemInfo().getPin());
            params.setTenantId("JD8888");
            params.setBusinessScene(businessScene);

            Map<String,Object> messageExtInfo =new HashMap<>();
            messageExtInfo.put("isError",isError);
            Map<String,Object> attachment =new HashMap<>();
            Map contextCompResult = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            if (MapUtil.isNotEmpty(contextCompResult)){
                attachment.put("intent",contextCompResult.get("intent"));
                attachment.put("subcommand",contextCompResult.get("subcommand"));
            }
            messageExtInfo.put("attachment",attachment);
            messageExtInfo.put("streamChatId",listener.getStreamChatId());
            String extJsonStr = JsonUtil.toJSONString(messageExtInfo);
            List<ChatMessageDTO> chatMessages =new ArrayList<>();
            ChatMessageDTO userMessages = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
            if (Objects.nonNull(userMessages)){
                userMessages.setExtraMessage(extJsonStr);
                chatMessages.add(userMessages);
            }

            if (StringUtil.isBlank(finalAllLLmText)){
                finalAllLLmText = "";
            }
            ChatMessageDTO assistantMessages =new ChatMessageDTO() ;
            assistantMessages.setRole("assistant");
            assistantMessages.setContent(finalAllLLmText);
            assistantMessages.setExtraMessage(extJsonStr);
            chatMessages.add(assistantMessages);

            List<ChatMessageDTO> customMessageContextList = processContext.getCompResult("customMessageContextList", List.class);
            logger.info("RobotChatbotAddChatMessagesComponentVega.run customMessageContextList={}",JsonUtil.toJSONString(customMessageContextList));
            if (CollectionUtil.isNotEmpty(customMessageContextList)){
                chatMessages.addAll(customMessageContextList);
            }
            params.setChatMessages(chatMessages);

            Boolean addChatMessages = aiChatMemoryServiceClientRpc.addChatMessages(params);
            logger.info("RobotChatbotAddChatMessagesComponentVega.run  addChatMessages结果={}",addChatMessages);

            // 处理给算法同步会话消息
            syncChatMessage(listener,processContext,environmentConfig,isError,finalAllLLmText);
        }catch (Throwable ex){
            logger.error("RobotChatbotAddChatMessagesComponentVega.run ex",ex);
        }
        return result;
    }


    /**
     * 处理同步算法消息
     * @param listener
     * @param processContext
     */
    private  void  syncChatMessage(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext,Map<String,Object>  environmentConfig,boolean isError,String   finalAllLLmText){
         Map<String,Object>  userMessage =new HashMap<>();
         String memoryId = (String) environmentConfig.getOrDefault("sessionMemoryId",null);
         String app_key = (String) environmentConfig.getOrDefault("app_key",null);
         String scene_code = (String) environmentConfig.getOrDefault("sceneCode",null);
         String routerAbLabel = (String) environmentConfig.getOrDefault("routerAbLabel","");
         ChatbotStreamQueryParam query = listener.getParam().getQuery();
         String type =query.getType();
         String msgType = "text";
         if (!Objects.equals(type,"text")){
             msgType = "image";
         }
         userMessage.put("chat_code",memoryId);
         userMessage.put("scene_code",scene_code);
         userMessage.put("app_key",app_key);
         userMessage.put("pin",listener.getScreenItemInfo().getPin());
         userMessage.put("msg_type",msgType);
         userMessage.put("msg_role","human");
         ChatMessageDTO userMsg = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
         if (Objects.nonNull(userMsg)){
             userMessage.put("msg_content",userMsg.getContent());
         }
         userMessage.put("create_time", DateUtil.getDateTime());
         userMessage.put("request_id", listener.getStreamChatId());
         userMessage.put("version", routerAbLabel);
         userMessage.put("first_token_time", 0);
         userMessage.put("attachment","");
         userMessage.put("run_time", 0);
         userMessage.put("error_code", 200);
         if (isError){
             userMessage.put("error_code", 500);
         }
         Map<String, Object> monitorInfo = ChatBotMonitorContextHolder.getMonitorInfo();
         if (MapUtil.isNotEmpty(monitorInfo)){
             userMessage.put("first_token_time", monitorInfo.get("llmFirstTokenCostTime"));
             userMessage.put("run_time", monitorInfo.get("llmTotalTime"));
         }
         String  userMsgId  =  "human-"+listener.getStreamChatId();
         userMessage.put("msg_id",userMsgId);

         logger.info("RobotChatbotAddChatMessagesComponentVega.run.syncChatMessage userMessage={}",JsonUtil.toJSONString(userMessage));

         Map<String,Object>  aiMessage =new HashMap<>(userMessage);
         aiMessage.put("msg_role","AIMessageChunk");
         aiMessage.put("msg_content",finalAllLLmText);
         String  aiMsgId  =  "AIMessageChunk-"+listener.getStreamChatId();
         aiMessage.put("msg_id",aiMsgId);

         Map<String,String> headerMap =new HashMap<>();
         headerMap.put("X-Request-Id",listener.getStreamChatId());


        aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(()->{
             // 同步用户消息
             HttpResponse execute = HttpRequest.post(sync_message_httpUrl).body(JsonUtil.toJSONString(userMessage)).headerMap(headerMap,true).execute();
             logger.info("RobotChatbotAddChatMessagesComponentVega.run.syncChatMessage execute={}",JsonUtil.toJSONString(execute.body()));
         });

        aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(()->{
            // 同步用户消息
            HttpResponse aiExecute = HttpRequest.post(sync_message_httpUrl).body(JsonUtil.toJSONString(aiMessage)).headerMap(headerMap,true).execute();
            logger.info("RobotChatbotAddChatMessagesComponentVega.run.syncChatMessage aiExecute={}",JsonUtil.toJSONString(aiExecute.body()));
        });
    }
}
