package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.component;

import cn.hutool.core.util.ReUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicWebSearchAtomicInterfaceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * @ClassName RobotChatbotWebSearchSlotComponentFlowNode_Vega
 * @Author gaoyanguo3
 * @Description  webSearch 槽位组件
 * @Date 09:55 2025/9/2
 **/
public class RobotChatbotWebSearchSlotComponentFlowNode_Vega extends SingletonScript {


    // 手机号（支持国内主流段）
    static final  String phoneRegex = "(?<!\\d)(1[3-9]\\d{9})(?!\\d)";

    // 邮箱
    static final  String emailRegex = "[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\\.[a-zA-Z0-9-.]+";

    // 银行卡号（一般16~19位数字）
    static final  String bankCardRegex = "\\b\\d{16,19}\\b";

    // 港澳身份证（以“M”或“H”开头，后面6-10位数字/字母）
    static final  String hkmoIdRegex = "\\b[MH]\\d{6,10}\\b";

    // MAC地址
    static final  String macRegex = "\\b([A-Fa-f0-9]{2}[:-]){5}[A-Fa-f0-9]{2}\\b";

    // 护照（中国护照一般为字母+数字9位）
    static final  String passportRegex = "\\b[G|E]\\d{8}\\b";

    // 电话（座机，区号-号码或区号号码）
    static final  String telRegex = "(\\d{3,4}-)?\\d{7,8}";

    private static final String  new_query_format = "您的这个问题我的回复是“%s”；我之前问题是%s";

    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;
    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;
    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;
    @Autowired
    private AlgorithmicWebSearchAtomicInterfaceComponent algorithmicWebSearchAtomicInterfaceComponent;
    @Autowired
    private JimRedisService jimRedisService;





    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotWebSearchSlotComponentFlowNode_Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            String query = ChatbotSseQuery2MsgParamObjUtils.getTextQuery(listener.getParam());
            if (StringUtil.isBlank(query)){
                logger.info("RobotChatbotWebSearchSlotComponentFlowNode_Vega.run query为空，不支持改写，webSearch节点结束");
                return result;
            }
            String infoCollectId = listener.getVariable("infoCollectId", String.class);
            ChatbotStreamQueryParam sseQuery = listener.getParam().getQuery();
            String  type = sseQuery.getType();

            // query改写
            // 用户输入转为openAi消息对象
            ChatMessageDTO userMessages = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
            if (Objects.equals("text",type) &&  StringUtil.isNotBlank(infoCollectId)){
                String chiefSummaryKey = RobotRedisKeyUtil.getRobotDrugInfoCollectChiefSummaryKey(infoCollectId);
                String chiefSummary= jimRedisService.get(chiefSummaryKey);
                if (StringUtil.isNotBlank(chiefSummary)){
                    String newQuery = String.format(new_query_format,userMessages.getContent(),chiefSummary);
                    userMessages.setContent(newQuery);
                }
            }

            List<ChatMessageDTO> messages =new ArrayList<>();
            messages.add(userMessages);

            // 上下文
            List<ChatMessageDTO> chatMessageDTOS = getAiChatSessionMessage(processContext, listener);
            Map<String,Object>  environmentContext = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            String gatewayUrl = (String) environmentContext.get("gatewayUrl");
            String gatewayBaseUrl =(String) environmentContext.get("gatewayBaseUrl");

