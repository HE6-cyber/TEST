package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.health.patient.dto.indicator.DayIndicatorDetailDTO;
import com.jd.health.patient.param.indicator.IndicatorDetailQueryParam;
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
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotRoleEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthReportRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.MaterialRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.EsotericaCardCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.in.diag.export.im.dto.SessionMidParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 商详进入发送商品咨询卡片
 * @date 2024/6/13 10:03
 */
public class Robot4SkuConsultVega extends SingletonScript {

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private EsotericaCardCacheService esotericaCardCacheService;
    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;
    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Resource
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;

    @Resource
    private JimRedisService jimRedisAiRobotService;
    @Autowired
    private MaterialRpcService materialRpcService;

    @Autowired
    private PatientHealthReportRpc patientHealthReportRpc;

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    private static final String PHARMACIST_WELCOME_TEXT_DRUG = "pharmacist_welcome_text_drug_key_";

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    private static Map<Long, String> skuConsult_Card_title = new HashMap();

    private static Map<Long, String> hotQuestionBizCodeMap = new HashMap<>();

    @Autowired
    private ImQueryExportRpc imQueryExportRpc;

    static {
        skuConsult_Card_title.put(148L, "商品咨询");
        skuConsult_Card_title.put(170L, "药品咨询");
        skuConsult_Card_title.put(147L, "商品咨询");
        skuConsult_Card_title.put(163L, "商品咨询");
        skuConsult_Card_title.put(167L, "商品咨询");
        skuConsult_Card_title.put(168L, "商品咨询");
        skuConsult_Card_title.put(172L, "商品咨询");
        skuConsult_Card_title.put(178L, "商品咨询");

        hotQuestionBizCodeMap.put(170L, ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode());
        hotQuestionBizCodeMap.put(168L, ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode());
    }

    /**
     * 支持热门问题换一换的场景
     */
    private static List<Long> supportChangeHealthList = new ArrayList<>();
    private static List<Long> supportDefaultAskList = new ArrayList<>();

    static {
        supportChangeHealthList.add(170L);
        supportDefaultAskList.add(170L);
    }

