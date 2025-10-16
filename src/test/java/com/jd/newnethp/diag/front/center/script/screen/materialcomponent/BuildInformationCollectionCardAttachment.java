package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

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
public class BuildInformationCollectionCardAttachment extends SingletonScript {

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
            logger.info("BuildInformationCollectionCardAttachment.run binding={}",JsonUtil.toJSONString(binding));
            String llm_result;
            if (!binding.hasVariable("llm_result")){
                return null;
            }
            llm_result = (String) binding.getVariable("llm_result");
            List<JSONObject> array =new ArrayList<>();
            try {
                array = JSON.parseArray(llm_result, JSONObject.class);
            } catch (Throwable throwable) {
                logger.error("BuildInformationCollectionCardAttachment -> run.llm_result | ex", throwable);
            }

            if (CollectionUtil.isEmpty(array)){
                logger.error("BuildInformationCollectionCardAttachment -> run 没有解析到对应的信息");
                return null;
            }
            String bizCode = (String) binding.getVariable("bizCode");
            JSONObject  infoJsonObject = array.get(0);
            boolean isAnswerType = infoJsonObject.containsKey("answer_type");
            boolean isAnswerContent = infoJsonObject.containsKey("answer_content");
            if (!isAnswerType || !isAnswerContent){
                logger.error("BuildInformationCollectionCardAttachment -> 信息不完整");
                return null;
            }
            String answerType = infoJsonObject.getString("answer_type");
            String cardCode = CARD_TYPE_MAP.get(answerType);
            if (StringUtil.isBlank(cardCode)){
                logger.error("BuildInformationCollectionCardAttachment -> answerType暂不支持 answerType={}",answerType);
                return null;
            }

            List<String> answerContent = infoJsonObject.getObject("answer_content",List.class);

            JSONObject jsonObject = buildTemplateData(answerContent,answerType,bizCode);

            JSONObject attachmentResult = new JSONObject();
            attachmentResult.put("code", cardCode);
            attachmentResult.put("nativeId",cardCode);
            attachmentResult.put("data", jsonObject);
            attachmentResult.put("position", "list");
            attachmentResult.put("lastEnd", true);
            return attachmentResult;
        }catch (Throwable ex){
            logger.error("BuildInformationCollectionCardAttachment.run ex",ex);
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
