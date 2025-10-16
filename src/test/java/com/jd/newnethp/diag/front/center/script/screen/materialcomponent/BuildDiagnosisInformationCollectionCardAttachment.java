package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.*;

/**
 * @ClassName BuildDiagnosisInformationCollectionCardAttachment
 * @Author gaoyanguo3
 * @Description 多角色融合的信息采集卡，该卡属于单项卡：
 * 目前支持：  single(单选): 00010266
 * multiple(多选): 00010267
 * imgUpload(图片上传卡）: 00010268
 * @Date 10:41 2025/4/21
 **/
public class BuildDiagnosisInformationCollectionCardAttachment extends SingletonScript {

    private static final String DEFAULT_TEXT = "若无合适选项（%s），也可以打字直接告诉我";

    private static final List<String> answer_multiple_ex_text = Arrays.asList("都没有", "不清楚");

    private static final List<String> answer_special_ex_text = Arrays.asList("不答了，直接给我建议","不答了,直接给我建议");

    /**
     * 选项类型和nativeId的映射关系表
     */
    private static final Map<String, String> CARD_TYPE_MAP = new HashMap<>();

    static {
        CARD_TYPE_MAP.put("answer_single", "00010266");
        CARD_TYPE_MAP.put("answer_multiple", "00010267");
        CARD_TYPE_MAP.put("answer_picture", "00010268");
    }

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("BuildDiagnosisInformationCollectionCardAttachment.run binding={}",
                JsonUtil.toJSONString(binding));
            StreamEventSourceListener listener = (StreamEventSourceListener)binding.getVariable("listener");
            if (Objects.isNull(listener)) {
                logger.error("BuildDiagnosisInformationCollectionCardAttachment -> run listener is null");
                return null;
            }

            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            logger.info("BuildDiagnosisInformationCollectionCardAttachment -> screenItemInfo={}", screenItemInfo);

            if (!binding.hasVariable("llm_result")) {
                return null;
            }
            String llm_result = (String)binding.getVariable("llm_result");
            String titleInfoJson = (String)binding.getVariable("title_info");
            String mainText = null;
            if(binding.hasVariable("mainText")) {
                mainText = binding.getVariable("mainText").toString();
            }
            Map<String, Object> customBizData = null;
            if(binding.hasVariable("customBiz")){
                customBizData = (Map<String, Object>) binding.getVariable("customBiz");
            }
            List<JSONObject> array = new ArrayList<>();
            try {
                array = JSON.parseArray(llm_result, JSONObject.class);
            } catch (Throwable throwable) {
                logger.error("BuildDiagnosisInformationCollectionCardAttachment -> run.llm_result | ex", throwable);
            }

            if (CollectionUtil.isEmpty(array)) {
                logger.error("BuildDiagnosisInformationCollectionCardAttachment -> run 没有解析到对应的信息");
                return null;
            }
            JSONObject infoJsonObject = array.get(0);
            boolean isAnswerType = infoJsonObject.containsKey("answer_type");
            boolean isAnswerContent = infoJsonObject.containsKey("answer_content");
            if (!isAnswerType || !isAnswerContent) {
                logger.error("BuildDiagnosisInformationCollectionCardAttachment -> 信息不完整");
                return null;
            }
            String answerType = infoJsonObject.getString("answer_type");
            String title = infoJsonObject.getString("title");
            String cardCode = CARD_TYPE_MAP.get(answerType);
            if (StringUtil.isBlank(cardCode)) {
                logger.error("BuildDiagnosisInformationCollectionCardAttachment -> answerType暂不支持 answerType={}",
                    answerType);
                return null;
            }

            List<String> answerContent = infoJsonObject.getObject("answer_content", List.class);

            JSONObject jsonObject = buildTemplateData(answerContent, answerType,listener,titleInfoJson, customBizData);
            jsonObject.put("mainText", mainText);
            jsonObject.put("title", title);

