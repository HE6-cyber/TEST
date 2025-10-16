package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RobotSseDoctorHomeAgentHistoryDiseaseBizVega extends SingletonScript {

    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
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
        logger.info("RobotSseDoctorHomeAgentHistoryDiseaseBizVega-->run param:{}",JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        // 获取listener上下文
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String content = listener.getParam().getQuery().getContent();
        // 获取customBiz
        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
        // 处理逻辑
        listener.onLLmTextEvent("您上次咨询过"+content+"，您可以直接咨询医生，或是直接输入您的问题。");
        String diagId = customBiz.getString("diagId");
        // 查询问诊单
        DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(screenItemInfo.getPin(), Long.valueOf(diagId));

        List<JSONObject> att = Lists.newArrayList();
        att.add(getPatient(content,diagInfoDTO));
        // 处理服务卡
//        Map<String, Object> bizData = new HashMap<>();
//        bizData.put("bizCode", "doctorHomeAgentPatientSelect");
//        bizData.put("node", "patientSelect");
//        // 上一单的主诉
//        bizData.put("preDisease",content);
//        bizData.put("patientId", diagInfoDTO.getPatientId());
//        bizData.put("patientName", diagInfoDTO.getPatientName());
        JSONObject data =new JSONObject();
        data.put("cardBusinessScene",205);
        JSONObject patientObj = new JSONObject();
        patientObj.put("patientId",diagInfoDTO.getPatientId());
        patientObj.put("patientName",diagInfoDTO.getPatientName());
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

    private JSONObject getPatient(String content,DiagInfoDTO diagInfoDTO){
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "doctorHomeAgentPatientSelect");
        bizData.put("node", "patientSelect");
        // 上一单的主诉
        bizData.put("preDisease",content);
        bizData.put("patientId", diagInfoDTO.getPatientId());
        bizData.put("patientName", diagInfoDTO.getPatientName());
        JSONObject data =new JSONObject();
        data.put("text","已关联您的档案进行解答");
        JSONObject patientObj = new JSONObject();
        patientObj.put("patientId",diagInfoDTO.getPatientId());
        patientObj.put("patientName",diagInfoDTO.getPatientName());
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
