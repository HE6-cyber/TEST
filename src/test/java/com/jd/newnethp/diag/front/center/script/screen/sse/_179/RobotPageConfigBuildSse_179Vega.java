package com.jd.newnethp.diag.front.center.script.screen.sse._179;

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
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.ai.JDHDoctorAiAvatarClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.doctor.diag.client.aiavatar.dto.JDHDoctorAiAvatarInfoDTO;
import com.jdh.nethp.doctor.diag.client.aiavatar.param.DoctorAiAvatarInQueryParam;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 医生数字人独立使用，对url做解析
 */
public class RobotPageConfigBuildSse_179Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private AlgorithmExportRpc algorithmExportRpc;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JDHDoctorAiAvatarClientRpc jdhDoctorAiAvatarClientRpc;

    //<流程id_bizCode,数字人场景试金石ID>
    private final static Map<String, String> DIGITAL_HUMAN_ABTEST = new HashMap<>();
    private static final Map<Integer, String> hourGreetingWords = new HashMap<>();
    private static final List<String> dailyGreetings = Lists.newArrayList("您好，健康助手为您服务", "您可以随时向我提问", "今日份的健康小知识已送达");
//
//    static {
//        DIGITAL_HUMAN_ABTEST.put("170", "JDHNethpPatient_68979,JDHNethpPatient_71809,JDHNethpPatient_79232,JDHNethpPatient_79520");
//        hourGreetingWords.put(0, "夜深了，记得早点休息哟~");
//        hourGreetingWords.put(1, "夜深了，记得早点休息哟~");
//        hourGreetingWords.put(2, "夜深了，记得早点休息哟~");
//        hourGreetingWords.put(3, "夜深了，记得早点休息哟~");
//        hourGreetingWords.put(4, "有什么健康问题，我可以帮您");
//        hourGreetingWords.put(5, "有什么健康问题，我可以帮您");
//        hourGreetingWords.put(6, "有什么健康问题，我可以帮您");
//        hourGreetingWords.put(7, "上午好呀，喝杯水开启活力一天");
//        hourGreetingWords.put(8, "上午好呀，喝杯水开启活力一天");
//        hourGreetingWords.put(9, "上午好，深呼吸放松一下吧");
//        hourGreetingWords.put(10, "上午好，深呼吸放松一下吧");
//        hourGreetingWords.put(11, "上午好，深呼吸放松一下吧");
//        hourGreetingWords.put(12, "中午啦，吃点健康午餐，休息一下");
//        hourGreetingWords.put(13, "中午啦，吃点健康午餐，休息一下");
//        hourGreetingWords.put(14, "下午好，站起来活动一下吧，保持活力！");
//        hourGreetingWords.put(15, "下午好，站起来活动一下吧，保持活力！");
//        hourGreetingWords.put(16, "下午好，站起来活动一下吧，保持活力！");
//        hourGreetingWords.put(17, "傍晚好，打算做点运动吗？");
//        hourGreetingWords.put(18, "傍晚好，打算做点运动吗？");
//        hourGreetingWords.put(19, "傍晚好，打算做点运动吗？");
//        hourGreetingWords.put(20, "嘿，你今天过得怎么样？");
//        hourGreetingWords.put(21, "嘿，你今天过得怎么样？");
//        hourGreetingWords.put(22, "夜深了，记得早点休息哟~");
//        hourGreetingWords.put(23, "夜深了，记得早点休息哟~");
//    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotPageConfigBuildSse_179Vega-->inter:{}", JsonUtil.toJSONString(binding));
        try {
            Object paramObj = binding.getVariable("param");
            Object userPin = binding.getVariable("userPin");
            Object urlObj = binding.getVariable("url");
            Object screenBaseInfoDTO = binding.getVariable("screenBaseInfoDTO");
            if (Objects.isNull(paramObj)) {
                logger.error("RobotPageConfigBuildSse_179Vega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo info = (ScreenItemInfo) paramObj;
            String url = (String) urlObj;
            ScreenBaseInfoDTO dto = (ScreenBaseInfoDTO) screenBaseInfoDTO;
            logger.info("RobotPageConfigBuildSse_179Vega dto:{}", JsonUtil.toJSONString(dto));
            logger.info("RobotPageConfigBuildSse_179Vega param:{}", JsonUtil.toJSONString(info));

            //设置前端需要的动态参数：当前角色pin、前端插槽等
            setPageConfig(info, dto, url);

        } catch (Exception e) {
            logger.error("RobotPageConfigBuildSse_179Vega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ROBOTPAGECONFIGBUILDVEGA_ERROR, String.format("RobotPageConfigBuildSse_179Vega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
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
        String bizCode = CreateServiceUtil.getValueFromUrl(itemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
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
            logger.info("RobotPageConfigBuildSse_179Vega -> setPageConfig | isNewChat:{},isNewRecord:{}", isNewChat, isNewRecord);
            if (isNewChat || isNewRecord) {
                baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", true);
            }
            if (!isNewRecord) {
                Map<String, Object> openScreenMsgMap = (Map<String, Object>) baseInfoDTO.getExtInfo().get("openScreenMsg");
                if (Objects.nonNull(openScreenMsgMap)) {
                    Map<String, Object> customBizMap = (Map<String, Object>) openScreenMsgMap.get("customBiz");
                    if (Objects.nonNull(customBizMap)) {
                        // 只有开屏才返回bizCode，若非开屏，移除
                        customBizMap.remove("bizCode");
                    }
                }
            }

            final String skuRedisKey = RobotRedisKeyUtil.getLastConsultSkuRedisKey(itemInfo.getPin(), itemInfo.getSid());
            final String lastSkuId = jimRedisService.get(skuRedisKey);
            if (Objects.equals(lastSkuId, skuId)) {
                baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", false);
            }
        }

        Long doctorId = null;
        if (baseInfoDTO.getExtInfo().containsKey("doctorId")) {
            doctorId = Long.parseLong(baseInfoDTO.getExtInfo().get("doctorId").toString());
        }
        if (doctorId == null) {
            String doctorIdString = CreateServiceUtil.getValueFromUrl(itemInfo.getUrl(), "doctorId");

            if (StringUtil.isBlank(doctorIdString)) {
                String skuIdString = CreateServiceUtil.getValueFromUrl(itemInfo.getUrl(), "skuId");
                if (StringUtil.isNotBlank(skuIdString)) {
                    DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
                    clientParam.setTenantId("JD8888");
                    clientParam.setSkuId(Long.parseLong(skuIdString));
                    DoctorServiceInfoClientDTO dto = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);
                    if (dto == null) {
                        throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_SKU_ID_NULL);
                    } else {
                        doctorId = dto.getDoctorId();
                    }
                } else {
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_SKU_ID_NULL);
                }
            } else {
                doctorId = Long.parseLong(doctorIdString);
            }
        }
        if(doctorId != null){
            // 看医生白名单 下发是否展示播放按钮，这里要注意一下，这个白名单和user-front的白名单保持一致
            String whiteList2 = duccUtil.getStringConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "digital_doctor_white_list2", "1");
            ArrayList<String> whiteDoctorIds2 = Lists.newArrayList(whiteList2.split(","));
            if(whiteDoctorIds2.contains(String.valueOf(doctorId))){
                baseInfoDTO.getExtInfo().put("hideVoice",true);
            }
        }

        if (doctorId != null && baseInfoDTO.getExtInfo().containsKey("aiPeopleUrl")) {
            String aiPeopleUrl = baseInfoDTO.getExtInfo().getOrDefault("aiPeopleUrl", "").toString() + doctorId;
            baseInfoDTO.getExtInfo().put("aiPeopleUrl", aiPeopleUrl);


            Map<String, Object> searchParam = new HashMap<>();
            searchParam.put("bizCode", doctorId);

//            {
//                "code":0,
//                    "msg":"OK",
//                    "data": {
//                "bizCode":"",
//                        "imageUrl":"",
//                        "generateImageUrl":"",
//                        "generateVideoUrl":"",
//                        "generateVideo2Url":"",
//                        "generateCoverImageUrl":"",
//                        "generateCoverVideoUrl":"",
//                        "generateCoverVideo2Url":"",
//                        "appId":"",
//                        "domain":"",
//                        "avatarId":"",
//                        "voiceId":"",
//                        "timeout":""
//            }

            if(grayscaleService.simpleGrayscale("aiDoctorWelcomeMessage",itemInfo.getPin(),false)) {
                DoctorAiAvatarInQueryParam doctorAiAvatarInQueryParam = new DoctorAiAvatarInQueryParam();
                doctorAiAvatarInQueryParam.setTenantType("JD8888");
                doctorAiAvatarInQueryParam.setDoctorId(doctorId);
                JDHDoctorAiAvatarInfoDTO jdhDoctorAiAvatarInfoDTO = jdhDoctorAiAvatarClientRpc.queryDoctorAiAvatarInfo("RobotPageConfigBuildSse_179Vega", doctorAiAvatarInQueryParam);
                if(Objects.nonNull(jdhDoctorAiAvatarInfoDTO) && Objects.equals(jdhDoctorAiAvatarInfoDTO.getHomepageAvatarStatus(), 1) && Objects.equals(jdhDoctorAiAvatarInfoDTO.getHomepageAiAvatarPatientSeeStatus(), 1)){
                    // 数字人底图
                    baseInfoDTO.getExtInfo().put("aiPeopleImage", jdhDoctorAiAvatarInfoDTO.getDoctorDealAvatarDiagramUrl());
                    // 视频底图
                    baseInfoDTO.getExtInfo().put("aiPeopleScreenImage", jdhDoctorAiAvatarInfoDTO.getHomepageHeadAiAvatarImgUrl());
                }
            }else{
                //generateImageUrl是半链，需要前面拼接，https://img12.360buyimg.com/imagetools/
                Map<String, Object> doctorResources = algorithmExportRpc.authSearch("doctorResources", searchParam);
                String generateImageUrl = doctorResources.getOrDefault("generateImageUrl", "").toString();
                if (StringUtil.isNotBlank(generateImageUrl)) {
                    generateImageUrl = "https://img12.360buyimg.com/imagetools/" + generateImageUrl;
                    baseInfoDTO.getExtInfo().put("aiPeopleImage", generateImageUrl);
                    baseInfoDTO.getExtInfo().put("aiPeopleScreenImage", generateImageUrl);
                }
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
        if (showOpen) {
            slotMap.put("beforeMessageLayer", "BeginScreen");
            baseInfoDTO.getExtInfo().put("enterPullHistory", false);
        } else {
            slotMap.remove("beforeMessageLayer");
            baseInfoDTO.getExtInfo().put("enterPullHistory", true);
            baseInfoDTO.getExtInfo().remove("firstScreenScript");
        }
        if ((boolean) cacheItem.getExtInfo().getOrDefault("isNewChat", false)) {
            baseInfoDTO.getExtInfo().put("welcomeText", getGreetingWord(0));
        } else {
            baseInfoDTO.getExtInfo().put("welcomeText", getGreetingWord(1));
        }

        if (StringUtil.isNotEmpty(bizCode) && baseInfoDTO.getExtInfo().containsKey(bizCode)) {
            logger.info("RobotPageConfigBuildSse_179Vega-->setPageConfig start, bizCode=SymptomDrug");
            JSONObject bizExtInfo = (JSONObject) baseInfoDTO.getExtInfo().get(bizCode);
            for (String key : bizExtInfo.keySet()) {
                baseInfoDTO.getExtInfo().put(key, bizExtInfo.get(key));
            }
        }

        logger.info("RobotPageConfigBuildSse_179Vega setPageConfig, slotMap:{}", JsonUtil.toJSONString(slotMap));
        //补充副标题数据
        baseInfoDTO.getExtInfo().put("slot", slotMap);
    }

    private void abTestHandle(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, ChatbotUrlBizEnum chatbotUrlBizEnum, String skuId) {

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
            PageTouchstoneResult unionPageTouchstoneResult = null;
            PageTouchstoneResult pharmacistPromptResult = null;
            PageTouchstoneResult pharmacistProductDetailResult = null;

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

            logger.info("RobotPageConfigBuildSse_179Vega setPageConfig, abtest result:{}", JsonUtil.toJSONString(digitalHumanFlag));
            logger.info("RobotPageConfigBuildSse_179Vega setPageConfig, unionPageTouchstoneResult result:{}", JsonUtil.toJSONString(unionPageTouchstoneResult));
            logger.info("RobotPageConfigBuildSse_179Vega setPageConfig, pharmacistPromptResult result:{}", JsonUtil.toJSONString(pharmacistPromptResult));
            logger.info("RobotPageConfigBuildSse_179Vega setPageConfig, pharmacistProductDetailResult result:{}", JsonUtil.toJSONString(pharmacistProductDetailResult));
            if (digitalHumanFlag.getRunning() && digitalHumanFlag.getGrayscaleResultBool()) {
                baseInfoDTO.getExtInfo().put("isShowAIPeople", true);
                baseInfoDTO.getExtInfo().put("showShare", false);
            } else {
                baseInfoDTO.getExtInfo().put("isShowAIPeople", false);
            }
            if (CollectionUtil.isNotEmpty(abBuriedStr) && Objects.nonNull(digitalHumanFlag)) {
                digitalHumanFlag.setBuriedStr(digitalHumanFlag.getBuriedStr() + "," + String.join(",", abBuriedStr));
            }
            logger.info("RobotPageConfigBuildSse_179Vega-->abTestHandle end, digitalHumanFlag={}", JsonUtil.toJSONString(digitalHumanFlag));
            baseInfoDTO.getExtInfo().put("abTestInfo", digitalHumanFlag);
        }
    }


    private PageTouchstoneResult getPageTouchstoneResult(ScreenItemInfo itemInfo, String abTestId, String traceId) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(abTestId);
        pageABTestDTO.setPin(itemInfo.getPin());
        pageABTestDTO.setBoolDefaultValue(false);
        logger.info("RobotPageConfigBuildSse_179Vega setPageConfig, abtest param:{},traceId={}", JsonUtil.toJSONString(pageABTestDTO), traceId);
        PageTouchstoneResult digitalHumanFlag = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("RobotPageConfigBuildSse_179Vega getPageTouchstoneResult result:{},traceId={}", JsonUtil.toJSONString(digitalHumanFlag), traceId);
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
            logger.info("RobotPageConfigBuildSse_179Vega->queryMsgDesc queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                Optional<ChatMessage> firstMsg = chatMessages.stream().filter(msg -> msg.getFrom().getPin().equals(itemInfo.getPin().toLowerCase())).findFirst();
                if (firstMsg.isPresent()) {
                    return firstMsg.get();
                }
            }
        } catch (Exception e) {
            logger.error("RobotPageConfigBuildSse_179Vega#run getUserLastMsg error", e);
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