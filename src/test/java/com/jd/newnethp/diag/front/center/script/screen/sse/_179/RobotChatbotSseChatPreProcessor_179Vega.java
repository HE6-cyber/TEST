package com.jd.newnethp.diag.front.center.script.screen.sse._179;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.health.scale.export.dto.ScaleInfoDTO;
import com.jd.health.scale.export.param.ScaleInfoParam;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.ai.JDHDoctorAiAvatarClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.diag.client.aiavatar.dto.JDHDoctorAiAvatarInfoDTO;
import com.jdh.nethp.doctor.diag.client.aiavatar.param.DoctorAiAvatarInQueryParam;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * sse主脚本中的前置处理
 */
public class RobotChatbotSseChatPreProcessor_179Vega extends SingletonScript {

    @Autowired
    private VegaService vegaService;

    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private JDHDoctorAiAvatarClientRpc jdhDoctorAiAvatarClientRpc;



    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        try {
            logger.info("RobotChatbotSseChatPreProcessor_179Vega.run binding={}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                logger.error("RobotChatbotSseChatPreProcessor_179Vega.run listener为空");
                return resultMap;
            }
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) chatbotSseListener;


            JSONObject customerJsonData = JsonUtil.parseObject(listener.getParam().getQuery().getCustomJsonData());
            JSONObject bizResult = customerJsonData.getJSONObject("bizResult");
            JSONObject customBiz = customerJsonData.getJSONObject("customBiz");
            if (customBiz != null &&
                    (Objects.equals(customBiz.getString("bizCode"), "doctorServiceOpeningWelcomeMessage")
                            || Objects.equals(customBiz.getString("bizCode"), "doctorProfileText"))) {
                // 欢迎语切源
                if(grayscaleService.simpleGrayscale("aiDoctorWelcomeMessage",listener.getParam().getUserPin(),false)) {
                    JSONObject attachmentPreWords = new JSONObject();
                    attachmentPreWords.put("code", "loading");
                    attachmentPreWords.put("position", "process");
                    Map<String, Object> wordsMap = new HashMap<>();
                    wordsMap.put("text", "...");
                    wordsMap.put("processText", "思考中");
                    attachmentPreWords.put("data", wordsMap);
                    listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));
                    DoctorAiAvatarInQueryParam doctorAiAvatarInQueryParam = new DoctorAiAvatarInQueryParam();
                    doctorAiAvatarInQueryParam.setTenantType("JD8888");
                    doctorAiAvatarInQueryParam.setDoctorId(Long.valueOf(listener.getScreenItemInfo().getExtInfo().get("doctorId").toString()));
                    JDHDoctorAiAvatarInfoDTO jdhDoctorAiAvatarInfoDTO = jdhDoctorAiAvatarClientRpc.queryDoctorAiAvatarInfo("RobotChatbotSseChatPreProcessor_179Vega", doctorAiAvatarInQueryParam);
                    if(Objects.nonNull(jdhDoctorAiAvatarInfoDTO) && Objects.equals(jdhDoctorAiAvatarInfoDTO.getHomepageAvatarStatus(), 1) && Objects.equals(jdhDoctorAiAvatarInfoDTO.getHomepageAiAvatarPatientSeeStatus(), 1)){
                        listener.onLLmTextEvent(jdhDoctorAiAvatarInfoDTO.getGoodAtAndIntroduction());
                        Map<String,Object> data = new HashMap<>();
                        data.put("isFakeNew",true);
                        listener.onCustomBizDataEvent(data);
                        resultMap.put("isFinish", true);
                        listener.putVariable("sendDongDongStop", true);
                    }
                }else{
                    JSONObject attachmentPreWords = new JSONObject();
                    attachmentPreWords.put("code", "loading");
                    attachmentPreWords.put("position", "process");
                    Map<String, Object> wordsMap = new HashMap<>();
                    wordsMap.put("text", "...");
                    wordsMap.put("processText", "思考中");
                    attachmentPreWords.put("data", wordsMap);
                    listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));
                }
                return resultMap;
            } else if (customBiz != null &&
                    (Objects.equals(customBiz.getString("bizCode"), "consult_patient_select_179"))) {
                JSONObject attachmentPreWords = new JSONObject();
                attachmentPreWords.put("code", "loading");
                attachmentPreWords.put("position", "process");
                Map<String, Object> wordsMap = new HashMap<>();
                wordsMap.put("text", "...");
                wordsMap.put("processText", "思考中");
                attachmentPreWords.put("data", wordsMap);
                listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));
                String llmText = customBiz.getString("llmText");
                if (StringUtil.isBlank(llmText)) {
                    llmText = "请您完善患者信息。";
                }
                listener.onLLmTextEvent(llmText);

                String desc_content = customBiz.getString("desc_content");

                JSONObject resultAddChat = new JSONObject();
                resultAddChat.put("code", "symptomConsult_patientSelect");
                Map<String, Object> bizData = new HashMap<>();
                bizData.put("bizCode", "submitDoctorCard");
                bizData.put("node", "patientSelect");
                bizData.put("desc_content", desc_content);
                resultAddChat.put("customBiz", bizData);
                resultAddChat.put("position", "suffix");
                resultAddChat.put("lastEnd", true);
                listener.onAttachmentEvent(Collections.singletonList(resultAddChat));
                resultMap.put("isFinish", true);
                return resultMap;

            } else if (customBiz != null &&
                    (Objects.equals(customBiz.getString("bizCode"), "submitDoctorCard"))) {
                List<JSONObject> att = Lists.newArrayList();
                String desc_content = customBiz.getString("desc_content");

                JSONObject data = new JSONObject();
                data.put("cardBusinessScene", 205);

                JSONObject patientObj = new JSONObject();
                patientObj.put("patientId", bizResult.get("patientId"));
//                patientObj.put("patientName", patientBaseInfoDTO.getPatientName());
                data.put("patientInfo", patientObj);

                data.put("diseaseDesc", desc_content);
                data.put("tenantType", "JD8888");
                data.put("screenRecordId", listener.getScreenItemInfo().getScreenRecordId());


                JSONObject serviceCard = new JSONObject();
                serviceCard.put("code", "00010283");
                serviceCard.put("position", "suffix");
                serviceCard.put("data", data);
                att.add(serviceCard);
                listener.onAttachmentEvent(att);
                resultMap.put("isFinish", true);
                return resultMap;

            } else {
                JSONObject attachmentPreWords = new JSONObject();
                attachmentPreWords.put("code", "loading");
                attachmentPreWords.put("position", "process");
                Map<String, Object> wordsMap = new HashMap<>();
                wordsMap.put("text", "正在分析您的问题");
                wordsMap.put("processText", "思考");
                attachmentPreWords.put("data", wordsMap);
                listener.onAttachmentEvent(Collections.singletonList(attachmentPreWords));
                return resultMap;
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseChatPreProcessor_179Vega.run ex", ex);
            return resultMap;
        }
//        return null;

    }

    private JSONObject buildPatientSelectCard(ChatbotStreamEventSourceListener listener) {
        JSONObject resultAddChat = new JSONObject();
        listener.onLLmTextEvent("\n请问您要为哪位患者咨询，正确的患者信息能帮助医生为您提供更有效的建议：");
        resultAddChat.put("code", "symptomConsult_patientSelect");
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "healthyRecordSelect");
        bizData.put("node", "patientSelect");
        String userQuery = listener.getParam().getQuery().getContent();
        bizData.put("lastQuery", userQuery);

        resultAddChat.put("customBiz", bizData);
        resultAddChat.put("position", "list");
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }
}
