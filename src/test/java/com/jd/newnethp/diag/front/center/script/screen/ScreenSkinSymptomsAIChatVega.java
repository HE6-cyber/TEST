package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.SearchTab;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataConfigClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataConfigValueClientDTO;
import com.jdh.nethp.doctor.base.client.param.mapdata.MapDataSearchInfoClientParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * @Classname ScreenSkinSymptomsAIChatVega
 * @Description 皮肤症状精细评估-AI聊天
 * @Date 2023/9/13 2:25 下午
 * @Created by xuheng
 */
public class ScreenSkinSymptomsAIChatVega extends SingletonScript {
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    private static Map<Integer, Integer> searchTabTypeMap = new HashMap();

    static {
        searchTabTypeMap.put(0, 1);
        searchTabTypeMap.put(1, 2);
        searchTabTypeMap.put(2, 3);
        searchTabTypeMap.put(3, 4);
    }

    private static Map<Integer, String> searchTabTitleMap = new HashMap();

    static {
        searchTabTitleMap.put(0, "请选择（单选）");
        searchTabTitleMap.put(1, "请选择（多选）");
        searchTabTitleMap.put(2, "请选择或输入");
        searchTabTitleMap.put(3, "请选择或输入");
    }

    private static Map<Long, Integer> sceneCodeMap = new HashMap();

    static {
        sceneCodeMap.put(140L, 158);
        //定向158
    }

    private static Map<Long, String> diseaseMap = new HashMap();

    static {
        diseaseMap.put(80093L, "痤疮");
        diseaseMap.put(79952L, "毛囊炎");
        diseaseMap.put(1221L, "带状疱疹");
        diseaseMap.put(79934L, "湿疹");
        diseaseMap.put(100514L, "银屑病");
    }

    private static List<Integer> doctorServiceBizSceneCode = new ArrayList<>(Arrays.asList(127, 128, 67, 318));

