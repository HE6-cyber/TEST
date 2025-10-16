package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.dto.ContentParagraphDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.coupon.client.domain.*;
import com.jd.gms.crs.enums.Language;
import com.jd.gms.crs.enums.Site;
import com.jd.gms.crs.enums.Terminal;
import com.jd.gms.crs.model.CrsResult;
import com.jd.gms.crs.request.Request;
import com.jd.gms.crs.request.RequestBuilder;
import com.jd.gms.crs.rpc.ProductRpc;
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
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PatientCouponDataDTO;
import com.jd.newnethp.diag.front.center.service.activitycoupon.ActivityCouponService;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.laputa.LaputaBaseServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.BPDrugSkuQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.stock.AreaStockStateExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotGenerateContentService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolClientService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.UserTagCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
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
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.query.DrugConvertToSkuQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drugSku.result.DrugSkuSimpleDTO;
import groovy.lang.Binding;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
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
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 看病买药入口开屏卡片脚本
 * @date 2024/11/26 20:09
 */
public class FrontFassRobotKBMYOpenScreenCard_174Vega extends SingletonScript {

    @Resource
    private ScreenToolClientService screenToolClientService;
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenToolService screenToolService;
    @Autowired
    private UserTagCacheService userTagCacheService;


    private String contentId;

    public String getContentId() {
        return contentId;
    }

    public void setContentId(String contentId) {
        this.contentId = contentId;
    }

    @Autowired
    private RobotGenerateContentService robotGenerateContentService;
    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;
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
    private ActivityCouponService activityCouponService;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private CouponInfoService couponInfoService;
    @Resource
    private CommentExportRpc commentExportRpc;
    @Autowired
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;
    @Autowired
    private SkuStockServiceRpc skuStockServiceRpc;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    private final String JDH_MODEL_GATEWAY_URL = "/biz/rest";

    /**
     * 限定三级类目才出慢病用药
     */
    private final static List<String> cateList = Lists.newArrayList(
            "13501", "13502", "13497", "13340", "13339", "13337", "13346", "13338", "13342", "13344", "13343", "13458", "13462", "13463", "13457", "13459", "13461", "13466", "13467", "13383", "13382", "13384", "13357", "13358", "13360", "13425", "13426", "13364", "13372", "13371", "13366", "13486", "13479", "13477", "13476", "13484", "13483", "13474", "13481", "13473", "13450", "13452", "13431", "13436", "13437", "13439", "13440", "13434", "13438", "13435", "13433", "13442", "13443", "13519", "13525", "13523", "13521", "13528"
    );


    private static final List<Map<String, Object>> QUESTIONS = new ArrayList<>();

