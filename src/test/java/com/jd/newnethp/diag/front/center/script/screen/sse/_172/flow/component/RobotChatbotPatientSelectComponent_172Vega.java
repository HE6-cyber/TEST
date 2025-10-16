package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.component;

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
 * @ClassName RobotChatbotPatientSelectComponent_172Vega
 * @Author gaoyanguo3
 * @Description  选择档案的逻辑：首先将多个pid的姓名/年龄/性别信息传给大模型，让大模型选择与当前query、sku最匹配的pid，若大模型超时（2s）或者格式出错，则默认选择本人标签的pid，若无本人/多个本人则取第一个pid
 * @Date 17:27 2025/7/18
 **/
public class RobotChatbotPatientSelectComponent_172Vega extends SingletonScript {


    @Autowired
    private AiChatPatientInfoForSelectComponent aiChatPatientInfoForSelectComponent;

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private DuccUtil duccUtil;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotPatientSelectComponent_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> selectResult =new HashMap<>();
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext context = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        CallerInfo callerInfo = UmpUtil.getInstance().start( "screenTool.patientSelect_MONITOR"+ "_" + listener.getScreenItemInfo().getScreenItemId());
        boolean success = true;
        try {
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
                        logger.info("RobotChatbotPatientSelectComponent_172Vega.run 命中风控词，内容：{}", content);
                        // 这里直接return或者其他你需要的处理
                        return selectResult;
                    }
                }
            }catch (Throwable ex){
                logger.error("RobotChatbotPatientSelectComponent_172Vega.run ex",ex);
            }
            Long selectPatientId =listener.getVariable("selectPatientId",Long.class);
            if (Objects.isNull(selectPatientId)){
                // 获取用户已经选择的档案
                List<Map<String, Object>> mapList = aiChatPatientInfoForSelectComponent.buildAllPatientInfoForModelSelect(listener.getScreenItemInfo().getPin());
                if (CollectionUtil.isEmpty(mapList)){
                    logger.info("RobotChatbotPatientSelectComponent_172Vega.modelSelectPatientInfo.run 用户下没有 没有档案");
                    return selectResult;
                }
                // 调用山河模型选择档案
                Map<String, Object> llmResult = invokePatientSelectLlm(listener, context, mapList);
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
                        return  optionalResult.get();
                    }
                }else if (Objects.equals(llmContent,"0000000")){
                    logger.info("RobotChatbotPatientSelectComponent_172Vega.modelSelectPatientInfo.run 模型返回000000");
                }else {
                    selectPatientId = Long.valueOf(llmContent);
                    Long finalSelectPatientId = selectPatientId;
                    Optional<Map<String, Object>> optionalResult = mapList.stream()
                            .filter(map -> {
                                Long pid = (Long) map.get("pid");
                                return Objects.equals(pid, finalSelectPatientId);
                            })
                            .findFirst();
                    if (optionalResult.isPresent()){
                        return  optionalResult.get();
                    }
                }
            }else {
                selectResult = aiChatPatientInfoForSelectComponent.buildSelectPatientInfo(listener.getScreenItemInfo().getPin(),selectPatientId);
            }
        }catch (Throwable e){
            logger.error("RobotChatbotPatientSelectComponent_172Vega.modelSelectPatientInfo.run  ex",e);
            success = false;
        }finally {
            if (!success){
                UmpUtil.getInstance().error(callerInfo);
            }
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("RobotChatbotPatientSelectComponent_172Vega.modelSelectPatientInfo selectResult={}", JsonUtil.toJSONString(selectResult));
        return selectResult;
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
        chatModelParam.setRouterCode("nutrition.best_Pid");
        chatModelParam.setBizCode("nutrition_best_Pid");
        chatModelParam.setTimeout(3000);
        Map<String, Object> userInputs = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
        if (MapUtil.isEmpty(userInputs)){
            userInputs =new HashMap<>();
        }
        userInputs.put("Patients_History",allPatientInfo);
        Long selectPatientId = listener.getVariable("selectPatientId",Long.class);
        userInputs.put("patient_id",selectPatientId);
        chatModelParam.setUserInputs(userInputs);
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        userInputs.remove("Patients_History");
        userInputs.remove("patient_id");
        return llmResult;
    }
}
