package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.component;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatPatientInfoForSelectComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName RobotChatbotIntentRecognitionFlowNode_Vega
 * @Author gaoyanguo3
 * @Description 意档案选择节点，后续通用
 * @Date 09:55 2025/9/2
 **/
public class RobotChatbotPatientSelectFlowNode_Vega extends SingletonScript {

    @Autowired
    private AiChatPatientInfoForSelectComponent aiChatPatientInfoForSelectComponent;

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private DuccUtil duccUtil;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotPatientSelectFlowNode_Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        CallerInfo callerInfo = UmpUtil.getInstance().start( "screenTool.patientSelect_MONITOR"+ "_" + listener.getScreenItemInfo().getScreenItemId());
        boolean success = true;
        try {
            Map<String,Object>  selectResult  =new HashMap<>();
            // 优先校验风控
            try {
                String content = null;
                String type = listener.getParam().getQuery().getType();
                if (Objects.equals(type,"text")){
                    content = listener.getParam().getQuery().getContent();
                }
                if (StringUtil.isNotBlank(content)){
                    String wordsConfig= duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG_NEW,"ai_chatbot_patient_select_risk_words_config");
                    if (containsRiskWord(content, wordsConfig)) {
                        logger.info("RobotChatbotPatientSelectFlowNode_Vega.run 命中风控词，内容：{}", content);
                        // 这里直接return或者其他你需要的处理
                        return result;
                    }
                }
            }catch (Throwable ex){
                logger.error("RobotChatbotPatientSelectFlowNode_Vega.run ex",ex);
            }
            Long selectPatientId =listener.getVariable("selectPatientId",Long.class);
            if (Objects.isNull(selectPatientId)){
                // 获取用户已经选择的档案
                List<Map<String, Object>> mapList = aiChatPatientInfoForSelectComponent.buildAllPatientInfoForModelSelect(listener.getScreenItemInfo().getPin());
                if (CollectionUtil.isEmpty(mapList)){
                    logger.info("RobotChatbotPatientSelectFlowNode_Vega.modelSelectPatientInfo.run 用户下没有 没有档案");
                    return result;
                }
                // 调用山河模型选择档案
                Map<String, Object> llmResult = invokePatientSelectLlm(listener,processContext,mapList);
                String llmContent = (String) llmResult.get("llmContent");
                // 0000代表模型没有选择出来，此时不应该有档案
                if (StringUtil.isBlank(llmContent)){
                    Optional<Map<String, Object>> optionalResult = mapList.stream()
                            .filter(map -> {
                                Object relationValue = map.get("relation");
                                return "1".equals(String.valueOf(relationValue));
                            })
                            .findFirst();
                    if (optionalResult.isPresent()){
                        selectResult =   optionalResult.get();
                    }
                }else if (Objects.equals(llmContent,"0000000")){
                    logger.info("RobotChatbotPatientSelectFlowNode_Vega.modelSelectPatientInfo.run 模型返回000000");
                }else {
                    selectPatientId = Long.valueOf(StringUtil.trim(llmContent));
                    Long finalSelectPatientId = selectPatientId;
                    Optional<Map<String, Object>> optionalResult = mapList.stream()
                            .filter(map -> {
                                Long pid = (Long) map.get("pid");
                                return Objects.equals(pid, finalSelectPatientId);
                            })
                            .findFirst();
                    if (optionalResult.isPresent()){
                        selectResult=  optionalResult.get();
                    }
                }
            }else {
                selectResult = aiChatPatientInfoForSelectComponent.buildSelectPatientInfo(listener.getScreenItemInfo().getPin(),selectPatientId);
            }
            if (MapUtil.isNotEmpty(selectResult)){
                processContext.putCompResult(RobotConstants.PATIENT_SELECT_RESULT, selectResult);
            }
            logger.info("RobotChatbotPatientSelectFlowNode_Vega.modelSelectPatientInfo selectResult={}", JsonUtil.toJSONString(selectResult));
        }catch (Throwable e){
            logger.error("RobotChatbotPatientSelectFlowNode_Vega.modelSelectPatientInfo.run  ex",e);
            success = false;
        }finally {
            if (!success){
                UmpUtil.getInstance().error(callerInfo);
            }
            UmpUtil.getInstance().end(callerInfo);
        }

        return result;
    }


    public static boolean containsRiskWord(String content, String wordsConfigJson) {
        if (StringUtil.isBlank(content) || StringUtil.isBlank(wordsConfigJson)) {
            return false;
        }
        JSONObject configJson = JSON.parseObject(wordsConfigJson);
        String contentLower = content.toLowerCase();

        // 遍历所有类别和关键词
        return configJson.entrySet().stream()
                .flatMap(entry -> {
                    List<String> words = ((JSONArray) entry.getValue()).toJavaList(String.class);
                    return words.stream();
                })
                .anyMatch(word -> contentLower.contains(word.toLowerCase()));
    }


    private  Map<String,Object>  invokePatientSelectLlm(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext,List<Map<String, Object>> allPatientInfo){
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(),environmentInfo);
        chatModelParam.setRouterCode("C_pharmaist_gen_general");
        chatModelParam.setBizCode("choose_best_pid");
        chatModelParam.setTimeout(2000);
        Map<String, Object> userInputs = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
        if (MapUtil.isEmpty(userInputs)){
            userInputs =new HashMap<>();
        }
        Map<String,Object>  shanHeVariableMap =new HashMap<>(userInputs);
        shanHeVariableMap.put("Patients_History",allPatientInfo);
        Long selectPatientId = listener.getVariable("selectPatientId",Long.class);
        shanHeVariableMap.put("patient_id",selectPatientId);
        chatModelParam.setUserInputs(shanHeVariableMap);
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        return llmResult;
    }



}
