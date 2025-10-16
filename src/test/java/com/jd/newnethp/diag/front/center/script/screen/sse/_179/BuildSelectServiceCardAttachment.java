package com.jd.newnethp.diag.front.center.script.screen.sse._179;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName BuildInformationCollectionCardAttachment
 * @Author gaoyanguo3
 * @Description 构建详细问诊的信息采集卡，该卡属于单项卡：
 * 目前支持：  single(单选): 00010266
 *           multiple(多选): 00010267
 *           imgUpload(图片上传卡）: 00010268
 * @Date 10:41 2025/4/21
 **/
public class BuildSelectServiceCardAttachment extends SingletonScript {
    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("BuildSelectServiceCardAttachment.run binding={}",JsonUtil.toJSONString(binding));
            String llm_result;
            if (!binding.hasVariable("llm_result")){
                return null;
            }
            llm_result = (String) binding.getVariable("llm_result");
            List<JSONObject> array =new ArrayList<>();
            try {
                array = JSON.parseArray(llm_result, JSONObject.class);
            } catch (Throwable throwable) {
                logger.error("BuildSelectServiceCardAttachment -> run.llm_result | ex", throwable);
            }

            if (CollectionUtil.isEmpty(array)){
                logger.error("BuildSelectServiceCardAttachment -> run 没有解析到对应的信息");
                return null;
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable("listener");



            String code = null;
            String nativeId = null ;
            String doctorId = null;
            String sci = null;

            Map ext = screenItemInfo.getExtInfo();
            if (ext.containsKey("doctorId")) {
                doctorId = ext.get("doctorId").toString();
            }
            JSONObject  infoJsonObject = array.get(0);
            JSONArray jsonArray =infoJsonObject.getJSONArray("servicetype");
            String servicetype = (String) jsonArray.get(0);
            if("2".equals(servicetype) || "1".equals(servicetype)){
                code = "00010281";
                nativeId = "00010281";
                sci = "DigitalDoctorPhoneVideoService";
            }else if("3".equals(servicetype)){
                code = "00010282";
                nativeId = "00010282";
                sci = "DigitalDoctorPlusSignService";
            }else{
                return null;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("doctorId", doctorId);
            params.put("tenantId", "JD8888");
            params.put("sci", sci);
            Map<String, Object> data = new HashMap<>();
            data.put("params",params);
            data.put("screenRecordId",screenItemInfo.getScreenRecordId());
            JSONObject attachmentResult = new JSONObject();
            attachmentResult.put("code", code);
            attachmentResult.put("data", data);
            attachmentResult.put("nativeId",nativeId);
//            attachmentResult.put("data", jsonObject);
            attachmentResult.put("position", "suffix");
//            attachmentResult.put("lastEnd", true);

            return attachmentResult;
        }catch (Throwable ex){
            logger.error("BuildSelectServiceCardAttachment.run ex",ex);
        }
        return null;
    }


    private JSONObject buildQaAddInfoCard(String llm_result, ChatbotStreamEventSourceListener listener) {

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("llm_result", llm_result);
        faasParam.put("listener", listener);
        ChatBotDetailQaInfo chatBotDetailQaInfo =
                listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        //特殊逻辑：如果导诊意图中没有服务，则强制转成无意图的卡片
        chatBotDetailQaInfo.setIntent(null);
        chatBotDetailQaInfo.setSubcommand(null);
        logger.info("BuildSelectServiceCardAttachment.buildQaAddInfoCard -> run chatBotDetailQaInfo={}", chatBotDetailQaInfo);

        Map<String, Object> bizData = JsonUtil.parseObject(JsonUtil.toJSONString(chatBotDetailQaInfo), new TypeReference<Map<String, Object>>() {});
        //不确认是否有用先写空
        bizData.put("bizCode", "");
        bizData.put("detailedQaIdStr", String.valueOf(chatBotDetailQaInfo.getDetailedQaId()));
        bizData.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
        Map<String, Object> customBizMap = new HashMap<>();
        customBizMap.put("customBiz", bizData);
        listener.onCustomBizDataEvent(customBizMap);

        Object map = vegaService.executeScript("BuildDiagnosisInformationCollectionCardAttachment", faasParam);
        if (Objects.isNull(map)) {
            return null;
        }
        JSONObject jsonObject = (JSONObject) map;
        Map<String, Object> bizDataNew = new HashMap<>();
        bizDataNew.putAll(bizData);
        Boolean isPictureUpload = listener.getVariable("isPictureUpload", boolean.class);
        if (isPictureUpload){
            bizDataNew.put("bizCode", "commonImageUpload");
            bizDataNew.put("pictureAiType","commonType");
        }
        jsonObject.put("customBiz",bizDataNew);

        return  jsonObject;
    }
}
