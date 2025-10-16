package com.jd.newnethp.diag.front.center.script.screen;

import cn.hutool.core.map.MapUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPObject;
import com.google.common.collect.Maps;
import com.jd.health.scale.export.dto.QuestionInfoDTO;
import com.jd.health.scale.export.dto.QuestionOptionDTO;
import com.jd.health.scale.export.dto.ScaleInfoDTO;
import com.jd.health.scale.export.param.ScaleInfoParam;
import com.jd.health.scale.export.param.TenantParam;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.medicine.product.export.param.DpgDetailInfoQueryParam;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.impl.DiagDetailInfoRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.PharmacistIntelligentClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenChatManageService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.DrugInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.diag.client.pharmacistintelligentanster.dto.DrugScaleInfoDTO;
import com.jdh.nethp.doctor.diag.client.pharmacistintelligentanster.param.QueryDrugParam;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 联合用药-按钮点击
 */

public class RobotPharmacistCombinationMedicationVega extends SingletonScript {

    private static final String SCALE_TENANT_ID="770715bcf74a46f6a77b34470a659ba3";

    private static final String SCALE_APP_ID = "jd-health-scale";
    /**
     * 信息采集卡卡片-前置文案
     */
    private static final String INFORMATION_COLLECTION_CARD_TEXT="为了用药安全,需要简单了解下您的情况,为您推荐合适的联合用药。";
    /***
     * 用户点击按钮或者猜你想问，过信息采集卡提交后的联合用药按钮前置文案
     */
    private static final String INFORMATION_JOIN_CARD_TEXT="好的，感谢您的配合，小方已了解到您的情况啦,下面为您推荐合适的联合用药方案。";
    /***
     * 用户点击按钮或者猜你想问，不经过信息采集卡的文案
     */
    private static final String NO_INFORMATION_JOIN_CARD_TEXT = "好的，为您推荐由专业药师精选的联合用药搭配方案，请根据自身情况选购。";

    /**
     * 信息采集卡提交后，没有构建出联合用药卡的默认
     */
    private static final String NO_INFORMATION_JOIN_CARD_DEFAULT_TEXT = "信息采集已提交，但由于系统问题导致无法推出联合用药时，推出兜底文案：暂无法推出联合用药，请重试。";

    private static final String DD_FIRST_MSG="加速思考中，请稍等哦";
    /**
     * 量表
     */
    @Autowired
    private ScaleExportServiceRpc scaleExportServiceRpc;

    @Autowired
    private JimRedisService jimRedisService;
    /**
     * 联合用药套组
     */
    @Autowired
    private SkuStockServiceRpc skuStockServiceRpc;
    /**
     * 试金石
     */
    @Autowired
    private GrayscaleService grayscaleService;
    /**
     * 实时缓存
     */
    @Resource
    private ScreenChatManageService screenChatManageService;

    @Autowired
    private DrugInfoCacheService drugInfoCacheService;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private PharmacistIntelligentClientRpc pharmacistIntelligentClientRpc;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private DiagDetailInfoRpcImpl diagDetailInfoRpc;

