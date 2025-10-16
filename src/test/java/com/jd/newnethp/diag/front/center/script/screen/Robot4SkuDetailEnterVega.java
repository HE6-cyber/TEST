package com.jd.newnethp.diag.front.center.script.screen;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotRoleEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.AiChatMemoryServiceClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.impl.DiagDetailInfoRpcImpl;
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
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.application.front.dto.memory.AddChatMessageParamDTO;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeSkuQaDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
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

/**
 * @author lijinzhao6
 * @description: 营养师机器人商详进入执行逻辑
 * @date 2024/6/13 14:50
 */
public class Robot4SkuDetailEnterVega extends SingletonScript {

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
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private DiagDetailInfoRpcImpl diagDetailInfoRpc;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private ProductQueryRpc productQueryRpc;

    @Autowired
    private AiChatMemoryServiceClientRpc aiChatMemoryServiceClientRpc;
    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();
    //使用大模型异步提取商品的流程ID配置
    private static final List<Long> EXTRACTSKUNAME_ITEM_IDS = Arrays.asList(163L, 168L);

    @Override
    public Object run(Binding binding) {
        logger.info("Robot4SkuDetailEnterVega -> run,binding:{}", JSON.toJSONString(binding));
        Object param = binding.getVariable("param");
        if (Objects.isNull(param)) {
            logger.error("Robot4SkuDetailEnterVega paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Long mid = null;
        if (binding.hasVariable("mid")) {
            mid = (Long) binding.getVariable("mid");
        }
        Map<String, Object> monitorParams = new HashMap<>();
        try {
            //注意，此处一定要使用传参进来的screenItemInfo，不能取缓存
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            String bizCode = binding.getVariable(ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY).toString();

            String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
            monitorParams.put("consultSkuId", skuId);
            if (Objects.isNull(skuId)) {
                //如果url中有订单，取diagId，查询订单中的skuId
                String url = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "url");
                if (StringUtil.isNotEmpty(url)) {
                    String diagIdStr = HttpUtil.getParamFromUrl(url, "diagId");
                    if (StringUtil.isNotEmpty(diagIdStr)) {
                        DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(screenItemInfo.getPin(), Long.parseLong(diagIdStr));
                        if (Objects.nonNull(diagInfoDTO) && StringUtil.isNotEmpty(diagInfoDTO.getBusinessData())) {
                            JSONObject businessData = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
                            if (Objects.nonNull(businessData) && businessData.containsKey("drugSkuInfos")) {
                                JSONArray drugSkuInfos = businessData.getJSONArray("drugSkuInfos");
                                if (CollectionUtil.isNotEmpty(drugSkuInfos)) {
                                    //取第一个sku
                                    JSONObject sku = (JSONObject) drugSkuInfos.get(0);
                                    skuId = sku.getString("skuId");
                                }
                            }
                        }
                    }
                }
            }
            //查询商品通用名和sku名称
            if (StringUtil.isEmpty(skuId)) {
                logger.error("Robot4SkuDetailEnterVega -> run | 无skuId");
                return null;
            }
            //添加商品名作为首轮对话
            addSkuMsgToChat(mid, skuId, screenItemInfo, monitorParams);
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("screenRecordId", screenItemInfo.getScreenRecordId());
            checkParam.put("pin", screenItemInfo.getPin());
            checkParam.put("skuIdList", Collections.singletonList(skuId));
            checkParam.put(ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY, bizCode);
            fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("Robot4SkuConsultVega"));

        } catch (Throwable throwable) {
            logger.error("Robot4SkuDetailEnterVega -> run | error", throwable);
            Profiler.businessAlarm("CUSTOM_UMP_KYE_Robot4SkuDetailEnterVega", String.format("Robot4SkuDetailEnterVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), throwable.getMessage()));
        }
        return null;
    }

    /**
     * 先取商品名：如果是药师，调用药品库接口获取通用名；
     * 如果没有通用名，调用商品接口，查询sku名称；
     * 如果是器械助手，查询缓存中的商品名，如果不存在，调用大模型提取商品名并写入缓存；
     * 如果商品名不为空，调用算法接口，写入一轮对话（商品名作为用户query）
     * 调用商品知识库接口，并将商品说明书信息和qa信息写入缓存，在每轮对话时，传参给算法侧，带入到提示词
     *
     * @param skuId
     * @param screenItemInfo
     */
    private void addSkuMsgToChat(Long mid, String skuId, ScreenItemInfo screenItemInfo, Map<String, Object> monitorParams) {
        try {
            if(Objects.isNull(screenItemInfo.getExtInfo()) || !screenItemInfo.getExtInfo().containsKey("isNewRecord")){
                return;
            }
            Boolean isNewRecord = (Boolean) screenItemInfo.getExtInfo().get("isNewRecord");
            if(!isNewRecord){
                return;
            }
            logger.error("buildStreamParam -> addSkuMsgToChat isNewRecord:{}", isNewRecord);
            CompletableFuture.runAsync(() -> {
                String skuName = getSkuName(skuId, screenItemInfo);
                monitorParams.put("consultSkuName", skuName);
                if (StringUtil.isNotBlank(skuName)) {
                    //总结
                    ScreenRecordParam param = new ScreenRecordParam();
                    param.setScreenRecordId(screenItemInfo.getScreenRecordId());
                    param.setUserPin(screenItemInfo.getPin());
                    ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
                    if (screenRecord == null || StringUtil.isBlank(screenRecord.getExtInfo())) {
                        logger.error("buildStreamParam -> run | screenRecord is null");
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
                    }
                    //调用算法对话接口
                    JdhChatLlmBaseReqDto chatLlmBaseReqDto = buildJdhChatLlmBaseReqDto(screenItemInfo, skuName,screenRecord);
                    monitorParams.put("chatLlmBaseReqDto", chatLlmBaseReqDto);
                    jdhChatLlmService.addChatMessages(chatLlmBaseReqDto);
                    if(supportNewFlow(screenItemInfo.getScreenItemId())) {
                        addChatMemory(screenItemInfo.getPin(),skuName,screenRecord,screenItemInfo);
                    }
                }
                //将说明书和qa写入到缓存
                Long skuIdLong = Long.parseLong(skuId);
                ChatbotRoleEnum chatbotRole = ChatbotRoleEnum.getByChatbotPin(screenItemInfo.getChatBotPin());
                //前置已经判断bizcode，此处只需要判断角色即可
                if (chatbotRole == ChatbotRoleEnum.NUTRITIONIST_ROBOT || chatbotRole == ChatbotRoleEnum.HEALTH_ROBOT || chatbotRole == ChatbotRoleEnum.TCM_ROBOT) {
                    Map<String, Object> knowledgeInfo = getKnowledgeInfo(skuIdLong, "nourishment");
                    Map<String, String> skuPropertyMap = buildSkuProperty(knowledgeInfo);
                    Map<String, Object> skuChatParams = new HashMap<>();
                    if (MapUtils.isNotEmpty(skuPropertyMap)) {
                        skuChatParams.put("nutrition_instructions", skuPropertyMap);
                    }
                    if (MapUtils.isEmpty(skuPropertyMap)) {
                        Map<String, Object> rawKnowledge = getSkuRawKnowledge(skuIdLong, "jdhKnowledgeBaseQixieSearch");
                        skuChatParams.put("sku_raw_knowledge", rawKnowledge);
                    }
                    //营养师增加qa数据
                    if (chatbotRole == ChatbotRoleEnum.NUTRITIONIST_ROBOT || chatbotRole == ChatbotRoleEnum.TCM_ROBOT) {
                        List<List<JdhChatLlmMessageDto>> skuQaList = buildQaHistory(skuIdLong, "nourishment");
                        skuChatParams.put("similar_QA_knowledges", skuQaList);
                    }
                    if (MapUtils.isNotEmpty(skuChatParams)) {
                        //写入缓存
                        String skuParamsCacheKey = RobotRedisKeyUtil.getStreamChatSkuParamsCacheKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin(), skuId);
                        jimRedisService.setEx(skuParamsCacheKey, JsonUtil.toJSONString(skuChatParams), screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
                        monitorParams.put("skuChatParams", skuChatParams);
                    }
                }
                updateScreenRecord(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin(), mid, screenItemInfo.getScreenItemId(), skuName);
                upLog(screenItemInfo, monitorParams);
            }, streamChatThreadPoolTaskExecutor).exceptionally(e -> {
                monitorParams.put("addSkuMsgToChatError", true);
                monitorParams.put("addSkuMsgToChat", e.getMessage());
                upLog(screenItemInfo, monitorParams);
                logger.error("Robot4SkuDetailEnterVega addSkuMsgToChat error", e);
                Profiler.businessAlarm("CUSTOM_UMP_KYE_Robot4SkuDetailEnterVega_addSkuMsg", String.format("Robot4SkuDetailEnterVega addSkuMsgToChat error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                return null;
            });

        } catch (Throwable throwable) {
            logger.error("Robot4SkuDetailEnterVega -> addSkuMsgToChat | 添加商品信息到算法会话中报错", throwable);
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

    /**
     * 更新检测记录表
     *
     * @param screenRecordId
     * @param pin
     * @param mid
     */
    private void updateScreenRecord(Long screenRecordId, String pin, Long mid, Long screenItemId, String skuName) {
        try {
            if (Objects.isNull(screenRecordId) || Objects.isNull(pin)) {
                logger.info("Robot4SkuDetailEnterVega.updateScreenRecord.screenRecordId或者pin为空");
                return;
            }
            if (Objects.isNull(skuName) && Objects.isNull(screenItemId)) {
                logger.info("Robot4SkuDetailEnterVega.updateScreenRecorde,需要更新的拓展信息都为空,不处理");
                return;
            }
            String screenItemConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemId, "");
            if (StringUtil.isBlank(screenItemConfig)) {
                logger.error("Robot4SkuDetailEnterVega.run, ducc没有配置");
                return;
            }
            JSONObject jsonObject = JsonUtil.parseObject(screenItemConfig, JSONObject.class);
            if (Objects.isNull(jsonObject) || !jsonObject.containsKey("isSummary") || !jsonObject.getBoolean("isSummary")) {
                logger.info("Robot4SkuDetailEnterVega.run, ducc配置的screenTool_itemId_" + screenItemId + "没有isSummary或者为false");
                return;
            }
            ScreenRecordParam screenRecordParam = new ScreenRecordParam();
            screenRecordParam.setScreenRecordId(screenRecordId);
            screenRecordParam.setUserPin(pin);
            screenRecordParam.setScreenItemId(screenItemId);
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
            if (Objects.isNull(screenRecord)) {
                return;
            }
            String extInfo = screenRecord.getExtInfo();
            JSONObject extObject = JsonUtil.parseObject(extInfo, JSONObject.class);
            String summaryFromDB = extObject.getString("summary");
            boolean isUpdate = "新咨询".equals(summaryFromDB) || StringUtil.isBlank(summaryFromDB);
            if (!isUpdate) {
                logger.info("Robot4SkuDetailEnterVega.updateScreenRecord.summaryFromDB不为空,不更新");
                return;
            }
            //调用总结
            String tag = getTag(skuName);
            if (StringUtil.isNotBlank(tag)) {
                extObject.put("summary", tag);
            }
            if (Objects.nonNull(mid)) {
                extObject.put("mid", mid);
            }
            screenRecordParam.setExtInfo(extObject.toJSONString());
            logger.info("Robot4SkuDetailEnterVega.run.更新总结信息为 screenRecordParam:{}", JsonUtil.toJSONString(screenRecordParam));
            screenToolExportRpc.saveScreenRecord(screenRecordParam);
        } catch (Exception e) {
            logger.error("Robot4SkuDetailEnterVega.updateScreenRecord.更新总结信息异常", e);
        }
    }

    /**
     * 调用大模型总结商品标签
     *
     * @param skuName
     * @return
     */
    private String getTag(String skuName) {
        ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
        completionsRequest.setAppId(620L);
        completionsRequest.setAppToken("7DBD5012FD39BC5AB43812D584D5F4B8");
        completionsRequest.setQuery(skuName);
        try {
            ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
            if (Objects.nonNull(shanHeLlmCompletionsDto) && CollectionUtil.isNotEmpty(shanHeLlmCompletionsDto.getChoices())) {
                if (Objects.nonNull(shanHeLlmCompletionsDto.getChoices().get(0).getMessage())) {
                    String llmResult = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                    if (StringUtil.isNotBlank(llmResult)) {
                        skuName = llmResult;
                    }
                }
            }
        } catch (Exception e) {
            logger.info("Robot4SkuDetailEnterVega.run.llm.error", e);
            skuName = "新咨询";
        }
        logger.info("Robot4SkuDetailEnterVega -> getTag | 商品标签：{}", skuName);
        skuName = skuName.replace("\n", "");
        return skuName;
    }

    public String getSkuName(String skuId, ScreenItemInfo itemInfo) {
        String skuName = null;
        ChatbotRoleEnum chatbotRole = ChatbotRoleEnum.getByChatbotPin(itemInfo.getChatBotPin());
        if (chatbotRole == ChatbotRoleEnum.PHARMACIST_ROBOT) {
            skuName = this.getDrugSkuName(skuId);
        }
        if (StringUtil.isBlank(skuName)) {
            List<String> skuList = new ArrayList<>();
            skuList.add(skuId);
            Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuId(skuList);
            if (!CollectionUtils.isEmpty(productInfoBySkuIds)) {
                ProductInfo productInfo = productInfoBySkuIds.get(skuId);
                if (Objects.nonNull(productInfo)) {
                    skuName = productInfo.getSkuName();
                    //判断是163的业务场景，使用大模型提取商品名称
                    if (EXTRACTSKUNAME_ITEM_IDS.contains(itemInfo.getScreenItemId())) {
                        String extractName = extractSkuName(skuId, skuName);
                        if (StringUtil.isNotEmpty(extractName)) {
                            skuName = extractName;
                        }
                    }
                }
            }
        }
        logger.info("Robot4SkuDetailEnterVega.getSkuName | skuName：{}", skuName);
        return skuName;
    }

    private String getDrugSkuName(String skuId) {
        SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);
        if (skuInfoDTO == null) {
            return this.getGenericName(skuId);
        }
        return skuInfoDTO.getSkuName();
    }


    public String getGenericName(String skuId) {
        logger.info("Robot4SkuDetailEnterVega.getGenericName | skuId:{}", skuId);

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
        logger.info("Robot4SkuDetailEnterVega.getGenericName | datas:{}", JSON.toJSONString(datas));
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
                    logger.info("Robot4SkuDetailEnterVega.getGenericName | responseString:{}", responseString);
                    if (jsonObject.containsKey("data")) {
                        skuName = jsonObject.getJSONObject("data").getJSONObject("drugInfoMap").getString("genericName");
                    }
                } else {
                    logger.error("Robot4SkuDetailEnterVega.getGenericName | HTTP request failed with status code: {}", statusCode);
                }
            }
        } catch (Exception e) {
            logger.error("Robot4SkuDetailEnterVega.getGenericName | HTTP request failed", e);
        }

        return skuName;
    }

    private JdhChatLlmBaseReqDto buildJdhChatLlmBaseReqDto(ScreenItemInfo screenItemInfo, String skuName,ScreenRecordDTO screenRecord) {
        String chatCode = ScreenRecordUtil.getStringValueFromExtInfo(screenRecord.getExtInfo(), "chatCode");
        if (StringUtil.isEmpty(chatCode)) {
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
        reqDto.setChat_code(chatCode);
        reqDto.setKeep_first_round(true);
        String firstQuery = skuName;
        if (Objects.equals(170L, screenItemInfo.getScreenItemId())) {
            firstQuery = "您好，我正在浏览的商品标题是\"" + skuName + "\"";
        }
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.user, firstQuery));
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
                skuPropertyMap.put("适宜人群", productSuitablePeople);
            }
            // 不适宜人群
            String productNotSuitablePeople = (String) knowledge.get("productNotSuitablePeople");
            if (StringUtil.isNotBlank(productNotSuitablePeople)) {
                skuPropertyMap.put("不适宜人群", productNotSuitablePeople);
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
                skuPropertyMap.put("营养成分", productElement);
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
            logger.error("Robot4SkuDetailEnterVega extractSkuName error", e);
            Profiler.businessAlarm("CUSTOM_UMP_KYE_Robot4SkuDetailEnterVega", String.format("Robot4SkuDetailEnterVega extractSkuName error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
            return null;
        });
        return null;
    }