            JSONObject attachmentResult = new JSONObject();
            attachmentResult.put("code", cardCode);
            attachmentResult.put("nativeId", cardCode);
            attachmentResult.put("data", jsonObject);
            attachmentResult.put("position", "list");
            attachmentResult.put("lastEnd", true);
            return attachmentResult;
        } catch (Throwable ex) {
            logger.error("BuildDiagnosisInformationCollectionCardAttachment.run ex", ex);
        }
        return null;
    }

    private JSONObject buildTemplateData(List<String> answerContent, String answerType, StreamEventSourceListener listener,
                                         String titleInfoJson, Map<String, Object> customBizData) {
        boolean isNutrition = false;
        if (listener.getScreenItemInfo().getScreenItemId().equals(172L)) {
            isNutrition = true;
        }
        String subTitle = extractSubTitle(titleInfoJson);
        List<JSONObject> itemListJsonArray = new ArrayList<>();
        JSONObject jsonObjectRes = new JSONObject();
        jsonObjectRes.put("desc", "");
        if (Objects.equals(answerType, "answer_picture")) {
            JSONObject noUploadJson = new JSONObject();
            noUploadJson.put("text", "没有图片");
            noUploadJson.put("key", "noUpload");
            itemListJsonArray.add(noUploadJson);
            JSONObject uploadJson = new JSONObject();
            uploadJson.put("text", "上传图片");
            uploadJson.put("key", "upload");
            uploadJson.put("primary", true);
            listener.putVariable("isPictureUpload", true);
            itemListJsonArray.add(uploadJson);
            jsonObjectRes.put("buttonText", "确认");
            if (isNutrition) {
                jsonObjectRes.put("subTitle", "若无合适图片，也可以打字告诉我");
            }
        } else if (Objects.equals(answerType, "answer_multiple")) {
            jsonObjectRes.put("subTitle", String.format(subTitle, "多选"));
            jsonObjectRes.put("isMultiSelect", true);
            jsonObjectRes.put("showConfirm", true);
            for (String answer : answerContent) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("text", answer);
                if (answer_multiple_ex_text.contains(answer) || answer_special_ex_text.contains(answer)) {
                    jsonObject.put("ex", true);
                }
                if (!isNutrition && answer_special_ex_text.contains(answer)) {
                    Map<String, Object> bizDataMap = new HashMap<>();
                    bizDataMap.put("bizCode", "stopDetailedQaProcess");
                    Map<String, Object> skipTips = new HashMap<>();
                    skipTips.put("messageText", answer);
                    skipTips.put("customBiz", bizDataMap);
                    jsonObject.put("skipTips", skipTips);
                }
                itemListJsonArray.add(jsonObject);
            }
            jsonObjectRes.put("buttonText", "确认");
        } else {
            jsonObjectRes.put("subTitle", String.format(subTitle, "单选"));
            jsonObjectRes.put("buttonText", "确认");
            jsonObjectRes.put("showConfirm", false);
            jsonObjectRes.put("isMultiSelect", false);
            for (String answer : answerContent) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("text", answer);
                itemListJsonArray.add(jsonObject);
            }
        }
        jsonObjectRes.put("itemList", itemListJsonArray);
        if (isNutrition) {
            if (Objects.nonNull(customBizData)) {
                Integer round = (Integer) customBizData.get("round");
                if (round > 1) {
                    Map<String, Object> bizDataMap = new HashMap<>(customBizData);
                    Map<String, Object> skipTips = new HashMap<>();
                    skipTips.put("messageText", "直接领取我的定制营养方案");
                    skipTips.put("tipsText","直接领取我的定制营养方案");
                    skipTips.put("customBiz", bizDataMap);
                    skipTips.put("rightIcon","https://img10.360buyimg.com/imagetools/jfs/t1/327035/9/14827/441/68b6e8eaF4f93895c/7c00178d72d779f2.png");
                    jsonObjectRes.put("skipTips", skipTips);
                }
            }
        }
        return jsonObjectRes;
    }

    private static String extractSubTitle(String titleInfoJson) {
        String subTitle = DEFAULT_TEXT;
        if (StringUtil.isNotBlank(titleInfoJson)) {
            JSONObject jsonObject = JsonUtil.parseObject(titleInfoJson);
            String subTitleConfig =  jsonObject.getString("subTitle");
            if (StringUtil.isNotBlank(subTitleConfig)) {
                subTitle = subTitleConfig;
            }
        }
        return subTitle;
    }
}