    /**
     * 如果是用户主动点击按钮 || 点击联合用药的猜你想问-- 需要走信息采集开关，然后联合用药推荐
     * 1: 如果不符合信息采集卡，则直接推联合用药
     * 2:
     * 如果是联合用药意图： 直接推联合用药
     *
     *
     *
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("RobotPharmacistCombinationMedicationVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish",false);

        // 是不是联合用药意图
        boolean isCombinationMedicationIntent = false;
        if (binding.hasVariable("isCombinationMedicationIntent")) {
            isCombinationMedicationIntent = (boolean) binding.getVariable("isCombinationMedicationIntent");
        }
        //消息体
        CommonChatMessage chatMessage =null;
        if (binding.hasVariable("chatMessage")) {
            chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        }
        if (!isCombinationMedicationIntent && Objects.isNull(chatMessage)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (!binding.hasVariable("screenItemInfo")) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String streamChatId = null;
        if (binding.hasVariable("streamChatId")) {
            streamChatId = binding.getVariable("streamChatId").toString();
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        try {
            String userPin = screenItemInfo.getPin();
            String bizCode = null;
            String drugGenericName = null;
            String round = null;
            String bizData = null;

            String customJsonDataJsonStr = chatMessage.getBody().getChatinfo().getCustomJsonData();
            JSONObject customJsonDataJson = new JSONObject();
            if (StringUtil.isNotBlank(customJsonDataJsonStr)){
                customJsonDataJson = JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData());
                bizCode = customJsonDataJson.getString("bizCode");
                round = customJsonDataJson.getString("round");
                bizData = customJsonDataJson.getString("bizData");
                logger.info("RobotPharmacistCombinationMedicationVega.run.customJsonDataJson ==>bizCode={},round={},bizData={}",bizCode,round,bizData);
            }
            boolean isNeedHandlerBizCode = Arrays.asList(ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN.getCode(), ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN_SSE.getCode()).equals(bizCode)
                    ||Arrays.asList(ChatbotBizCodeEnum.COMBINATION_MEDICATION_GUESS.getCode(), ChatbotBizCodeEnum.COMBINATION_MEDICATION_GUESS_SSE.getCode()).contains(bizCode);

            String drugSkuId = null;
            // 如果是用户点击按钮
            if (isNeedHandlerBizCode){
                if (Arrays.asList(ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN.getCode(), ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN_SSE.getCode()).equals(bizCode)){
                    drugSkuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
                    if (StringUtil.isBlank(drugSkuId)){
                        drugSkuId = getDrugSkuIdFromUrl(screenItemInfo, drugSkuId);
                    }
                    if (StringUtil.isNotBlank(drugSkuId)){
                        Map<String, String> drugInfoFromCache = drugInfoCacheService.getDrugInfoFromCache(Long.valueOf(drugSkuId));
                        drugGenericName= drugInfoFromCache.get("genericName");
                    }
                    if (StringUtil.isBlank(drugGenericName)){
                        drugGenericName = customJsonDataJson.getString("genericName");
                    }
                }else if (Arrays.asList(ChatbotBizCodeEnum.COMBINATION_MEDICATION_GUESS.getCode(), ChatbotBizCodeEnum.COMBINATION_MEDICATION_GUESS_SSE.getCode()).contains(bizCode)){
                    if (Objects.equals(round,"1")){
                        drugGenericName = customJsonDataJson.getString("genericName");
                    }else {
                        if (StringUtil.isNotBlank(bizData)){
                            JSONObject jsonObjectBizData = JsonUtil.parseObject(bizData);
                            JSONObject jsonObjectBizParam = jsonObjectBizData.getJSONObject("bizParam");
                            if (Objects.nonNull(jsonObjectBizParam)){
                                drugGenericName = jsonObjectBizParam.getString("genericName");
                            }
                        }
                    }

                }
                logger.info("RobotPharmacistCombinationMedicationVega.btn ==>drugGenericName={},round={}",drugGenericName,round);
                // 非第一轮
                if (StringUtil.isNotBlank(drugGenericName) &&!Objects.equals(round,"1")){
                    // 根据药品通用名查询出量表信息
                    QueryDrugParam drugScaleParam =new QueryDrugParam();
                    drugScaleParam.setDrugName(drugGenericName);
                    List<DrugScaleInfoDTO> drugScaleInfoDTOS = pharmacistIntelligentClientRpc.queryDrugScaleInfo(drugScaleParam);

                    List<Long>  scaleIdList = drugScaleInfoDTOS.stream().map(DrugScaleInfoDTO::getScaleId).collect(Collectors.toList());

                    List<ScaleInfoDTO> scaleInfoList = getScaleInfoList(scaleIdList);
                    List<DpgInfoDetailDTO> dpgInfoDetailDTOS = getDpgInfoDetailDTOS(drugGenericName);
                    boolean isEmptyDpgInfo =CollectionUtil.isEmpty(dpgInfoDetailDTOS);
                    boolean isEmptyScaleInfo =CollectionUtil.isEmpty(scaleInfoList);

                    boolean sendInformationCollectionCard = sendInformationCollectionCard(bizCode,userPin,isEmptyDpgInfo,isEmptyScaleInfo);
                    logger.info("RobotPharmacistCombinationMedicationVega.run sendInformationCollectionCard={}",sendInformationCollectionCard);
                    // 如果符合信息采集卡逻辑，则推信息采集卡 否则推联合用药卡
                    if (sendInformationCollectionCard){
                        buildCombinationMedicationInformationCollectionCard(resultMap,screenItemInfo,streamChatId,scaleInfoList,bizCode,drugGenericName);
                    }else {
                        Map jsonObject = buildCombinationMedicationTemplateCard(screenItemInfo,streamChatId,dpgInfoDetailDTOS, drugGenericName, userPin,bizCode,drugSkuId,new ArrayList<>(),round);
                        if (MapUtil.isNotEmpty(jsonObject)){
                            handlerCombinationMedicationForRealMsgCard(resultMap,jsonObject, screenItemInfo, streamChatId,NO_INFORMATION_JOIN_CARD_TEXT);
                        }
                    }
                    return resultMap;
                }else if (StringUtil.isNotBlank(drugGenericName) &&Objects.equals(round,"1")){
                    // 查询联合用药
                    List<DpgInfoDetailDTO> dpgInfoDetailDTOS = getDpgInfoDetailDTOS(drugGenericName);
                    List<String>  drugNames =new ArrayList<>();
                    if (StringUtil.isNotBlank(bizData)){
                        List<JSONObject> jsonArray = JsonUtil.parseArray(bizData, JSONObject.class);
                        JSONObject bizDataObj = jsonArray.get(0);
                        Long scaleId = bizDataObj.getLong("id");
                        JSONArray contentList =bizDataObj.getJSONArray("content");
                        String  combinationQaResult = getBizDataResult(contentList);
                        logger.info("RobotPharmacistCombinationMedicationVega.run scaleId={},combinationQaResult={}",scaleId,combinationQaResult);
                        String combinationKey = DigestUtil.md5Hex(combinationQaResult);
                        String redisKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SCALE_RESULT_COMBINATION_KEY,scaleId,combinationKey);
                        String redisValue = jimRedisService.get(redisKey);
                        logger.info("RobotPharmacistCombinationMedicationVega.run redisKey={},redisValue={}",redisKey,redisValue);
                        if (StringUtil.isNotBlank(redisValue)){
                            Map<String,Object>  combinationQaResultMap = JsonUtil.parseObject(redisValue,Map.class);
                            boolean isSuccess = (boolean) combinationQaResultMap.getOrDefault("success",false);
                            if (isSuccess){
                                drugNames = (List<String>) combinationQaResultMap.getOrDefault("drugNames",new ArrayList<>());
                            }
                        }
                    }
                    Map jsonObject = buildCombinationMedicationTemplateCard(screenItemInfo,streamChatId,dpgInfoDetailDTOS, drugGenericName, userPin,bizCode,drugSkuId,drugNames,round);
                    if (MapUtil.isNotEmpty(jsonObject)){
                        handlerCombinationMedicationForRealMsgCard(resultMap,jsonObject, screenItemInfo, streamChatId,INFORMATION_JOIN_CARD_TEXT);
                    }else {
                        handlerNoCombinationMedicationDefaultRealMsg(resultMap,screenItemInfo, streamChatId,NO_INFORMATION_JOIN_CARD_DEFAULT_TEXT);
                    }
                    return resultMap;
                }
            }
        }catch (Throwable ex){
            logger.error("RobotPharmacistCombinationMedicationVega ex",ex);
        }
        return resultMap;
    }

    private String getDrugSkuIdFromUrl(ScreenItemInfo screenItemInfo, String drugSkuId) {
        try {
            String diagIdStr = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), "diagId");
            if (StringUtil.isNotEmpty(diagIdStr)) {
                DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(screenItemInfo.getPin(), Long.parseLong(diagIdStr));
                if (Objects.nonNull(diagInfoDTO) && StringUtil.isNotEmpty(diagInfoDTO.getBusinessData())) {
                    JSONObject businessData = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
                    if (Objects.nonNull(businessData) && businessData.containsKey("drugSkuInfos")) {
                        JSONArray drugSkuInfos = businessData.getJSONArray("drugSkuInfos");
                        if (CollectionUtil.isNotEmpty(drugSkuInfos)) {
                            //取第一个sku
                            JSONObject sku = (JSONObject) drugSkuInfos.get(0);
                            drugSkuId = sku.getString("skuId");
                        }
                    }
                }
            }
            return drugSkuId;
        }catch (Throwable ex){
            logger.error("RobotPharmacistCombinationMedicationVega.getDrugSkuIdFromUrl ex",ex);
        }
        return null;

    }


    private  Map<String,Object>   buildCombinationMedicationTemplateCard( ScreenItemInfo screenItemInfo, String streamChatId,
                                                                          List<DpgInfoDetailDTO> dpgInfoDetailDTOS,String drugName,String userPin,String bizCode,String drugSkuId,List<String> drugNames,String round){
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("streamChatId", streamChatId);
        checkParam.put("userPin", userPin);
        checkParam.put("dpgInfoDetailDTOList", dpgInfoDetailDTOS);
        checkParam.put("drugGenericName", drugName);
        checkParam.put("bizCode",bizCode);
        checkParam.put("drugSkuId",drugSkuId);
        checkParam.put("drugNames",drugNames);
        checkParam.put("round",round);
        Object object = vegaService.executeScript("RobotPharmacistCombinationMedicationCardBuildVega", checkParam);
        logger.info("RobotPharmacistCombinationMedicationVega.buildCombinationMedicationTemplateCard==>result={}",JsonUtil.toJSONString(object));
        if (Objects.nonNull(object)){
            return (Map<String, Object>) object;
        }
        return null;

    }




    private void handlerCombinationMedicationForRealMsgCard(Map<String, Object> resultMap,Map jsonObjectMap, ScreenItemInfo screenItemInfo, String streamChatId,String text ) {
        //返回卡片消息内容
        List<Map> msgList = new ArrayList<>();
        String msgText =text ;
        Map<String, Object> resultAddChat = new HashMap();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", DD_FIRST_MSG);
        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
        resultAddChat.put("hideMessageTool", true);
        resultAddChat.put("streamChatId", streamChatId);
        msgList.add(resultAddChat);
        // 缓存实时消息
        cacheRealTimeMsg(msgText,streamChatId,screenItemInfo);
        resultMap.put("resultAddChatList", msgList);
        resultMap.put("isFinish",true);

        String cardCacheKey = String.format("chatbot_attachment_for_card_redis_key_%s", streamChatId);
        JSONObject jsonObject1 =new JSONObject(jsonObjectMap);
        logger.info("handlerCombinationMedicationForRealMsgCard==>jsonObject1={}",JsonUtil.toJSONString(jsonObject1));
        //判断是否有showEnd标记，有->直接发送；无->暂存
        if (jimRedisService.exsits(RobotRedisKeyUtil.getCurrentMessageIsCallShowEnd(streamChatId))) {
            DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject1);
            messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
        }else {
            //构造卡片信息写入缓存
            jimRedisService.rPush(cardCacheKey,JsonUtil.toJSONString(jsonObject1));
            jimRedisService.expire(cardCacheKey,86400);
        }
    }



    private void handlerNoCombinationMedicationDefaultRealMsg(Map<String, Object> resultMap, ScreenItemInfo screenItemInfo, String streamChatId,String text ) {
        // 缓存实时消息
        List<Map> msgList = new ArrayList<>();
        String msgText =text ;
        Map<String, Object> resultAddChat = new HashMap();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", DD_FIRST_MSG);
        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
        resultAddChat.put("hideMessageTool", true);
        resultAddChat.put("streamChatId", streamChatId);
        msgList.add(resultAddChat);
        // 缓存实时消息
        cacheRealTimeMsg(msgText,streamChatId,screenItemInfo);
        resultMap.put("resultAddChatList", msgList);
        resultMap.put("isFinish",true);
    }









        /**
         * 查询联合用药
         * @param drugGenericName
         * @return
         */
    @NotNull
    private List<DpgInfoDetailDTO> getDpgInfoDetailDTOS(String drugGenericName) {
        // 查询联合用药
        DpgDetailInfoQueryParam dpgDetailInfoQueryParam = new DpgDetailInfoQueryParam();
        dpgDetailInfoQueryParam.setGenericName(drugGenericName);
        List<DpgInfoDetailDTO> dpgInfoDetailDTOS = skuStockServiceRpc.queryDpgDetailInfo(dpgDetailInfoQueryParam);
        if (CollectionUtil.isEmpty(dpgInfoDetailDTOS)){
            dpgInfoDetailDTOS =new ArrayList<>();
        }
        return dpgInfoDetailDTOS;
    }


