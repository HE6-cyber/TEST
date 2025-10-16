package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.coupon.client.domain.*;
import com.jd.coupon.soa.business.client.result.component.CanUseCoupon;
import com.jd.coupon.soa.business.client.result.component.ComponentCanUseCouponResult;
import com.jd.coupon.soa.business.client.result.component.SkuCanUseCoupon;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.mycoupon.client.result.DiscountInfo;
import com.jd.mycoupon.client.result.DiscountItem;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Classname ScreenGuessAskVega
 * @Description 检测工具-医药导购脚本
 * 1、猜你想问
 * 2.1、流式对话
 * 2.2、结果推荐
 * @Date 2023/10/20 9:15 下午
 * @Created by xuheng
 */
public class ScreenGuideShoppingVega extends SingletonScript {
    @Autowired
    private ChatStreamResponseTool chatStreamResponseTool;
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private CommentExportRpc commentExportRpc;

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;;

    //    private static Map<Long, String> sceneCodeMap = new HashMap();
//    static {
//        sceneCodeMap.put(125L, "050000");
//        sceneCodeMap.put(126L, "050000");
//        sceneCodeMap.put(127L, "050000");
//        sceneCodeMap.put(131L, "050000");
//        sceneCodeMap.put(129L, "050001");
//    }
    private static Map<Long, String> hotqQuestion_Card_bgImg = new HashMap();

