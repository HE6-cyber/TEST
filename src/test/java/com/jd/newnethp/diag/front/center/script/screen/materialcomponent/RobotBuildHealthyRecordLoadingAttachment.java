package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotBuildHealthyRecordLoadingAttachment
 * @Author gaoyanguo3
 * @Description  构建健康档案loading状态卡片
 * @Date 20:04 2025/4/9
 **/

public class RobotBuildHealthyRecordLoadingAttachment extends SingletonScript {


    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;



    @Override
    public Object run(Binding binding) {
        try {
            logger.info("RobotBuildHealthyRecordLoadingAttachment binding={}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable("patient_id")){
                logger.info("RobotBuildHealthyRecordLoadingAttachment patient_id为空");
                return null;
            }
            if (!binding.hasVariable("userPin")){
                logger.info("RobotBuildHealthyRecordLoadingAttachment userPin为空");
                return null;
            }
            StreamEventSourceListener listener = null;
            if (binding.hasVariable("listener")){
                listener = (StreamEventSourceListener) binding.getVariable("listener");
            }

            Long  patientId = (Long) binding.getVariable("patient_id");
            String userPin = (String) binding.getVariable("userPin");
            PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(userPin, patientId);
            if (Objects.isNull(patientBaseInfoDTO)){
                logger.info("RobotBuildHealthyRecordLoadingAttachment.run 查询患者为空 userPin={},pid={}",userPin,patientId);
                return null;
            }
            if (Objects.nonNull(listener)){
                listener.putVariable("query_patientBaseInfoDTO",patientBaseInfoDTO);
            }
            JSONObject attachmentPreWords = new JSONObject();
            attachmentPreWords.put("code", "loading");
            attachmentPreWords.put("position", "process");
            Map<String,Object> wordsMap = new HashMap<>();
            wordsMap.put("text","正在分析您的档案");
            wordsMap.put("processText","关联");
            attachmentPreWords.put("data",wordsMap);

            return attachmentPreWords;
        }catch (Throwable ex){
            logger.info("RobotBuildHealthyRecordLoadingAttachment.run ex",ex);
            return null;
        }

    }


}
