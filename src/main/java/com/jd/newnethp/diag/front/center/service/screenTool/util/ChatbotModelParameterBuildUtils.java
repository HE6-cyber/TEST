package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName ChatbotModelParameterBuildUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 22:03 2025/6/23
 **/
@Slf4j
public class ChatbotModelParameterBuildUtils {

    public static Map<String,Object> buildModelParameter(String appKey,
                                                         String sceneCode,
                                                         String pin, String requestId,
                                                         List<ChatMessageDTO> messageList, List<ChatMessageDTO> messagesHistory,String model){
        Map<String,Object>  modelParameter =new HashMap<>();
        modelParameter.put("app_key",appKey);
        Map<String,Object> parameter =new HashMap<>();

        Map<String,Object> input =new HashMap<>();

        Map<String,Object> message_communicate =new HashMap<>();
        message_communicate.put("app_key",appKey);
        message_communicate.put("scene_code",sceneCode);
        message_communicate.put("pin",pin);
        message_communicate.put("x_request_id",requestId);
        message_communicate.put("model",model);

        List<Object> messages =new ArrayList<>();
        messages.addAll(messageList);
        message_communicate.put("messages",messages);
        message_communicate.put("messages_history",messagesHistory);

        input.put("message_communicate",message_communicate);
        parameter.put("input",input);
        modelParameter.put("parameter",parameter);
        modelParameter.put("x_request_id",requestId);
        return modelParameter;
    }


    public static Map<String,Object> buildModelParameterWithEnvironment(
                                                         Map<String,Object> environment,
                                                         List<ChatMessageDTO> messageList, List<ChatMessageDTO> messagesHistory){
        if (Objects.isNull(environment)){
            log.error("ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment 环境参数为空");
            return null;
        }
        String  appKey = (String) environment.get("app_key");
        String  scene_code = (String) environment.get("sceneCode");
        String  pin = (String) environment.get("pin");
        String  requestId = (String) environment.get("streamChatId");
        String  model = (String) environment.get("model");
        return buildModelParameter(appKey,scene_code,pin,requestId,messageList,messagesHistory,model);
    }


    /**
     * 构建提词的参数
     * @param environment
     * @param messageList
     * @param messagesHistory
     * @param intent
     * @return
     */
    public   static Map<String,Object> buildExtractDataParameterWithEnvironment(
            Map<String,Object> environment,
            List<ChatMessageDTO> messageList,
            List<ChatMessageDTO> messagesHistory,
            String intent){
        if (Objects.isNull(environment)){
            log.error("ChatbotModelParameterBuildUtils.buildExtractDataParameterWithEnvironment 环境参数为空");
            return null;
        }
        String  appKey = (String) environment.get("app_key");
        String  scene_code = (String) environment.get("sceneCode");
        String  pin = (String) environment.get("pin");
        String  requestId = (String) environment.get("streamChatId");
        String  model = (String) environment.get("model");
        String  toolType = (String) environment.get("toolType");
        return buildExtractDataModelParameter(appKey,scene_code,pin,requestId,messageList,messagesHistory,intent,toolType,model);

    }

    public   static Map<String,Object> buildExtractDataModelParameter(String appKey,
                                                           String sceneCode,
                                                           String pin, String requestId,
                                                           List<ChatMessageDTO> messageList,
                                                           List<ChatMessageDTO> messagesHistory,
                                                           String intent,String toolType,String model
                                                                      ){
        Map<String, Object> param = buildModelParameter(appKey, sceneCode, pin, requestId, messageList, messagesHistory,model);

        Map<String,Object> parameter = (Map<String, Object>) param.getOrDefault("parameter", new HashMap<>());

        Map<String,Object> input = (Map<String, Object>) parameter.getOrDefault("input", new HashMap<>());
        input.put("tool_type",toolType);

        if (StringUtil.isNotBlank(intent)){
            Map<String,Object> intentMap =new HashMap<>();
            Map<String,Object> intentParam =new HashMap<>();
            intentParam.put("intent",Collections.singletonList(intent));
            intentMap.put("intent",intentParam);
            input.put("intent",intentMap);
        }

        parameter.put("input",input);
        param.put("parameter",parameter);

        return param;
    }

