package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 健康档案卡
 */
public class RobotBuildHealthyRecordCardAttachment extends SingletonScript {



    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildHealthyRecordCardAttachment.run ==>binding={}", JsonUtil.toJSONString(binding));
        Long patientId;
        String patientName;
        String lastQuery;
        Map<String, Object> customBiz = new HashMap<>();
        ChatbotStreamEventSourceListener listener;
        boolean needHandlerNext = true;
        if (!binding.hasVariable("patientId")){
            logger.error("RobotBuildHealthyRecordCardAttachment.run patientId为空");
            return null;
        }
        if (!binding.hasVariable("patientName")){
            logger.error("RobotBuildHealthyRecordCardAttachment.run patientName为空");
            return null;
        }
        if (binding.hasVariable("needHandlerNext")){
            needHandlerNext = (boolean) binding.getVariable("needHandlerNext");
        }
        if (!needHandlerNext){
            logger.error("RobotBuildHealthyRecordCardAttachment.run  needHandlerNext={}",needHandlerNext);
            return null;
        }
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)){
            listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            customBiz = listener.getVariable("customBiz", JSONObject.class);
        }

        patientId = (Long) binding.getVariable("patientId");
        patientName = (String) binding.getVariable("patientName");
        lastQuery = (String) binding.getVariable("lastQuery");


        Map<String, Object> bizData = new HashMap<>();
        if (Objects.nonNull(customBiz) && customBiz.containsKey("bizCode")){
            String bizCode = customBiz.get("bizCode").toString();
            if (ChatbotBizCodeEnum.PERSONAL_NUTRITION_PLAN.getCode().equals(bizCode)){
                bizData = customBiz;
                if (bizData.containsKey("patientName") && bizData.containsKey("patientId")){
                    patientName = bizData.get("patientName").toString();
                    patientId = Long.valueOf(bizData.get("patientId").toString());
                }
            }
            bizData.put("lastQuery", lastQuery);
        } else {
            bizData.put("bizCode", "healthyRecordPatientSelect");
            bizData.put("node", "patientSelect");
            bizData.put("lastQuery", lastQuery);
            bizData.put("patientId", patientId);
            bizData.put("patientName", patientName);
        }

        JSONObject data =new JSONObject();
        data.put("text","已关联您的档案进行解答");
        JSONObject patientObj = new JSONObject();
        patientObj.put("patientId",patientId);
        patientObj.put("patientName",patientName);
        data.put("patientInfo",patientObj);

        JSONObject jsonObject =new JSONObject();
        jsonObject.put("customBiz", bizData);
        jsonObject.put("code", "healthyRecordCard");
        jsonObject.put("position", "prefix");
        jsonObject.put("data", data);
        jsonObject.put("lastEnd", false);

        return jsonObject;
    }




}
