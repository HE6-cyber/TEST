package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 医生智能体曾经问过修改患者档案
 * @author zhangkai317
 * @date 2025年07月04日
 */
public class RobotSseDoctorHomeAgentPatientSelectBizVega extends SingletonScript {
    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;
    @Override
    public Object run(Binding binding) {
        logger.info("RobotSseDoctorHomeAgentHistoryDiseaseBizVega-->run begin");
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        // 获取listener上下文
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        // 获取customBiz
        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
        String content = customBiz.getString("preDisease");
        // 处理逻辑
        listener.onLLmTextEvent("您上次咨询过"+content+"，您可以直接咨询医生，或是直接输入您的问题。");
        Long patientId = customBiz.getLong("patientId");
        IntHosPatientInfoDTO patientInfo = patientHealthRecordRpc.getPatientDetailByPatientId(patientId, screenItemInfo.getPin());
        List<JSONObject> att = Lists.newArrayList();
        att.add(getPatient(content,patientInfo));
        // 处理服务卡
        JSONObject data =new JSONObject();
        data.put("cardBusinessScene",205);
        JSONObject patientObj = new JSONObject();
        patientObj.put("patientId",patientInfo.getPatientId());
        patientObj.put("patientName",patientInfo.getPatientName());
        data.put("patientInfo",patientObj);
        data.put("diseaseDesc",content);
        data.put("tenantType","JD8888");
        data.put("streamChatId",listener.getParam().getStreamChatId());
        data.put("screenRecordId",listener.getParam().getScreenRecordId());
        JSONObject serviceCard =new JSONObject();
//        serviceCard.put("customBiz", bizData);
        serviceCard.put("code", "00010283");
        serviceCard.put("position", "suffix");
        serviceCard.put("data", data);
        serviceCard.put("lastEnd", false);
        att.add(serviceCard);
        listener.onAttachmentEvent(att);
        // 处理完逻辑结束
        resultMap.put("isFinish", true);
        return resultMap;
    }



    private JSONObject getPatient(String content,IntHosPatientInfoDTO patientInfo){
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "doctorHomeAgentPatientSelect");
        bizData.put("node", "patientSelect");
        bizData.put("preDisease",content);
        bizData.put("patientId", patientInfo.getPatientId());
        bizData.put("patientName", patientInfo.getPatientName());
        JSONObject data =new JSONObject();
        data.put("text","已关联您的档案进行解答");
        JSONObject patientObj = new JSONObject();
        patientObj.put("patientId",patientInfo.getPatientId());
        patientObj.put("patientName",patientInfo.getPatientName());
        data.put("patientInfo",patientObj);
        data.put("customBiz",bizData);
        JSONObject patient =new JSONObject();
        patient.put("code", "healthyRecordCard");
        patient.put("position", "prefix");
        patient.put("data", data);
        patient.put("lastEnd", false);
        return patient;

    }

}
