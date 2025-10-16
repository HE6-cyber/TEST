package com.jd.newnethp.diag.front.center.script.screen.sse._177;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;

import java.beans.Customizer;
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
public class BuildMedicalPlanningCardAttachment extends SingletonScript {

    private static final String  DEFAULT_TEXT ="若无合适选项，也可以打字直接告诉我(%s)";

    private static final List<String>   answer_multiple_ex_text =Arrays.asList("都没有","不清楚");


    /**
     * 选项类型和nativeId的映射关系表
     */
    private static final Map<String,String>   CARD_TYPE_MAP =new HashMap<>();
    static {
        CARD_TYPE_MAP.put("answer_single","00010266");
        CARD_TYPE_MAP.put("answer_multiple","00010267");
        CARD_TYPE_MAP.put("answer_picture","00010268");
    }

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("BuildMedicalPlanningCardAttachment.run binding={}",JsonUtil.toJSONString(binding));
            String llm_result;
            if (!binding.hasVariable("llm_result")){
                return null;
            }
            llm_result = (String) binding.getVariable("llm_result");

            StreamEventSourceListener listener = (StreamEventSourceListener)binding.getVariable("listener");
            Map<String,Object> chatKeyWords = listener.getVariable("chatKeyWords",Map.class);
            JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
            if(customBiz == null ){
                customBiz = new JSONObject();
            }


            String patientId = null;
            PatientBaseInfoDTO patientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO",PatientBaseInfoDTO.class);
            if(patientBaseInfoDTO!=null){
                patientId = patientBaseInfoDTO.getPatientId().toString();
            }

            if(patientId==null){
                if( customBiz.containsKey("patientId")){
                    patientId = customBiz.getString("patientId");
                }
            }

            if(patientId==null){
                Map<String, Object> singleIntentChatKeyWords = listener.getVariable("singleIntentChatKeyWords", Map.class);
                if(singleIntentChatKeyWords.containsKey("patientId")){
                    patientId = singleIntentChatKeyWords.get("patientId").toString();
                }
            }

            String customJsonDataString = listener.getParam().getQuery().getCustomJsonData();
            JSONObject customJsonData = JsonUtil.parseObject(customJsonDataString);
            logger.info("BuildMedicalPlanningCardAttachment customJsonData={}",customJsonDataString);
            if(patientId==null && customJsonData.containsKey("patientId")){
                JSONObject bizResult = customJsonData.getJSONObject("bizResult");
                logger.info("BuildMedicalPlanningCardAttachment bizResult={}",JsonUtil.toJSONStringWithDateFormat(bizResult));
                if(bizResult!=null && bizResult.containsKey("patientId")){
                    patientId = bizResult.getString("patientId");
                }
            }
            ChatBotDetailQaInfo chatBotDetailQaInfo =
                    listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
            if(chatBotDetailQaInfo!=null){
                customBiz.put("remainingRound", chatBotDetailQaInfo.getRemainingRound());
//                chatBotDetailQaInfo
            }

            customBiz.put("detailedAaStatus", chatKeyWords.get("detailedAaStatus"));
            customBiz.put("intent", chatKeyWords.get("intent"));
            customBiz.put("subcommand", chatKeyWords.get("subcommand"));
            customBiz.put("patientId",patientId );
//            customBiz.put("currentRounds", chatBotDetailQaInfo.getCurrentRounds());
            Map<String, Object> customBizMap = new HashMap<>();
            customBizMap.put("customBiz", customBiz);
            listener.onCustomBizDataEvent(customBizMap);


            List<JSONObject> array =new ArrayList<>();
            try {
                array = JSON.parseArray(llm_result, JSONObject.class);
            } catch (Throwable throwable) {
                logger.error("BuildMedicalPlanningCardAttachment -> run.llm_result | ex", throwable);
            }

            if (CollectionUtil.isEmpty(array)){
                logger.error("BuildMedicalPlanningCardAttachment -> run 没有解析到对应的信息");
                return null;
            }
            String bizCode = (String) binding.getVariable("bizCode");
            JSONObject  infoJsonObject = array.get(0);
//            customBiz.put("detailedQaId", chatBotDetailQaInfo.getDetailedQaId());


