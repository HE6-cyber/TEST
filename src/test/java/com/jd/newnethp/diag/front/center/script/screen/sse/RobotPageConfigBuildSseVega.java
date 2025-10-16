package com.jd.newnethp.diag.front.center.script.screen.sse;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 新sse流程使用，当前不包含169流程ID（该流程即将下线）
 */
public class RobotPageConfigBuildSseVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Autowired
    private DuccUtil duccUtil;

    //<流程id_bizCode,数字人场景试金石ID>
    private final static Map<String, String> DIGITAL_HUMAN_ABTEST = new HashMap<>();

    /**
     * 上报的实验id
     */
    private final static Map<Long, List<String>> ROBOT_REPORT_ABTEST_ID = new HashMap<>();
    private static final Map<Integer, String> hourGreetingWords = new HashMap<>();
    private static final List<String> dailyGreetings = Lists.newArrayList("您好，健康助手为您服务", "您可以随时向我提问", "今日份的健康小知识已送达");

    static {
        ROBOT_REPORT_ABTEST_ID.put(178L, Arrays.asList("JDHNethpPatient_85661"));
        ROBOT_REPORT_ABTEST_ID.put(172L, Arrays.asList("JDHNethpPatient_91454","JDHNethpPatient_98576","JDHNethpPatient_99504", "JDHNethpPatient_100554"));
        ROBOT_REPORT_ABTEST_ID.put(170L, Arrays.asList("JDHNethpPatient_94053","JDHNethpPatient_98610","JDHNethpPatient_98620","JDHNethpPatient_98621","JDHNethpPatient_99671"));
        hourGreetingWords.put(0, "夜深了，记得早点休息哟~");
        hourGreetingWords.put(1, "夜深了，记得早点休息哟~");
        hourGreetingWords.put(2, "夜深了，记得早点休息哟~");
        hourGreetingWords.put(3, "夜深了，记得早点休息哟~");
        hourGreetingWords.put(4, "有什么健康问题，我可以帮您");
        hourGreetingWords.put(5, "有什么健康问题，我可以帮您");
        hourGreetingWords.put(6, "有什么健康问题，我可以帮您");
        hourGreetingWords.put(7, "上午好呀，喝杯水开启活力一天");
        hourGreetingWords.put(8, "上午好呀，喝杯水开启活力一天");
        hourGreetingWords.put(9, "上午好，深呼吸放松一下吧");
        hourGreetingWords.put(10, "上午好，深呼吸放松一下吧");
        hourGreetingWords.put(11, "上午好，深呼吸放松一下吧");
        hourGreetingWords.put(12, "中午啦，吃点健康午餐，休息一下");
        hourGreetingWords.put(13, "中午啦，吃点健康午餐，休息一下");
        hourGreetingWords.put(14, "下午好，站起来活动一下吧，保持活力！");
        hourGreetingWords.put(15, "下午好，站起来活动一下吧，保持活力！");
        hourGreetingWords.put(16, "下午好，站起来活动一下吧，保持活力！");
        hourGreetingWords.put(17, "傍晚好，打算做点运动吗？");
        hourGreetingWords.put(18, "傍晚好，打算做点运动吗？");
        hourGreetingWords.put(19, "傍晚好，打算做点运动吗？");
        hourGreetingWords.put(20, "嘿，你今天过得怎么样？");
        hourGreetingWords.put(21, "嘿，你今天过得怎么样？");
        hourGreetingWords.put(22, "夜深了，记得早点休息哟~");
        hourGreetingWords.put(23, "夜深了，记得早点休息哟~");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotPageConfigBuildSseVega-->inter:{}", JsonUtil.toJSONString(binding));
        try {
            Object paramObj = binding.getVariable("param");
            Object userPin = binding.getVariable("userPin");
            Object urlObj = binding.getVariable("url");
            Object screenBaseInfoDTO = binding.getVariable("screenBaseInfoDTO");
            if (Objects.isNull(paramObj)) {
                logger.error("RobotPageConfigBuildSseVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo info = (ScreenItemInfo) paramObj;
            String url = (String) urlObj;
            ScreenBaseInfoDTO dto = (ScreenBaseInfoDTO) screenBaseInfoDTO;
            logger.info("RobotPageConfigBuildSseVega dto:{}", JsonUtil.toJSONString(dto));
            logger.info("RobotPageConfigBuildSseVega param:{}", JsonUtil.toJSONString(info));

            //设置前端需要的动态参数：当前角色pin、前端插槽等
            setPageConfig(info, dto, url);

        } catch (Exception e) {
            logger.error("RobotPageConfigBuildSseVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ROBOTPAGECONFIGBUILDVEGA_ERROR, String.format("RobotPageConfigBuildSseVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    /**
     * 判断url中的biz对应枚举值，如果枚举值强制启动或者30分钟内有用户消息，则进入历史，否则进入开屏，特殊逻辑除外
     *
     * @param itemInfo
     * @param baseInfoDTO
     * @param url
     */
    private void setPageConfig(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, String url) {
        String cacheItemJson = jimRedisService.get(ScreenItemInfo.getScreenItemInfoCacheKey(itemInfo.getPin(), itemInfo.getScreenRecordId().toString()));
        ScreenItemInfo cacheItem = itemInfo;
        if (StringUtil.isNotEmpty(cacheItemJson)) {
            cacheItem = JsonUtil.parseObject(cacheItemJson, ScreenItemInfo.class);
        }
        Map slotMap = new HashMap();

        //判断最后一条消息是否30分钟，如果在30分钟内，进入历史页面
        Integer intervalSec = duccUtil.getIntegerConfig(DuccResource.SCREENTOOL_CONFIG, "robot_last_msg_interval_sec", 1800);
        if (itemInfo.getPin().equals("hyonline596") || itemInfo.getPin().equals("hyxinren036")) {
            intervalSec = 300;
        }
        ChatMessage userLastMsg = getUserLastMsg(itemInfo, System.currentTimeMillis() - intervalSec * 1000);
        String bizCode = HttpUtil.getParamFromUrl(itemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
        String skuId = ScreenRecordUtil.getStringValueFromExtInfo(itemInfo.getRecordExtInfo(), "drugskuId");
        abTestHandle(itemInfo, baseInfoDTO, chatbotUrlBizEnum, skuId);

        if (baseInfoDTO.getExtInfo().containsKey("isShowAIPeople") && (boolean) baseInfoDTO.getExtInfo().get("isShowAIPeople")) {
            boolean isNewChat = false;
            if (cacheItem.getExtInfo().containsKey("isNewChat")) {
                isNewChat = (boolean) cacheItem.getExtInfo().get("isNewChat");
            }
            boolean isNewRecord = false;
            if (cacheItem.getExtInfo().containsKey("isNewRecord")) {
                isNewRecord = (boolean) cacheItem.getExtInfo().get("isNewRecord");
            }
            logger.info("RobotPageConfigBuildSseVega -> setPageConfig | isNewChat:{},isNewRecord:{}", isNewChat, isNewRecord);
            if (isNewChat || isNewRecord) {
                baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", true);
            }

            final String skuRedisKey = RobotRedisKeyUtil.getLastConsultSkuRedisKey(itemInfo.getPin(), itemInfo.getSid());
            final String lastSkuId = jimRedisService.get(skuRedisKey);
            if (Objects.equals(lastSkuId, skuId)) {
                baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", false);
            }
        }

        //判断是不是展示开屏
        boolean showOpen = true;
        if (Objects.nonNull(chatbotUrlBizEnum) && chatbotUrlBizEnum.getForceStartSession()) {
            showOpen = false;
        }
        if (Objects.nonNull(userLastMsg)) {
            showOpen = false;
        }
        if (itemInfo.getScreenItemId() == 168L && StringUtil.isNotEmpty(bizCode) && !ChatbotUrlBizEnum.JD_MESSAGE_LIST.getCode().equals(bizCode)) {
            showOpen = false;
        }
        if (showOpen) {
            slotMap.put("beforeMessageLayer", "BeginScreen");
            if (itemInfo.getScreenItemId() == 165L) {
                slotMap.put("beforeMessageLayer", "CombinationScreen");
            }
            baseInfoDTO.getExtInfo().put("enterPullHistory", false);
        } else {
            slotMap.remove("beforeMessageLayer");
            baseInfoDTO.getExtInfo().put("enterPullHistory", true);
            baseInfoDTO.getExtInfo().remove("firstScreenScript");
        }
        if (itemInfo.getScreenItemId() != 165L) {
            if ((boolean) cacheItem.getExtInfo().getOrDefault("isNewChat", false)) {
                baseInfoDTO.getExtInfo().put("welcomeText", getGreetingWord(0));
            } else {
                baseInfoDTO.getExtInfo().put("welcomeText", getGreetingWord(1));
            }
        }

        if (StringUtil.isNotEmpty(bizCode) && baseInfoDTO.getExtInfo().containsKey(bizCode)) {
            logger.info("RobotPageConfigBuildSseVega-->setPageConfig start, bizCode=SymptomDrug");
            JSONObject bizExtInfo = (JSONObject) baseInfoDTO.getExtInfo().get(bizCode);
            for (String key : bizExtInfo.keySet()) {
                baseInfoDTO.getExtInfo().put(key, bizExtInfo.get(key));
            }
        }
        //器械隐私类目展示隐私视频
        if (itemInfo.getScreenItemId().equals(168L)) {
            if (Objects.nonNull(chatbotUrlBizEnum) && ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode().equals(chatbotUrlBizEnum.getCode())) {
                String cidAiPeopleConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "screenTool_cIdAiPeople_itemId_" + itemInfo.getScreenItemId().toString(), "");
                if (StringUtil.isNotEmpty(skuId)) {
                    SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);
                    if (skuInfoDTO == null || skuInfoDTO.getCid() == null) {
                        return;
                    }
                    final JSONObject cidAiPeopleConfigJson = JSON.parseObject(cidAiPeopleConfig);
                    final JSONObject aiPeopleConfig = cidAiPeopleConfigJson.getJSONObject(skuInfoDTO.getCid().toString());
                    final String aiPeopleUrl = aiPeopleConfig.getString("aiPeopleUrl");
                    final String aiPeopleImage = aiPeopleConfig.getString("aiPeopleImage");
                    final String aiPeopleScreenImage = aiPeopleConfig.getString("aiPeopleScreenImage");
                    if (StringUtil.isNotEmpty(aiPeopleUrl)) {
                        baseInfoDTO.getExtInfo().put("aiPeopleUrl", aiPeopleUrl);
                    }
                    logger.info("RobotPageConfigBuildVega setPageConfig, aiPeopleUrl:{}", JsonUtil.toJSONString(aiPeopleUrl));
                    if (StringUtil.isNotEmpty(aiPeopleImage)) {
                        baseInfoDTO.getExtInfo().put("aiPeopleImage", aiPeopleImage);
                    }
                    logger.info("RobotPageConfigBuildVega setPageConfig, aiPeopleImage:{}", JsonUtil.toJSONString(aiPeopleImage));
                    if (StringUtil.isNotEmpty(aiPeopleScreenImage)) {
                        baseInfoDTO.getExtInfo().put("aiPeopleScreenImage", aiPeopleScreenImage);
                    }
                    logger.info("RobotPageConfigBuildVega setPageConfig, aiPeopleScreenImage:{}", JsonUtil.toJSONString(aiPeopleScreenImage));
                }
            }
        }
        logger.info("RobotPageConfigBuildVega setPageConfig, slotMap:{}", JsonUtil.toJSONString(slotMap));
        //补充副标题数据
        baseInfoDTO.getExtInfo().put("slot", slotMap);
    }

    private void abTestHandle(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, ChatbotUrlBizEnum chatbotUrlBizEnum, String skuId) {
        //统一上报AB实验，注意ab实验的分桶参数是字符串类型
        List<String> abIds = ROBOT_REPORT_ABTEST_ID.get(itemInfo.getScreenItemId());
        PageTouchstoneResult touchstoneResult = null;
        StringBuilder buriedStr = new StringBuilder();
        if (CollectionUtil.isNotEmpty(abIds)) {
            for (String abId : abIds) {
                touchstoneResult = getPageTouchstoneResult(itemInfo, abId, TraceUtils.getTraceId());
                if (touchstoneResult.getRunning()) {
                    buriedStr.append(touchstoneResult.getBuriedStr());
                    buriedStr.append(",");
                }
            }
        }
        //药师ab上报
        if (itemInfo.getScreenItemId().equals(170L)) {
            baseInfoDTO.getExtInfo().put("isShowAIPeople", true);
            baseInfoDTO.getExtInfo().put("showShare", false);
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("skuId", skuId);
            paramsMap.put("userPin", itemInfo.getPin());
            paramsMap.put("screenItemId", itemInfo.getScreenItemId());
            Map<String, Object> routerMap = (Map<String, Object>) vegaService.executeScript("SkuDetailRouterCodeABTestVega", paramsMap);
            if (routerMap.containsKey("abTestResult")) {
                touchstoneResult = (PageTouchstoneResult) routerMap.get("abTestResult");
                buriedStr.append(touchstoneResult.getBuriedStr());
                buriedStr.append(",");
            } else {
                touchstoneResult = grayscaleService.pageTouchstone(itemInfo.getPin(), "JDHNethpPatient_95493", null, false);
                buriedStr.append(touchstoneResult.getBuriedStr());
                buriedStr.append(",");
            }
        }

        //营养师ab上报
        if (itemInfo.getScreenItemId().equals(172L)) {
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("skuId", skuId);
            paramsMap.put("userPin", itemInfo.getPin());
            paramsMap.put("screenItemId", itemInfo.getScreenItemId());
            Map<String, Object> routerMap = (Map<String, Object>) vegaService.executeScript("SkuDetailRouterCodeABTestVega", paramsMap);
            if (routerMap.containsKey("abTestResult")) {
                touchstoneResult = (PageTouchstoneResult) routerMap.get("abTestResult");
                buriedStr.append(touchstoneResult.getBuriedStr());
                buriedStr.append(",");
            }
            //营养师科技数字人实验
            touchstoneResult = getPageTouchstoneResult(itemInfo, "JDHNethpPatient_92180", TraceUtils.getTraceId());
            if (touchstoneResult.getRunning()) {
                buriedStr.append(touchstoneResult.getBuriedStr());
                buriedStr.append(",");
                if ("new".equals(touchstoneResult.getLabel())) {
                    String aiConfigStr = "{\"aiPeopleUrl\": \"https://laputa.jd.com/jdtDietitian/pages/index/index?digitalHumanId=5&voiceId=7224&sessionMax=120\"," +
                            "\"aiPeopleImage\": \"https://img10.360buyimg.com/imagetools/jfs/t1/326534/7/1449/224579/6892f1a2F74cd33d2/a5227d4f222511e9.png\"," +
                            "\"aiPeopleScreenImage\": \"https://img10.360buyimg.com/imagetools/jfs/t1/326534/7/1449/224579/6892f1a2F74cd33d2/a5227d4f222511e9.png\"}";
                    baseInfoDTO.getExtInfo().put("jdkjAiPeople", JsonUtil.parseObject(aiConfigStr));
                }
            }
        }
        if (Objects.nonNull(touchstoneResult) && buriedStr.length() > 0) {
            buriedStr = buriedStr.deleteCharAt(buriedStr.length() - 1);
            touchstoneResult.setBuriedStr(buriedStr.toString());
            PageTouchstoneResult abResult = (PageTouchstoneResult) baseInfoDTO.getExtInfo().get("abTestInfo");
            if (Objects.nonNull(abResult) && StringUtil.isNotBlank(abResult.getBuriedStr())) {
                touchstoneResult.setBuriedStr(touchstoneResult.getBuriedStr() + "," + abResult.getBuriedStr());
            }
            baseInfoDTO.getExtInfo().put("abTestInfo", touchstoneResult);
        }
        /**
         * 数字人ab实验
         */
        String abTestId = null;
        String abTestKey = itemInfo.getScreenItemId().toString();
        if (Objects.nonNull(chatbotUrlBizEnum)) {
            abTestKey += "_" + chatbotUrlBizEnum.getCode();
        }
        if (DIGITAL_HUMAN_ABTEST.containsKey(abTestKey)) {
            abTestId = DIGITAL_HUMAN_ABTEST.get(abTestKey);
        } else if (DIGITAL_HUMAN_ABTEST.containsKey(itemInfo.getScreenItemId().toString())) {
            abTestId = DIGITAL_HUMAN_ABTEST.get(itemInfo.getScreenItemId().toString());
        }
        if (StringUtil.isNotEmpty(abTestId)) {
            List<String> abTestIdList = Arrays.asList(abTestId.split(","));
            String traceId = TraceUtils.getTraceId();

            PageTouchstoneResult digitalHumanFlag = null;

            List<String> abBuriedStr = new ArrayList<>();
            // 并行调用试金石
            if (abTestIdList.size() > 1) {
                List<CompletableFuture<PageTouchstoneResult>> futures = abTestIdList.stream()
                        .map(scaleId -> CompletableFuture.supplyAsync(() -> getPageTouchstoneResult(itemInfo, scaleId, traceId)))
                        .collect(Collectors.toList());
                List<PageTouchstoneResult> resultList = futures.stream()
                        .map(CompletableFuture::join)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
                for (PageTouchstoneResult pageTouchstoneResult : resultList) {
                    String abTestIds = pageTouchstoneResult.getExperimentId();
                    if (Objects.equals("JDHNethpPatient_68979", abTestIds)) {
                        digitalHumanFlag = pageTouchstoneResult;
                    } else {
                        abBuriedStr.add(pageTouchstoneResult.getBuriedStr());
                    }
                }
            } else {
                //接入试金石
                digitalHumanFlag = getPageTouchstoneResult(itemInfo, abTestId, traceId);
            }
            if (Objects.nonNull(digitalHumanFlag) && digitalHumanFlag.getRunning() && digitalHumanFlag.getGrayscaleResultBool()) {
                baseInfoDTO.getExtInfo().put("isShowAIPeople", true);
                baseInfoDTO.getExtInfo().put("showShare", false);
            } else {
                baseInfoDTO.getExtInfo().put("isShowAIPeople", false);
            }
            if (CollectionUtil.isNotEmpty(abBuriedStr) && Objects.nonNull(digitalHumanFlag)) {
                digitalHumanFlag.setBuriedStr(digitalHumanFlag.getBuriedStr() + "," + String.join(",", abBuriedStr));
            }
            logger.info("RobotPageConfigBuildSseVega-->abTestHandle end, digitalHumanFlag={}", JsonUtil.toJSONString(digitalHumanFlag));
            if(Objects.nonNull(digitalHumanFlag)) {
                PageTouchstoneResult abResult = (PageTouchstoneResult) baseInfoDTO.getExtInfo().get("abTestInfo");
                if (Objects.nonNull(abResult) && StringUtil.isNotBlank(abResult.getBuriedStr())) {
                    digitalHumanFlag.setBuriedStr(digitalHumanFlag.getBuriedStr() + "," + abResult.getBuriedStr());
                }
                baseInfoDTO.getExtInfo().put("abTestInfo", digitalHumanFlag);
            }
        }
    }


    private PageTouchstoneResult getPageTouchstoneResult(ScreenItemInfo itemInfo, String abTestId, String traceId) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(abTestId);
        pageABTestDTO.setPin(itemInfo.getPin());
        pageABTestDTO.setBoolDefaultValue(false);
        logger.info("RobotPageConfigBuildSseVega setPageConfig, abtest param:{},traceId={}", JsonUtil.toJSONString(pageABTestDTO), traceId);
        PageTouchstoneResult digitalHumanFlag = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("RobotPageConfigBuildSseVega getPageTouchstoneResult result:{},traceId={}", JsonUtil.toJSONString(digitalHumanFlag), traceId);
        return digitalHumanFlag;
    }

    private ChatMessage getUserLastMsg(ScreenItemInfo itemInfo, Long startTime) {
        try {
            //判断最后一条是不是开启新话题系统消息，如果是，则直接返回false
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
            queryMsgParam.setPin(itemInfo.getPin());
            queryMsgParam.setSid(itemInfo.getSid());
            queryMsgParam.setStartTime(startTime);
            queryMsgParam.setEndTime(System.currentTimeMillis());
            logger.info("RobotPageConfigBuildSseVega->queryMsgDesc queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                Optional<ChatMessage> firstMsg = chatMessages.stream().filter(msg -> msg.getFrom().getPin().equals(itemInfo.getPin().toLowerCase())).findFirst();
                if (firstMsg.isPresent()) {
                    return firstMsg.get();
                }
            }
        } catch (Exception e) {
            logger.error("RobotPageConfigBuildSseVega#run getUserLastMsg error", e);
        }
        return null;
    }

    //获取实时欢迎语
    //新用户标记：人设欢迎语
    //开屏状态：按时间段返回欢迎语
    //如果时间欢迎语播放过，则随机从欢迎语配置中获取一个播放
    //兜底：您好，健康管家为您服务
    // userState：0-全新用户
    private List<Map<String, String>> getGreetingWord(int userState) {
        List<Map<String, String>> result = new ArrayList();
        if (userState == 0) {
            //全新用户
            Map<String, String> line1 = new HashMap<>();
            line1.put("logo", "https://img14.360buyimg.com/imagetools/jfs/t1/244125/16/7636/2744/662f81c4F0fef4416/9e6fea6b2d0f44f9.png");
            line1.put("label", "你好，");
            line1.put("content", "很高兴为您服务");
            result.add(line1);
            Map<String, String> line2 = new HashMap<>();
            line2.put("content", "您可以随时向我提问");
            result.add(line2);
        } else {
            LocalTime time = LocalTime.now();
            int hour = time.getHour();
            String hourWord = hourGreetingWords.get(hour);
            List<String> words = new ArrayList<>();
            words.add(hourWord);
            words.addAll(dailyGreetings);
            int randomIndex = new Random().nextInt(words.size());
            String greetingWord = words.get(randomIndex);
            Map<String, String> line = new HashMap<>();
            line.put("content", greetingWord);
            result.add(line);
        }
        return result;
    }
}