    /**
     * 药品说明书参数构建
     * @param environment
     * @param messageList
     * @return
     */
    public   static Map<String,Object> buildWebSearchParameterWithEnvironment(
            Map<String,Object> environment,
            List<ChatMessageDTO> messageList,
            String model,Integer count){
        if (Objects.isNull(environment)){
            log.error("ChatbotModelParameterBuildUtils.buildWebSearchParameterWithEnvironment 环境参数为空");
            return null;
        }
        Map<String,Object> webSearchParam = new HashMap<>();
        webSearchParam.put("page",1);
        webSearchParam.put("pageSize",count);
        webSearchParam.put("count",count);
        webSearchParam.put("messages",messageList);
        webSearchParam.put("stream",false);
        webSearchParam.put("model",model);
        webSearchParam.put("result_format","jdh_std");
        return webSearchParam;
    }

    public   static Map<String,String> buildWebSearchHeadersWithEnvironment(
            Map<String,Object> environment){
        if (Objects.isNull(environment)){
            log.error("ChatbotModelParameterBuildUtils.buildWebSearchHeadersWithEnvironment 环境参数为空");
            return null;
        }
        String  appKey = (String) environment.get("app_key");
        String  requestId = (String) environment.get("streamChatId");
        Map<String,String> webSearchParam = new HashMap<>();
        webSearchParam.put("Authorization",appKey);
        webSearchParam.put("Content-Type","application/json");
        webSearchParam.put("X-Request-Id",requestId);
        return webSearchParam;
    }


    /**
     * 药品说明书参数构建
     * @param environment
     * @param messageList
     * @param messagesHistory
     * @param drugs
     * @return
     */
    public   static Map<String,Object> buildDrugInstructionsParameterWithEnvironment(
            Map<String,Object> environment,
            List<ChatMessageDTO> messageList,
            List<ChatMessageDTO> messagesHistory,
            List<String> drugs,List<Map<String,Object>> tags,List<String> skus){
        if (Objects.isNull(environment)){
            log.error("ChatbotModelParameterBuildUtils.buildDrugInstructionsParameterWithEnvironment 环境参数为空");
            return null;
        }
        String  appKey = (String) environment.get("app_key");
        String  scene_code = (String) environment.get("sceneCode");
        String  pin = (String) environment.get("pin");
        String  requestId = (String) environment.get("streamChatId");
        String  model = (String) environment.get("model");
        return buildDrugInstructionsParameter(appKey,scene_code,pin,requestId,messageList,messagesHistory,model,drugs,tags,skus);

    }


    /**
     * 药品说明书参数构建
     * @param environment
     * @param messageList
     * @param messagesHistory
     * @return
     */
    public   static Map<String,Object> buildRerankParameterWithEnvironment(
            Map<String,Object> environment,
            List<ChatMessageDTO> messageList,
            List<ChatMessageDTO> messagesHistory,
            Object recall_web_result_list){
        if (Objects.isNull(environment)){
            log.error("ChatbotModelParameterBuildUtils.buildRerankParameterWithEnvironment 环境参数为空");
            return null;
        }
        String  appKey = (String) environment.get("app_key");
        String  scene_code = (String) environment.get("sceneCode");
        String  pin = (String) environment.get("pin");
        String  requestId = (String) environment.get("streamChatId");
        String  model = (String) environment.get("model");
        return buildRerankParameter(appKey,scene_code,pin,requestId,messageList,messagesHistory,model,recall_web_result_list);

    }