    @Override
    public Object run(Binding binding) {
        logger.info("ScreenSkinSymptomsAIChatVega-->inter");
        Map map = new HashMap();
        map.put("chatStatus", "ing");
        try {
            logger.info("ScreenSkinSymptomsAIChatVega#run binding={}", JsonUtil.toJSONString(binding));
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("ScreenSkinSymptomsAIChatVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            //注意该map后续会放到另一个map里，如果包含非基础类型，改变值有可能影响
            Map<String, Object> aiParamBody = new HashMap<>();
            aiParamBody.put("screenRecordId", screenItemInfo.getScreenRecordId());
            aiParamBody.put("pin", screenItemInfo.getPin());
            aiParamBody.put("version", 1);
            aiParamBody.put("scene", "skin");
            aiParamBody.put("sessionId", screenItemInfo.getSid());
            logger.info("ScreenSkinSymptomsAIChatVega#run screenItemInfo={}", JsonUtil.toJSONString(screenItemInfo));
            //根据参数中的pid，确定是不是要查询健康档案
            if (Objects.nonNull(screenItemInfo.getPid())) {
                try {
                    IntHosPatientInfoDTO patientDetailByPatientId = patientHealthRecordRpc.getPatientDetailByPatientId(screenItemInfo.getPid(), screenItemInfo.getPin());
                    if (patientDetailByPatientId != null) {
                        Integer sex = patientDetailByPatientId.getSex();
                        aiParamBody.put("age", patientDetailByPatientId.getAge());
                        aiParamBody.put("gender", Integer.valueOf(1).equals(sex) ? "男" : Integer.valueOf(2).equals(sex) ? "女" : "未知");
                    }
                } catch (Exception e) {
                    logger.error("ScreenSkinSymptomsAIChatVega#run getPatientDetailByPatientId is error", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENSYMPTOMSAICHATVEGA_ERROR, String.format("ScreenSkinSymptomsAIChatVega#run query patient error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                }
            }

            //从缓存中获取疾病、选择的图片、上传的图片
            String diseaseId = jimRedisService.get("chat_disease_" + screenItemInfo.getScreenRecordId());
            //设置疾病入参
            aiParamBody.put("diagnosis", diseaseMap.get(Long.parseLong(diseaseId)));
            aiParamBody.put("_type", 1);
            List<Map<String, Object>> aiParamChatMessage = new ArrayList<>();
            if (chatMessage == null) {
                Map<String, Object> chatImageParam = buildImageParam(screenItemInfo);
                if (chatImageParam != null) {
                    aiParamChatMessage.add(chatImageParam);
                }
            } else {
                //按照算法要求，转换消息内容为算法入参格式
                Map<String, Object> chatMessageParam = buildParamByChatMessage(chatMessage);
                if (chatMessageParam != null) {
                    aiParamChatMessage.add(chatMessageParam);
                }
            }
            aiParamBody.put("chatMessage", aiParamChatMessage);

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("scene", "algo-mm");
            jsonObject.put("chainName", "skin.post.analysis");
            jsonObject.put("body", aiParamBody);

            String jsonString = JsonUtil.toJSONString(jsonObject);
            //调用算法接口，获取返回信息
            Object aiResult = algorithmServiceRpc.inferByJsonString(jsonString);
            map.put("resultAddChat", MapUtils.EMPTY_MAP);
            if (Objects.nonNull(aiResult)) {
                logger.info("ScreenSkinSymptomsAIChatVega#run aiResult={}", JsonUtil.toJSONString(aiResult));
                List<Map> jsonObjects = JsonUtil.parseArray(JsonUtil.toJSONString(aiResult), Map.class);
                if (CollectionUtil.isNotEmpty(jsonObjects)) {
                    //默认取返回中的第一个数据，与算法约定好的
                    Map resultData = jsonObjects.stream().findFirst().orElse(new HashMap());
                    //解析算法结果，根据同前端约定的格式生成消息
                    Map map2 = buildChat(screenItemInfo, resultData);
                    map.put("resultAddChat", map2);
                    //如果没构造任何聊天信息则结束
                    if (MapUtils.isEmpty(map2)) {
                        map.put("chatStatus", "finish");
                    }
                    //如果已经有诊断结果则标记结束
                    if (Integer.valueOf(4).equals(resultData.get("_type"))) {
                        //注意数据顺序
                        List<Object> screenResults = new ArrayList<>();
                        try {
                            //设置是否首次评估
                            String selectImg = jimRedisService.get("chat_select_image_" + screenItemInfo.getScreenRecordId());
                            if (StringUtil.isNotBlank(selectImg)) {
                                JSONObject selectImgObj = JsonUtil.parseObject(selectImg);
                                if (selectImgObj.containsKey("diagSelectImgUrl")) {
                                    //0首次评估，不会追问，直接获取结果
                                    CompletableFuture<Object> firstImgAIDiagFuture = CompletableFuture.supplyAsync(() -> firstImgAIDiag(aiParamBody, selectImgObj.get("diagSelectImgUrl").toString()), threadPoolTaskExecutor);
                                    Object firstImgAIDiagResult = firstImgAIDiagFuture.get();
                                    if (Objects.nonNull(firstImgAIDiagResult)) {
                                        //第一个为首次评估的结果
                                        screenResults.add(firstImgAIDiagResult);
                                    }
                                }
                            }
                        } catch (Throwable e) {
                            logger.error("ScreenSkinSymptomsAIChatVega.firstImgAIDiagFuture is error", e);
                        }
                        //第二个为上传图片评估的结果
                        JSONObject template = (JSONObject) resultData.get("template");
                        template.put("oriUrl", jimRedisService.get("chat_image_" + screenItemInfo.getScreenRecordId()));
                        screenResults.add(template);
                        map.put("screenResult", JsonUtil.toJSONString(screenResults));
                        logger.info("ScreenSkinSymptomsAIChatVega#run screenResult={}", map.get("screenResult"));
                        map.put("chatStatus", "finish");
                    }
                }
            }
        } catch (Exception e) {
            logger.error("ScreenSkinSymptomsAIChatVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENSYMPTOMSAICHATVEGA_ERROR, String.format("ScreenSkinSymptomsAIChatVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private Object firstImgAIDiag(Map<String, Object> aiParamBody, String selectImg) {
        List<Map<String, Object>> selectImgChatMessage = new ArrayList<>();
        selectImgChatMessage.add(buildSelectImageParam(selectImg));
        Map<String, Object> selectImgAiParamBody = new HashMap<>();
        selectImgAiParamBody.putAll(aiParamBody);
        selectImgAiParamBody.put("_type", 0);
        selectImgAiParamBody.put("chatMessage", selectImgChatMessage);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene", "algo-mm");
        jsonObject.put("chainName", "skin.post.analysis");
        jsonObject.put("body", selectImgAiParamBody);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        //调用算法接口，获取返回信息
        Object aiResult = algorithmServiceRpc.inferByJsonString(jsonString);
        if (Objects.nonNull(aiResult)) {
            logger.info("ScreenSkinSymptomsAIChatVega#run firstImgAIDiag aiResult={}", JsonUtil.toJSONString(aiResult));
            List<Map> jsonObjects = JsonUtil.parseArray(JsonUtil.toJSONString(aiResult), Map.class);
            if (CollectionUtil.isNotEmpty(jsonObjects)) {
                //默认取返回中的第一个数据，与算法约定好的
                Map resultData = jsonObjects.stream().findFirst().orElse(new HashMap());
                if (Integer.valueOf(4).equals(resultData.get("_type"))) {
                    JSONObject template = (JSONObject) resultData.get("template");
                    template.put("oriUrl", selectImg);
                    logger.info("ScreenSkinSymptomsAIChatVega#run firstImgAIDiag result={}", JsonUtil.toJSONString(template));
                    return template;
                }
            }
        }
        return null;
    }


    private Map buildChat(ScreenItemInfo screenItemInfo, Map map) {
        if (MapUtils.isEmpty(map)) {
            return MapUtils.EMPTY_MAP;
        }
        Map resultAddChat = new HashMap();
        Object replyType = map.get("replyType");
        // 0/1分别表示同步和异步
        if (Integer.valueOf(0).equals(replyType)) {
            if (searchTabTypeMap.containsKey(map.get("_type"))) {
                Object template = map.get("template");
                JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(template));
                resultAddChat.put("msgType", "text");
                resultAddChat.put("type", map.get("type"));
                resultAddChat.put("text", jsonObject.get("ques"));
                resultAddChat.put("_type", map.get("_type"));
                resultAddChat.put("actionType", "selectQuestion");
                resultAddChat.put("options", jsonObject.get("options"));
                Integer type = searchTabTypeMap.get(map.get("_type"));
                String title = searchTabTitleMap.get(map.get("_type"));

                List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("options")), String.class);
                MapDataConfigClientDTO dto = new MapDataConfigClientDTO();
                dto.setType(title);
                dto.setTypeName(title);
                dto.setSelectType(type);
                List list = new ArrayList();
                for (String s : stringList) {
                    MapDataConfigValueClientDTO dto1 = new MapDataConfigValueClientDTO();
                    dto1.setCode(s);
                    dto1.setName(s);
                    dto1.setSort(0);
                    list.add(dto1);
                }
                dto.setConfigValue(list);
                dto.setSort(0);

                SearchTab searchTab = new SearchTab().build(dto);
                resultAddChat.put("searchTab", searchTab);
            } else if (Integer.valueOf(4).equals(map.get("_type"))) {
                logger.info("ScreenSkinSymptomsAIChatVega#run buildChat screenItemInfo={}", JsonUtil.toJSONString(screenItemInfo));
                logger.info("ScreenSkinSymptomsAIChatVega#run buildChat map={}", JsonUtil.toJSONString(map));

                resultAddChat.put("msgType", "template2");
                resultAddChat.put("type", map.get("type"));
                resultAddChat.put("nativeId", "00010194");
                resultAddChat.put("_type", map.get("_type"));
                //检测结果、提单卡片场景、是否评价
                Map map1 = new HashMap();
                map1.put("screenResult", true);
                Integer businessScene = sceneCodeMap.get(screenItemInfo.getScreenItemId());
                //默认161
                businessScene = businessScene == null ? 161 : businessScene;
                map1.put("businessScene", businessScene);//前端需要获取skuId呼起服务推荐卡片
                try {
                    //todo 查问诊单，如果是定向图文，则返回skuId，否则不返回skuId
                    if (StringUtil.isNotBlank(screenItemInfo.getRecordExtInfo())) {
                        JSONObject jsonObject = JsonUtil.parseObject(screenItemInfo.getRecordExtInfo());
                        logger.info("ScreenSkinSymptomsAIChatVega#run RecordExtInfo jsonObject={}", JsonUtil.toJSONString(jsonObject));
                        if (Objects.nonNull(jsonObject) && jsonObject.containsKey("url")) {
                            logger.info("ScreenSkinSymptomsAIChatVega#run RecordExtInfo jsonObject={}", JsonUtil.toJSONString(jsonObject));
                            String url = jsonObject.getString("url");
                            url = URLDecoder.decode(url, "UTF-8");
                            Map<String, String> paramsForUrl = HttpUtil.getParamsForUrl(url);
                            if (paramsForUrl.containsKey("diagId")) {
                                Long diagId = Long.parseLong(paramsForUrl.get("diagId"));
                                DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(screenItemInfo.getPin(), diagId);
                                logger.info("ScreenSkinSymptomsAIChatVega#run diagInfoDTO={}", JsonUtil.toJSONString(diagInfoDTO));
                                if (StringUtil.isNotBlank(diagInfoDTO.getInnerBusinessData()) && Objects.nonNull(diagInfoDTO.getReceptionSkuId())) {
                                    JSONObject diagInnerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData());
                                    //仅以下场景值支持定向提单：67、127、128、318
                                    if (diagInnerBusinessData.containsKey("businessScene") && doctorServiceBizSceneCode.contains((Integer) diagInnerBusinessData.get("businessScene"))) {
                                        map1.put("skuId", diagInfoDTO.getReceptionSkuId());
                                    }
                                }
                            }
                        }
                    }
                } catch (UnsupportedEncodingException e) {
                    logger.error("ScreenSkinSymptomsAIChatVega#run query diag error", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENSYMPTOMSAICHATVEGA_ERROR, String.format("ScreenSkinSymptomsAIChatVega query diag error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                    throw new BusinessException(BusinessErrorCode.SERVICE_CALL_ERROR);
                }
                Map evaluate = new HashMap();
                evaluate.put("title", "检测结果有帮助吗？");
                evaluate.put("desc", "AI只提供一般性信息，不能替代医生诊断和建议，如有健康问题请及时咨询医生，以确保您的健康和安全");
                map1.put("evaluate", evaluate);
                resultAddChat.put("templateData", map1);
            } else if (Integer.valueOf(5).equals(map.get("_type"))) {
                Object template = map.get("template");
                JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(template));
                resultAddChat.put("msgType", "text");
                resultAddChat.put("text", jsonObject.get("ques"));
                resultAddChat.put("type", map.get("type"));
                resultAddChat.put("_type", map.get("_type"));
                resultAddChat.put("tempShowInput", true);

            }
        }
        return resultAddChat;
    }

    private Map<String, Object> buildImageParam(ScreenItemInfo param1) {
        if (param1 == null) {
            return null;
        }
        String s = jimRedisService.get("chat_image_" + param1.getScreenRecordId());
        if (StringUtil.isBlank(s)) {
            return null;
        }
        Map<String, Object> chatMessageParam = new HashMap<>();
        chatMessageParam.put("orderNumber", System.currentTimeMillis());
        chatMessageParam.put("from", "patient");//patient/doctor/ai
        chatMessageParam.put("to", "ai");//patient/doctor/ai
        chatMessageParam.put("type", "image");// text/image/video/audio/template分别表示文本/图片/视频/音频/特殊问题
        chatMessageParam.put("content", s);// text时为患者输入的文本，image时为患者上传的图片链接，template时非必传
        return chatMessageParam;
    }

    private Map<String, Object> buildSelectImageParam(String selectImgUrl) {
        Map<String, Object> chatMessageParam = new HashMap<>();
        chatMessageParam.put("orderNumber", System.currentTimeMillis());
        chatMessageParam.put("from", "patient");//patient/doctor/ai
        chatMessageParam.put("to", "ai");//patient/doctor/ai
        chatMessageParam.put("type", "image");// text/image/video/audio/template分别表示文本/图片/视频/音频/特殊问题
        chatMessageParam.put("content", selectImgUrl);// text时为患者输入的文本，image时为患者上传的图片链接，template时非必传
        return chatMessageParam;
    }

    private Map<String, Object> buildParamByChatMessage(CommonChatMessage chatMessage) {
        if (chatMessage == null) {
            return null;
        }
        Map<String, Object> chatMessageParam = new HashMap<>();
        chatMessageParam.put("orderNumber", System.currentTimeMillis());
        chatMessageParam.put("from", "patient");//patient/doctor/ai
        chatMessageParam.put("to", "ai");//patient/doctor/ai
        chatMessageParam.put("type", chatMessage.getBody().getType());// text/image/video/audio/template分别表示文本/图片/视频/音频/特殊问题
        String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
        JSONObject jsonObject = new JSONObject();
        if (StringUtil.isNotBlank(customJsonData1)) {
            jsonObject = JsonUtil.parseObject(customJsonData1);
        }
        String inputContent = jsonObject.getString("inputValue");
        String content = chatMessage.getBody().getContent();
        String url = chatMessage.getBody().getUrl();
        chatMessageParam.put("content", StringUtil.isNotBlank(inputContent) ? inputContent : StringUtil.isNotBlank(content) ? content : url);// text时为患者输入的文本，image时为患者上传的图片链接，template时非必传
        if (chatMessage != null) {
            Map<String, Object> template = new HashMap<>();
            CommonChatMessage chatMsgByMid = getChatMsgByMid(chatMessage);
            Object type = JsonUtil.parseObject(chatMsgByMid.getBody().getChatinfo().getCustomJsonData()).get("_type");

            chatMessageParam.put("_type", type);// 0/1/2/3/4分别表示单选/多选/单选+输入/多选+输入/诊断推荐
            boolean b = searchTabTypeMap.containsKey(type);
            if (b) {
                chatMessageParam.put("content", inputContent);
            }
            if (chatMsgByMid != null) {
                template.put("ques", chatMsgByMid.getBody().getContent());
                String customJsonData = chatMsgByMid.getBody().getChatinfo().getCustomJsonData();
                if (StringUtil.isNotBlank(customJsonData)) {
                    JSONObject jsonObject1 = JsonUtil.parseObject(customJsonData);
                    if (Objects.nonNull(jsonObject1.get("type"))) {
                        chatMessageParam.put("type", jsonObject1.get("type"));// text/image/video/audio/template分别表示文本/图片/视频/音频/特殊问题
                    }
                    template.put("options", jsonObject1.get("options"));
                    Object searchTab = jsonObject.get("searchTab");
                    if (Objects.nonNull(searchTab)) {
                        SearchTab tab = JsonUtil.parseObject(JsonUtil.toJSONString(searchTab), SearchTab.class);
                        List<MapDataSearchInfoClientParam> list = SearchTab.toMapDataSearchInfoClientParamList(Arrays.asList(tab));
                        if (CollectionUtil.isNotEmpty(list)) {
                            MapDataSearchInfoClientParam infoClientParam = list.stream().findFirst().orElse(new MapDataSearchInfoClientParam());
                            List<String> selectValues = infoClientParam.getSelectValues();
                            if (CollectionUtil.isNotEmpty(selectValues)) {
                                template.put("_options", selectValues);
                            }
                        }
                    }
                }
                chatMessageParam.put("template", template);
            }
        }
        return chatMessageParam;
    }

    private CommonChatMessage getChatMsgByMid(CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        Long questionMid = JsonUtil.parseObject(customJsonData).getLong("mid");
        String sid = chatMessage.getGid() != null ? chatMessage.getGid() : chatMessage.getBody().getChatinfo().getSid();
        QueryChatParam param = new QueryChatParam();
        param.setAppId(chatMessage.getFrom().getApp());
        param.setSid(sid);
        param.setMid(questionMid);
        param.setPin(chatMessage.getFrom().getPin());
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(param);

        return commonChatMessage;
    }
}
