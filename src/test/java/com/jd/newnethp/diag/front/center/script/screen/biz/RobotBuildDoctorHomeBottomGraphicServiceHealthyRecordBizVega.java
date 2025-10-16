package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 医生服务卡
 * @author zhangkai317
 * @date 2025年07月08日
 */
public class RobotBuildDoctorHomeBottomGraphicServiceHealthyRecordBizVega extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildDoctorHomeBottomGraphicServiceHealthyRecordCardAttachment.run ==>binding={}", JsonUtil.toJSONString(binding));
        Long patientId;
        String patientName;
        String lastQuery;
        StreamEventSourceListener listener = null;
        if (binding.hasVariable("listener")){
            listener = (StreamEventSourceListener) binding.getVariable("listener");
        }
        boolean needHandlerNext = true;
        if (!binding.hasVariable("patientId")){
            logger.error("RobotBuildDoctorHomeBottomGraphicServiceHealthyRecordCardAttachment.run patientId为空");
            return null;
        }
        if (!binding.hasVariable("patientName")){
            logger.error("RobotBuildDoctorHomeBottomGraphicServiceHealthyRecordCardAttachment.run patientName为空");
            return null;
        }
        if (binding.hasVariable("needHandlerNext")){
            needHandlerNext = (boolean) binding.getVariable("needHandlerNext");
        }
        if (!needHandlerNext){
            logger.error("RobotBuildDoctorHomeBottomGraphicServiceHealthyRecordCardAttachment.run  needHandlerNext={}",needHandlerNext);
            return null;
        }
        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
        patientId = (Long) binding.getVariable("patientId");
        patientName = (String) binding.getVariable("patientName");
        lastQuery = (String) binding.getVariable("lastQuery");

        List<JSONObject> att = Lists.newArrayList();
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "doctorHomeAgentBottomGraphicServicePatientSelect");
        bizData.put("action","pushPatientAndService");
        bizData.put("node", "patientSelect");

        bizData.put("lastQuery", lastQuery);
        if(Objects.equals(customBiz.get("type"),"addPatient")){
            bizData.put("lastQuery", customBiz.getString("lastQuery"));
        }
        bizData.put("patientId", patientId);
        bizData.put("patientName", patientName);
        bizData.put("skuId",customBiz.get("skuId"));
        List<JSONObject> picInfoList = customBiz.getObject("picInfoList", new TypeReference<List<JSONObject>>() {
        });
        if(CollectionUtil.isNotEmpty(picInfoList)){
            bizData.put("picInfoList",picInfoList);
        }
        JSONObject data = new JSONObject();
        data.put("text","已关联您的档案进行解答");
        JSONObject patientObj = new JSONObject();
        patientObj.put("patientId",patientId);
        patientObj.put("patientName",patientName);
        data.put("patientInfo",patientObj);
        data.put("customBiz",bizData);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", "healthyRecordCard");
        jsonObject.put("position", "prefix");
        jsonObject.put("data", data);
        jsonObject.put("lastEnd", false);
        att.add(jsonObject);
        return att;
    }




}