            Map<String,Object> getRewriteParameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,chatMessageDTOS);
            Map<String, Object> queryRewriteList = algorithmicAtomicInterfaceComponent.getQueryRewriteList(getRewriteParameters, 1000, gatewayUrl);
            List<String> rewriteQueryList = (List<String>) queryRewriteList.getOrDefault("query_rewrite_list",new ArrayList<>());
            if (CollectionUtil.isEmpty(rewriteQueryList)){
                logger.info("RobotChatbotWebSearchSlotComponentFlowNode_Vega.run rewriteQueryList为空，webSearch节点结束");
                return result;
            }

            Map<String, Object> webSearchParam = ChatbotModelParameterBuildUtils.buildWebSearchParameterWithEnvironment(environmentContext, messages, "search_bocha", 3);
            Map<String, String> webSearchHeaders = ChatbotModelParameterBuildUtils.buildWebSearchHeadersWithEnvironment(environmentContext);
            Map<String, Object> webSearch = algorithmicWebSearchAtomicInterfaceComponent.getWebSearch(webSearchParam, webSearchHeaders, 1500, gatewayBaseUrl);
            List<JSONObject> searchResult = (List<JSONObject>) webSearch.getOrDefault("search_result", new ArrayList<>());
            if (CollectionUtil.isEmpty(searchResult)){
                logger.info("RobotChatbotWebSearchSlotComponentFlowNode_Vega.run searchResult为空，webSearch节点结束");
                return result;
            }

            Map<String,Object>  recall_web_result_info =new HashMap<>();

            recall_web_result_info.put("knowledge_list",searchResult);

            List<Map<String,Object>> recall_web_result_list = new ArrayList<>();

            recall_web_result_list.add(recall_web_result_info);

            Map<String,Object> getRerankParameters= ChatbotModelParameterBuildUtils.buildRerankParameterWithEnvironment(environmentContext,
                    messages,chatMessageDTOS,recall_web_result_list);
            Map<String, Object> rerankResultMap = algorithmicWebSearchAtomicInterfaceComponent.getRetrievalRerank(getRerankParameters, 2000, gatewayUrl);

            List<JSONObject>   rerankResult = (List<JSONObject>) rerankResultMap.getOrDefault("recall_web_result_list",new ArrayList<>());
            if (CollectionUtil.isEmpty(rerankResult)){
                logger.info("RobotChatbotWebSearchSlotComponentFlowNode_Vega.run rerankResult为空，webSearch节点结束");
                return result;
            }
            StringBuilder builder =new StringBuilder();
            for (int i = 0; i < rerankResult.size(); i++) {
                JSONObject  jsonObject = rerankResult.get(i);
                String title = jsonObject.getString("title");
                builder.append("[").append(i+1).append("]").append("[标题] ").append(title).append("\n\n");
                String body = jsonObject.getString("body");
                builder.append("[内容]：").append(body).append("\n\n");
            }

            String webSearchResult = builder.toString();
            webSearchResult = ReUtil.replaceAll(webSearchResult, phoneRegex, "**");
            webSearchResult = ReUtil.replaceAll(webSearchResult, emailRegex, "**");
            webSearchResult = ReUtil.replaceAll(webSearchResult, bankCardRegex, "**");
            webSearchResult = ReUtil.replaceAll(webSearchResult, hkmoIdRegex, "**");
            webSearchResult = ReUtil.replaceAll(webSearchResult, macRegex, "**");
            webSearchResult = ReUtil.replaceAll(webSearchResult, passportRegex, "**");
            webSearchResult = ReUtil.replaceAll(webSearchResult, telRegex, "**");

            logger.info("RobotChatbotWebSearchSlotComponentFlowNode_Vega.run webSearchResult={}",webSearchResult);

            if (StringUtil.isNotBlank(webSearchResult)){
                String robotWebSearchContentSlotKey = RobotRedisKeyUtil.getRobotWebSearchContentSlotKey(listener.getStreamChatId());
                jimRedisService.setEx(robotWebSearchContentSlotKey,webSearchResult,30, TimeUnit.MINUTES);
            }

        }catch (Throwable ex){
            logger.info("RobotChatbotWebSearchSlotComponentFlowNode_Vega.run ex",ex);
            result.put("success",false);
        }
        return result;
    }










    /**
     * 提取上下文
     * @param processContext
     * @param listener
     * @return
     */
    private List<ChatMessageDTO> getAiChatSessionMessage(ChatbotFlowProcessContext processContext,StreamEventSourceListener listener) {
        // 提取会话上下文
        Map<String,Object>  environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if (Objects.isNull(environmentInfo)){
            environmentInfo =new HashMap<>();
        }
        GetChatMessageParamDTO paramDTO = new GetChatMessageParamDTO();
        paramDTO.setMemoryId((String) environmentInfo.getOrDefault("sessionMemoryId",null));
        // 指的是消息的条数
        paramDTO.setMessageNums((Integer) environmentInfo.getOrDefault("sessionMemoryRounds",20));
        paramDTO.setWithExtraMessage((boolean) environmentInfo.getOrDefault("withExtraMessage",false));
        String businessScene = (String) environmentInfo.getOrDefault("businessScene",RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
        paramDTO.setBusinessScene(businessScene);
        paramDTO.setPin(listener.getScreenItemInfo().getPin());

        // 提取会话上下文
        return aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(paramDTO);
    }



    public <T> CompletableFuture<T> getOrCall(String code, Supplier<T> supplier,Map<String, CompletableFuture<?>> interfaceFutureMap) {
        return (CompletableFuture<T>) interfaceFutureMap.computeIfAbsent(code, k -> asyncCall(supplier));
    }


    public <T> CompletableFuture<T> asyncCall(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, aiStreamChatBusinessTTLThreadPoolTaskExecutor);
    }


}