    @Override
    public Object run(Binding binding) {
        logger.info("Robot4SkuConsultVega-->inter，binding={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            if (!binding.hasVariable("pin")) {
                logger.error("Robot4SkuConsultVega pin is null");
                throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
            }
            String pin = (String) binding.getVariable("pin");

            if (!binding.hasVariable("screenRecordId")) {
                logger.error("Robot4SkuConsultVega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String screenRecordId = (String) binding.getVariable("screenRecordId");
            if (!binding.hasVariable(ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String bizCode = (String) binding.getVariable(ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);

            List<String> skuList = new ArrayList<>();
            if (binding.hasVariable("skuIdList")) {
                Object skuListObj = binding.getVariable("skuIdList");
                skuList = (List<String>) skuListObj;
            }
            if (CollectionUtil.isEmpty(skuList)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final String infoCacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(pin, screenRecordId);
            final String s = jimRedisService.get(infoCacheKey);
            final ScreenItemInfo screenItemInfo = JSON.parseObject(s, ScreenItemInfo.class);
            String recordLastSkuIdKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenRecordId, pin);
            jimRedisService.setEx(recordLastSkuIdKey, skuList.get(0), screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
            final String skuRedisKey = RobotRedisKeyUtil.getLastConsultSkuRedisKey(pin, screenItemInfo.getSid());
            final String lastSkuId = jimRedisService.get(skuRedisKey);
            if (!Objects.equals(lastSkuId, skuList.get(0))) {
                //设置当前咨询商品缓存
                jimRedisService.setEx(skuRedisKey, skuList.get(0), 30, TimeUnit.DAYS);
            }


            String key = getScreenItemInfoCacheKey(pin, screenRecordId);
            String value = jimRedisService.get(key);
            ScreenItemInfo info = JsonUtil.parseObject(value, ScreenItemInfo.class);

            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(info.getScreenItemId().toString());
                sceneCode = sceneMap.get(info.getChatBotPin());
            }
            logger.info("Robot4SkuConsultVega.run,chatBotPin：{},sceneCode={}", info.getChatBotPin(), sceneCode);
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(skuList, pin);
            if (MapUtils.isEmpty(productInfoBySkuIds) || !productInfoBySkuIds.containsKey(skuList.get(0))) {
                logger.error("Robot4SkuConsultVega productInfoBySkuIds is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            logger.info("Robot4SkuConsultVega -> skuList:{},lastSkuId={}", JSON.toJSONString(skuList), lastSkuId);
            List<DongDongMsgChannelDTO> msgChannelDTOS = new ArrayList<>();
            if (Objects.equals(lastSkuId, skuList.get(0))) {
                changeQueList(productInfoBySkuIds, screenItemInfo, sceneCode, skuList.get(0));
            } else {
                //智能药师biz
                ChatbotRoleEnum chatbotRoleEnum = ChatbotRoleEnum.getByChatbotPin(screenItemInfo.getChatBotPin());
                //发送欢迎语
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("msgType", "text");
                boolean isContactLensTryOnAvailable = false;
                if (ChatbotRoleEnum.PHARMACIST_ROBOT == chatbotRoleEnum) {
                    jsonObject.put("text", "您好，我是药师小方，随时为您提供专业药品咨询~");
                }
                if (ChatbotRoleEnum.NUTRITIONIST_ROBOT == chatbotRoleEnum) {
                    //营养师biz
                    jsonObject.put("text", "您好，我是AI营养师小晶，随时为您提供营养品咨询、营养方案定制~");
                }
                if (ChatbotRoleEnum.TCM_ROBOT == chatbotRoleEnum) {
                    //AI中医，替换成新文案
                    jsonObject.put("text", "您好，我是中医大夫大仁，很高兴为您提供滋补品咨询、私人养生调理服务。");
                }
                if (ChatbotRoleEnum.HEALTH_ROBOT == chatbotRoleEnum) {
                    //营养师biz
                    jsonObject.put("text", "您好，我是您的AI医生小微，我可以帮您挑选健康商品，有什么问题都可以问我呀~");
                    if (productInfoBySkuIds.containsKey(skuList.get(0))) {
                        Integer cid3 = productInfoBySkuIds.get(skuList.get(0)).getCatid();
                        if (Objects.nonNull(cid3)) {
                            String greetingWordConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robot_cid3_greeting_word", "{}");
                            if (StringUtil.isNotEmpty(greetingWordConfig)) {
                                JSONObject greetingWordObj = JsonUtil.parseObject(greetingWordConfig);
                                String key1 = cid3.toString()  + "_" + 1;
                                if (greetingWordObj.containsKey(key1)) {
                                    jsonObject.put("text", greetingWordObj.getString(key1));
                                }
                            }
                        }
                        //美瞳白名单ducc配置
                        List<String> meitongSkuConfigKeys = Arrays.asList("meitong_sku_map", "meitong_sku_map1");
                        boolean found = false;
                        for (String meitongSkuConfigKey : meitongSkuConfigKeys) {
                            String meitongSku = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG_NEW, meitongSkuConfigKey);
                            if (StringUtil.isNotBlank(meitongSku)) {
                                List<Long> meitongSkuList = JSON.parseArray(meitongSku, Long.class);
                                if (meitongSkuList.contains(Long.valueOf(skuList.get(0)))) {
                                    found = true;
                                    break;
                                }
                            }
                        }
                        if (found) {
                            Set<String> skuIdSet = new HashSet<>();
                            skuIdSet.add(skuList.get(0));
                            List<Map<String, String>> resultList = materialRpcService.queryIntelligentImage(skuIdSet).get(skuList.get(0));
                            if (CollectionUtils.isEmpty(resultList)) {
                                logger.info("Robot4SkuConsultVega.run | 未查询到商品透图 skuList:{}", JSON.toJSONString(skuList));
                            } else {
                                logger.info("Robot4SkuConsultVega.run | 查询到商品透图 skuList:{} resultList：{}", JSON.toJSONString(skuList), JSON.toJSONString(resultList));
                                isContactLensTryOnAvailable = true;
                                jsonObject.put("text", "您好，我是AI医生小微，美瞳问题都可以问我呀，您也可以点击下方AI美瞳试戴，快速预览上眼效果～");
                            }
                        }
                    }
                }
                jsonObject.put("screenRecordId", screenRecordId);
                jsonObject.put("isEvaluation", false);
                jsonObject.put("screenChatSort", info.getChatIndexByChatBackSource("Robot4ChatVega"));
                jsonObject.put("isfinish", true);
                jsonObject.put("isError", false);

                final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = info.buildTextMessage(jsonObject);
                messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
                msgChannelDTOS.add(dongDongMsgChannelDTO1);
                //构造商卡
                JSONObject jsonObject1 = buildChat(productInfoBySkuIds, info,sceneCode,skuList.get(0), isContactLensTryOnAvailable, bizCode);
                if (jsonObject1 != null) {
                    jsonObject1.put("screenChatSort", info.getChatIndexByChatBackSource("Robot4ChatVega"));
                    jsonObject1.put("chatbotMsg", true);
                }
                //发送商卡
                DongDongMsgChannelDTO dongDongMsgChannelDTO = info.buildTextMessage(jsonObject1);
                if (Objects.nonNull(dongDongMsgChannelDTO)) {
                    dongDongMsgChannelDTO.setFromPin(pin);
                    dongDongMsgChannelDTO.setFromApp(DongDongAppEnum.fromTenant(info.getTenantType()).getPatientApp());
                    dongDongMsgChannelDTO.setToApp(DongDongAppEnum.fromTenant(info.getTenantType()).getDoctorApp());
                    messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
                }
                //中医发送舌诊工具卡
//                if (Objects.equals(178L, screenItemInfo.getScreenItemId())) {
//                    PageTouchstoneResult toolAbTest = grayscaleService.pageTouchstone(screenItemInfo.getPin(), "JDHNethpPatient_85661", null, false);
//                    if (Objects.nonNull(toolAbTest) && toolAbTest.getRunning() && toolAbTest.getLabel().equals("new")) {
//                        //新中医流程发送舌诊工具卡
//                        JSONObject toolCards = buildToolCard(screenItemInfo);
//                        logger.info("Robot4SkuConsultVega -> 发送工具卡片:{}", JsonUtil.toJSONString(toolCards));
//                        //添加默认值，保证消息可以构建
//                        toolCards.put("screenChatSort", -1);
//                        DongDongMsgChannelDTO toolCardMsg = info.buildTextMessage(toolCards);
//                        if (Objects.nonNull(toolCardMsg)) {
//                            messageCenterService.sendDongDongMsg(toolCardMsg);
//                        }
//                    }
//                }

                if (Objects.equals(170L, screenItemInfo.getScreenItemId())) {
                    //发送优惠券
                    buildAndSendCoupon(skuList, bizCode, info);
                }

                map.put("code", BusinessErrorCode.SUCCESS.getCode());
                map.put("msg", BusinessErrorCode.SUCCESS.getDescription());
                map.put("date", true);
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
        } catch (Exception e) {
            logger.error("Robot4SkuConsultVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENDISEASEDESCVEGA_ERROR, String.format("Robot4SkuConsultVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    /**
     * 构建发送优惠券逻辑
     *
     * @param bizCode
     * @param screenItemInfo
     * @return
     */
    private void buildAndSendCoupon(List<String> skuList, String bizCode, ScreenItemInfo screenItemInfo) {
        try {
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("bizCode", bizCode);
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("skuList", skuList);
            logger.info("Robot4SkuConsultVega-->buildAndSendCoupon,checkParam:{}", JsonUtil.toJSONString(checkParam));
            Map buildCouponAttachment = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildSkuConsultCouponAttachment"));
            logger.info("Robot4SkuConsultVega-->buildAndSendCoupon,buildCouponAttachment:{}", JsonUtil.toJSONString(buildCouponAttachment));
            //构建优惠券卡片信息不为空的话,发送优惠券消息
            if (MapUtils.isNotEmpty(buildCouponAttachment)) {
                DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(new JSONObject(buildCouponAttachment));
                messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
            }

        } catch (Exception e) {
            logger.error("Robot4SkuConsultVega -> buildAndSendCoupon | buildCoupon构建优惠券信息异常", e);
        }
    }

    private List<String> queList( String sceneCode, String skuId, Map<String, ProductInfo> productInfoBySkuIds, ScreenItemInfo screenItemInfo) {
        String pin = screenItemInfo.getPin();
        List<String> questionList = this.categoryQList(productInfoBySkuIds.get(skuId));
        ChatbotRoleEnum chatbotRole = ChatbotRoleEnum.getByChatbotPin(screenItemInfo.getChatBotPin());
        if (Objects.equals(chatbotRole, ChatbotRoleEnum.HEALTH_ROBOT)) {
            //器械助手，如果三级类目配置了问题，则直接返回
            if (CollectionUtil.isNotEmpty(questionList)) {
                if (questionList.size() > 5) {
                    Collections.shuffle(questionList);
                    questionList = questionList.subList(0, 5);
                }
                return questionList;
            }
        }

        // 药师类型的猜你想问
        if (Objects.equals(170L,screenItemInfo.getScreenItemId())) {
            return buildPharmacistGuessYouWantAsk(skuId, productInfoBySkuIds.get(skuId));
        }

        //新中医，单独处理后直接返回
        if (Objects.equals(chatbotRole, ChatbotRoleEnum.TCM_ROBOT)) {
            return buildTcmGuessYouWantAsk(skuId, productInfoBySkuIds.get(skuId));
        }
        //新营养师，单独处理后直接返回
        if (Objects.equals(chatbotRole, ChatbotRoleEnum.NUTRITIONIST_ROBOT)) {
            return buildNutritionistQues(skuId, screenItemInfo,productInfoBySkuIds.get(skuId));
        }

        JSONObject guessAskParam = new JSONObject();
        guessAskParam.put("model", "Chatbot");
        guessAskParam.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
        guessAskParam.put("method", "jdh.chatbot.guess.ask");
        guessAskParam.put("scene_code", sceneCode);
        guessAskParam.put("pin", pin);
        JSONObject parameter = new JSONObject();
        List<JSONObject> sku_info_list = new ArrayList<>();
        parameter.put("sku_info_list", sku_info_list);
        JSONObject skuO = new JSONObject();
        skuO.put("sku_id", skuId);
        sku_info_list.add(skuO);
        parameter.put("pin", pin);
        if (supportDefaultAskList.contains(screenItemInfo.getScreenItemId())) {
            parameter.put("need_fall_back", "1");
        }
        guessAskParam.put("parameter", parameter);
        String JDH_MODEL_GATEWAY_URL = "/biz/rest";
        String httpResult = getAiGuessAskResult(propertyUtil.getJdh_model_gateway_url() + JDH_MODEL_GATEWAY_URL, guessAskParam.toJSONString());
        List<String> content = extractContent(httpResult);
        return content;
    }

    private List<String> buildPharmacistGuessYouWantAsk(String skuId, ProductInfo productInfo) {
        logger.info("Robot4SkuConsultVega -> buildPharmacistGuessYouWantAsk,skuId={},productInfo={}", skuId, JsonUtil.toJSONString(productInfo));

        List<String> qaList = new ArrayList<>();
        // 从ducc配置中获取药师类目对应的问题配置
        JSONObject pharmacistCategoryIdGuessAskConfig = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "pharmacist_categoryId_guess_ask", JSONObject.class, null);
        if (pharmacistCategoryIdGuessAskConfig == null) {
            logger.info("Robot4SkuConsultVega->buildPharmacistGuessYouWantAsk,skuId={},pharmacistCategoryIdGuessAskList is empty", skuId);
            return qaList;
        }

        // 获取类目ID，如果为空则使用default
        String categoryIdToFind = (productInfo != null && productInfo.getCatid() != null)
            ? productInfo.getCatid().toString()
            : "default";

        // 通过类目获取相应问题
        JSONObject categoryIdGuessAskConfig = pharmacistCategoryIdGuessAskConfig.getJSONObject(categoryIdToFind);
        if (categoryIdGuessAskConfig == null){
            categoryIdGuessAskConfig = pharmacistCategoryIdGuessAskConfig.getJSONObject("default");
        }
        if (categoryIdGuessAskConfig == null){
            return qaList;
        }
        List<String> categoryQList = categoryIdGuessAskConfig.getJSONArray("guessAsk").toJavaList(String.class);

        // 添加类目问题到结果列表，最多5个
        if (!categoryQList.isEmpty()) {
            qaList.addAll(categoryQList.subList(0, Math.min(categoryQList.size(), 5)));
        }

        logger.info("Robot4SkuConsultVega->buildPharmacistGuessYouWantAsk,skuId={},categoryQList={},qaList={}",
                skuId, JsonUtil.toJSONString(categoryQList), JsonUtil.toJSONString(qaList));

        return qaList;
    }

    private List<String> buildTcmGuessYouWantAsk(String skuId, ProductInfo productInfo) {
        logger.info("Robot4SkuConsultVega -> buildTcmGuessYouWantAsk,skuId={},productInfo={}", skuId, JsonUtil.toJSONString(productInfo));
        //AI中医场景单独处理
        //数量上限是3个。
        //第1个问题：如果说明书的原料字段有值或者功效字段有值，则展示文案固定为：“这款有什么功效？”
        //第2个问题：如果说明书的原料字段有值或者用法用量字段有值，则展示文案固定为：“介绍一下用法用量”
        //第1、2个问题不展示固定文案时，以及第3个问题：来自于离线预生成的问题池。
        //和一期的池子不是同一个了
        //基于sku所属的最末级类目来查 猜你想问问题
        //查不到时从最终兜底池随机取
        int maxNum = 3;
        //先根据sku属性添加
        List<String> propertyList = this.tcmSkuProperty(skuId);
        //通过无差别类目补齐
        completeByCidConfig(skuId, productInfo, propertyList, maxNum);
        //最终托底补齐
        completeByDefaultQuestion(propertyList, maxNum);
        logger.info("Robot4SkuConsultVega -> buildTcmGuessYouWantAsk,propertyList={}", JsonUtil.toJSONString(propertyList));
        return propertyList;
    }

    private void completeByDefaultQuestion(List<String> propertyList, int maxNum) {
        if (propertyList.size() >= maxNum) {
            logger.info("Robot4SkuConsultVega -> completeByDefaultQuestion,最终托底无需补齐");
            return;
        }
        List<String> tcmDefalutQ = getTcmDefalutQ();
        Collections.shuffle(tcmDefalutQ);
        propertyList.addAll(
                tcmDefalutQ.subList(0, Math.min(tcmDefalutQ.size(), maxNum - propertyList.size()))
                        .stream().map(item -> buildQuestionJson(item, "product_info_consult", "健康科普咨询")).collect(Collectors.toList())
        );
    }

    private void completeByCidConfig(String skuId, ProductInfo productInfo,
                                     List<String> propertyList, Integer maxNum) {
        logger.info("Robot4SkuConsultVega -> completeByCidConfig,skuId={},productInfo={},propertyList={},maxNum={}",
                skuId, JsonUtil.toJSONString(productInfo), JsonUtil.toJSONString(propertyList), maxNum);
        if (propertyList.size() >= maxNum) {
            logger.info("Robot4SkuConsultVega -> completeByCidConfig,猜你想问长度大于等于{},根据类目不补齐，skuId={}", maxNum, skuId);
            return;
        }

        //可以匹配一二三四级类目
        String cidQuesConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "robot_cid_skuCard_question", "");
        if (StringUtil.isEmpty(cidQuesConfig)) {
            return;
        }
        Map<String, List<String>> cidConfigMap = JSON.parseObject(cidQuesConfig,
                new TypeReference<Map<String, List<String>>>() {
                });

        //查询sku信息
        ArrayList<Integer> cids = new ArrayList<>();
        if (productInfo.getCid4() != null) {
            cids.add(productInfo.getCid4());
        }
        if (productInfo.getCatid() != null && !cids.contains(productInfo.getCatid())) {
            cids.add(productInfo.getCatid());
        }
        if (productInfo.getCid2() != null) {
            cids.add(productInfo.getCid2());
        }
        if (productInfo.getCid1() != null) {
            cids.add(productInfo.getCid1());
        }
        for (Integer cid : cids) {
            if (propertyList.size() >= maxNum) {
                logger.info("Robot4SkuConsultVega -> completeByCidConfig,猜你想问根据类目已补齐，skuId={}", skuId);
                return;
            }
            completeByOneCidConfig(propertyList, cid, cidConfigMap, maxNum);
        }
    }

    private static void completeByOneCidConfig(List<String> propertyList, Integer categoryId,
                                               Map<String, List<String>> cidConfigMap, int maxNum) {
        if (categoryId == null) {
            return;
        }
        List<String> cidConfig = cidConfigMap.get(categoryId.toString());

        if (CollectionUtil.isEmpty(cidConfig)) {
            return;
        }
        Collections.shuffle(cidConfig);
        List<String> questions = cidConfig.subList(0, Math.min(cidConfig.size(), maxNum - propertyList.size()));
        List<String> jsonStr = questions.stream()
                .map(item -> buildQuestionJson(item, null, null))
                .collect(Collectors.toList());
        //补充cid的配置
        propertyList.addAll(jsonStr);
    }

    private List<String> tcmSkuProperty(String skuId) {

        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(Long.valueOf(skuId));
        queryParam.setScene("nourishment");
        Map<String, Object> knowledge = this.knowledgeBaseInfoClientRpc.searchFromBaseKnowledge(queryParam);
        logger.info("Robot4SkuConsultVega->tcmSkuProperty,knowledge={}", JsonUtil.toJSONString(knowledge));


        // 功效
        String productFunction = (String) knowledge.get("productFunction");

        // 主要原料
        String productMaterials = (String) knowledge.get("productMaterials");

        List<String> propertyList = new ArrayList<>();
        if (StringUtil.isNotEmpty(productFunction) || StringUtil.isNotEmpty(productMaterials)) {
            propertyList.add(buildQuestionJson("这款有什么功效？","product_info_consult","合理用药-适应症-功效/原理/药理作用"));
        }

        // 用法用量
        String productDosage = (String) knowledge.get("productDosage");
        if (StringUtil.isNotEmpty(productDosage)) {
            propertyList.add(buildQuestionJson("介绍一下用法用量？","product_info_consult","合理用药-用法用量"));
        }

        return propertyList;
    }

    private static String buildQuestionJson(String question, String intent, String subcommand) {
        if (StringUtil.isBlank(question)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("question", question);
        if (StringUtil.isNotEmpty(intent)) {
            jsonObject.put("intent", intent);
        }
        if (StringUtil.isNotEmpty(subcommand)) {
            jsonObject.put("subcommand", subcommand);
        }

        return jsonObject.toJSONString();
    }

    private List<String> getTcmDefalutQ() {
        return Arrays.asList("这个滋补品适合我吃吗？", "这个滋补品能长期吃吗？", "吃滋补品会上火吗？怎么避免？", "滋补品怎么吃吸收更好？", "滋补品能和西药一起吃吗？", "滋补品能治病吗？", "滋补品能和其他滋补品一起吃吗？", "滋补品吃多久能看到效果？");
    }

    /**
     * todo 重构此方法
     * 根据商品四级类目--三级类目获取ducc配置的question数据
     * @param productInfo
     * @return
     */
    private List<String> categoryQList(ProductInfo productInfo) {
        if (productInfo == null) {
            return new ArrayList<>();
        }
        String cid3QuesConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robot_cid3_skuCard_question", "{}");
        if (StringUtil.isNotEmpty(cid3QuesConfig)) {
            JSONObject cid3QuesConfigObj = JsonUtil.parseObject(cid3QuesConfig);
            String quesStr = null;
            if (cid3QuesConfigObj.containsKey(productInfo.getCid4().toString())) {
                quesStr = cid3QuesConfigObj.getString(productInfo.getCid4().toString());
            }
            else if (cid3QuesConfigObj.containsKey(productInfo.getCatid().toString())) {
                quesStr = cid3QuesConfigObj.getString(productInfo.getCatid().toString());
            }
            if (StringUtil.isNotEmpty(quesStr)) {
                return JsonUtil.parseArray(quesStr, String.class);
            }
        }
        return new ArrayList<>();
    }


    private List<String> skuProperty(String skuId) {
        List<String> propertyList = new ArrayList<>();
        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(Long.valueOf(skuId));
        queryParam.setScene("nourishment");
        Map<String, Object> knowledge = this.knowledgeBaseInfoClientRpc.searchFromBaseKnowledge(queryParam);
        logger.info("Robot4SkuConsultVega->skuProperty,knowledge={}", JsonUtil.toJSONString(knowledge));
        if (knowledge == null || knowledge.isEmpty()) {
            return propertyList;
        }
        // 功效
        String productFunction = (String) knowledge.get("productFunction");
        if (StringUtil.isNotEmpty(productFunction)) {
            JSONObject que = new JSONObject();
            que.put("question","这款有什么功效？");
            que.put("intent","product_info_consult");
            que.put("subcommand","合理用药-适应症-功效/原理/药理作用");
            propertyList.add(que.toJSONString());
        }

        // 用法用量
        String productDosage = (String) knowledge.get("productDosage");
        if (StringUtil.isNotEmpty(productDosage)) {
            JSONObject que = new JSONObject();
            que.put("question","介绍一下用法用量");
            que.put("intent","product_info_consult");
            que.put("subcommand","合理用药-用法用量");
            propertyList.add(que.toJSONString());
        }

        // 适宜人群
        String productSuitablePeople = (String) knowledge.get("productSuitablePeople");
        if (StringUtil.isNotEmpty(productSuitablePeople)) {
            JSONObject que = new JSONObject();
            que.put("question","适合什么人群使用？");
            que.put("intent","product_info_consult");
            que.put("subcommand","合理用药-适用人群");
            propertyList.add(que.toJSONString());
        }

        // 注意事项
//        String productNotice = (String) knowledge.get("productNotice");
//        if (StringUtil.isNotEmpty(productNotice)) {
//            JSONObject que = new JSONObject();
//            que.put("question","有什么注意事项吗？");
//            que.put("intent","product_info_consult");
//            que.put("subcommand","合理用药-注意事项");
//            propertyList.add(que.toJSONString());
//        }

        // 致敏提示
        String productAllergy = (String) knowledge.get("productAllergy");
        if (StringUtil.isNotEmpty(productAllergy)) {
            JSONObject que = new JSONObject();
            que.put("question","过敏体质可以用吗？");
            que.put("intent","product_info_consult");
            que.put("subcommand","合理用药-特殊人群-过敏人群用药");
            propertyList.add(que.toJSONString());
        }
        //每次随机打散一下
        Collections.shuffle(propertyList);
        return propertyList;
    }

    private String getScreenItemInfoCacheKey(String pin, String screenRecordId) {
        String key = "screenBaseInfo_" + pin + "_" + screenRecordId;
        return key.toLowerCase();
    }

    /**
     * @param productInfoBySkuIds
     * @param info
     * @param sceneCode
     * @param skuId
     * @return
     */
    private JSONObject buildChat(Map<String, ProductInfo> productInfoBySkuIds, ScreenItemInfo info,String sceneCode,String skuId, boolean isContactLensTryOnAvailable, String bizCode) {
        if (MapUtils.isEmpty(productInfoBySkuIds)) {
            return null;
        }
        List<String> queList = this.queList(sceneCode, skuId, productInfoBySkuIds, info);
        //如果是器械的指定skuid，并且在存在血糖数据时不推送商详卡片，推送血糖卡
        if(Objects.equals(168L, info.getScreenItemId()) && Objects.equals(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode(), bizCode)
                && Arrays.asList("100160577659", "100180807512", "100117809583", "100141024952", "100234748408").contains(skuId)){

            boolean recentlyBuySku = this.recentlyBuySku(info, skuId);
            if(recentlyBuySku){
                Long patientId = info.getPid();
                if(info.getPid() == null){
                    List<PatientBaseInfoDTO> patientBaseInfoDTOS = patientInfoQueryExportServiceRpc.queryPatientInfoList(info.getPin());
                    if (CollectionUtil.isNotEmpty(patientBaseInfoDTOS)) {
                        PatientBaseInfoDTO patientBaseInfoDTO = patientBaseInfoDTOS.stream().filter(item -> Objects.equals(item.getRelation(), 1) || Objects.equals(item.getRelationDetail(), 1)).findFirst().orElse(null);
                        if(patientBaseInfoDTO != null){
                            patientId = patientBaseInfoDTO.getPatientId();
                        } else {
                            patientId = patientBaseInfoDTOS.get(0).getPatientId();
                        }
                    }
                }
                JSONObject managementCard = this.isManagementCard(info, patientId);
                if(managementCard != null){
                    return this.buildManagementChat(productInfoBySkuIds, skuId, managementCard, patientId);
                } else {
                    JSONObject qa = new JSONObject();
                    qa.put("question", "血糖数据如何绑定手机？");
                    qa.put("bizCode", ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode());
                    qa.put("imageList", Arrays.asList("https://img14.360buyimg.com/imagetools/jfs/t1/339991/35/6547/91634/68b927b3Fabe9c22a/6ed81f87a912e628.jpg"));
                    qa.put("iconUrl", "https://img14.360buyimg.com/imagetools/jfs/t1/294759/2/22634/4568/68d0b43dF62ebd06a/9bc371d18cf0c663.png");
                    if(queList.size() < 5){
                        queList.add(qa.toJSONString());
                    } else {
                        queList.set(4, qa.toJSONString());
                    }
                }
            }
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010205");
        resultAddChat.put("templateData", buildTemplateData(productInfoBySkuIds, queList, info, false,  skuId, isContactLensTryOnAvailable));
        resultAddChat.put("skuIdList", productInfoBySkuIds.keySet());

        return resultAddChat;
    }

    private boolean recentlyBuySku(ScreenItemInfo screenItemInfo,String skuId){
        String robotUserLastDatHasBuySkuRedisKey = RobotRedisKeyUtil.getRobotUserLastDatHasBuySkuRedisKey(screenItemInfo.getPin(), skuId);
        String value = jimRedisAiRobotService.get(robotUserLastDatHasBuySkuRedisKey);
        return StringUtil.isNotBlank(value) ? true : false;
    }

    private JSONObject isManagementCard(ScreenItemInfo screenItemInfo, Long patientId){
        if(patientId == null){
            logger.info("Robot4SkuConsultVega->isManagementCard,patientId is null");
            return null;
        }
        IndicatorDetailQueryParam indicatorDetailQueryParam = new IndicatorDetailQueryParam();
        indicatorDetailQueryParam.setTenantUnid("8888_16_healthAPP-glycemia_101_aueyIy");
        indicatorDetailQueryParam.setPatientId(patientId);
        indicatorDetailQueryParam.setUserPin(screenItemInfo.getPin());
        LocalDate today = LocalDate.now();
        // 最近7天的开始日期（7天前的0点）
        LocalDateTime startDateTime = today.minusDays(6).atStartOfDay();
        // 最近7天的结束日期（今天的23:59:59）
        LocalDateTime endDateTime = today.atTime(23, 59, 59);

        // 转换为Date类型
        ZoneId zone = ZoneId.systemDefault();
        Date startDate = Date.from(startDateTime.atZone(zone).toInstant());
        Date endDate = Date.from(endDateTime.atZone(zone).toInstant());
        indicatorDetailQueryParam.setRecordStartTime(startDate);
        indicatorDetailQueryParam.setRecordEndTime(endDate);
        indicatorDetailQueryParam.setIndicatorCode("SC10000000528");
        indicatorDetailQueryParam.setPageNo(1);
        indicatorDetailQueryParam.setPageSize(7);
        List<DayIndicatorDetailDTO> dayIndicatorDetailDTOS = patientHealthReportRpc.listDayIndicatorDetail(indicatorDetailQueryParam);
        if(CollectionUtil.isEmpty(dayIndicatorDetailDTOS)){
            return null;
        }
        dayIndicatorDetailDTOS.sort(Comparator.comparing(DayIndicatorDetailDTO::getRecordTime));
        double sum = 0.0;
        int count = 0;
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;
        double maxMinusMin = Double.MIN_VALUE;
        List<JSONObject> chartDataList = new ArrayList<>();
        for (DayIndicatorDetailDTO dayIndicatorDetailDTO : dayIndicatorDetailDTOS) {
            String minValue = dayIndicatorDetailDTO.getMinValue();
            String maxValue = dayIndicatorDetailDTO.getMaxValue();
            String avgValue = dayIndicatorDetailDTO.getAvgValue();
            Date recordTime = dayIndicatorDetailDTO.getRecordTime();


            // 统计用avgValue
            if (avgValue != null && !avgValue.isEmpty()) {
                try {
                    double value = Double.parseDouble(avgValue);
                    sum += value;
                    count++;
                } catch (NumberFormatException e) {
                    // 可以记录异常，也可以跳过
                }
            }
            // 处理原始minValue/maxValue
            double currMin = Double.parseDouble(minValue);
            double currMax = Double.parseDouble(maxValue);
            min = Math.min(min, currMin);
            max = Math.max(max, currMax);
            maxMinusMin = Math.max(maxMinusMin, currMax - currMin);

            JSONObject chartData = new JSONObject();
            chartData.put("minValue", new BigDecimal(minValue).setScale(1, RoundingMode.HALF_UP));
            chartData.put("maxValue", new BigDecimal(maxValue).setScale(1, RoundingMode.HALF_UP));
            chartData.put("dataTime", recordTime);
            chartDataList.add(chartData);
        }
        JSONObject result = new JSONObject();
        JSONObject statisticsData = new JSONObject();
        statisticsData.put("avgValue", new BigDecimal(sum/count).setScale(1, RoundingMode.HALF_UP));
        statisticsData.put("minValue", new BigDecimal(min).setScale(1, RoundingMode.HALF_UP));
        statisticsData.put("maxValue", new BigDecimal(max).setScale(1, RoundingMode.HALF_UP));
        statisticsData.put("maxMinusMin", new BigDecimal(maxMinusMin).setScale(1, RoundingMode.HALF_UP));
        statisticsData.put("unit", "mmol/L");

        List<JSONObject> indicatorInfoList = this.indicatorInfoList();

        result.put("indicatorInfoList", indicatorInfoList);
        result.put("statisticsData", statisticsData);
        result.put("chartDataList", chartDataList);
        return result;
    }

    private List<JSONObject> indicatorInfoList() {
        List<JSONObject> indicatorInfoList = new ArrayList<>();
        JSONObject beforeMealsIndicatorInfo = new JSONObject();
        beforeMealsIndicatorInfo.put("minValue", 3.9);
        beforeMealsIndicatorInfo.put("maxValue", 6.1);
//        beforeMealsIndicatorInfo.put("step", "0.1");
        beforeMealsIndicatorInfo.put("unit", "mmol/L");
        JSONObject afterMealsIndicatorInfo = new JSONObject();
        afterMealsIndicatorInfo.put("minValue", 3.9);
        afterMealsIndicatorInfo.put("maxValue", 7.8);
//        afterMealsIndicatorInfo.put("step", "0.1");
        afterMealsIndicatorInfo.put("unit", "mmol/L");
        indicatorInfoList.add(beforeMealsIndicatorInfo);
        indicatorInfoList.add(afterMealsIndicatorInfo);
        return indicatorInfoList;
    }

    /**
     * 组装管理卡
     * @param productInfoBySkuIds
     * @param skuId
     * @return
     */
    private JSONObject buildManagementChat(Map<String, ProductInfo> productInfoBySkuIds,String skuId, JSONObject dayIndicatorInfo, Long patientId) {
        if (MapUtils.isEmpty(productInfoBySkuIds)) {
            return null;
        }
        Map<String, Object> templateData = new HashMap<>();
        Map<String, Object> content = new HashMap<>();
        content.put("patientId", patientId);
        content.put("skuId", skuId);
//        content.put("healthList", healthList);
        content.put("dayIndicatorInfo", dayIndicatorInfo);
        Map<String, Object> header = new HashMap<>();
        header.put("title", "血糖管理");
        templateData.put("header", header);
        templateData.put("content", content);

        JSONObject userInput = new JSONObject();
        userInput.put("blood_glucose", dayIndicatorInfo);

        JSONObject resultAddChat = new JSONObject();
        JSONObject customBiz = new JSONObject();
        customBiz.put("bizCode", ChatbotBizCodeEnum.MATCH_TEXT_REPLY.getCode());
        customBiz.put("userInput", JsonUtil.toJSONString(userInput));
        customBiz.put("routerCode", "chatbot.xiaowei.bloodSugar");
        customBiz.put("shanheBizCode", "chatbot.xiaowei.bloodSugar.analyze");
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010301");
        resultAddChat.put("customBiz", customBiz);
        resultAddChat.put("templateData", templateData);
        return resultAddChat;
    }

    private Object buildTemplateData(Map<String, ProductInfo> productInfoBySkuIds, List<String> queList, ScreenItemInfo info, boolean isChange, String skuId, boolean isContactLensTryOnAvailable) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        if (CollectionUtil.isNotEmpty(queList)) {
            String rightIcon = "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png";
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
                        String bizCode = getHotQuestionBizCode(info);
                        if (StringUtil.isNotBlank(bizCode)) {
                            jsonObject.put("bizCode", bizCode);
                        }
                        map.put("customBiz", JsonUtil.toJSONString(jsonObject));
                    }
                } else {
                    String bizCode = getHotQuestionBizCode(info);
                    if (StringUtil.isNotBlank(bizCode)) {
                        Map<String, Object> bizData = new HashMap<>();
                        bizData.put("bizCode", bizCode);
                        map.put("customBiz", JsonUtil.toJSONString(bizData));
                    }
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
            String discountLabelName = getDiscountLabelName(info, Collections.singletonList(skuId));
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
                if (Objects.equals(skuId, productInfo.getSkuId()) && StringUtil.isNotEmpty(discountLabelName)) {
                    List<String> labelList = new ArrayList<>();
                    labelList.add(discountLabelName);
                    map.put("couponList", labelList);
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
        if (isContactLensTryOnAvailable) {
            final JSONObject jumpFloor = new JSONObject();
            jumpFloor.put("icon","");
            jumpFloor.put("title","美瞳试戴");
            jumpFloor.put("description","5秒预览美瞳上眼效果");
            jumpFloor.put("greenRightIcon","https://img11.360buyimg.com/imagetools/jfs/t1/340654/26/9375/718/68c29b72F560b8d41/9219203e1f16b7ae.png");
            jumpFloor.put("buttonText","立即体验");
            jumpFloor.put("buttonUrl","https://laputa.jd.com/tryOnContactLen/pages/index/index?fid=index&skuId="+skuId+"&screenRecordId="+info.getScreenRecordId()+"&scene="+168);

            content.put("jumpFloor", jumpFloor);
        }

        content.put("healthList", healthList);
        content.put("supportChangeHealthList", supportChangeHealthList.contains(info.getScreenItemId()));

        if (!isChange) {
            content.put("skuList", skuList);
            content.put("lightTextArray", lightTextArray);
            Map header = new HashMap();
            String title = skuConsult_Card_title.get(info.getScreenItemId());
            if (StringUtil.isBlank(title)) {
                title = "商品咨询";
            }
            header.put("title", title);
//            String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
//            header.put("leftIcon", leftIcon);
            templateData.put("header", header);
        }
        templateData.put("content", content);
        return templateData;
    }

    private String getHotQuestionBizCode(ScreenItemInfo info) {
        String bizCode = "";
        if (MapUtils.isNotEmpty(hotQuestionBizCodeMap) && StringUtil.isNotEmpty(hotQuestionBizCodeMap.get(info.getScreenItemId()))){
            bizCode = hotQuestionBizCodeMap.get(info.getScreenItemId());
        }
        return bizCode;
    }

    private String getDiscountLabelName(ScreenItemInfo info, List<String> skuIdList) {
        String discountLabelName = "";
        if (Arrays.asList(170L).contains(info.getScreenItemId())){
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("screenItemInfo", info);
            checkParam.put("skuList", skuIdList);
            logger.info("Robot4SkuConsultVega-->buildTemplateData,checkParam:{}", JsonUtil.toJSONString(checkParam));
            Map buildCouponAttachment = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildSkuConsultCouponAttachment"));
            logger.info("Robot4SkuConsultVega-->buildTemplateData,buildCouponAttachment:{}", JsonUtil.toJSONString(buildCouponAttachment));
            //构建优惠券卡片信息不为空的话,发送优惠券消息
            if (MapUtils.isNotEmpty(buildCouponAttachment) && buildCouponAttachment.get("templateData") != null) {
                JSONObject object = (JSONObject)buildCouponAttachment.get("templateData");
                if (StringUtil.isNotEmpty(object.getString("discountDesc"))) {
                    discountLabelName = object.getString("discountDesc");
                }
            }
        }
        return discountLabelName;
    }

    private String getAiGuessAskResult(String url, String jsonStr) {
        logger.info("Robot4SkuConsultVega -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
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
                logger.warn("Robot4SkuConsultVega -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("Robot4SkuConsultVega -> sendPostReq | error", e);
            e.printStackTrace();
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("Robot4SkuConsultVega -> sendPostReq | result:{}", result);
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
            logger.info("Robot4SkuConsultVega -> extractContent | error,throwable", throwable);
        }
        return result;
    }

    private void changeQueList(Map<String, ProductInfo> productInfoBySkuIds, ScreenItemInfo screenItemInfo,String sceneCode, String skuId) {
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
        List<String> queList = this.queList(sceneCode, skuId, productInfoBySkuIds, screenItemInfo);
        if (CollectionUtil.isEmpty(queList)) {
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
        hotCardMsg.put("templateData", buildTemplateData(productInfoBySkuIds, queList, screenItemInfo, true, skuId, false));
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
            logger.info("Robot4SkuConsultVega->getUserLastMsg queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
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
            logger.error("Robot4SkuConsultVega#run getUserLastMsg error", e);
        }
        return null;
    }

    /**
     * 中医构建舌诊工具卡片
     *
     * @param info
     * @return
     */
    private JSONObject buildToolCard(ScreenItemInfo info) {
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010276");

        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "tongueImgDetection");
        bizData.put("node", "2");
        Map templateData = new HashMap();
        Map header = new HashMap();
        header.put("title", "中医体质辩证");
        templateData.put("header", header);
        Map content = new HashMap();
        JSONObject tongueTool = new JSONObject();
        tongueTool.put("icon", "https://img14.360buyimg.com/img/jfs/t1/316553/11/15478/1593/686f544fF6238ce12/0a9501c01093f790.png");
        tongueTool.put("title", "测舌象");
        tongueTool.put("desc", "领取您的专属体质报告");
        Map<String, Object> btn = new HashMap<>();
        btn.put("text", "去使用");
        btn.put("type", "sendImg");
        btn.put("takePhotoUrl", "https://laputa.jd.com/aiCapture/pages/index/index?fid=index&takeType=tongueDiagnosis&showTabNum=1");
        btn.put("customBiz", bizData);
        tongueTool.put("button", btn);
        content.put("tools", tongueTool);
        templateData.put("list", Collections.singletonList(tongueTool));
        resultAddChat.put("templateData", templateData);
        return resultAddChat;
    }

    private List<String> buildNutritionistQues(String skuId, ScreenItemInfo screenItemInfo,ProductInfo productInfo) {
        int qaCount = 5;
        String defaultQStr = "[{\"question\": \"如何选择适合自己的营养保健品？\",\"subcommand\": \"健康科普咨询\",\"intent\": \"health_edu\"}," +
                "{\"question\": \"营养品吃多久会见效？\",\"subcommand\": \"健康科普咨询\",\"intent\": \"health_edu\"}," +
                "{\"question\": \"营养品吃了有效果吗？\",\"subcommand\": \"健康科普咨询\",\"intent\": \"health_edu\"}," +
                "{\"question\": \"到底什么是膳食补充剂？\",\"subcommand\": \"健康科普咨询\",\"intent\": \"health_edu\"}," +
                "{\"question\": \"哪些人群需要膳食补充剂？\",\"subcommand\": \"健康科普咨询\",\"intent\": \"health_edu\"}," +
                "{\"question\": \"营养品可以长期服用吗？\",\"subcommand\": \"健康科普咨询\",\"intent\": \"health_edu\"}," +
                "{\"question\": \"营养品和药品有什么区别？\",\"subcommand\": \"健康科普咨询\",\"intent\": \"health_edu\"}," +
                "{\"question\": \"如何选择高质量的营养品？\",\"subcommand\": \"健康科普咨询\",\"intent\": \"health_edu\"}]";
        List<JSONObject> defaultList = JsonUtil.parseArray(defaultQStr, JSONObject.class);
        List<String> queList = null;
        try {
            //1，说明书对应的问题，最多4个
            queList = new ArrayList<>();
            List<String> propertyList = this.skuProperty(skuId);
            if (CollectionUtil.isNotEmpty(propertyList)) {
                if(propertyList.size() > 4) {
                    propertyList = propertyList.subList(0, 4);
                }
                queList.addAll(propertyList);
                qaCount = qaCount - propertyList.size();
            }
            //2 补充大模型追问,1个
            if (qaCount > 0) {
                String skuLlmQuestionKey = RobotRedisKeyUtil.getSkuLlmQuestionKey(screenItemInfo.getScreenItemId(), skuId, screenItemInfo.getPin());
                String skuLlmQuestion = jimRedisService.get(skuLlmQuestionKey);
                if(StringUtil.isNotEmpty(skuLlmQuestion)){
                    JSONObject llmQuestion = new JSONObject();
                    llmQuestion.put("question",skuLlmQuestion);
                    llmQuestion.put("source","llm");
                    queList.add(llmQuestion.toJSONString());
                    qaCount--;
                }
            }
            //3 sku类目配置问题，补齐问题
            if (qaCount > 0) {
                String robotCidQaPoolKey = RobotRedisKeyUtil.getRobotCidQaPoolKey(screenItemInfo.getScreenItemId());
                String cidQueStr = jimRedisService.hGet(robotCidQaPoolKey,productInfo.getCid4().toString());
                if(StringUtil.isEmpty(cidQueStr)){
                    cidQueStr = jimRedisService.hGet(robotCidQaPoolKey,productInfo.getCatid().toString());
                }
                if(StringUtil.isNotEmpty(cidQueStr)) {
                    List<String> categoryQues = JsonUtil.parseArray(cidQueStr,String.class);
                    if (categoryQues.size() > qaCount) {
                        Collections.shuffle(categoryQues);
                        categoryQues = categoryQues.subList(0, qaCount);
                    }
                    queList.addAll(categoryQues);
                    qaCount = qaCount - categoryQues.size();
                }
            }
            //4 如果不够5个，兜底问题
            if (qaCount > 0) {
                Collections.shuffle(defaultList);
                for (JSONObject jsonObject : defaultList.subList(0, qaCount)) {
                    queList.add(jsonObject.toJSONString());
                }
            }
            logger.info("Robot4SkuConsultVega-->buildNutritionistQues,queList:{}", JsonUtil.toJSONString(queList));
        } catch (Exception e) {
            logger.error("Robot4SkuConsultVega-->buildNutritionistQues,exception:", e);
            Collections.shuffle(defaultList);
            for (JSONObject jsonObject : defaultList.subList(0, 5)) {
                queList.add(jsonObject.toJSONString());
            }
        }
        List<String> resultList = new ArrayList<>();
        //统一加biz标识
        if(CollectionUtil.isNotEmpty(queList)){
            queList.forEach(q->{
                JSONObject que = JsonUtil.parseObject(q, JSONObject.class);
                que.put("bizCode","guessQuery");
                resultList.add(que.toJSONString());
            });
        }
        return resultList;
    }

}
