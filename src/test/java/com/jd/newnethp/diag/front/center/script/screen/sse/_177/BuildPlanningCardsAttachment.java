package com.jd.newnethp.diag.front.center.script.screen.sse._177;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.careplan.CarePlanExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName BuildPlanningCardsAttachment
 * @Author chaijin12
 * @Description 就诊计划卡推送：
 **/
public class BuildPlanningCardsAttachment extends SingletonScript {

    @Autowired
    private CarePlanExportRpc carePlanExportRpc;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("BuildPlanningCardsAttachment.run binding={}", JsonUtil.toJSONString(binding));
            BusinessAttachment businessAttachment = (BusinessAttachment) binding.getVariable("businessAttachment");
            Map<String, Object> chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
            StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable("listener");
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            Map<String, Object> customBiz = (Map<String, Object>) listener.getAllVariable().get("customBiz");
            String llm_result = businessAttachment.getContent();
            List<ChatModelStreamingResponse.Attachment> cardAttachmentList = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("cardAttachmentList");


            List<JSONObject> array = new ArrayList<>();
            try {
                array = JSON.parseArray(llm_result, JSONObject.class);
            } catch (Throwable throwable) {
                logger.error("BuildPlanningCardsAttachment -> run.llm_result | ex", throwable);
            }
            if (CollectionUtil.isEmpty(array)) {
                logger.error("BuildPlanningCardsAttachment -> run 没有解析到对应的信息");
                return null;
            }
            String patientId = null;
            if(customBiz!=null && customBiz.containsKey("patientId")){
                patientId = customBiz.get("patientId").toString();
            }

//            JSONObject  infoJsonObject = array.get(0);
//            logger.info("BuildPlanningCardsAttachment infoJsonObject:{}",infoJsonObject.toJSONString());
//            JSONObject questionOption = infoJsonObject.getJSONObject("questionOption");

            String skuName = "";
            //用药建议
            String recommend_reasons = "";
            //疾病名称
            String disease_name = null;
            //主诉
            String disease_desc = null;
            String department = "";
            //线上/线下就医
            String treatmentType = "0";
            Long screenRecordId = screenItemInfo.getScreenRecordId();
            JSONObject queryCondition = new JSONObject();
            logger.info("BuildPlanningCardsAttachment.cardAttachmentList={}", JsonUtil.toJSONString(cardAttachmentList));

            for (ChatModelStreamingResponse.Attachment attachment : cardAttachmentList) {
                //获取 treatment_type\":[\"0\"],\"disease_name\":[\"普通感冒\"],\"service_preference\":[\"1\"]
                if ("medical_planning".equals(attachment.getType())) {
                    String arrayString = attachment.getContent();
                    JSONArray attachmentObject = JSON.parseArray(arrayString);
                    JSONObject infoJsonObject = attachmentObject.getJSONObject(0);
                    if (infoJsonObject.containsKey("treatment_type")) {
                        treatmentType = infoJsonObject.getJSONArray("treatment_type").get(0).toString();
                        queryCondition.put("treatment_type", treatmentType);
                    }

                    if (infoJsonObject.containsKey("service_preference")) {
                        queryCondition.put("service_preference", infoJsonObject.getJSONArray("service_preference").get(0));
                    }
                    if (infoJsonObject.containsKey("doctor_name")) {
                        queryCondition.put("doctor_name", infoJsonObject.getJSONArray("doctor_name").get(0));
                    }
                    if (infoJsonObject.containsKey("hospital_name")) {
                        queryCondition.put("hospital_name", infoJsonObject.getJSONArray("hospital_name").get(0));
                    }
                    if (infoJsonObject.containsKey("disease_name")) {
                        queryCondition.put("disease_name", infoJsonObject.getJSONArray("disease_name").get(0));
                        for (int i = 0; i < infoJsonObject.getJSONArray("disease_name").size(); i++) {
                            disease_name += infoJsonObject.getJSONArray("disease_name").get(i)+",";
                            disease_name = disease_name.substring(0, disease_name.length() - 1);
                        }
                    }
                } else if ("card_chief".equals(attachment.getType())) {
                    String arrayString = attachment.getContent();
                    JSONArray attachmentObject = JSON.parseArray(arrayString);
                    JSONObject infoJsonObject = attachmentObject.getJSONObject(0);
                    if (infoJsonObject.containsKey("department")) {
                        queryCondition.put("department", infoJsonObject.getJSONArray("department").get(0));
                        department = infoJsonObject.getJSONArray("department").get(0).toString();
                    }
                    if (infoJsonObject.containsKey("same_case_product_names")) {
                        skuName = infoJsonObject.getJSONArray("same_case_product_names").get(0).toString();
                    }
                } else if ("medicine_recommend_reasons".equals(attachment.getType())) {
                    String arrayString = attachment.getContent();
                    JSONArray attachmentObject = JSON.parseArray(arrayString);
                    JSONObject infoJsonObject = attachmentObject.getJSONObject(0);
                    recommend_reasons = infoJsonObject.getString("recommend_reasons");
                }

            }
            logger.info("BuildPlanningCardsAttachment.skuName={},recommend_reasons={},disease_name={},treatmentType={}，disease_desc={}", skuName,recommend_reasons,disease_name,treatmentType,disease_desc);

