package com.jd.newnethp.diag.front.center.script.screen;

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
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotRoleEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.review.center.export.enums.EnvEnum;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.text.MessageFormat;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class RobotPageConfigBuildVega extends SingletonScript {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private JimRedisService jimRedisService;

    private final static Map<String, String> pageSlotConfigMap = new HashMap();
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Value('${ducc-env}')
    private String env;

    private final static List<String> ABTestInfoKeyList = new ArrayList<>();

    //<流程id_bizCode,数字人场景试金石ID>
    private final static Map<String, String> DIGITAL_HUMAN_ABTEST = new HashMap<>();

    static {
        pageSlotConfigMap.put("beforeMessageLayer", "CombinationScreen");
        pageSlotConfigMap.put("latestMessageReplenish", "CombinedTextAsk");
        pageSlotConfigMap.put("messageExtra", "MessageTool");
        pageSlotConfigMap.put("addonComposerInputBefore", "RefreshSession");
        pageSlotConfigMap.put("navBar", "SlickAvatarBanner");
        DIGITAL_HUMAN_ABTEST.put("163", "JDHNethpPatient_68978");
        DIGITAL_HUMAN_ABTEST.put("168", "JDHNethpPatient_68978");

        ABTestInfoKeyList.add("unionPageTouchstoneResult");
        ABTestInfoKeyList.add("pharmacistProductDetailResult");

    }

    private static final Map<Integer, String> hourGreetingWords = new HashMap<>();

    private static final Map<Long, Map<String, Object>> itemFrontPageConfig = new HashMap<>();

    private static final Map<String, Map<String, Object>> urlBizCode = new HashMap<>();

    private static final Map<String, String> itemRoleInfoConfigMap = new HashMap<>();

    static {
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

        Map<String, Object> pageConfig147 = new HashMap<>();
        pageConfig147.put("chatTitleBackgruondImg", "https://img14.360buyimg.com/imagetools/jfs/t1/233549/14/33693/97124/67bad563F7bfe796a/e579ee33748d1031.png");
        pageConfig147.put("chatContainerBackgroundImg", "https://s2-relay.360buyimg.com/relay/c/cut/7/e3b14aefe6bc9ab6d58c068a8e8dc5f3");
        Map<String, String> appHeadBg147 = new HashMap<>();
        appHeadBg147.put("isIphone", "https://img14.360buyimg.com/imagetools/jfs/t1/233549/14/33693/97124/67bad563F7bfe796a/e579ee33748d1031.png");
        appHeadBg147.put("isAndroid", "https://img10.360buyimg.com/imagetools/jfs/t1/220496/33/39151/2293/662e766fF3a433a20/5155b2118346bb23.png");
        appHeadBg147.put("isIphoneX", "https://img12.360buyimg.com/imagetools/jfs/t1/224392/9/13549/3786/662e766fFf20d6e08/ae82bfe076d48cb3.png");
        pageConfig147.put("appHeadBg", appHeadBg147);
        pageConfig147.put("chatTitleImg", "https://img14.360buyimg.com/imagetools/jfs/t1/258008/35/24829/11479/67be848dF2b02fe0d/886b3d3ac347ae15.png");
        itemFrontPageConfig.put(147L, pageConfig147);
        Map<String, Object> pageConfig163 = new HashMap<>();
        pageConfig163.put("chatTitleBackgruondImg", "https://img14.360buyimg.com/imagetools/jfs/t1/233549/14/33693/97124/67bad563F7bfe796a/e579ee33748d1031.png");
        pageConfig163.put("chatContainerBackgroundImg", "https://s2-relay.360buyimg.com/relay/c/cut/7/e3b14aefe6bc9ab6d58c068a8e8dc5f3");
        Map<String, String> appHeadBg163 = new HashMap<>();
        appHeadBg163.put("isIphone", "https://img14.360buyimg.com/imagetools/jfs/t1/233549/14/33693/97124/67bad563F7bfe796a/e579ee33748d1031.png");
        appHeadBg163.put("isAndroid", "https://img11.360buyimg.com/imagetools/jfs/t1/229344/10/17558/389/66500d12F8684e48e/146ab66764db595f.png");
        appHeadBg163.put("isIphoneX", "https://img13.360buyimg.com/imagetools/jfs/t1/224135/6/17592/439/66500d12F6e137712/8c4206557c7d2aee.png");
        pageConfig163.put("appHeadBg", appHeadBg163);
        pageConfig163.put("chatTitleImg", "https://img12.360buyimg.com/imagetools/jfs/t1/259087/30/25915/11523/67c19ae3Fb27cc389/8adf4cbbf5e7a72e.png");
        itemFrontPageConfig.put(163L, pageConfig163);
        Map<String, Object> extInfoConfig = new HashMap<>();
        extInfoConfig.put("aiPeopleUrl", "https://laputa.jd.com/WebRTCVideo/pages/index/index?bizCode=qixieshi001JS");
        urlBizCode.put(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode(), extInfoConfig);

        String roleInfos147_yfb = "{\"privatePostUrl\":\"https://img14.360buyimg.com/imagetools/jfs/t1/227649/10/22460/632132/6683f5e6F308df3a7/37e2612544afce59.png\",\"publicPostUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/228312/40/38111/355217/67ce3ff4F78f2b754/01d11fea87007e28.png\",\"privatePostCodeUrl\":\"https://jdh-chat.jd.com/chat/robotPro?screenItemId=147&page_sourceid=SHARE&hy_entry=ChatBot_Medlib\",\"roles\":[{\"name\":\"智能药师\",\"nickName\":\"药灵灵\",\"label\":\"智能药师\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/258008/35/24829/11479/67be848dF2b02fe0d/886b3d3ac347ae15.png\",\"pin\":\"JDHchatbot02yfb\",\"bgPost\":\"https://img11.360buyimg.com/imagetools/jfs/t1/272453/3/552/573683/67ceb85bFad82e6fe/c69be17e7db94e6f.png\",\"avatar\":\"https://img10.360buyimg.com/imagetools/jfs/t1/165113/29/44266/69294/66422e24F20e2fb05/37b12f217a8ce5c5.png\",\"roleEnName\":\"pharmacist\",\"voiceName\":\"Microsoft Server Speech Text to Speech Voice (zh-CN, XiaoxiaoNeural)\",\"subTitle\":\"药品问题我帮您\",\"bgPostTitleImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/248278/27/10508/10736/665d5b53F68ccde05/9693319fbdc8cdcc.png\",\"desc\":\"为您解答用药困惑，提供专业用药建议\"}],\"currentPin\":\"JDHchatbot02yfb\"}";
        String roleInfos147_pro = "{\"privatePostUrl\":\"https://img14.360buyimg.com/imagetools/jfs/t1/227649/10/22460/632132/6683f5e6F308df3a7/37e2612544afce59.png\",\"publicPostUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/228312/40/38111/355217/67ce3ff4F78f2b754/01d11fea87007e28.png\",\"privatePostCodeUrl\":\"https://jdh-chat.jd.com/chat/robotPro?screenItemId=147&page_sourceid=SHARE&hy_entry=ChatBot_Medlib\",\"roles\":[{\"name\":\"智能药师\",\"nickName\":\"药灵灵\",\"label\":\"智能药师\",\"labelImg\":\"https://img14.360buyimg.com/imagetools/jfs/t1/258008/35/24829/11479/67be848dF2b02fe0d/886b3d3ac347ae15.png\",\"pin\":\"JDHchatbot02\",\"bgPost\":\"https://img11.360buyimg.com/imagetools/jfs/t1/272453/3/552/573683/67ceb85bFad82e6fe/c69be17e7db94e6f.png\",\"avatar\":\"https://img10.360buyimg.com/imagetools/jfs/t1/165113/29/44266/69294/66422e24F20e2fb05/37b12f217a8ce5c5.png\",\"roleEnName\":\"pharmacist\",\"voiceName\":\"Microsoft Server Speech Text to Speech Voice (zh-CN, XiaoxiaoNeural)\",\"subTitle\":\"药品问题我帮您\",\"bgPostTitleImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/248278/27/10508/10736/665d5b53F68ccde05/9693319fbdc8cdcc.png\",\"desc\":\"为您解答用药困惑，提供专业用药建议\"}],\"currentPin\":\"JDHchatbot02\"}";
        itemRoleInfoConfigMap.put("147_" + EnvEnum.YFB.getEnvDesc(), roleInfos147_yfb);
        itemRoleInfoConfigMap.put("147_" + EnvEnum.PRODUCTION.getEnvDesc(), roleInfos147_pro);
        String roleInfos163_yfb = "{\"privatePostUrl\":\"https://img10.360buyimg.com/imagetools/jfs/t1/248149/32/21946/230879/671a415dF78ba83db/f387e8a0423ea7aa.png\",\"publicPostUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/264260/10/11959/3585526/67863011F4aac95c2/5594d925360bb706.png\",\"roles\":[{\"name\":\"智能医生助理\",\"nickName\":\"康先生\",\"label\":\"智能医生助理\",\"labelImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/259087/30/25915/11523/67c19ae3Fb27cc389/8adf4cbbf5e7a72e.png\",\"pin\":\"JDHchatbot01yfb\",\"bgPost\":\"https://img10.360buyimg.com/imagetools/jfs/t1/247991/29/15106/244478/6694becfF18364659/06972a380a4147b1.png\",\"avatar\":\"https://img13.360buyimg.com/imagetools/jfs/t1/162583/22/29769/142348/6694c0f6F4442f602/cc54abd7df372f91.png\",\"roleEnName\":\"housekeeper\",\"voiceName\":\"Microsoft Server Speech Text to Speech Voice (zh-CN, XiaoxiaoNeural)\",\"subTitle\":\"全方位健康科普\",\"bgPostTitleImg\":\"https://img11.360buyimg.com/imagetools/jfs/t1/241529/21/20505/10530/671a4140F6ae25491/d0507cda4b8e2753.png\",\"desc\":\"为您解答健康问题，提供专业的建议与服务\"}],\"currentPin\":\"JDHchatbot01yfb\"}";
        String roleInfos163_pro = "{\"privatePostUrl\":\"https://img10.360buyimg.com/imagetools/jfs/t1/248149/32/21946/230879/671a415dF78ba83db/f387e8a0423ea7aa.png\",\"publicPostUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/264260/10/11959/3585526/67863011F4aac95c2/5594d925360bb706.png\",\"roles\":[{\"name\":\"智能医生助理\",\"nickName\":\"康先生\",\"label\":\"智能医生助理\",\"labelImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/259087/30/25915/11523/67c19ae3Fb27cc389/8adf4cbbf5e7a72e.png\",\"pin\":\"JDHchatbot01\",\"bgPost\":\"https://img10.360buyimg.com/imagetools/jfs/t1/247991/29/15106/244478/6694becfF18364659/06972a380a4147b1.png\",\"avatar\":\"https://img13.360buyimg.com/imagetools/jfs/t1/162583/22/29769/142348/6694c0f6F4442f602/cc54abd7df372f91.png\",\"roleEnName\":\"housekeeper\",\"voiceName\":\"Microsoft Server Speech Text to Speech Voice (zh-CN, XiaoxiaoNeural)\",\"subTitle\":\"全方位健康科普\",\"bgPostTitleImg\":\"https://img11.360buyimg.com/imagetools/jfs/t1/241529/21/20505/10530/671a4140F6ae25491/d0507cda4b8e2753.png\",\"desc\":\"为您解答健康问题，提供专业的建议与服务\"}],\"currentPin\":\"JDHchatbot01\"}";
        itemRoleInfoConfigMap.put("163_" + EnvEnum.PRODUCTION.getEnvDesc(), roleInfos163_yfb);
        itemRoleInfoConfigMap.put("163_" + EnvEnum.PRODUCTION.getEnvDesc(), roleInfos163_pro);

    }

    private static final List<String> dailyGreetings = Lists.newArrayList("您好，健康助手为您服务", "您可以随时向我提问", "今日份的健康小知识已送达");

    @Override
    public Object run(Binding binding) {
        logger.info("RobotPageConfigBuildVega-->inter:{}", JsonUtil.toJSONString(binding));
        try {
            Object paramObj = binding.getVariable("param");
            Object userPin = binding.getVariable("userPin");
            Object urlObj = binding.getVariable("url");
            Object screenBaseInfoDTO = binding.getVariable("screenBaseInfoDTO");
            if (Objects.isNull(paramObj)) {
                logger.error("RobotPageConfigBuildVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo info = (ScreenItemInfo) paramObj;
            String pin = (String) userPin;
            String url = (String) urlObj;
            ScreenBaseInfoDTO dto = (ScreenBaseInfoDTO) screenBaseInfoDTO;
            logger.info("RobotPageConfigBuildVega dto:{}", JsonUtil.toJSONString(dto));
            logger.info("RobotPageConfigBuildVega param:{}", JsonUtil.toJSONString(info));

            Map<String, Object> objectMap = info.getScreenDetailsExt().get("screenTitle");
            if (MapUtils.isNotEmpty(objectMap)) {
                dto.setIntroduceCardText(buildText(pin, info, objectMap));
                dto.setIntroduceCardUrl(objectMap.get("introduceCardUrl") != null ? objectMap.get("introduceCardUrl").toString() : null);
                dto.setIntroduceFloatCardUrl(objectMap.get("introduceFloatCardUrl") != null ? objectMap.get("introduceFloatCardUrl").toString() : null);
            }

            //设置前端需要的动态参数：当前角色pin、前端插槽等
            setPageConfig(info, dto, url);

        } catch (Exception e) {
            logger.error("RobotPageConfigBuildVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ROBOTPAGECONFIGBUILDVEGA_ERROR, String.format("RobotPageConfigBuildVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    private String buildText(String pin, ScreenItemInfo info, Map<String, Object> objectMap) {
        if (info == null || !objectMap.containsKey("introduceCardText")) {
            return null;
        }
        String peopleNum = getScreenCount(pin, info);
        if (StringUtil.isBlank(peopleNum)) {
            return null;
        }
        String introduceCardText = objectMap.get("introduceCardText").toString();
        introduceCardText = MessageFormat.format(introduceCardText, peopleNum);
        return introduceCardText;
    }

    private String getScreenCount(String pin, ScreenItemInfo info) {
        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(pin);
        param.setScreenItemIds(info.getScreenItemIds());
        Long count = screenToolExportRpc.countScreen(param);
        if (count < 1) {
            return "";
        }
        return count + "+";
    }

    private void setPageConfig(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, String url) {
        String cacheItemJson = jimRedisService.get(ScreenItemInfo.getScreenItemInfoCacheKey(itemInfo.getPin(), itemInfo.getScreenRecordId().toString()));
        ScreenItemInfo cacheItem = itemInfo;
        if (StringUtil.isNotEmpty(cacheItemJson)) {
            cacheItem = JsonUtil.parseObject(cacheItemJson, ScreenItemInfo.class);
        }
        Map slotMap = new HashMap();
        slotMap.putAll(pageSlotConfigMap);

        //判断最后一条消息是否30分钟，如果在30分钟内，进入历史页面
        ChatMessage userLastMsg = getUserLastMsg(itemInfo, System.currentTimeMillis() - 60 * 30 * 1000);

        baseInfoDTO.getExtInfo().put("enterPullHistory", false);

        String bizCode = HttpUtil.getParamFromUrl(itemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
        if (Objects.nonNull(chatbotUrlBizEnum) && chatbotUrlBizEnum.getForceStartSession()) {
            baseInfoDTO.getExtInfo().put("enterPullHistory", true);
            slotMap.remove("beforeMessageLayer");
        } else {
            if (!itemInfo.getUrl().contains("newuser")) {
                if (Objects.nonNull(userLastMsg) || itemInfo.getUrl().contains("jdhAppSendContent")) {
                    baseInfoDTO.getExtInfo().put("enterPullHistory", true);
                    slotMap.remove("beforeMessageLayer");
                }
            }
        }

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
            logger.info("RobotPageConfigBuildVega -> setPageConfig | isNewChat:{},isNewRecord:{}", isNewChat, isNewRecord);
            if (isNewChat || isNewRecord) {
                baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", true);
            }

            final String skuRedisKey = RobotRedisKeyUtil.getLastConsultSkuRedisKey(itemInfo.getPin(), itemInfo.getSid());
            final String lastSkuId = jimRedisService.get(skuRedisKey);
            if (Objects.equals(lastSkuId, skuId)) {
                baseInfoDTO.getExtInfo().put("isPlayWelcomeVideo", false);
            }

        }


        //非弹窗且30min内有消息
        if (Objects.equals(itemInfo.getScreenItemId(), 160L)) {
            slotMap.put("beforeMessageLayer", "BeginScreen");
            JSONObject scripts = new JSONObject();
            scripts.put("headScript", "RobotKBMYFunctionsVega");
            scripts.put("contentScript", "RobotKBMYOpenScreenCardVega");
            baseInfoDTO.getExtInfo().put("firstScreenScript", scripts);
            if (Objects.nonNull(chatbotUrlBizEnum) && Objects.equals(chatbotUrlBizEnum.getCode(), "kbmySendContent")) {
                slotMap.remove("beforeMessageLayer");
                baseInfoDTO.getExtInfo().remove("firstScreenScript");
            }
            //非弹窗且30min内有消息
            if (Objects.isNull(chatbotUrlBizEnum) && Objects.nonNull(userLastMsg)) {
                slotMap.remove("beforeMessageLayer");
                baseInfoDTO.getExtInfo().remove("firstScreenScript");
            }
        }
        ChatbotRoleEnum chatbotRoleEnum = ChatbotRoleEnum.getByChatbotPin(itemInfo.getChatBotPin());
        if (chatbotRoleEnum == ChatbotRoleEnum.NUTRITIONIST_ROBOT || chatbotRoleEnum == ChatbotRoleEnum.PHARMACIST_ROBOT) {
            slotMap.put("firstLayer", "CharacterAnimation");
            slotMap.put("latestMessageReplenish", "GuessYouMayAsk");
            if (chatbotRoleEnum == ChatbotRoleEnum.PHARMACIST_ROBOT) {
                slotMap.put("latestMessageReplenish", "CombinedTextAsk");
            }
            slotMap.remove("beforeMessageLayer");
            baseInfoDTO.getExtInfo().remove("enterPullHistory", true);
        }
        String isRnStr = HttpUtil.getParamFromUrl(itemInfo.getUrl(), "isRN");
        final boolean isRn = StringUtil.isNotBlank(isRnStr);

        //将RN用不到的组件移除
        if (isRn) {
            slotMap.remove("firstLayer");
        }

        //泛场景、RN开屏
        if (StringUtil.isBlank(bizCode) && isRn) {
            slotMap.remove("firstLayer");
            slotMap.put("latestMessageReplenish", "CombinedTextAsk");
            //30min内有消息，进入历史
            if (Objects.nonNull(userLastMsg)) {
                slotMap.remove("beforeMessageLayer");
                baseInfoDTO.getExtInfo().put("enterPullHistory", true);
            } else {
                if (chatbotRoleEnum == ChatbotRoleEnum.NUTRITIONIST_ROBOT) {
                    slotMap.put("beforeMessageLayer", "BeginScreen");
                    JSONObject scripts = new JSONObject();
                    scripts.put("headScript", "RobotNutritionistFunctionsVega");
                    scripts.put("contentScript", "RobotNutritionistOpenScreenCardVega");
                    baseInfoDTO.getExtInfo().put("firstScreenScript", scripts);
                } else if (chatbotRoleEnum == ChatbotRoleEnum.PHARMACIST_ROBOT) {
                    slotMap.put("beforeMessageLayer", "BeginScreen");
                    JSONObject scripts = new JSONObject();
                    scripts.put("headScript", "RobotPharmacistFunctionsVega");
                    scripts.put("contentScript", "RobotPharmacistOpenScreenCardVega");
                    baseInfoDTO.getExtInfo().put("firstScreenScript", scripts);
                }
                if (itemInfo.getScreenItemId() == 169L) {
                    slotMap.put("beforeMessageLayer", "BeginScreen");
                    JSONObject scripts = new JSONObject();
                    scripts.put("headScript", "RobotKBMYFunctions_169Vega");
                    scripts.put("contentScript", "RobotKBMYOpenScreenCardVega");
                    baseInfoDTO.getExtInfo().put("firstScreenScript", scripts);
                    baseInfoDTO.getExtInfo().put("isShowAIPeople", true);

                }

            }
        }

        if (Objects.equals(itemInfo.getScreenItemId(), 169L)) {
            slotMap.put("beforeMessageLayer", "BeginScreen");
            JSONObject scripts = new JSONObject();
            scripts.put("headScript", "RobotKBMYFunctions_169Vega");
            scripts.put("contentScript", "RobotKBMYOpenScreenCardVega");
            baseInfoDTO.getExtInfo().put("firstScreenScript", scripts);
            baseInfoDTO.getExtInfo().put("isShowAIPeople", true);
            baseInfoDTO.getExtInfo().put("ChatPageAIPeopleType", 2);
            if (Objects.nonNull(chatbotUrlBizEnum) && Objects.equals(chatbotUrlBizEnum.getCode(), ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode())) {
                slotMap.remove("beforeMessageLayer");
                baseInfoDTO.getExtInfo().remove("firstScreenScript");
            }
            if (Objects.equals(bizCode, ChatbotUrlBizEnum.KBMY_POPUP_CONTENT.getCode())) {
                baseInfoDTO.getExtInfo().put("screenFlag", 1);
            }
            //非弹窗且30min内有消息
            if (Objects.isNull(chatbotUrlBizEnum) && Objects.nonNull(userLastMsg)) {
                slotMap.remove("beforeMessageLayer");
                baseInfoDTO.getExtInfo().remove("firstScreenScript");
            }
        }

        if (itemInfo.getScreenItemId() == 168L) {
            baseInfoDTO.getExtInfo().put("ChatPageAIPeopleType", 2);
            slotMap.remove("beforeMessageLayer");
        }
        if (Objects.equals(itemInfo.getScreenItemId(), 170L)) {
            slotMap.put("beforeMessageLayer", "BeginScreen");
            //非弹窗且30min内有消息
            if (Objects.nonNull(chatbotUrlBizEnum) || Objects.nonNull(userLastMsg)) {
                slotMap.remove("beforeMessageLayer");
            }
        }
        if (itemInfo.getScreenItemId() != 165L) {
            if ((boolean) cacheItem.getExtInfo().getOrDefault("isNewChat", false)) {
                baseInfoDTO.getExtInfo().put("welcomeText", getGreetingWord(0));
            } else {
                baseInfoDTO.getExtInfo().put("welcomeText", getGreetingWord(1));
            }
        }

        if(itemInfo.getScreenItemId() == 172L && StringUtil.isBlank(bizCode)){
            if (Objects.nonNull(userLastMsg)) {
                slotMap.remove("beforeMessageLayer");
                baseInfoDTO.getExtInfo().put("enterPullHistory", true);
            }else {
                slotMap.put("beforeMessageLayer", "BeginScreen");
            }
        }

        logger.info("RobotPageConfigBuildVega setPageConfig, slotMap:{}", JsonUtil.toJSONString(slotMap));
        //补充副标题数据
        baseInfoDTO.getExtInfo().put("slot", slotMap);
    }

    private void abTestHandle(ScreenItemInfo itemInfo, ScreenBaseInfoDTO baseInfoDTO, ChatbotUrlBizEnum chatbotUrlBizEnum, String skuId) {
        if (itemInfo.getScreenItemId() == 165L) {
            baseInfoDTO.getExtInfo().put("isShowAIPeople", true);
            return;
        }

        //营养师ab上报
        if (itemInfo.getScreenItemId().equals(148L) || itemInfo.getScreenItemId().equals(172L)) {
            String nutritionistABId = "JDHNethpPatient_71966";
            PageTouchstoneResult pageTouchstoneResult = getPageTouchstoneResult(itemInfo, nutritionistABId, TraceUtils.getTraceId());
            baseInfoDTO.getExtInfo().put("abTestInfo", pageTouchstoneResult);
            return;
        }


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
            PageTouchstoneResult pharmacistProductDetailResult = null;
            Map<String, PageTouchstoneResult> abTestKetMap= new HashMap<>();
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
                    if (Objects.equals("JDHNethpPatient_71809", abTestIds)) {
                        unionPageTouchstoneResult = pageTouchstoneResult;
                        abTestKetMap.put("unionPageTouchstoneResult", unionPageTouchstoneResult);
                    } else {
                        digitalHumanFlag = pageTouchstoneResult;
                    }
                }
            } else {
                //接入试金石
                digitalHumanFlag = getPageTouchstoneResult(itemInfo, abTestId, traceId);
            }

            logger.info("RobotPageConfigBuildVega setPageConfig, abtest result:{}", JsonUtil.toJSONString(digitalHumanFlag));
            logger.info("RobotPageConfigBuildVega setPageConfig, unionPageTouchstoneResult result:{}", JsonUtil.toJSONString(unionPageTouchstoneResult));
            logger.info("RobotPageConfigBuildVega setPageConfig, pharmacistProductDetailResult result:{}", JsonUtil.toJSONString(pharmacistProductDetailResult));
            if (digitalHumanFlag.getRunning() && digitalHumanFlag.getGrayscaleResultBool()) {
                baseInfoDTO.getExtInfo().put("isShowAIPeople", true);
                baseInfoDTO.getExtInfo().put("showShare", false);
                if (itemFrontPageConfig.containsKey(itemInfo.getScreenItemId())) {
                    Map<String, Object> itemPageConfig = itemFrontPageConfig.get(itemInfo.getScreenItemId());
                    String roleInfoStr = itemRoleInfoConfigMap.get(itemInfo.getScreenItemId() + "_" + env);
                    JSONObject roleInfo = JsonUtil.parseObject(roleInfoStr);
                    itemPageConfig.put("roleInfo", roleInfo);
                    baseInfoDTO.getExtInfo().putAll(itemPageConfig);
                }
                //器械隐私类目展示隐私视频
                if (Objects.nonNull(chatbotUrlBizEnum) && urlBizCode.containsKey(chatbotUrlBizEnum.getCode())) {
                    if (itemInfo.getScreenItemId().equals(163L) && ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode().equals(chatbotUrlBizEnum.getCode())) {
                        if (StringUtil.isNotEmpty(skuId)) {
                            SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);
                            if (Objects.nonNull(skuInfoDTO) && skuInfoDTO.getCid2() == 9196) {
                                baseInfoDTO.getExtInfo().put("aiPeopleUrl", "https://laputa.jd.com/WebRTCVideo/pages/index/index?avatarIdLip=qixieshi002&bizCode=qixieshi001&sceneId=JS");
                            }
                        }
                    }
                }
            } else {
                baseInfoDTO.getExtInfo().put("isShowAIPeople", false);
                if (itemInfo.getScreenItemId().equals(168L)) {
                    baseInfoDTO.getExtInfo().put("chatTitleImg", "https://img13.360buyimg.com/imagetools/jfs/t1/283656/37/21614/31738/6800c66fF9bd84b91/8a47a77ca711946c.png");
                }
            }
            if (CollectionUtil.isNotEmpty(ABTestInfoKeyList) && Objects.nonNull(digitalHumanFlag)){
                for (String key : ABTestInfoKeyList) {
                    PageTouchstoneResult pageTouchstoneResult = abTestKetMap.get(key);
                    if (Objects.nonNull(pageTouchstoneResult) && StringUtil.isNotBlank(pageTouchstoneResult.getBuriedStr())) {
                        if (StringUtil.isBlank(digitalHumanFlag.getBuriedStr())) {
                            digitalHumanFlag.setBuriedStr(pageTouchstoneResult.getBuriedStr());
                        } else {
                            digitalHumanFlag.setBuriedStr(digitalHumanFlag.getBuriedStr() + "," + pageTouchstoneResult.getBuriedStr());
                        }
                    }
                }
            }
            logger.info("RobotPageConfigBuildVega-->abTestHandle end, digitalHumanFlag={}", JsonUtil.toJSONString(digitalHumanFlag));
            baseInfoDTO.getExtInfo().put("abTestInfo", digitalHumanFlag);
        }
    }


    private PageTouchstoneResult getPageTouchstoneResult(ScreenItemInfo itemInfo, String abTestId, String traceId) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(abTestId);
        pageABTestDTO.setPin(itemInfo.getPin());
        pageABTestDTO.setBoolDefaultValue(false);
        logger.info("RobotPageConfigBuildVega setPageConfig, abtest param:{},traceId={}", JsonUtil.toJSONString(pageABTestDTO), traceId);
        PageTouchstoneResult digitalHumanFlag = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("RobotPageConfigBuildVega getPageTouchstoneResult result:{},traceId={}", JsonUtil.toJSONString(digitalHumanFlag), traceId);
        return digitalHumanFlag;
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

    private ChatMessage getUserLastMsg(ScreenItemInfo itemInfo, Long startTime) {
        try {
            //判断最后一条是不是开启新话题系统消息，如果是，则直接返回false
            QueryMsgParam queryMsgParam = new QueryMsgParam();
            queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
            queryMsgParam.setPin(itemInfo.getPin());
            queryMsgParam.setSid(itemInfo.getSid());
            queryMsgParam.setStartTime(startTime);
            queryMsgParam.setEndTime(System.currentTimeMillis());
            logger.info("RobotPageConfigBuildVega->queryMsgDesc queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
            List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
            if (CollectionUtil.isNotEmpty(chatMessages)) {
                Optional<ChatMessage> firstMsg = chatMessages.stream().filter(msg -> msg.getFrom().getPin().equals(itemInfo.getPin().toLowerCase())).findFirst();
                if (firstMsg.isPresent()) {
                    return firstMsg.get();
                }
            }
        } catch (Exception e) {
            logger.error("RobotPageConfigBuildVega#run getUserLastMsg error", e);
        }
        return null;
    }
}
