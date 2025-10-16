package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.RecommendDoctorServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.b2c.export.dto.address.AddressInfoDTO;
import com.jdh.user.front.jsf.export.dto.DoctorListResultDTO;
import com.jdh.user.front.jsf.export.dto.GetDoctorListBySearchParamDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 构建推荐物料
 * @date 2024/10/17 21:09
 */
class Robot4BuildRecommendMaterial2Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private FassExecuteService fassExecuteService;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private ScreenItemInfoCacheService itemInfoCacheService;
    @Autowired
    private AddressInfoExportRpc addressInfoExportRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;
    @Autowired
    private RecommendDoctorServiceRpc recommendDoctorServiceRpc;
    private static Map<String, List<Long>> intentItemIds = new HashMap();

    static {
        intentItemIds.put("additional_information", Arrays.asList(144L, 159L, 160L));
    }

    @Override
    public Object run(Binding binding) {
        logger.info("Robot4BuildRecommendMaterial2Vega -> run:{}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();

        if (!binding.hasVariable("streamChatFinish")) {
            logger.error("Robot4BuildRecommendMaterial2Vega streamChatFinish is null");
            throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
        }
        String streamChatFinish = (String) binding.getVariable("streamChatFinish");

        if (!binding.hasVariable("screenItemInfo")) {
            logger.error("Robot4BuildRecommendMaterial2Vega screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> internalParams = new HashMap<>();
        if (binding.hasVariable("internalParams")) {
            internalParams.putAll((Map<String, Object>) binding.getVariable("internalParams"));
        }
        ChatbotStreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
        }

        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");

        final List<JSONObject> list = buildRecommendForChat(streamChatFinish, screenItemInfo, listener, internalParams);

        map.put("recommend", list);
        return map;
    }

    private static final List<String> whiteAttachmentType = Arrays.asList("card_chief", "additional_information", "guess_trace_ask");

    private List<JSONObject> buildRecommendForChat(String streamChatId, ScreenItemInfo screenItemInfo, ChatbotStreamEventSourceListener listener, Map<String, Object> internalParams) {
        String attachmentRedisKey = RobotRedisKeyUtil.getCurrentStreamChatAttachmentRedisKey(streamChatId);
        List<JSONObject> result = new ArrayList<>();
        try {
            if (!jimRedisService.exsits(attachmentRedisKey)) {
                return result;
            }
            List<String> attachments = jimRedisService.lRange(attachmentRedisKey, 0L, -1L);
            logger.info("Robot4BuildRecommendMaterial2Vega buildRecommendForChat -> attachments:{}", JSON.toJSONString(attachments));
            if (CollectionUtil.isEmpty(attachments)) {
                return result;
            }
            List<ChatModelStreamingResponse.Attachment> attachmentList = new ArrayList<>();
            for (String attachmentStr : attachments) {
                ChatModelStreamingResponse.Attachment attachment = JSON.parseObject(attachmentStr, ChatModelStreamingResponse.Attachment.class);
                if (!whiteAttachmentType.contains(attachment.getType())) {
                    continue;
                }
                attachmentList.add(attachment);
            }

            logger.info("Robot4BuildRecommendMaterial2Vega buildRecommendForChat -> attachments | 过滤前:{}", JSON.toJSONString(attachmentList));
            Map<String, Object> chatKeyWords = new HashMap<>();
            attachmentList = filterAndRewriteAttachments(attachmentList, screenItemInfo, chatKeyWords);
            logger.info("Robot4BuildRecommendMaterial2Vega buildRecommendForChat -> attachments | 过滤后:{}", JSON.toJSONString(attachmentList));
            if (MapUtils.isNotEmpty(internalParams) && internalParams.containsKey("bizCode") && internalParams.containsKey("node")) {
                if (ChatbotBizCodeEnum.SYMPTOM_CONSULT.getCode().equals(internalParams.get("bizCode").toString())) {
                    if ("addInformation".equals(internalParams.get("node").toString())) {
                        JSONObject resultAddChat = executeRecommendDoctor(chatKeyWords, screenItemInfo);
                        if (Objects.nonNull(resultAddChat)) {
                            JSONObject dataObj = resultAddChat.getJSONObject("data");
                            String recordPatientSelectKey = RobotRedisKeyUtil.getPatientSelectCacheKey(screenItemInfo.getPin(), screenItemInfo.getScreenItemId(), screenItemInfo.getScreenRecordId());
                            String patientId = jimRedisService.get(recordPatientSelectKey);
                            if (StringUtil.isNotEmpty(patientId)) {
                                dataObj.put("patientId", Long.parseLong(patientId));
                                dataObj.put("canSubmitOrder", true);
                                dataObj.put("businessScene", 209);
                                dataObj.put("nativeId", "00010254");
                                if (chatKeyWords.containsKey("chief_complaint")) {
                                    String chiefComplaint = chatKeyWords.get("chief_complaint").toString();
                                    if (StringUtil.isNotEmpty(chiefComplaint)) {
                                        dataObj.put("diseaseDesc", chatKeyWords.get("chief_complaint"));
                                    }
                                }
                                String msgUrlCacheKey = RobotRedisKeyUtil.getAddInfoMsgImgUrlCacheKey(screenItemInfo.getPin(), screenItemInfo.getScreenRecordId(), streamChatId);
                                logger.info("Robot4BuildRecommendMaterial2Vega -> buildRecommendResultChat，msgUrlCacheKey：{}", msgUrlCacheKey);
                                String addInfoPic = jimRedisService.get(msgUrlCacheKey);
                                if (StringUtil.isNotEmpty(addInfoPic)) {
                                    dataObj.put("diseasePicInfo", JsonUtil.parseArray(addInfoPic, String.class));
                                }
                                dataObj.put("scene", 67);
                            }
                            result.add(resultAddChat);
                        }
                    }
                    return result;
                }
            }
            for (ChatModelStreamingResponse.Attachment attachment : attachmentList) {
                try {
                    JSONObject jsonObject = buildRecommendResultChat(attachment, screenItemInfo, streamChatId, chatKeyWords, listener);
                    if (jsonObject != null && !jsonObject.isEmpty()) {
                        result.add(jsonObject);
                    }
                } catch (Throwable throwable) {
                    logger.error("Robot4BuildRecommendMaterial2Vega -> buildRecommendResultChat |attachment:{}, error:{},", attachment, throwable);
                }
            }

            logger.info("Robot4BuildRecommendMaterial2Vega -> buildRecommendForChat | result:{}", JSON.toJSONString(result));
            if (CollectionUtil.isEmpty(result)) {
                return result;
            }

            //如果有推荐医生卡片，将猜你追问移除
            boolean hasRecommendDoctorCard = false;
            for (JSONObject jsonObject : result) {
                final String code = jsonObject.getString("code");
                if (Objects.equals("RecommendDoctorCard", code) || Objects.equals("symptomConsult_patientSelect", code)) {
                    hasRecommendDoctorCard = true;
                }
            }
            if (hasRecommendDoctorCard) {
                List<JSONObject> newResult = new ArrayList<>();
                for (JSONObject jsonObject : result) {
                    final String code = jsonObject.getString("code");
                    if (Objects.equals("guessTrackAsk", code)) {
                        continue;
                    }
                    newResult.add(jsonObject);
                }
                return newResult;
            }

        } catch (Throwable e) {
            logger.error("Robot4BuildRecommendMaterial2Vega->buildRecommendForChat,error", e);
            Profiler.businessAlarm("UMPCUSTOM_Robot4BuildRecommendMaterial2Vega_BUILDRECOMMENDFORCHAT_ERROR", String.format("Robot4BuildRecommendMaterial2Vega buildRecommendForChat error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return result;
    }


    private List<ChatModelStreamingResponse.Attachment> filterAndRewriteAttachments(List<ChatModelStreamingResponse.Attachment> attachmentList, ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords) {
        List<ChatModelStreamingResponse.Attachment> result = new ArrayList<>();

        String newIntent = "";
        final Map<String, ChatModelStreamingResponse.Attachment> attachmentMap = attachmentList.stream().collect(Collectors.toMap(ChatModelStreamingResponse.Attachment::getType, Function.identity()));

        if (attachmentMap.containsKey("card_chief")) {
            ChatModelStreamingResponse.Attachment card_chiefs = attachmentMap.get("card_chief");
            attachmentList = attachmentList.stream().filter(x -> !Objects.equals(x.getType(), "card_chief")).collect(Collectors.toList());

            List<ChatModelStreamingResponse.Attachment> cardChiefList = new ArrayList<>();
            JSONObject jsonObject = (JSONObject) JSON.parseArray(card_chiefs.getContent()).get(0);
            //提取关键词
            extractedKeywords(chatKeyWords, jsonObject, screenItemInfo);

            //重写意图
            final String intent = (String) jsonObject.getJSONArray("intent").get(0);
            String subcommand = jsonObject.getString("subcommand");
            //重写意图，结构打平
            newIntent = screenItemInfo.getScreenItemId() + "_" + intent + "_" + subcommand;
            card_chiefs.setType(newIntent);
            cardChiefList.add(card_chiefs);

            attachmentList.addAll(cardChiefList);
        }
        result.addAll(attachmentList);
        return result;
    }

    private void extractedKeywords(Map<String, Object> chatKeyWords, JSONObject jsonObject, ScreenItemInfo screenItemInfo) {
        if (jsonObject.containsKey("area")) {
            final JSONArray area = jsonObject.getJSONArray("area");
            if (CollectionUtil.isNotEmpty(area)) {
                chatKeyWords.put("area", area.get(0));
            }
        }
        if (jsonObject.containsKey("hospital")) {
            final JSONArray hospital = jsonObject.getJSONArray("hospital");
            if (CollectionUtil.isNotEmpty(hospital)) {
                chatKeyWords.put("hospital", hospital.get(0));
            }
        }
        if (jsonObject.containsKey("department")) {
            final JSONArray department = jsonObject.getJSONArray("department");
            if (CollectionUtil.isNotEmpty(department)) {
                chatKeyWords.put("department", department.get(0));
            }
        }
        if (jsonObject.containsKey("doctor")) {
            final JSONArray doctor = jsonObject.getJSONArray("doctor");
            if (CollectionUtil.isNotEmpty(doctor)) {
                chatKeyWords.put("doctor", doctor.get(0));
            }
        }
        if (jsonObject.containsKey("chief_complaint")) {
            final JSONArray chiefComplaint = jsonObject.getJSONArray("chief_complaint");
            if (CollectionUtil.isNotEmpty(chiefComplaint)) {
                chatKeyWords.put("chief_complaint", chiefComplaint.get(0));
            }
        }
        //兜底取用户默认收货地址
//        if (MapUtils.isNotEmpty(chatKeyWords) && !chatKeyWords.containsKey("area")) {
//            final String address = queryUserDefaultAddress(screenItemInfo.getPin());
//            chatKeyWords.put("area", address);
//        }

        logger.info("Robot4BuildRecommendMaterial2Vega -> filterAndRewriteAttachments | chatKeyWords:{}", JSON.toJSONString(chatKeyWords));
    }

    private JSONObject buildRecommendResultChat(ChatModelStreamingResponse.Attachment attachment, ScreenItemInfo screenItemInfo, String streamChatId, Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        JSONObject resultAddChat = new JSONObject();
        try {
            final JSONArray parseArray = JSON.parseArray(attachment.getContent());
            final JSONObject jsonObject = (JSONObject) parseArray.get(0);
            logger.info("Robot4BuildRecommendMaterial2Vega -> buildRecommendResultChat, attachmentType:{},jsonObject:{}", attachment.getType(), JSON.toJSONString(jsonObject));
            logger.info("Robot4BuildRecommendMaterial2Vega buildRecommendResultChat pin:{},text:{}", screenItemInfo.getPin(), listener.getParam().getQuery().getContent());
            switch (attachment.getType()) {
                case "165_symptom_consult_问诊咨询-症状":
                case "165_symptom_consult_问诊咨询-疾病":
                case "165_report_parse_报告解读":
                    break;
                case "165_manual_service_真人卡片-医生":
                    logger.info("Robot4BuildRecommendMaterial2Vega buildRecommendResultChat type:{}", attachment.getType());
                    listener.onLLmTextEvent("\n请问您要为哪位患者咨询，正确的患者信息能帮助医生为您提供更有效的建议：");
                    resultAddChat.put("code", "symptomConsult_patientSelect");
                    Map<String, Object> bizData = new HashMap<>();
                    bizData.put("bizCode", "symptomConsult");
                    bizData.put("node", "patientSelect");
                    String userQuery = listener.getParam().getQuery().getContent();
                    bizData.put("chiefComplaint", userQuery);
                    if (chatKeyWords.containsKey("chief_complaint")) {
                        String chiefComplaint = chatKeyWords.get("chief_complaint").toString();
                        if (StringUtil.isNotEmpty(chiefComplaint)) {
                            bizData.put("chiefComplaint", chiefComplaint);
                        }
                    }
                    resultAddChat.put("customBiz", bizData);
                    resultAddChat.put("position", "list");
                    resultAddChat.put("lastEnd", true);
                    //异步调用山河，构造补充信息卡片并缓存，在医生卡片处展示猜你追问时使用
                    CompletableFuture.runAsync(() -> {
                        ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
                        completionsRequest.setAppId(145L);
                        completionsRequest.setAppToken("FED56E721C6CE40ACF314A482E1CB4DE");
                        completionsRequest.setQuery(userQuery);
                        ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
                        if (Objects.nonNull(shanHeLlmCompletionsDto) && CollectionUtil.isNotEmpty(shanHeLlmCompletionsDto.getChoices())) {
                            if (Objects.nonNull(shanHeLlmCompletionsDto.getChoices().get(0).getMessage())) {
                                String content = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                                if (StringUtil.isNotEmpty(content)) {
                                    String selfCheckAppendInfoTextKey = RobotRedisKeyUtil.getSelfCheckAppendTextKey(screenItemInfo.getPin(), screenItemInfo.getScreenItemId(), screenItemInfo.getScreenRecordId());
                                    jimRedisService.setEx(selfCheckAppendInfoTextKey, content, 5, TimeUnit.MINUTES);
                                }
                            }
                        }
                    }, streamChatThreadPoolTaskExecutor).exceptionally(e -> {
                        logger.error("Robot4BuildRecommendMaterial2Vega buildRecommendResultChat error", e);
                        return null;
                    });
                    logger.info("Robot4BuildRecommendMaterial2Vega buildRecommendResultChat resultAddChat:{}", resultAddChat.toJSONString());
                    break;
                case "165_diagnosis_assistant_导诊":
                    resultAddChat = executeRecommendDoctor(chatKeyWords, screenItemInfo);
                    if (Objects.isNull(resultAddChat)) {
                        listener.onLLmTextEvent("抱歉，未能找到相关医生。您可以告诉我您哪里不舒服，我将为您推荐最合适的医生。");
                    } else {
                        listener.onLLmTextEvent("根据您的问题，为您找到以下医生：");
                    }
                    break;
                case "165_manual_service_真人卡片-药师":
                case "165_manual_service_真人卡片-营养师":
                case "165_manual_service_真人卡片-人工":
                case "165_manual_service_真人卡片-客服":
                    String chiefComplaint = "";
                    if (chatKeyWords.containsKey("chief_complaint")) {
                        chiefComplaint = (String) chatKeyWords.get("chief_complaint");
                    }
                    executeCardType(screenItemInfo, streamChatId, jsonObject, chiefComplaint, resultAddChat);
                    break;
                case "guess_trace_ask":
                    if (!jsonObject.containsKey("questions")) {
                        break;
                    }
                    List<String> quesList = JsonUtil.parseArray(jsonObject.getString("questions"), String.class);
                    if (CollectionUtil.isEmpty(quesList)) {
                        break;
                    }
                    List<Map<String, Object>> traceQues = new ArrayList<>();
                    for (String ques : quesList) {
                        Map<String, Object> quesObj = new HashMap<>();
                        quesObj.put("text", ques);
                        quesObj.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/260485/10/24509/2727/67be8d51F7e5b43fe/175b43841f31b32b.png");
                        traceQues.add(quesObj);
                    }
                    JSONObject dataObj = new JSONObject();
                    dataObj.put("title", "您还可以这样问");
                    dataObj.put("list", traceQues);
                    resultAddChat.put("code", "guessTrackAsk");
                    resultAddChat.put("position", "suffix");
                    resultAddChat.put("data", dataObj);
                    resultAddChat.put("lastEnd", true);
                    break;
                case "additional_information":
                    break;
                default:
                    logger.error("Robot4BuildRecommendMaterial2Vega -> buildRecommendResultChat | 不支持推荐此类型卡片 card:{}", JSON.toJSONString(attachment));
            }

        } catch (Throwable throwable) {
            logger.error("Robot4BuildRecommendMaterial2Vega -> buildRecommendResultChat | error", throwable);
            throw throwable;
        }
        logger.info("Robot4BuildRecommendMaterial2Vega -> buildRecommendResultChat | attachmentType:{},resultAddChat:{}", attachment.getType(), JSON.toJSONString(resultAddChat));
        return resultAddChat;
    }

    private JSONObject executeRecommendDoctor(Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo) {
        JSONObject resultAddChat = new JSONObject();
        StringBuilder stringBuilder = new StringBuilder();
        String querySentence;

        if (chatKeyWords.containsKey("area")) {
            stringBuilder.append((chatKeyWords.get("area")));
            stringBuilder.append(" ");
        }
        if (chatKeyWords.containsKey("hospital")) {
            stringBuilder.append((chatKeyWords.get("hospital")));
            stringBuilder.append(" ");
        }
        if (chatKeyWords.containsKey("department")) {
            stringBuilder.append((chatKeyWords.get("department")));
            stringBuilder.append(" ");
        }else{
            stringBuilder.append("全科");
            stringBuilder.append(" ");
        }
        if (chatKeyWords.containsKey("doctor")) {
            stringBuilder.append((chatKeyWords.get("doctor")));
            stringBuilder.append(" ");
        }
        querySentence = stringBuilder.toString();
        logger.info("Robot4BuildRecommendMaterial2Vega ->  | querySentence:{}", querySentence);
        //搜索条件为空
        if (StringUtil.isBlank(querySentence)) {
            return null;
        }
        querySentence = querySentence.trim();
        GetDoctorListBySearchParamDTO paramDTO = new GetDoctorListBySearchParamDTO();
        paramDTO.setTenantId("JD8888");
        paramDTO.setUserPin(screenItemInfo.getPin());
        paramDTO.setSci("SearchDoctorList");
        paramDTO.setQuerySentence(querySentence);
        paramDTO.setPageIndex(1);
        paramDTO.setPageSize(10);
        paramDTO.setSortItem(1);
        paramDTO.setPageId("digitalHuman");
        Map<String, Object> keyWords = new HashMap<>();
        keyWords.put("querySentence", querySentence);
        keyWords.put("tenantId", "JD8888");
        keyWords.put("sortItem", "1");
        keyWords.put("doctorServiceTypeIds", Arrays.asList(1, 1009));

        paramDTO.setKeyWords(keyWords);

        final DoctorListResultDTO resultDTO = recommendDoctorServiceRpc.getDoctorListForAIDoctor(paramDTO);
        if (resultDTO == null) {
            return null;
        }
        if (CollectionUtil.isEmpty(resultDTO.getDoctorList())) {
            return null;
        }

        //出推荐医生卡片
        JSONObject data = new JSONObject();
        data.put("pageId", "digitalHuman");
        data.put("pageIndex", 1);
        data.put("pageSize", 2);
        data.put("nativeId", "00010255");

        JSONObject keywords = new JSONObject();
        keywords.put("querySentence", querySentence);
        keywords.put("tenantId", "JD8888");
        //1-综合排序 3-好评排序 5-接诊时效排序
        keywords.put("sortItem", 1);
        keywords.put("doctorServiceTypeIds", Arrays.asList(1, 1009));

        data.put("keyWords", keywords);

        resultAddChat.put("code", "RecommendDoctorCard");
        resultAddChat.put("data", data);
        resultAddChat.put("position", "list");
        return resultAddChat;
    }

    private void executeCardType(ScreenItemInfo screenItemInfo, String streamChatId, JSONObject attachmentItem, String chiefComplaint, JSONObject resultAddChat) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("streamChatId", streamChatId);
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("attachmentItem", attachmentItem);
        checkParam.put("chiefComplaint", chiefComplaint);
        final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotManualIntentMaterialVega"));
        if (MapUtils.isNotEmpty(resMap)) {
            resultAddChat.put("data", resMap);
            resultAddChat.put("position", "list");
            resultAddChat.put("code", "RealRoleCard");
        }
    }

    private static final String defaultAddInformation = "[{\"value\":[\"轻度\",\"中度\",\"重度\",\"不清楚\"],\"key\":\"严重程度\"},{\"value\":[\"高血压\",\"糖尿病\",\"慢性胃炎\",\"鼻炎\",\"关节炎\",\"都没有\"],\"key\":\"既往病史\"},{\"value\":[\"青霉素类\",\"磺胺类\",\"头孢类\",\"糖皮质激素类\",\"都没有\"],\"key\":\"药物过敏\"}]";
    private static final Map<String, Integer> Single_Multi_Map = new HashMap<>();

    static {
        Single_Multi_Map.put("严重程度", 1);
        Single_Multi_Map.put("既往病史", 2);
        Single_Multi_Map.put("药物过敏", 2);
        Single_Multi_Map.put("持续时间", 1);
        Single_Multi_Map.put("具体症状", 2);
        Single_Multi_Map.put("伴随症状", 2);
        Single_Multi_Map.put("症状图片", 3);
        Single_Multi_Map.put("症状部位", 2);
        Single_Multi_Map.put("可能诱因", 2);
    }

    private JSONObject buildAdditionInformationCard(String llm_result, ScreenItemInfo screenItemInfo) {
        List<JSONObject> array;
        try {
            array = JSON.parseArray(llm_result, JSONObject.class);
        } catch (Throwable throwable) {
            logger.error("Robot4BuildRecommendMaterial2Vega -> buildAdditionInformationCard | throwable", throwable);
            array = JSON.parseArray(defaultAddInformation, JSONObject.class);
        }

        JSONObject jsonObject1 = buildChat(array);
        jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject1.put("chatbotMsg", true);
        logger.info("Robot4BuildRecommendMaterial2Vega -> buildAdditionInformationCard | jsonObject1:{}", jsonObject1.toJSONString());
        return jsonObject1;
    }

    private JSONObject buildSelfCheckAppendInfoCard(JSONObject contentObj, ScreenItemInfo itemInfo) {
        String llm_result = contentObj.getString("llm_result");
        if (StringUtil.isBlank(llm_result)) {
            return null;
        }
        if (!intentItemIds.containsKey("additional_information") || !intentItemIds.get("additional_information").contains(itemInfo.getScreenItemId())) {
            return null;
        }
        llm_result = llm_result.replace("```", "").replace("json", "").replace("\n", "").replace(" ", "");
        logger.info("Robot4BuildRecommendMaterial2Vega -> buildRecommendResultChat | 替换后的llm_result:{}", llm_result);
        return buildAdditionInformationCard(llm_result, itemInfo);
    }

    private JSONObject buildChat(List<JSONObject> array) {
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010208");
        resultAddChat.put("templateData", buildTemplateData(array));
        return resultAddChat;
    }

    private Object buildTemplateData(List<JSONObject> array) {
        Map templateData = new HashMap();
        List<Object> content = new ArrayList<>();
        JSONObject imgObj = null;

        for (JSONObject jsonObject : array) {
            final String key = jsonObject.getString("key");
            final JSONArray value = jsonObject.getJSONArray("value");

            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("title", key);

            JSONObject jsonObjectC1 = new JSONObject();
            jsonObjectC1.put("type", Single_Multi_Map.get(key));
            jsonObject1.put("content", jsonObjectC1);
            if (Single_Multi_Map.get(key) == 3) {
                imgObj = jsonObject1;
            } else {
                List<JSONObject> val = new ArrayList<>();
                final List<String> strings = JSON.parseArray(JSON.toJSONString(value), String.class);
                for (String string : strings) {
                    final JSONObject jsonObject2 = new JSONObject();
                    jsonObject2.put("t", string);
                    if (Objects.equals("都没有", string)) {
                        jsonObject2.put("ex", true);
                    }
                    val.add(jsonObject2);
                }
                jsonObjectC1.put("values", val);
                content.add(jsonObject1);
            }
        }
        if (Objects.nonNull(imgObj)) content.add(imgObj);
        Map header = new HashMap();
        header.put("title", "病情补充");
        header.put("subTitle", "补充更多病情信息，以获取更准确的健康建议");
        templateData.put(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode(), 2);
        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }

    private String queryUserDefaultAddress(String userPin) {
        logger.info("Robot4BuildRecommendMaterial2Vega -> queryUserDefaultAddress userPin={}", userPin);
        List<AddressInfoDTO> addressInfoDTOS = addressInfoExportRpc.queryAddressList(userPin);
        logger.info("Robot4BuildRecommendMaterial2Vega -> queryUserDefaultAddress addressInfoDTOS={}", JSON.toJSONString(addressInfoDTOS));
        List<String> areaList = Arrays.asList("北京", "上海", "重庆", "天津");
        for (AddressInfoDTO addressInfoDTO : addressInfoDTOS) {
            if (addressInfoDTO.isAddressDefault()) {
                String cityName = addressInfoDTO.getCityName();
                String provinceName = addressInfoDTO.getProvinceName();
                if (areaList.contains(provinceName)) {
                    return provinceName;
                }
                return cityName;
            }
        }
        return "";
    }

}