            String userPin = listener.getParam().getUserPin();
            Integer queryType = 1;
            String queryConditionString = queryCondition.toJSONString();
            logger.info("BuildPlanningCardsAttachment userPin={},queryType={},queryConditionString={}", userPin, queryType, queryConditionString);
            Long carePlanId = carePlanExportRpc.generateCarePlan(userPin, queryConditionString, queryType);
            logger.info("BuildPlanningCardsAttachment carePlanId={}", carePlanId);

            String sid = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "sid");
            String chatCode = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "chatCode");
            logger.info("BuildPlanningCardsAttachment-->chatCode={}", chatCode);
            if(StringUtil.isNotBlank(chatCode)){
                String userContentByRecord = RobotRedisKeyUtil.getUserContentListKey(chatCode, screenItemInfo.getPin());
                disease_desc = jimRedisService.hGet(userContentByRecord,"chief_complaint");
            }

            JSONObject jsonObject = new JSONObject();
            if ("0".equals(treatmentType)) {
                jsonObject.put("clickEvent", "submitOrder");
                if(StringUtil.isNotBlank(disease_desc)){
                    jsonObject.put("diseaseDesc", disease_desc);
                }else if (StringUtil.isNotBlank(disease_name)) {
                    jsonObject.put("diseaseDesc", disease_name);
                }
                if(StringUtil.isBlank(jsonObject.getString("diseaseDesc"))){
                    jsonObject.put("diseaseDesc", "用户想咨询一些问题");
                }
            }
            jsonObject.put("patientId", patientId);
            jsonObject.put("carePlanId", carePlanId.toString());
            jsonObject.put("theme", "green");
            jsonObject.put("nativeId", "00010201");
            jsonObject.put("listType", "planSkuList");
            JSONObject header = new JSONObject();
            header.put("textTitle", "用药建议");
            header.put("textSubTitle", recommend_reasons);

            jsonObject.put("header", header);
            JSONObject content = new JSONObject();
            content.put("skuList",buildContent(skuName,screenItemInfo ));
            jsonObject.put("content", content);
            Map<String, Object> bizData = new HashMap<>();
//            bizData.put("remainingRound", infoJsonObject.getString("remaining_round"));
            bizData.put("patientId", patientId);
            bizData.put("detailedAaStatus", chatKeyWords.get("detailedAaStatus"));
//            bizData.put("intent", chatKeyWords.get("intent"));
//            bizData.put("subcommand", chatKeyWords.get("subcommand"));
            JSONObject attachmentResult = new JSONObject();
            attachmentResult.put("code", "00010274");
            attachmentResult.put("customBiz", bizData);