    private static Map<String, Object> buildRerankParameter(String appKey, String sceneCode, String pin, String requestId, List<ChatMessageDTO> messageList, List<ChatMessageDTO> messagesHistory, String model, Object recallWebResultList) {
        Map<String, Object> param = buildModelParameter(appKey, sceneCode, pin, requestId, messageList, messagesHistory,model);

        Map<String,Object> parameter = (Map<String, Object>) param.getOrDefault("parameter", new HashMap<>());

        Map<String,Object> input = (Map<String, Object>) parameter.getOrDefault("input", new HashMap<>());
        input.put("recall_web_result_list",recallWebResultList);

        parameter.put("input",input);
        param.put("parameter",parameter);

        return param;
    }


    /**
     * 拼接药品说明书参数
     * @param environment
     * @param messageList
     * @param messagesHistory
     * @param drugs
     * @return
     */
    public   static Map<String,Object> buildDrugKnowledgeParameterWithEnvironment(
            Map<String,Object> environment,
            List<ChatMessageDTO> messageList,
            List<ChatMessageDTO> messagesHistory,
            List<String> drugs,
            List<Map<String,Object>> tags,List<Map<String,Object>> knowledge,Map<String,Object> prompt_config){
        if (Objects.isNull(environment)){
            log.error("ChatbotModelParameterBuildUtils.buildDrugKnowledgeParameterWithEnvironment 环境参数为空");
            return null;
        }
        String  appKey = (String) environment.get("app_key");
        String  scene_code = (String) environment.get("sceneCode");
        String  pin = (String) environment.get("pin");
        String  requestId = (String) environment.get("streamChatId");
        String  model = (String) environment.get("model");
        return buildDrugKnowledgeParameter(appKey,scene_code,pin,requestId,messageList,messagesHistory,model,drugs,tags,knowledge,prompt_config);

    }


    private static Map<String, Object> buildDrugKnowledgeParameter(String appKey, String sceneCode, String pin, String requestId, List<ChatMessageDTO> messageList, List<ChatMessageDTO> messagesHistory, String model, List<String> drugs,
                                                                   List<Map<String, Object>> tags,List<Map<String,Object>> knowledge,Map<String,Object> prompt_config) {
        Map<String, Object> param = buildModelParameter(appKey, sceneCode, pin, requestId, messageList, messagesHistory,model);

        Map<String,Object> parameter = (Map<String, Object>) param.getOrDefault("parameter", new HashMap<>());

        Map<String,Object> input = (Map<String, Object>) parameter.getOrDefault("input", new HashMap<>());
        input.put("drugs",drugs);
        input.put("tags",tags);
        input.put("knowledge",knowledge);
        input.put("prompt_config",prompt_config);

        parameter.put("input",input);
        param.put("parameter",parameter);

        return param;
    }



    /**
     * druaQa
     * @param environment
     * @param messageList
     * @param messagesHistory
     * @param drugs
     * @return
     */
    public   static Map<String,Object> buildDrugQAParameterWithEnvironment(
            Map<String,Object> environment,
            List<ChatMessageDTO> messageList,
            List<ChatMessageDTO> messagesHistory,
            List<String> drugs,
            List<String> tags,Object knowledgeContent,String query){
        if (Objects.isNull(environment)){
            log.error("ChatbotModelParameterBuildUtils.buildDrugQAParameterWithEnvironment 环境参数为空");
            return null;
        }
        String  appKey = (String) environment.get("app_key");
        String  scene_code = (String) environment.get("sceneCode");
        String  pin = (String) environment.get("pin");
        String  requestId = (String) environment.get("streamChatId");
        String  model = (String) environment.get("model");
        return buildDrugQAParameter(appKey,scene_code,pin,requestId,messageList,messagesHistory,model,drugs,tags,knowledgeContent,query);

    }


    private static Map<String, Object> buildDrugQAParameter(String appKey, String sceneCode, String pin, String requestId, List<ChatMessageDTO> messageList, List<ChatMessageDTO> messagesHistory, String model, List<String> drugs,
                                                                   List<String> tags,Object knowledge,String query) {
        Map<String, Object> param = buildModelParameter(appKey, sceneCode, pin, requestId, messageList, messagesHistory,model);

        Map<String,Object> parameter = (Map<String, Object>) param.getOrDefault("parameter", new HashMap<>());

        Map<String,Object> input = (Map<String, Object>) parameter.getOrDefault("input", new HashMap<>());
        input.put("drugs",drugs);
        input.put("tags",tags);
        input.put("drug_search_result",knowledge);
        input.put("query",query);

        parameter.put("input",input);
        param.put("parameter",parameter);

        return param;
    }



