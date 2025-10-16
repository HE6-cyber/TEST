package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户说话返回的医生服务卡片
 *
 * @author zhangkai317
 * @date 2025年07月04日
 */
public class RobotSseDoctorHomeAgentPatientAskBizVega extends SingletonScript {
    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;
    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotSseDoctorHomeAgentPatientAskBizVega-->run binding：{}", JsonUtil.toJSONString(binding));
//        Map<String, Object> resultMap = new HashMap<>();
//        resultMap.put("isFinish", false);
        // 获取listener上下文
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
//        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        Map chatKeyWords = listener.getVariable("chatKeyWords", Map.class);
        PatientBaseInfoDTO patientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO", PatientBaseInfoDTO.class);

        if (patientBaseInfoDTO == null) {
            List<PatientBaseInfoDTO> list = patientInfoQueryExportServiceRpc.queryPatientInfoList(listener.getParam().getUserPin());
            if (CollectionUtil.isEmpty(list)) {
                String  chief_complaint = (String) chatKeyWords.get("chief_complaint");

                Map<String, Object> resultMap = new HashMap<>();
                resultMap.put("eventType", "sseRequest");
                resultMap.put("immediately", "-1");
                resultMap.put("delay",1000);
                resultMap.put("content", chief_complaint);
                Map<String, Object> eventParam = new HashMap<>();
                Map<String, Object> customBiz = new HashMap<>();
                eventParam.put("customBiz", customBiz);
                customBiz.put("bizCode", "consult_patient_select_179");
                customBiz.put("llmText", "请问您要为哪位患者咨询，正确的患者信息能帮助医生为您提供更有效的建议");
                customBiz.put("desc_content", chief_complaint);
                resultMap.put("eventParam", eventParam);
//                listener.putVariable("sendDongDongStop", true);
                listener.onCallBackEvent(resultMap);
                Map<String, Object> result = new HashMap<>();
                resultMap.put("isFinish", true);
                return result;
            } else {
                patientBaseInfoDTO = list.get(0);
            }
        }

        // 获取customBiz
//        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
        if (!chatKeyWords.containsKey("chief_complaint")) {
            logger.info("RobotSseDoctorHomeAgentPatientAskBizVega chief_complaint is null");
            return null;
        }
        String content = chatKeyWords.get("chief_complaint").toString();

//        Long patientId = customBiz.getLong("patientId");

        List<JSONObject> att = Lists.newArrayList();

        // 处理服务卡
//        Map<String, Object> bizData = new HashMap<>();
//        bizData.put("bizCode", "doctorHomeAgentPatientSelect");
//        bizData.put("node", "patientSelect");
//        // 上一单的主诉
//        bizData.put("preDisease",content);
//        bizData.put("patientId", diagInfoDTO.getPatientId());
//        bizData.put("patientName", diagInfoDTO.getPatientName());
        JSONObject data = new JSONObject();
        data.put("cardBusinessScene", 205);
        if (patientBaseInfoDTO != null) {
            JSONObject patientObj = new JSONObject();
            patientObj.put("patientId", patientBaseInfoDTO.getPatientId());
            patientObj.put("patientName", patientBaseInfoDTO.getPatientName());
            data.put("patientInfo", patientObj);
        }
        data.put("diseaseDesc", content);
        data.put("tenantType", "JD8888");
        data.put("screenRecordId", listener.getScreenItemInfo().getScreenRecordId());


        JSONObject serviceCard = new JSONObject();
//        serviceCard.put("customBiz", bizData);
        serviceCard.put("code", "00010283");
        serviceCard.put("position", "suffix");
        serviceCard.put("data", data);
//        serviceCard.put("lastEnd", true);
        att.add(serviceCard);
        listener.onAttachmentEvent(att);
        return null;
    }


    private JSONObject getPatient(String content, IntHosPatientInfoDTO patientInfo) {
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "doctorHomeAgentPatientSelect");
        bizData.put("node", "patientSelect");
        bizData.put("preDisease", content);
        bizData.put("patientId", patientInfo.getPatientId());
        bizData.put("patientName", patientInfo.getPatientName());
        JSONObject data = new JSONObject();
        data.put("text", "已关联您的档案进行解答");
        JSONObject patientObj = new JSONObject();
        patientObj.put("patientId", patientInfo.getPatientId());
        patientObj.put("patientName", patientInfo.getPatientName());
        data.put("patientInfo", patientObj);

        JSONObject patient = new JSONObject();
        patient.put("customBiz", bizData);
        patient.put("code", "healthyRecordCard");
        patient.put("position", "prefix");
        patient.put("data", data);
        patient.put("lastEnd", false);
        return patient;

    }

}
