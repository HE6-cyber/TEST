package com.jd.newnethp.diag.front.center.script.screen.sse._180;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.gms.crs.rpc.ProductRpc;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * sse 171物料构建脚本
 */
public class RobotChatbotSseBuildRecommendMaterial_180Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Resource
    private ProductRpc productRpc;

    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;



    private static String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        logger.info("RobotChatbotSseBuildRecommendMaterial_180Vega.run binding={}", JsonUtil.toJSONString(binding));
        StreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (StreamEventSourceListener) chatbotSseListener;
        }
        String streamChatId = listener.getStreamChatId();
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        List<BusinessAttachment> cardAttachmentList = new ArrayList<>();
        if (binding.hasVariable("attachmentList")) {
            cardAttachmentList = (List<BusinessAttachment>) binding.getVariable("attachmentList");
        }
        List<ChatModelStreamingResponse.Attachment> originAttachmentList = new ArrayList<>();
        if (binding.hasVariable("originAttachmentList")) {
            originAttachmentList = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("originAttachmentList");
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_180Vega.run attachmentList={}", JsonUtil.toJSONString(cardAttachmentList));
        Map<String, Object> chatKeyWords = new HashMap<>();
        if (binding.hasVariable("chatKeyWords")) {
            chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_180Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));

        List<JSONObject> result = new ArrayList<>();

        //将主诉设置到缓存
        final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
        jimRedisService.setEx(redisKey, chatKeyWords.get("chief_complaint").toString(), 30, TimeUnit.DAYS);

        // 开始处理卡片逻辑
        for (BusinessAttachment attachment : cardAttachmentList) {
            try {
                List<JSONObject> jsonObjectList = buildRecommendResultChatList(attachment, screenItemInfo, streamChatId, chatKeyWords, listener,originAttachmentList);
                if (CollectionUtil.isNotEmpty(jsonObjectList)) {
                    listener.onAttachmentEvent(jsonObjectList);
                    result.addAll(jsonObjectList);
                }
            } catch (Throwable throwable) {
                logger.error("RobotChatbotSseBuildRecommendMaterial_180Vega -> buildRecommendResultChatList |attachment:{}, error:{},", attachment, throwable);
            }
        }

        logger.info("RobotChatbotSseBuildRecommendMaterial_180Vega -> buildRecommendResultChatList | result:{}", JSON.toJSONString(result));
        resultMap.put("recommend", result);
        return resultMap;
    }


    /**
     * 构建物料
     *
     * @param businessAttachment
     * @param screenItemInfo
     * @param streamChatId
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private List<JSONObject> buildRecommendResultChatList(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo,
                                                          String streamChatId, Map<String, Object> chatKeyWords,
                                                          StreamEventSourceListener listener,
                                                          List<ChatModelStreamingResponse.Attachment> originAttachmentList) {
        List<JSONObject> recommendResult = new ArrayList<>();

        ChatbotStreamRequestParam param = listener.getParam();
        Map<String, Object> businessData = param.getBusinessData();
        String doctorId = (String) businessData.get("doctorId");
        String patientId = (String) businessData.get("patientId");
        if (Objects.isNull(businessAttachment)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_180Vega -> buildRecommendResultChatList attachment为空");
            return recommendResult;
        }
        String actionCode = businessAttachment.getActionCode();
        logger.info("RobotChatbotSseBuildRecommendMaterial_180Vega.run==>actionCode={}", actionCode);

        NethpDoctorCombinedDTO afterDiagDoctorInfo = listener.getVariable("afterDiagDoctorInfo", NethpDoctorCombinedDTO.class);
        // 问诊的处理
        if (Objects.equals(actionCode, "biz_symptom_mini_doctor_card")) {
            String specialty = null;
            String intent = "";
            String subcommand = "";
            Integer remainingRound = null;
            Boolean isEnd = false;
            for (ChatModelStreamingResponse.Attachment attachment : originAttachmentList) {
                if ("select_service".equals(attachment.getType())) {
                    JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
                    if (contentJson.containsKey("specialty")) {
                        List<String> strings = JsonUtil.parseArray(contentJson.getString("specialty"), String.class);
                        if (CollectionUtil.isNotEmpty(strings)) {
                            specialty = strings.get(0);
                        }
                    }
                }
                // 意图处理
                if("single_intent".equals(attachment.getType())) {
                    JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
                    // 获取意图
                    List<String> intent1 = contentJson.getObject("intent", new TypeReference<List<String>>(){});
                    intent = intent1.get(0);
                    subcommand = contentJson.getString("subcommand");
                    List<String> status = contentJson.getObject("detailed_qa_status", new TypeReference<List<String>>(){});
                    if(CollectionUtil.isNotEmpty(status)){
                        isEnd = Objects.equals(status.get(0),"end");
                    }

                }
                // 轮次和结束标识获取
                if("card_chief".equals(attachment.getType())) {
                    JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
                    // 轮次获取
                    List<String> status = contentJson.getObject("detailed_qa_status", new TypeReference<List<String>>(){});
                    if(CollectionUtil.isNotEmpty(status)){
                        isEnd = Objects.equals(status.get(0),"end");
                    }
                }
            }
            JSONObject jsonObject = new JSONObject();

            // 存缓存轮次
            String redisKey = "afterDoctorAgentRunningRound_"+doctorId+"_"+ param.getUserPin()+"_"+patientId;
            Integer maxRound = (Integer) screenItemInfo.getExtInfo().get("maxRound");
            if (maxRound == null || maxRound <= 0) {
                maxRound = 7;
            }
            String round = jimRedisService.get(redisKey);
            if(StringUtil.isBlank(round)){
                jimRedisService.setEx(redisKey,String.valueOf(maxRound-1), 30, TimeUnit.DAYS);
            }else{
                jimRedisService.decrBy(redisKey,1);
            }
            // 返回意图
            Map<String,Object> backData = Maps.newHashMap();
            backData.put("intent",intent);
            backData.put("subcommand",subcommand);
            jsonObject.put("backData",backData);
            // 最后一轮不返回意图
            if(Objects.equals(isEnd,Boolean.TRUE)){
                backData.remove("intent");
                backData.remove("subcommand");
                boolean canAsk;
                // 是否匹配专业
                if(StringUtil.isNotBlank(specialty)){
                    canAsk = Boolean.parseBoolean(specialty);
                }else{
                    canAsk = true;
                }
                jsonObject.put("isMatchSpecialty",canAsk);
                jimRedisService.del(redisKey);
            }
            recommendResult.add(jsonObject);
        } else if (Objects.equals(actionCode, "biz_common_mini_doctor_card")) {
            String specialty = null;
            for (ChatModelStreamingResponse.Attachment attachment : originAttachmentList) {
                if ("select_service".equals(attachment.getType())) {
                    JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
                    if (contentJson.containsKey("specialty")) {
                        List<String> strings = JsonUtil.parseArray(contentJson.getString("specialty"), String.class);
                        if (CollectionUtil.isNotEmpty(strings)) {
                            specialty = strings.get(0);
                        }
                    }
                }
            }
            boolean canAsk;
            // 是否匹配专业
            if(StringUtil.isNotBlank(specialty)){
                canAsk = Boolean.parseBoolean(specialty);
            }else{
                canAsk = true;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("isMatchSpecialty",canAsk);
            recommendResult.add(jsonObject);
        } else if(Objects.equals(actionCode, "biz_common_mini_real_doctor_card")){
            String serviesvalue = "";
            List<String> servicetype = Lists.newArrayList();
            for (ChatModelStreamingResponse.Attachment attachment : originAttachmentList) {
                if ("select_service".equals(attachment.getType())) {
                    JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
                    if (contentJson.containsKey("serviesvalue")) {
                        List<String> strings = JsonUtil.parseArray(contentJson.getString("serviesvalue"), String.class);
                        if (CollectionUtil.isNotEmpty(strings)) {
                            serviesvalue = strings.get(0);
                        }
                    }
                    if (contentJson.containsKey("servicetype")) {
                        List<String> strings = JsonUtil.parseArray(contentJson.getString("servicetype"), String.class);
                        if (CollectionUtil.isNotEmpty(strings)) {
                            servicetype = strings;
                        }
                    }
                }
            }
            if(Objects.equals(serviesvalue,"true") && CollectionUtil.isNotEmpty(servicetype)){
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("isMatchSpecialty",true);
                // 电话视频
                if(servicetype.contains("2") || servicetype.contains("1")){
                    jsonObject.put("cardType",1);
                }else if(servicetype.contains("3")){
                    jsonObject.put("cardType",2);
                }
                recommendResult.add(jsonObject);
            }
        }else if(Objects.equals(actionCode, "biz_diagnosis_mini_doctor_card")){
            String serviesvalue = "";
            List<String> servicetype = Lists.newArrayList();
            for (ChatModelStreamingResponse.Attachment attachment : originAttachmentList) {
                if ("select_service".equals(attachment.getType())) {
                    JSONObject contentJson = JSON.parseArray(attachment.getContent(), JSONObject.class).get(0);
                    if (contentJson.containsKey("serviesvalue")) {
                        List<String> strings = JsonUtil.parseArray(contentJson.getString("serviesvalue"), String.class);
                        if (CollectionUtil.isNotEmpty(strings)) {
                            serviesvalue = strings.get(0);
                        }
                    }
                    if (contentJson.containsKey("servicetype")) {
                        List<String> strings = JsonUtil.parseArray(contentJson.getString("servicetype"), String.class);
                        if (CollectionUtil.isNotEmpty(strings)) {
                            servicetype = strings;
                        }
                    }
                }
            }
            if(Objects.equals(serviesvalue,"true") && CollectionUtil.isNotEmpty(servicetype)){
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("isMatchSpecialty",true);
                // 电话视频
                if(servicetype.contains("2") || servicetype.contains("1")){
                    jsonObject.put("cardType",1);
                }else if(servicetype.contains("3")){
                    jsonObject.put("cardType",2);
                }
                recommendResult.add(jsonObject);
            }
        }
        return recommendResult;
    }

    private ProductInfo querySkuBySkuIds(List<String> whiteSkuIdList, List<String> inWhiteGenericNameList) {
        Map<String, ProductInfo> productInfoMap = browseHistoryApiRpc.getProductInfoBySkuId(whiteSkuIdList);
        if (MapUtils.isEmpty(productInfoMap)) {
            return null;
        }
        for (String skuId : whiteSkuIdList) {
            ProductInfo productInfo = productInfoMap.get(skuId);
            if (productInfo != null
                    && inWhiteGenericNameList.stream().anyMatch(ele -> productInfo.getSkuName().contains(ele))) {
                return productInfo;
            }
        }
        return null;
    }

    private JSONObject querySkuByNames(List<String> inWhiteGenericNameList) {
       for (String genericName : inWhiteGenericNameList) {
            StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);
           requestUrl.append("&key=" + genericName);
           String searchResult = HttpUtil.getForEntity(requestUrl.toString(), null);
           if (StringUtil.isNotEmpty(searchResult)) {
               JSONObject jsonObject = JsonUtil.parseObject(searchResult);
               if (jsonObject.containsKey("Paragraph")) {
                   List<JSONObject> paragraphs = jsonObject.getJSONArray("Paragraph").toJavaList(JSONObject.class);
                   if (CollectionUtil.isNotEmpty(paragraphs)) {
                       return paragraphs.get(0);
                   }
               }
           }
       }
       return null;
    }

}