    static {
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "腹泻了如何明确病因？");
            put("title", "夏季常见病");
            put("highlight", Collections.singleton("腹泻"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "皮肤瘙痒该怎么办？");
            put("title", "皮肤科普");
            put("highlight", Collections.singleton("皮肤瘙痒"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "经常打喷嚏是什么原因？");
            put("title", "过敏科普");
            put("highlight", Collections.singleton("打喷嚏"));
        }});

        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "感冒发烧了怎么用药？");
            put("title", "感冒必看");
            put("highlight", Collections.singleton("感冒发烧"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "总是头痛可能是什么病？");
            put("title", "打工人必看");
            put("highlight", Collections.singleton("头痛"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "孩子缺乏维生素怎么办？");
            put("title", "健康科普");
            put("highlight", Collections.singleton("维生素"));
        }});


        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "容易口腔溃疡是什么原因？");
            put("title", "口腔科普");
            put("highlight", Collections.singleton("口腔溃疡"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "牙龈出血该怎么办？");
            put("title", "口腔科普");
            put("highlight", Collections.singleton("牙龈出血"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "总是咳嗽可能是什么病？");
            put("title", "呼吸科普");
            put("highlight", Collections.singleton("咳嗽"));
        }});

        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "手脚总是脱皮怎么办？");
            put("title", "皮肤科普");
            put("highlight", Collections.singleton("脱皮"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "经常犯困可能是什么疾病？");
            put("title", "健康科普");
            put("highlight", Collections.singleton("犯困"));
        }});

        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "肾虚应该如何调理？");
            put("title", "健康问题");
            put("highlight", Collections.singleton("肾虚"));
        }});


        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "为什么容易头皮出油？");
            put("title", "皮肤科普");
            put("highlight", Collections.singleton("头皮出油"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "注意力不集中是什么原因？");
            put("title", "心理科普");
            put("highlight", Collections.singleton("注意力不集中"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "勃起困难该怎么办？");
            put("title", "健康问题");
            put("highlight", Collections.singleton("勃起困难"));
        }});

        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "高血压如何控制？");
            put("title", "健康科普");
            put("highlight", Collections.singleton("高血压"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "手脚冰凉如何调理？");
            put("title", "健康科普");
            put("highlight", Collections.singleton("手脚冰凉"));
        }});
        QUESTIONS.add(new HashMap<String, Object>() {{
            put("text", "阳痿该如何治疗？");
            put("title", "健康问题");
            put("highlight", Collections.singleton("阳痿"));
        }});

    }


    @Override
    public Object run(Binding binding) {
        try {
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> run | binding:{}", JSON.toJSONString(binding));
            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordIdObj)) {
                logger.error("FrontFassRobotKBMYOpenScreenCard_174Vega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            // 页面来源  开屏： openScreen   IM: im
            String sourcePage = (String) binding.getVariable("sourcePage");
            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("FrontFassRobotKBMYOpenScreenCard_174Vega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final Object type = binding.getVariable("type");
            final Object contentId = binding.getVariable("contentId");
            String userPin = (String) pinObj;
            Long recordId = (Long) screenRecordIdObj;


            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
            final String str = jimRedisService.get(cacheKey);
            if (StringUtil.isBlank(str)) {
                return null;
            }
            final ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);
            JSONObject result = null;

            //热门问题卡片在开屏和im中换一换走以下逻辑
            if (Objects.nonNull(type) && Objects.equals("hotQuestion", type)) {

                //接口返回
                if (Objects.equals("openScreen", sourcePage)) {
                    return getHotQuestionCard(screenItemInfo);
                }
                Object mIdObj = binding.getVariable("mid");
                if (Objects.isNull(mIdObj)) {
                    logger.error("FrontFassRobotKBMYOpenScreenCard_174Vega mIdObj is null");
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
                }
                Long mId = (Long) mIdObj;
                //更新消息
                if (Objects.equals("im", sourcePage)) {
                    final JSONObject hotQuestionCard = getHotQuestionCard(screenItemInfo);
                    screenItemInfo.buildTextMessage(hotQuestionCard);
                    screenToolService.updateChatMsg(screenItemInfo.getScreenRecordId(), mId, screenItemInfo.getPin(), hotQuestionCard);
                    return null;
                }

            }

            //弹窗进入是否有缓存内容，有则取弹窗内容展示
            JSONObject userPopContentCache = getUserPopContentCache(screenItemInfo, (String) contentId);
            if (Objects.nonNull(userPopContentCache)) {
                return appendStaticResource(userPopContentCache);
            }
            //如果没有弹窗缓存，则按照开屏内容优先级各自获取内容展示

            //慢病复购卡片--德满直接查数据返回
            result = getChronicDiseaseRepurchaseCard(screenItemInfo);

            //搭配购开屏
            if (MapUtils.isEmpty(result)) {
                result = getMatchSkuCard(screenItemInfo);
            }

            //优惠券卡片--今朝
//            if (MapUtils.isEmpty(result)) {
//                result = getCouponCard(screenItemInfo);
//            }

            //热门问题卡片--今朝
            if (MapUtils.isEmpty(result)) {
                result = getHotQuestionCard(screenItemInfo);
            }

            result = appendStaticResource(result);
            return result;
        } catch (Throwable throwable) {
            logger.error("FrontFassRobotKBMYOpenScreenCard_174Vega -> run error", throwable);
            Profiler.businessAlarm("FrontFassRobotKBMYOpenScreenCard_174Vega_card", String.format("FrontFassRobotKBMYOpenScreenCard_174Vega_card error, logId=%s, error=%s", MDC.get(SystemConstant.NHP_TRACE_LOGID), throwable.getMessage()));
        }
        return null;
    }

    private JSONObject appendStaticResource(JSONObject jsonObject) {
        if (Objects.isNull(jsonObject)) {
            return null;
        }

        jsonObject.put("aiPeopleScreenImage", "https://img10.360buyimg.com/imagetools/jfs/t1/299654/17/25089/99211/6880f718F20e7df8a/bf1be582ab6c6fe7.png");
        jsonObject.put("aiPeopleImage", "https://img10.360buyimg.com/imagetools/jfs/t1/299654/17/25089/99211/6880f718F20e7df8a/bf1be582ab6c6fe7.png");
        jsonObject.put("aiPeopleHeight", 228);
        jsonObject.put("aiPeopleScreenHeight", 228);
        jsonObject.put("chatTitleBackgruondImg", "https://img10.360buyimg.com/imagetools/jfs/t1/321044/24/18505/62896/6881011aF74b4a9cd/b6f0f33d10fc3555.png");
        jsonObject.put("isIphoneX", "https://img10.360buyimg.com/imagetools/jfs/t1/321044/24/18505/62896/6881011aF74b4a9cd/b6f0f33d10fc3555.png");
        jsonObject.put("chatContainerBackgroundImg", "https://img13.360buyimg.com/imagetools/jfs/t1/298362/5/25455/68070/68810867F95bbd7d4/ee9fd95e0146477f.png");

        return jsonObject;
    }


    private JSONObject getMatchSkuCard(ScreenItemInfo screenItemInfo) {

        //查询用户处方
        final RxInfoParam rxInfoParam = new RxInfoParam();
        rxInfoParam.setUserPin(screenItemInfo.getPin());
        rxInfoParam.setPageIndex(1);
        rxInfoParam.setPageSize(50);
        rxInfoParam.setSkuOrderStatusList(Collections.singletonList("1"));
        final List<PatientRxInfoDTO> rxInfoList = rxCenterPatientExportServiceRpc.findRxInfoList(rxInfoParam);
        if (CollectionUtil.isEmpty(rxInfoList)) {
            logger.info("RobotHealt5hAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | pin:{}无处方列表", screenItemInfo.getPin());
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
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | pin:{}无有效处方", screenItemInfo.getPin());
            return null;
        }
        final String userKBMYHasRecommendDPGName = RobotRedisKeyUtil.getUserKBMYHasRecommendDPGName(screenItemInfo.getPin(), screenItemInfo.getScreenItemId());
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
                        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | 使用该处方pin:{},patientRxInfo:{},dpgInfoDetailDTO:{}", screenItemInfo.getPin(), JSON.toJSONString(patientRxInfoDTO), JSON.toJSONString(dpgInfoDetailDTO));
                        break outer;
                    }
                }
            }
        }
        if (StringUtil.isBlank(mainGenericName)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | pin:{}当前无有效搭配购名称", screenItemInfo.getPin());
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
        if (org.apache.commons.collections.MapUtils.isEmpty(resMap)) {
            logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getMatchSkuPopupInfo | pin:{},通用名:{},未查询到有效商品", screenItemInfo.getPin(), mainGenericName);
            return null;
        }

        JSONObject cardInfo = new JSONObject();
        cardInfo.put("dpgInfoDetail", target);
        cardInfo.put("skuInfo", resMap);
        JSONObject dpgPopupInfo = new JSONObject();
        dpgPopupInfo.put("cardInfo", cardInfo);

        return getDPGCard(screenItemInfo, dpgPopupInfo);
    }


    private JSONObject getCouponCard(ScreenItemInfo screenItemInfo) {

        UserTagNewsDTO target = null;
        JSONObject couponBatch = null;
        Map resMap = null;

        final String kbmyUserIsPopBestCouponInfoKey = RobotRedisKeyUtil.getKBMYUserIsPopBestCouponInfoKey(screenItemInfo.getScreenItemId(), screenItemInfo.getPin());
        //如果存在当日优惠券，直接使用
        boolean isHasCoupon = false;
        if (jimRedisService.exsits(kbmyUserIsPopBestCouponInfoKey)) {
            final String string = jimRedisService.get(kbmyUserIsPopBestCouponInfoKey);
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getCouponCard | 当日存在券pin:{},string:{}", screenItemInfo.getPin(), string);
            JSONObject jsonObject = JSON.parseObject(string);

            final JSONObject userTag = jsonObject.getJSONObject("userTag");
            final JSONObject couponInfo = jsonObject.getJSONObject("couponInfo");
            //校验用户券是否失效
            // 查询主站券信息里的状态
            CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
            couponGeneralParam.setCouponIdList(Collections.singletonList(couponInfo.getString("couponId")));
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(screenItemInfo.getPin());
            couponGeneralParam.setUserInfo(userInfo);
            List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
            if (CollectionUtil.isNotEmpty(couponGenerals)) {
                CouponGeneral couponGeneral = couponGenerals.stream().findFirst().orElse(null);
                if (Objects.nonNull(couponGeneral)) {
                    boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponGeneral.getBeginTime(), couponGeneral.getEndTime());
                    if (!effectiveDate) {
                        isHasCoupon = true;
                    }
                    if (couponGeneral.getState() == 2) {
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
            List<String> userTagCode = screenToolClientService.getUserTagCode(screenItemInfo.getPin());
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getCouponPopupInfo | userTagCodes:{}", JSON.toJSONString(userTagCode));
            if (CollectionUtil.isEmpty(userTagCode)) {
                return null;
            }

            //用户标签查询到query词，如果重复不推送,无query词，不推送
            String hasExposeQueryWordsCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_NEW_USER_SHOW_CONTENT_KEY, screenItemInfo.getPin(), screenItemInfo.getScreenItemId());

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
                Map<String, Object> param = new HashMap<>();
                param.put("pin", screenItemInfo.getPin());
                param.put("activityId", "BP-20241226-0001");
                param.put("appKey", "dc337a1f9568497a");
                param.put("thirdCateList", category);
                param.put("clientType", "-1");
                param.put("uuid", "-1");
                param.put("openUUID", "-1");
                final List<Map<String, Object>> alphaCoupon = activityCouponService.getAlphaCoupon(param);
                if (CollectionUtils.isEmpty(alphaCoupon)) {
                    logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getCouponPopupInfo | pin:{},当前类目:{}无优惠券", screenItemInfo.getPin(), thirdCategoryId);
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
                    checkParam.put("itemId", screenItemInfo.getScreenItemId());
                    checkParam.put("pin", screenItemInfo.getPin());
                    checkParam.put("jsonObject", jsonObject);
                    resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotJDCouponSearchSkuVega"));
                    if (MapUtils.isEmpty(resMap)) {
                        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getCouponCard | pin:{},couponBatchId:{},未查询到有效商品", screenItemInfo.getPin(), bestCouponInfo.getString("batchId"));
                        continue;
                    }
                    target = personalTag;
                    couponBatch = bestCouponInfo;
                    break;
                }
                if (Objects.nonNull(target) && MapUtils.isNotEmpty(resMap) && MapUtils.isNotEmpty(couponBatch)) {
                    logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getCouponCard | pin:{} 无有效优惠券", screenItemInfo.getPin());
                    break;
                }
            }

            if (target == null || MapUtils.isEmpty(couponBatch)) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getCouponPopupInfo | pin:{} 无有效优惠券", screenItemInfo.getPin());
                return null;
            }
            //有商品、发券
            //给用户发券
            BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon2(screenItemInfo.getPin(), Collections.singletonList(convertParam(couponBatch)));

            //发失败，快速结束
            if (batchGetCouponResult == null
                    || batchGetCouponResult.getBaseResult() == null
                    || 100 != batchGetCouponResult.getBaseResult().getResultCode()) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getSkuCouponPopupInfo | pin:{}领取优惠券失败", screenItemInfo.getPin());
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
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getSkuCouponPopupInfo | pin:{}领取优惠券失败", screenItemInfo.getPin());
                return null;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("userTag", target);
            jsonObject.put("couponInfo", couponBatch);

            //设置当日用户领取优惠券缓存
            jimRedisService.setEx(kbmyUserIsPopBestCouponInfoKey, JSON.toJSONString(jsonObject), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        }


        JSONObject skuParam = new JSONObject();
        skuParam.put("thirdCategory", Arrays.asList(target.getThirdCategoryIds().split(",")));
        skuParam.put("pageSize", "3");
        skuParam.put("couponBatchId", couponBatch.getString("batchId"));
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("itemId", screenItemInfo.getScreenItemId());
        checkParam.put("pin", screenItemInfo.getPin());
        checkParam.put("jsonObject", skuParam);
        final Map skuMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotJDCouponSearchSkuVega"));
        if (MapUtils.isEmpty(skuMap)) {
            logger.info("RobotSendKBMYMessageToIMVega -> sendCouponMessage | 未查询到有效商品");
            return null;
        }

        List<String> skuIdList = new ArrayList<>();
        List<Map> mapList = (List<Map>) skuMap.get("data");
        for (Map map : mapList) {
            skuIdList.add((String) map.get("skuId"));
        }
        Map<String, Object> param = Maps.newHashMap();
        param.put("skuList", skuIdList);
        param.put("pin", screenItemInfo.getPin());
        final Map skuMap1 = fassExecuteService.executeFaasScriptList(param, Collections.singletonList("RobotBuildSkuListVega"));
        if (MapUtils.isEmpty(skuMap1)) {
            logger.info("RobotSendKBMYMessageToIMVega -> getSkuDetailListMap | 未查询到有效商品");
            return null;
        }

        //发送卡片消息
        JSONObject card = new JSONObject();
        card.put("msgType", "template2");
        card.put("nativeId", "00010251");
        card.put("templateData", buildCouponTemplate(target, couponBatch, skuMap1));
        card.put("screenRecordId", screenItemInfo.getScreenRecordId());
        card.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));

        return card;
    }

    private BatchBaseGetCouponParam convertParam(JSONObject jsonObject) {
        final String ruleId = jsonObject.getString("ruleId");
        final String encryptedKey = jsonObject.getString("encryptedKey");
        BatchBaseGetCouponParam param = new BatchBaseGetCouponParam();
        param.setRuleId(Long.valueOf(ruleId));
        param.setEncryptedKey(encryptedKey);
        return param;
    }

    private JSONObject buildCouponTemplate(UserTagNewsDTO userTagNewsDTO, JSONObject couponInfo, Map skuMap) {
        JSONObject jsonObject = new JSONObject();

        String textTemplate = "[{\"icon\":\"https://img10.360buyimg.com/imagetools/jfs/t1/260912/2/2643/2864/676aaaf4F18ea767b/280f4e60b669ecb7.png\"},{\"light\":\"#FA341E\",\"text\":\"惊喜\",\"fontWeight\":500},{\"light\":\"#FA341E\",\"text\":\"福利：\",\"fontWeight\":500},{\"light\":\"#0C0D0D\",\"text\":\"限时优惠来啦！快来挑选心仪的\"},{\"light\":\"#FA341E\",\"text\":\"「%s」\"},{\"light\":\"#0C0D0D\",\"text\":\"健康好物！\"}]";
        final String format = String.format(textTemplate, userTagNewsDTO.getTagName());
        JSONObject title = new JSONObject();
        title.put("text", format);

        final JSONObject coupon = getCouponTemplate(couponInfo);

        jsonObject.put("title", title);
        jsonObject.put("coupon", coupon);
        jsonObject.put("skuList", skuMap.get("skuList"));

        return jsonObject;
    }


    @NotNull
    private JSONObject getCouponTemplate(JSONObject couponInfo) {
        JSONObject coupon = new JSONObject();

        Instant instant = Instant.ofEpochSecond(couponInfo.getLongValue("activityEndDate"));
        LocalDate date = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String endDate = date.format(formatter);
        final Integer couponStyle = couponInfo.getInteger("couponStyle");

        //折扣券
        if (Objects.equals(couponStyle, 3)) {

            final JSONObject discountDesc = couponInfo.getJSONObject("discountDesc");
            final JSONArray info = discountDesc.getJSONArray("info");
            final JSONObject desc = (JSONObject) info.get(0);
            BigDecimal z = new BigDecimal(desc.getString("discount")).multiply(BigDecimal.valueOf(10)).stripTrailingZeros();

            coupon.put("discount", z);
            coupon.put("discountStr", z + "折");
            coupon.put("couponType", couponStyle);
            coupon.put("couponTypeStr", "折扣券");
            coupon.put("couponDesc", "满" + desc.get("quota") + "享" + z + "折");
            coupon.put("expireTime", "有效期至" + endDate);
            coupon.put("buttonName", "立即使用");
            coupon.put("buttonUrl", getNativeJumpUrl(couponInfo));
            coupon.put("couponId", couponInfo.getString("couponId"));
            coupon.put("batchId", couponInfo.getString("batchId"));
        }
        //东券-满减券
        if (Objects.equals(couponStyle, 0)) {
            coupon.put("discount", couponInfo.get("discount"));
            coupon.put("discountStr", couponInfo.get("discount"));
            coupon.put("couponType", couponStyle);
            coupon.put("couponTypeStr", "满减券");
            coupon.put("couponDesc", "满" + couponInfo.getInteger("quota") + "可用");
            coupon.put("expireTime", "有效期至" + endDate);
            coupon.put("buttonName", "立即使用");
            coupon.put("buttonUrl", getNativeJumpUrl(couponInfo));
            coupon.put("couponId", couponInfo.getString("couponId"));
            coupon.put("batchId", couponInfo.getString("batchId"));
        }
        return coupon;
    }


    /**
     * 原生跳转url
     */
    public String getNativeJumpUrl(JSONObject couponInfo) {
        try {
            String nativeUrl = "openApp.jdMobile://virtual?params=";
            //naive跳转链接
            StringBuilder jdhNativeWatchUrl = new StringBuilder(nativeUrl);
            Map<String, String> map = new HashMap<>();
            map.put("category", "jump");
            map.put("des", "productList");
            map.put("inlet", "234");
            map.put("from", "couponBatch");
            map.put("couponId", couponInfo.getString("batchId"));
            String maps = JsonUtil.toJSONString(map);
            return jdhNativeWatchUrl.append(maps).toString();
        } catch (Throwable t) {
            return null;
        }
    }

    private Map<String, Object> getReceiveCouponResult(String userPin, JSONObject batchInfoJsonObject) {
        Map<String, Object> couponResultMap = new HashMap<>();
        BatchBaseGetCouponParam batchBaseGetCouponParam = new BatchBaseGetCouponParam();
        batchBaseGetCouponParam.setRuleId(batchInfoJsonObject.getLong("ruleId"));
        batchBaseGetCouponParam.setEncryptedKey(batchInfoJsonObject.getString("encryptedKey"));
        BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon2(userPin, Collections.singletonList(batchBaseGetCouponParam));
        if (Objects.nonNull(batchGetCouponResult) && Objects.nonNull(batchGetCouponResult.getBaseResult())
                && 100 == batchGetCouponResult.getBaseResult().getResultCode() && org.apache.commons.collections.MapUtils.isNotEmpty(batchGetCouponResult.getGetCouponResults())) {
            // 过滤领取成功的单个券信息
            List<CouponInfo> batchCouponInfoList = batchGetCouponResult.getGetCouponResults().values()
                    .stream().filter(couponResult -> (Objects.nonNull(couponResult.getBaseResult())
                            && 999 == couponResult.getBaseResult().getResultCode()
                            && Objects.nonNull(couponResult.getCouponInfoList())))
                    .flatMap(couponResult -> couponResult.getCouponInfoList().stream())
                    .collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(batchCouponInfoList)) {
                // 领取成功记一下缓存，用来判断用户账户下是否有这个券
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->优惠券领取成功！userPin={}", userPin);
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
                        logger.error("FrontFassRobotKBMYOpenScreenCard_174Vega->getCouponResult->优惠券类型为折扣券，但是没有折扣信息！pin={}, batchInfoJsonObject={}", userPin, JsonUtil.toJSONString(batchInfoJsonObject));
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


    private JSONObject getChronicDiseaseRepurchaseCard(ScreenItemInfo screenItemInfo) {
        long startTime = System.currentTimeMillis();
        try {
            String userPin = screenItemInfo.getPin();
            // 查询历史购药信息
            MedicationHistoryDTO medicationHistory = getMedicationHistory(screenItemInfo, userPin);
            if (Objects.isNull(medicationHistory) || CollectionUtil.isEmpty(medicationHistory.getOrderContentDTOList())) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->不存在历史购药列表！pin={}", userPin);
                return null;
            }
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->本次筛选出的历史购药信息={}", JsonUtil.toJSONString(medicationHistory));
            // 限制查询：8天内同pin同通用名的只提醒2次
            int cacheTime = medicationHistory.getRemainingDays() < 8 ? medicationHistory.getRemainingDays() + 1 : 8;
            int times = 0;

            String timesCacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchaseCardDisplayTimesCahceKey(screenItemInfo.getScreenItemId(), userPin, medicationHistory.getGenericName());
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->同pin同通用名提醒卡弹出次数缓存key={}", timesCacheKey);
            if (jimRedisService.exsits(timesCacheKey)) {
                times = Integer.parseInt(jimRedisService.get(timesCacheKey));
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->本次查询同pin同通用名提醒卡弹出次数={}", times);
                if (times >= 2) {
                    logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchasePopupInfo->8天内同pin同通用名的提醒卡片只展示2次！pin={}, 通用名={}", userPin, medicationHistory.getGenericName());
                    return null;
                }
            }

            // 主商品skuId筛选
            List<OrderContentDTO> orderContentDTOList = medicationHistory.getOrderContentDTOList();
            MedicationHistoryDTO finalMedicationHistory = medicationHistory;
            Optional<OrderContentDTO> optionalOrderContent = orderContentDTOList.stream().filter(o -> (Objects.nonNull(o.getGenericName()) && Objects.equals(o.getGenericName(), finalMedicationHistory.getGenericName()))).findFirst();
            if (!optionalOrderContent.isPresent()) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchasePopupInfo->没有匹配到到主skuId！pin={} 主通用名genericName={}", userPin, medicationHistory.getGenericName());
                return null;
            }
            // 主skuId相关信息
            OrderContentDTO orderContentDTO = optionalOrderContent.get();

            // 如果先打开的慢病用药提醒弹窗，则从弹窗缓存的提醒卡信息中获取提醒卡信息
            String remindCacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchasePopupCacheCardDisplayCahceKey(screenItemInfo.getScreenItemId(), userPin, medicationHistory.getGenericName());
            if (jimRedisService.exsits(remindCacheKey)) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->存在弹窗提醒缓存的提醒卡信息！缓存key={}", remindCacheKey);
                String remindCacheValue = jimRedisService.get(remindCacheKey);
                JSONObject cache = JsonUtil.parseObject(remindCacheValue);
                // 不同skuId可能存在相同的通用名，但是优惠券不支持其中一个skuId，所以判断缓存中的提醒卡片是不是优惠卡片，是的话当前skuId是不是缓存里的skuId，只有是才会返回
                if (Objects.isNull(cache.get("discountDesc")) || (Objects.nonNull(cache.get("discountDesc")) && Objects.nonNull(cache.get("skuId")) && Objects.equals(cache.get("skuId").toString(), orderContentDTO.getSkuId()))) {
                    times = times + 1;
                    jimRedisService.setEx(timesCacheKey, String.valueOf(times), TimeUtil.getSecondsLeftToSometimeInADay(cacheTime, 0), TimeUnit.SECONDS);
                    return getChronicDiseaseRepurchaseCardByCache(screenItemInfo, cache);
                } else {
                    logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->慢病用药提醒弹窗缓存->当前skuId和缓存提醒卡的skuId有相同的通用名，但是当前skuId不支持缓存skuId的优惠！优惠信息={}, 当前skuId={}, 缓存skuId={}", cache.get("discountDesc"), orderContentDTO.getSkuId(), cache.get("skuId"));
                }
            }

            // 如果先打开的底部导航的开屏，这时没有进过提醒弹窗逻辑没有缓存，则需要查一下有没有开屏实时数据的缓存，有的话返回，没有则走下面的实时查询
            String cacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchaseCardDisplayCahceKey(screenItemInfo.getScreenItemId(), userPin, medicationHistory.getGenericName());
            if (jimRedisService.exsits(cacheKey)) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->存在开屏缓存的提醒卡信息！缓存key={}", cacheKey);
                String bottomEnterMsgCardCache = jimRedisService.get(cacheKey);
                JSONObject cache = JsonUtil.parseObject(bottomEnterMsgCardCache);
                if (Objects.isNull(cache.get("discountDesc")) || (Objects.nonNull(cache.get("discountDesc")) && Objects.nonNull(cache.get("skuId")) && Objects.equals(cache.get("skuId").toString(), orderContentDTO.getSkuId()))) {
                    times = times + 1;
                    jimRedisService.setEx(timesCacheKey, String.valueOf(times), TimeUtil.getSecondsLeftToSometimeInADay(cacheTime, 0), TimeUnit.SECONDS);
                    return getChronicDiseaseRepurchaseCardByCache(screenItemInfo, cache);
                } else {
                    logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->底部导航开屏缓存->当前skuId和缓存提醒卡的skuId有相同的通用名，但是当前skuId不支持缓存skuId的优惠！优惠信息={}, 当前skuId={}, 缓存skuId={}", cache.get("discountDesc"), orderContentDTO.getSkuId(), cache.get("skuId"));
                }
                times = times + 1;
                jimRedisService.setEx(timesCacheKey, String.valueOf(times), TimeUtil.getSecondsLeftToSometimeInADay(cacheTime, 0), TimeUnit.SECONDS);
                return getChronicDiseaseRepurchaseCardByCache(screenItemInfo, cache);
            }

            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->不存在缓存的提醒卡信息！走实时查询！pin={}", userPin);
            // 子skuId列表相关信息
            OrderContentDTO finalOrderContentDTO = orderContentDTO;
            List<OrderContentDTO> subOrderContentList = orderContentDTOList.stream().filter(o -> (Objects.nonNull(o.getSkuId()) && !Objects.equals(o.getSkuId(), finalOrderContentDTO.getSkuId()))).collect(Collectors.toList());
            // 查询用户地址
            AddressInfoDTO addressInfo = getUserAddressInfo(userPin);
            // 查询5个同品skuId
            List<DrugSkuSimpleDTO> drugSkuSimpleDTOS = getSkuId(medicationHistory.getDrugId(), addressInfo, userPin);
            List<String> skuIdList = drugSkuSimpleDTOS.stream().map(d -> d.getSkuId().toString()).collect(Collectors.toList());
            skuIdList.add(orderContentDTO.getSkuId());
            Set<String> skuIdSet = new HashSet<>(skuIdList);
            // 查询是否存在上柜sku
            Map<String, Map<String, String>> isOnSale = getSkuIdListOnSaleResult(skuIdSet);
            if (Objects.isNull(isOnSale) || CollectionUtil.isEmpty(skuIdSet)) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchasePopupInfo->不存在上架的sku！pin={}", userPin);
                return null;
            }
            // 查询是否存在有库存sku
            Boolean isStock = getSkuIdListStockResult(skuIdSet, addressInfo);
            if (!isStock) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->不存有库存的sku！pin={}", userPin);
                return null;
            }
            // 校验是否有价格
            Map<String, ProductInfo> priceInfo = getSkuIdListPriceResult(skuIdSet, userPin);
            if (Objects.isNull(priceInfo)) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->不存在有价格的sku！pin={}", userPin);
                return null;
            }
            skuIdSet = priceInfo.keySet();
            if (!skuIdSet.contains(orderContentDTO.getSkuId())) {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchasePopupInfo->主sku不满足条件，则从同品sku取一个作为主sku展示!");
                List<String> returnSkuIdList = new ArrayList<>(skuIdSet);
                List<DrugSkuSimpleDTO> f = drugSkuSimpleDTOS.stream().filter(d -> d.getSkuId().toString().equals(returnSkuIdList.get(0))).collect(Collectors.toList());
                if (CollectionUtil.isEmpty(f) || Objects.isNull(f.get(0)) || Objects.isNull(isOnSale.get(returnSkuIdList.get(0)))) {
                    logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchasePopupInfo->同品sku信息异常！pin={}", userPin);
                    return null;
                }
                orderContentDTO = new OrderContentDTO();
                orderContentDTO.setSkuId(returnSkuIdList.get(0));
                orderContentDTO.setSkuImg(isOnSale.get(returnSkuIdList.get(0)).get("img_dfs_url"));
                orderContentDTO.setGenericName(f.get(0).getGenericName());
            }
            // 查询优惠券信息
            Map<String, Object> couponInfo = getCouponResult(skuIdSet, userPin, orderContentDTO);
            // 查询商品好评信息
            Map<Long, Map> commentSummarys = getCommentSummarys(orderContentDTO, subOrderContentList);
            // 构建慢病用药提醒卡片信息
            JSONObject cardInfo = new JSONObject();
            cardInfo.put("skuId", orderContentDTO.getSkuId());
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
            String contentType;
            if (Objects.nonNull(couponInfo.get("couponStyle"))) {
                cardInfo.put("cardTitle", "您上次购买的“[" + genericName + "](#)”快用完了吧？限时复购优惠，让健康不断档～");
                cardInfo.put("discountDesc", couponInfo.get("discountDesc"));
                contentType = "drugRepurchase_discount";
            } else {
                // 返回非优惠复购弹窗和卡片
                contentType = "drugRepurchase_common";
                cardInfo.put("cardTitle", "您上次购买的“[" + genericName + "](#)”快用完了吗？请及时关注用药计划，健康不断档～");
            }
            cardInfo.put("contentType", contentType);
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
            times = times + 1;
            jimRedisService.setEx(timesCacheKey, String.valueOf(times), TimeUtil.getSecondsLeftToSometimeInADay(cacheTime, 0), TimeUnit.SECONDS);
            jimRedisService.setEx(cacheKey, cacheValue, TimeUtil.getSecondsLeftToSometimeInADay(cacheTime, 0), TimeUnit.SECONDS);

            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->elapsedTime={}，cacheValue={}", System.currentTimeMillis() - startTime, cacheValue);
            return getChronicDiseaseRepurchaseCardByCache(screenItemInfo, cardInfo);

        } catch (Exception e) {
            logger.error("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCard->error=", e);
        }
        return null;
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

    /**
     * 获取用户历史购药信息
     *
     * @param screenItemInfo
     * @param userPin        用户pin
     * @return 历史购药信息
     */
    private MedicationHistoryDTO getMedicationHistory(ScreenItemInfo screenItemInfo, String userPin) {
        MedicationHistoryReq medicationHistoryReq = new MedicationHistoryReq();
        medicationHistoryReq.setPin(userPin);
        List<MedicationHistoryDTO> medicationHistoryList = laputaBaseServiceRpc.queryMedicationHistoryList(medicationHistoryReq);
        if (CollectionUtil.isEmpty(medicationHistoryList)) {
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getMedicationHistory->历史购药列表为空！pin={}", userPin);
            return null;
        }
        List<MedicationHistoryDTO> filterResult = new ArrayList<>();
        // 过滤药品剩余天数0<=D<=7且剩余天数最小的记录, 且没有提醒卡片弹出过两次
        for (MedicationHistoryDTO medicationHistory : medicationHistoryList) {
            if (medicationHistory.getRemainingDays() >= 0
                    && medicationHistory.getRemainingDays() <= 7
                    && Objects.nonNull(medicationHistory.getDrugId())
                    && Objects.nonNull(medicationHistory.getSkuId())) {
                if (Objects.nonNull(medicationHistory.getThirdCate()) && cateList.contains(medicationHistory.getThirdCate())) {
                    String timesCacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchaseCardDisplayTimesCahceKey(screenItemInfo.getScreenItemId(), userPin, medicationHistory.getGenericName());
                    if (jimRedisService.exsits(timesCacheKey)) {
                        int times = Integer.parseInt(jimRedisService.get(timesCacheKey));
                        if (times < 2) {
                            filterResult.add(medicationHistory);
                        } else {
                            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getMedicationHistory->该药品的提醒卡片已经弹出过两次！药品={}, pin={}", medicationHistory.getGenericName(), userPin);
                        }
                    } else {
                        filterResult.add(medicationHistory);
                    }
                } else {
                    logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getMedicationHistory->该药品三级类目不满足！药品={}, 三级类目={}, pin={}", medicationHistory.getGenericName(), medicationHistory.getThirdCate(), userPin);
                }
            }
        }
        if (CollectionUtil.isEmpty(filterResult)) {
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getMedicationHistory->按条件筛选后历史购药列表为空！pin={}", userPin);
            return null;
        }
        Optional<MedicationHistoryDTO> medicationHistoryFilter = filterResult.stream().min(Comparator.comparingInt(MedicationHistoryDTO::getRemainingDays));
        if (!medicationHistoryFilter.isPresent()) {
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getMedicationHistory->没有满足规则的历史购药记录！pin={}", userPin);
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
            logger.info("RFrontFassRobotKBMYOpenScreenCard_174Vega->不存在上架skuId！skuIdList={}", skuIdSet);
            return null;
        }
        logger.info("RFrontFassRobotKBMYOpenScreenCard_174Vega->crsResult={}", JsonUtil.toJSONString(crsResult));
        for (Map.Entry<String, Map<String, String>> crs : crsResult.getResultMap().entrySet()) {
            if (Objects.isNull(crs.getValue().get("sku_status")) || !Objects.equals("1", crs.getValue().get("sku_status"))) {
                logger.info("RFrontFassRobotKBMYOpenScreenCard_174Vega->存在下架skuId！skuId={}", crs.getKey());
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
            logger.info("RFrontFassRobotKBMYOpenScreenCard_174Vega->不存在有库存的skuId！skuIdList={}", skuIdSet);
            return false;
        }
        // 有货状态 33:有货（现货），39:有货（在途），40:有货（可配货）
        List<String> isStockStatusList = new ArrayList<>(Arrays.asList("33", "39", "40"));
        for (Map.Entry<String, Map<String, String>> rpcResultEntry : rpcResult.entrySet()) {
            if (Objects.isNull(rpcResultEntry.getValue().get("a")) || !isStockStatusList.contains(rpcResultEntry.getValue().get("a"))) {
                logger.info("RFrontFassRobotKBMYOpenScreenCard_174Vega->存在没有有库存的skuId！skuId={}，stockStatus={}", rpcResultEntry.getKey(), rpcResultEntry.getValue().get("a"));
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
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->不存在有价格的skuId！userPin={}, skuIdList={}", userPin, skuIdSet);
            return null;
        }
        Map<String, ProductInfo> productInfoMapResult = new HashMap<>();
        for (Map.Entry<String, ProductInfo> productInfoMapEntry : productInfoMap.entrySet()) {
            if (Objects.nonNull(productInfoMapEntry.getValue().getShowPrice())) {
                productInfoMapResult.put(productInfoMapEntry.getKey(), productInfoMapEntry.getValue());
            } else {
                logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->存在没有价格的skuId！skuId={}, skuInfo={}", productInfoMapEntry.getKey(), productInfoMapEntry.getValue());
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
    private Map<String, Object> getCouponResult(Set<String> skuIdSet, String userPin, OrderContentDTO orderContentDTO) {
        Map<String, Object> couponResultMap = new HashMap<>();
        // 已经领取的优惠券批次id缓存key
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
            logger.info("RFrontFassRobotKBMYOpenScreenCard_174Vega->getCouponResult->没有查到优惠券信息！userPin={}, getAlphaCouponParam={}", userPin, JsonUtil.toJSONString(param));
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
            logger.info("RFrontFassRobotKBMYOpenScreenCard_174Vega->getCouponResult->不存在满足规则的优惠券！userPin={}", userPin);
            return couponResultMap;
        }
        // 根据最优券规则，取第一个优惠券信息
        JSONArray alphaCouponArray = JSON.parseArray(finalCouponInfoMap.get("batchInfo").toString());
        if (Objects.nonNull(alphaCouponArray) && Objects.nonNull(alphaCouponArray.get(0))) {
            JSONObject batchInfoJsonObject = (JSONObject) alphaCouponArray.get(0);
            Map<String, Object> batchGetCouponResult = getReceiveCouponResult(userPin, batchInfoJsonObject);
            if (MapUtils.isNotEmpty(batchGetCouponResult)) {
                return batchGetCouponResult;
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
     * 获取用户弹窗 缓存内容
     *
     * @param screenItemInfo
     * @return
     */
    private JSONObject getUserPopContentCache(ScreenItemInfo screenItemInfo, String contentId) {
        //验证mock数据
//        String example = "{\"aiPeopleHeight\":278,\"msgType\":\"template2\",\"guessTraceAsk\":[\"痛风能用此贴膏吗？\",\"使用洛索洛芬钠凝胶贴膏后会有过敏反应吗？\",\"该贴膏能长期使用吗？\"],\"aiPeopleScreenHeight\":278,\"isIphoneX\":\"https://img13.360buyimg.com/imagetools/jfs/t1/300180/37/7767/52049/682b0a59F07e2e204/4f47e4cc187eabc3.png\",\"templateData\":{\"buttonName\":\"再次购买\",\"orderId\":\"316601004019\",\"skuPrice\":\"61.00\",\"lastPurchaseTime\":\"上次购买时间2025.06.03\",\"cardTitle\":\"您上次购买的“[洛索洛芬钠凝胶贴膏](#)”快用完了吗？请及时关注用药计划，健康不断档～\",\"jumpUrl\":\"openApp.jdMobile://virtual?params={\\\"category\\\":\\\"jump\\\",\\\"des\\\":\\\"orderDetail\\\",\\\"orderId\\\":\\\"316601004019\\\",\\\"fromPage\\\":\\\"kbmy\\\"}\",\"skuName\":\"洛索洛芬钠凝胶贴膏\",\"skuImg\":\"jfs/t1/278067/20/19110/81539/67f8dfefF1013fb11/521581b7254a076d.png\",\"linkUrl\":\"https://item.jd.com/100166796389.html\",\"skuDesc\":\"5万+条评价 99%好评\",\"contentType\":\"drugRepurchase_common\",\"skuId\":\"100166796389\"},\"chatContainerBackgroundImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/317660/12/2066/120104/682b0086F347b31e8/a37ca0a715264067.png\",\"aiPeopleImage\":\"https://img12.360buyimg.com/imagetools/jfs/t1/307348/5/7095/194902/68418c94F64d7ef27/b3156967f56028bb.png\",\"videoUrl\":\"https://laputa-yf.jd.com/WebRTCVideo/pages/index/index?avatarIdLip=daozhentai006&bizCode=daozhentai002&sceneId=NULL\",\"aiPeopleScreenImage\":\"https://img12.360buyimg.com/imagetools/jfs/t1/307348/5/7095/194902/68418c94F64d7ef27/b3156967f56028bb.png\",\"nativeId\":\"00010242\",\"chatTitleBackgruondImg\":\"https://img13.360buyimg.com/imagetools/jfs/t1/300180/37/7767/52049/682b0a59F07e2e204/4f47e4cc187eabc3.png\"}\n";
//
//        if (StringUtil.isNotBlank(contentId)) {
//            logger.info("dsafdsafdsafds9000000000");
//            return JSON.parseObject(example, JSONObject.class);
//        }

        if (StringUtil.isBlank(contentId)) {
            return null;
        }
        this.setContentId(contentId);
        final JSONObject jsonObject = screenToolClientService.getPopupCardJson(screenItemInfo.getPin(), screenItemInfo.getScreenItemId(), contentId);
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getUserPopContentCache | jsonObject:{}", JSON.toJSONString(jsonObject));
        if (Objects.isNull(jsonObject)) {
            return null;
        }
        final String contentType = jsonObject.getString("contentType");
        if (StringUtil.isBlank(contentType)) {
            return null;
        }
        switch (contentType) {
            case "personalQuery":
            case "hotQuery":
                return getHotQuestionCard(screenItemInfo);
            case "hotTip":
                return getTipCard(jsonObject);
            //优惠券
            //慢病复购
            case "drugRepurchase_common":
            case "drugRepurchase_discount":
                return getChronicDiseaseRepurchaseCardByCache(screenItemInfo, jsonObject);
            //AI工具
            case "aiToolTongue":
            case "aiToolPressure":
                return getAiTool(jsonObject);
            case "bestCoupon":
                return getBestCouponCard(screenItemInfo, jsonObject);
            case "dpg":
                return getDPGCard(screenItemInfo, jsonObject);
            default:
                break;
        }
        return null;
    }

    private JSONObject getDPGCard(ScreenItemInfo screenItemInfo, JSONObject jsonObject) {
        //IM需要的卡片内容
        final JSONObject cardInfo = JSON.parseObject(jsonObject.getString("cardInfo"));

        final DpgInfoDetailDTO dpgInfoDetailDTO = JSON.parseObject(cardInfo.getString("dpgInfoDetail"), DpgInfoDetailDTO.class);
        final Map skuInfo = (Map) cardInfo.get("skuInfo");

        //发送文本消息
        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder
                .append("Hi，我是医生大为，您购买的")
                .append(dpgInfoDetailDTO.getMainGenericName())
                .append("搭配")
                .append(dpgInfoDetailDTO.getMatchGenericName())
                .append("使用效果更好。\n")
                .append(dpgInfoDetailDTO.getPharmacistReview());


        List<String> skuIdList = new ArrayList<>();
        List<Map> mapList = (List<Map>) skuInfo.get("data");
        for (Map map : mapList) {
            skuIdList.add((String) map.get("skuId"));
        }
        final Map skuDetailListMap = getSkuDetailListMap(screenItemInfo, skuIdList);
        if (org.apache.commons.collections.MapUtils.isEmpty(skuDetailListMap)) {
            return null;
        }

        //发送卡片消息
        JSONObject card = new JSONObject();
        card.put("text", stringBuilder.toString());
        card.put("textMarkdown", true);
        card.put("msgType", "template2");
        card.put("nativeId", "00010201");
        card.put("templateData", buildSkuListData(skuDetailListMap, dpgInfoDetailDTO.getMatchGenericName(), screenItemInfo));
        card.put("videoUrl", "https://laputa.jd.com/WebRTCVideo/pages/index/index?avatarIdLip=daozhentai007&bizCode=daozhentai002&sceneId=SX174NULL");

        return card;
    }


    private Object buildSkuListData(Map skuInfo, String searchInput, ScreenItemInfo screenItemInfo) {

        final List<Map> skuList = (List<Map>) skuInfo.get("skuList");

        Map templateData = new HashMap();
        List skuBtnList = new ArrayList();
        Map btn = new HashMap();
        if (StringUtil.isNotBlank(searchInput)) {
            btn.put("key", searchInput);
            btn.put("text", "查看更多商品");
            btn.put("clickType", "popUpEvent");
            btn.put("eventAction", "searchSku");
        }
        if (org.apache.commons.collections.MapUtils.isNotEmpty(btn)) {
            skuBtnList.add(btn);
        }

        Map content = new HashMap();
        content.put("skuList", skuList);
        content.put("skuBtnList", skuBtnList);
        Map header = new HashMap();
        header.put("title", "优选健康好物");//可能适合您的商品

        templateData.put("header", header);
        templateData.put("content", content);
        String bgImg = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
        return templateData;
    }


    private JSONObject getBestCouponCard(ScreenItemInfo screenItemInfo, JSONObject jsonObject) {
        final JSONObject cardInfo = jsonObject.getJSONObject("cardInfo");
        final JSONObject userTagObj = cardInfo.getJSONObject("userTag");
        final UserTagNewsDTO userTagNewsDTO = userTagObj.toJavaObject(UserTagNewsDTO.class);
        final JSONObject couponInfo = cardInfo.getJSONObject("couponInfo");

        //发送文本消息
        String text = "## " + userTagNewsDTO.getQuery() + "\n\n" + userTagNewsDTO.getQueryResponse();
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getBestCouponCard text:{}", text);

        JSONObject skuParam = new JSONObject();
        skuParam.put("thirdCategory", Arrays.asList(userTagNewsDTO.getThirdCategoryIds().split(",")));
        skuParam.put("pageSize", "3");
        skuParam.put("couponBatchId", couponInfo.getString("batchId"));
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("itemId", screenItemInfo.getScreenItemId());
        checkParam.put("pin", screenItemInfo.getPin());
        checkParam.put("jsonObject", skuParam);
        final Map skuMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotJDCouponSearchSkuVega"));

        if (org.apache.commons.collections.MapUtils.isEmpty(skuMap)) {
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getBestCouponCard | 未查询到有效商品");
            return null;
        }

        List<String> skuIdList = new ArrayList<>();
        List<JSONObject> mapList = (List<JSONObject>) skuMap.get("data");
        for (JSONObject map : mapList) {
            skuIdList.add(map.getString("skuId"));
        }
        final Map skuDetailListMap = getSkuDetailListMap(screenItemInfo, skuIdList);
        if (org.apache.commons.collections.MapUtils.isEmpty(skuDetailListMap)) {
            return null;
        }

        //发送卡片消息
        JSONObject card = new JSONObject();
        card.put("msgType", "template2");
        card.put("nativeId", "00010251");
        card.put("templateData", buildCouponTemplate(userTagNewsDTO, couponInfo, skuDetailListMap));
        card.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        card.put("videoUrl", "https://laputa.jd.com/WebRTCVideo/pages/index/index?avatarIdLip=daozhentai007&bizCode=daozhentai002&sceneId=SX174NULL");

        return card;
    }

    private Map getSkuDetailListMap(ScreenItemInfo screenItemInfo, List<String> skuIds) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("skuList", skuIds);
        checkParam.put("pin", screenItemInfo.getPin());
        final Map skuMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildSkuListVega"));
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getSkuDetailListMap | skuMap:{}", JSON.toJSONString(skuMap));
        if (org.apache.commons.collections.MapUtils.isEmpty(skuMap)) {
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getSkuDetailListMap | 未查询到有效商品");
            return null;
        }
        return skuMap;
    }

    private JSONObject getChronicDiseaseRepurchaseCardByCache(ScreenItemInfo screenItemInfo, JSONObject jsonObject) {
        long startTime = System.currentTimeMillis();
        JSONObject tipCard = new JSONObject();
        tipCard.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        tipCard.put("nativeId", "00010242");
        tipCard.put("templateData", jsonObject);
        //有优惠、无优惠用的同一个欢迎语
        tipCard.put("videoUrl", "https://laputa.jd.com/WebRTCVideo/pages/index/index?avatarIdLip=daozhentai007&bizCode=daozhentai002&sceneId=SX174NULL");

        try {
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if (Objects.nonNull(sceneCode)) {
                List<String> content = new ArrayList<>(getAiGuessAskResult(screenItemInfo.getPin(), sceneCode, Collections.singletonList(jsonObject.get("skuId").toString())));
                tipCard.put("guessTraceAsk", content.size() > 3 ? content.subList(0, 3) : content);
            }
        } catch (Exception e) {
            logger.error("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCardByCache->获取猜你想问信息error", e);
        }

        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega->getChronicDiseaseRepurchaseCardByCache->elapsedTime={}, tipCard={}", System.currentTimeMillis() - startTime, JsonUtil.toJSONString(tipCard));
        return tipCard;
    }

    private List<String> getAiGuessAskResult(String pin, String sceneCode, List<String> skuList) {
        List<String> content = new ArrayList<>();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("model", "Chatbot");
        jsonObject.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
        jsonObject.put("method", "jdh.chatbot.guess.ask");
        jsonObject.put("scene_code", sceneCode);
        JSONObject parameter = new JSONObject();
        if (CollectionUtil.isNotEmpty(skuList)) {
            List<JSONObject> sku_info_list = new ArrayList<>();
            parameter.put("sku_info_list", sku_info_list);
            for (String skuId : skuList) {
                JSONObject skuO = new JSONObject();
                skuO.put("sku_id", skuId);
                sku_info_list.add(skuO);
            }
        }
        parameter.put("pin", pin);
        jsonObject.put("parameter", parameter);
        String httpResult = sendAiRequest(propertyUtil.getJdh_model_gateway_url() + JDH_MODEL_GATEWAY_URL, jsonObject.toJSONString(), 700);
        content = extractContent(httpResult);
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> 算法返回content:{}", JSON.toJSONString(content));
        return content;
    }

    /**
     * 发起http请求，设置了1s的超时时间
     *
     * @param url
     * @param jsonStr
     * @return
     */
    private String sendAiRequest(String url, String jsonStr, int socketTimeout) {
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(200) // 连接超时
                .setConnectionRequestTimeout(200) // 请求超时
                .setSocketTimeout(socketTimeout) // 套接字超时
                .build();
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
                logger.warn("FrontFassRobotKBMYOpenScreenCard_174Vega -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("FrontFassRobotKBMYOpenScreenCard_174Vega -> sendPostReq | error", e);
        }
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> sendPostReq | result:{}", result);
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
            logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> extractContent | error,throwable", throwable);
        }
        return result;
    }

    private JSONObject getAiTool(JSONObject jsonObject) {
        final String contentType = jsonObject.getString("contentType");
        String title = "中医舌诊";
        String subTitle = "免费！5s极速中医舌诊";
        String content = "总是感觉身体乏力，不知道为什么？一张图告诉你！";
        String jumpUrl = "https://laputa.jd.com/jdh-tongue-diagnose/diagnose/home?sourcechannelid=jdjiankangzhushou&rephoto=1&hy_entry=JDsearchJKZS_AIShezhen";
        String contentPic = "https://img13.360buyimg.com/imagetools/jfs/t1/231895/2/35625/315911/675fee32F0129c84f/5eeafa311f1415d8.png";
        List<String> questions = new ArrayList<>();
        JSONObject tipCard = new JSONObject();
        if (Objects.equals(contentType, "aiToolPressure")) {
            title = "秒测血压";
            subTitle = "随时随地！30秒手机测血压";
            content = "国家信通院专业认证：30秒手机测血压，免费解读血压风险";
            jumpUrl = "openapp.jdmobile://virtual?params={\"category\":\"jump\",\"des\":\"jdmp\",\"appId\":\"C52288A0E2A5E3BD9E461DE5C799E0F4\",\"vapptype\":\"1\",\"path\":\"pages/subPackBlood/land.html\",\"scene\":\"1026\",\"param\":{\"source\":\"20007\"}}";
            contentPic = "https://img10.360buyimg.com/imagetools/jfs/t1/219859/23/50073/233202/675056c1F60be15ce/e6cbd6258181b1d7.jpg";
            //构造猜你追问
            questions.add("高血压平时需要注意什么？");
            questions.add("高血压可能会有哪些疾病风险？");
            questions.add("造成高血压的原因都有哪些？");
            tipCard.put("videoUrl", "https://laputa.jd.com/WebRTCVideo/pages/index/index?avatarIdLip=daozhentai007&bizCode=daozhentai002&sceneId=SX174AICXY");

        } else {
            //构造猜你追问
            questions.add("中医都有哪些养生方法？");
            questions.add("如何判断自己是否体虚？");
            questions.add("总是乏力都有哪些原因？");
            tipCard.put("videoUrl", "https://laputa.jd.com/WebRTCVideo/pages/index/index?avatarIdLip=daozhentai007&bizCode=daozhentai002&sceneId=SX174AISZ");
        }
        tipCard.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        tipCard.put("nativeId", "00010213");
        //构建贴士内容放入
        JSONObject card = new JSONObject();
        card.put("title", title);
        card.put("contentTitle", subTitle);
        card.put("contentPic", contentPic);
        card.put("jumpUrl", jumpUrl);
        card.put("content", content);
        card.put("nativeId", "00010213");
        card.put("guessTraceAsk", questions);
        tipCard.put("templateData", card);
        return tipCard;
    }

    private JSONObject getTipCard(JSONObject jsonObject) {
        JSONObject tipCard = new JSONObject();
        tipCard.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        tipCard.put("nativeId", "00010213");
        tipCard.put("templateData", buildHotTipCard(jsonObject.getString("tipId")));
        return tipCard;
    }


    private JSONObject buildHotTipCard(String contentId) {
        if (StringUtil.isBlank(contentId)) {
            return null;
        }
        ContentParam contentParam = new ContentParam();
        contentParam.setContentId(Long.parseLong(contentId));
        ContentDTO contentDTO = contentExportServiceRpc.queryContentById(contentParam);
        //如果查询内容为空，直接返回
        if (Objects.isNull(contentDTO) || !contentDTO.getContentStatus().equals(1) || CollectionUtils.isEmpty(contentDTO.getContentParagraphs())) {
            return null;
        }
        //构建贴士内容放入
        JSONObject card = new JSONObject();
        card.put("title", "健康小贴士");
        card.put("contentTitle", contentDTO.getContentName());
        card.put("month", DateUtil.getMonth() + "月");
        card.put("day", DateUtil.getDay());
        card.put("weekDay", DateUtil.getWeek());
        if (StringUtil.isNotEmpty(contentDTO.getTitlePicUrl())) {
            if (contentDTO.getTitlePicUrl().contains("https")) {
                card.put("contentPic", contentDTO.getTitlePicUrl());
            } else {
                card.put("contentPic", "https://img10.360buyimg.com/imagetools/" + contentDTO.getTitlePicUrl());
            }
        } else {
            card.put("contentPic", "https://jkimg10.360buyimg.com/pop/jfs/t1/3039/38/22449/3351938/6687a5fbF5a3d256f/8a542285d9becdd4.png");
        }
        StringBuilder sb = new StringBuilder();
        for (ContentParagraphDTO contentParagraph : contentDTO.getContentParagraphs()) {
            if ("2".equals(contentParagraph.getParagraphCode())) {
                sb.append(contentParagraph.getParagraphContent());
            }
        }
        card.put("content", sb.toString());
        card.put("contentId", contentDTO.getContentId());
        card.put("nativeId", "00010213");
        //构造猜你追问
        List<String> questions = robotGenerateContentService.genContentFollowupQuestion(contentDTO);
        if (CollectionUtil.isNotEmpty(questions)) {
            card.put("guessTraceAsk", questions);
        }
        return card;
    }


    private JSONObject getHotQuestionCard(ScreenItemInfo screenItemInfo) {
        //是否从弹窗进入，取置顶问题

        //取用户个性化query
        final List<UserTagNewsDTO> userPersonalQueryMsg = getUserPersonalQueryMsg(screenItemInfo.getPin());

        //取人工配置问题
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        jsonObject.put("nativeId", "00010237");
        jsonObject.put("templateData", build00010237TemplateData(userPersonalQueryMsg, screenItemInfo));
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("videoUrl", "https://laputa.jd.com/WebRTCVideo/pages/index/index?avatarIdLip=daozhentai007&bizCode=daozhentai002&sceneId=SX174GXWD");

        return jsonObject;
    }

    private JSONObject build00010237TemplateData(List<UserTagNewsDTO> userPersonalQueryMsg, ScreenItemInfo screenItemInfo) {
        JSONObject templateData = new JSONObject();

        JSONObject head = new JSONObject();
        head.put("title", "你可能关注的问题");
        head.put("buttonName", "换一换");

        JSONObject body = new JSONObject();
        body.put("questions", getHotQuestions(userPersonalQueryMsg, screenItemInfo));

        templateData.put("head", head);
        templateData.put("body", body);
        return templateData;
    }

    private List<JSONObject> getHotQuestions(List<UserTagNewsDTO> userPersonalQueryMsg, ScreenItemInfo screenItemInfo) {
        List<JSONObject> questions = new ArrayList<>();
        List<JSONObject> nextThreeQuestions = new ArrayList<>();
        //获取置顶query
        if (StringUtil.isNotBlank(this.getContentId())) {
            final JSONObject cardJson = screenToolClientService.getPopupCardJson(screenItemInfo.getPin(), screenItemInfo.getScreenItemId(), this.getContentId());
            if (Objects.nonNull(cardJson)) {
                final String contentType = cardJson.getString("contentType");
                if (StringUtil.equals("hotQuery", contentType)) {

                    //title、text、highlight
                    JSONObject question = new JSONObject();
                    //推荐图标
                    question.put("icon", "https://img11.360buyimg.com/imagetools/jfs/t1/158736/16/51451/4568/674d1dbaF4f5086f2/6a5bd9b6b91437c0.png");
                    question.put("title", cardJson.getString("category"));
                    question.put("text", cardJson.getString("content"));
                    question.put("highlight", Collections.singletonList(cardJson.getString("contentHighlight")));

                    nextThreeQuestions.add(question);
                }

                if (StringUtil.equals("personalQuery", contentType)) {
                    //title、text、highlight
                    JSONObject question = new JSONObject();
                    //推荐图标
                    question.put("icon", "https://img11.360buyimg.com/imagetools/jfs/t1/158736/16/51451/4568/674d1dbaF4f5086f2/6a5bd9b6b91437c0.png");
                    question.put("title", cardJson.getString("titleStr"));
                    question.put("text", cardJson.getString("content"));
                    question.put("highlight", cardJson.getJSONArray("contentHighlight"));

                    nextThreeQuestions.add(question);
                }
            }
        }

        for (Map<String, Object> question : QUESTIONS) {
            JSONObject question1 = new JSONObject();
            question1.putAll(question);
            questions.add(question1);
        }

        Collections.shuffle(userPersonalQueryMsg);
        for (UserTagNewsDTO userTagNewsDTO : userPersonalQueryMsg) {
            JSONObject question = new JSONObject();
            question.put("title", userTagNewsDTO.getTitle());
            question.put("text", userTagNewsDTO.getQuery());
            question.put("highlight", userTagNewsDTO.getHighlights());
            questions.add(question);
        }

        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getHotQuestions | questions:{}", JSON.toJSONString(questions));

        int index = 0;
        final String s = jimRedisService.get(getQuestionIndexKey(screenItemInfo));
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getHotQuestions | index:{}", s);
        if (StringUtil.isNotBlank(s)) {
            index = Integer.parseInt(s);
        }
        int count = 3;
        if (CollectionUtil.isNotEmpty(nextThreeQuestions)) {
            count = 2;
        }
        nextThreeQuestions = getNextThreeQuestions(questions, index, screenItemInfo, count, nextThreeQuestions);
        for (JSONObject jsonObject : nextThreeQuestions) {
            jsonObject.put("askNum", getRandom() + "人问过");
            jsonObject.put("highlightColor", "02B176");
        }
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getHotQuestions | nextThreeQuestions:{}", JSON.toJSONString(nextThreeQuestions));
        return nextThreeQuestions;
    }

    private String getQuestionIndexKey(ScreenItemInfo screenItemInfo) {
        return "RobotKBMYOpenScreenCardVega_getHotQuestions_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
    }

    public List<JSONObject> getNextThreeQuestions(List<JSONObject> questions, int currentIndex, ScreenItemInfo screenItemInfo, int countNum, List<JSONObject> nextThreeQuestions) {
        logger.info("RobotKBMYOpenScreenCardVega -> getNextThreeQuestions | currentIndex:{},countNum:{}", currentIndex, countNum);
        int count = 0;

        while (count < countNum) {
            if (currentIndex + 1 >= questions.size()) {
                currentIndex = 0;
            } else {
                currentIndex = (currentIndex + 1) % questions.size();
            }
            nextThreeQuestions.add(questions.get(currentIndex));
            count++;
        }
        jimRedisService.set(getQuestionIndexKey(screenItemInfo), String.valueOf(currentIndex));
        return nextThreeQuestions;
    }

    private int getRandom() {
        Random random = new Random();
        int min = 50000;
        int max = 100000;
        return random.nextInt(max - min + 1) + min;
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

        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getUserTagNews | 用户标签数据:{}", JsonUtil.toJSONString(tagMap));
        if (MapUtils.isEmpty(tagMap)) {
            return null;
        }
        //查询弹窗过的用户标签query集合:["newsCode","newsCode","newsCode"]
        String newUserNewsCacheStr = jimRedisService.get(newUserNewsCacheKey);
        List<String> beShownNewsCodes = new ArrayList<>();
        if (StringUtil.isNotEmpty(newUserNewsCacheStr)) {
            beShownNewsCodes = JsonUtil.parseArray(newUserNewsCacheStr, String.class);
        }
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega 用户已推送过的子标签:{}", JsonUtil.toJSONString(beShownNewsCodes));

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


    /**
     * 获取用户全部个性化query
     *
     * @param userPin
     * @return
     */
    private List<UserTagNewsDTO> getUserPersonalQueryMsg(String userPin) {
        List<UserTagNewsDTO> result = new ArrayList<>();

        List<String> userTagCode = screenToolClientService.getUserTagCode(userPin);
        logger.info("RobotHealthAssistantOpenScreenKBMYVega -> getUserPersonalQueryMsg | userTagCodes:{}", JSON.toJSONString(userTagCode));
        if (CollectionUtil.isEmpty(userTagCode)) {
            return result;
        }

        for (String tag : userTagCode) {
            final List<UserTagNewsDTO> userTagByTagCode = userTagCacheService.getUserTagByTagCode(tag);
            if (CollectionUtils.isNotEmpty(userTagByTagCode)) {
                result.addAll(userTagByTagCode);
            }
        }
        logger.info("FrontFassRobotKBMYOpenScreenCard_174Vega -> getUserPersonalQueryMsg | 用户标签数据:{}", JsonUtil.toJSONString(result));
        return result;
    }

}
