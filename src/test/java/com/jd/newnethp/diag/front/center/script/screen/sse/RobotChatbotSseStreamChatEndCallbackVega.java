package com.jd.newnethp.diag.front.center.script.screen.sse;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.holder.ChatBotMonitorContextHolder;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 算法大模型流式完成后的回调脚本
 */
public class RobotChatbotSseStreamChatEndCallbackVega extends SingletonScript {

    @Autowired
    private VegaService vegaService;
    @Autowired
    private JimRedisService jimRedisService;
    /**
     * 监控提报
     */
    private final BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        logger.info("RobotChatbotSseStreamChatEndCallbackVega.run binding={}", JsonUtil.toJSONString(binding));
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);;
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        List<JSONObject> recommend = new ArrayList<>();
        List<ChatModelStreamingResponse.Attachment>  filterAttachmentList =new ArrayList<>();
        Map<String, Object> chatKeyWords = new HashMap<>();
        Map<String, Object> monitorInfo = ChatBotMonitorContextHolder.getMonitorInfo();
        long startTime = System.currentTimeMillis();
        monitorInfo.put("callBackStartTime",startTime);
        try {

            List<JSONObject> result = new ArrayList<>();
            resultMap.put("recommend", result);
            String streamChatId = listener.getParam().getStreamChatId();

            String attachmentRedisKey = RobotRedisKeyUtil.getCurrentStreamChatAttachmentRedisKey(streamChatId);
            if (!jimRedisService.exsits(attachmentRedisKey)) {
                return resultMap;
            }
            List<String> attachments = jimRedisService.lRange(attachmentRedisKey, 0L, -1L);
            logger.info("RobotChatbotSseStreamChatEndCallbackVega buildRecommendForChat -> attachments:{}", JSON.toJSONString(attachments));
            if (CollectionUtil.isEmpty(attachments)) {
                return resultMap;
            }
            List<ChatModelStreamingResponse.Attachment> attachmentList = new ArrayList<>();
            for (String attachmentStr : attachments) {
                ChatModelStreamingResponse.Attachment attachment = JSON.parseObject(attachmentStr, ChatModelStreamingResponse.Attachment.class);
                attachmentList.add(attachment);
            }
            filterAndRewriteAttachments(attachmentList, screenItemInfo, chatKeyWords);
            logger.info("RobotChatbotSseStreamChatEndCallbackVega -> run,chatKeyWords={}",JsonUtil.toJSONString(chatKeyWords));
            String  chief_complaint = (String) chatKeyWords.get("chief_complaint");
            if (StringUtil.isNotBlank(chief_complaint)){
                String lastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
                jimRedisService.setEx(lastChiefComplaintKey, chief_complaint, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
            }

            listener.putVariable("chatKeyWords",chatKeyWords);
            logger.info("RobotChatbotSseStreamChatEndCallbackVega chatKeyWords={}",JsonUtil.toJSONString(chatKeyWords));
            logger.info("RobotChatbotSseStreamChatEndCallbackVega allIntentAndAttachmentList=={}", ChatbotJsonUtils.toJSONString(attachmentList));

            // 自定义过滤和排序
            Map<String, Object> filterFaasParam = Maps.newHashMap();
            filterFaasParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
            filterFaasParam.put("attachmentList", attachmentList);
            filterFaasParam.put("chatKeyWords",chatKeyWords);
            Map<String, Object> filterAttachmentMap = screenItemInfo.getScreenDetailsExt().get("buildFilterAttachmentFass");
            String executeVega = filterAttachmentMap.keySet().iterator().next();

            Map filterResultMap = (Map) vegaService.executeScript(executeVega,filterFaasParam);

            filterAttachmentList = (List<ChatModelStreamingResponse.Attachment>) filterResultMap.getOrDefault("attachmentList",new ArrayList<>());
            if (CollectionUtil.isNotEmpty(filterAttachmentList)){
                // 构建推荐物料
                Map<String, Object> checkParam = Maps.newHashMap();
                checkParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
                checkParam.put("attachmentList", filterAttachmentList);
                checkParam.put("chatKeyWords",chatKeyWords);
                checkParam.put("originAttachmentList", attachmentList);

                Map<String, Object> buildRecommendMaterialFass = screenItemInfo.getScreenDetailsExt().get("buildRecommendMaterialFass");
                String recommendMaterialVega= buildRecommendMaterialFass.keySet().iterator().next();
                Map recommendMap = (Map) vegaService.executeScript(recommendMaterialVega,checkParam);
                logger.info("RRobotChatbotSseStreamChatEndCallbackVega.run,recommend={}", JSON.toJSONString(recommendMap));
                if (!CollectionUtils.isEmpty(recommendMap)) {
                    recommend = (List<JSONObject>) recommendMap.get("recommend");
                }
                resultMap.put("recommend", recommend);
            }
            return resultMap;
        } catch (Throwable ex) {
            logger.info("RobotChatbotSseStreamChatEndCallbackVega.run ex", ex);
            return resultMap;
        } finally {
            logger.info("RobotChatbotSseStreamChatEndCallbackVega.run end");
            // recommend 这个不在这里上报了，AbstractChatBotProcessStrategy 统一上报，因为这里上报的是一部分
            monitorInfo.put("callBackAttachments",recommend);
            monitorInfo.put("chatKeyWords",chatKeyWords);
            monitorInfo.put("filterAttachmentList",filterAttachmentList);
            monitorInfo.put("callBackEndTime",System.currentTimeMillis());
            monitorInfo.put("callBackCostTime",System.currentTimeMillis()-startTime);
            listener.onEndEvent();
            try {
                Map<String,Object> monitorParams =new HashMap<>();
                monitorParams.put("recommend",recommend);
                monitorParams.put("filterAttachmentList",filterAttachmentList);
                monitorParams.put("chatKeyWords",chatKeyWords);
                monitorParams.put("streamChatId",listener.getStreamChatId());
                monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                        .classMethods("RobotChatbotSseStreamChatEndCallbackVega.run")
                        .businessData(monitorParams)
                        .orderId(screenItemInfo.getScreenRecordId().toString())
                        .diagId(screenItemInfo.getScreenItemId().toString())
                        .traceId(PfinderContext.getInstance().traceId())
                        .userPin(screenItemInfo.getPin())
                        .businessQuota("模型回复结束后回调").level("1").build());
            }catch (Throwable ex){
                logger.error("RobotChatbotSseStreamChatEndCallbackVega.run monitor上报异常");
            }
        }
    }


    private void filterAndRewriteAttachments(List<ChatModelStreamingResponse.Attachment> attachmentList, ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords) {
        // 去重：保留第一个值
        Map<String, ChatModelStreamingResponse.Attachment> attachmentMap = attachmentList.stream()
                .collect(Collectors.toMap(
                        ChatModelStreamingResponse.Attachment::getType, // key 提取器
                        attachment -> attachment, // value 提取器
                        (k1, k2) -> k1 //
                ));
        for (Map.Entry<String, ChatModelStreamingResponse.Attachment> attachment : attachmentMap.entrySet()) {
            if(StringUtil.isEmpty(attachment.getValue().getContent())){
                continue;
            }
            JSONArray contentJson = JSON.parseArray(attachment.getValue().getContent());
            if(contentJson.isEmpty()){
                continue;
            }
            JSONObject jsonObject = contentJson.getJSONObject(0);
            if(Objects.isNull(jsonObject)){
                continue;
            }
            //提取关键词
            extractedKeywords(chatKeyWords, jsonObject);
            //放入意图字段
            if("card_chief".equals(attachment.getKey()) && jsonObject.containsKey("intent")){
                JSONArray intentArr = jsonObject.getJSONArray("intent");
                if(!intentArr.isEmpty()) {
                    if (StringUtil.isNotEmpty(intentArr.getString(0))) {
                        chatKeyWords.put("intent", intentArr.getString(0));
                    }
                    String subcommand = jsonObject.getString("subcommand");
                    if (StringUtil.isNotEmpty(subcommand)) {
                        chatKeyWords.put("subcommand", subcommand);
                    }
                }
            }
        }

    }



    private void extractedKeywords(Map<String, Object> chatKeyWords, JSONObject jsonObject) {
        if (jsonObject.containsKey("area")) {
            final JSONArray area = jsonObject.getJSONArray("area");
            if (CollectionUtil.isNotEmpty(area)) {
                chatKeyWords.put("area", area.get(0));
                chatKeyWords.put("areaList", area);
            }
        }
        if (jsonObject.containsKey("hospital")) {
            final JSONArray hospital = jsonObject.getJSONArray("hospital");
            if (CollectionUtil.isNotEmpty(hospital)) {
                chatKeyWords.put("hospital", hospital.get(0));
                chatKeyWords.put("hospitalList", hospital);
            }
        }
        if (jsonObject.containsKey("department")) {
            final JSONArray department = jsonObject.getJSONArray("department");
            if (CollectionUtil.isNotEmpty(department)) {
                chatKeyWords.put("department", department.get(0));
                chatKeyWords.put("departmentList",department);
            }
        }
        if (jsonObject.containsKey("doctor")) {
            final JSONArray doctor = jsonObject.getJSONArray("doctor");
            if (CollectionUtil.isNotEmpty(doctor)) {
                chatKeyWords.put("doctor", doctor.get(0));
                chatKeyWords.put("doctorList",doctor);
            }
        }
        if (jsonObject.containsKey("chief_complaint")) {
            final JSONArray chiefComplaint = jsonObject.getJSONArray("chief_complaint");
            if (CollectionUtil.isNotEmpty(chiefComplaint)) {
                chatKeyWords.put("chief_complaint", chiefComplaint.get(0));
            }
        }
        //兜底取用户默认收货地址
        /*if (MapUtils.isNotEmpty(chatKeyWords) && !chatKeyWords.containsKey("area")) {
          final String address = queryUserDefaultAddress(screenItemInfo.getPin());
           chatKeyWords.put("area", address);
        }*/
        if (jsonObject.containsKey("product_names")){
            final JSONArray productNames = jsonObject.getJSONArray("product_names");
            if (CollectionUtil.isNotEmpty(productNames)) {
                chatKeyWords.put("product_names", productNames);
            }

        }
        if (jsonObject.containsKey("sku_id_list")){
            final JSONArray skuIdList = jsonObject.getJSONArray("sku_id_list");
            if (CollectionUtil.isNotEmpty(skuIdList)) {
                chatKeyWords.put("sku_id_list", skuIdList);
            }

        }
        if (jsonObject.containsKey("eq_drug_generic_name")){
            final JSONArray eqDrugGenericName = jsonObject.getJSONArray("eq_drug_generic_name");
            if (CollectionUtil.isNotEmpty(eqDrugGenericName)) {
                chatKeyWords.put("eq_drug_generic_name", eqDrugGenericName);
            }
        }

        // 问诊记录Id
        if (jsonObject.containsKey("consultation_ids")){
            final JSONArray consultationIds = jsonObject.getJSONArray("consultation_ids");
            if (CollectionUtil.isNotEmpty(consultationIds)) {
                chatKeyWords.put("consultation_ids", consultationIds);
            }
        }



        try {
            // 症状等级：0:轻症， 1. 轻中症，2.重症
            if (jsonObject.containsKey("symptom")){
                final JSONArray symptomJsonArray= jsonObject.getJSONArray("symptom");
                if (CollectionUtil.isNotEmpty(symptomJsonArray)) {
                    chatKeyWords.put("symptom", symptomJsonArray);
                    JSONObject symptomJson = symptomJsonArray.getJSONObject(0);
                    Integer  symptom_level = symptomJson.getInteger("symptom_level");
                    JSONArray symptom_name =symptomJson.getJSONArray("symptom_name");
                    if (Objects.nonNull(symptom_level)){
                        chatKeyWords.put("symptom_level",symptom_level);
                    }
                    if (CollectionUtil.isNotEmpty(symptom_name)){
                        chatKeyWords.put("symptom_name",symptom_name);
                    }
                }
            }
        }catch (Throwable ex){logger.error("RRobotChatbotSseStreamChatEndCallbackVega.run symptom ex",ex);}

        // 详细问诊当前轮次
        if (jsonObject.containsKey("remaining_round")){
            JSONArray jsonArray = jsonObject.getJSONArray("remaining_round");
            if (CollectionUtil.isNotEmpty(jsonArray)){
                chatKeyWords.put("remaining_round",jsonArray.get(0));
            }

        }
        // 详细问诊状态
        if (jsonObject.containsKey("detailed_qa_status")){
            final  JSONArray jsonArray = jsonObject.getJSONArray("detailed_qa_status");
            if (CollectionUtil.isNotEmpty(jsonArray)){
                chatKeyWords.put("detailed_qa_status",jsonArray.get(0));
            }
        }
        //营养师导购提槽数据
        if (jsonObject.containsKey("sh_product_name")){
            JSONArray sh_product_name = jsonObject.getJSONArray("sh_product_name");
            if (CollectionUtil.isNotEmpty(sh_product_name)) {
                chatKeyWords.put("sh_product_name", sh_product_name);
            }
        }
        if (jsonObject.containsKey("target_user")){
            JSONArray target_user = jsonObject.getJSONArray("target_user");
            if (CollectionUtil.isNotEmpty(target_user)) {
                chatKeyWords.put("target_user", target_user);
            }
        }
        if (jsonObject.containsKey("product_benefits")){
            JSONArray product_benefits = jsonObject.getJSONArray("product_benefits");
            if (CollectionUtil.isNotEmpty(product_benefits)) {
                chatKeyWords.put("product_benefits", product_benefits);
            }
        }
        if (jsonObject.containsKey("indicated_symptoms")){
            JSONArray indicated_symptoms = jsonObject.getJSONArray("indicated_symptoms");
            if (CollectionUtil.isNotEmpty(indicated_symptoms)) {
                chatKeyWords.put("indicated_symptoms", indicated_symptoms);
            }
        }
        if (jsonObject.containsKey("indicated_conditions")){
            JSONArray indicated_conditions = jsonObject.getJSONArray("indicated_conditions");
            if (CollectionUtil.isNotEmpty(indicated_conditions)) {
                chatKeyWords.put("indicated_conditions", indicated_conditions);
            }
        }
        if (jsonObject.containsKey("product_brand")){
            JSONArray product_brand = jsonObject.getJSONArray("product_brand");
            if (CollectionUtil.isNotEmpty(product_brand)) {
                chatKeyWords.put("product_brand", product_brand);
            }
        }
        //营养师导购提槽数据end
        //导购接口改写提槽数据start
        if (jsonObject.containsKey("ProductName")){
            String ProductName = jsonObject.getString("ProductName");
            if (StringUtil.isNotEmpty(ProductName)){
                chatKeyWords.put("ProductName",ProductName);
            }
        }
        if (jsonObject.containsKey("TargetUser")){
            String TargetUser = jsonObject.getString("TargetUser");
            if (StringUtil.isNotEmpty(TargetUser)){
                chatKeyWords.put("TargetUser",TargetUser);
            }
        }
        if (jsonObject.containsKey("ProductBenefits")){
            String ProductBenefits = jsonObject.getString("ProductBenefits");
            if (StringUtil.isNotEmpty(ProductBenefits)){
                chatKeyWords.put("ProductBenefits",ProductBenefits);
            }
        }
        //导购接口改写提槽数据end
        //怎么挑 start
        if (jsonObject.containsKey("CueWords")){
            JSONArray jsonArray = jsonObject.getJSONArray("CueWords");
            if (CollectionUtil.isNotEmpty(jsonArray)){
                chatKeyWords.put("CueWords",jsonArray);
            }
        }
        if (jsonObject.containsKey("LastRound")){
            String LastRound = jsonObject.getString("LastRound");
            if (StringUtil.isNotEmpty(LastRound)){
                chatKeyWords.put("LastRound",LastRound);
            }
        }
        if (jsonObject.containsKey("Proceed")){
            String Proceed = jsonObject.getString("Proceed");
            if (StringUtil.isNotEmpty(Proceed)){
                chatKeyWords.put("Proceed",Proceed);
            }
        }
        if (jsonObject.containsKey("keywords")){
            JSONObject keywords = jsonObject.getJSONObject("keywords");
            if (Objects.nonNull(keywords)){
                if (keywords.containsKey("ProductName")){
                    JSONArray ProductName = keywords.getJSONArray("ProductName");
                    if (CollectionUtil.isNotEmpty(ProductName)){
                        chatKeyWords.put("ProductName",ProductName.get(0));
                    }
                }
                if (keywords.containsKey("TargetUser")){
                    JSONArray TargetUser = keywords.getJSONArray("TargetUser");
                    if (CollectionUtil.isNotEmpty(TargetUser)){
                        chatKeyWords.put("TargetUser",TargetUser.get(0));
                    }
                }
                if (keywords.containsKey("ProductBenefits")){
                    JSONArray ProductBenefits = keywords.getJSONArray("ProductBenefits");
                    if (CollectionUtil.isNotEmpty(ProductBenefits)){
                        chatKeyWords.put("ProductBenefits",ProductBenefits.get(0));
                    }
                }
                if (keywords.containsKey("ProductBrand")){
                    JSONArray ProductBrand = keywords.getJSONArray("ProductBrand");
                    if (CollectionUtil.isNotEmpty(ProductBrand)){
                        chatKeyWords.put("ProductBrand",ProductBrand.get(0));
                    }
                }
                if (keywords.containsKey("Tags")){
                    JSONArray Tags = keywords.getJSONArray("Tags");
                    if (CollectionUtil.isNotEmpty(Tags)){
                        chatKeyWords.put("Tags",Tags.get(0));
                    }
                }
            }
        }
        //怎么挑 end
        // 定制方案
        String group = jsonObject.getString("Group");
        if (StringUtil.isNotBlank(group)) {
            chatKeyWords.put("group",group);
        }
        if (jsonObject.containsKey("Nutrient")) {
            Object nutrientObj = jsonObject.get("Nutrient");
            JSONArray nutrientArray = new JSONArray();
            if (nutrientObj instanceof JSONObject) {
                JSONObject nutrientJson = (JSONObject) nutrientObj;
                int numOfNutrients = nutrientJson.size();
                for (int i = 0; i < numOfNutrients; i++) {
                    String nutrientName = "Nutrient" + i;
                    String nutrientValue = nutrientJson.getString(nutrientName);
                    nutrientArray.add(nutrientValue);
                }
            } else {
                JSONArray jsonArray = (JSONArray)nutrientObj;
                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject nutrientJson = jsonArray.getJSONObject(i);
                    String value = nutrientJson.get(nutrientJson.keySet().iterator().next()).toString();
                    nutrientArray.add(value);
                }
            }
            chatKeyWords.put("nutrient", nutrientArray);
        }
        String use_history = jsonObject.getString("use_history");
        if (StringUtil.isNotBlank(group)) {
            chatKeyWords.put("use_history",use_history);
        }
        JSONArray anticipation = jsonObject.getJSONArray("Anticipation");
        if (CollectionUtil.isNotEmpty(anticipation)){
            chatKeyWords.put("anticipation", anticipation);
        }
        JSONArray situationArray = new JSONArray();
        for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
            String key = entry.getKey();
            if (key.matches("Situation\\d+")) {
                JSONObject situation = jsonObject.getJSONObject(key);
                String rawData = situation.getString("data");
                if (!rawData.isEmpty()) {
                    JSONObject newSituation = new JSONObject();
                    try {
                        // 1. 去除方括号
                        String cleaned = rawData.substring(1, rawData.length() - 1);

                        // 2. 分割标题和选项
                        // 可能只有标题，因此判断是否存在splitIndex
                        int splitIndex = cleaned.indexOf('(');
                        if (splitIndex == -1) {
                            newSituation.put("title", cleaned);
                        } else {
                            String option = cleaned.substring(0, splitIndex);
                            String optionsStr = cleaned.substring(splitIndex + 1, cleaned.length() - 1); // 去掉末尾的)

                            // 3. 分割选项
                            List<String> options = Arrays.stream(optionsStr.split(","))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .collect(Collectors.toList());
                            newSituation.put("title", option);
                            newSituation.put("content", options);
                        }
                        newSituation.put("type", situation.getString("type"));
                        situationArray.add(newSituation);
                    } catch (Exception e) {
                        logger.error("RRobotChatbotSseStreamChatEndCallbackVega -> filterAndRewriteAttachments situation: {} ex", situation, e);
                    }
                }
            }
        }
        if (CollectionUtil.isNotEmpty(situationArray)) {
            chatKeyWords.put("situation", situationArray);
        }
        logger.info("RRobotChatbotSseStreamChatEndCallbackVega -> filterAndRewriteAttachments | chatKeyWords:{}", JSON.toJSONString(chatKeyWords));
    }


}
