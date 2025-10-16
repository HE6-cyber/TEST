package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName RobotChatbotGetDetailedChiefComplaint_174Vega
 * @Author gaoyanguo3
 * @Description 174详细问诊过程-生成主诉
 * @Date 15:20 2025/8/7
 **/
public class RobotChatbotGetDetailedChiefComplaint_174Vega extends SingletonScript {



    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotGetDetailedChiefComplaint_174Vega.run binding={}", JsonUtil.toJSONString(binding));
        String  httpUrl = propertyUtil.getShanHeApiDomain()+"/sse/agent/api/completions";
        Map<String,Object> result =new HashMap<>();
        try {
            Long patientId = (Long) binding.getVariable("patientId");
            String userPin = (String) binding.getVariable("userPin");
            String detailedId = (String) binding.getVariable("detailedId");
            String streamChatId = (String) binding.getVariable("streamChatId");
            Long streamItemId = (Long) binding.getVariable("screenItemId");
            Integer currentRounds = (Integer) binding.getVariable("currentRounds");
            if (Objects.isNull(currentRounds)){
                currentRounds = 10;
            }

            GetChatMessageParamDTO paramDTO = new GetChatMessageParamDTO();
            paramDTO.setPin(userPin);
            paramDTO.setMemoryId(detailedId);
            paramDTO.setMessageNums(currentRounds*2);
            List<ChatMessageDTO> chatMessage = aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(paramDTO);
            if (CollectionUtil.isEmpty(chatMessage)){
                return result;
            }
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("X-Request-ID", streamChatId);
            headers.put("appToken", "B294495A3669EB4169B87211BB2F3166");

            Map<String, Object> body = new HashMap<>();
            body.put("query", "");
            body.put("appId", 702L);
            body.put("envType", 1);
            body.put("historyMessages",chatMessage);
            Map<String, Object> userInputs = new HashMap<>();
            if (Objects.nonNull(patientId)){
                PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(userPin,patientId);
                if (Objects.nonNull(patientBaseInfoDTO)){
                    String sexStr = getSexStr(patientBaseInfoDTO);
                    String healthRecord = "年龄:"+patientBaseInfoDTO.getAge()+";"+"性别:"+sexStr;
                    userInputs.put("Health_Record",healthRecord);
                }
            }
            body.put("userInputs",userInputs);

            HttpResponse httpResponse = HttpRequest.post(httpUrl)
                    .addHeaders(headers)
                    .timeout(4000)
                    .body(JsonUtil.toJSONString(body))
                    .execute();
            String  content = null;
            if (httpResponse.getStatus() == HttpStatus.HTTP_OK) {
                String responseBody = httpResponse.body();
                logger.info("RobotChatbotGetDetailedChiefComplaint_174Vega.fetchContent resultBody={}", responseBody);
                if (StringUtil.isNotBlank(responseBody)) {
                    JSONObject jsonObject = JSONObject.parseObject(responseBody);
                    String code = jsonObject.getString("code");
                    if (Objects.equals(code, "0000")) {
                        JSONObject data = jsonObject.getJSONObject("data");
                        if (data != null) {
                            JSONArray jsonArray = data.getJSONArray("choices");
                            if (jsonArray != null && !jsonArray.isEmpty()) {
                                JSONObject dataJsonObj = jsonArray.getJSONObject(0);
                                if (Objects.nonNull(dataJsonObj)) {
                                    JSONObject message = dataJsonObj.getJSONObject("message");
                                    if (message != null) {
                                        content = message.getString("content");
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (StringUtil.isNotBlank(content)){
                content = content.replace("```", "").replace("json", "").replace("\n", "").replace(" ", "");;
            }
            logger.info("RobotChatbotGetDetailedChiefComplaint_174Vega.run content={}",content);
            if (StringUtil.isNotBlank(content)){
                String chiefComplaintInfoKey = RobotRedisKeyUtil.getDetailedQaChiefComplaintInfoKey(streamItemId, detailedId);
                jimRedisService.setEx(chiefComplaintInfoKey,content,7, TimeUnit.DAYS);
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotGetDetailedChiefComplaint_174Vega.run ex",ex);
        }
        return result;
    }

    @NotNull
    private static String getSexStr(PatientBaseInfoDTO patientBaseInfoDTO) {
        Integer sex = patientBaseInfoDTO.getSex();
        String sexStr = "";
        if (Objects.equals(sex,1)){
            sexStr = "男";
        }else if (Objects.equals(sex,2)){
            sexStr ="女";
        }
        return sexStr;
    }
}
