package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 医生主页智能体点击图文服务
 * @author zhangkai317
 * @date 2025年07月04日
 */
public class RobotSseDoctorHomeAgentGraphicServiceBizVega extends SingletonScript {

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;
    @Override
    public Object run(Binding binding) {
        logger.info("RobotSseDoctorHomeAgentGraphicServiceBizVega-->run param:{}",JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        // 获取listener上下文
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        // 获取customBiz
        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);

        if(Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentGraphicService")){
            if(Objects.isNull(customBiz.get("action"))){
                // 处理逻辑
                listener.onLLmEvaluateTextEvent("您好，我需要了解您的详情情况来帮助医生诊断，请详细输入您的症状、疾病和问题。",false);
                Map<String,Object> customBizMap = new HashMap<>();
                Map<String, Object> bizCode = new HashMap<>();
                bizCode.put("bizCode","doctorHomeAgentGraphicService");
                bizCode.put("action","pushPatientAndService");
                bizCode.put("skuId",customBiz.get("skuId"));
                customBizMap.put("customBiz", bizCode);
                listener.onCustomBizDataEvent(customBizMap);
                resultMap.put("isFinish", true);
                return resultMap;
            }else{
                // 上传图片的处理
                String type = listener.getParam().getQuery().getType();
                if(Objects.equals("image",type) && Objects.equals(listener.getCustomJsonDataVariable("bizCode",String.class),"pictureQuestion")){
                    listener.onLLmEvaluateTextEvent("您上传的内容已收到，请详细输入您的症状、疾病和问题。",false);
                    Map<String,Object> customBizMap = new HashMap<>();
                    Map<String, Object> bizCode = new HashMap<>();
                    List<JSONObject> picInfoList = customBiz.getObject("picInfoList", new TypeReference<List<JSONObject>>() {
                    });
                    if(Objects.isNull(picInfoList)){
                        picInfoList = Lists.newArrayList();
                    }
                    bizCode.put("bizCode","doctorHomeAgentGraphicService");
                    bizCode.put("action","pushPatientAndService");
                    bizCode.put("skuId",customBiz.get("skuId"));
                    // 将图片再带回去
                    JSONObject customJsonData = JsonUtil.parseObject(listener.getParam().getQuery().getCustomJsonData());
                    if(MapUtils.isNotEmpty(customJsonData) && customJsonData.containsKey("picInfo")){
                        JSONObject picInfo = customJsonData.getJSONObject("picInfo");
                        if(picInfoList.size() <= 9){
                            picInfoList.add(picInfo);
                        }
                        bizCode.put("picInfoList",picInfoList);
                    }
                    customBizMap.put("customBiz", bizCode);
                    listener.onCustomBizDataEvent(customBizMap);
                    resultMap.put("isFinish", true);
                    return resultMap;
                }else{
                    // 非图片首次进入查询下患者
                    List<PatientBaseInfoDTO> list = patientInfoQueryExportServiceRpc.queryPatientInfoList(listener.getParam().getUserPin());
                    if(CollectionUtil.isEmpty(list)){
                        // 无患者补充患者
                        String userQuery = listener.getParam().getQuery().getContent();
                        JSONObject resultAddChat = new JSONObject();
                        listener.onLLmEvaluateTextEvent("请问您要为哪位患者咨询，正确的患者信息能帮助医生为您提供更有效的建议",false);
                        resultAddChat.put("code", "symptomConsult_patientSelect");
                        Map<String, Object> bizData = new HashMap<>();
                        bizData.put("bizCode", "doctorHomeAgentGraphicService");
                        bizData.put("action","pushPatientAndService");
                        bizData.put("type","addPatient");
                        bizData.put("node", "healthyRecordCard");
                        bizData.put("skuId",customBiz.get("skuId"));
                        bizData.put("lastQuery", userQuery);
                        resultAddChat.put("customBiz", bizData);
                        resultAddChat.put("position", "list");
                        resultAddChat.put("lastEnd", true);
                        listener.onAttachmentEvent(Collections.singletonList(resultAddChat));
                        resultMap.put("isFinish", true);
                    }else{
                        listener.putVariable("graphicServicePatientList",list);
                        // 有患者已经补充患者的情况
                        if(Objects.equals(customBiz.get("type"),"addPatient")){
                            listener.getParam().getQuery().setContent(customBiz.getString("lastQuery"));
                            CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
                            chatMessage.getBody().setContent(customBiz.getString("lastQuery"));
                            resultMap.put("isFinish", false);
                        }
                    }
                }
            }
        }
        return resultMap;
    }
}
