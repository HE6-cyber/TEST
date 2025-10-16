package com.jd.newnethp.diag.front.center.script.screen;

import cn.hutool.core.net.URLDecoder;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.coupon.client.domain.BatchFindRuleResult;
import com.jd.coupon.client.domain.CouponRule;
import com.jd.coupon.client.domain.FindCouponRuleResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmBaseReqDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmMessageDto;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.in.diag.export.im.dto.SessionMidParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author zhoudalin
 * @description: 对话机器人会话进入脚本
 * @date 2024/7/24
 */
public class RobotSessionEnterVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private ImQueryExportRpc imQueryExportRpc;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Resource
    private ScreenToolService screenToolService;
    @Autowired
    private JdhChatLlmService jdhChatLlmService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();
    private static final List<String> guessWantQuestionsMap = new ArrayList<>();

    static {
        guessWantQuestionsMap.add("运动后如何快速补充电解质？");
        guessWantQuestionsMap.add("提升免疫力的保健品有哪些？");
        guessWantQuestionsMap.add("哪些保健品利于心血管健康？");
        guessWantQuestionsMap.add("如何补充蛋白质？");
        guessWantQuestionsMap.add("不同类型维生素的作用是？");
    }

    @Override
    public Object run(Binding binding) {
        //通过url，判断主搜渠道
        //获取query词
        //查询最后一条消息，判断query词是否相同
        //如果query词相同，更新卡片内容
        //如果query词不同，推送新卡片和欢迎语
        logger.info("RobotSessionEnterVega -> run，binding:{}",JsonUtil.toJSONString(binding));
        Object param = binding.getVariable("param");
        if (Objects.isNull(param)) {
            logger.error("RobotSessionEnterVega paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String url = binding.getVariable("url").toString();
        if (StringUtil.isEmpty(url)) {
            logger.info("RobotSessionEnterVega bizCode is null");
            return null;
        }
        Long mid;
        Object midParam = binding.getVariable("mid");
        if (Objects.nonNull(midParam)) {
            mid = (Long) midParam;
        } else {
            mid = null;
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
        String bizCode = HttpUtil.getParamFromUrl(url, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
        if (Objects.isNull(chatbotUrlBizEnum)) {
            return null;
        }
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        switch (bizCode) {
            case "jdsearch":
                jdsearchBiz(screenItemInfo, url, mid);
                break;
            case "drugdetail":
            case "orderdetail":
            case "skuDetail":
            case "qxSkuDetail":
            case "tcmSkuDetail":
                streamChatThreadPoolTaskExecutor.submit(() -> {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                    Map<String, Object> checkParam = Maps.newHashMap();
                    checkParam.put("param", screenItemInfo);
                    checkParam.put("mid", mid);
                    checkParam.put(ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY, bizCode);
                    fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("Robot4SkuDetailEnterVega"));
                    this.sendBlindBox(screenItemInfo);
                });
                break;

            case "jdhAppSendContent":
                Long finalMid = mid;
                streamChatThreadPoolTaskExecutor.submit(() -> {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                    Map<String, Object> checkParam = Maps.newHashMap();
                    screenItemInfo.setUrl(url);
                    checkParam.put("screenItemInfo", screenItemInfo);
                    checkParam.put("bizCode", bizCode);
                    checkParam.put("mid", finalMid);
                    fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotSendMessageToIMVega"));
                });
                break;
            case "kbmySendContent":
                Long copyMid = mid;
                streamChatThreadPoolTaskExecutor.submit(() -> {
                    Map<String, Object> checkParam = Maps.newHashMap();
                    screenItemInfo.setUrl(url);
                    checkParam.put("screenItemInfo", screenItemInfo);
                    checkParam.put("bizCode", bizCode);
                    checkParam.put("mid", copyMid);
                    fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotSendKBMYMessageToIMVega"));
                });

                break;
            //互医新的biz,商详写入skuName到上下文中
            case "HYJump":
                streamChatThreadPoolTaskExecutor.submit(() -> {
                    Map<String, Object> checkParam = Maps.newHashMap();
                    screenItemInfo.setUrl(url);
                    checkParam.put("screenItemInfo", screenItemInfo);
                    checkParam.put("bizCode", bizCode);
                    fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("Robot4SkuDetailEnter_174Vega"));
                });
                break;
            case "enterquery":
                streamChatThreadPoolTaskExecutor.submit(() -> {
                    Map<String, Object> checkParam = Maps.newHashMap();
                    screenItemInfo.setUrl(url);
                    checkParam.put("screenItemInfo", screenItemInfo);
                    checkParam.put("bizCode", bizCode);
                    fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotPharmacistWithQueryOpenScreenCard_170Vega"));
                });
                break;
            default:
                break;
        }
        return null;
    }

    /**
     * 判断是否发送拆盲盒卡片并发送相应卡片
     *
     * @param screenItemInfo
     */
    private void sendBlindBox(ScreenItemInfo screenItemInfo) {
        logger.info("RobotSessionEnterVega->sendBlindBox,screenItemInfo={}", JsonUtil.toJSONString(screenItemInfo));
        if (!Objects.equals(screenItemInfo.getScreenItemId(), 148L) && !Objects.equals(screenItemInfo.getScreenItemId(), 172L)) {
            logger.info("RobotSessionEnterVega->sendBlindBox,非营养师");
            return;
        }
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(screenItemInfo.getPin(), "robotSessionCoupon", null, true);
        Boolean grayscaleResultBool = pageTouchstoneResult.getGrayscaleResultBool();
        if (!grayscaleResultBool) {
            logger.info("RobotSessionEnterVega->sendBlindBox,该用户不在灰度中，不发送拆盲盒卡片");
            return;
        }
        String jimdbKey = "robot_session_send_blind_box_key_" + screenItemInfo.getPin();
        JSONObject testCouponIdJson = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "test_coupon_id", JSONObject.class, new JSONObject());
        String testCouponId = testCouponIdJson.getString(screenItemInfo.getPin());
        boolean exsits = jimRedisService.exsits(jimdbKey);
        if (exsits && StringUtil.isBlank(testCouponId)) {
            logger.info("RobotSessionEnterVega->sendBlindBox,该用户24小时内已发送过拆盲盒卡片，不再发送");
            return;
        }

        JSONObject couponPutKeyConfig = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "coupon_put_key_config", JSONObject.class, new JSONObject());
        //营养师优惠卷相关配置
        String putKeyType = "1";
        JSONObject config = couponPutKeyConfig.getJSONObject(putKeyType);
        if (config == null) {
            logger.info("RobotSessionEnterVega->sendBlindBox,未获取到配置");
            return;
        }
        String putKey = config.getString("putKey");
        if (StringUtil.isBlank(putKey)) {
            logger.info("RobotSessionEnterVega->sendBlindBox,未获取到配置");
            return;
        }

        BatchFindRuleResult couponRuleBatch = couponGeneralServiceRpc.findCouponRuleBatch(Arrays.asList(putKey));
        if (couponRuleBatch == null || couponRuleBatch.getFindResultMap() == null || couponRuleBatch.getFindResultMap().isEmpty()) {
            logger.info("RobotSessionEnterVega->sendBlindBox,未获取到优惠卷");
            return;
        }
        FindCouponRuleResult findCouponRuleResult = couponRuleBatch.getFindResultMap().get(putKey);
        if (findCouponRuleResult == null || findCouponRuleResult.getCouponRule() == null) {
            logger.info("RobotSessionEnterVega->sendBlindBox,未获取到优惠卷");
            return;
        }
        CouponRule couponRule = findCouponRuleResult.getCouponRule();
        if (CollectionUtil.isEmpty(couponRule.getRuleExts())) {
            logger.info("RobotSessionEnterVega->sendBlindBox,未获取到优惠卷");
            return;
        }
        String roleId = couponRule.getRuleExts().get(0).getRoleId();
        if (StringUtil.isBlank(testCouponId)) {
            //判断当前优惠价活动是否有效
            boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponRule.getBeginTime(), couponRule.getEndTime());
            if (!effectiveDate) {
                logger.info("RobotSessionEnterVega->sendBlindBox,优惠卷已过期");
                return;
            }
            //判断该用户是否可以领优惠卷
            Boolean validateGetCoupon = couponGeneralServiceRpc.validateGetCoupon(couponRule.getEncryptedKey(), Long.valueOf(roleId), couponRule.getActiveType(), screenItemInfo.getPin());
            if (!validateGetCoupon) {
                logger.info("RobotSessionEnterVega->sendBlindBox,已使用优惠卷");
                return;
            }
        }

        JSONObject templateDataJson = new JSONObject();
        templateDataJson.put("encryptedKey", couponRule.getEncryptedKey());
        templateDataJson.put("roleId", roleId);
        templateDataJson.put("putKeyType", putKeyType);
        //盲盒状态（0：未拆、1：已拆） 在脚本RobotOpenBlindBoxVega中会改这个状态
        templateDataJson.put("boxStatus", 0);
        templateDataJson.put("backGroundImage", "https://img13.360buyimg.com/imagetools/jfs/t1/308110/5/19396/47354/68824acdFecdc1746/539b15a223c716e6.png");
        templateDataJson.put("bizCode", "openBlindBox");
        templateDataJson.put("round", "1");
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "openBlindBox");
        bizData.put("round", "1");
        bizData.put("putKeyType", putKeyType);
        templateDataJson.put("customBiz", bizData);
        //发送欢迎语
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "template2");
        jsonObject.put("nativeId", "00010247");
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("templateData", templateDataJson);
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
        //增加判断，防止重复进入时重复推送
        exsits = jimRedisService.exsits(jimdbKey);
        if (exsits && StringUtil.isBlank(testCouponId)) {
            logger.info("RobotSessionEnterVega->sendBlindBox,该用户24小时内已发送过拆盲盒卡片，不再发送");
            return;
        }
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
        jimRedisService.setEx(jimdbKey, "1", 24, TimeUnit.HOURS);
    }

    private void jdsearchBiz(ScreenItemInfo screenItemInfo, String url, Long mid) {
        logger.info("RobotSessionEnterVega->jdsearchBiz，url:{}，mid:{}", url, mid);
        String keyword = HttpUtil.getParamFromUrl(url, "keyword");
        keyword = URLDecoder.decode(keyword, StandardCharsets.UTF_8);
        if (StringUtil.isEmpty(keyword)) {
            return;
        }
        boolean sameKeyword = true;
        String recordLastKeywordCacheKey = RobotRedisKeyUtil.getRecordLastKeywordCacheKey(screenItemInfo.getPin(), screenItemInfo.getScreenRecordId());
        String lastKeyWord = jimRedisService.get(recordLastKeywordCacheKey);
        if (!keyword.equals(lastKeyWord)) {
            sameKeyword = false;
            jimRedisService.setEx(recordLastKeywordCacheKey, keyword, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
        }
        //新检测id并且发送了消息
        String chatCode = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "chatCode");
        if (!sameKeyword) {
            chatCode = screenToolService.createJDHAiChatCodeAndUpdate(screenItemInfo);
            JdhChatLlmBaseReqDto chatLlmBaseReqDto = buildJdhChatLlmBaseReqDto(screenItemInfo, keyword, chatCode);
            jdhChatLlmService.addChatMessages(chatLlmBaseReqDto);
        }
        //新营养师，直接发送咚咚消息
        if (screenItemInfo.getScreenItemId().equals(172L)) {
            sendQueryAsUser(screenItemInfo, keyword);
            return;
        }
        ChatMessage userLastMsg = getUserLastMsg(screenItemInfo);
        boolean isHotCard = false;
        //新record没发消息或者旧record，避免刚发出协议立刻查询不到消息记录的情况
        if (Objects.isNull(mid)) {
            if (Objects.nonNull(userLastMsg)) {
                //change消息体
                String type = userLastMsg.getBody().getType();
                if (StringUtil.isNotEmpty(type) && Objects.equals(type, "template2")) {
                    if (Objects.nonNull(userLastMsg.getBody().getTemplate())) {
                        String nativeId = userLastMsg.getBody().getTemplate().getNativeId();
                        if (StringUtil.isNotEmpty(nativeId) && Objects.equals(nativeId, "00010216")) {
                            isHotCard = true;
                        }
                    }
                }
            }
        }
        JSONObject hotCardMsg = new JSONObject();
        hotCardMsg.put("msgType", "template2");
        hotCardMsg.put("nativeId", "00010216");
        Integer screenChatSort = ScreenItemInfoUtil.getScreenChatSort(screenItemInfo);
        hotCardMsg.put("screenChatSort", screenChatSort);
        if (!isHotCard) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("msgType", "text");
            jsonObject.put("text", "您好，我是AI营养师小晶，随时为您提供营养品咨询、营养方案定制~");
            jsonObject.put("isEvaluation", false);
            jsonObject.put("screenChatSort", screenChatSort);
            jsonObject.put("isfinish", true);
            jsonObject.put("isError", false);
            DongDongMsgChannelDTO greetingMsg = screenItemInfo.buildTextMessage(jsonObject);
            messageCenterService.sendDongDongMsg(greetingMsg);
            //发送新卡片
            hotCardMsg.put("templateData", hotQuestionCardContent(keyword, false));
            DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(hotCardMsg);
            messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
            logger.info("RobotSessionEnterVega jdsearchBiz sendNewCard,recordId:{},url:{}", screenItemInfo.getScreenRecordId(), url);
        } else {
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
            hotCardMsg.put("templateData", hotQuestionCardContent(keyword, true));
            jsonObject3.putAll(hotCardMsg);
            param.setChangeJson(JsonUtil.toJSONString(jsonObject3));
            if (StringUtil.isNotBlank(change)) {
                JSONObject jsonObject4 = JsonUtil.parseObject(change);
                if (jsonObject4.containsKey("timeStamp")) {
                    param.setTimeStamp(jsonObject4.getLong("timeStamp"));
                }
            }
            imQueryExportRpc.updateMsgByMid(param);
            logger.info("RobotSessionEnterVega jdsearchBiz update cardMsg,recordId:{},url:{}", screenItemInfo.getScreenRecordId(), url);
        }
        this.sendBlindBox(screenItemInfo);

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
            logger.info("RobotSessionEnterVega->getUserLastMsg queryMsgParam:{}", JsonUtil.toJSONString(queryMsgParam));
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
            logger.error("RobotSessionEnterVega#run getUserLastMsg error", e);
        }
        return null;
    }

    private Map hotQuestionCardContent(String keyword, boolean isChange) {
        List<String> queList = new ArrayList<>();
        if (StringUtil.isNotEmpty(keyword)) {
            String cacheKey = ChatbotCacheKeyConstants.CHATBOT_JDSEARCH_FOLLOWUP_QUESTION_PREFIX + keyword.toLowerCase();
            String queStr = jimRedisService.get(cacheKey);
            if (StringUtil.isNotEmpty(queStr)) {
                queList = JsonUtil.parseArray(queStr, String.class);
            }
        }
        if (CollectionUtil.isEmpty(queList)) {
            queList.addAll(guessWantQuestionsMap);
            Collections.shuffle(queList);
        } else {
            if (queList.size() < 5) {
                queList.addAll(guessWantQuestionsMap.subList(0, 5 - queList.size()));
                Collections.shuffle(queList);
            } else {
                Collections.shuffle(queList);
                queList = queList.subList(0, 5);
            }
        }
        logger.info("RobotSessionEnterVega --> hotQuestionCardContent, keyword:{},queList:{}", keyword, JsonUtil.toJSONString(queList));
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        for (String que : queList) {
            Map map = new HashMap();
            String clickType = "event";
            if (!isChange) {
                String rightIcon = "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png";
                map.put("rightIcon", rightIcon);
            }
            map.put("text", que);
            map.put("clickType", clickType);
            healthList.add(map);
        }
        Map content = new HashMap();
        content.put("healthList", healthList);
        content.put("jdSearchWord", keyword);
        if (!isChange) {
            Map header = new HashMap();
            header.put("title", "热门问题");
            header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
//            templateData.put("bgImg", "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
            templateData.put("header", header);
            templateData.put("theme", "green");
        }
        templateData.put("content", content);
        return templateData;
    }

    private JdhChatLlmBaseReqDto buildJdhChatLlmBaseReqDto(ScreenItemInfo screenItemInfo, String keyword, String chatCode) {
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
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.user, keyword));
        //默认回复：“您可以针对这个商品或其他营养问题自由提问”
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.assistant, "您有什么想要咨询的？"));
        return reqDto;
    }

    /**
     * 模拟用户发送query词消息，并前端触发SSE
     */
    private void sendQueryAsUser(ScreenItemInfo screenItemInfo, String keyword) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", keyword);
        jsonObject.put("isEvaluation", false);
        jsonObject.put("isfinish", true);
        jsonObject.put("streamChatId", UuidUtils.getUUID());
        jsonObject.put("isError", false);
        jsonObject.put("screenChatSort", 1);

        ChatbotStreamQueryParam queryParam = new ChatbotStreamQueryParam();
        queryParam.setContent(keyword);
        queryParam.setType("text");
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "giftSelect");
        bizData.put("node", "1");
        bizData.put("keyword", keyword);
        JSONObject customJson = new JSONObject();
        customJson.put("customBiz", bizData);
        queryParam.setCustomJsonData(JsonUtil.toJSONString(customJson));
        jsonObject.put("streamQuery", queryParam);
        DongDongMsgChannelDTO keywordMsg = screenItemInfo.buildTextMessage(jsonObject);
        keywordMsg.setFromPin(screenItemInfo.getPin());
        keywordMsg.setFromApp(DongDongAppEnum.fromTenant(screenItemInfo.getTenantType()).getPatientApp());
        keywordMsg.setToApp(DongDongAppEnum.fromTenant(screenItemInfo.getTenantType()).getDoctorApp());
        logger.info("RobotSessionEnterVega --> hotQuestionCardContent, keywordMsg:{}", JsonUtil.toJSONString(keywordMsg));
        messageCenterService.sendDongDongMsg(keywordMsg);
    }
}