    private void addChatMemory(String userPin, String skuName, ScreenRecordDTO screenRecord, ScreenItemInfo screenItemInfo){
        String aiMemoryId = ScreenRecordUtil.getStringValueFromExtInfo(screenRecord.getExtInfo(), "aiMemoryId");
        if(StringUtil.isEmpty(aiMemoryId)){
            return;
        }
        AddChatMessageParamDTO params =new AddChatMessageParamDTO();
        params.setMemoryId(aiMemoryId);
        params.setPin(userPin);
        params.setTenantId("JD8888");
        params.setBusinessScene(RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);


        Map<String,String> extraMessage =new HashMap<>();
        extraMessage.put("chatMsgType","firstRound");
        String extraMsg = JsonUtil.toJSONString(extraMessage);

        List<ChatMessageDTO> chatMessages =new ArrayList<>();
        ChatMessageDTO userMessages = new ChatMessageDTO();
        userMessages.setRole("user");
        String content = skuName;
        if (Objects.equals(170L, screenItemInfo.getScreenItemId())) {
            content = "您好，我正在浏览的商品标题是\"" + skuName + "\"";
        }
        userMessages.setContent(content);
        userMessages.setExtraMessage(extraMsg);

        chatMessages.add(userMessages);
        ChatMessageDTO assistantMessages =new ChatMessageDTO() ;
        assistantMessages.setRole("assistant");
        assistantMessages.setContent("好的，请问您想要针对这个商品咨询什么问题呢？");
        assistantMessages.setExtraMessage(extraMsg);
        chatMessages.add(assistantMessages);

        params.setChatMessages(chatMessages);
        if(!aiChatMemoryServiceClientRpc.addChatMessages(params)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
    }


    private  boolean  supportNewFlow(Long screenItemId){
        DuccUtil  duccUtil = SpringContextHolder.getBean(DuccUtil.class);
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_item_new_flow_gray_config");
        if (StringUtil.isBlank(config)){
            logger.info("Robot4SkuDetailEnterVega.supportNewFlow config为空");
            return false;
        }
        Map<String, Map<String,String>> configMap = JsonUtil.parseObject(config, Map.class);
        String screenItemIdStr = String.valueOf(screenItemId);
        Map<String, String> shuntMap = configMap.get(screenItemIdStr);
        if (MapUtil.isEmpty(shuntMap)){
            logger.info("Robot4SkuDetailEnterVega.supportNewFlow itemId={}暂不支持新流程编排",screenItemIdStr);
            return false;
        }
        String open = shuntMap.getOrDefault("open", "false");
        if (Objects.equals(open, "false")){
            return false;
        }
        return true;
    }
}
