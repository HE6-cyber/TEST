package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.material.jsf.data.advert.AdvertGroupResult;
import com.jd.material.jsf.data.advert.AdvertResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.marketing.MaterialConfigRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolClientService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class RobotHealthAssistantOpenScreenVega extends SingletonScript {

    @Resource
    private ScreenToolExportRpc screenToolExportRpc;

    @Resource
    private JimRedisService jimRedisService;

    @Resource
    private ScreenToolClientService screenToolClientService;
    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private MaterialConfigRpcService materialConfigRpcService;

    @Autowired
    private DuccUtil duccUtil;
    /**
     * 默认流程ID
     */
    private final static Long screenItemId = 159L;

    private final static String TitleStyleFormat = "<span style=\"font-family: 'PingFang SC'; font-size: 16px; line-height:16px; font-weight:bold; color: #0C0D0D;margin: 0; padding: 0;\">%s</span>";

    private final static String ContentStyleFormat = "<span style=\"font-family: 'PingFang SC'; font-size: 14px; line-height:14px; color: #646464;margin: 0; padding: 0;\">%s</span>";
    private final static String JumpUrlFormat = "openApp.jdHealth://virtual?params={\"category\":\"jump\",\"des\":\"jdReactCommon\",\"moduleName\":\"JDReactJDHAIAssistant\",\"appName\":\"jdhealth\", \"disableReuse\": \"2\",\"transparentenable\":\"true\",\"param\":%s}";

    private final static String BottomNavJumpUrlFormat = "openApp.jdHealth://virtual?params={\"category\":\"jump\",\"des\":\"jdReactCommon\",\"moduleName\":\"JDReactJDHAIAssistant\",\"appName\":\"jdhealth\", \"disableReuse\": \"2\",\"transparentenable\":\"true\",\"param\":%s}";


    private static final List<String> MOOD_HOLE_TEXT = Arrays.asList(
            "中年危机真的存在吗？",
            "如何与青春期的孩子沟通？",
            "如何培养独立自主的能力？",
            "“网瘾”真的一无是处吗？",
            "如何应对诱惑保持婚姻忠诚？",
            "网络时代如何平衡虚拟世界和现实生活？",
            "父母如何帮孩子树立正确的人生观？",
            "该如何面对生活中的“不如意”？",
            "青春期的性教育怎么聊？",
            "中年危机vs中年良机，如何化挑战为机遇？",
            "青春期规划：如何找到人生方向？",
            "亲子关系重塑：如何在尊重中实现共同成长？",
            "婚姻生活中如何重燃爱火？",
            "压力管理小妙招？",
            "“拖延症”怎么破解？",
            "怎样维系老友谊，发展新人脉？"
    );

    @Override
    public Object run(Binding binding) {
        String userPin = (String) binding.getVariable("userPin");
        String source = (String) binding.getVariable("source");
        String deviceId = (String) binding.getVariable("deviceId");
        logger.info("RobotHealthAssistantOpenScreenVega -> run | userPin:{}", userPin);
        String day = DateUtil.getShortDate();
        String newsShowKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_NEWS_DAY_SHOW_KEY, userPin, screenItemId, day);
        if (jimRedisService.exsits(newsShowKey)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> 消息推送失败，不满足30分钟时效要求");
            return null;
        }
        //新用户弹框
        Map<String, Object> userMsg = getNewUserMsg(userPin);
        //心情树洞
        if (MapUtils.isEmpty(userMsg)) {
            userMsg = getMoodHoleMsg(userPin);
        }
        //热门问答弹框
        if (MapUtils.isEmpty(userMsg)) {
            userMsg = getHotQueryMsg(userPin);
        }
        //小贴士弹框
        if (MapUtils.isEmpty(userMsg)) {
            userMsg = getHotTipMsg(userPin);
        }
        //个性化问答弹框
        if (MapUtils.isEmpty(userMsg)) {
            userMsg = getPersonalQueryMsg(userPin);
        }

        if (MapUtils.isNotEmpty(userMsg)) {
            //如果返回了消息，记录发送标记30分钟
            jimRedisService.setEx(newsShowKey, String.valueOf(System.currentTimeMillis()), 30, TimeUnit.MINUTES);
        }
        return userMsg;
    }

    private Map<String, Object> getMoodHoleMsg(String userPin) {
        logger.info("RobotHealthAssistantOpenScreenVega -> getMoodHoleMsg | enter pin:{}", userPin);

        final String jdhAppUserIsPopMoodHoldKey = RobotRedisKeyUtil.getJDHAPPUserIsPopMoodHoldKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(jdhAppUserIsPopMoodHoldKey);
        //今日已推送过心情树洞，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getMoodHoleMsg | 今日已推送过心情树洞，pin:{}", userPin);
            return null;
        }
        final String jdhAppUserIsClickPopMoodHoleKey = RobotRedisKeyUtil.getJDHAPPUserIsClickPopMoodHoleKey(screenItemId, userPin);
        if (jimRedisService.exsits(jdhAppUserIsClickPopMoodHoleKey)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getMoodHoleMsg | 推送过但用户（未）点击标识还存在，pin:{}", userPin);
            return null;
        }

        String content = null;
        final String jdhAppUserPopMoodHoleTextKey = RobotRedisKeyUtil.getJdhAppUserPopMoodHoleTextKey(screenItemId, userPin);
        final String string = jimRedisService.get(jdhAppUserPopMoodHoleTextKey);
        logger.info("RobotHealthAssistantOpenScreenVega -> getMoodHoleMsg | 已推荐心情树洞文案:{}", string);
        List<String> strings = JSON.parseArray(string, String.class);
        if (CollectionUtils.isEmpty(strings)) {
            strings = new ArrayList<>();
        }
        for (String s : MOOD_HOLE_TEXT) {
            if (!strings.contains(s)) {
                content = s;
                strings.add(s);
                break;
            }
        }

        if (StringUtil.isBlank(content)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getHealthTipCard | 当前无有效心情树洞文案");
            return null;
        }
        strings.add(content);
        jimRedisService.setEx(jdhAppUserPopMoodHoleTextKey, JSON.toJSONString(strings), 30, TimeUnit.DAYS);

        Map<String, Object> moodHole = new HashMap(16);
        moodHole.put("content", String.format(ContentStyleFormat, content));
        moodHole.put("title", String.format(TitleStyleFormat, "<span style=\"color: #00B4C4;\">心情树洞</span>"));
        moodHole.put("showOpenScreen", true);
        Map<String, Object> extentMap = new HashMap<>(8);
        extentMap.put("image", "https://jkimg10.360buyimg.com/pop/jfs/t1/171894/11/48184/16580/66f8dc69F2da96004/38bbcf150f7c94e7.png");
        extentMap.put("bgImage", "https://jkimg10.360buyimg.com/pop/jfs/t1/237645/18/25247/2862/66dfaddcF0ba3f60f/a167f91bd6139780.png");
        extentMap.put("arrowIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/173383/1/45289/543/66d286beFf0facc8b/dfb3d06af528a34a.png");
        extentMap.put("closeIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/92471/31/47396/966/66d286aeF3c3dea8f/3f1c72169e24865a.png");
        extentMap.put("popType", "moodHole");
        extentMap.put("scene", screenItemId);
        extentMap.put("pageSourceId", "JKAPP_popUp");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("page_sourceid", "JKAPP_popUp");
        paramsMap.put("screenItemId", screenItemId);
        paramsMap.put("type", "moodHole");
        paramsMap.put("biz", "jdhAppSendContent");
        final String uuid = UuidUtils.getUUID();
        paramsMap.put("contentId", uuid);
        extentMap.put("jumpUrl", String.format(JumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        paramsMap.put("page_sourceid", "JKAPP");
        extentMap.put("bottomNavJumpUrl", String.format(BottomNavJumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        moodHole.put("extendsMap", extentMap);

        //设置用户今日已弹窗标识
        jimRedisService.setEx(jdhAppUserIsPopMoodHoldKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        //推送过后，先默认用户不点击，设置T+3后过期,用户点击后再更新为T+2
        jimRedisService.setEx(jdhAppUserIsClickPopMoodHoleKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(3, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        UserTagNewsDTO userTagNewsDTO = new UserTagNewsDTO();
        userTagNewsDTO.setContentId(uuid);
        userTagNewsDTO.setContentType("moodHole");
        userTagNewsDTO.setNewsContent(content);

        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(userTagNewsDTO), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        return moodHole;
    }

    private Map<String, Object> getPersonalQueryMsg(String userPin) {
        logger.info("RobotHealthAssistantOpenScreenVega -> getPersonalQueryMsg | enter pin:{}", userPin);
        if (getUserTodayIsPopContent(userPin)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getPersonalQueryMsg | 今日已推送过一级内容，pin:{}", userPin);
            return null;
        }

        final String jdhAppUserIsPopPersonalQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsPopPersonalQueryKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(jdhAppUserIsPopPersonalQueryKey);
        //今日已推送过个性化问答，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getPersonalQueryMsg | 今日已推送过个性化问答，pin:{}", userPin);
            return null;
        }
        final String jdhAppUserIsClickPopPersonalQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsClickPopPersonalQueryKey(screenItemId, userPin);
        if (jimRedisService.exsits(jdhAppUserIsClickPopPersonalQueryKey)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getPersonalQueryMsg | 推送过但用户（未）点击标识还存在，pin:{}", userPin);
            return null;
        }


        //用户pin匹配不到用户标签，不推送
        List<String> userTagCode = screenToolClientService.getUserTagCode(userPin);
        logger.info("RobotHealthAssistantOpenScreenVega -> getPersonalQueryMsg | userTagCode:{}", JSON.toJSONString(userTagCode));
        if (CollectionUtil.isEmpty(userTagCode)) {
            return null;
        }

        //用户标签查询到query词，如果重复不推送,无query词，不推送
        String hasExposeQueryWordsCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_NEW_USER_SHOW_CONTENT_KEY, userPin, screenItemId);
        UserTagNewsDTO personalTag = getUserTagNews(userTagCode, hasExposeQueryWordsCacheKey);
        if (Objects.isNull(personalTag)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getPersonalQueryMsg | 无有效个性化内容，pin:{}", userPin);
            return null;
        }

        Map<String, Object> personalQuery = new HashMap(16);
        String content = personalTag.getNewsContent();
        if (StringUtil.isNotEmpty(personalTag.getEndText())) {
            content += personalTag.getEndText();
        }
        personalQuery.put("content", String.format(ContentStyleFormat, content));
        personalQuery.put("title", String.format(TitleStyleFormat, "<span style=\"color: #00B4C4;\">" + personalTag.getTitle() + "</span>"));
        personalQuery.put("showOpenScreen", true);
        Map<String, Object> extentMap = new HashMap<>(8);
        extentMap.put("image", "https://jkimg10.360buyimg.com/pop/jfs/t1/171894/11/48184/16580/66f8dc69F2da96004/38bbcf150f7c94e7.png");
        extentMap.put("bgImage", "https://jkimg10.360buyimg.com/pop/jfs/t1/237645/18/25247/2862/66dfaddcF0ba3f60f/a167f91bd6139780.png");
        extentMap.put("arrowIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/173383/1/45289/543/66d286beFf0facc8b/dfb3d06af528a34a.png");
        extentMap.put("closeIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/92471/31/47396/966/66d286aeF3c3dea8f/3f1c72169e24865a.png");
        extentMap.put("popType", "personalQuery");
        extentMap.put("scene", screenItemId);
        extentMap.put("pageSourceId", "JKAPP_popUp");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("page_sourceid", "JKAPP_popUp");
        paramsMap.put("screenItemId", screenItemId);
        paramsMap.put("type", "personalQuery");
        paramsMap.put("biz", ChatbotUrlBizEnum.JDH_APP_POPUP_NEWUSER.getCode());
        final String uuid = UuidUtils.getUUID();
        paramsMap.put("contentId", uuid);
        extentMap.put("jumpUrl", String.format(JumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        paramsMap.put("page_sourceid", "JKAPP");
        extentMap.put("bottomNavJumpUrl", String.format(BottomNavJumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        personalQuery.put("extendsMap", extentMap);

        //设置用户今日已弹窗标识
        jimRedisService.setEx(jdhAppUserIsPopPersonalQueryKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        //修改为默认T+1
        Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(1, 0);
        jimRedisService.setEx(jdhAppUserIsClickPopPersonalQueryKey, "1", secondsLeftToSometimeInADay, TimeUnit.SECONDS);

        //设置id对应缓存
        personalTag.setContentId(uuid);
        personalTag.setContentType("personalQuery");
        personalTag.setNewsContent(personalTag.getNewsContent());

        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(personalTag), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        return personalQuery;
    }

    private Map<String, Object> getHotTipMsg(String userPin) {

        Map<String, Object> hotTip = new HashMap<>();

        if (getUserTodayIsPopContent(userPin)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getHotTipMsg | 今日已推送过一级内容，pin:{}", userPin);
            return null;
        }

        final String jdhAppUserIsPopHotTipKey = RobotRedisKeyUtil.getJDHAPPUserIsPopHotTipKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(jdhAppUserIsPopHotTipKey);
        //今日已推送过热门贴士，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getHotTipMsg | 今日已推送过热门贴士，pin:{}", userPin);
            return null;
        }
        final List<AdvertGroupResult> advertGroupResults = materialConfigRpcService.queryMaterialAdverts(Collections.singletonList("07608538"));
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
            logger.info("RobotHealthAssistantOpenScreenVega -> getHealthTipCard | 今日无有效热门贴士，pin:{}", userPin);
            return null;
        }

        final List<String> comment = advertResult.getComment();
        logger.info("RobotHealthAssistantOpenScreenVega -> getHealthTipCard | comment:{}", JSON.toJSONString(comment));
        if (CollectionUtils.isEmpty(comment)) {
            return null;
        }

        String contentId = null;
        final String jdhAppUserPopHotTipIdKey = RobotRedisKeyUtil.getJdhAppUserPopHotTipIdKey(screenItemId, userPin);
        final String string = jimRedisService.get(jdhAppUserPopHotTipIdKey);
        logger.info("RobotHealthAssistantOpenScreenVega -> getHealthTipCard | 已推荐小贴士id:{}", string);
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
            logger.info("RobotHealthAssistantOpenScreenVega -> getHealthTipCard | 当前无有效小贴士id");
            return null;
        }
        strings.add(contentId);
        jimRedisService.set(jdhAppUserPopHotTipIdKey, JSON.toJSONString(strings));
        //查询小贴士内容
        ContentParam contentParam = new ContentParam();
        contentParam.setContentId(Long.parseLong(contentId));
        ContentDTO contentDTO = contentExportServiceRpc.queryContentById(contentParam);
        //如果查询内容为空，直接返回
        if (Objects.isNull(contentDTO) || !contentDTO.getContentStatus().equals(1) || CollectionUtils.isEmpty(contentDTO.getContentParagraphs())) {
            return null;
        }

        hotTip.put("content", String.format(ContentStyleFormat, contentDTO.getContentName()));
        hotTip.put("title", String.format(TitleStyleFormat, "今日的<span style=\"color: #00B4C4;\">健康小知识</span>来啦"));
        hotTip.put("showOpenScreen", true);
        Map<String, Object> extentMap = new HashMap<>(8);
        extentMap.put("image", "https://jkimg10.360buyimg.com/pop/jfs/t1/171894/11/48184/16580/66f8dc69F2da96004/38bbcf150f7c94e7.png");
        extentMap.put("bgImage", "https://jkimg10.360buyimg.com/pop/jfs/t1/237645/18/25247/2862/66dfaddcF0ba3f60f/a167f91bd6139780.png");
        extentMap.put("arrowIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/173383/1/45289/543/66d286beFf0facc8b/dfb3d06af528a34a.png");
        extentMap.put("closeIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/92471/31/47396/966/66d286aeF3c3dea8f/3f1c72169e24865a.png");
        extentMap.put("popType", "hotTip");
        extentMap.put("scene", screenItemId);
        extentMap.put("pageSourceId", "JKAPP_popUp");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("page_sourceid", "JKAPP_popUp");
        paramsMap.put("screenItemId", screenItemId);
        paramsMap.put("type", "hotTip");
        paramsMap.put("biz", "jdhAppSendContent");
        paramsMap.put("contentId", contentId);
        extentMap.put("jumpUrl", String.format(JumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        paramsMap.put("page_sourceid", "JKAPP");
        extentMap.put("bottomNavJumpUrl", String.format(BottomNavJumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        hotTip.put("extendsMap", extentMap);

        //记录今天已推送过热门贴士标识
        jimRedisService.setEx(jdhAppUserIsPopHotTipKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        UserTagNewsDTO hotTipDTO = new UserTagNewsDTO();
        hotTipDTO.setContentId(contentId);
        hotTipDTO.setContentType("hotTip");
        hotTipDTO.setNewsContent(contentDTO.getContentName());

        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, contentId);
        jimRedisService.setEx(popupKey, JSON.toJSONString(hotTipDTO), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        return hotTip;
    }

    private Map<String, Object> getHotQueryMsg(String userPin) {
        Map<String, Object> hotQuery = new HashMap<>();

        if (getUserTodayIsPopContent(userPin)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getHotQueryMsg | 今日已推送过一级内容，pin:{}", userPin);
            return null;
        }

        final String jdhAppUserIsPopHotQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsPopHotQueryKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(jdhAppUserIsPopHotQueryKey);
        //今日已推送过热门问答，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getHotQueryMsg | 今日已推送过热门问答，pin:{}", userPin);
            return null;
        }
        final List<AdvertGroupResult> advertGroupResults = materialConfigRpcService.queryMaterialAdverts(Collections.singletonList("07608791"));
        //若无今日热门内容，则不推送
        if (CollectionUtils.isEmpty(advertGroupResults)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getHotQueryMsg | 当前无有效热门内容，pin:{}", userPin);
            return null;
        }

        final AdvertGroupResult advertGroupResult = advertGroupResults.get(0);
        final List<AdvertResult> list = advertGroupResult.getList();
        if (CollectionUtils.isEmpty(list)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getHotQueryMsg | 当前无有效热门内容，pin:{}", userPin);
            return null;
        }
        final AdvertResult advertResult = list.get(0);
        final String desc = advertResult.getDesc();
        if (!Objects.equals(DateUtil.getDate(), desc)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getHotQueryMsg | 今日无有效热门内容，pin:{}", userPin);
            return null;
        }

        final List<String> comment = advertResult.getComment();
        logger.info("RobotHealthAssistantOpenScreenVega -> getHotQueryMsg | comment:{}", JSON.toJSONString(comment));
        if (CollectionUtils.isEmpty(comment)) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getHotQueryMsg | 当前无有效热门内容，pin:{}", userPin);
            return null;
        }

        int i = ThreadLocalRandom.current().nextInt(comment.size());
        String content = comment.get(i);
        logger.info("RobotHealthAssistantOpenScreenVega -> getHotQueryMsg | pin:{},index:{},content:{}", userPin, i, content);
        hotQuery.put("content", String.format(ContentStyleFormat, content));
        hotQuery.put("title", String.format(TitleStyleFormat, "<span style=\"color:#00B4C4\">大家都在问</span>"));
        hotQuery.put("showOpenScreen", true);
        Map<String, Object> extentMap = new HashMap<>(8);
        extentMap.put("image", "https://jkimg10.360buyimg.com/pop/jfs/t1/171894/11/48184/16580/66f8dc69F2da96004/38bbcf150f7c94e7.png");
        extentMap.put("bgImage", "https://jkimg10.360buyimg.com/pop/jfs/t1/237645/18/25247/2862/66dfaddcF0ba3f60f/a167f91bd6139780.png");
        extentMap.put("arrowIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/173383/1/45289/543/66d286beFf0facc8b/dfb3d06af528a34a.png");
        extentMap.put("closeIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/92471/31/47396/966/66d286aeF3c3dea8f/3f1c72169e24865a.png");
        extentMap.put("popType", "hotQuery");
        extentMap.put("scene", screenItemId);
        extentMap.put("pageSourceId", "JKAPP_popUp");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("page_sourceid", "JKAPP_popUp");
        paramsMap.put("screenItemId", screenItemId);
        paramsMap.put("type", "hotQuery");
        paramsMap.put("biz", ChatbotUrlBizEnum.JDH_APP_POPUP_NEWUSER.getCode());
        final String uuid = UuidUtils.getUUID();
        paramsMap.put("contentId", uuid);
        extentMap.put("jumpUrl", String.format(JumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        paramsMap.put("page_sourceid", "JKAPP");
        extentMap.put("bottomNavJumpUrl", String.format(BottomNavJumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        hotQuery.put("extendsMap", extentMap);

        //记录今天已推送过热门问答标识
        jimRedisService.setEx(jdhAppUserIsPopHotQueryKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        //设置id对应缓存
        UserTagNewsDTO hotTipDTO = new UserTagNewsDTO();
        hotTipDTO.setContentId(uuid);
        hotTipDTO.setContentType("hotQuery");
        hotTipDTO.setNewsContent(content);

        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, uuid);
        jimRedisService.setEx(popupKey, JSON.toJSONString(hotTipDTO), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);

        return hotQuery;
    }

    private boolean isNewUser(String pin) {
        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(pin);
        param.setScreenItemIds(Lists.newArrayList(screenItemId));
        param.setIndex(1);
        param.setPageSize(1);
        Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
        if (Objects.nonNull(pagination) && CollectionUtil.isNotEmpty(pagination.getData())) {
            ScreenRecordDTO recordDTO = pagination.getData().get(0);
            if (recordDTO.getScreenStatus() == 1) {
                return false;
            }
            String key = ScreenItemInfo.getScreenItemInfoCacheKey(pin, recordDTO.getScreenRecordId().toString());
            String itemInfoStr = jimRedisService.get(key);
            if (StringUtil.isNotEmpty(itemInfoStr)) {
                ScreenItemInfo itemInfo = JsonUtil.parseObject(itemInfoStr, ScreenItemInfo.class);
                Date sidCreateTime = recordDTO.getStartTime();
                String extInfo = recordDTO.getExtInfo();
                if (StringUtil.isNotBlank(extInfo)) {
                    JSONObject jsonObject = JsonUtil.parseObject(extInfo);
                    sidCreateTime = jsonObject.getDate("sidCreateTime");
                }
                if (itemInfo.getScreenDetailsExt().containsKey("getSid_strategy")) {
                    Map<String, Object> objectMap = itemInfo.getScreenDetailsExt().get("getSid_strategy");
                    Object duration = objectMap.get("duration");
                    if (Objects.nonNull(duration)) {
                        int sidDuration = (int) duration;
                        if (DateUtil.compareDate(DateUtil.addMinutes(sidCreateTime, sidDuration), new Date()) >= 0) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private Map<String, Object> getNewUserMsg(String pin) {
        //判断新用户弹窗缓存，过期时间根据规则中的T+2计算
        String dayKey = String.format(ChatbotCacheKeyConstants.CHATBOT_NEW_USER_SHOW_DAY_KEY, pin, screenItemId);
        if (jimRedisService.exsits(dayKey)) {
            logger.info("RobotHealthAssistantOpenScreenVega 新用户推送失败,原因：指定周期内已推送过,pin:{}", pin);
            return null;
        }
        logger.info("RobotHealthAssistantOpenScreenVega getNewUserMsg dayKey:{}", dayKey);
        //查询用户标签数据
        List<String> userTagCode = screenToolClientService.getUserTagCode(pin);
        if (CollectionUtil.isEmpty(userTagCode)) {
            logger.info("RobotHealthAssistantOpenScreenVega 新用户推送失败：无用户标签数据");
            return null;
        }
        logger.info("RobotHealthAssistantOpenScreenVega getNewUserMsg userTagCode:{},pin:{}", pin, JsonUtil.toJSONString(userTagCode));
        //弹出次数判断，如果超过2次则不再推送
        String operatePin = String.format("%s_%s", pin, screenItemId);
        Long operateType = 71L;
        UserOperateMarkDTO operateMarkDTO = new UserOperateMarkDTO();
        operateMarkDTO.setOperateType(operateType);
        operateMarkDTO.setPin(operatePin);
        operateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        operateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        UserOperateMarkDTO userOperateMarkDTO = userOperateMarkExportRpc.operateDetail(operateMarkDTO);
        if (Objects.isNull(userOperateMarkDTO)) {
            userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setOperateType(operateType);
            userOperateMarkDTO.setPin(operatePin);
            userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
            userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
            userOperateMarkDTO.setDiagId(0L);
        }
        //判断弹窗次数，如果未超过限制，则构造数据，并更新次数；如果达到次数限制，则直接返回；
        if (Objects.isNull(userOperateMarkDTO.getDiagId())) {
            userOperateMarkDTO.setDiagId(0L);
        }
        logger.info("RobotHealthAssistantOpenScreenVega 新用户推送(diagId是总推送次数)： userOperateMarkDTO:{}", JsonUtil.toJSONString(userOperateMarkDTO));
        Long count = userOperateMarkDTO.getDiagId();
        Long limitCount = 2L;
        if (count >= limitCount) {
            logger.info("RobotHealthAssistantOpenScreenVega 新用户推送失败：达到总推送次数上限,pin:{}", pin);
            return null;
        }
        //判断新用户条件，非新用户不推出，放在这里是减少数据库查询
        boolean isNew = isNewUser(pin);
        if (!isNew) {
            logger.info("RobotHealthAssistantOpenScreenVega 新用户推送失败：不是新用户,pin:{}", pin);
            return null;
        }
        String newUserNewsCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_NEW_USER_SHOW_CONTENT_KEY, pin, screenItemId);
        //根据标签，获取要推送的消息内容
        UserTagNewsDTO newUserNews = getUserTagNews(userTagCode, newUserNewsCacheKey);
        if (Objects.isNull(newUserNews)) {
            logger.info("RobotHealthAssistantOpenScreenVega 新用户推送失败：未构造出推送query,pin:{}", pin);
            return null;
        }
        logger.info("RobotHealthAssistantOpenScreenVega getNewUserMsg newUserNews:{}", JsonUtil.toJSONString(newUserNews));

        String contentId = UuidUtils.getUUID();
        //组装弹窗内容
        Map<String, Object> newUserNewsMap = buildNewUserNews(newUserNews, contentId);
        if (MapUtils.isEmpty(newUserNewsMap)) {
            return null;
        }
        //缓存过期时间为第N+1天的0点
        Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(2, 0);
        jimRedisService.setEx(dayKey, pin, secondsLeftToSometimeInADay, TimeUnit.SECONDS);
        //更新弹出次数
        count++;
        userOperateMarkDTO.setDiagId(count);
        userOperateMarkExportRpc.markRead(userOperateMarkDTO);
        //弹出内容计入缓存，进入im时获取使用
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, pin, screenItemId, contentId);
        jimRedisService.setEx(popupKey, JSON.toJSONString(newUserNews), 1L, TimeUnit.DAYS);
        logger.info("RobotHealthAssistantOpenScreenVega 新用户推送，消息内容：{}", JsonUtil.toJSONString(newUserNewsMap));
        return newUserNewsMap;
    }

    /**
     * @param userTagCode
     * @return
     */
    private UserTagNewsDTO getUserTagNews(List<String> userTagCode, String newUserNewsCacheKey) {
        List<UserTagNewsDTO> userTagNewsDTOList = new ArrayList<>();
        String json = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robot_user_tag_query_json", "");
        if (StringUtil.isNotEmpty(json)) {
            userTagNewsDTOList.addAll(JsonUtil.parseArray(json, UserTagNewsDTO.class));
            logger.info("RobotHealthAssistantOpenScreenVega userTagNewsDTOList size:{}", userTagNewsDTOList.size());
        }
        if (CollectionUtil.isEmpty(userTagNewsDTOList) || CollectionUtil.isEmpty(userTagCode)) {
            return null;
        }
        //查询弹窗过的用户标签query集合:["newsCode","newsCode","newsCode"]
        String newUserNewsCacheStr = jimRedisService.get(newUserNewsCacheKey);
        List<String> beShownNewsCodes = new ArrayList<>();
        if (StringUtil.isNotEmpty(newUserNewsCacheStr)) {
            beShownNewsCodes = JsonUtil.parseArray(newUserNewsCacheStr, String.class);
        }
        logger.info("RobotHealthAssistantOpenScreenVega 新用户推送：已推送过内容:{}", JsonUtil.toJSONString(beShownNewsCodes));
        List<UserTagNewsDTO> tagNewsDTOList = userTagNewsDTOList.stream().filter(t -> userTagCode.contains(t.getTagCode())).collect(Collectors.toList());
        logger.info("RobotHealthAssistantOpenScreenVega 新用户推送：用户标签数据:{}", JsonUtil.toJSONString(tagNewsDTOList));
        if (CollectionUtil.isNotEmpty(tagNewsDTOList)) {
            for (UserTagNewsDTO newsDTO : tagNewsDTOList) {
                for (String newsCode : newsDTO.getNewsMap().keySet()) {
                    if (CollectionUtil.isEmpty(beShownNewsCodes) || !beShownNewsCodes.contains(newsCode)) {
                        UserTagNewsDTO result = new UserTagNewsDTO();
                        result.setContentType("userTagNews");
                        result.setTitle(newsDTO.getTitle());
                        result.setTagCode(newsDTO.getTagCode());
                        result.setTagName(newsDTO.getTagName());
                        result.setEndText(newsDTO.getEndText());
                        result.setNewsCode(newsCode);
                        result.setNewsContent(newsDTO.getNewsMap().get(newsCode));
                        //将取到的内容补充到缓存中
                        beShownNewsCodes.add(newsCode);
                        Long shownContentCacheExpireM = 43200L;
                        jimRedisService.setEx(newUserNewsCacheKey, JSONObject.toJSONString(beShownNewsCodes), shownContentCacheExpireM, TimeUnit.MINUTES);
                        return result;
                    }
                }
            }
        }
        logger.info("RobotHealthAssistantOpenScreenVega 新用户推送失败：用户标签问题全部推送完");
        return null;
    }

    private Map<String, Object> buildNewUserNews(UserTagNewsDTO userTagNewsDTO, String contentId) {
        Map<String, Object> newUserNews = new HashMap(16);
        String content = userTagNewsDTO.getTitle() + "：" + userTagNewsDTO.getNewsContent();
        if (StringUtil.isNotEmpty(userTagNewsDTO.getEndText())) {
            content += userTagNewsDTO.getEndText();
        }
        newUserNews.put("content", String.format(ContentStyleFormat, content));
        newUserNews.put("title", String.format(TitleStyleFormat, "嗨！我是您的<span style=\"color: #00B4C4;\">专属健康助手</span>"));
        newUserNews.put("showOpenScreen", true);
        Map<String, Object> extentMap = new HashMap<>(8);
        extentMap.put("image", "https://jkimg10.360buyimg.com/pop/jfs/t1/171894/11/48184/16580/66f8dc69F2da96004/38bbcf150f7c94e7.png");
        extentMap.put("bgImage", "https://jkimg10.360buyimg.com/pop/jfs/t1/237645/18/25247/2862/66dfaddcF0ba3f60f/a167f91bd6139780.png");
        extentMap.put("arrowIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/173383/1/45289/543/66d286beFf0facc8b/dfb3d06af528a34a.png");
        extentMap.put("closeIcon", "https://jkimg10.360buyimg.com/pop/jfs/t1/92471/31/47396/966/66d286aeF3c3dea8f/3f1c72169e24865a.png");
        extentMap.put("popType", "new");
        extentMap.put("scene", screenItemId);
        extentMap.put("pageSourceId", "JKAPP_popUp");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("page_sourceid", "JKAPP_popUp");
        paramsMap.put("screenItemId", screenItemId);
        paramsMap.put("type", "new");
        paramsMap.put("biz", ChatbotUrlBizEnum.JDH_APP_POPUP_NEWUSER.getCode());
        paramsMap.put("contentId", contentId);
        extentMap.put("jumpUrl", String.format(JumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        paramsMap.put("page_sourceid", "JKAPP");
        extentMap.put("bottomNavJumpUrl", String.format(BottomNavJumpUrlFormat, JsonUtil.toJSONString(paramsMap)));
        newUserNews.put("extendsMap", extentMap);
        return newUserNews;
    }


    private boolean getUserTodayIsPopContent(String userPin) {
        final String jdhAppUserIsPopHotQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsPopHotQueryKey(screenItemId, userPin);
        final boolean exists = jimRedisService.exsits(jdhAppUserIsPopHotQueryKey);
        //今日已推送过热门问答，则不再推送
        if (exists) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getUserTodayIsPopContent | 今日已推送过热门问答，pin:{}", userPin);
            return true;
        }

        final String jdhAppUserIsPopHotTipKey = RobotRedisKeyUtil.getJDHAPPUserIsPopHotTipKey(screenItemId, userPin);
        final boolean exists1 = jimRedisService.exsits(jdhAppUserIsPopHotTipKey);
        //今日已推送过热门贴士，则不再推送
        if (exists1) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getUserTodayIsPopContent | 今日已推送过热门贴士，pin:{}", userPin);
            return true;
        }

        final String jdhAppUserIsPopPersonalQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsPopPersonalQueryKey(screenItemId, userPin);
        final boolean exists2 = jimRedisService.exsits(jdhAppUserIsPopPersonalQueryKey);
        //今日已推送过个性化问答，则不再推送
        if (exists2) {
            logger.info("RobotHealthAssistantOpenScreenVega -> getUserTodayIsPopContent | 今日已推送过个性化问答，pin:{}", userPin);
            return true;
        }
        return false;
    }
}