    private String   getBizDataResult(JSONArray jsonArray){
        StringBuilder result = new StringBuilder();
        // 遍历 JSONArray
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject parentObject = jsonArray.getJSONObject(i); // 获取父级对象
            Long parentId = parentObject.getLongValue("id"); // 获取父级 id
            // 判断是否有 values 或 content 字段
            JSONArray childArray = parentObject.getJSONArray("values");
            if (childArray == null) {
                childArray = parentObject.getJSONArray("content");
            }
            // 遍历子级数组
            if (childArray != null) {
                for (int j = 0; j < childArray.size(); j++) {
                    JSONObject childObject = childArray.getJSONObject(j); // 获取子级对象
                    Long childId = childObject.getLongValue("id"); // 获取子级 id
                    result.append(parentId).append(":").append(childId).append("_"); // 拼接结果
                }
            }
        }
        // 去掉最后一个多余的 "_"
        if (result.length() > 0) {
            result.deleteCharAt(result.length() - 1);
        }
        return result.toString();
    }



    /**
     * 查询量表
     * @param scaleId
     * @return
     */
    private ScaleInfoDTO getScaleInfo(Long scaleId,String traceId) {
        // 查询量表
        ScaleInfoParam scaleInfoParam =new ScaleInfoParam();
        scaleInfoParam.setScaleId(scaleId);
        scaleInfoParam.setWithQuesitonInfos(true);
        TenantParam tenantParam =new TenantParam();
        tenantParam.setAppUnid(SCALE_APP_ID);
        tenantParam.setTenantUnid(SCALE_TENANT_ID);
        ScaleInfoDTO scaleInfoDTO = scaleExportServiceRpc.queryScaleInfo(scaleInfoParam, tenantParam);
        logger.info("RobotPharmacistCombinationMedicationVega.getScaleInfo==>traceId={},scaleId={},,scaleInfoDTO={}",traceId,scaleId,JsonUtil.toJSONString(scaleInfoDTO));
        return scaleInfoDTO;
    }


    /**
     * 是否发送信息采集卡
     * @param bizCode
     * @param userPin
     * @param isEmptyDpgInfo
     * @return
     */
    private   boolean   sendInformationCollectionCard(String bizCode,String userPin,boolean isEmptyDpgInfo,boolean isEmptyScaleInfo){
        if (isEmptyDpgInfo){
            logger.info("RobotPharmacistCombinationMedicationVega.sendInformationCollectionCard==>联合用药为空");
            return  false;
        }
        if (isEmptyScaleInfo){
            logger.info("RobotPharmacistCombinationMedicationVega.sendInformationCollectionCard==>没有查询到信息采集卡量表信息");
            return  false;
        }
        boolean isSendCardBizCode = Arrays.asList(ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN.getCode(), ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN_SSE.getCode()).contains(bizCode)
                || Arrays.asList(ChatbotBizCodeEnum.COMBINATION_MEDICATION_GUESS.getCode(), ChatbotBizCodeEnum.COMBINATION_MEDICATION_GUESS_SSE.getCode()).contains(bizCode);
        if (!isSendCardBizCode){
            logger.info("RobotPharmacistCombinationMedicationVega.sendInformationCollectionCard==>bizCode不处理信息采集卡逻辑");
            return false;
        }
        return false;
    }








    private void  buildCombinationMedicationInformationCollectionCard(Map<String, Object> resultMap,ScreenItemInfo screenItemInfo,String streamChatId,List<ScaleInfoDTO> scaleInfoDTOList,
                                                                      String bizCode,String drugGenericName){
        if (CollectionUtil.isEmpty(scaleInfoDTOList)){
            logger.info("buildCombinationMedicationInformationCollectionCard==>量表信息为空 ");
            return;
        }
        JSONObject  informationCollectionCard = buildInformationCollectionCard(scaleInfoDTOList,bizCode,drugGenericName);
        logger.info("buildCombinationMedicationInformationCollectionCard.run sendInformationCollectionCard={}",JsonUtil.toJSONString(informationCollectionCard));
        jimRedisService.setEx("additional_information_"+ streamChatId, JsonUtil.toJSONString(informationCollectionCard), 1, TimeUnit.DAYS);
        //返回卡片消息内容
        List<Map> msgList = new ArrayList<>();
        String msgText =INFORMATION_COLLECTION_CARD_TEXT ;
        Map<String, Object> resultAddChat = new HashMap();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", DD_FIRST_MSG);
        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
        resultAddChat.put("hideMessageTool", true);
        resultAddChat.put("streamChatId", streamChatId);
        resultAddChat.put("attachmentType", ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN.getCode());
        msgList.add(resultAddChat);
        // 缓存实时消息
        cacheRealTimeMsg(msgText,streamChatId,screenItemInfo);
        resultMap.put("resultAddChatList", msgList);
        resultMap.put("isFinish",true);
    }


    /**
     * 发送消息到缓存中
     * @param content
     * @param streamChatId
     * @param itemInfo
     */
    private void cacheRealTimeMsg(String content, String streamChatId, ScreenItemInfo itemInfo) {
        Map bodyMap = new HashMap();
        bodyMap.put("text", content);
        bodyMap.put("isfinish", true);
        bodyMap.put("isError", false);
        double score = System.currentTimeMillis();
        String realTimeMsgkey = ChatStreamResponseTool.getRealTimeMsgkey(itemInfo.getPin(), "screen", itemInfo.getScreenRecordId().toString(), streamChatId);
        logger.info("RobotPharmacistCombinationMedicationVega-->cacheRealTimeMsg msg={}", JsonUtil.toJSONString(bodyMap));
        screenChatManageService.cacheRealTimeMsg(realTimeMsgkey, score, JsonUtil.toJSONString(bodyMap));
    }


    private JSONObject buildInformationCollectionCard(List<ScaleInfoDTO> scaleInfoDTOList,String bizCode,String drugGenericName) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        jsonObject.put("nativeId", "00010258");
        jsonObject.put("templateData", buildInformationCollectionCardTemplateData(scaleInfoDTOList,bizCode,drugGenericName));
        return jsonObject;
    }



    private JSONObject buildInformationCollectionCardTemplateData(List<ScaleInfoDTO> scaleInfoDTOList,String bizCode,String drugGenericName) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("bizCode",bizCode);
        jsonObject.put("round", "1");
        jsonObject.put("genericName",drugGenericName);
        JSONObject header =new JSONObject();
        header.put("title", "信息采集");
        header.put("leftIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/225242/24/22779/4271/6690f41cF884034c5/d80d917e00d25043.png");
        header.put("subTitle", "补充更多信息，以获取更准确的健康建议");
        jsonObject.put("header",header);
        // 内容
        List<JSONObject> contentList =new ArrayList<>();
        for (ScaleInfoDTO scaleInfoDTO : scaleInfoDTOList) {
            JSONObject  scaleInfoJsonObj =new JSONObject();
            scaleInfoJsonObj.put("type",1);
            scaleInfoJsonObj.put("id",scaleInfoDTO.getScaleId());
            scaleInfoJsonObj.put("title","适用表单");
            scaleInfoJsonObj.put("value",scaleInfoDTO.getScaleName());
            List<JSONObject> questionContentList =new ArrayList<>();
            List<QuestionInfoDTO> questionInfoDTOS = CollectionUtil.isEmpty(scaleInfoDTO.getQuestionInfoDTOS())?new ArrayList<>():scaleInfoDTO.getQuestionInfoDTOS();
            questionInfoDTOS =  questionInfoDTOS.stream().filter(a->Objects.equals(a.getQuestionType(),0) ||Objects.equals(a.getQuestionType(),1)).collect(Collectors.toList());
            for (QuestionInfoDTO questionInfoDTO : questionInfoDTOS) {
                JSONObject questionJsonObj =new JSONObject();
                questionJsonObj.put("title",questionInfoDTO.getStem());
                questionJsonObj.put("id",questionInfoDTO.getQuestionId());
                questionJsonObj.put("level",2);
                questionJsonObj.put("type",questionInfoDTO.getQuestionType());
                List<JSONObject> answerContentList =new ArrayList<>();
                List<QuestionOptionDTO> questionOptionDTOs = questionInfoDTO.getQuestionOptionDTOs();
                for (QuestionOptionDTO optionDTO : questionOptionDTOs) {
                    JSONObject optionJsonObj =new JSONObject();
                    optionJsonObj.put("title",optionDTO.getContent());
                    optionJsonObj.put("id",optionDTO.getOptionId());
                    optionJsonObj.put("level",3);
                    answerContentList.add(optionJsonObj);
                }
                questionJsonObj.put("values",answerContentList);
                questionContentList.add(questionJsonObj);
            }
            scaleInfoJsonObj.put("content",questionContentList);
            contentList.add(scaleInfoJsonObj);
        }
        jsonObject.put("content",contentList);
        return jsonObject;
    }


    /**
     * 构建量表结果
     * @param scaleIdList
     * @return
     */
    private List<ScaleInfoDTO>   getScaleInfoList(List<Long> scaleIdList){
        List<ScaleInfoDTO> scaleInfoDTOList = new ArrayList<>();
        if (CollectionUtil.isEmpty(scaleIdList)){
            return scaleInfoDTOList;
        }
        String traceId = TraceUtils.getTraceId();
        List<CompletableFuture<ScaleInfoDTO>> futures = scaleIdList.stream()
                .map(scaleId -> CompletableFuture.supplyAsync(() ->getScaleInfo(scaleId,traceId) ))
                .collect(Collectors.toList());
        List<ScaleInfoDTO> resultList = futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return resultList;

    }










}
