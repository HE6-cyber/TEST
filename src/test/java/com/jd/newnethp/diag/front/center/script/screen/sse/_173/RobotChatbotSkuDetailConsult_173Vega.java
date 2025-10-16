package com.jd.newnethp.diag.front.center.script.screen.sse._173;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmBaseReqDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmMessageDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.SessionMidParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeSkuQaDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: AI宠医商详进入执行逻辑
 * @date 2024/6/13 14:50
 */
public class RobotChatbotSkuDetailConsult_173Vega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private JdhChatLlmService jdhChatLlmService;
    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;
    @Autowired
    private JimRedisService jimRedisService;
    private static final String sku_url = "http://g.jsf.jd.local/com.jdh.medicine.instrument.platform.export.medicine.export.drug.BpDrugInfoExport/medicine-instrument-platform/getBpDrugDetailInfo/1330549/jsf/3000";
    private static final String sku_url_token = "zxcvbnm369";
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    private static Map<Long, String> skuConsult_Card_title = new HashMap();
    @Autowired
    private ImQueryExportRpc imQueryExportRpc;

    static {
        skuConsult_Card_title.put(173L, "商品咨询");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSkuDetailConsult_173Vega -> run,binding:{}", JSON.toJSONString(binding));
        Object param = binding.getVariable("param");
        if (Objects.isNull(param)) {
            logger.error("RobotChatbotSkuDetailConsult_173Vega paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> monitorParams = new HashMap<>();
        try {
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            String bizCode = binding.getVariable(ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY).toString();

            String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
            monitorParams.put("consultSkuId", skuId);

            //查询商品通用名和sku名称
            if (StringUtil.isEmpty(skuId)) {
                logger.error("RobotChatbotSkuDetailConsult_173Vega -> run | 无skuId");
                return null;
            }
            //添加商品名作为首轮对话
            addSkuMsgToChat(skuId, screenItemInfo, monitorParams);

            String recordLastSkuIdKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(String.valueOf(screenItemInfo.getScreenRecordId()), screenItemInfo.getPin());
            jimRedisService.setEx(recordLastSkuIdKey, skuId, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
            final String skuRedisKey = RobotRedisKeyUtil.getLastConsultSkuRedisKey(screenItemInfo.getPin(), screenItemInfo.getSid());
            final String lastSkuId = jimRedisService.get(skuRedisKey);
            if (!Objects.equals(lastSkuId, skuId)) {
                //设置当前咨询商品缓存
                jimRedisService.setEx(skuRedisKey, skuId, 30, TimeUnit.DAYS);
            }

            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            logger.info("RobotChatbotSkuDetailConsult_173Vega.run,chatBotPin：{},sceneCode={}", screenItemInfo.getChatBotPin(), sceneCode);
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(Collections.singletonList(skuId), screenItemInfo.getPin());
            if (org.apache.commons.collections.MapUtils.isEmpty(productInfoBySkuIds) || !productInfoBySkuIds.containsKey(skuId)) {
                logger.error("RobotChatbotSkuDetailConsult_173Vega productInfoBySkuIds is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            logger.info("RobotChatbotSkuDetailConsult_173Vega -> skuList:{},lastSkuId={}", skuId, lastSkuId);
            List<String> content = this.queList(screenItemInfo.getPin(), sceneCode, skuId, productInfoBySkuIds, screenItemInfo);
            logger.info("RobotChatbotSkuDetailConsult_173Vega -> skud对应猜你想问:{}", JSON.toJSONString(content));
            List<DongDongMsgChannelDTO> msgChannelDTOS = new ArrayList<>();
            if (Objects.equals(lastSkuId, skuId)) {
                changeQueList(productInfoBySkuIds, content, screenItemInfo);
            } else {
                //发送欢迎语
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("msgType", "text");
                jsonObject.put("text", "你好，我是AI宠物医生小牧，有任何宠物健康、喂养问题，都可以和我聊聊～");
                jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
                jsonObject.put("isEvaluation", false);
                jsonObject.put("screenChatSort", 1);
                jsonObject.put("isfinish", true);
                jsonObject.put("isError", false);

                final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
                messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
                msgChannelDTOS.add(dongDongMsgChannelDTO1);
                //构造商卡
                JSONObject jsonObject1 = buildChat(productInfoBySkuIds, content, screenItemInfo);
                //发送商卡
                DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject1);
                if (Objects.nonNull(dongDongMsgChannelDTO)) {
                    dongDongMsgChannelDTO.setFromPin(screenItemInfo.getPin());
                    dongDongMsgChannelDTO.setFromApp(DongDongAppEnum.fromTenant(screenItemInfo.getTenantType()).getPatientApp());
                    dongDongMsgChannelDTO.setToApp(DongDongAppEnum.fromTenant(screenItemInfo.getTenantType()).getDoctorApp());
                    messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
                }

                msgChannelDTOS.add(dongDongMsgChannelDTO);
            }
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("Robot4SkuConsultVega.run")
                    .businessData(msgChannelDTOS)
                    .orderId(screenItemInfo.getScreenRecordId().toString())
                    .diagId(screenItemInfo.getScreenItemId().toString())
                    .traceId(PfinderContext.getInstance().traceId())
                    .userPin(screenItemInfo.getPin())
                    .businessQuota(ScreenRecordConstant.BUSITAGMONITOR_BUSINESSQUOTA_SKUDETAIL_SENDMESSAGE).level("1").build());


        } catch (Throwable throwable) {
            logger.error("RobotChatbotSkuDetailConsult_173Vega -> run | error", throwable);
            Profiler.businessAlarm("CUSTOM_UMP_KYE_RobotChatbotSkuDetailConsult_173Vega", String.format("RobotChatbotSkuDetailConsult_173Vega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), throwable.getMessage()));
        }
        return null;
    }

    /**
     * 先取商品名：如果是药师，调用药品库接口获取通用名；
     * 如果没有通用名，调用商品接口，查询sku名称；
     * 如果是器械助手，查询缓存中的商品名，如果不存在，调用大模型提取商品名并写入缓存；
     * 如果商品名不为空，调用算法接口，写入一轮对话（商品名作为用户query）
     * 调用商品知识库接口，并将商品说明书信息和qa信息写入缓存，在每轮对话时，传参给算法侧，带入到提示词
     */
    private void addSkuMsgToChat(String skuId, ScreenItemInfo screenItemInfo, Map<String, Object> monitorParams) {
        try {
            CompletableFuture.runAsync(() -> {
                String skuName = getSkuName(skuId, screenItemInfo);
                monitorParams.put("consultSkuName", skuName);
                if (StringUtil.isNotBlank(skuName)) {
                    //调用算法对话接口
                    JdhChatLlmBaseReqDto chatLlmBaseReqDto = buildJdhChatLlmBaseReqDto(screenItemInfo, skuName);
                    monitorParams.put("chatLlmBaseReqDto", chatLlmBaseReqDto);
                    jdhChatLlmService.addChatMessages(chatLlmBaseReqDto);
                }
                //将说明书和qa写入到缓存
                Long skuIdLong = Long.parseLong(skuId);
                Map<String, Object> knowledgeInfo = getKnowledgeInfo(skuIdLong, "nourishment");
                Map<String, String> skuPropertyMap = buildSkuProperty(knowledgeInfo);
                Map<String, Object> skuChatParams = new HashMap<>();
                if (MapUtils.isNotEmpty(skuPropertyMap)) {
                    skuChatParams.put("nutrition_instructions", skuPropertyMap);
                }
                if (MapUtils.isEmpty(skuPropertyMap)) {
                    Map<String, Object> rawKnowledge = getSkuRawKnowledge(skuIdLong, "jdhKnowledgeBaseChongwuSearch");
                    skuChatParams.put("sku_raw_knowledge", rawKnowledge);
                }
                List<List<JdhChatLlmMessageDto>> skuQaList = buildQaHistory(skuIdLong, "nourishment");
                skuChatParams.put("similar_QA_knowledges", skuQaList);
                if (MapUtils.isNotEmpty(skuChatParams)) {
                    //写入缓存
                    String skuParamsCacheKey = RobotRedisKeyUtil.getStreamChatSkuParamsCacheKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin(), skuId);
                    jimRedisService.setEx(skuParamsCacheKey, JsonUtil.toJSONString(skuChatParams), screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
                    monitorParams.put("skuChatParams", skuChatParams);
                }
                upLog(screenItemInfo, monitorParams);
            }, streamChatThreadPoolTaskExecutor).exceptionally(e -> {
                monitorParams.put("addSkuMsgToChat", e.getMessage());
                upLog(screenItemInfo, monitorParams);
                logger.error("RobotChatbotSkuDetailConsult_173Vega addSkuMsgToChat error", e);
                Profiler.businessAlarm("CUSTOM_UMP_KYE_RobotChatbotSkuDetailConsult_173Vega_addSkuMsg", String.format("RobotChatbotSkuDetailConsult_173Vega addSkuMsgToChat error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                return null;
            });
        } catch (Throwable throwable) {
            logger.error("RobotChatbotSkuDetailConsult_173Vega -> addSkuMsgToChat | 添加商品信息到算法会话中报错", throwable);
        }
    }

    private static void upLog(ScreenItemInfo screenItemInfo, Map<String, Object> monitorParams) {
        monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                .classMethods("Robot4SkuDetailEnterVega")
                .businessData(monitorParams)
                .orderId(screenItemInfo.getScreenRecordId().toString())
                .diagId(screenItemInfo.getScreenItemId().toString())
                .traceId(PfinderContext.getInstance().traceId())
                .userPin(screenItemInfo.getPin())
                .businessQuota(ScreenRecordConstant.BUSITAGMONITOR_BUSINESSQUOTA_SKUDETAIL_ADDMESSAGE).level("1").build());
    }


    public String getSkuName(String skuId, ScreenItemInfo itemInfo) {
        String skuName = null;
        skuName = this.getGenericName(skuId);
        if (StringUtil.isBlank(skuName)) {
            List<String> skuList = new ArrayList<>();
            skuList.add(skuId);
            Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuId(skuList);
            if (!CollectionUtils.isEmpty(productInfoBySkuIds)) {
                ProductInfo productInfo = productInfoBySkuIds.get(skuId);
                if (Objects.nonNull(productInfo)) {
                    skuName = productInfo.getSkuName();
                    //判断是163的业务场景，使用大模型提取商品名称
//                    String extractName = extractSkuName(skuId, skuName);
//                    if (StringUtil.isNotEmpty(extractName)) {
//                        skuName = extractName;
//                    }
                }
            }
        }
        logger.info("RobotChatbotSkuDetailConsult_173Vega.getSkuName | skuName：{}", skuName);
        return skuName;
    }


    public String getGenericName(String skuId) {
        logger.info("RobotChatbotSkuDetailConsult_173Vega.getGenericName | skuId:{}", skuId);

        JSONArray datas = new JSONArray();
        JSONObject data1 = new JSONObject();
        data1.put("userPin", "TEgl");
        data1.put("busunessIdentity", "GTVcF");
        data1.put("appName", "nlp-big-model");
        data1.put("appId", "330549");
        data1.put("requestUuit", "mGwY");
        data1.put("ipAddress", "NAp5");
        data1.put("sceneValue", 6);
        datas.add(data1);

        JSONObject data2 = new JSONObject();
        data2.put("queryTextField", "false");
        data2.put("skuId", Long.valueOf(skuId));
        datas.add(data2);
        logger.info("RobotChatbotSkuDetailConsult_173Vega.getGenericName | datas:{}", JSON.toJSONString(datas));
        String skuName = null;
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(sku_url);
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("token", sku_url_token);

            StringEntity entity = new StringEntity(datas.toString(), StandardCharsets.UTF_8);
            httpPost.setEntity(entity);

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode == 200) {
                    String responseString = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                    final JSONObject jsonObject = JSON.parseObject(responseString);
                    logger.info("RobotChatbotSkuDetailConsult_173Vega.getGenericName | responseString:{}", responseString);
                    if (jsonObject.containsKey("data")) {
                        skuName = jsonObject.getJSONObject("data").getJSONObject("drugInfoMap").getString("genericName");
                    }
                } else {
                    logger.error("RobotChatbotSkuDetailConsult_173Vega.getGenericName | HTTP request failed with status code: {}", statusCode);
                }
            }
        } catch (Exception e) {
            logger.error("RobotChatbotSkuDetailConsult_173Vega.getGenericName | HTTP request failed", e);
        }

        return skuName;
    }

    private JdhChatLlmBaseReqDto buildJdhChatLlmBaseReqDto(ScreenItemInfo screenItemInfo, String skuName) {
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenItemInfo.getScreenRecordId());
        param.setUserPin(screenItemInfo.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord == null || StringUtil.isBlank(screenRecord.getExtInfo())) {
            logger.error("buildStreamParam -> run | screenRecord is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final JSONObject extIn = JSON.parseObject(screenRecord.getExtInfo());
        final Object chatCode = extIn.get("chatCode");
        if (Objects.isNull(chatCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String sceneCode = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
        }
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        JdhChatLlmBaseReqDto reqDto = new JdhChatLlmBaseReqDto();
        reqDto.setPin(screenItemInfo.getPin());
        reqDto.setScene_code(sceneCode);
        reqDto.setChat_code((String) chatCode);
        reqDto.setKeep_first_round(true);
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.user, skuName));
        //默认回复：“您可以针对这个商品或其他营养问题自由提问”
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.assistant, "好的，请问您想要针对这个商品咨询什么问题呢？"));
        return reqDto;
    }

    private Map<String, Object> getKnowledgeInfo(Long skuId, String scene) {
        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(skuId);
        queryParam.setScene(scene);
        Map<String, Object> baseKnowledge = this.knowledgeBaseInfoClientRpc.searchFromBaseKnowledge(queryParam);
        return baseKnowledge;
    }

    private Map<String, Object> getSkuRawKnowledge(Long skuId, String scene) {
        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(skuId);
        queryParam.setScene(scene);
        Map<String, Object> baseKnowledge = this.knowledgeBaseInfoClientRpc.searchSkuRawKnowledge(queryParam);
        return baseKnowledge;
    }

    private Map<String, String> buildSkuProperty(Map<String, Object> knowledge) {
        Map<String, String> skuPropertyMap = new HashMap<>();
        if (MapUtils.isNotEmpty(knowledge)) {
            // 产品名
            String productName = (String) knowledge.get("productName");
            if (StringUtil.isNotBlank(productName)) {
                skuPropertyMap.put("产品名", productName);
            }
            // 品牌名
            String productBrandName = (String) knowledge.get("productBrandName");
            if (StringUtil.isNotBlank(productBrandName)) {
                skuPropertyMap.put("品牌名", productBrandName);
            }
            // 适宜人群
            String productSuitablePeople = (String) knowledge.get("productSuitablePeople");
            if (StringUtil.isNotBlank(productSuitablePeople)) {
                skuPropertyMap.put("适宜对象", productSuitablePeople);
            }
            // 不适宜人群
            String productNotSuitablePeople = (String) knowledge.get("productNotSuitablePeople");
            if (StringUtil.isNotBlank(productNotSuitablePeople)) {
                skuPropertyMap.put("不适宜对象", productNotSuitablePeople);
            }
            // 产品功能
            String productFeatures = (String) knowledge.get("productFeatures");
            if (StringUtil.isNotBlank(productFeatures)) {
                skuPropertyMap.put("产品功能", productFeatures);
            }
            // 功效
            String productFunction = (String) knowledge.get("productFunction");
            if (StringUtil.isNotBlank(productFunction)) {
                skuPropertyMap.put("功效", productFunction);
            }
            //营养成分
            String productElement = (String) knowledge.get("productElement");
            if (StringUtil.isNotBlank(productElement)) {
                skuPropertyMap.put("成分", productElement);
            }
            // 产品卖点
            String productSelling = (String) knowledge.get("productSelling");
            if (StringUtil.isNotBlank(productSelling)) {
                skuPropertyMap.put("产品卖点", productSelling);
            }
            // 用法用量
            String productDosage = (String) knowledge.get("productDosage");
            if (StringUtil.isNotBlank(productDosage)) {
                skuPropertyMap.put("用法用量", productDosage);
            }
            // 注意事项
            String productNotice = (String) knowledge.get("productNotice");
            if (StringUtil.isNotBlank(productNotice)) {
                skuPropertyMap.put("注意事项", productNotice);
            }
            // 致敏提示
            String productAllergy = (String) knowledge.get("productAllergy");
            if (StringUtil.isNotBlank(productAllergy)) {
                skuPropertyMap.put("致敏提示", productAllergy);
            }
            // 主要原料
            String productMaterials = (String) knowledge.get("productMaterials");
            if (StringUtil.isNotBlank(productMaterials)) {
                skuPropertyMap.put("主要原料", productMaterials);
            }
            // 辅料
            String productExcipients = (String) knowledge.get("productExcipients");
            if (StringUtil.isNotBlank(productExcipients)) {
                skuPropertyMap.put("辅料", productExcipients);
            }
            // 主要组成与结构
            String productStructure = (String) knowledge.get("productStructure");
            if (StringUtil.isNotBlank(productStructure)) {
                skuPropertyMap.put("主要组成与结构", productStructure);
            }
            // 产品规格
            String productSpec = (String) knowledge.get("productSpec");
            if (StringUtil.isNotBlank(productSpec)) {
                skuPropertyMap.put("包装规格", productSpec);
            }
            // 规格/型号
            String productModel = (String) knowledge.get("productModel");
            if (StringUtil.isNotBlank(productModel)) {
                skuPropertyMap.put("规格/型号", productModel);
            }
            // 产地
            String productDomesticImported = (String) knowledge.get("productDomesticImported");
            if (StringUtil.isNotBlank(productDomesticImported)) {
                skuPropertyMap.put("产地", productDomesticImported);
            }
            // 贮藏方法
            String productStorage = (String) knowledge.get("productStorage");
            if (StringUtil.isNotBlank(productStorage)) {
                skuPropertyMap.put("贮藏方法", productStorage);
            }
            // 保质期
            String productShelfLife = (String) knowledge.get("productShelfLife");
            if (StringUtil.isNotBlank(productShelfLife)) {
                skuPropertyMap.put("保质期", productShelfLife);
            }
            // 批准文号
            String productApprovalNo = (String) knowledge.get("productApprovalNo");
            if (StringUtil.isNotBlank(productApprovalNo)) {
                skuPropertyMap.put("批准文号", productApprovalNo);
            }
        }
        return skuPropertyMap;
    }

    private List<List<JdhChatLlmMessageDto>> buildQaHistory(Long skuId, String scene) {
        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(skuId);
        queryParam.setScene(scene);
        List<KnowledgeSkuQaDTO> skuQaDTOS = knowledgeBaseInfoClientRpc.searchSkuQaKnowledge(queryParam);
        List<List<JdhChatLlmMessageDto>> resultList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(skuQaDTOS)) {
            for (KnowledgeSkuQaDTO skuQaDTO : skuQaDTOS) {
                List<JdhChatLlmMessageDto> qaList = new ArrayList<>();
                qaList.add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.user, skuQaDTO.getQuestion()));
                qaList.add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.assistant, skuQaDTO.getAnswer()));
                resultList.add(qaList);
            }
        }
        return resultList;
    }

    //使用大模型提取商品名称
    private String extractSkuName(String skuId, String skuName) {
        if (StringUtil.isEmpty(skuId) || StringUtil.isEmpty(skuName)) {
            return null;
        }
        String skuNameCacheKey = RobotRedisKeyUtil.getExtractSkuNameKey(skuId);
        String resultContent = jimRedisService.get(skuNameCacheKey);
        if (StringUtil.isNotEmpty(resultContent)) {
            return resultContent;
        }
        //从缓存取，异步调用大模型生成并写入缓存
        //调用大模型生成
        CompletableFuture.runAsync(() -> {
            ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
            completionsRequest.setAppId(305L);
            completionsRequest.setAppToken("F1EBC88C381642DE68CBFD5A686C4AAC");
            completionsRequest.setQuery(skuName);
            ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
            if (Objects.nonNull(shanHeLlmCompletionsDto) && CollectionUtil.isNotEmpty(shanHeLlmCompletionsDto.getChoices())) {
                if (Objects.nonNull(shanHeLlmCompletionsDto.getChoices().get(0).getMessage())) {
                    String content = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                    if (StringUtil.isNotEmpty(content)) {
                        jimRedisService.setEx(skuNameCacheKey, content, 12, TimeUnit.HOURS);
                    }
                }
            }
        }, streamChatThreadPoolTaskExecutor).exceptionally(e -> {
            logger.error("RobotChatbotSkuDetailConsult_173Vega extractSkuName error", e);
            Profiler.businessAlarm("CUSTOM_UMP_KYE_RobotChatbotSkuDetailConsult_173Vega", String.format("RobotChatbotSkuDetailConsult_173Vega extractSkuName error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
            return null;
        });
        return null;
    }


    private List<String> queList(String pin, String sceneCode, String skuId, Map<String, ProductInfo> productInfoBySkuIds, ScreenItemInfo screenItemInfo) {
        //器械助手，如果三级类目配置了问题，则直接返回
        String cid3QuesConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "pet_robot_cid3_skuCard_question", "{}");
        if (StringUtil.isNotEmpty(cid3QuesConfig)) {
            ProductInfo skuInfo = productInfoBySkuIds.get(skuId);
            JSONObject cid3QuesConfigObj = JsonUtil.parseObject(cid3QuesConfig);
            if (cid3QuesConfigObj.containsKey(skuInfo.getCatid().toString())) {
                String quesStr = cid3QuesConfigObj.getString(skuInfo.getCatid().toString());
                if (StringUtil.isNotEmpty(quesStr)) {
                    List<String> ques = JsonUtil.parseArray(quesStr, String.class);
                    if (ques.size() > 5) {
                        return ques.subList(0, 5);
                    } else {
                        return ques;
                    }
                }
            }
        }

        try {
            //4个合理用药（与说明书标准对应） +  1个健康科普  最低一个科普，合理用药少时由科普填充
            List<String> propertyList = this.skuProperty(skuId);
            //添加说明书Q
            List<String> qaList = new ArrayList<>(propertyList.subList(0, Math.min(propertyList.size(), 4)));
            List<String> categoryQList = new ArrayList<>();

            qaList.addAll(categoryQList.subList(0, Math.min(0, 5 - qaList.size())));
            if (qaList.size() >= 5) {
                logger.info("RobotChatbotSkuDetailConsult_173Vega->queList,pin={},qaList={},propertyList={},categoryQList={}", pin, JsonUtil.toJSONString(qaList), JsonUtil.toJSONString(propertyList), JsonUtil.toJSONString(categoryQList));
                return qaList;
            }

            //如果不够5个从默认里补充够5个Q
            List<JSONObject> robotDefalutQaList = duccUtil.getListConfig(DuccResource.SCREENTOOL_CONFIG, "pet_robot_defalut_qa_list", JSONObject.class);
            List<String> defaultqList = robotDefalutQaList.stream().map(item -> item.getString("q")).collect(Collectors.toList());
            Collections.shuffle(defaultqList);
            qaList.addAll(defaultqList.subList(0, Math.min(defaultqList.size(), 5 - qaList.size())));
            logger.info("RobotChatbotSkuDetailConsult_173Vega->queList,pin={},qaList={},propertyList={},categoryQList={}", pin, JsonUtil.toJSONString(qaList), JsonUtil.toJSONString(propertyList), JsonUtil.toJSONString(categoryQList));
            return qaList;
        } catch (Throwable e) {
            logger.error("RobotChatbotSkuDetailConsult_173Vega->queList,error", e);
        }

        JSONObject guessAskParam = new JSONObject();
        guessAskParam.put("model", "Chatbot");
        guessAskParam.put("app_key", "369eb8ca-018a-4306-b5f1-f0919c016a5e");
        guessAskParam.put("method", "jdh.chatbot.guess.ask");
        guessAskParam.put("scene_code", sceneCode);
        JSONObject parameter = new JSONObject();
        List<JSONObject> sku_info_list = new ArrayList<>();
        parameter.put("sku_info_list", sku_info_list);

        JSONObject skuO = new JSONObject();
        skuO.put("sku_id", skuId);
        sku_info_list.add(skuO);

        parameter.put("pin", pin);
        guessAskParam.put("parameter", parameter);
        String JDH_MODEL_GATEWAY_URL = "/biz/rest";
        String httpResult = getAiGuessAskResult(propertyUtil.getJdh_model_gateway_url() + JDH_MODEL_GATEWAY_URL, guessAskParam.toJSONString());
        return extractContent(httpResult);
    }


    private List<String> skuProperty(String skuId) {
        List<String> propertyList = new ArrayList<>();
        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(Long.valueOf(skuId));
        queryParam.setScene("nourishment");
        Map<String, Object> knowledge = this.knowledgeBaseInfoClientRpc.searchFromBaseKnowledge(queryParam);
        logger.info("RobotChatbotSkuDetailConsult_173Vega->skuProperty,knowledge={}", JsonUtil.toJSONString(knowledge));
        if (knowledge == null || knowledge.isEmpty()) {
            return propertyList;
        }
        // 功效
        String productFunction = (String) knowledge.get("productFunction");
        if (StringUtil.isNotEmpty(productFunction)) {
            propertyList.add("这款有什么功效？");
        }

        // 用法用量
        String productDosage = (String) knowledge.get("productDosage");
        if (StringUtil.isNotEmpty(productDosage)) {
            propertyList.add("介绍一下用法用量");
        }

        // 适宜人群
        String productSuitablePeople = (String) knowledge.get("productSuitablePeople");
        if (StringUtil.isNotEmpty(productSuitablePeople)) {
            propertyList.add("适合什么人群使用？");
        }

        // 注意事项
        String productNotice = (String) knowledge.get("productNotice");
        if (StringUtil.isNotEmpty(productNotice)) {
            propertyList.add("有什么注意事项吗？");
        }

        // 致敏提示
        String productAllergy = (String) knowledge.get("productAllergy");
        if (StringUtil.isNotEmpty(productAllergy)) {
            propertyList.add("过敏体质可以用吗？");
        }
        //每次随机打散一下
        Collections.shuffle(propertyList);
        return propertyList;
    }

    /**
     * @param productInfoBySkuIds
     * @param queList
     * @param info
     * @return
     */
    private JSONObject buildChat(Map<String, ProductInfo> productInfoBySkuIds, List<String> queList, ScreenItemInfo info) {
        if (org.apache.commons.collections.MapUtils.isEmpty(productInfoBySkuIds)) {
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010205");
        resultAddChat.put("templateData", buildTemplateData(productInfoBySkuIds, queList, info, false));
        resultAddChat.put("skuIdList", productInfoBySkuIds.keySet());
        resultAddChat.put("screenChatSort", 1);
        return resultAddChat;
    }

    private Object buildTemplateData(Map<String, ProductInfo> productInfoBySkuIds, List<String> queList, ScreenItemInfo info, boolean isChange) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        if (CollectionUtil.isNotEmpty(queList)) {
            //String rightIcon = "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png";
            String rightIcon = null;
            for (String que : queList) {
                if (StringUtil.isBlank(que)) {
                    continue;
                }
                Map map = new HashMap();
                //如果是json格式的话,格式化并放入意图信息
                if (que.contains("question")) {
                    JSONObject jsonObject = JsonUtil.parseObject(que);
                    if (jsonObject != null) {
                        String question = jsonObject.getString("question");
                        if (StringUtil.isNotBlank(question)) {
                            map.put("text", question);
                        }
                        if (StringUtil.isNotBlank(jsonObject.getString("iconUrl"))) {
                            map.put("iconUrl", jsonObject.getString("iconUrl"));
                        }
                        map.put("customBiz", JsonUtil.toJSONString(jsonObject));
                    }
                } else {
                    map.put("text", que);
                }

                if (!isChange) {
                    map.put("rightIcon", rightIcon);
                    map.put("clickType", "event");
                }
                healthList.add(map);
            }
        }
        List skuList = new ArrayList();
        if (!isChange) {
            for (Map.Entry<String, ProductInfo> entry : productInfoBySkuIds.entrySet()) {
                Map map = new HashMap();
                ProductInfo productInfo = entry.getValue();
                String key = entry.getKey();
                Long aLong = null;
                try {
                    aLong = Long.valueOf(key);
                    int goodsType = goodsTypeDiscerner.discern(aLong);
                    // 返回结果就是识别出的商品类型   10：自营
                    map.put("iconText", goodsType == 10 ? "自营" : null);
                } catch (NumberFormatException e) {

                }
                map.put("skuImg", productInfo.getImgDfsUrl());
                map.put("skuId", productInfo.getSkuId());
                map.put("skuName", productInfo.getSkuName());
                map.put("skuPrice", productInfo.getJdPrice());
                map.put("showPrice", productInfo.getShowPrice());
                map.put("linePrice", productInfo.getLinePrice());
                String s = "https://item.jd.com/" + entry.getKey() + ".html";
                map.put("linkUrl", s);
                if (map.containsKey("linkUrl")) {
                    map.put("clickType", "link");
                }
                skuList.add(map);
            }
        }
        String lightTextArrayString = "[{\"text\":\"热门问题:\"}]";

        if (CollectionUtil.isEmpty(healthList)) {
            //无热门问题时，不展示标题，同时修改底部文案
            lightTextArrayString = "[{}]";
        }
        List<Map> lightTextArray = JsonUtil.parseArray(lightTextArrayString, Map.class);
        Map content = new HashMap();
        content.put("healthList", healthList);
        if (!isChange) {
            content.put("skuList", skuList);
            content.put("lightTextArray", lightTextArray);
            Map header = new HashMap();
            header.put("title", "商品咨询");
            //String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/311483/3/1179/1009/6825e6daFd26053f9/86afe06d04aa8e79.png";
            String leftIcon = null;
            header.put("leftIcon", leftIcon);
            templateData.put("header", header);
        }
        templateData.put("content", content);
        return templateData;
    }

    private String getAiGuessAskResult(String url, String jsonStr) {
        logger.info("RobotChatbotSkuDetailConsult_173Vega -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.ROBOT_ROBOT4GUESSWANTVEGA_GETAIGUESSASKRESULT);
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(200) // 连接超时
                .setConnectionRequestTimeout(200) // 请求超时
                .setSocketTimeout(1000) // 套接字超时
                .build();
        // 创建post请求方式实例
        HttpPost httpPost = new HttpPost(url);
        httpPost.setConfig(requestConfig);
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");

        // 设置参数---设置消息实体 也就是携带的数据
        StringEntity entity = new StringEntity(jsonStr, StandardCharsets.UTF_8);
        // 设置编码格式
        entity.setContentEncoding("UTF-8");
        // 发送Json格式的数据请求
        entity.setContentType("application/json");
        // 把请求消息实体塞进去
        httpPost.setEntity(entity);
        // 执行http的post请求
        CloseableHttpResponse httpResponse;
        String result = null;
        try {
            httpResponse = httpClient.execute(httpPost);
            result = EntityUtils.toString(httpResponse.getEntity(), "UTF-8");
            if (httpResponse.getStatusLine().getStatusCode() != 200) {
                logger.warn("RobotChatbotSkuDetailConsult_173Vega -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("RobotChatbotSkuDetailConsult_173Vega -> sendPostReq | error", e);
            e.printStackTrace();
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("RobotChatbotSkuDetailConsult_173Vega -> sendPostReq | result:{}", result);
        return result;
    }

    private List<String> extractContent(String jsonResponse) {
        List<String> result = new ArrayList<>();

        try {
            // 将字符串转换为JSONObject
            JSONObject jsonObject = JSON.parseObject(jsonResponse);

            // 获取choices数组
            JSONArray choices = jsonObject.getJSONArray("choices");

            // 遍历choices数组
            for (int i = 0; i < choices.size(); i++) {
                JSONObject choice = choices.getJSONObject(i);
                JSONObject message = choice.getJSONObject("message");
                JSONArray attachments = message.getJSONArray("attachment");

                // 遍历attachments数组
                for (int j = 0; j < attachments.size(); j++) {
                    JSONObject attachment = attachments.getJSONObject(j);
                    JSONArray contentArray = attachment.getJSONArray("content");

                    // 遍历content数组，并添加到contents列表中
                    for (int k = 0; k < contentArray.size(); k++) {
                        result.add(contentArray.getString(k));
                    }
                }
            }

        } catch (Throwable throwable) {
            logger.info("RobotChatbotSkuDetailConsult_173Vega -> extractContent | error,throwable", throwable);
        }
        return result;
    }

    private void changeQueList(Map<String, ProductInfo> productInfoBySkuIds, List<String> queList, ScreenItemInfo screenItemInfo) {
        if (CollectionUtil.isEmpty(queList)) {
            return;
        }
        ChatMessage userLastMsg = getUserLastMsg(screenItemInfo);
        boolean changeQue = false;
        //新record没发消息或者旧record，避免刚发出协议立刻查询不到消息记录的情况
        if (Objects.nonNull(userLastMsg)) {
            //change消息体
            String type = userLastMsg.getBody().getType();
            if (StringUtil.isNotEmpty(type) && Objects.equals(type, "template2")) {
                if (Objects.nonNull(userLastMsg.getBody().getTemplate())) {
                    String nativeId = userLastMsg.getBody().getTemplate().getNativeId();
                    if (StringUtil.isNotEmpty(nativeId) && Objects.equals(nativeId, "00010205")) {
                        changeQue = true;
                    }
                }
            }
        }
        if (!changeQue) {
            return;
        }
        JSONObject hotCardMsg = new JSONObject();
        hotCardMsg.put("msgType", "template2");
        hotCardMsg.put("nativeId", "00010205");
        Integer screenChatSort = ScreenItemInfoUtil.getScreenChatSort(screenItemInfo);
        hotCardMsg.put("screenChatSort", screenChatSort);
        hotCardMsg.put("skuIdList", productInfoBySkuIds.keySet());

        SessionMidParam param = new SessionMidParam();
        param.setSid(screenItemInfo.getSid());
        param.setMid(userLastMsg.getMid().toString());
        param.setApp(userLastMsg.getFrom().getApp());
        param.setClientType(userLastMsg.getFrom().getClientType());
        param.setPin(screenItemInfo.getChatBotPin());
        String change = StringUtil.isNotBlank(userLastMsg.getOriginalChangeString()) ? userLastMsg.getOriginalChangeString() : userLastMsg.getBody().getChange();
        JSONObject jsonObject3 = new JSONObject();
        if (StringUtil.isNotBlank(change)) {
            jsonObject3 = JsonUtil.parseObject(change);
        }
        hotCardMsg.put("templateData", buildTemplateData(productInfoBySkuIds, queList, screenItemInfo, true));
        jsonObject3.putAll(hotCardMsg);
        param.setChangeJson(JsonUtil.toJSONString(jsonObject3));
        if (StringUtil.isNotBlank(change)) {
            JSONObject jsonObject4 = JsonUtil.parseObject(change);
            if (jsonObject4.containsKey("timeStamp")) {
                param.setTimeStamp(jsonObject4.getLong("timeStamp"));
            }
        }
        imQueryExportRpc.updateMsgByMid(param);
    }

    private ChatMessage getUserLastMsg(ScreenItemInfo itemInfo) {
        try {
            //判断最后一条是不是开启新话题系统消息，如果是，则直接返回false
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getDoctorApp());
            queryMsgParam.setPin(itemInfo.getPin());
            queryMsgParam.setSid(itemInfo.getSid());
            queryMsgParam.setStartTime(System.currentTimeMillis() - itemInfo.getSessionStrategyDurationSecond() * 1000);
            queryMsgParam.setEndTime(System.currentTimeMillis());
            logger.info("RobotChatbotSkuDetailConsult_173Vega->getUserLastMsg queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                for (ChatMessage chatMessage : chatMessages) {
                    if (chatMessage.getBody().getChatinfo().getHide()) {
                        continue;
                    }
                    return chatMessage;
                }
            }
        } catch (Exception e) {
            logger.error("RobotChatbotSkuDetailConsult_173Vega#run getUserLastMsg error", e);
        }
        return null;
    }

}