//            attachmentResult.put("nativeId",cardCode);
            attachmentResult.put("data", jsonObject);
            attachmentResult.put("position", "suffix");
            listener.onAttachmentEvent(Collections.singletonList(attachmentResult));


            JSONObject data2 = new JSONObject();
            data2.put("screenRecordId", screenItemInfo.getScreenRecordId().toString());
            data2.put("title", "邀请您评价本次就医规划的服务");
            data2.put("list", buildEvaluateTemplateData());
            data2.put("evaluateId", "");
            data2.put("diagId", "");
            data2.put("carePlanId", carePlanId.toString());
            data2.put("sceneType", "100000");

            //推评价卡
            JSONObject evaluationCards = new JSONObject();
            evaluationCards.put("code", "00010265");
            evaluationCards.put("customBiz", bizData);
            evaluationCards.put("data", data2);
            evaluationCards.put("position", "suffix");

            createNewChatCode(userPin,screenRecordId,screenItemInfo,chatCode);

            return evaluationCards;
        } catch (Throwable ex) {
            logger.error("BuildPlanningCardsAttachment.run ex", ex);
        }
        return null;
    }

    public Object buildContent(String skuName, ScreenItemInfo screenItemInfo) {
        if (StringUtil.isBlank(skuName)) {
            return null;
        }
//                Map<String, Object> faasParam2 = Maps.newHashMap();
//                faasParam2.put("product_names", Collections.singletonList(skuName));
////              faasParam2.put("skuIdList", skuIdList);
//                faasParam2.put("screenItemInfo", screenItemInfo);

        List<String> stringList;
        Map<String, Object> faasParam = Maps.newHashMap();
        JSONObject skuParam = new JSONObject();
        skuParam.put("product_names", Collections.singletonList(skuName));
        faasParam.put("param", skuParam);
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put("filterHaveShow", false);
        faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");
        Map resultMap = fassExecuteService.executeFaasScript(faasParam);
        final List<Long> skuIdList = (List<Long>) resultMap.get("skuIdList");
        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }
        stringList = skuIdList.stream().map(String::valueOf).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(stringList) || stringList.size() < 3) {
            return null;
        }
        if (stringList.size() > 3) {
            stringList = stringList.subList(0, 3);
        }

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("product_names", Collections.singletonList(skuName));
        faasParam2.put("skuIdList", stringList);
        faasParam2.put("screenItemInfo", screenItemInfo);

        Map<String, Object> skuList = fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega"));
        if (skuList != null && !skuList.isEmpty()) {
            if (skuList.containsKey("content")) {
                Map<String, Object> contentMap = (Map<String, Object>) skuList.get("content");
                if (contentMap != null && !contentMap.isEmpty() && contentMap.containsKey("skuList")) {
                    return contentMap.get("skuList");
                }
            }
        }
        return null;
    }

    private Map createAiChatCode(ScreenItemInfo screenItemInfo, String sid, boolean isNewTopic) {
        Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get("createJDHChatFass");
        if (MapUtils.isNotEmpty(objectMap)) {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", screenItemInfo);
            faasParam.put("userPin", screenItemInfo.getPin());
            faasParam.put("sid", sid);
            faasParam.put("isNewTopic", isNewTopic);
            return fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
        }
        return null;
    }

    private List<JSONObject>   buildEvaluateTemplateData(){
        List<JSONObject>  dataList =new ArrayList<>();
        JSONObject   helpJsonObject = new JSONObject();
        helpJsonObject.put("icon","https://img11.360buyimg.com/imagetools/jfs/t1/319591/36/12924/4118/686257bbF62ceb7da/9032069f2fb08a49.png");
        helpJsonObject.put("text","不满意");
        helpJsonObject.put("code","noHelpEvaluate");
        dataList.add(helpJsonObject);
        JSONObject   noHelpJsonObject = new JSONObject();
        noHelpJsonObject.put("icon","https://img11.360buyimg.com/imagetools/jfs/t1/301172/3/19133/4168/686257bbF7d2bf7e1/87c481eea753b747.png");
        noHelpJsonObject.put("text","赏好评");
        noHelpJsonObject.put("code","helpEvaluate");
        dataList.add(noHelpJsonObject);

        return dataList;
    }

    private void createNewChatCode(String userPin, Long recordId, ScreenItemInfo screenItemInfo,String oldChatCode) {
        String userContentListKey = RobotRedisKeyUtil.getUserContentListKey(oldChatCode, screenItemInfo.getPin());
        jimRedisService.del(userContentListKey);

        final Map chatCode = createAiChatCode(screenItemInfo, screenItemInfo.getSid(), false);

        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(recordId);
        screenRecordParam.setUserPin(userPin);
        screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        //修改chatCode
        if (Objects.nonNull(screenRecord) && StringUtil.isNotBlank(screenRecord.getExtInfo())) {
            String extInfo = screenRecord.getExtInfo();
            JSONObject jsonObject = JSON.parseObject(extInfo);
            if (Objects.nonNull(jsonObject)) {
                jsonObject.put("chatCode", chatCode.get("chatCode"));
                screenRecordParam.setExtInfo(jsonObject.toJSONString());
                screenToolExportRpc.saveScreenRecord(screenRecordParam);
            }
        }

    }
}
