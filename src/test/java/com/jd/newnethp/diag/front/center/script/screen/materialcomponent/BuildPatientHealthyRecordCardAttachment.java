package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatPatientInfoForSelectComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName BuildPatientHealthyRecordCardAttachment
 * @Author gaoyanguo3
 * @Description
 * @Date 11:06 2025/7/30
 **/
public class BuildPatientHealthyRecordCardAttachment extends SingletonScript {



    @Autowired
    private VegaService vegaService;


    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private ScreenItemInfoCacheService screenItemInfoCacheService;

    @Autowired
    private AiChatPatientInfoForSelectComponent aiChatPatientInfoForSelectComponent;

    @Override
    public Object run(Binding binding) {
        logger.info("BuildPatientHealthyRecordCardAttachment.run binding={}", JsonUtil.toJSONString(binding));
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        Map<String,Object> resultMap = new HashMap<>();
        List<String> actionCodeList =new ArrayList<>();
        Boolean emitOutPut = true;
        try {
            Map<String,Object> patientInfoMap = new HashMap<>();
            if (binding.hasVariable("selectPatientInfoMap")){
                patientInfoMap = (Map<String, Object>) binding.getVariable("selectPatientInfoMap");
            }
            if (binding.hasVariable("actionCodeList")){
                actionCodeList = (List<String>) binding.getVariable("actionCodeList");
            }
            if (binding.hasVariable("emitOutPut")){
                emitOutPut = (Boolean) binding.getVariable("emitOutPut");
            }
            if (CollectionUtil.isEmpty(actionCodeList)){
                return resultMap;
            }
            String pin = listener.getScreenItemInfo().getPin();
            Long  selectPatientId =null;
            if (binding.hasVariable("selectPatientId")){
                selectPatientId = (Long) binding.getVariable("selectPatientId");
            }
            if (MapUtil.isEmpty(patientInfoMap) ){
                patientInfoMap = aiChatPatientInfoForSelectComponent.buildSelectPatientInfo(pin,selectPatientId);
            }

            List<JSONObject>  jsonObjectList =new ArrayList<>();
            for (String code : actionCodeList) {
                if (Objects.equals("biz_healthyRecordLoadingCard",code)){
                    JSONObject healthyRecordLoadingCard = buildHealthyRecordLoadingCard(patientInfoMap, listener);
                    if (Objects.nonNull(healthyRecordLoadingCard)){
                        listener.onAttachmentEvent(Collections.singletonList(healthyRecordLoadingCard));
                        jsonObjectList.add(healthyRecordLoadingCard);
                    }
                }
                if (Objects.equals("biz_chatHistoryLoadingCard",code)){
                    JSONObject jsonObject = buildHistoryLoadingCard("正在回顾对话记录");
                    listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {}
                    jsonObjectList.add(jsonObject);
                }
                if (Objects.equals("biz_healthyRecordCard",code)){
                    JSONObject healthyRecordCard = buildHealthyRecordCard(patientInfoMap, listener);
                    if (Objects.nonNull(healthyRecordCard)){
                        if (emitOutPut){
                            listener.onTokenBeforeAttachmentEvent(Collections.singletonList(healthyRecordCard));
                        }else {
                            listener.onWaitResponseAttachmentEvent("healthyRecordCard",Collections.singletonList(healthyRecordCard));
                        }
                        jsonObjectList.add(healthyRecordCard);
                    }
                }
            }
            resultMap.put("attachmentList",jsonObjectList);

        }catch (Throwable ex){
            logger.error("BuildPatientHealthyRecordCardAttachment.run error",ex);
        }
        return resultMap;
    }

    @NotNull
    private static JSONObject buildHistoryLoadingCard(String text) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", "loading");
        jsonObject.put("position", "process");
        Map<String, Object> wordsMap = new HashMap<>();
        wordsMap.put("text",text);
        wordsMap.put("processText", "关联");
        jsonObject.put("data", wordsMap);
        return jsonObject;
    }


    /**
     * 构建健康档案选择卡
     *
     * @param patientInfoMap
     * @param listener
     * @return
     */
    private JSONObject buildHealthyRecordLoadingCard(Map<String, Object> patientInfoMap, StreamEventSourceListener listener) {
        if (MapUtil.isEmpty(patientInfoMap)){
            return null;
        }
        Long patientId = (Long) patientInfoMap.get("pid");
        if (Objects.isNull(patientId)){
            return null;
        }
        JSONObject loadingAttachment = buildHistoryLoadingCard("正在分析您的档案");
        return loadingAttachment;

    }



    /**
     * 构建健康档案选择卡
     *
     * @param patientInfoMap
     * @param listener
     * @return
     */
    private JSONObject buildHealthyRecordCard(Map<String, Object> patientInfoMap, StreamEventSourceListener listener) {
        String userPin = listener.getScreenItemInfo().getPin();
        Long screenRecordId = listener.getScreenItemInfo().getScreenRecordId();
        if (MapUtil.isEmpty(patientInfoMap)){
            return null;
        }
        Long patientId = (Long) patientInfoMap.get("pid");
        if (Objects.isNull(patientId)){
            return null;
        }
        if (!patientId.equals(listener.getScreenItemInfo().getPid())) {
            logger.info("RobotChatbotGeneralStreamTextGenerationFlowNode_172Vega.buildHealthyRecordCard 更新pid patientId={}", patientId);
            ScreenRecordParam param = new ScreenRecordParam();
            param.setScreenRecordId(screenRecordId);
            param.setUserPin(userPin);
            param.setPid(patientId);
            param.setScreenItemId(listener.getScreenItemInfo().getScreenItemId());
            screenToolExportRpc.saveScreenRecord(param);
            Long oldPid = listener.getScreenItemInfo().getPid();
            listener.getScreenItemInfo().setPid(patientId);
            screenItemInfoCacheService.updateScreenItemInfoCache(listener.getScreenItemInfo(), "RobotChatbotGeneralStreamTextGenerationFlowNode_172Vega update patientId, oldValue:" + oldPid);
        }
        //将patientId写入消息中，后续消息总结使用
        JSONObject patientIdObj = new JSONObject();
        patientIdObj.put("relatedPatientId", patientId);
        listener.onCustomBizDataEvent(patientIdObj);
        String bizCode = listener.getVariable("bizCode", String.class);
        String lastQuery = null;
        if (Objects.equals(bizCode, "healthyRecordPatientSelect")) {
            lastQuery = listener.getVariable("lastQuery", String.class);
        }
        if (StringUtil.isBlank(lastQuery)) {
            String screenRecordLastUserMsgKey = RobotRedisKeyUtil.getScreenRecordLastUserMsgKey(screenRecordId, userPin);
            lastQuery = jimRedisService.get(screenRecordLastUserMsgKey);
        }
        Map<String, Object> fassMap = new HashMap<>();
        fassMap.put("patientId", patientId);
        fassMap.put("lastQuery", lastQuery);
        fassMap.put("patientName", patientInfoMap.get("patientNameMask"));
        fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
        Object object = vegaService.executeScript("RobotBuildHealthyRecordCardAttachment", fassMap);

        if (Objects.isNull(object)) {
            return null;
        }
        return (JSONObject) object;
    }


}
