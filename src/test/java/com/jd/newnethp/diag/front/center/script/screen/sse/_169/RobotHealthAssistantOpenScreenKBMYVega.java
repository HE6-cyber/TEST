package com.jd.newnethp.diag.front.center.script.screen.sse._169;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.coupon.client.domain.*;
import com.jd.gms.crs.enums.Language;
import com.jd.gms.crs.enums.Site;
import com.jd.gms.crs.enums.Terminal;
import com.jd.gms.crs.model.CrsResult;
import com.jd.gms.crs.request.Request;
import com.jd.gms.crs.request.RequestBuilder;
import com.jd.gms.crs.rpc.ProductRpc;
import com.jd.jdh.flow.control.platform.export.soa.vo.FlowFeedResponse;
import com.jd.jdh.flow.control.platform.export.soa.vo.FlowItemResponse;
import com.jd.jdh.flow.control.platform.export.soa.vo.FlowResourceResponse;
import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.medicine.product.export.param.DpgDetailInfoQueryParam;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PatientCouponDataDTO;
import com.jd.newnethp.diag.front.center.service.activitycoupon.ActivityCouponService;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.laputa.LaputaBaseServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.marketing.MaterialConfigRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.BPDrugSkuQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.rpc.stock.AreaStockStateExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolClientService;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.UserTagCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.auditrx.export.dto.PatientRxInfoDTO;
import com.jd.pop.nethp.auditrx.export.dto.PatientRxSkuDTO;
import com.jd.pop.nethp.auditrx.export.param.RxInfoParam;
import com.jd.stock.state.export.vo.param.AreaParam;
import com.jd.stock.state.export.vo.param.AreaStockStateGlobalParam;
import com.jd.stock.state.export.vo.param.SkuNumParam;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.b2c.export.dto.address.AddressInfoDTO;
import com.jdh.laputa.biz.client.dto.MedicationHistoryDTO;
import com.jdh.laputa.biz.client.dto.OrderContentDTO;
import com.jdh.laputa.biz.client.res.MedicationHistoryReq;
import com.jdh.medicine.instrument.platform.export.medicine.dto.AreaParamDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.query.DrugConvertToSkuQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.result.DrugSkuSimpleDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 看病买药入口弹窗脚本
 * @date 2024/11/26 20:09
 */
public class RobotHealthAssistantOpenScreenKBMYVega extends SingletonScript {

    @Resource
    private JimRedisService jimRedisService;

    @Resource
    private ScreenToolClientService screenToolClientService;
    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;
    @Autowired
    private MaterialConfigRpcService materialConfigRpcService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private ProductRpc productRpc;
    @Autowired
    private LaputaBaseServiceRpc laputaBaseServiceRpc;
    @Autowired
    private BPDrugSkuQueryExportRpc bPDrugSkuQueryExportRpc;
    @Autowired
    private AddressInfoExportRpc addressInfoExportRpc;
    @Autowired
    private AreaStockStateExportRpc areaStockStateExportRpc;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private CouponInfoService couponInfoService;
    @Autowired
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;
    @Autowired
    private ActivityCouponService activityCouponService;
    @Autowired
    private SkuStockServiceRpc skuStockServiceRpc;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;
    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Resource
    private CommentExportRpc commentExportRpc;
    private static final String IMAGE_PREFIX = "https://jkimg10.360buyimg.com/pop/";
    private final static Long screenItemId = 169L;
    private final static Long new_screenItemId = 174L;

    private final static String ROBOT_PAGE_URL = "https://laputa.jd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&screenItemId=" + screenItemId;
    private final static String NEW_ROBOT_PAGE_URL = "https://laputa.jd.com/AIRobotInquiry/pages/index/index?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&showTab=1&screenItemId=" + new_screenItemId;
    /**
     * 限定三级类目才出慢病用药
     */
    private final static List<String> cateList = Lists.newArrayList(
            "13501", "13502", "13497", "13340", "13339", "13337", "13346", "13338", "13342", "13344", "13343", "13458", "13462", "13463", "13457", "13459", "13461", "13466", "13467", "13383", "13382", "13384", "13357", "13358", "13360", "13425", "13426", "13364", "13372", "13371", "13366", "13486", "13479", "13477", "13476", "13484", "13483", "13474", "13481", "13473", "13450", "13452", "13431", "13436", "13437", "13439", "13440", "13434", "13438", "13435", "13433", "13442", "13443", "13519", "13525", "13523", "13521", "13528"
    );

    @Autowired
    private UserTagCacheService userTagCacheService;

    private static final List<String> white_pins = Arrays.asList("jd_7c8826239152c", "hyxinren056", "hyonline596", "hyxinren036", "jd_71016da8d4de3");
    private static final List<String> new_white_pins = Arrays.asList("jd_7c8826239152c", "hyxinren056", "hyonline596", "hyxinren036", "jd_71016da8d4de3");


    @Override
    public Object run(Binding binding) {
        try {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> run | binding:{}", JSON.toJSONString(binding));
            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("FrontFassRobotRedisBackVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String userPin = (String) binding.getVariable("pin");

            Integer robotFlag = 2;

            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> run | userPin:{},分流结果：{}", userPin, robotFlag);
            String day = DateUtil.getShortDate();
            final Long screenItemId = getScreenItemId(robotFlag);
            String newsShowKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_NEWS_DAY_SHOW_KEY, userPin, screenItemId, day);
            if (jimRedisService.exsits(newsShowKey)) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega -> 消息推送失败，不满足30分钟时效要求");
                return null;
            }
            //慢病复购弹窗--德满
            Map<String, Object> userMsg = getChronicDiseaseRepurchasePopupInfo(userPin, robotFlag);

            //搭配购--今朝
            if (MapUtils.isEmpty(userMsg)) {
                userMsg = getMatchSkuPopupInfo(userPin, robotFlag);
            }

            //日常优惠券弹窗--今朝
//            if (MapUtils.isEmpty(userMsg)) {
//                userMsg = getCouponPopupInfo(userPin, robotFlag);
//            }

            //内容弹窗--今朝
            if (MapUtils.isEmpty(userMsg)) {
                userMsg = getContentMsg(userPin, robotFlag);
            }

            //AI工具弹窗--保林
            if (MapUtils.isEmpty(userMsg)) {
                userMsg = this.getAiTool(userPin, robotFlag);
            }

            if (MapUtils.isNotEmpty(userMsg)) {
                //如果返回了消息，记录发送标记30分钟
                jimRedisService.setEx(newsShowKey, String.valueOf(System.currentTimeMillis()), 30, TimeUnit.MINUTES);
            }
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> run | userMsg:{}", JSON.toJSONString(userMsg));
            return userMsg;
        } catch (Throwable throwable) {
            logger.error("RobotHealthAssistantOpenScreenKBMYVega -> run | throwable", throwable);
            Profiler.businessAlarm("RobotHealthAssistantOpenScreenKBMYVega_popUp", String.format("RobotHealthAssistantOpenScreenKBMYVega error, logId=%s, error=%s", MDC.get(SystemConstant.NHP_TRACE_LOGID), throwable.getMessage()));
        }
        return null;
    }

    private Long getScreenItemId(Integer robotFlag) {
        if (robotFlag == null) {
            return screenItemId;
        }
        if (robotFlag == 1) {
            return screenItemId;
        }
        if (robotFlag == 2) {
            return new_screenItemId;
        }
        return screenItemId;
    }


    private Map<String, Object> getSkuCouponPopupInfo(String userPin, Integer robotFlag) {

        final String kbmyUserIsPopSkuBestCouponKey = RobotRedisKeyUtil.getKBMYUserIsPopSkuBestCouponKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(kbmyUserIsPopSkuBestCouponKey);
        //已推送过SKU最优券，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getSkuCouponPopupInfo | 已推送过sku最优券，pin:{}", userPin);
            return null;
        }


        JSONObject body = new JSONObject();
        Map<String, Object> params = new HashMap<>();
        params.put("pin", userPin);
        params.put("body", body);
        //预发-资源位ID
//        body.put("resourceId", 2587848570000163L);
        //线上
        body.put("resourceId", 2604128750000104L);
        body.put("needDecode", true);

        final FlowFeedResponse flowFeedResponse = algorithmServiceRpc.queryResourceCommon(params);
        if (flowFeedResponse == null) {
            return null;
        }
        final FlowResourceResponse flowResourceResponse = flowFeedResponse.getFlowResourceResponse();
        if (Objects.isNull(flowResourceResponse)) {
            return null;
        }
        if (CollectionUtil.isEmpty(flowResourceResponse.getItems())) {
            return null;
        }
        final List<Object> objects = flowResourceResponse.getItems().stream().map(FlowItemResponse::getItemContent).collect(Collectors.toList());

        List<String> skuIds = objects.stream()
                .map(object -> JSON.parseObject(JSON.toJSONString(object)))
                .filter(jsonObject -> jsonObject.containsKey("skuId"))
                .map(jsonObject -> jsonObject.getString("skuId"))
                .limit(5)
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(skuIds)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getSkuCouponPopupInfo | pin:{} 查询推荐sku为空", userPin);
            return null;
        }
        //sku查询优惠券平台
        Map<String, Object> param = new HashMap<>();
        param.put("pin", userPin);
        //预发ID