    /**
     * druaQa
     * @param environment
     * @param messageList
     * @param messagesHistory
     * @return
     */
    public   static Map<String,Object> buildDrugQAKnowledgeParameterWithEnvironment(
            Map<String,Object> environment,
            List<ChatMessageDTO> messageList,
            List<ChatMessageDTO> messagesHistory,
            Object qaResult){
        if (Objects.isNull(environment)){
            log.error("ChatbotModelParameterBuildUtils.buildDrugQAKnowledgeParameterWithEnvironment 环境参数为空");
            return null;
        }
        String  appKey = (String) environment.get("app_key");
        String  scene_code = (String) environment.get("sceneCode");
        String  pin = (String) environment.get("pin");
        String  requestId = (String) environment.get("streamChatId");
        String  model = (String) environment.get("model");
        return buildDrugQAKnowledgeParameter(appKey,scene_code,pin,requestId,messageList,messagesHistory,model,qaResult);

    }


    private static Map<String, Object> buildDrugQAKnowledgeParameter(String appKey, String sceneCode, String pin, String requestId, List<ChatMessageDTO> messageList, List<ChatMessageDTO> messagesHistory, String model, Object qaResult ) {
        Map<String, Object> param = buildModelParameter(appKey, sceneCode, pin, requestId, messageList, messagesHistory,model);

        Map<String,Object> parameter = (Map<String, Object>) param.getOrDefault("parameter", new HashMap<>());

        Map<String,Object> input = (Map<String, Object>) parameter.getOrDefault("input", new HashMap<>());
        input.put("l_drug_qa_result",qaResult);

        parameter.put("input",input);
        param.put("parameter",parameter);

        return param;
    }

    /**
     * 药品说明书参数构建
     * @param appKey
     * @param sceneCode
     * @param pin
     * @param requestId
     * @param messageList
     * @param messagesHistory
     * @param model
     * @param drugs
     * @return
     */
    public   static Map<String,Object> buildDrugInstructionsParameter(String appKey,
                                                                      String sceneCode,
                                                                      String pin, String requestId,
                                                                      List<ChatMessageDTO> messageList,
                                                                      List<ChatMessageDTO> messagesHistory,
                                                                      String model,
                                                                      List<String> drugs,List<Map<String,Object>> tags,List<String> skus
    ){
        Map<String, Object> param = buildModelParameter(appKey, sceneCode, pin, requestId, messageList, messagesHistory,model);

        Map<String,Object> parameter = (Map<String, Object>) param.getOrDefault("parameter", new HashMap<>());

        Map<String,Object> input = (Map<String, Object>) parameter.getOrDefault("input", new HashMap<>());
        input.put("drugs",drugs);
        input.put("tags",tags);
        input.put("skus",skus);

        parameter.put("input",input);
        param.put("parameter",parameter);

        return param;
    }

    private static List<String>   separationImg(String imgUrl){
        List<String> itemsList = Arrays.stream(imgUrl.split(","))
                .collect(Collectors.toList());
        return itemsList;
    }


