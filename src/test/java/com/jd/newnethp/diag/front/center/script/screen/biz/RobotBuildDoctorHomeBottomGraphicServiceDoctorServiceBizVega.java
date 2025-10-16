package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 健康档案卡
 */
public class RobotBuildDoctorHomeBottomGraphicServiceDoctorServiceBizVega extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildDoctorHomeBottomGraphicServiceDoctorServiceBizVega.run ==>binding={}", JsonUtil.toJSONString(binding));
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable("listener");
        PatientBaseInfoDTO patientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO",PatientBaseInfoDTO.class);
        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
        Map<String, Object> chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
        JSONObject cardData =new JSONObject();
        cardData.put("cardBusinessScene",205);
        JSONObject patientInfo = new JSONObject();
        if(Objects.equals("doctorHomeAgentBottomGraphicServicePatientSelect",customBiz.getString("bizCode"))){
            patientInfo.put("patientId",customBiz.get("patientId"));
            patientInfo.put("patientName",customBiz.get("patientName"));
        }else{
            if(Objects.isNull(patientBaseInfoDTO)){
                return null;
            }
            patientInfo.put("patientId",patientBaseInfoDTO.getPatientId());
            patientInfo.put("patientName",patientBaseInfoDTO.getPatientNameMask());
        }
        List<JSONObject> picInfoList = customBiz.getObject("picInfoList", new TypeReference<List<JSONObject>>() {
        });
        if(CollectionUtil.isNotEmpty(picInfoList)){
            cardData.put("picInfoList",picInfoList);
        }
        cardData.put("screenRecordId",listener.getParam().getScreenRecordId());
        cardData.put("streamChatId",listener.getParam().getStreamChatId());
        cardData.put("patientInfo",patientInfo);
        cardData.put("diseaseDesc",chatKeyWords.get("chief_complaint"));
        cardData.put("tenantType","JD8888");
        cardData.put("skuId",customBiz.get("skuId"));
        JSONObject serviceCard =new JSONObject();
        serviceCard.put("code", "00010283");
        serviceCard.put("position", "suffix");
        serviceCard.put("data", cardData);
        serviceCard.put("lastEnd", false);
        return serviceCard;
    }
}