            boolean isAnswerType = false;
            boolean isAnswerContent =false;
            String answerType = null;
            List<String> answerContent = null;
            String cardCode = null;
            if(infoJsonObject.containsKey("questionOption")){
                JSONObject questionOption = infoJsonObject.getJSONObject("questionOption");

                isAnswerType = questionOption.containsKey("answer_type");
                isAnswerContent = questionOption.containsKey("answer_content");
                if (!isAnswerType || !isAnswerContent){
                    logger.error("BuildMedicalPlanningCardAttachment -> 信息不完整");
                    return null;
                }
                answerType = questionOption.getString("answer_type");

                cardCode = CARD_TYPE_MAP.get(answerType);
                if (StringUtil.isBlank(cardCode)){
                    logger.error("BuildMedicalPlanningCardAttachment -> answerType暂不支持 answerType={}",answerType);
                    return null;
                }
                answerContent = questionOption.getObject("answer_content",List.class);
            }else{
                isAnswerType = infoJsonObject.containsKey("answer_type");
                isAnswerContent = infoJsonObject.containsKey("answer_content");
                if (!isAnswerType || !isAnswerContent){
                    logger.error("BuildMedicalPlanningCardAttachment -> 信息不完整");
                    return null;
                }
                answerType = infoJsonObject.getString("answer_type");

                cardCode = CARD_TYPE_MAP.get(answerType);
                if (StringUtil.isBlank(cardCode)){
                    logger.error("BuildMedicalPlanningCardAttachment -> answerType暂不支持 answerType={}",answerType);
                    return null;
                }
                answerContent = infoJsonObject.getObject("answer_content",List.class);
            }

            JSONObject jsonObject = buildTemplateData(answerContent,answerType,bizCode);


            Map<String, Object> bizData = new HashMap<>();
            bizData.put("remainingRound", infoJsonObject.getString("remaining_round"));
            bizData.put("patientId", patientId);
            bizData.put("detailedAaStatus", chatKeyWords.get("detailedAaStatus"));
            bizData.put("intent", chatKeyWords.get("intent"));
            bizData.put("subcommand", chatKeyWords.get("subcommand"));
            JSONObject attachmentResult = new JSONObject();
            attachmentResult.put("code", cardCode);
            attachmentResult.put("customBiz", bizData);
            attachmentResult.put("nativeId",cardCode);
            attachmentResult.put("data", jsonObject);
            attachmentResult.put("position", "list");
            attachmentResult.put("lastEnd", true);
            return attachmentResult;
        }catch (Throwable ex){
            logger.error("BuildMedicalPlanningCardAttachment.run ex",ex);
        }
        return null;
    }

    private JSONObject buildTemplateData(List<String> answerContent,String answerType,String bizCode){
        List<JSONObject>  itemListJsonArray = new ArrayList<>();
        JSONObject jsonObjectRes =new JSONObject();
        jsonObjectRes.put("desc","");
        if (Objects.equals(answerType,"answer_picture")){
            JSONObject  noUploadJson =new JSONObject();
            noUploadJson.put("text","没有图片");
            noUploadJson.put("key","noUpload");
            itemListJsonArray.add(noUploadJson);
            JSONObject  uploadJson =new JSONObject();
            uploadJson.put("text","上传图片");
            uploadJson.put("key","upload");
            uploadJson.put("primary",true);
            itemListJsonArray.add(uploadJson);
            Map<String, Object> bizData = new HashMap<>();
            bizData.put("bizCode", "commonImageUpload");
            bizData.put("pictureAiType","commonType");
            jsonObjectRes.put("customBiz", bizData);
            jsonObjectRes.put("buttonText","确认");
        }else if (Objects.equals(answerType,"answer_multiple")){
            jsonObjectRes.put("desc",String.format(DEFAULT_TEXT,"可多选"));
            jsonObjectRes.put("isMultiSelect",true);
            for (String answer : answerContent) {
                JSONObject  jsonObject =new JSONObject();
                jsonObject.put("text",answer);
                if (answer_multiple_ex_text.contains(answer)){
                    jsonObject.put("ex",true);
                }
                itemListJsonArray.add(jsonObject);
            }
            jsonObjectRes.put("buttonText","确认");
        }else {
            if("giftSelect".equals(bizCode)){
                jsonObjectRes.put("subTitle","请您选择或自行输入");
                jsonObjectRes.put("showConfirm",false);
            }else{
                jsonObjectRes.put("desc",String.format(DEFAULT_TEXT,"单选"));
                jsonObjectRes.put("buttonText","确认");
            }
            jsonObjectRes.put("isMultiSelect",false);
            for (String answer : answerContent) {
                JSONObject  jsonObject = new JSONObject();
                jsonObject.put("text",answer);
                itemListJsonArray.add(jsonObject);
            }
        }
        jsonObjectRes.put("itemList",itemListJsonArray);
        return jsonObjectRes;
    }
}