    private static void buildSseStreamQuery(ChatbotStreamRequestParam param, ShanHeAgentStreamChatModelParam shanHeAgentStreamChatModelParam) {
        String type = param.getQuery().getType();
        ChatbotStreamQueryParam query = param.getQuery();
        JSONObject customBizJsonObj = RobotMsgParseUtil.parseQueryCustomBizObj(param);
        boolean isHealthyRecordPatientSelectBizCode = false;
        if (Objects.nonNull(customBizJsonObj)){
            isHealthyRecordPatientSelectBizCode = customBizJsonObj.containsKey("patientId");
        }
        if (Objects.equals(type,"text")){
            shanHeAgentStreamChatModelParam.setQuery(query.getContent());
            // 如果是切换档案的话，则直接把上一条消息的文本内容传给模型
            if (isHealthyRecordPatientSelectBizCode){
                String msgText = customBizJsonObj.getString("lastQuery");
                if (StringUtil.isNotBlank(msgText)){
                    shanHeAgentStreamChatModelParam.setQuery(msgText);
                }
            }
        }else if (Objects.equals(type,"image")){
            String imgUrl = query.getUrl();
            if (StringUtil.isNotBlank(imgUrl)) {
                List<String> separationImgList = separationImg(imgUrl);
                shanHeAgentStreamChatModelParam.setFileType("image");
                shanHeAgentStreamChatModelParam.setFileUrl(separationImgList);
            }
        }else if (Objects.equals(type,"template2")){
            final String content = query.getContent();
            final JSONObject jsonObject = JSON.parseObject(content);
            final String text = jsonObject.getString("text");
            final String imgUrl1 = jsonObject.getString("imgUrl");
            shanHeAgentStreamChatModelParam.setQuery(text);
            if (StringUtil.isNotBlank(imgUrl1)) {
                List<String> separationImgList = separationImg(imgUrl1);
                shanHeAgentStreamChatModelParam.setFileType("image");
                shanHeAgentStreamChatModelParam.setFileUrl(separationImgList);
            }
        }

    }


    public static ShanHeAgentStreamChatModelParam  buildBasicStreamChatModelParamWithEnvironment(ChatbotStreamRequestParam param,Map<String,Object> environment){
        ShanHeAgentStreamChatModelParam shanHeAgentStreamChatModelParam = buildByEnvironment(environment);
        buildSseStreamQuery(param,shanHeAgentStreamChatModelParam);
        return shanHeAgentStreamChatModelParam;
    }

    public static ShanHeAgentStreamChatModelParam  buildByEnvironment(Map<String, Object> environment) {
        String pin = (String) environment.get("pin");
        ShanHeAgentStreamChatModelParam shanHeAgentStreamChatModelParam =new ShanHeAgentStreamChatModelParam();
        shanHeAgentStreamChatModelParam.setBusinessScene("ai_assistant_agent");
        shanHeAgentStreamChatModelParam.setUserPin(pin);
        shanHeAgentStreamChatModelParam.setTenantId("JD8888");

        String  apiUrl = (String) environment.get("shanHeApiUrl");
        Integer apiEnv = (Integer) environment.get("shanHeEnv");
        String shanHeAppToken = (String) environment.get("shanHeAppToken");
        String conversionId = (String) environment.get("sessionMemoryId");
        String streamChatId = (String) environment.get("streamChatId");
        String routerCode = (String) environment.get("routerCode");
        Long shanHeSpaceId = (Long) environment.get("shanHeSpaceId");
        shanHeAgentStreamChatModelParam.setApiHttpUrl(apiUrl);
        shanHeAgentStreamChatModelParam.setAppToken(shanHeAppToken);
        shanHeAgentStreamChatModelParam.setEnvType(apiEnv);
        shanHeAgentStreamChatModelParam.setConversationId(conversionId);
        shanHeAgentStreamChatModelParam.setStreamChatId(streamChatId);
        shanHeAgentStreamChatModelParam.setRouterCode(routerCode);
        shanHeAgentStreamChatModelParam.setSpaceId(shanHeSpaceId);
        return shanHeAgentStreamChatModelParam;

    }


    public static ShanHeAgentStreamChatModelParam  buildStreamChatModelWithEnvironment(String query,Map<String,Object> environment){
        ShanHeAgentStreamChatModelParam shanHeAgentStreamChatModelParam = buildByEnvironment(environment);
        shanHeAgentStreamChatModelParam.setQuery(query);
        return shanHeAgentStreamChatModelParam;
    }



    public static String   getTextQuery(ChatbotStreamRequestParam param){
        if(!param.getQuery().getType().equals("text")){
            return null;
        }
        return param.getQuery().getContent();
    }


}