//        param.put("activityId", "BP-20241212-0003-beta");
//        param.put("appKey", "appKey");
        //线上
        param.put("activityId", "BP-20250106-0001");
        param.put("appKey", "dc337a1f9568497a");
        param.put("skuIdList", skuIds);
        param.put("clientType", "-1");
        param.put("uuid", "-1");
        param.put("openUUID", "-1");
        List<Map<String, Object>> alphaCoupon = activityCouponService.getAlphaCoupon(param);
        if (CollectionUtils.isEmpty(alphaCoupon)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getSkuCouponPopupInfo | pin:{} 推荐sku无优惠券", userPin);
            return null;
        }
        String skuId = null;
        JSONObject batchInfoJson = null;
        ProductInfo skuInfo = null;
        for (Map<String, Object> couponMap : alphaCoupon) {
            if (!couponMap.containsKey("skuId")) {
                continue;
            }
            skuId = (String) couponMap.get("skuId");

            //查询商品信息，
            Map<String, ProductInfo> productIdsBySkuIds = browseHistoryApiRpc.getProductInfoBySkuIds(Collections.singletonList(skuId));
            if (MapUtils.isEmpty(productIdsBySkuIds)) {
                continue;
            }
            skuInfo = productIdsBySkuIds.get(skuId);
            //如果sku无效，继续
            if (!Integer.valueOf(1).equals(skuInfo.getSkuStatus())) {
                continue;
            }

            if (couponMap.containsKey("batchInfo")) {
                final String batchInfo = (String) couponMap.get("batchInfo");
                final JSONArray couponArray = JSON.parseArray(batchInfo);
                batchInfoJson = (JSONObject) couponArray.get(0);
            }
            //找到有效sku和券，跳出
            if (StringUtil.isNotBlank(skuId) && MapUtils.isNotEmpty(batchInfoJson)) {
                break;
            }
        }

        if (StringUtil.isBlank(skuId) || MapUtils.isEmpty(batchInfoJson)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getSkuCouponPopupInfo | pin:{}无有效优惠券", userPin);
            return null;
        }

        //给用户发券
        BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon2(userPin, Collections.singletonList(convertParam(batchInfoJson)));

        //构造优惠券卡片信息
        final Map<String, Object> receiveCouponResult = buildShowCouponInfo(batchInfoJson, batchGetCouponResult);
        if (MapUtils.isEmpty(receiveCouponResult)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getSkuCouponPopupInfo | pin:{}领取优惠券失败", userPin);
            return null;
        }

        String skuTitleName = null;
        if (Objects.equals(skuInfo.getCid1(), 13314)) {
            // 如果是3级类目查询大药房通用名接
            DrugDetailInfoDTO bpDrugDetailInfo = bpDrugInfoExportRpc.getBpDrugDetailInfo(Long.parseLong(skuId));
            if (Objects.nonNull(bpDrugDetailInfo) && MapUtils.isNotEmpty(bpDrugDetailInfo.getDrugInfoMap())) {
                skuTitleName = bpDrugDetailInfo.getDrugInfoMap().get("genericName");
            }
        }
        if (StringUtil.isBlank(skuTitleName)) {
            // 反之利用大模型生成简短名称
            ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
            completionsRequest.setAppId(354L);
            completionsRequest.setAppToken("A66A337B3EAE8BF3D9530E6B1C593334");
            completionsRequest.setQuery(skuInfo.getSkuName());
            ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
            if (Objects.nonNull(shanHeLlmCompletionsDto) && CollectionUtil.isNotEmpty(shanHeLlmCompletionsDto.getChoices())) {
                if (Objects.nonNull(shanHeLlmCompletionsDto.getChoices().get(0).getMessage())) {
                    skuTitleName = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                }
            }
        }
        //兜底用sku名称
        if (StringUtil.isBlank(skuTitleName)) {
            skuTitleName = skuInfo.getSkuName();
        }
        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getSkuCouponPopupInfo | skuTitleName:{}", skuTitleName);

        JSONObject cardInfo = new JSONObject();
        cardInfo.put("skuName", skuTitleName);
        cardInfo.put("skuId", skuId);
        cardInfo.put("couponInfo", batchInfoJson);

        //弹窗内容
        Map<String, Object> skuCouponMap = Maps.newHashMap();
        skuCouponMap.put("title", "「" + skuTitleName + "」点击领" + receiveCouponResult.get("discountPopStr") + "优惠 >");
        skuCouponMap.put("titleHighlight", Collections.singleton("「" + skuTitleName + "」"));
        skuCouponMap.put("content", "您关注的" + skuTitleName + "有限时优惠啦！");
        skuCouponMap.put("highlightColor", "00b4c4");
        skuCouponMap.put("contentType", "skuBestCoupon");
        skuCouponMap.put("biz", ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        final String uuid = UuidUtils.getUUID();
        skuCouponMap.put("popUpJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=skuBestCoupon" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        skuCouponMap.put("bottomJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=skuBestCoupon" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        skuCouponMap.put("image", "https://img12.360buyimg.com/imagetools/jfs/t1/225273/3/35110/5036/67618a38Fedc2d7c4/57ca53ea61d4659a.png");
        if (Objects.equals(2, robotFlag)) {
            skuCouponMap.put("popUpJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=skuBestCoupon" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
            skuCouponMap.put("bottomJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=skuBestCoupon" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        }
        skuCouponMap.put("imageType", 1);
        skuCouponMap.putAll(receiveCouponResult);
        //前端埋点json
        skuCouponMap.put("itemEventTrackJson", getCouponTrackString("skuBestCoupon", batchInfoJson, flowFeedResponse, skuId));
        //记录缓存需要，接口返回remove
        skuCouponMap.put("cardInfo", cardInfo);

        //记录已推送过SKU最优优惠券
        jimRedisService.setEx(kbmyUserIsPopSkuBestCouponKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(2, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(skuCouponMap), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
        skuCouponMap.remove("cardInfo");
        return skuCouponMap;
    }

    private Map<String, Object> getCouponPopupInfo(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);
        final String kbmyUserIsPopBestCouponKey = RobotRedisKeyUtil.getKBMYUserIsPopBestCouponKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(kbmyUserIsPopBestCouponKey);
        //已推送过类目最优券，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getCouponPopupInfo | 已推送过标签最优券，pin:{}", userPin);
            return null;
        }

        //白名单测试代码
        if (white_pins.contains(userPin)) {
            String aaa;
            if (Objects.equals(169L, screenItemId)) {
                aaa = "{\"image\":\"https://img12.360buyimg.com/imagetools/jfs/t1/225273/3/35110/5036/67618a38Fedc2d7c4/57ca53ea61d4659a.png\",\"cardInfo\":\"{\\\"userTag\\\":{\\\"firstCategoryIds\\\":\\\"9192,27983,13314,27546\\\",\\\"query\\\":\\\"高血脂有哪些危害？\\\",\\\"queryResponse\\\":\\\"高血脂危害深远，它是心脑血管疾病的无声推手，主要表现在：1. 增加心血管疾病风险，促进动脉粥样硬化，导致血管堵塞；2. 影响肝脏功能，引发脂肪肝等疾病；3. 加速动脉硬化，减慢血液流动，提高冠心病、中风发生率；4. 增加胆结石风险。面对高血脂，我们要积极调整饮食，适量运动，保持健康生活方式，同时选择合适的保健品，如富含Omega-3的深海鱼油，辅助维护心血管健康。\\\",\\\"subTagCode\\\":\\\"jdh0033813_2\\\",\\\"tagCode\\\":\\\"jdh0033813\\\",\\\"tagName\\\":\\\"血脂调节\\\",\\\"thirdCategoryIds\\\":\\\"13433,13442\\\",\\\"title\\\":\\\"血脂调节必看\\\"},\\\"couponInfo\\\":{\\\"activityKey\\\":\\\"FP_6rypazf\\\",\\\"couponSource\\\":\\\"datamill\\\",\\\"couponKind\\\":1,\\\"discountDesc\\\":\\\"\\\",\\\"venderId\\\":\\\"0\\\",\\\"discount\\\":10.0,\\\"receiveEncryptedKey\\\":\\\"\\\",\\\"batchId\\\":1149090835,\\\"couponId\\\":\\\"557418726389\\\",\\\"couponStyle\\\":0,\\\"extMap\\\":{\\\"singleSkuCoupon\\\":\\\"0\\\"},\\\"couponType\\\":1,\\\"quota\\\":100.0,\\\"activityEndDate\\\":1746028799,\\\"linkUrl\\\":\\\"https://so.m.jd.com/list/couponSearch.action?couponbatch=1149090835&coupon_shopid=0\\\",\\\"equityText\\\":\\\"满100元减10元\\\",\\\"shopId\\\":\\\"0\\\",\\\"ruleId\\\":\\\"195302827\\\",\\\"limitStr\\\":\\\"仅可购买处方级鱼油立乐欣和立瑞欣相关商品\\\",\\\"tittle\\\":\\\"立乐欣&立瑞欣100-10\\\",\\\"activityStartDate\\\":1743411600,\\\"couponSourceDetail\\\":\\\"100115:1149090835:13:4011312\\\",\\\"plusFlag\\\":\\\"\\\",\\\"encryptedKey\\\":\\\"ufp8c4o9ufp5obn7895cb344bd11ddab\\\",\\\"received\\\":\\\"0\\\",\\\"businessLabel\\\":\\\"0\\\",\\\"couponModel\\\":-99,\\\"urlKey\\\":\\\"ufp8c4o9ufp5obn7895cb344bd11ddab\\\",\\\"ztResultCode\\\":200,\\\"bizTag\\\":\\\"0\\\"}}\",\"discountPopStr\":\"10.0元\",\"discountDesc\":\"满100.0减10.0\",\"discount\":10.0,\"title\":\"「血脂调节」点击领10.0元优惠 >\",\"batchId\":1149090835,\"content\":\"高血脂有哪些危害？\",\"itemEventTrackJson\":\"{\\\"couponInfo\\\":{\\\"activityKey\\\":\\\"FP_6rypazf\\\",\\\"couponSource\\\":\\\"datamill\\\",\\\"couponKind\\\":1,\\\"discountDesc\\\":\\\"\\\",\\\"venderId\\\":\\\"0\\\",\\\"discount\\\":10.0,\\\"receiveEncryptedKey\\\":\\\"\\\",\\\"batchId\\\":1149090835,\\\"couponId\\\":\\\"557418726389\\\",\\\"couponStyle\\\":0,\\\"extMap\\\":{\\\"singleSkuCoupon\\\":\\\"0\\\"},\\\"couponType\\\":1,\\\"quota\\\":100.0,\\\"activityEndDate\\\":1746028799,\\\"linkUrl\\\":\\\"https://so.m.jd.com/list/couponSearch.action?couponbatch=1149090835&coupon_shopid=0\\\",\\\"equityText\\\":\\\"满100元减10元\\\",\\\"shopId\\\":\\\"0\\\",\\\"ruleId\\\":\\\"195302827\\\",\\\"limitStr\\\":\\\"仅可购买处方级鱼油立乐欣和立瑞欣相关商品\\\",\\\"tittle\\\":\\\"立乐欣&立瑞欣100-10\\\",\\\"activityStartDate\\\":1743411600,\\\"couponSourceDetail\\\":\\\"100115:1149090835:13:4011312\\\",\\\"plusFlag\\\":\\\"\\\",\\\"encryptedKey\\\":\\\"ufp8c4o9ufp5obn7895cb344bd11ddab\\\",\\\"received\\\":\\\"0\\\",\\\"businessLabel\\\":\\\"0\\\",\\\"couponModel\\\":-99,\\\"urlKey\\\":\\\"ufp8c4o9ufp5obn7895cb344bd11ddab\\\",\\\"ztResultCode\\\":200,\\\"bizTag\\\":\\\"0\\\"},\\\"contentType\\\":\\\"bestCoupon\\\"}\",\"couponStyle\":0,\"highlightColor\":\"00b4c4\",\"biz\":\"kbmySendContent\",\"titleHighlight\":[\"「血脂调节」\"],\"discountStr\":\"¥10.0\",\"bottomJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&screenItemId=169&contentId=8a54f638d388261d8fdc82ac263c2083&contentType=bestCoupon&page_sourceid=JDKBMY&biz=kbmySendContent\",\"contentType\":\"bestCoupon\",\"popUpJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&screenItemId=169&contentId=8a54f638d388261d8fdc82ac263c2083&contentType=bestCoupon&page_sourceid=JDKBMY_popUp&biz=kbmySendContent\",\"imageType\":1}";

            } else {
                aaa = "{\"image\":\"https://img12.360buyimg.com/imagetools/jfs/t1/225273/3/35110/5036/67618a38Fedc2d7c4/57ca53ea61d4659a.png\",\"cardInfo\":\"{\\\"userTag\\\":{\\\"firstCategoryIds\\\":\\\"9192,27983,13314,27546\\\",\\\"query\\\":\\\"高血脂有哪些危害？\\\",\\\"queryResponse\\\":\\\"高血脂危害深远，它是心脑血管疾病的无声推手，主要表现在：1. 增加心血管疾病风险，促进动脉粥样硬化，导致血管堵塞；2. 影响肝脏功能，引发脂肪肝等疾病；3. 加速动脉硬化，减慢血液流动，提高冠心病、中风发生率；4. 增加胆结石风险。面对高血脂，我们要积极调整饮食，适量运动，保持健康生活方式，同时选择合适的保健品，如富含Omega-3的深海鱼油，辅助维护心血管健康。\\\",\\\"subTagCode\\\":\\\"jdh0033813_2\\\",\\\"tagCode\\\":\\\"jdh0033813\\\",\\\"tagName\\\":\\\"血脂调节\\\",\\\"thirdCategoryIds\\\":\\\"13433,13442\\\",\\\"title\\\":\\\"血脂调节必看\\\"},\\\"couponInfo\\\":{\\\"activityKey\\\":\\\"FP_6rypazf\\\",\\\"couponSource\\\":\\\"datamill\\\",\\\"couponKind\\\":1,\\\"discountDesc\\\":\\\"\\\",\\\"venderId\\\":\\\"0\\\",\\\"discount\\\":10.0,\\\"receiveEncryptedKey\\\":\\\"\\\",\\\"batchId\\\":1149090835,\\\"couponId\\\":\\\"557418726389\\\",\\\"couponStyle\\\":0,\\\"extMap\\\":{\\\"singleSkuCoupon\\\":\\\"0\\\"},\\\"couponType\\\":1,\\\"quota\\\":100.0,\\\"activityEndDate\\\":1746028799,\\\"linkUrl\\\":\\\"https://so.m.jd.com/list/couponSearch.action?couponbatch=1149090835&coupon_shopid=0\\\",\\\"equityText\\\":\\\"满100元减10元\\\",\\\"shopId\\\":\\\"0\\\",\\\"ruleId\\\":\\\"195302827\\\",\\\"limitStr\\\":\\\"仅可购买处方级鱼油立乐欣和立瑞欣相关商品\\\",\\\"tittle\\\":\\\"立乐欣&立瑞欣100-10\\\",\\\"activityStartDate\\\":1743411600,\\\"couponSourceDetail\\\":\\\"100115:1149090835:13:4011312\\\",\\\"plusFlag\\\":\\\"\\\",\\\"encryptedKey\\\":\\\"ufp8c4o9ufp5obn7895cb344bd11ddab\\\",\\\"received\\\":\\\"0\\\",\\\"businessLabel\\\":\\\"0\\\",\\\"couponModel\\\":-99,\\\"urlKey\\\":\\\"ufp8c4o9ufp5obn7895cb344bd11ddab\\\",\\\"ztResultCode\\\":200,\\\"bizTag\\\":\\\"0\\\"}}\",\"discountPopStr\":\"10.0元\",\"discountDesc\":\"满100.0减10.0\",\"discount\":10.0,\"title\":\"「血脂调节」点击领10.0元优惠 >\",\"batchId\":1149090835,\"content\":\"高血脂有哪些危害？\",\"itemEventTrackJson\":\"{\\\"couponInfo\\\":{\\\"activityKey\\\":\\\"FP_6rypazf\\\",\\\"couponSource\\\":\\\"datamill\\\",\\\"couponKind\\\":1,\\\"discountDesc\\\":\\\"\\\",\\\"venderId\\\":\\\"0\\\",\\\"discount\\\":10.0,\\\"receiveEncryptedKey\\\":\\\"\\\",\\\"batchId\\\":1149090835,\\\"couponId\\\":\\\"557418726389\\\",\\\"couponStyle\\\":0,\\\"extMap\\\":{\\\"singleSkuCoupon\\\":\\\"0\\\"},\\\"couponType\\\":1,\\\"quota\\\":100.0,\\\"activityEndDate\\\":1746028799,\\\"linkUrl\\\":\\\"https://so.m.jd.com/list/couponSearch.action?couponbatch=1149090835&coupon_shopid=0\\\",\\\"equityText\\\":\\\"满100元减10元\\\",\\\"shopId\\\":\\\"0\\\",\\\"ruleId\\\":\\\"195302827\\\",\\\"limitStr\\\":\\\"仅可购买处方级鱼油立乐欣和立瑞欣相关商品\\\",\\\"tittle\\\":\\\"立乐欣&立瑞欣100-10\\\",\\\"activityStartDate\\\":1743411600,\\\"couponSourceDetail\\\":\\\"100115:1149090835:13:4011312\\\",\\\"plusFlag\\\":\\\"\\\",\\\"encryptedKey\\\":\\\"ufp8c4o9ufp5obn7895cb344bd11ddab\\\",\\\"received\\\":\\\"0\\\",\\\"businessLabel\\\":\\\"0\\\",\\\"couponModel\\\":-99,\\\"urlKey\\\":\\\"ufp8c4o9ufp5obn7895cb344bd11ddab\\\",\\\"ztResultCode\\\":200,\\\"bizTag\\\":\\\"0\\\"},\\\"contentType\\\":\\\"bestCoupon\\\"}\",\"couponStyle\":0,\"highlightColor\":\"00b4c4\",\"biz\":\"kbmyPopUpContent\",\"titleHighlight\":[\"「血脂调节」\"],\"discountStr\":\"¥10.0\",\"bottomJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&showTab=1&screenItemId=174&contentId=8a54f638d388261d8fdc82ac263c2083&contentType=bestCoupon&page_sourceid=JDKBMY&biz=kbmyPopUpContent\",\"contentType\":\"bestCoupon\",\"popUpJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&showTab=1&screenItemId=174&contentId=8a54f638d388261d8fdc82ac263c2083&contentType=bestCoupon&page_sourceid=JDKBMY_popUp&biz=kbmyPopUpContent\",\"imageType\":1}";
            }
            //记录已推送过标签最优优惠券
            jimRedisService.setEx(kbmyUserIsPopBestCouponKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(2, 0), TimeUnit.SECONDS);
            //设置id对应缓存
            String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, "8a54f638d388261d8fdc82ac263c2083");
            jimRedisService.setEx(popupKey, aaa, TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
            return JSON.parseObject(aaa, Map.class);
        }

        UserTagNewsDTO target = null;
        JSONObject couponBatch = null;
        Map resMap = null;

        final String kbmyUserIsPopBestCouponInfoKey = RobotRedisKeyUtil.getKBMYUserIsPopBestCouponInfoKey(screenItemId, userPin);
        //如果存在当日优惠券，直接使用
        boolean isHasCoupon = false;
        if (jimRedisService.exsits(kbmyUserIsPopBestCouponInfoKey)) {
            final String string = jimRedisService.get(kbmyUserIsPopBestCouponInfoKey);
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getCouponPopupInfo | 当日存在券pin:{},string:{}", userPin, string);
            JSONObject jsonObject = JSON.parseObject(string);

            final JSONObject userTag = jsonObject.getJSONObject("userTag");
            final JSONObject couponInfo = jsonObject.getJSONObject("couponInfo");
            //校验用户券是否失效
            // 查询主站券信息里的状态
            CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
            couponGeneralParam.setCouponIdList(Collections.singletonList(couponInfo.getString("couponId")));
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(userPin);
            couponGeneralParam.setUserInfo(userInfo);
            List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
            if (CollectionUtil.isNotEmpty(couponGenerals)) {
                CouponGeneral couponGeneral = couponGenerals.stream().findFirst().orElse(null);
                if (Objects.nonNull(couponGeneral)) {
                    boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponGeneral.getBeginTime(), couponGeneral.getEndTime());
                    if (!effectiveDate) {
                        isHasCoupon = true;
                    }
                    if (couponGeneral.getState() != 2) {
                        isHasCoupon = true;
                    }
                }
            }

            //券有效，进行赋值
            if (isHasCoupon) {
                target = userTag.toJavaObject(UserTagNewsDTO.class);
                couponBatch = couponInfo;
            }

        }
        //当日没券
        if (!isHasCoupon) {

            //使用用户标签查询优惠券
            List<String> userTagCode = screenToolClientService.getUserTagCode(userPin);
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getCouponPopupInfo | userTagCodes:{}", JSON.toJSONString(userTagCode));
            if (CollectionUtil.isEmpty(userTagCode)) {
                return null;
            }

            //用户标签查询到query词，如果重复不推送,无query词，不推送
            String hasExposeQueryWordsCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_NEW_USER_SHOW_CONTENT_KEY, userPin, screenItemId);

            //取用户个性化标签对应三级类目
            //三级类目查询优惠券（多个标签，轮换查询，只到有匹配到的）
            for (int i = 0; i < 3; i++) {
                UserTagNewsDTO personalTag = getUserTagNews(userTagCode, hasExposeQueryWordsCacheKey);
                if (Objects.isNull(personalTag)) {
                    return null;
                }

                String thirdCategoryId = personalTag.getThirdCategoryIds();
                if (StringUtil.isBlank(thirdCategoryId)) {
                    continue;
                }
                final String[] split = thirdCategoryId.split(",");
                List<String> category = Arrays.asList(split);
                if (CollectionUtil.isEmpty(category)) {
                    continue;
                }
                //去重并限制最大5个类目
                category = category.stream().distinct().limit(5).collect(Collectors.toList());
                Map<String, Object> param = new HashMap<>();
                param.put("pin", userPin);
                //预发ID
//                param.put("activityId", "BP-20241209-0001-beta");
//                param.put("appKey", "appKey");
                //线上
                param.put("activityId", "BP-20241226-0001");
                param.put("appKey", "dc337a1f9568497a");
                param.put("thirdCateList", category);
                param.put("clientType", "-1");
                param.put("uuid", "-1");
                param.put("openUUID", "-1");
                final List<Map<String, Object>> alphaCoupon = activityCouponService.getAlphaCoupon(param);
                if (CollectionUtils.isEmpty(alphaCoupon)) {
                    logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getCouponPopupInfo | pin:{},当前类目:{}无优惠券", userPin, thirdCategoryId);
                    continue;
                }

                for (Map<String, Object> stringObjectMap : alphaCoupon) {
                    if (!stringObjectMap.containsKey("batchInfo")) {
                        continue;
                    }
                    final JSONObject bestCouponInfo = JSON.parseObject((String) stringObjectMap.get("batchInfo"));
                    if (MapUtils.isEmpty(bestCouponInfo)) {
                        continue;
                    }

                    //根据券ID、三级类目查询凑单中台接口
                    //构造主搜搜索sku
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("thirdCategory", category);
                    jsonObject.put("pageSize", "3");
                    jsonObject.put("couponBatchId", bestCouponInfo.getString("batchId"));
                    Map<String, Object> checkParam = Maps.newHashMap();
                    checkParam.put("itemId", screenItemId);
                    checkParam.put("pin", userPin);
                    checkParam.put("jsonObject", jsonObject);
                    resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotJDCouponSearchSkuVega"));
                    if (MapUtils.isEmpty(resMap)) {
                        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getCouponPopupInfo | pin:{},couponBatchId:{},未查询到有效商品", userPin, bestCouponInfo.getString("batchId"));
                        continue;
                    }
                    target = personalTag;
                    couponBatch = bestCouponInfo;
                    break;
                }
                if (Objects.nonNull(target) && MapUtils.isNotEmpty(resMap) && MapUtils.isNotEmpty(couponBatch)) {
                    logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getCouponPopupInfo | pin:{} 无有效优惠券", userPin);
                    break;
                }
            }
        }

        if (target == null || MapUtils.isEmpty(couponBatch)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getCouponPopupInfo | pin:{} 无有效优惠券2", userPin);
            return null;
        }
        //有商品、发券
        BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon2(userPin, Collections.singletonList(convertParam(couponBatch)));

        final Map<String, Object> receiveCouponResult = buildShowCouponInfo(couponBatch, batchGetCouponResult);
        if (MapUtils.isEmpty(receiveCouponResult)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getCouponPopupInfo | pin:{}领取优惠券失败", userPin);
            return null;
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("userTag", target);
        jsonObject.put("couponInfo", couponBatch);

        //设置当日用户领取优惠券缓存
        jimRedisService.setEx(kbmyUserIsPopBestCouponInfoKey, JSON.toJSONString(jsonObject), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);


        Map<String, Object> couponMap = Maps.newHashMap();
        couponMap.put("title", "「" + target.getTagName() + "」点击领" + receiveCouponResult.get("discountPopStr") + "优惠 >");
        couponMap.put("titleHighlight", Collections.singletonList("「" + target.getTagName() + "」"));
        couponMap.put("content", target.getQuery());
        couponMap.put("highlightColor", "00b4c4");
        couponMap.put("contentType", "bestCoupon");
        couponMap.put("biz", ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        final String uuid = UuidUtils.getUUID();
        couponMap.put("popUpJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=bestCoupon" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        couponMap.put("bottomJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=bestCoupon" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        couponMap.put("image", "https://img12.360buyimg.com/imagetools/jfs/t1/225273/3/35110/5036/67618a38Fedc2d7c4/57ca53ea61d4659a.png");
        if (Objects.equals(2, robotFlag)) {
            couponMap.put("biz", ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            couponMap.put("popUpJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=bestCoupon" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            couponMap.put("bottomJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=bestCoupon" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        }
        couponMap.put("imageType", 1);
        //前端埋点json
        couponMap.put("itemEventTrackJson", getCouponTrackString("bestCoupon", couponBatch));
        couponMap.putAll(receiveCouponResult);
        //IM发送卡片需要，记录缓存加上，接口返回remove
        couponMap.put("cardInfo", jsonObject.toString());

        //记录已推送过标签最优优惠券
        jimRedisService.setEx(kbmyUserIsPopBestCouponKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(2, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(couponMap), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
        couponMap.remove("cardInfo");
        return couponMap;
    }

    private BatchBaseGetCouponParam convertParam(JSONObject jsonObject) {
        final String ruleId = jsonObject.getString("ruleId");
        final String encryptedKey = jsonObject.getString("encryptedKey");
        BatchBaseGetCouponParam param = new BatchBaseGetCouponParam();
        param.setRuleId(Long.valueOf(ruleId));
        param.setEncryptedKey(encryptedKey);
        return param;
    }


    private Map<String, Object> getMatchSkuPopupInfo(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);
        final String kbmyUserIsPopMatchDPGKey = RobotRedisKeyUtil.getKBMYUserIsPopMatchDPGKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(kbmyUserIsPopMatchDPGKey);
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | 已推送过搭配购，pin:{}", userPin);
            return null;
        }

        //白名单测试数据
        if (white_pins.contains(userPin)) {
            String example;
            if (Objects.equals(screenItemId, 169L)) {
                example = "{\"highlightColor\":\"00b4c4\",\"image\":\"https://img10.360buyimg.com/imagetools/jfs/t1/273138/14/13548/470237/67ea5014Fc1b5e95e/19118155abe016a7.png\",\"biz\":\"kbmySendContent\",\"cardInfo\":{\"dpgInfoDetail\":{\"diseaseName\":\"念珠菌性阴道炎\",\"dpgId\":1608334213314,\"mainGenericName\":\"妇科千金片\",\"matchGenericName\":\"氟康唑胶囊\",\"pharmacistReview\":\"妇科千金片具有清热除湿，益气化瘀的功效。氟康唑胶囊具有抗菌抑菌的作用。二者联用，可以念珠菌外阴阴道炎引起的外阴瘙痒，阴道分泌物异常等症状。\",\"saleTags\":\"清热除湿，抗菌抑菌\"},\"skuInfo\":{\"data\":[{\"commentcount_fuzzy\":\"20万+\",\"good\":\"99\",\"skuId\":\"100014470314\"},{\"commentcount_fuzzy\":\"10万+\",\"good\":\"99\",\"skuId\":\"2943850\"},{\"commentcount_fuzzy\":\"500+\",\"good\":\"100\",\"skuId\":\"10048134175304\"}]}},\"titleHighlight\":[\"「氟康唑胶囊」\"],\"bottomJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&screenItemId=169&contentId=739f8312775ce94db50abcbb27e953af&contentType=dpg&page_sourceid=JDKBMY&biz=kbmySendContent\",\"title\":\"「氟康唑胶囊」搭配什么药效果更好\",\"contentType\":\"dpg\",\"popUpJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&screenItemId=169&contentId=739f8312775ce94db50abcbb27e953af&contentType=dpg&page_sourceid=JDKBMY_popUp&biz=kbmySendContent\",\"imageType\":3,\"content\":\"治念珠菌性阴道炎，同时用妇科千金片更有效！\",\"itemEventTrackJson\":\"{\\\"contentType\\\":\\\"dpg\\\"}\"}";
            } else {
                example = "{\"highlightColor\":\"00b4c4\",\"image\":\"https://img10.360buyimg.com/imagetools/jfs/t1/273138/14/13548/470237/67ea5014Fc1b5e95e/19118155abe016a7.png\",\"biz\":\"kbmySendContent\",\"cardInfo\":{\"dpgInfoDetail\":{\"diseaseName\":\"念珠菌性阴道炎\",\"dpgId\":1608334213314,\"mainGenericName\":\"妇科千金片\",\"matchGenericName\":\"氟康唑胶囊\",\"pharmacistReview\":\"妇科千金片具有清热除湿，益气化瘀的功效。氟康唑胶囊具有抗菌抑菌的作用。二者联用，可以念珠菌外阴阴道炎引起的外阴瘙痒，阴道分泌物异常等症状。\",\"saleTags\":\"清热除湿，抗菌抑菌\"},\"skuInfo\":{\"data\":[{\"commentcount_fuzzy\":\"20万+\",\"good\":\"99\",\"skuId\":\"100014470314\"},{\"commentcount_fuzzy\":\"10万+\",\"good\":\"99\",\"skuId\":\"2943850\"},{\"commentcount_fuzzy\":\"500+\",\"good\":\"100\",\"skuId\":\"10048134175304\"}]}},\"titleHighlight\":[\"「氟康唑胶囊」\"],\"bottomJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&showTab=1&screenItemId=174&contentId=739f8312775ce94db50abcbb27e953af&contentType=dpg&page_sourceid=JDKBMY&biz=kbmyPopUpContent\",\"title\":\"「氟康唑胶囊」搭配什么药效果更好\",\"contentType\":\"dpg\",\"popUpJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&showTab=1&screenItemId=174&contentId=739f8312775ce94db50abcbb27e953af&contentType=dpg&page_sourceid=JDKBMY_popUp&biz=kbmyPopUpContent\",\"imageType\":3,\"content\":\"治念珠菌性阴道炎，同时用妇科千金片更有效！\",\"itemEventTrackJson\":\"{\\\"contentType\\\":\\\"dpg\\\"}\"}";
            }
            String popupKey11 = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, "739f8312775ce94db50abcbb27e953af");
            jimRedisService.setEx(popupKey11, example, TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
            //记录今天已推送过搭配购弹窗
            jimRedisService.setEx(kbmyUserIsPopMatchDPGKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(4, 0), TimeUnit.SECONDS);
            return JSON.parseObject(example, Map.class);
        }

        //查询用户处方
        final RxInfoParam rxInfoParam = new RxInfoParam();
        rxInfoParam.setUserPin(userPin);
        rxInfoParam.setPageIndex(1);
        rxInfoParam.setPageSize(50);
        rxInfoParam.setSkuOrderStatusList(Collections.singletonList("1"));
        final List<PatientRxInfoDTO> rxInfoList = rxCenterPatientExportServiceRpc.findRxInfoList(rxInfoParam);
        if (CollectionUtil.isEmpty(rxInfoList)) {
            logger.info("RobotHealt5hAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | pin:{}无处方列表", userPin);
            return null;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDate now = LocalDate.now();
        // 过滤出最近 7 天内的数据
        List<PatientRxInfoDTO> recentRxInfoList = rxInfoList.stream().filter(rxInfo -> {
            LocalDate rxDate = LocalDate.parse(rxInfo.getRxCreateTime(), formatter);
            return !rxDate.isBefore(now.minusDays(10));
        }).collect(Collectors.toList());
        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | 符合的处方：{}", JSON.toJSONString(recentRxInfoList));
        if (CollectionUtil.isEmpty(recentRxInfoList)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | pin:{}无有效处方", userPin);
            return null;
        }
        final String userKBMYHasRecommendDPGName = RobotRedisKeyUtil.getUserKBMYHasRecommendDPGName(userPin, screenItemId);
        final String s = jimRedisService.get(userKBMYHasRecommendDPGName);
        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | 已推荐搭配购名称:{}", s);
        List<String> strings = JSON.parseArray(s, String.class);
        if (CollectionUtils.isEmpty(strings)) {
            strings = new ArrayList<>();
        }
        String genericName = "";
        DpgInfoDetailDTO target = null;
        String mainGenericName = null;
        //查询搭配购商品
        outer:
        for (PatientRxInfoDTO patientRxInfoDTO : recentRxInfoList) {
            final List<PatientRxSkuDTO> rxSkuDTOS = patientRxInfoDTO.getRxSkuDTOS();
            for (PatientRxSkuDTO rxSkuDTO : rxSkuDTOS) {
                genericName = rxSkuDTO.getMedicineName();
                if (StringUtil.isBlank(genericName)) {
                    genericName = rxSkuDTO.getDrugName();
                }
                if (StringUtil.isBlank(genericName)) {
                    genericName = rxSkuDTO.getSkuName();
                }
                DpgDetailInfoQueryParam dpgDetailInfoQueryParam = new DpgDetailInfoQueryParam();
                dpgDetailInfoQueryParam.setGenericName(genericName);
                final List<DpgInfoDetailDTO> dpgInfoDetailDTOS = skuStockServiceRpc.queryDpgDetailInfo(dpgDetailInfoQueryParam);
                if (CollectionUtil.isEmpty(dpgInfoDetailDTOS)) {
                    continue;
                }
                for (DpgInfoDetailDTO dpgInfoDetailDTO : dpgInfoDetailDTOS) {
                    //如果两个字段赋值相反，先swap数据
                    if (Objects.equals(dpgInfoDetailDTO.getMainGenericName(), genericName)) {
                        dpgInfoDetailDTO.setMainGenericName(dpgInfoDetailDTO.getMatchGenericName());
                        dpgInfoDetailDTO.setMatchGenericName(genericName);
                    }
                    //如果该药品已搭配过，跳过
                    if (strings.contains(dpgInfoDetailDTO.getMainGenericName())) {
                        continue;
                    }
                    if (StringUtil.isBlank(dpgInfoDetailDTO.getDiseaseName())) {
                        continue;
                    }
                    //如果搭配药品的疾病和处方诊断结果一致则符合
                    final List<String> list1 = Arrays.stream(dpgInfoDetailDTO.getDiseaseName().split("[;；]")).map(String::trim).collect(Collectors.toList());
                    final List<String> list2 = Arrays.stream(patientRxInfoDTO.getDiagResult().split("[;；]")).map(String::trim).collect(Collectors.toList());

                    List<String> intersection = new ArrayList<>(list1);
                    intersection.retainAll(list2);
                    //交集不为空
                    if (CollectionUtil.isNotEmpty(intersection)) {
                        mainGenericName = dpgInfoDetailDTO.getMainGenericName();
                        strings.add(dpgInfoDetailDTO.getMainGenericName());
                        target = dpgInfoDetailDTO;
                        target.setDiseaseName(intersection.get(0));
                        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | 使用该处方pin:{},patientRxInfo:{},dpgInfoDetailDTO:{}", userPin, JSON.toJSONString(patientRxInfoDTO), JSON.toJSONString(dpgInfoDetailDTO));
                        break outer;
                    }
                }
            }
        }
        if (StringUtil.isBlank(mainGenericName)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | pin:{}当前无有效搭配购名称", userPin);
            return null;
        }
        //加入已推荐列表
        strings.add(mainGenericName);
        jimRedisService.setEx(userKBMYHasRecommendDPGName, JSON.toJSONString(strings), TimeUtil.getSecondsLeftToSometimeInADay(7, 0), TimeUnit.DAYS);

        //构造主搜搜索sku
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("key", mainGenericName);
        jsonObject.put("pageSize", "3");
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("jsonObject", jsonObject);
        final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotJDSearchSkuVega"));
        if (MapUtils.isEmpty(resMap)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | pin:{},通用名:{},未查询到有效商品", userPin, mainGenericName);
            return null;
        }

        JSONObject cardInfo = new JSONObject();
        cardInfo.put("dpgInfoDetail", target);
        cardInfo.put("skuInfo", resMap);

        //构造搭配购弹窗
        Map<String, Object> dpgPopupInfo = Maps.newHashMap();
        dpgPopupInfo.put("title", "「" + genericName + "」搭配什么药效果更好");
        dpgPopupInfo.put("titleHighlight", Collections.singleton("「" + genericName + "」"));
        dpgPopupInfo.put("content", "治" + target.getDiseaseName() + "，同时用" + mainGenericName + "更有效！");
        dpgPopupInfo.put("highlightColor", "00b4c4");
        dpgPopupInfo.put("contentType", "dpg");
        dpgPopupInfo.put("biz", ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        final String uuid = UuidUtils.getUUID();
        dpgPopupInfo.put("popUpJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=dpg" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        dpgPopupInfo.put("bottomJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=dpg" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode());
        dpgPopupInfo.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/255642/28/218/9375/67618a38F6843942c/dce194ca5bae98e1.png");
        if (Objects.equals(2, robotFlag)) {
            dpgPopupInfo.put("biz", ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            dpgPopupInfo.put("popUpJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=dpg" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            dpgPopupInfo.put("bottomJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=dpg" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            dpgPopupInfo.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/273138/14/13548/470237/67ea5014Fc1b5e95e/19118155abe016a7.png");
        }
        dpgPopupInfo.put("imageType", 3);
        //前端埋点json
        dpgPopupInfo.put("itemEventTrackJson", getTrackString("dpg"));
        dpgPopupInfo.put("cardInfo", cardInfo);

        //记录今天已推送过搭配购弹窗
        jimRedisService.setEx(kbmyUserIsPopMatchDPGKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(4, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(dpgPopupInfo), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        //弹窗内容移除卡片信息
        dpgPopupInfo.remove("cardInfo");
        return dpgPopupInfo;
    }

    private String getTrackString(String contentType) {
        if (StringUtil.isBlank(contentType)) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("contentType", contentType);
        return jsonObject.toString();
    }

    private String getCouponTrackString(String contentType, JSONObject couponInfo, FlowFeedResponse flowFeedResponse, String skuId) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("contentType", contentType);
        jsonObject.put("couponInfo", couponInfo);

        if (Objects.nonNull(flowFeedResponse)) {
            try {
                JSONObject recommend = new JSONObject();
                recommend.put("logId", flowFeedResponse.getLogId());
                recommend.put("reportABSet", flowFeedResponse.getReportABSet());
                recommend.put("item_id", skuId);
                recommend.put("item_type", "sku");
                recommend.put("timestamp", System.currentTimeMillis());
                recommend.put("senceCode", "flowSmartIM");
                recommend.put("position", "1");

                jsonObject.put("recommend", recommend);
            } catch (Throwable throwable) {
                logger.error(throwable.getMessage(), throwable);
            }
        }

        return jsonObject.toString();
    }

    private String getCouponTrackString(String contentType, JSONObject couponInfo) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("contentType", contentType);
        jsonObject.put("couponInfo", couponInfo);
        return jsonObject.toString();
    }


    /**
     * 获取用户慢病复购弹窗信息
     *
     * @param userPin 用户pin
     * @return 慢病复购弹窗信息
     */
    private Map<String, Object> getChronicDiseaseRepurchasePopupInfo(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);
        long start = System.currentTimeMillis();
        try {
            if (StringUtil.isBlank(userPin)) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->入参userPin为空！");
                return null;
            }

//            if (white_pins.contains(userPin)) {
//                String aaa;
//                if (Objects.equals(screenItemId, 169L)) {
//                    aaa = "{\"image\":\"https://img12.360buyimg.com/imagetools/jfs/t1/225273/3/35110/5036/67618a38Fedc2d7c4/57ca53ea61d4659a.png\",\"discount\":9.5,\"title\":\"「双氯芬酸钠缓释片」点击领9.5折优惠 >\",\"content\":\"限时福利，看看比之前购买能省多少钱！\",\"couponStyle\":3,\"itemEventTrackJson\":\"{\\\"couponInfo\\\":{\\\"activityKey\\\":\\\"FP_666qzfd\\\",\\\"couponSource\\\":\\\"datamill\\\",\\\"couponKind\\\":1,\\\"discountDesc\\\":\\\"{\\\\\\\"high\\\\\\\":\\\\\\\"10\\\\\\\",\\\\\\\"info\\\\\\\":[{\\\\\\\"quota\\\\\\\":\\\\\\\"1\\\\\\\",\\\\\\\"discount\\\\\\\":\\\\\\\"0.95\\\\\\\"}]}\\\",\\\"venderId\\\":\\\"0\\\",\\\"discount\\\":0.05,\\\"receiveEncryptedKey\\\":\\\"\\\",\\\"batchId\\\":1230359965,\\\"couponId\\\":\\\"557448960141\\\",\\\"couponStyle\\\":3,\\\"extMap\\\":{\\\"matchCoupon\\\":\\\"1\\\",\\\"singleSkuCoupon\\\":\\\"0\\\",\\\"msbybt\\\":\\\"0\\\"},\\\"modelFlag\\\":\\\"BP-20250106-0001#BP-20250106-0001#null:null:null:null:null#null:null:BP-20250106-0001#ACT-20250106-0001#ACT-20250106-0001#null:null:null:null#null#24#SF_DATA_MILL_COUPON\\\",\\\"couponType\\\":1,\\\"quota\\\":1.0,\\\"activityEndDate\\\":1748102399,\\\"linkUrl\\\":\\\"https://so.m.jd.com/list/couponSearch.action?couponbatch=1230359965&coupon_shopid=0\\\",\\\"equityText\\\":\\\"满1元享95折\\\",\\\"shopId\\\":\\\"0\\\",\\\"ruleId\\\":\\\"189052318\\\",\\\"limitStr\\\":\\\"仅可购买医药部分商品\\\",\\\"tittle\\\":\\\"老客95折2-5月4\\\",\\\"activityStartDate\\\":1739894400,\\\"couponSourceDetail\\\":\\\"100115:1230359965:3:3794197\\\",\\\"plusFlag\\\":\\\"\\\",\\\"encryptedKey\\\":\\\"ucpdc9obu3p1o7n0bc9eb069304fd779\\\",\\\"received\\\":\\\"0\\\",\\\"businessLabel\\\":\\\"0\\\",\\\"couponModel\\\":-99,\\\"urlKey\\\":\\\"ucpdc9obu3p1o7n0bc9eb069304fd779\\\",\\\"ztResultCode\\\":200,\\\"bizTag\\\":\\\"0\\\"},\\\"contentType\\\":\\\"drugRepurchase_discount\\\"}\",\"highlightColor\":\"00b4c4\",\"biz\":\"kbmyPopUpContent\",\"titleHighlight\":[\"「双氯芬酸钠缓释片」\"],\"discountStr\":\"9.5折\",\"bottomJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&screenItemId=169&contentId=2ca56661de61e36df4508bf36bc1856b&contentType=drugRepurchase_discount&page_sourceid=JDKBMY&biz=kbmyPopUpContent\",\"imageType\":1,\"contentType\":\"drugRepurchase_discount\",\"popUpJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&screenItemId=169&contentId=2ca56661de61e36df4508bf36bc1856b&contentType=drugRepurchase_discount&page_sourceid=JDKBMY_popUp&biz=kbmyPopUpContent\"}";
//                } else {
//                    aaa = "{\"image\":\"https://img12.360buyimg.com/imagetools/jfs/t1/225273/3/35110/5036/67618a38Fedc2d7c4/57ca53ea61d4659a.png\",\"discount\":9.5,\"title\":\"「双氯芬酸钠缓释片」点击领9.5折优惠 >\",\"content\":\"限时福利，看看比之前购买能省多少钱！\",\"couponStyle\":3,\"itemEventTrackJson\":\"{\\\"couponInfo\\\":{\\\"activityKey\\\":\\\"FP_666qzfd\\\",\\\"couponSource\\\":\\\"datamill\\\",\\\"couponKind\\\":1,\\\"discountDesc\\\":\\\"{\\\\\\\"high\\\\\\\":\\\\\\\"10\\\\\\\",\\\\\\\"info\\\\\\\":[{\\\\\\\"quota\\\\\\\":\\\\\\\"1\\\\\\\",\\\\\\\"discount\\\\\\\":\\\\\\\"0.95\\\\\\\"}]}\\\",\\\"venderId\\\":\\\"0\\\",\\\"discount\\\":0.05,\\\"receiveEncryptedKey\\\":\\\"\\\",\\\"batchId\\\":1230359965,\\\"couponId\\\":\\\"557448960141\\\",\\\"couponStyle\\\":3,\\\"extMap\\\":{\\\"matchCoupon\\\":\\\"1\\\",\\\"singleSkuCoupon\\\":\\\"0\\\",\\\"msbybt\\\":\\\"0\\\"},\\\"modelFlag\\\":\\\"BP-20250106-0001#BP-20250106-0001#null:null:null:null:null#null:null:BP-20250106-0001#ACT-20250106-0001#ACT-20250106-0001#null:null:null:null#null#24#SF_DATA_MILL_COUPON\\\",\\\"couponType\\\":1,\\\"quota\\\":1.0,\\\"activityEndDate\\\":1748102399,\\\"linkUrl\\\":\\\"https://so.m.jd.com/list/couponSearch.action?couponbatch=1230359965&coupon_shopid=0\\\",\\\"equityText\\\":\\\"满1元享95折\\\",\\\"shopId\\\":\\\"0\\\",\\\"ruleId\\\":\\\"189052318\\\",\\\"limitStr\\\":\\\"仅可购买医药部分商品\\\",\\\"tittle\\\":\\\"老客95折2-5月4\\\",\\\"activityStartDate\\\":1739894400,\\\"couponSourceDetail\\\":\\\"100115:1230359965:3:3794197\\\",\\\"plusFlag\\\":\\\"\\\",\\\"encryptedKey\\\":\\\"ucpdc9obu3p1o7n0bc9eb069304fd779\\\",\\\"received\\\":\\\"0\\\",\\\"businessLabel\\\":\\\"0\\\",\\\"couponModel\\\":-99,\\\"urlKey\\\":\\\"ucpdc9obu3p1o7n0bc9eb069304fd779\\\",\\\"ztResultCode\\\":200,\\\"bizTag\\\":\\\"0\\\"},\\\"contentType\\\":\\\"drugRepurchase_discount\\\"}\",\"highlightColor\":\"00b4c4\",\"biz\":\"kbmyPopUpContent\",\"titleHighlight\":[\"「双氯芬酸钠缓释片」\"],\"discountStr\":\"9.5折\",\"bottomJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&showTab=1&screenItemId=174&contentId=2ca56661de61e36df4508bf36bc1856b&contentType=drugRepurchase_discount&page_sourceid=JDKBMY&biz=kbmyPopUpContent\",\"imageType\":1,\"contentType\":\"drugRepurchase_discount\",\"popUpJumpUrl\":\"https://im.healthjd.com/chat/robotPro?jdreactkey=JDReactAIRobotInquiry&jdreactapp=JDReactAIRobotInquiry&rn_transparentenable=true&disableReuse=true&hy_entry=ChatBot_Medlib&showTab=1&screenItemId=174&contentId=2ca56661de61e36df4508bf36bc1856b&contentType=drugRepurchase_discount&page_sourceid=JDKBMY_popUp&biz=kbmyPopUpContent\"}";
//                }
//                return JSON.parseObject(aaa, Map.class);
//            }


            // 查询历史购药信息
            MedicationHistoryDTO medicationHistory = getMedicationHistory(userPin);
            if (Objects.isNull(medicationHistory) || CollectionUtil.isEmpty(medicationHistory.getOrderContentDTOList())) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->不存在历史购药列表！pin={}", userPin);
                return null;
            }
            // 限制查询：8天内同pin不推相同通用名的用药提醒
            String cacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchasePopupDisplayCahceKey(screenItemId, userPin, medicationHistory.getGenericName());
            if (jimRedisService.exsits(cacheKey)) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->8天内同pin不推相同通用名的用药提醒！pin={}, 通用名={}", userPin, medicationHistory.getGenericName());
                return null;
            }
            // 主商品skuId筛选
            List<OrderContentDTO> orderContentDTOList = medicationHistory.getOrderContentDTOList();
            Optional<OrderContentDTO> optionalOrderContent = orderContentDTOList.stream().filter(o -> (Objects.nonNull(o.getGenericName()) && Objects.equals(o.getGenericName(), medicationHistory.getGenericName()))).findFirst();
            if (!optionalOrderContent.isPresent()) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->没有匹配到到主skuId！pin={} 主通用名genericName={}", userPin, medicationHistory.getGenericName());
                return null;
            }
            // 主skuId相关信息
            OrderContentDTO orderContentDTO = optionalOrderContent.get();
            // 子skuId列表相关信息
            OrderContentDTO finalOrderContentDTO = orderContentDTO;
            List<OrderContentDTO> subOrderContentList = orderContentDTOList.stream().filter(o -> (Objects.nonNull(o.getSkuId()) && !Objects.equals(o.getSkuId(), finalOrderContentDTO.getSkuId()))).collect(Collectors.toList());
            // 查询用户地址
            AddressInfoDTO addressInfo = getUserAddressInfo(userPin);
            if (Objects.isNull(addressInfo)) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->没有查询用户地址！pin={}", userPin);
                return null;
            }
            // 查询5个同品skuId
            List<DrugSkuSimpleDTO> drugSkuSimpleDTOS = getSkuId(medicationHistory.getDrugId(), addressInfo, userPin);
            List<String> skuIdList = drugSkuSimpleDTOS.stream().map(d -> d.getSkuId().toString()).collect(Collectors.toList());
            skuIdList.add(orderContentDTO.getSkuId());
            Set<String> skuIdSet = new HashSet<>(skuIdList);
            // 校验是否存在上柜sku
            Map<String, Map<String, String>> isOnSale = getSkuIdListOnSaleResult(skuIdSet);
            if (Objects.isNull(isOnSale) || CollectionUtil.isEmpty(skuIdSet)) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->不存在上架的sku！pin={}", userPin);
                return null;
            }
            // 校验是否存在有库存sku
            Boolean isStock = getSkuIdListStockResult(skuIdSet, addressInfo);
            if (!isStock) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->不存有库存的sku！pin={}", userPin);
                return null;
            }
            // 校验是否有价格
            Map<String, ProductInfo> priceInfo = getSkuIdListPriceResult(skuIdSet, userPin);
            if (Objects.isNull(priceInfo)) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->不存在有价格的sku！pin={}", userPin);
                return null;
            }
            skuIdSet = priceInfo.keySet();
            if (!skuIdSet.contains(orderContentDTO.getSkuId())) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->主sku不满足条件，则从同品sku取一个作为主sku展示!");
                List<String> returnSkuIdList = new ArrayList<>(skuIdSet);
                List<DrugSkuSimpleDTO> f = drugSkuSimpleDTOS.stream().filter(d -> d.getSkuId().toString().equals(returnSkuIdList.get(0))).collect(Collectors.toList());
                if (CollectionUtil.isEmpty(f) || Objects.isNull(f.get(0)) || Objects.isNull(isOnSale.get(returnSkuIdList.get(0)))) {
                    logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->同品sku信息异常！pin={}", userPin);
                    return null;
                }
                orderContentDTO = new OrderContentDTO();
                orderContentDTO.setSkuId(returnSkuIdList.get(0));
                orderContentDTO.setSkuImg(isOnSale.get(returnSkuIdList.get(0)).get("img_dfs_url"));
                orderContentDTO.setGenericName(f.get(0).getGenericName());
            }
            //前端埋点json
            Map<String, Object> eventTrack = new HashMap<>();
            // 查询优惠券信息
            Map<String, Object> couponInfo = getCouponResult(skuIdSet, userPin, orderContentDTO, eventTrack);
            // 构建慢病用药提醒弹出数据
            Map<String, Object> popUpInfo = buildPopUpInfo(userPin, medicationHistory, couponInfo, orderContentDTO, subOrderContentList, priceInfo, eventTrack, robotFlag);
            // 8天内同pin不推相同通用名的用药提醒
            jimRedisService.setEx(cacheKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(8, 0), TimeUnit.SECONDS);
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->提醒弹窗实时查询完成，缓存弹窗数据！cacheKey={}", cacheKey);

            return popUpInfo;
        } catch (Exception e) {
            logger.error("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->error=", e);
        } finally {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->elapsedTime={}ms", System.currentTimeMillis() - start);
        }
        return null;
    }

    /**
     * 获取用户历史购药信息
     *
     * @param userPin 用户pin
     * @return 历史购药信息
     */
    private MedicationHistoryDTO getMedicationHistory(String userPin) {
        MedicationHistoryReq medicationHistoryReq = new MedicationHistoryReq();
        medicationHistoryReq.setPin(userPin);
        List<MedicationHistoryDTO> medicationHistoryList = laputaBaseServiceRpc.queryMedicationHistoryList(medicationHistoryReq);
        if (CollectionUtil.isEmpty(medicationHistoryList)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->getChronicDiseaseRepurchasePopupInfo->历史购药列表为空！pin={}", userPin);
            return null;
        }
        List<MedicationHistoryDTO> filterResult = new ArrayList<>();
        // 过滤药品剩余天数0<=D<=7且剩余天数最小的记录, 且没有提醒卡片弹出过两次
        for (MedicationHistoryDTO medicationHistory : medicationHistoryList) {
            if (medicationHistory.getRemainingDays() >= -3 && medicationHistory.getRemainingDays() <= 10 && Objects.nonNull(medicationHistory.getDrugId()) && Objects.nonNull(medicationHistory.getSkuId())) {
                if (Objects.nonNull(medicationHistory.getThirdCate()) && cateList.contains(medicationHistory.getThirdCate())) {
                    String cacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchasePopupDisplayCahceKey(screenItemId, userPin, medicationHistory.getGenericName());
                    if (jimRedisService.exsits(cacheKey)) {
                        logger.info("RobotHealthAssistantOpenScreenKBMYVega->getMedicationHistory->该药品的提醒卡片已经弹出过！药品={}, pin={}", medicationHistory.getGenericName(), userPin);
                    } else {
                        filterResult.add(medicationHistory);
                    }
                } else {
                    logger.info("RobotHealthAssistantOpenScreenKBMYVega->getMedicationHistory->该药品三级类目不满足！药品={}, 三级类目={}, pin={}", medicationHistory.getGenericName(), medicationHistory.getThirdCate(), userPin);
                }
            }
        }
        if (CollectionUtil.isEmpty(filterResult)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->getMedicationHistory->按条件筛选后历史购药列表为空！pin={}", userPin);
            return null;
        }
        Optional<MedicationHistoryDTO> medicationHistoryFilter = filterResult.stream().min(Comparator.comparingInt(MedicationHistoryDTO::getRemainingDays));
        if (!medicationHistoryFilter.isPresent()) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->getMedicationHistory->没有满足规则的历史购药记录！pin={}", userPin);
            return null;
        }
        return medicationHistoryFilter.get();
    }

    /**
     * 获取用户地址
     *
     * @param userPin 用户pin
     * @return 用户地址信息
     */
    private AddressInfoDTO getUserAddressInfo(String userPin) {
        List<AddressInfoDTO> addressInfoDTOS = addressInfoExportRpc.queryAddressList(userPin);
        AddressInfoDTO addressInfoDTO = null;
        if (CollectionUtil.isNotEmpty(addressInfoDTOS)) {
            addressInfoDTO = addressInfoDTOS.stream().filter(AddressInfoDTO::isAddressDefault).findFirst().orElse(null);
            if (Objects.isNull(addressInfoDTO)) {
                //默认地址为空,取第一个地址
                addressInfoDTO = addressInfoDTOS.stream().findFirst().orElse(null);
            }
        }
        return addressInfoDTO;
    }

    /**
     * 获取drugId同品的sku信息
     *
     * @param drugId      药品id
     * @param addressInfo 用户地址信息
     * @param userPin     用户pin
     * @return skuId集合
     */
    private List<DrugSkuSimpleDTO> getSkuId(String drugId, AddressInfoDTO addressInfo, String userPin) {
        List<DrugSkuSimpleDTO> drugSkuSimpleDTOS = new ArrayList<>();
        DrugConvertToSkuQueryDTO drugConvertToSkuQuery = new DrugConvertToSkuQueryDTO();
        // 不传地址不会校验库存，传了直接校验库存了，同时这个接口会校验上柜状态
        if (Objects.nonNull(addressInfo)) {
            AreaParamDTO areaParam = new AreaParamDTO();
            areaParam.setCountyId(addressInfo.getCountyId());
            areaParam.setProvinceId(addressInfo.getProvinceId());
            areaParam.setCityId(addressInfo.getCityId());
            areaParam.setTownId(addressInfo.getTownId());
            drugConvertToSkuQuery.setAreaParam(areaParam);
        }
        Set<Long> drugIdSet = new HashSet<>();
        drugIdSet.add(Long.valueOf(drugId));
        drugConvertToSkuQuery.setDrugIdSet(drugIdSet);
        Map<Long, List<DrugSkuSimpleDTO>> drugSkuSimpleDTOMap = bPDrugSkuQueryExportRpc.drugConvertToSku(drugConvertToSkuQuery, userPin);
        if (MapUtils.isNotEmpty(drugSkuSimpleDTOMap)) {
            List<DrugSkuSimpleDTO> drugMappingSkuList = drugSkuSimpleDTOMap.values().stream()
                    .flatMap(List::stream).filter(Objects::nonNull)
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(drugMappingSkuList)) {
                if (drugMappingSkuList.size() <= 5) {
                    drugSkuSimpleDTOS.addAll(drugMappingSkuList);
                } else {
                    drugSkuSimpleDTOS.addAll(drugMappingSkuList.subList(0, 5));
                }
            }
        }
        return drugSkuSimpleDTOS;
    }

    /**
     * 查询商品是否上架
     *
     * @param skuIdSet sku集合
     * @return 是否上架
     */
    private Map<String, Map<String, String>> getSkuIdListOnSaleResult(Set<String> skuIdSet) {
        Request<String> request = RequestBuilder.newBuilder(Language.ZH, "health_newnethpfront")
                .skuIds(skuIdSet)
                .site(Site.JD_COM)
                .language(Language.ZH)
                .terminal(Terminal.PC)
                .build();
        CrsResult<String, Map<String, String>> crsResult = productRpc.querySku(request);
        if (Objects.isNull(crsResult) || !crsResult.isSuccess()) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->不存在上架skuId！skuIdList={}", skuIdSet);
            return null;
        }
        logger.info("RobotHealthAssistantOpenScreenKBMYVega->crsResult={}", JsonUtil.toJSONString(crsResult));
        for (Map.Entry<String, Map<String, String>> crs : crsResult.getResultMap().entrySet()) {
            if (Objects.isNull(crs.getValue().get("sku_status")) || !Objects.equals("1", crs.getValue().get("sku_status"))) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->存在下架skuId！skuId={}", crs.getKey());
                skuIdSet.remove(crs.getKey());
            }
        }
        return crsResult.getResultMap();
    }

    /**
     * 获取sku库存信息
     *
     * @param skuIdSet    sku集合
     * @param addressInfo 用户地址信息
     * @return 是否有库存
     */
    private Boolean getSkuIdListStockResult(Set<String> skuIdSet, AddressInfoDTO addressInfo) {
        AreaStockStateGlobalParam areaStockStateGlobalParam = new AreaStockStateGlobalParam();
        List<SkuNumParam> skuNumList = new ArrayList<>();
        for (String skuId : skuIdSet) {
            SkuNumParam skuNumParam = new SkuNumParam();
            skuNumParam.setNum(1);
            skuNumParam.setSkuId(Long.valueOf(skuId));
            skuNumList.add(skuNumParam);
        }
        areaStockStateGlobalParam.setSkuNumList(skuNumList);
        if (Objects.nonNull(addressInfo)) {
            AreaParam areaParam = new AreaParam();
            areaParam.setStateId(156);
            areaParam.setCountyId(addressInfo.getCountyId());
            areaParam.setProvinceId(addressInfo.getProvinceId());
            areaParam.setCityId(addressInfo.getCityId());
            areaParam.setTownId(addressInfo.getTownId());
            areaStockStateGlobalParam.setAreaParam(areaParam);
        }
        areaStockStateGlobalParam.setChannelId(1);
        Map<String, Map<String, String>> rpcResult = areaStockStateExportRpc.queryAreaStockStateGlobal(areaStockStateGlobalParam);
        if (MapUtils.isEmpty(rpcResult)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->不存在有库存的skuId！skuIdList={}", skuIdSet);
            return false;
        }
        // 有货状态 33:有货（现货），39:有货（在途），40:有货（可配货）
        List<String> isStockStatusList = new ArrayList<>(Arrays.asList("33", "39", "40"));
        for (Map.Entry<String, Map<String, String>> rpcResultEntry : rpcResult.entrySet()) {
            if (Objects.isNull(rpcResultEntry.getValue().get("a")) || !isStockStatusList.contains(rpcResultEntry.getValue().get("a"))) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->存在没有有库存的skuId！skuId={}，stockStatus={}", rpcResultEntry.getKey(), rpcResultEntry.getValue().get("a"));
                skuIdSet.remove(rpcResultEntry.getKey());
            }
        }
        return CollectionUtil.isNotEmpty(skuIdSet);
    }

    /**
     * 查询商品是否有价格
     *
     * @param skuIdSet sku集合
     * @param userPin  用户pin
     * @return 价格信息
     */
    private Map<String, ProductInfo> getSkuIdListPriceResult(Set<String> skuIdSet, String userPin) {
        Map<String, ProductInfo> productInfoMap = browseHistoryApiRpc.getProductInfoIncludePrice(new ArrayList<>(skuIdSet), userPin);
        if (MapUtils.isEmpty(productInfoMap)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->不存在有价格的skuId！userPin={}, skuIdList={}", userPin, skuIdSet);
            return null;
        }
        Map<String, ProductInfo> productInfoMapResult = new HashMap<>();
        for (Map.Entry<String, ProductInfo> productInfoMapEntry : productInfoMap.entrySet()) {
            if (Objects.nonNull(productInfoMapEntry.getValue().getShowPrice())) {
                productInfoMapResult.put(productInfoMapEntry.getKey(), productInfoMapEntry.getValue());
            } else {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->存在没有价格的skuId！skuId={}, skuInfo={}", productInfoMapEntry.getKey(), productInfoMapEntry.getValue());
            }
        }
        return productInfoMapResult;
    }

    /**
     * 判断是否有优惠券优惠
     *
     * @param skuIdSet        sku集合
     * @param userPin         用户pin
     * @param orderContentDTO 主skuId信息
     * @return 是否有优惠
     */
    private Map<String, Object> getCouponResult(Set<String> skuIdSet, String userPin, OrderContentDTO orderContentDTO, Map<String, Object> eventTrack) {
        Map<String, Object> couponResultMap = new HashMap<>();
        Map<String, Object> param = new HashMap<>();
        param.put("pin", userPin);
        param.put("skuIdList", new ArrayList<>(skuIdSet));
        String alphaCouponConfig = duccUtil.getStringConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "alphaCouponConfig", "");
        if (StringUtil.isNotBlank(alphaCouponConfig)) {
            Map<String, String> alphaCouponMap = JsonUtil.parseObject(alphaCouponConfig, Map.class);
            param.put("activityId", alphaCouponMap.get("activityId"));
            param.put("appKey", alphaCouponMap.get("appKey"));
        } else {
            param.put("activityId", "BP-20250106-0001");
            param.put("appKey", "dc337a1f9568497a");
        }
        param.put("clientType", "-1");
        param.put("uuid", "-1");
        param.put("openUUID", "-1");
        param.put("clientIp", IpUtil.getInet4AddressNoException());
        List<Map<String, Object>> alphaCouponList = activityCouponService.getAlphaCoupon(param);
        if (CollectionUtil.isEmpty(alphaCouponList)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->getCouponResult->没有查到优惠券信息！userPin={}, getAlphaCouponParam={}", userPin, JsonUtil.toJSONString(param));
            return couponResultMap;
        }
        // 筛选历史购药主skuId优惠券信息
        Optional<Map<String, Object>> mainSkuIdAlphaCouponInfoOptional = alphaCouponList.stream()
                .filter(alphaCouponItemMap -> (alphaCouponItemMap.containsKey("skuId")
                        && Objects.nonNull(alphaCouponItemMap.get("batchInfo"))
                        && StringUtil.isNotBlank(alphaCouponItemMap.get("batchInfo").toString())
                        && CollectionUtil.isNotEmpty(JsonUtil.parseArray(alphaCouponItemMap.get("batchInfo").toString(), Map.class))
                        && Objects.nonNull(orderContentDTO)
                        && Objects.equals(alphaCouponItemMap.get("skuId").toString(), orderContentDTO.getSkuId())))
                .findFirst();
        // 筛选同品skuId优惠券信息
        Optional<Map<String, Object>> sameSkuIdAlphaCouponInfoOptional = alphaCouponList.stream()
                .filter(alphaCouponItemMap -> (alphaCouponItemMap.containsKey("skuId")
                        && Objects.nonNull(alphaCouponItemMap.get("batchInfo"))
                        && StringUtil.isNotBlank(alphaCouponItemMap.get("batchInfo").toString())
                        && CollectionUtil.isNotEmpty(JsonUtil.parseArray(alphaCouponItemMap.get("batchInfo").toString(), Map.class))))
                .findFirst();
        // 优先选择历史购药主skuId的优惠券
        Map<String, Object> finalCouponInfoMap = null;
        if (mainSkuIdAlphaCouponInfoOptional.isPresent()) {
            finalCouponInfoMap = mainSkuIdAlphaCouponInfoOptional.get();
        } else if (sameSkuIdAlphaCouponInfoOptional.isPresent()) {
            finalCouponInfoMap = sameSkuIdAlphaCouponInfoOptional.get();
        }
        if (Objects.isNull(finalCouponInfoMap) || Objects.isNull(finalCouponInfoMap.get("batchInfo"))) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega->getCouponResult->不存在满足规则的优惠券！userPin={}", userPin);
            return couponResultMap;
        }
        // 根据最优券规则，取第一个优惠券信息
        logger.info("RobotHealthAssistantOpenScreenKBMYVega->getCouponResult->finalCouponInfoMap={}", JsonUtil.toJSONString(finalCouponInfoMap));
        JSONArray alphaCouponArray = JSON.parseArray(finalCouponInfoMap.get("batchInfo").toString());
        if (Objects.nonNull(alphaCouponArray) && Objects.nonNull(alphaCouponArray.get(0))) {
            JSONObject batchInfoJsonObject = (JSONObject) alphaCouponArray.get(0);
            Map<String, Object> batchGetCouponResult = getReceiveCouponResult(userPin, batchInfoJsonObject);
            if (MapUtils.isNotEmpty(batchGetCouponResult)) {
                eventTrack.put("couponInfo", batchInfoJsonObject);
                return batchGetCouponResult;
            }
        }
        return couponResultMap;
    }

    private Map<String, Object> buildShowCouponInfo(JSONObject batchInfoJsonObject, BatchGetCouponResult batchGetCouponResult) {
        Map<String, Object> couponResultMap = new HashMap<>();
        //发失败，快速结束
        if (batchGetCouponResult == null
                || batchGetCouponResult.getBaseResult() == null
                || 100 != batchGetCouponResult.getBaseResult().getResultCode()) {
            return null;
        }

        CouponInfo couponInfo = null;
        Map<String, GetCouponResult> getCouponResults = batchGetCouponResult.getGetCouponResults();
        if (MapUtils.isNotEmpty(getCouponResults)) {
            Collection<GetCouponResult> values = getCouponResults.values();
            if (CollectionUtil.isNotEmpty(values)) {
                for (GetCouponResult value : values) {
                    BaseResult baseResult = value.getBaseResult();
                    if (baseResult != null && 999 == baseResult.getResultCode()) {
                        List<CouponInfo> couponInfoList = value.getCouponInfoList();
                        if (CollectionUtil.isNotEmpty(couponInfoList)) {
                            couponInfo = couponInfoList.stream().findFirst().orElse(null);
                        }
                    }
                }
            }
        }
        if (couponInfo == null) {
            return null;
        }
        final Integer couponStyle = batchInfoJsonObject.getInteger("couponStyle");

        couponResultMap.put("couponStyle", couponStyle);
        couponResultMap.put("batchId", batchInfoJsonObject.getLongValue("batchId"));
        batchInfoJsonObject.put("couponId", couponInfo.getCouponId());

        if (Objects.equals(couponStyle, 3)) {
            final JSONObject discountDesc1 = batchInfoJsonObject.getJSONObject("discountDesc");
            if (MapUtils.isEmpty(discountDesc1)) {
                logger.info("RobotHealthAssistantOpenScreenKBMYVega -> buildShowCouponInfo | 优惠券信息discountDesc字段为空");
                return couponResultMap;
            }

            final JSONArray info = discountDesc1.getJSONArray("info");
            if (CollectionUtil.isEmpty(info)) {
                return couponResultMap;
            }

            final JSONObject desc = (JSONObject) info.get(0);

            BigDecimal z = new BigDecimal(desc.getString("discount")).multiply(BigDecimal.valueOf(10)).stripTrailingZeros();
            couponResultMap.put("discountStr", z + "折");
            couponResultMap.put("discountPopStr", z + "折");
            couponResultMap.put("discount", z);
            couponResultMap.put("discountDesc", "满" + desc.get("quota") + "享" + z + "折");

        }

        if (Objects.equals(couponStyle, 0)) {
            couponResultMap.put("discountStr", "¥" + batchInfoJsonObject.get("discount"));
            couponResultMap.put("discountPopStr", batchInfoJsonObject.get("discount") + "元");
            couponResultMap.put("discount", batchInfoJsonObject.get("discount"));
            if (Objects.nonNull(batchInfoJsonObject.get("quota"))) {
                couponResultMap.put("discountDesc", "满" + batchInfoJsonObject.get("quota") + "减" + batchInfoJsonObject.get("discount"));
            }
        }
        return couponResultMap;
    }

    /**
     * 领券并返回券信息
     *
     * @param userPin
     * @param batchInfoJsonObject
     * @return
     */
    private Map<String, Object> getReceiveCouponResult(String userPin, JSONObject batchInfoJsonObject) {
        Map<String, Object> couponResultMap = new HashMap<>();
        BatchBaseGetCouponParam batchBaseGetCouponParam = new BatchBaseGetCouponParam();
        batchBaseGetCouponParam.setRuleId(batchInfoJsonObject.getLong("ruleId"));
        batchBaseGetCouponParam.setEncryptedKey(batchInfoJsonObject.getString("encryptedKey"));
        BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon2(userPin, Collections.singletonList(batchBaseGetCouponParam));
        if (Objects.nonNull(batchGetCouponResult) && Objects.nonNull(batchGetCouponResult.getBaseResult())
                && 100 == batchGetCouponResult.getBaseResult().getResultCode() && MapUtils.isNotEmpty(batchGetCouponResult.getGetCouponResults())) {
            // 过滤领取成功的单个券信息
            List<CouponInfo> batchCouponInfoList = batchGetCouponResult.getGetCouponResults().values()
                    .stream().filter(couponResult -> (Objects.nonNull(couponResult.getBaseResult())
                            && 999 == couponResult.getBaseResult().getResultCode()
                            && Objects.nonNull(couponResult.getCouponInfoList())))
                    .flatMap(couponResult -> couponResult.getCouponInfoList().stream())
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(batchCouponInfoList)) {
                // 领取成功记一下缓存，用来判断用户账户下是否有这个券
                final CouponInfo couponInfo = batchCouponInfoList.get(0);
                //couponResultMap.put("batchId", couponInfo.getBatchId());
                couponResultMap.put("batchId", couponInfo.getBatchIdLong());
                batchInfoJsonObject.put("couponId", couponInfo.getCouponId());
                String getCouponBatchId = String.valueOf(couponInfo.getBatchIdLong());
                logger.info("RobotHealthAssistantOpenScreenKBMYVega->优惠券领取成功！userPin={}, getCouponBatchId={}", userPin, getCouponBatchId);
                couponResultMap.put("couponStyle", batchInfoJsonObject.get("couponStyle"));
                if (Objects.equals(batchInfoJsonObject.get("couponStyle"), 3)) {
                    if (Objects.nonNull(batchInfoJsonObject.get("discountDesc")) && StringUtil.isNotBlank(batchInfoJsonObject.get("discountDesc").toString())) {
                        Map<String, Object> discountDesc = JsonUtil.parseObject(batchInfoJsonObject.get("discountDesc").toString());
                        if (Objects.nonNull(discountDesc.get("info"))) {
                            List<Map<String, Object>> discountInfo = (List<Map<String, Object>>) discountDesc.get("info");
                            if (CollectionUtil.isNotEmpty(discountInfo) && Objects.nonNull(discountInfo.get(0)) && Objects.nonNull(discountInfo.get(0).get("discount"))) {
                                BigDecimal z = new BigDecimal(discountInfo.get(0).get("discount").toString()).multiply(BigDecimal.valueOf(10)).stripTrailingZeros();
                                couponResultMap.put("discountStr", z + "折");
                                couponResultMap.put("discount", z);
                                if (Objects.nonNull(discountInfo.get(0).get("quota"))) {
                                    couponResultMap.put("discountDesc", "满" + discountInfo.get(0).get("quota") + "元享" + z + "折");
                                }
                            }
                        }
                    } else {
                        logger.error("RobotHealthAssistantOpenScreenKBMYVega->getCouponResult->优惠券类型为折扣券，但是没有折扣信息！pin={}, batchInfoJsonObject={}", userPin, JsonUtil.toJSONString(batchInfoJsonObject));
                    }
                } else if (Objects.nonNull(batchInfoJsonObject.get("discount"))) {
                    couponResultMap.put("discountStr", "¥" + batchInfoJsonObject.get("discount"));
                    couponResultMap.put("discount", batchInfoJsonObject.get("discount"));
                    if (Objects.nonNull(batchInfoJsonObject.get("quota"))) {
                        couponResultMap.put("discountDesc", "满" + batchInfoJsonObject.get("quota") + "元减" + batchInfoJsonObject.get("discount") + "元");
                    }
                }
                return couponResultMap;
            }
        }
        return couponResultMap;
    }

    /**
     * 用户账户券领取活动券信息构建
     *
     * @param userPin         用户pin
     * @param batchId         领取的活动券批次id
     * @param couponResultMap 返回的券信息
     */
    private void userCouponInfoBuild(String userPin, String batchId, Map<String, Object> couponResultMap) {
        List<PatientCouponDataDTO> patientCouponList = couponInfoService.getUserAllUsableCoupons(userPin);
        Optional<PatientCouponDataDTO> patientCouponDataDTOOptional = patientCouponList.stream().filter(patientCouponData -> Objects.equals(patientCouponData.getBatchId().toString(), batchId)).findFirst();
        if (patientCouponDataDTOOptional.isPresent()) {
            PatientCouponDataDTO patientCouponData = patientCouponDataDTOOptional.get();
            couponResultMap.put("couponStyle", patientCouponData.getCouponStyle());
            if (Objects.nonNull(patientCouponData.getCouponStyle()) && Objects.equals(patientCouponData.getCouponStyle(), 3)) {
                if (Objects.nonNull(patientCouponData.getDiscount())) {
                    couponResultMap.put("discountStr", patientCouponData.getDiscount() + "折");
                    if (Objects.nonNull(patientCouponData.getQuota())) {
                        couponResultMap.put("discountDesc", "满" + patientCouponData.getQuota() + "享" + patientCouponData.getDiscount() + "折");
                    }
                }
            } else if (Objects.nonNull(patientCouponData.getDiscount())) {
                couponResultMap.put("discountStr", "¥" + patientCouponData.getDiscount());
                if (Objects.nonNull(patientCouponData.getQuota())) {
                    couponResultMap.put("discountDesc", "满" + patientCouponData.getQuota() + "减" + patientCouponData.getDiscount());
                }
            }
            couponResultMap.put("discount", patientCouponData.getDiscount());
        }
    }

    /**
     * 构建慢病用药提醒弹窗数据
     *
     * @param userPin             用户pin
     * @param medicationHistory   历史购药信息
     * @param couponInfo          优惠券信息
     * @param orderContentDTO     主skuId信息
     * @param subOrderContentList 子skuId集合信息
     * @return 弹窗信息
     */
    private Map<String, Object> buildPopUpInfo(String userPin, MedicationHistoryDTO medicationHistory, Map<String, Object> couponInfo,
                                               OrderContentDTO orderContentDTO, List<OrderContentDTO> subOrderContentList,
                                               Map<String, ProductInfo> priceInfo, Map<String, Object> eventTrack, Integer robotFlag) {
        Map<String, Object> popUpInfo = new HashMap<>();
        String contentType;
        if (MapUtils.isNotEmpty(couponInfo) && Objects.nonNull(couponInfo.get("couponStyle"))) {
            // 返回优惠复购弹窗和卡片
            if (Objects.nonNull(orderContentDTO.getGenericName())) {
                if (Integer.parseInt(couponInfo.get("couponStyle").toString()) == 3) {
                    popUpInfo.put("title", "「" + orderContentDTO.getGenericName() + "」" + "点击领" + couponInfo.get("discount") + "折优惠 >");
                } else {
                    popUpInfo.put("title", "「" + orderContentDTO.getGenericName() + "」" + "点击领" + couponInfo.get("discount") + "元优惠 >");
                }
                popUpInfo.put("titleHighlight", Collections.singletonList("「" + orderContentDTO.getGenericName() + "」"));
            } else {
                popUpInfo.put("title", "买药优惠");
                popUpInfo.put("titleHighlight", Collections.singletonList(""));
            }
            popUpInfo.put("content", "限时福利，看看比之前购买能省多少钱！");
            popUpInfo.put("image", "https://img12.360buyimg.com/imagetools/jfs/t1/225273/3/35110/5036/67618a38Fedc2d7c4/57ca53ea61d4659a.png");
            popUpInfo.put("imageType", 1);
            popUpInfo.put("couponStyle", couponInfo.get("couponStyle"));
            popUpInfo.put("discountStr", couponInfo.get("discountStr"));
            popUpInfo.put("discount", couponInfo.get("discount"));
            contentType = "drugRepurchase_discount";
        } else {
            // 返回非优惠复购弹窗和卡片
            if (Objects.nonNull(orderContentDTO.getGenericName())) {
                popUpInfo.put("title", "买药提醒「" + orderContentDTO.getGenericName() + "」");
                popUpInfo.put("titleHighlight", Collections.singletonList("「" + orderContentDTO.getGenericName() + "」"));
            } else {
                popUpInfo.put("title", "买药提醒");
                popUpInfo.put("titleHighlight", Collections.singletonList(""));
            }
            popUpInfo.put("content", "您购买的药快用完了吧，请及时复购~");
            popUpInfo.put("image", IMAGE_PREFIX + orderContentDTO.getSkuImg());
            popUpInfo.put("imageType", 2);
            contentType = "drugRepurchase_common";
        }
        popUpInfo.put("contentType", contentType);
        popUpInfo.put("highlightColor", "00b4c4");
        popUpInfo.put("biz", ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        final String uuid = UuidUtils.getUUID();
        popUpInfo.put("popUpJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=" + contentType + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        popUpInfo.put("bottomJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=" + contentType + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());

        if (Objects.equals(2, robotFlag)) {
            popUpInfo.put("popUpJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=" + contentType + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            popUpInfo.put("bottomJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=" + contentType + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        }

        if (Objects.nonNull(eventTrack.get("couponInfo"))) {
            popUpInfo.put("itemEventTrackJson", getCouponTrackString(contentType, (JSONObject) eventTrack.get("couponInfo")));
        } else {
            logger.info("buildPopUpInfo->eventTrack couponInfo is null");
        }

        // 构建慢病用药提醒卡片数据并写入缓存
        buildCardInfoAndWriteCache(uuid, userPin, medicationHistory, couponInfo, contentType, orderContentDTO, subOrderContentList, priceInfo, robotFlag);

        return popUpInfo;
    }

    /**
     * 构建慢病购药卡片信息并写入缓存
     *
     * @param userPin             用户pin
     * @param medicationHistory   历史购药信息
     * @param couponInfo          优惠券信息
     * @param orderContentDTO     主skuId信息
     * @param subOrderContentList 子skuId集合信息
     */
    private void buildCardInfoAndWriteCache(String uuid, String userPin, MedicationHistoryDTO medicationHistory, Map<String, Object> couponInfo,
                                            String contentType, OrderContentDTO orderContentDTO, List<OrderContentDTO> subOrderContentList, Map<String, ProductInfo> priceInfo, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);
        // 查询商品好评信息
        Map<Long, Map> commentSummarys = getCommentSummarys(orderContentDTO, subOrderContentList);
        Map<String, Object> cardInfo = new HashMap<>();
        cardInfo.put("skuId", orderContentDTO.getSkuId());
        cardInfo.put("contentType", contentType);
        cardInfo.put("skuName", orderContentDTO.getGenericName());
        cardInfo.put("skuImg", orderContentDTO.getSkuImg());
        cardInfo.put("drugsSpecification", orderContentDTO.getDrugsSpecification());
        cardInfo.put("linkUrl", "https://item.jd.com/" + orderContentDTO.getSkuId() + ".html");
        if (Objects.nonNull(commentSummarys.get(Long.parseLong(orderContentDTO.getSkuId())))) {
            Map map = commentSummarys.get(Long.parseLong(orderContentDTO.getSkuId()));
            Object commentCountStr = map.get("commentCountStr");
            Object goodRateShow = map.get("goodRateShow");
            if (Objects.nonNull(commentCountStr) && Objects.nonNull(goodRateShow) && !"0".equals(commentCountStr) && (int) goodRateShow != 0) {
                cardInfo.put("skuDesc", commentCountStr + "条评价 " + goodRateShow + "%好评");
            }
        }
        // 药品名字处理
        String genericName = Objects.nonNull(orderContentDTO.getGenericName()) ? orderContentDTO.getGenericName() : "药品";
        if (Objects.nonNull(priceInfo.get(orderContentDTO.getSkuId()))) {
            cardInfo.put("skuPrice", priceInfo.get(orderContentDTO.getSkuId()).getShowPrice());
            cardInfo.put("linePrice", priceInfo.get(orderContentDTO.getSkuId()).getLinePrice());
        }
        if (MapUtils.isNotEmpty(couponInfo) && Objects.nonNull(couponInfo.get("couponStyle"))) {
            cardInfo.put("cardTitle", "您上次购买的“[" + genericName + "](#)”快用完了吧？限时复购优惠，让健康不断档～");
            cardInfo.put("discountDesc", couponInfo.get("discountDesc"));
        } else {
            cardInfo.put("cardTitle", "您上次购买的“[" + genericName + "](#)”快用完了吗？请及时关注用药计划，健康不断档～");
        }
        cardInfo.put("buttonName", "再次购买");
        cardInfo.put("orderId", medicationHistory.getLastOrderId());
        cardInfo.put("lastPurchaseTime", "上次购买时间" + DateUtil.formatDate(medicationHistory.getSaleOrderTime(), "yyyy.MM.dd"));
        cardInfo.put("jumpUrl", "openApp.jdMobile://virtual?params={\"category\":\"jump\",\"des\":\"orderDetail\",\"orderId\":\"" + medicationHistory.getLastOrderId() + "\",\"fromPage\":\"kbmy\"}");
        if (CollectionUtil.isNotEmpty(subOrderContentList)) {
            List<Map<String, Object>> skuInfoList = new ArrayList<>();
            for (OrderContentDTO orderContent : subOrderContentList) {
                Map<String, Object> skuinfo = new HashMap<>();
                skuinfo.put("skuId", orderContent.getSkuId());
                skuinfo.put("skuImg", orderContent.getSkuImg());
                skuinfo.put("skuName", orderContent.getGenericName());
                skuinfo.put("drugsSpecification", orderContent.getDrugsSpecification());
                skuinfo.put("drugsNums", orderContent.getDrugsNums());
                skuinfo.put("linkUrl", "https://item.jd.com/" + orderContent.getSkuId() + ".html");
                if (Objects.nonNull(commentSummarys.get(Long.parseLong(orderContent.getSkuId())))) {
                    Map map = commentSummarys.get(Long.parseLong(orderContent.getSkuId()));
                    Object commentCountStr = map.get("commentCountStr");
                    Object goodRateShow = map.get("goodRateShow");
                    if (Objects.nonNull(commentCountStr) && Objects.nonNull(goodRateShow) && !"0".equals(commentCountStr) && (int) goodRateShow != 0) {
                        skuinfo.put("skuDesc", goodRateShow + "%好评");
                    }
                }
                skuInfoList.add(skuinfo);
            }
            cardInfo.put("skuList", skuInfoList);
        }
        String cacheValue = JsonUtil.toJSONString(cardInfo);

        // 将慢病用药提醒卡片写入缓存
        String msgCardCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        logger.info("RobotHealthAssistantOpenScreenKBMYVega->buildCardInfoAndWriteCache->msgCardCacheKey={}, cacheValue={}", msgCardCacheKey, cacheValue);
        // 缓存时间动态处理：如果药品过期时间小于3则缓存时间为实际过期天数，否则为3天
        Integer cacheTimeCofig = duccUtil.getIntegerConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "chronicDiseaseRepurchaseCardLimitConfig", 8);
        int cacheTime = medicationHistory.getRemainingDays() < cacheTimeCofig ? medicationHistory.getRemainingDays() + 1 : cacheTimeCofig;
        jimRedisService.setEx(msgCardCacheKey, cacheValue, TimeUtil.getSecondsLeftToSometimeInADay(cacheTime, 0), TimeUnit.SECONDS);

        // 先打开提醒弹窗再点击底部导航开屏的时候用的缓存
        String remindCacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchasePopupCacheCardDisplayCahceKey(screenItemId, userPin, medicationHistory.getGenericName());
        jimRedisService.setEx(remindCacheKey, cacheValue, TimeUtil.getSecondsLeftToSometimeInADay(cacheTime, 0), TimeUnit.SECONDS);
    }

    private Map<Long, Map> getCommentSummarys(OrderContentDTO orderContentDTO, List<OrderContentDTO> subOrderContentList) {
        JSONObject jsonObject = new JSONObject();
        String s = "{\"buid\":301,\"lang\":\"zh\",\"clientCode\":\"CN\"}";
        JSONObject jsonObject1 = JsonUtil.parseObject(s);
        jsonObject.put("site", jsonObject1);
        jsonObject.put("aggr", 1);
        jsonObject.put("fuzzy", 1);
        jsonObject.put("type", 1);
        List<Long> skuIds = new ArrayList<>();
        skuIds.add(Long.valueOf(orderContentDTO.getSkuId()));
        if (CollectionUtil.isNotEmpty(subOrderContentList)) {
            skuIds.addAll(subOrderContentList.stream().map(so -> Long.parseLong(so.getSkuId())).collect(Collectors.toList()));
        }
        List<String> collect = skuIds.stream().map(Object::toString).collect(Collectors.toList());
        String collect1 = collect.stream().collect(Collectors.joining(",", "", ""));
        jsonObject.put("objectIds", collect1);
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarysByParam(jsonObject);
        if (MapUtils.isEmpty(commentSummarys)) {
            commentSummarys = new HashMap<>();
        }
        return commentSummarys;
    }


    private Map<String, Object> getContentMsg(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);
        final String kbmyUserIsPopContentKey = RobotRedisKeyUtil.getKBMYUserIsPopContentKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(kbmyUserIsPopContentKey);
        //今日已推送过心情树洞，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getContentMsg | 今日已推送过内容，pin:{}", userPin);
            return null;
        }
        Map<String, Object> userMsg;
        //热门内容弹框
        userMsg = getHotQueryMsg(userPin, robotFlag);

        //小贴士弹框
        if (MapUtils.isEmpty(userMsg)) {
            userMsg = getHotTipMsg(userPin, robotFlag);
        }

        //个性化问答弹框
        if (MapUtils.isEmpty(userMsg)) {
            userMsg = getPersonalQueryMsg(userPin, robotFlag);
        }

        //记录今天已推送过内容标识
        if (MapUtils.isNotEmpty(userMsg)) {
            jimRedisService.setEx(kbmyUserIsPopContentKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
        }

        return userMsg;
    }

    private Map<String, Object> getAiTool(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);
        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getAiTool | enter pin:{}", userPin);
        String jdhappUserIsAiToolKey = RobotRedisKeyUtil.getJDHAPPUserIsAiToolKey(screenItemId, userPin);
        boolean exists = jimRedisService.exsits(jdhappUserIsAiToolKey);
        //如果当前时间未到过期时间就不展示该模块
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getAiTool | 已推送ai工具类弹框，pin:{}", userPin);
            return null;
        }

        Map<String, Object> aiTool = getAiTongueTool(userPin, robotFlag);

        if (MapUtils.isEmpty(aiTool)) {
            aiTool = getAiBloodPressureTool(userPin, robotFlag);
        }

        //如果AI工具曝光，设置t+7不在曝光
        if (MapUtils.isNotEmpty(aiTool)) {
            jimRedisService.setEx(jdhappUserIsAiToolKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(7, 0), TimeUnit.SECONDS);
        }
        return aiTool;
    }


    private Map<String, Object> getAiBloodPressureTool(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);
        String aiBloodPressure = RobotRedisKeyUtil.getJDHAPPUserIsSecondLevelAiToolKey(screenItemId, "ai_blood_pressure", userPin);
        boolean existBloodPressure = jimRedisService.exsits(aiBloodPressure);
        if (existBloodPressure) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getAiBloodPressureTool | 已推送过血压工具，pin:{}", userPin);
            return null;
        }

        final String uuid = UuidUtils.getUUID();
        Map<String, Object> bloodPressureTool = new HashMap(16);

        bloodPressureTool.put("title", "免费工具「秒测血压」");
        bloodPressureTool.put("titleHighlight", Collections.singletonList("「秒测血压」"));
        bloodPressureTool.put("contentType", "aiToolPressure");
        bloodPressureTool.put("content", "国家信通院专业认证，手机就能测血压");
        bloodPressureTool.put("highlightColor", "00b4c4");
        bloodPressureTool.put("biz", ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        bloodPressureTool.put("popUpJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=aiToolPressure" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        bloodPressureTool.put("bottomJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=aiToolPressure" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        bloodPressureTool.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/255642/28/218/9375/67618a38F6843942c/dce194ca5bae98e1.png");

        if (Objects.equals(robotFlag, 2)) {
            bloodPressureTool.put("popUpJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=aiToolPressure" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            bloodPressureTool.put("bottomJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=aiToolPressure" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            bloodPressureTool.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/273138/14/13548/470237/67ea5014Fc1b5e95e/19118155abe016a7.png");

        }

        bloodPressureTool.put("imageType", 3);
        //前端埋点json
        bloodPressureTool.put("itemEventTrackJson", getTrackString("aiToolPressure"));


        //曝光后，设置t+3不再曝光
        jimRedisService.setEx(aiBloodPressure, "1", TimeUtil.getSecondsLeftToSometimeInADay(3, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(bloodPressureTool), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
        return bloodPressureTool;
    }

    private Map<String, Object> getAiTongueTool(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);
        String aiTongue = RobotRedisKeyUtil.getJDHAPPUserIsSecondLevelAiToolKey(screenItemId, "ai_tongue", userPin);
        boolean existAiTongue = jimRedisService.exsits(aiTongue);
        if (existAiTongue) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> aiTongueTool | 已推送ai舌诊工具弹框，pin:{}", userPin);
            return null;
        }

        final String uuid = UuidUtils.getUUID();
        Map<String, Object> tongueTool = new HashMap(16);

        tongueTool.put("title", "免费工具「中医舌诊」");
        tongueTool.put("titleHighlight", Collections.singletonList("「中医舌诊」"));
        tongueTool.put("contentType", "aiToolTongue");
        tongueTool.put("content", "总是乏力不知道为什么，一张图告诉你");
        tongueTool.put("highlightColor", "00b4c4");
        tongueTool.put("biz", ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        tongueTool.put("popUpJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=aiToolTongue" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        tongueTool.put("bottomJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=aiToolTongue" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        tongueTool.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/255642/28/218/9375/67618a38F6843942c/dce194ca5bae98e1.png");
        if (Objects.equals(2, robotFlag)) {
            tongueTool.put("popUpJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=aiToolTongue" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            tongueTool.put("bottomJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=aiToolTongue" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            tongueTool.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/273138/14/13548/470237/67ea5014Fc1b5e95e/19118155abe016a7.png");
        }
        tongueTool.put("imageType", 3);
        //前端埋点json
        tongueTool.put("itemEventTrackJson", getTrackString("aiToolTongue"));

        //曝光后，设置t+3不再曝光
        jimRedisService.setEx(aiTongue, "1", TimeUtil.getSecondsLeftToSometimeInADay(3, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(tongueTool), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
        return tongueTool;
    }


    private Map<String, Object> getPersonalQueryMsg(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);

        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getPersonalQueryMsg | enter pin:{}", userPin);
        final String jdhAppUserIsPopPersonalQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsPopPersonalQueryKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(jdhAppUserIsPopPersonalQueryKey);
        //今日已推送过个性化问答，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getPersonalQueryMsg | 今日已推送过个性化问答，pin:{}", userPin);
            return null;
        }

        //用户pin匹配不到用户标签，不推送
        List<String> userTagCode = screenToolClientService.getUserTagCode(userPin);
        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getPersonalQueryMsg | userTagCode:{}", JSON.toJSONString(userTagCode));
        if (CollectionUtil.isEmpty(userTagCode)) {
            return null;
        }

        //用户标签查询到query词，如果重复不推送,无query词，不推送
        String hasExposeQueryWordsCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_NEW_USER_SHOW_CONTENT_KEY, userPin, screenItemId);
        UserTagNewsDTO personalTag = getUserTagNews(userTagCode, hasExposeQueryWordsCacheKey);
        if (Objects.isNull(personalTag)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getPersonalQueryMsg | 无有效个性化内容，pin:{}", userPin);
            return null;
        }

        Map<String, Object> personalQuery = new HashMap<>(16);
        personalQuery.put("title", "热门话题「" + personalTag.getTitle() + "」");
        personalQuery.put("titleStr", personalTag.getTitle());
        personalQuery.put("titleHighlight", Collections.singletonList("「" + personalTag.getTitle() + "」"));
        personalQuery.put("content", personalTag.getQuery());
        personalQuery.put("highlightColor", "00b4c4");
        personalQuery.put("contentType", "personalQuery");
        personalQuery.put("biz", ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        final String uuid = UuidUtils.getUUID();
        personalQuery.put("popUpJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=personalQuery" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        personalQuery.put("bottomJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=personalQuery" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        personalQuery.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/255642/28/218/9375/67618a38F6843942c/dce194ca5bae98e1.png");
        if (Objects.equals(2, robotFlag)) {
            personalQuery.put("popUpJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=personalQuery" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            personalQuery.put("bottomJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=personalQuery" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            personalQuery.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/273138/14/13548/470237/67ea5014Fc1b5e95e/19118155abe016a7.png");
        }
        personalQuery.put("imageType", 3);
        //前端埋点json
        personalQuery.put("itemEventTrackJson", getTrackString("personalQuery"));

        //设置用户今日已弹窗标识
        jimRedisService.setEx(jdhAppUserIsPopPersonalQueryKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(personalQuery), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        return personalQuery;
    }

    private Map<String, Object> getHotTipMsg(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);

        Map<String, Object> hotTip = new HashMap<>();

        final String jdhAppUserIsPopHotTipKey = RobotRedisKeyUtil.getJDHAPPUserIsPopHotTipKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(jdhAppUserIsPopHotTipKey);
        //今日已推送过热门贴士，则
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHotTipMsg | 今日已推送过热门贴士，pin:{}", userPin);
            return null;
        }
        //预发
//        final List<AdvertGroupResult> advertGroupResults = materialConfigRpcService.queryMaterialAdverts(Collections.singletonList("07601244"));
        //线上
        final List<AdvertGroupResult> advertGroupResults = materialConfigRpcService.queryMaterialAdverts(Collections.singletonList("07710434"));
        //若无今日贴士，则不推送
        if (CollectionUtils.isEmpty(advertGroupResults)) {
            return null;
        }

        final AdvertGroupResult advertGroupResult = advertGroupResults.get(0);
        final List<AdvertResult> list = advertGroupResult.getList();
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        final AdvertResult advertResult = list.get(0);
        final String desc = advertResult.getDesc();
        if (!Objects.equals(DateUtil.getDate(), desc)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHealthTipCard | 今日无有效热门贴士，pin:{}", userPin);
            return null;
        }

        final List<String> comment = advertResult.getComment();
        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHealthTipCard | comment:{}", JSON.toJSONString(comment));
        if (CollectionUtils.isEmpty(comment)) {
            return null;
        }

        String contentId = null;
        final String jdhAppUserPopHotTipIdKey = RobotRedisKeyUtil.getJdhAppUserPopHotTipIdKey(screenItemId, userPin);
        final String string = jimRedisService.get(jdhAppUserPopHotTipIdKey);
        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHealthTipCard | 已推荐小贴士id:{}", string);
        List<String> strings = JSON.parseArray(string, String.class);
        if (CollectionUtils.isEmpty(strings)) {
            strings = new ArrayList<>();
        }
        for (String s : comment) {
            if (!strings.contains(s)) {
                contentId = s;
                strings.add(s);
                break;
            }
        }

        if (StringUtil.isBlank(contentId)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHealthTipCard | 当前无有效小贴士id");
            return null;
        }
        strings.add(contentId);
        jimRedisService.setEx(jdhAppUserPopHotTipIdKey, JSON.toJSONString(strings), 30L, TimeUnit.DAYS);
        //查询小贴士内容
        ContentParam contentParam = new ContentParam();
        contentParam.setContentId(Long.parseLong(contentId));
        ContentDTO contentDTO = contentExportServiceRpc.queryContentById(contentParam);
        //如果查询内容为空，直接返回
        if (Objects.isNull(contentDTO) || !contentDTO.getContentStatus().equals(1) || CollectionUtils.isEmpty(contentDTO.getContentParagraphs())) {
            return null;
        }

        hotTip.put("title", "今日科普「健康小贴士」");
        hotTip.put("titleHighlight", Collections.singleton("「健康小贴士」"));
        hotTip.put("content", contentDTO.getContentName());
        hotTip.put("highlightColor", "00b4c4");
        hotTip.put("contentType", "hotTip");
        hotTip.put("tipId", contentId);
        hotTip.put("biz", ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        final String uuid = UuidUtils.getUUID();
        hotTip.put("popUpJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=hotTip" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        hotTip.put("bottomJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=hotTip" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        hotTip.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/255642/28/218/9375/67618a38F6843942c/dce194ca5bae98e1.png");
        if (Objects.equals(2, robotFlag)) {
            hotTip.put("popUpJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=hotTip" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            hotTip.put("bottomJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=hotTip" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            hotTip.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/273138/14/13548/470237/67ea5014Fc1b5e95e/19118155abe016a7.png");
        }
        hotTip.put("imageType", 3);
        //前端埋点json
        hotTip.put("itemEventTrackJson", getTrackString("hotTip"));

        //记录今天已推送过热门贴士标识
        jimRedisService.setEx(jdhAppUserIsPopHotTipKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(hotTip), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        return hotTip;
    }

    private Map<String, Object> getHotQueryMsg(String userPin, Integer robotFlag) {
        final Long screenItemId = getScreenItemId(robotFlag);

        Map<String, Object> hotQuery = new HashMap<>();

        final String jdhAppUserIsPopHotQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsPopHotQueryKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(jdhAppUserIsPopHotQueryKey);
        //今日已推送过热门问答，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHotQueryMsg | 今日已推送过热门问答，pin:{}", userPin);
            return null;
        }
        //预发
//        final List<AdvertGroupResult> advertGroupResults = materialConfigRpcService.queryMaterialAdverts(Collections.singletonList("07581584"));
        //线上
        final List<AdvertGroupResult> advertGroupResults = materialConfigRpcService.queryMaterialAdverts(Collections.singletonList("07710413"));
        //若无今日热门内容，则不推送
        if (CollectionUtils.isEmpty(advertGroupResults)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHotQueryMsg | 当前无有效热门内容，pin:{}", userPin);
            return null;
        }

        final AdvertGroupResult advertGroupResult = advertGroupResults.get(0);
        final List<AdvertResult> list = advertGroupResult.getList();
        if (CollectionUtils.isEmpty(list)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHotQueryMsg | 当前无有效热门内容，pin:{}", userPin);
            return null;
        }
        final AdvertResult advertResult = list.get(0);
        final String desc = advertResult.getDesc();
        if (!Objects.equals(DateUtil.getDate(), desc)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHotQueryMsg | 今日无有效热门内容，pin:{}", userPin);
            return null;
        }

        final List<String> comment = advertResult.getComment();
        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHotQueryMsg | comment:{}", JSON.toJSONString(comment));
        if (CollectionUtils.isEmpty(comment)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHotQueryMsg | 当前无有效热门内容，pin:{}", userPin);
            return null;
        }

        int i = ThreadLocalRandom.current().nextInt(comment.size());
        String content = comment.get(i);
        if (StringUtil.isBlank(content)) {
            return null;
        }
        final String[] split = content.split("##");
        content = split[0];
        String title = split[1];

        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getHotQueryMsg | pin:{},index:{},content:{}", userPin, i, content);
        hotQuery.put("title", "大家都在看「" + title + "」");
        hotQuery.put("titleHighlight", Collections.singleton("「" + title + "」"));
        hotQuery.put("content", content);
        hotQuery.put("category", title);
        hotQuery.put("highlightColor", "00b4c4");
        hotQuery.put("contentType", "hotQuery");
        hotQuery.put("biz", ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        final String uuid = UuidUtils.getUUID();
        hotQuery.put("popUpJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=hotQuery" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        hotQuery.put("bottomJumpUrl", ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=hotQuery" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
        hotQuery.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/255642/28/218/9375/67618a38F6843942c/dce194ca5bae98e1.png");
        if (Objects.equals(2, robotFlag)) {
            hotQuery.put("popUpJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=hotQuery" + "&page_sourceid=JDKBMY_popUp&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            hotQuery.put("bottomJumpUrl", NEW_ROBOT_PAGE_URL + "&contentId=" + uuid + "&contentType=hotQuery" + "&page_sourceid=JDKBMY&biz=" + ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode());
            hotQuery.put("image", "https://img10.360buyimg.com/imagetools/jfs/t1/273138/14/13548/470237/67ea5014Fc1b5e95e/19118155abe016a7.png");
        }
        hotQuery.put("imageType", 3);

        //前端埋点json
        hotQuery.put("itemEventTrackJson", getTrackString("hotQuery"));

        //记录今天已推送过热门问答标识
        jimRedisService.setEx(jdhAppUserIsPopHotQueryKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(hotQuery), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        return hotQuery;
    }


    private UserTagNewsDTO getUserTagNews(List<String> userTagCode, String newUserNewsCacheKey) {

        if (CollectionUtil.isEmpty(userTagCode)) {
            return null;
        }
        Map<String, List<UserTagNewsDTO>> tagMap = new HashMap<>();

        for (String tag : userTagCode) {
            final List<UserTagNewsDTO> userTagByTagCode = userTagCacheService.getUserTagByTagCode(tag);
            if (CollectionUtils.isNotEmpty(userTagByTagCode)) {
                tagMap.put(tag, userTagByTagCode);
            }
        }

        logger.info("RobotHealthAssistantOpenScreenKBMYVega 用户标签数据:{}", JsonUtil.toJSONString(tagMap));
        if (MapUtils.isEmpty(tagMap)) {
            return null;
        }
        //查询弹窗过的用户标签query集合:["newsCode","newsCode","newsCode"]
        String newUserNewsCacheStr = jimRedisService.get(newUserNewsCacheKey);
        List<String> beShownNewsCodes = new ArrayList<>();
        if (StringUtil.isNotEmpty(newUserNewsCacheStr)) {
            beShownNewsCodes = JsonUtil.parseArray(newUserNewsCacheStr, String.class);
        }
        logger.info("RobotHealthAssistantOpenScreenKBMYVega 用户已推送过的子标签:{}", JsonUtil.toJSONString(beShownNewsCodes));

        for (Map.Entry<String, List<UserTagNewsDTO>> stringListEntry : tagMap.entrySet()) {
            final List<UserTagNewsDTO> userTagNewsDTOS = stringListEntry.getValue();
            for (UserTagNewsDTO newsDTO : userTagNewsDTOS) {
                if (beShownNewsCodes.contains(newsDTO.getSubTagCode())) {
                    continue;
                }

                //将取到的内容补充到缓存中
                beShownNewsCodes.add(newsDTO.getSubTagCode());
                long shownContentCacheExpireM = 43200L;
                jimRedisService.setEx(newUserNewsCacheKey, JSONObject.toJSONString(beShownNewsCodes), shownContentCacheExpireM, TimeUnit.MINUTES);
                return newsDTO;
            }
        }

        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getUserTagNews | 推送失败：用户标签问题全部推送完");
        return null;
    }

}