    static {
        hotqQuestion_Card_bgImg.put(129L, "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
        hotqQuestion_Card_bgImg.put(135L, "https://img13.360buyimg.com/imagetools/jfs/t1/97904/23/43855/207331/65b36314F86d75ce8/919eb5a11d4ded09.png");
        hotqQuestion_Card_bgImg.put(141L, "https://img13.360buyimg.com/imagetools/jfs/t1/129771/11/43705/113338/661d3582F56f4687f/2f879a7be20ea742.png");
    }

    private static Map<Long, String> hotqQuestion_Card_leftIcon = new HashMap();

    static {
        hotqQuestion_Card_leftIcon.put(129L, "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        hotqQuestion_Card_leftIcon.put(135L, "https://img10.360buyimg.com/imagetools/jfs/t1/241616/14/3868/2520/65b361d7Fc4f8b081/6ddff793cdbafda3.png");
        hotqQuestion_Card_leftIcon.put(141L, "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
    }

    private static Map<Long, String> skuRecommend_Card_bgImg = new HashMap();

    static {
        skuRecommend_Card_bgImg.put(129L, "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
        skuRecommend_Card_bgImg.put(135L, "https://img13.360buyimg.com/imagetools/jfs/t1/97904/23/43855/207331/65b36314F86d75ce8/919eb5a11d4ded09.png");
        skuRecommend_Card_bgImg.put(141L, "https://img13.360buyimg.com/imagetools/jfs/t1/129771/11/43705/113338/661d3582F56f4687f/2f879a7be20ea742.png");
    }

    private static Map<Long, String> skuRecommend_Card_leftIcon = new HashMap();

    static {
        skuRecommend_Card_leftIcon.put(129L, "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        skuRecommend_Card_leftIcon.put(135L, "https://img10.360buyimg.com/imagetools/jfs/t1/241616/14/3868/2520/65b361d7Fc4f8b081/6ddff793cdbafda3.png");
    }

    private static Map<Long, String> skuRecommend_Card_text = new HashMap();

    static {
        skuRecommend_Card_text.put(129L, "[]");
        skuRecommend_Card_text.put(135L, "[]");
    }

    private static Map<Long, String> diagRecommend_Card_bgImg = new HashMap();

    static {
        diagRecommend_Card_bgImg.put(129L, "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png");
        diagRecommend_Card_bgImg.put(135L, "https://img13.360buyimg.com/imagetools/jfs/t1/97904/23/43855/207331/65b36314F86d75ce8/919eb5a11d4ded09.png");
        diagRecommend_Card_bgImg.put(141L, "https://img13.360buyimg.com/imagetools/jfs/t1/129771/11/43705/113338/661d3582F56f4687f/2f879a7be20ea742.png");
    }

    private static Map<Long, String> diagRecommend_Card_leftIcon = new HashMap();

    static {
        diagRecommend_Card_leftIcon.put(129L, "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        diagRecommend_Card_leftIcon.put(135L, "https://img10.360buyimg.com/imagetools/jfs/t1/241616/14/3868/2520/65b361d7Fc4f8b081/6ddff793cdbafda3.png");
    }

    private static Map<Long, String> screenItem_sku_coupon_map = new HashMap();

    static {
        screenItem_sku_coupon_map.put(129L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1007949154\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoenR9_MabTVfsYSpid723k8mku-P0\"}]");
        screenItem_sku_coupon_map.put(134L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1007949154\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoenR9_MabTVfsYSpid723k8mku-P0\"}]");
        screenItem_sku_coupon_map.put(141L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1014182378\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoeDF2EN55vMSbYSQIt7AqLWpOdnjo\"}]");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("ScreenGuideShoppingVega-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        ;
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("ScreenGuideShoppingVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String streamChatFinish = "";
            if (binding.hasVariable("streamChatFinish")) {
                streamChatFinish = binding.getVariable("streamChatFinish").toString();
            }
            String streamChatShowEnd = "";
            if (binding.hasVariable("streamChatShowEnd")) {
                streamChatShowEnd = binding.getVariable("streamChatShowEnd").toString();
            }
            logger.info("ScreenGuideShoppingVega.run,streamChatFinish={},streamChatShowEnd={}", streamChatFinish, streamChatShowEnd);
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
//            String sceneCode = sceneCodeMap.get(screenItemInfo.getScreenItemId());
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                sceneCode = (String) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            }
            if (StringUtil.isBlank(sceneCode)) {
                return map;
            }


            //消息体
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }

            if (chatMessage != null) {
                Map<String, Object> resultAddChat = businessStreamChat(screenItemInfo, chatMessage, sceneCode);
                map.put("resultAddChatList", Collections.singletonList(resultAddChat));
                //用户首次说话时发券
                sendCoupon(screenItemInfo, null);
            } else if (StringUtil.isNotBlank(streamChatFinish) || StringUtil.isNotBlank(streamChatShowEnd)) {
                businessRecommend(screenItemInfo, streamChatFinish, streamChatShowEnd);
            } else {
                //首次推送
                firstRecommend(screenItemInfo, map, sceneCode, binding);
            }


        } catch (Exception e) {
            logger.error("ScreenGuideShoppingVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENGUIDESHOPPINGVEGA_ERROR, String.format("ScreenGuideShoppingVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private void firstRecommend(ScreenItemInfo screenItemInfo, Map map, String sceneCode, Binding binding) {
        List<String> skuList = new ArrayList<>();
        if (binding.hasVariable("skuList")) {
            Object skuListObj = binding.getVariable("skuList");
            skuList = (List<String>) skuListObj;
        }
        if (CollectionUtil.isEmpty(skuList)) {
            skuList = getHistorySkuList(screenItemInfo.getPin(), screenItemInfo.getScreenItemId());
        }
        List list = new ArrayList();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene", "shoppingAssistant");
        jsonObject.put("chainName", "guessAsk");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("sceneCode", sceneCode);
        paramsMap.put("userPin", screenItemInfo.getPin());
        paramsMap.put("skuid", skuList);
        jsonObject.put("body", paramsMap);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        Object o = algorithmServiceRpc.inferByJsonString(jsonString);
        if (Objects.nonNull(o)) {
            Map map1 = JsonUtil.parseObject(JsonUtil.toJSONString(o), Map.class);
            if (MapUtils.isNotEmpty(map1) && map1.containsKey("questions")) {
                Object questions = map1.get("questions");
                List<String> queList = JsonUtil.parseArray(JsonUtil.toJSONString(questions), String.class);
                Map map2 = buildChat(queList, screenItemInfo);
                list.add(map2);
            }
        }
        map.put("resultAddChatList", list);
    }

    private void businessRecommend(ScreenItemInfo screenItemInfo, String streamChatFinish, String streamChatShowEnd) {
        //1-推送咚咚消息
        this.recommend(screenItemInfo, streamChatFinish, streamChatShowEnd);
        //afterA-FrontFassScreenGiftRecipienTabVega 送礼弹窗并发解锁
        this.unLockScreenGiftRecipienTab(screenItemInfo);
    }

    private void recommend(ScreenItemInfo screenItemInfo, String streamChatFinish, String streamChatShowEnd) {
        logger.info("ScreenGuideShoppingVega.recommend.start,pin={},streamChatFinish={},streamChatShowEnd={}", screenItemInfo.getPin(), streamChatFinish, streamChatShowEnd);
        jimRedisService.setEx("screenTool_guideShopp_" + streamChatShowEnd, "true", 30, TimeUnit.DAYS);
        List<JSONObject> recommend = null;
        if (StringUtil.isNotBlank(streamChatFinish)) {
            recommend = getAIRecommend(screenItemInfo,streamChatFinish);
            boolean exsits = jimRedisService.exsits("screenTool_guideShopp_" + streamChatFinish);
            if (exsits && CollectionUtil.isNotEmpty(recommend)) {
                //发送
                for (JSONObject jsonObject : recommend) {
                    DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
                    Boolean res = messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
                }
            } else {
                //暂存
                ScreenRecordParam screenRecordParam = new ScreenRecordParam();
                screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
                screenRecordParam.setUserPin(screenItemInfo.getPin());
                screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
                screenRecordParam.setTempContent(JsonUtil.toJSONString(recommend));
                screenToolExportRpc.saveScreenRecord(screenRecordParam);
            }
        } else if (StringUtil.isNotBlank(streamChatShowEnd)) {
            recommend = getTempRecommend(screenItemInfo);
            if (CollectionUtil.isEmpty(recommend)) {
                return;
            }
            //发送
            for (JSONObject jsonObject : recommend) {
                DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
                Boolean res = messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
            }
            ScreenRecordParam screenRecordParam = new ScreenRecordParam();
            screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
            screenRecordParam.setUserPin(screenItemInfo.getPin());
            screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
            screenRecordParam.setTempContent(JsonUtil.toJSONString(new ArrayList<>()));
            screenToolExportRpc.saveScreenRecord(screenRecordParam);
        }

    }

    private List<JSONObject> getTempRecommend(ScreenItemInfo screenItemInfo) {
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
        screenRecordParam.setUserPin(screenItemInfo.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
        if (screenRecord == null) {
            return null;
        }
        String tempContent = screenRecord.getTempContent();
        if (StringUtil.isNotBlank(tempContent)) {
            List<JSONObject> dongDongMsgChannelDTOS = JsonUtil.parseArray(tempContent, JSONObject.class);
            return dongDongMsgChannelDTOS;
        }
        return null;
    }

    private List<JSONObject> getAIRecommend(ScreenItemInfo screenItemInfo, String streamChatFinish) {
        List<JSONObject> result = new ArrayList<>();
        //处理推荐
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene", "shoppingAssistant");
        jsonObject.put("chainName", "getAssistantRecommendResults");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("userPin", screenItemInfo.getPin());
        String sceneCode = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            sceneCode = (String) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
        }
        Map realTimeMsgContent = screenToolService.getRealTimeMsgContent(streamChatFinish, screenItemInfo.getPin(), screenItemInfo.getScreenRecordId());
        paramsMap.put("sceneCode", sceneCode);
        paramsMap.put("sessionId", screenItemInfo.getSid());
        paramsMap.putAll(realTimeMsgContent);
        jsonObject.put("body", paramsMap);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        Object o = algorithmServiceRpc.inferByJsonString(jsonString);
        if (Objects.nonNull(o)) {
            Map map1 = JsonUtil.parseObject(JsonUtil.toJSONString(o), Map.class);
            if (MapUtils.isNotEmpty(map1)) {
                JSONObject mapChat = buildRecommendReusltChat(map1, screenItemInfo);
                result.add(mapChat);
            }
        }
        return result;
    }

    /**
     * 医药说明书-参考来源
     * [{"title":"***说明书", "url":"":}]
     */
    private JSONArray getAssistantRecommend(ChatStreamParam streamParam) {
        //处理推荐
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene", "shoppingAssistant");
        jsonObject.put("chainName", "getAssistantRecommendResults");
        jsonObject.put("body", streamParam);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        Object o = algorithmServiceRpc.inferByJsonString(jsonString);
        if (Objects.nonNull(o)) {
            JSONObject resultJson = JSON.parseObject(JSON.toJSONString(o));
            if (resultJson != null && resultJson.containsKey("actionCode")) {
                String actionCode = resultJson.getString("actionCode");
                //7001:推药；7002:推医生;7003:引用内容;7004:推医生（定向）；7005:推内容卡片；7006:推健康管家回答卡片，7007:优惠券批次id集合
                if ("7003".equals(actionCode)) {
                    return resultJson.getJSONArray("quote");//引用 [{"title":"***说明书", "url":"":}]
                }
            }
        }
        return null;
    }

    /**
     * 流式消息发送
     */
    private Map<String, Object> streamChat(ScreenItemInfo screenItemInfo, ChatStreamParam streamParam) {
        logger.info("ScreenGuideShoppingVega.streamChat={}", JsonUtil.toJSONString(streamParam));
        streamParam.checkMustParam();
        chatStreamResponseTool.sendChatStreamContentMessage(streamParam);
        return this.buildStreamChat(streamParam.getChatId(), screenItemInfo);
    }

    /**
     * 流式调用算法接口，判断是否卡片选择文本类型
     * FrontFassScreenGiftRecipienTabVega
     */
    private boolean chatStreamParamCardInput(CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody() == null ? null : chatMessage.getBody().getChatinfo() == null ? null : chatMessage.getBody().getChatinfo().getCustomJsonData();
        if (StringUtil.isEmpty(customJsonData)) {
            return Boolean.FALSE;
        }
        JSONObject customJsonOBJ = JSON.parseObject(customJsonData);
        String customScreenBiz = customJsonOBJ.getString("customScreenBiz");
        if (StringUtil.isEmpty(customScreenBiz)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 健康送礼中心-选择送礼对象弹窗并发锁
     * FrontFassScreenGiftRecipienTabVega
     */
    private void lockScreenGiftRecipienTab(ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody() == null ? null : chatMessage.getBody().getChatinfo() == null ? null : chatMessage.getBody().getChatinfo().getCustomJsonData();
        if (StringUtil.isEmpty(customJsonData)) {
            return;
        }
        JSONObject customJsonOBJ = JSON.parseObject(customJsonData);
        String customScreenBiz = customJsonOBJ.getString("customScreenBiz");
        if (StringUtil.isEmpty(customScreenBiz)) {
            return;
        }
        //并发锁定控制
        String giftRecipienLockKey = "CUSTOMSCREENBIZ_LOCK_" + customScreenBiz + "_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        jimRedisService.setEx(giftRecipienLockKey, chatMessage.getBody().getChatinfo().getCustomJsonData(), 30, TimeUnit.MINUTES);
    }

    /**
     * 健康送礼中心-选择送礼对象弹窗并发锁-解锁
     * FrontFassScreenGiftRecipienTabVega
     */
    private void unLockScreenGiftRecipienTab(ScreenItemInfo screenItemInfo) {
        String customScreenBizValue = "giftRecipienTab";//送礼弹窗业务标识
        String giftRecipienLockKey = "CUSTOMSCREENBIZ_LOCK_" + customScreenBizValue + "_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        jimRedisService.del(giftRecipienLockKey);
        //下面代码供后续多个弹窗不互斥使用，从消息中动态取业务标识来控制并发
        /*Long mid = getMidByStreamChatId(screenItemInfo.getScreenRecordId(),screenItemInfo.getSid());
        if (mid == null){
            return true;
        }
        CommonChatMessage commonChatMessage = getDDMsgForRecordIdAndMid(userPin,screenRecordId,mid);
        if (commonChatMessage == null){
            return true;
        }*/
    }

    private Map getGiftRecipienTabBtn(ScreenItemInfo screenItemInfo) {
        Map btn = new HashMap();
        //1-判断送礼对象弹窗选中标题
        String customScreenBizValue = "giftRecipienTab";//送礼弹窗业务标识
        String giftRecipienLockKey = "CUSTOMSCREENBIZ_LOCK_" + customScreenBizValue + "_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        String value = jimRedisService.get(giftRecipienLockKey);
        if (StringUtil.isEmpty(value)) {
            return null;
        }
        btn.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/170002/36/43047/924/65e6c920F5a37929e/6aee4b9ff315c40f.png");
        btn.put("type", "action");
        btn.put("target", "openGiftRecipients");
        btn.put("text", "重新选择送礼礼物");
        return btn;
    }

    /**
     * 商品推荐列表标题
     * 1-配合FrontFassScreenGiftRecipienTabVega获取推荐对象的标题
     */
    private String getDrugListHeaderTitle(ScreenItemInfo screenItemInfo) {
        String defTitle = "可能适合您的商品";
        //1-判断送礼对象弹窗选中标题
        String customScreenBizValue = "giftRecipienTab";//送礼弹窗业务标识
        String giftRecipienLockKey = "CUSTOMSCREENBIZ_LOCK_" + customScreenBizValue + "_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        String value = jimRedisService.get(giftRecipienLockKey);
        if (StringUtil.isNotEmpty(value)) {
              JSONObject customJsonOBJ = JSON.parseObject(value);
            String customScreenBiz = customJsonOBJ.getString("customScreenBiz");
            if (!StringUtil.equals(customScreenBiz, customScreenBizValue)) {
                return defTitle;
            }
            //提取选中送礼对象
            String labelNameStr = "";
            JSONArray items = customJsonOBJ.getJSONArray("list");
            if (CollectionUtil.isNotEmpty(items)) {
                for (int i = 0; i < items.size(); i++) {
                    JSONObject item = items.getJSONObject(i);
                    Boolean selected = item.getBoolean("selected");
                    if (selected != null && selected) {
                        labelNameStr = item.getString("labelNameStr");
                        break;
                    }
                }
            }
            if (StringUtil.isNotEmpty(labelNameStr)) {
                defTitle = "推荐送给" + labelNameStr + "的商品";
            }
        }
        return defTitle;
    }

    /**
     * 业务逻辑封装流式消息发送
     */
    private Map<String, Object> businessStreamChat(ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, String sceneCode) {
        //preA-FrontFassScreenGiftRecipienTabVega 送礼弹窗并发锁
        this.lockScreenGiftRecipienTab(screenItemInfo, chatMessage);

        String streamChatId = UuidUtils.getUUID();
        ChatStreamParam streamParam = buildStreamParam(streamChatId, screenItemInfo, chatMessage, sceneCode);
        //1-医药说明书引用接口-流式消息前调用
//        JSONArray recommnedResult = getAssistantRecommend(streamParam);
        CompletableFuture<JSONArray> assistantRecommendFuture = CompletableFuture.supplyAsync(() -> getAssistantRecommend(streamParam), threadPoolTaskExecutor);
        //2-处理流式消息
        Map<String, Object> steeamChatMessage = this.streamChat(screenItemInfo, streamParam);
        //3-拼装返回消息
        //3.1-医药说明书引用结果封装
        try {
            JSONArray recommnedResult = assistantRecommendFuture.get(1500, TimeUnit.MILLISECONDS);
            if (recommnedResult != null && recommnedResult.size() > 0) {
                steeamChatMessage.put("quote", recommnedResult);
            }
        } catch (Throwable e) {
            logger.error("screenGuideShoppingVega.getAssistantRecommend is error", e);
        }
        return steeamChatMessage;
    }

    private List<String> getHistorySkuList(String userPin, Long screenItemId) {
        List<String> skuList = new ArrayList<>();
        try {
            Map browseHistoryByPin = screenToolService.getBrowseHistory(userPin, screenItemId);
            if (MapUtils.isNotEmpty(browseHistoryByPin)) {
                Set set = browseHistoryByPin.keySet();
                skuList.addAll(set);
            }
        } catch (Exception e) {
            logger.error("ScreenGuideShoppingVega#getHistorySkuList error", e);
        }
        return skuList;
    }

    private Map buildChat(List<String> queList, ScreenItemInfo screenItemInfo) {
        if (CollectionUtil.isEmpty(queList)) {
            return MapUtils.EMPTY_MAP;
        }
        Map resultAddChat = new HashMap();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010161");
        resultAddChat.put("templateData", buildTemplateData10161(queList, screenItemInfo));

        return resultAddChat;
    }

    /**
     * {
     * bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     * theme: 'green', // green,red，后续可参考走天空之城配置
     * header: {
     * title: '猜你想问以下问题',
     * },
     * content: {
     * healthList: [
     * {
     * text: '什么是健康值',
     * rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     * clickType: 'link',
     * linkUrl: '跳转地址',
     * },
     * {
     * text: '什么是健康值',
     * rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     * clickType: 'link',
     * linkUrl: '跳转地址',
     * },
     * ],
     * }
     * }
     *
     * @param queList
     * @param screenItemInfo
     * @return
     */
    private static Object buildTemplateData10161(List<String> queList, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        for (String que : queList) {
            Map map = new HashMap();
            String clickType = "event";

            String rightIcon = "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png";
            map.put("text", que);
            map.put("rightIcon", rightIcon);
            map.put("clickType", clickType);
            healthList.add(map);
        }
        Map content = new HashMap();
        content.put("healthList", healthList);
        Map header = new HashMap();
        header.put("title", "热门问题");
        String leftIcon = hotqQuestion_Card_leftIcon.get(screenItemInfo.getScreenItemId());
        if (StringUtil.isBlank(leftIcon)) {
            leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        }
        header.put("leftIcon", leftIcon);
        String bgImg = hotqQuestion_Card_bgImg.get(screenItemInfo.getScreenItemId());
        if (StringUtil.isBlank(bgImg)) {
            bgImg = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
        }
        templateData.put("bgImg", bgImg);
        templateData.put("header", header);
        templateData.put("theme", "green");
        templateData.put("content", content);
        return templateData;
    }


    private ChatStreamParam buildStreamParam(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, String sceneCode) {
        ChatStreamParam streamParam = new ChatStreamParam();
        streamParam.setSceneCode(sceneCode);
        streamParam.setUserPin(screenItemInfo.getPin());
        streamParam.setSessionId(screenItemInfo.getSid());
        //图片ocr类型
        String classId = null;
        if (chatMessage != null) {
            String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
            JSONObject jsonObject = new JSONObject();
            streamParam.setPreMessageId(chatMessage.getMid().toString());
            if (StringUtil.isNotBlank(customJsonData1)) {
                jsonObject = JsonUtil.parseObject(customJsonData1);
            }
            String inputContent = jsonObject.getString("inputValue");
            classId = jsonObject.getString("classId");
            String content = chatMessage.getBody().getContent();
            String url = chatMessage.getBody().getUrl();
            Object o = getOCRAllAnalyseUrl(url, classId);
            streamParam.setInput(StringUtil.isNotBlank(inputContent) ? inputContent : StringUtil.isNotBlank(content) ? content : Objects.nonNull(o) ? JsonUtil.toJSONString(o) : "{}");
            CommonChatMessage chatMsgByMid = getChatMsgByMid(chatMessage);
            if (chatMsgByMid != null) {
                JSONObject jsonObject1 = JsonUtil.parseObject(chatMsgByMid.getBody().getChatinfo().getCustomJsonData());
                if (jsonObject1.containsKey("skuIdList")) {
                    Object skuIdList = jsonObject1.get("skuIdList");
                    List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(skuIdList), String.class);
                    streamParam.setSkuIdList(stringList);
                }
            }
        }
        streamParam.setInfo(Maps.newHashMap());
        streamParam.setBusinessTime(System.currentTimeMillis());
        streamParam.setBusinessId(screenItemInfo.getScreenRecordId().toString());
        streamParam.setChatId(streamChatId);
        streamParam.setBusinessScene("screen");
        Map infoMap = new HashMap();
        infoMap.put("screenRecordId", screenItemInfo.getScreenRecordId());
        infoMap.put("streamChatId", streamChatId);
        infoMap.put("ocr", "0");
        if (StringUtil.isNotBlank(classId)) {
            infoMap.put("ocr", "1");
        }
        //是否卡片选择文本-送礼弹窗选择的消息
        if (this.chatStreamParamCardInput(chatMessage)) {
            infoMap.put("card_input", "1");
        }
        streamParam.setInfo(infoMap);
        return streamParam;
    }

    private Object getOCRAllAnalyseUrl(String url, String class_id) {
        if (StringUtil.isAnyBlank(url, class_id)) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene","info-extract");
        jsonObject.put("chainName","extract.pillbox.v1");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("imgurl", url);
        paramsMap.put("class_id", class_id);
        jsonObject.put("body", paramsMap);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        return algorithmServiceRpc.inferByJsonString(jsonString);
    }


    private Map<String, Object> buildStreamChat(String streamChatId, ScreenItemInfo screenItemInfo) {
        Map<String, Object> resultAddChat = new HashMap();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", "请稍后...");
        resultAddChat.put("streamChatId", streamChatId);
        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
        resultAddChat.put("isEvaluation", true);
        return resultAddChat;
    }


    private JSONObject buildRecommendReusltChat(Map map, ScreenItemInfo screenItemInfo) {
        JSONObject resultAddChat = new JSONObject();
        if (MapUtils.isNotEmpty(map) && map.containsKey("actionCode")) {
            String actionCode = (String) map.get("actionCode");
            switch (actionCode) {
                //7001:推药；7002:推医生;7004:推医生（定向）；7005:推内容卡片；7006:推健康管家回答卡片，7007:彩蛋优惠券批次id集合
                case "7001":
                    Object drugList = map.get("drugList");
                    Object search_iput = map.get("search_iput");
                    List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(drugList), String.class);
                    List<String> searchIput = JsonUtil.parseArray(JsonUtil.toJSONString(search_iput), String.class);
                    resultAddChat.put("msgType", "template2");
                    resultAddChat.put("nativeId", "00010167");
                    resultAddChat.put("templateData", buildDrugListData(stringList, searchIput, screenItemInfo));
                    resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenGuideShoppingVega"));
                    break;
                case "7002":
                    Object doctorPicture = map.get("doctor_picture");
                    List<Map> doctorPictureMap = JsonUtil.parseArray(JsonUtil.toJSONString(doctorPicture), Map.class);
                    resultAddChat.put("msgType", "template2");
                    resultAddChat.put("nativeId", "00010169");
                    resultAddChat.put("templateData", buildDoctorPictureData(doctorPictureMap, screenItemInfo));
                    resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenGuideShoppingVega"));
                    break;
                case "7007":
                    Object coupon = map.get("coupon");
                    List<JSONObject> couponList = JsonUtil.parseArray(JsonUtil.toJSONString(coupon), JSONObject.class);
                    Object o = buildCoponCardData(couponList, screenItemInfo);
                    if (Objects.nonNull(o)) {
                        resultAddChat.put("msgType", "template2");
                        resultAddChat.put("nativeId", "00010183");
                        resultAddChat.put("templateData", o);
                        resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("ScreenGuideShoppingVega"));
                    }
                    break;
            }
        }
        return resultAddChat;
    }

    private Object buildCoponCardData(List<JSONObject> couponList, ScreenItemInfo screenItemInfo) {
        JSONObject jsonObject = couponList.stream().findFirst().orElse(null);
        String batchId = null;
        String putKey = null;
        String couponTitle = null;
        if (Objects.nonNull(jsonObject)) {
            batchId = jsonObject.getString("batch_id");
            putKey = jsonObject.getString("putKey");
            couponTitle = jsonObject.getString("title");
        }

        //发券
        BatchGetCouponResult batchGetCouponResult = null;
        if (StringUtil.isNotBlank(putKey)) {
            batchGetCouponResult = sendCoupon(screenItemInfo, Arrays.asList(putKey));
        }
        //发失败，快速结束，不推消息。发成功，推红包卡片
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
        String couponId = couponInfo.getCouponId();
        List<CouponGeneral> couponGenerals = null;
        if (StringUtil.isNotBlank(couponId)) {
            // 查询主站券信息里的状态
            CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
            couponGeneralParam.setCouponIdList(Arrays.asList(couponId));
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(screenItemInfo.getPin());
            couponGeneralParam.setUserInfo(userInfo);
            couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        }
        CouponGeneral couponGeneral = null;
        if (CollectionUtil.isNotEmpty(couponGenerals)) {
            couponGeneral = couponGenerals.stream().findFirst().orElse(null);
        }
        if (couponGeneral == null) {
            return null;
        }

        Map templateData = new HashMap();
        templateData.put("batchId", batchId);
        templateData.put("limitStr", couponGeneral.getLimitStr());
        int couponStyle = couponGeneral.getCouponStyle();
        //1、满减couponStyle=0，取quota(门槛)和discount(优惠金额)——例，满100元减30元
        //2、折扣couponStyle=3，取批次扩展字段，ext_type=19，discountInfo——例，满100享7折，最高减50元
        //3、每满减couponStyle=28，取批次扩展字段，ext_type=54，everyMoneyOff——例，每满100元减20元，最高减60元
        //https://joyspace.jd.com/sheets/3MVWtL8b1MvmnDj5JR4W
        String discountDesc = null;
        if (0 == couponStyle) {
            discountDesc = "满" + couponGeneral.getQuota().stripTrailingZeros().toPlainString() + "元可用";
            if (couponGeneral.getDiscount() != null) {
                templateData.put("discount", couponGeneral.getDiscount().stripTrailingZeros().toPlainString());
            }
        } else {
            Map<String, String> batchExtMap = couponGeneral.getExtInfo();
            discountDesc = getcoupondDiscountDesc(couponStyle, batchExtMap, couponGeneral.getDiscountInfo());
        }
        templateData.put("discountDesc", discountDesc);
        templateData.put("couponTitle", couponTitle);
        //优惠券聚合页面 https://so.m.jd.com/list/couponSearch.action?couponbatch=1004929258
        templateData.put("linkUrl", "https://so.m.jd.com/list/couponSearch.action?couponbatch=" + batchId);

        if (Objects.equals(screenItemInfo.getScreenItemId(),141L)) {
            String appLinkUrl = "openApp.jdHealth://virtual?params={\"category\":\"jump\",\"des\":\"cart\",\"batchID\":1014182378}";
            templateData.put("linkUrl", appLinkUrl);
            logger.info("当前机器人场景是141，跳转购物车链接为：{}", appLinkUrl);
        }
        return templateData;
    }

    private String getcoupondDiscountDesc(int couponStyle, Map<String, String> batchExtMap, DiscountInfo discountInfo) {
        String discountDesc = null;
        if (3 == couponStyle) {
            String s = batchExtMap.get("19");
            JSONObject jsonObject = JsonUtil.parseObject(s);
            if (Objects.nonNull(jsonObject)) {
                discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
            }
            if (discountInfo != null) {
                DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                if (discountItem != null) {
                    discountDesc = "满" + discountItem.getQuota().stripTrailingZeros().toPlainString() + "享" + discountItem.getDiscount().multiply(new BigDecimal(10)).stripTrailingZeros().toPlainString() + "折";
                }
            }
        }
        if (28 == couponStyle) {
            String s = batchExtMap.get("54");
            JSONObject jsonObject = JsonUtil.parseObject(s);
            if (Objects.nonNull(jsonObject)) {
                discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
            }
            if (discountInfo != null) {
                DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                if (discountItem != null) {
                    discountDesc = "每满" + discountItem.getQuota().stripTrailingZeros().toPlainString() + "减" + discountItem.getDiscount().stripTrailingZeros().toPlainString();
                }
            }
        }
        return discountDesc;
    }


    /**
     * {
     * bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     * theme: 'green', // green,red，后续可参考走天空之城配置
     * header: {
     * title: '可能适合您的商品',
     * },
     * content: {
     * skuList: [
     * {
     * skuImg: 'https://fasfsdfsd.com/sdfafsfsa.png',
     * iconText: '自营',
     * skuName: '撒旦法水电发发是发大水发放sad分手饭辅导费',
     * skuPrice: '9.90',
     * skuDesc: '80条评价·100%好评率',
     * clickType: 'link',
     * linkUrl: 'https://1232131312.com'
     * }],
     * skuBtnList: [{
     * text: '查看更多商品 ',
     * rightIcon: 'https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png',
     * clickType: 'link',
     * linkUrl: 'https://1232131312.com'
     * }],
     * },
     * footer: {
     * // 灰色文本带特殊色高亮
     * textArray: [
     * { icon: 'https://img13.360buyimg.com/imagetools/jfs/t1/157542/11/35708/1024/64cb643dFaca14d17/ec90f149f349e505.png' }, // light高亮文本，值为高亮颜色
     * { text: '小助手查不到您的相关指标信息，补充后我来帮您智能分析～' },
     * { text: '测试高亮文案', light: '#ccc' }, // light高亮文本，值为高亮颜色
     * ],
     * }
     * }
     * 构建商品推荐卡片
     * nativeId=00010167
     *
     * @param stringList
     * @param searchIput
     * @param screenItemInfo
     * @return
     */
    private Object buildDrugListData(List<String> stringList, List<String> searchIput, ScreenItemInfo screenItemInfo) {

        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuIdsPin(stringList, screenItemInfo.getPin());
        Map templateData = new HashMap();
        List skuList = new ArrayList();
        List<Long> collect = stringList.stream().map(Long::parseLong).collect(Collectors.toList());
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(collect);

        //获取商品可用优惠券
        List<ProductInfo> collect1 = productInfoBySkuIds.values().stream().collect(Collectors.toList());
        Map<String, CanUseCoupon> skuCanCouponMap = getSkuCanCouponMap(screenItemInfo, collect1);

        for (Map.Entry<String, ProductInfo> entry : productInfoBySkuIds.entrySet()) {
            Map map = new HashMap();
            ProductInfo productInfo = entry.getValue();
            if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                continue;
            }
            String key = entry.getKey();
            Long skuIdLong = null;
            try {
                skuIdLong = Long.valueOf(key);
                int goodsType = goodsTypeDiscerner.discern(skuIdLong);
                // 返回结果就是识别出的商品类型   10：自营
                map.put("iconText", goodsType == 10 ? "自营" : null);
            } catch (NumberFormatException e) {
            }

            CanUseCoupon canUseCoupon = skuCanCouponMap.get(productInfo.getSkuId());
            if (canUseCoupon != null) {
                int couponStyle = canUseCoupon.getCouponStyle();
                //1、满减couponStyle=0，取quota(门槛)和discount(优惠金额)——例，满100元减30元
                //2、折扣couponStyle=3，取批次扩展字段，ext_type=19，discountInfo——例，满100享7折，最高减50元
                //3、每满减couponStyle=28，取批次扩展字段，ext_type=54，everyMoneyOff——例，每满100元减20元，最高减60元
                //https://joyspace.jd.com/sheets/3MVWtL8b1MvmnDj5JR4W
                String discountDesc = null;
                if (0 == couponStyle) {
                    discountDesc = "满" + canUseCoupon.getQuota().stripTrailingZeros().toPlainString() + "减" + canUseCoupon.getParValue().stripTrailingZeros().toPlainString();
                } else {
                    Map<String, String> batchExtMap = canUseCoupon.getBatchExtMap();
                    String discountDesc1 = canUseCoupon.getDiscountDesc();
                    DiscountInfo discountInfo = null;
                    if (StringUtil.isNotBlank(discountDesc1)) {
                        try {
                            discountInfo = JsonUtil.parseObject(discountDesc1, DiscountInfo.class);
                        } catch (Exception e) {
                        }
                    }
                    discountDesc = getcoupondDiscountDesc(couponStyle, batchExtMap, discountInfo);
                }
                if (StringUtil.isNotBlank(discountDesc)) {
                    map.put("discountDesc", discountDesc);
                }
            }
            if (map.containsKey("discountDesc")) {
                map.put("couponType", "专享券");
                String couponMap = screenItem_sku_coupon_map.get(screenItemInfo.getScreenItemId());
                String batchId = null;
                if (StringUtil.isNotBlank(couponMap)) {
                    List<JSONObject> list = JsonUtil.parseArray(couponMap, JSONObject.class);
                    batchId = list.stream().map(a -> a.getString("batchId")).findFirst().orElse(null);
                }
                map.put("batchId", batchId);
            }
            map.put("skuImg", productInfo.getImgDfsUrl());
            map.put("skuId", productInfo.getSkuId());
            map.put("skuName", productInfo.getSkuName());
            map.put("skuPrice", productInfo.getJdPrice());
            map.put("showPrice", productInfo.getShowPrice());
            map.put("linePrice", productInfo.getLinePrice());
            if (MapUtils.isNotEmpty(commentSummarys) && commentSummarys.containsKey(skuIdLong)) {
                Map map1 = commentSummarys.get(skuIdLong);
                String skuDesc = null;
                Object commentCountStr = map1.get("commentCountStr");
                Object goodRateShow = map1.get("goodRateShow");
                if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                    skuDesc = commentCountStr + "条评价·" + goodRateShow + "%好评率";
                }
                map.put("skuDesc", skuDesc);
            }
            String s = "https://item.jd.com/" + entry.getKey() + ".html";
            map.put("linkUrl", s);
            if (map.containsKey("linkUrl")) {
                map.put("clickType", "link");
            }
            skuList.add(map);

        }

        List skuBtnList = new ArrayList();
        List quickBtnList = new ArrayList();
        Map btn = new HashMap();
        if (CollectionUtil.isNotEmpty(searchIput)) {
            for (String s : searchIput) {
                btn.put("key", s);
                continue;
            }
        }
        if (btn.containsKey("key")) {
            btn.put("text", "查看更多商品");
            btn.put("clickType", "popUpEvent");
            btn.put("eventAction", "searchSku");
        }
        if (MapUtils.isNotEmpty(btn)) {
            skuBtnList.add(btn);
        }
        //送礼弹窗业务-重新选择送礼礼物按钮
        Map giftRecipienTabBtn = this.getGiftRecipienTabBtn(screenItemInfo);
        if (MapUtils.isNotEmpty(giftRecipienTabBtn)) {
            quickBtnList.add(giftRecipienTabBtn);
        }

        String textArrayString = skuRecommend_Card_text.get(screenItemInfo.getScreenItemId());
        if (StringUtil.isBlank(textArrayString)) {
            textArrayString = "[{\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/157542/11/35708/1024/64cb643dFaca14d17/ec90f149f349e505.png\"},{\"text\":\"商品不代表专业治疗方案，详遵医嘱 \"},{\"text\":\"问医生 >\",\"light\":\"#00b4c4\",\"clickType\":\"link\",\"linkUrl\":\"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\"}]";
        }
        List<Map> textArray = JsonUtil.parseArray(textArrayString, Map.class);

        Map content = new HashMap();
        content.put("skuList", skuList);
        content.put("skuBtnList", skuBtnList);
        Map header = new HashMap();
        String title = this.getDrugListHeaderTitle(screenItemInfo);
        header.put("title", title);//可能适合您的商品
        String leftIcon = skuRecommend_Card_leftIcon.get(screenItemInfo.getScreenItemId());
        if (StringUtil.isBlank(leftIcon)) {
            leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        }
        header.put("leftIcon", leftIcon);
        Map footer = new HashMap();
        footer.put("textArray", textArray);
        footer.put("quickBtnList", quickBtnList);

        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("footer", footer);
        String bgImg = skuRecommend_Card_bgImg.get(screenItemInfo.getScreenItemId());
        if (StringUtil.isBlank(bgImg)) {
            bgImg = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
        }
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
        return templateData;
    }

    private Map<String, CanUseCoupon> getSkuCanCouponMap(ScreenItemInfo screenItemInfo, List<ProductInfo> collect1) {
        Map<String, CanUseCoupon> skuCanCouponMap = new HashMap<>();
        try {

            ComponentCanUseCouponResult canUseCoupons = couponGeneralServiceRpc.findCanUseCoupons(screenItemInfo.getPin(), collect1);
            String couponMap = screenItem_sku_coupon_map.get(screenItemInfo.getScreenItemId());
            List<String> batchId = new ArrayList<>();
            if (StringUtil.isNotBlank(couponMap)) {
                List<JSONObject> list = JsonUtil.parseArray(couponMap, JSONObject.class);
                batchId = list.stream().filter(a -> a.containsKey("batchId")).map(a -> a.getString("batchId")).collect(Collectors.toList());
            }
            if (canUseCoupons != null) {
                for (SkuCanUseCoupon skuCanUseCoupon : canUseCoupons.getSkuCanUseCouponList()) {
                    List<String> finalBatchId = batchId;
                    CanUseCoupon canUseCoupon = skuCanUseCoupon.getComponentCouponList().stream().filter(v -> finalBatchId.contains(v.getBatchId() + "")).findFirst().orElse(null);
                    skuCanCouponMap.put(skuCanUseCoupon.getComponentSku().getSku(), canUseCoupon);
                }
            }
        } catch (Exception e) {
        }
        return skuCanCouponMap;
    }

    private BatchGetCouponResult sendCoupon(ScreenItemInfo screenItemInfo, List<String> putKey) {
        //发券

        BatchGetCouponResult batchGetCouponResult = null;
        try {
            String couponMap = screenItem_sku_coupon_map.get(screenItemInfo.getScreenItemId());
            if (CollectionUtil.isEmpty(putKey) && StringUtil.isNotBlank(couponMap)) {
                List<JSONObject> list = JsonUtil.parseArray(couponMap, JSONObject.class);
                putKey = list.stream().filter(a -> a.containsKey("putKey")).map(a -> a.getString("putKey")).collect(Collectors.toList());
            }
            String lockKey = "chatBot_sendCoupon_lock_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId() + "_" + JsonUtil.toJSONString(putKey);
            if (!jimRedisService.exsits(lockKey)) {
                BatchFindRuleResult couponRuleBatch = couponGeneralServiceRpc.findCouponRuleBatch(putKey);
                batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon(screenItemInfo.getPin(), couponRuleBatch);
                jimRedisService.setEx(lockKey, "1", 1, TimeUnit.DAYS);
            }
        } catch (Exception e) {
        }
        return batchGetCouponResult;
    }


    /**
     * {
     * bgImg: 'https://img10.360buyimg.com/imagetools/jfs/t1/183561/24/39455/61629/6523f79dF663f0d0a/a519d37b4c5e8442.png', // 图片路径
     * theme: 'green', // green,red，后续可参考走天空之城配置
     * header: {
     * title: '为您推荐以下服务',
     * },
     * content: {
     * imageList: [
     * { clickType: 'link', backUrl: '', linkUrl: '' }
     * ]
     * }
     * }
     * 构建问诊服务推荐卡片
     * nativeId=00010169
     *
     * @param doctorPictureMap
     * @param screenItemInfo
     * @return
     */
    private Object buildDoctorPictureData(List<Map> doctorPictureMap, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        for (Map dto : doctorPictureMap) {
            Map map = new HashMap();
            map.put("clickType", "link");
            map.put("backUrl", dto.get("pic_url"));
            map.put("linkUrl", dto.get("jump_url"));
            map.put("type", dto.get("type"));
            healthList.add(map);
        }

        Map content = new HashMap();
        content.put("imageList", healthList);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        String leftIcon = diagRecommend_Card_leftIcon.get(screenItemInfo.getScreenItemId());
        if (StringUtil.isBlank(leftIcon)) {
            leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        }
        header.put("leftIcon", leftIcon);

        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("bgImg", "");
        String bgImg = diagRecommend_Card_bgImg.get(screenItemInfo.getScreenItemId());
        if (StringUtil.isBlank(bgImg)) {
            bgImg = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
        }
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
        return templateData;
    }

    private CommonChatMessage getChatMsgByMid(CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        Long questionMid = JsonUtil.parseObject(customJsonData).getLong("mid");
        String sid = chatMessage.getGid() != null ? chatMessage.getGid() : chatMessage.getBody().getChatinfo().getSid();
        QueryChatParam param = new QueryChatParam();
        param.setAppId(chatMessage.getFrom().getApp());
        param.setSid(sid);
        param.setMid(questionMid);
        param.setPin(chatMessage.getFrom().getPin());
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(param);

        return commonChatMessage;
    }
}
