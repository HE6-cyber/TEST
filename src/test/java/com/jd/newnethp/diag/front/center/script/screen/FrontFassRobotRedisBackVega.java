package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.service.activitycoupon.ActivityCouponService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolClientService;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 机器人缓存操作后门
 * @date 2024/7/30 14:47
 */
public class FrontFassRobotRedisBackVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    @Qualifier("jimRedisAiRobotService")
    private JimRedisService jimRedisAiRobotService;
    @Autowired
    private ActivityCouponService activityCouponService;

    @Autowired
    private ScreenToolClientService screenToolClientService;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotRedisBackVega -> run | binding:{}", JSON.toJSONString(binding));
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("FrontFassRobotRedisBackVega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Object typeObj = binding.getVariable("type");
        if (Objects.isNull(typeObj)) {
            logger.error("FrontFassRobotRedisBackVega typeObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String) pinObj;
        Integer type = (Integer) typeObj;
        logger.info("FrontFassRobotRedisBackVega -> run | pin：{},type:{}", userPin, type);
        Long screenItemId = 160L;

        Object screenItemIdObj = binding.getVariable("screenItemId");
        if (Objects.nonNull(typeObj)) {
            screenItemId = (Long) screenItemIdObj;
        }

        if (type == 1) {
            String tagKey = ChatbotCacheKeyConstants.CHATBOT_USER_TAG_PREFIX + userPin;
            jimRedisService.setEx(tagKey, "[\"jdh0034265##10.0\",\"jdh0033840##10.0\",\"jdh0033737##10.0\",\"jdh0034268##10.0\",\"jdh0033795##10.0\",\"jdh0033791##8.0\",\"jdh0033796##10.0\",\"jdh0034259##10.0\",\"jdh0034286##8.0\",\"jdh0034295##10.0\",\"jdh0033832##10.0\",\"jdh0033792##10.0\",\"jdh0033828##7.0\",\"jdh0033736##10.0\",\"jdh0034266##10.0\",\"jdh0033838##10.0\",\"jdh0033739##10.0\",\"jdh0033752##7.0\",\"jdh0033845##10.0\",\"jdh0033794##10.0\",\"jdh0033735##10.0\",\"jdh0034267##10.0\",\"jdh0034258##10.0\",\"jdh0033827##7.0\",\"jdh0033798##10.0\",\"jdh0034269##10.0\",\"jdh0033831##10.0\",\"jdh0033842##8.0\",\"jdh0033797##10.0\",\"jdh0033793##10.0\",\"jdh0033813##7.0\",\"jdh0033836##10.0\",\"jdh0033790##10.0\",\"jdh0033844##10.0\",\"jdh0034296##10.0\",\"jdh0034274##10.0\",\"jdh0033738##8.74\",\"jdh0034260##10.0\",\"jdh0033843##10.0\",\"jdh0034261##10.0\"]\n", 30L, TimeUnit.DAYS);
        }

        //删除热门问答
        if (type == 2) {
            //内容整体
            final String kbmyUserIsPopContentKey = RobotRedisKeyUtil.getKBMYUserIsPopContentKey(screenItemId, userPin);
            //热门问答
            final String jdhAppUserIsPopHotQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsPopHotQueryKey(screenItemId, userPin);

            jimRedisService.del(kbmyUserIsPopContentKey);
            jimRedisService.del(jdhAppUserIsPopHotQueryKey);
        }

        //删除热门贴士
        if (type == 3) {
            //热门贴士
            final String jdhAppUserIsPopHotTipKey = RobotRedisKeyUtil.getJDHAPPUserIsPopHotTipKey(screenItemId, userPin);
            //已推送过的贴士
            final String jdhAppUserPopHotTipIdKey = RobotRedisKeyUtil.getJdhAppUserPopHotTipIdKey(screenItemId, userPin);
            jimRedisService.del(jdhAppUserIsPopHotTipKey);
            jimRedisService.del(jdhAppUserPopHotTipIdKey);
        }

        //删除个性化问答
        if (type == 4) {
            //个性化问答
            final String jdhAppUserIsPopPersonalQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsPopPersonalQueryKey(screenItemId, userPin);
            //已推送过的个性化问答
            String hasExposeQueryWordsCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_NEW_USER_SHOW_CONTENT_KEY, userPin, screenItemId);
            jimRedisService.del(hasExposeQueryWordsCacheKey);
            jimRedisService.del(jdhAppUserIsPopPersonalQueryKey);
        }


        //删除舌诊
        if (type == 5) {
            //AI工具
            String jdhappUserIsAiToolKey = RobotRedisKeyUtil.getJDHAPPUserIsAiToolKey(screenItemId, userPin);
            //舌诊
            String aiTongue = RobotRedisKeyUtil.getJDHAPPUserIsSecondLevelAiToolKey(screenItemId, "ai_tongue", userPin);
            //血压
            String aiBloodPressure = RobotRedisKeyUtil.getJDHAPPUserIsSecondLevelAiToolKey(screenItemId, "ai_blood_pressure", userPin);
            jimRedisService.del(jdhappUserIsAiToolKey);
            jimRedisService.del(aiTongue);
            jimRedisService.del(aiBloodPressure);
        }

        //删除血压
        if (type == 6) {
            //AI工具
            String jdhappUserIsAiToolKey = RobotRedisKeyUtil.getJDHAPPUserIsAiToolKey(screenItemId, userPin);
            //血压
            String aiBloodPressure = RobotRedisKeyUtil.getJDHAPPUserIsSecondLevelAiToolKey(screenItemId, "ai_blood_pressure", userPin);
            jimRedisService.del(jdhappUserIsAiToolKey);
            jimRedisService.del(aiBloodPressure);
        }

        //删除内容整体标记
        if (type == 7) {
            //内容整体
            final String kbmyUserIsPopContentKey = RobotRedisKeyUtil.getKBMYUserIsPopContentKey(screenItemId, userPin);
            jimRedisService.del(kbmyUserIsPopContentKey);
        }

        if (type == 8) {
            //AI工具
            String jdhappUserIsAiToolKey = RobotRedisKeyUtil.getJDHAPPUserIsAiToolKey(screenItemId, userPin);
            jimRedisService.del(jdhappUserIsAiToolKey);
        }

        if (type == 9) {
            //删除慢病用药提醒弹窗缓存标记
            if (Objects.isNull(binding.getVariable("skuName"))) {
                logger.error("FrontFassRobotRedisBackVega skuName is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String skuName = binding.getVariable("skuName").toString();
            String cacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchasePopupDisplayCahceKey(screenItemId, userPin, skuName);
            jimRedisService.del(cacheKey);
            logger.info("FrontFassRobotRedisBackVega -> run | 慢病用药提醒弹窗缓存标记缓存已删除！pin:{},skuName:{}", userPin, skuName);
        }

        if (type == 10) {
            //删除慢病用药提醒卡片缓存标记
            if (Objects.isNull(binding.getVariable("contentId"))) {
                logger.error("FrontFassRobotRedisBackVega contentId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String contentId = binding.getVariable("contentId").toString();
            String msgCardCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, userPin, screenItemId, contentId);
            jimRedisService.del(msgCardCacheKey);
            logger.info("FrontFassRobotRedisBackVega -> run | 慢病用药提醒卡片缓存标记缓存已删除！pin:{},contentId:{}", userPin, contentId);
        }

        //删除搭配购弹窗缓存
        if (type == 11) {
            //搭配购标记
            final String kbmyUserIsPopMatchDPGKey = RobotRedisKeyUtil.getKBMYUserIsPopMatchDPGKey(screenItemId, userPin);
            //已推送过名称
            final String userKBMYHasRecommendDPGName = RobotRedisKeyUtil.getUserKBMYHasRecommendDPGName(userPin, screenItemId);
            jimRedisService.del(kbmyUserIsPopMatchDPGKey);
            jimRedisService.del(userKBMYHasRecommendDPGName);
        }

        //删除类目优惠券弹窗标记
        if (type == 12) {
            final String kbmyUserIsPopBestCouponKey = RobotRedisKeyUtil.getKBMYUserIsPopBestCouponKey(screenItemId, userPin);
            jimRedisService.del(kbmyUserIsPopBestCouponKey);
        }

        //删除sku优惠券弹窗标记
        if (type == 13) {
            final String kbmyUserIsPopSkuBestCouponKey = RobotRedisKeyUtil.getKBMYUserIsPopSkuBestCouponKey(screenItemId, userPin);
            jimRedisService.del(kbmyUserIsPopSkuBestCouponKey);
        }

        //删除30分钟内弹过标记
        if (type == 14) {
            String day = DateUtil.getShortDate();
            String newsShowKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_NEWS_DAY_SHOW_KEY, userPin, screenItemId, day);
            jimRedisService.del(newsShowKey);
        }

        if (type == 15) {
            String skuId = binding.getVariable("skuId").toString();

            Map<String, Object> param = new HashMap<>();
            param.put("pin", userPin);
            param.put("activityId", "BP-20241212-0003-beta");
            param.put("skuIdList", Collections.singletonList(skuId));
            param.put("appKey", "appKey");
            param.put("clientType", "-1");
            param.put("uuid", "-1");
            param.put("openUUID", "-1");
            final List<Map<String, Object>> alphaCoupon = activityCouponService.getAlphaCoupon(param);

            Map map = new HashMap();
            map.put("data", alphaCoupon);
            return map;
        }

        if (type == 16) {
            String categoryId = binding.getVariable("category").toString();

            Map<String, Object> param = new HashMap<>();
            param.put("pin", userPin);
            param.put("activityId", "BP-20241209-0001-beta");
            param.put("thirdCateList", Collections.singletonList(categoryId));
            param.put("appKey", "appKey");
            param.put("clientType", "-1");
            param.put("uuid", "-1");
            param.put("openUUID", "-1");
            final List<Map<String, Object>> alphaCoupon = activityCouponService.getAlphaCoupon(param);
            Map map = new HashMap();
            map.put("data", alphaCoupon);
            return map;
        }

        //删除当日缓存优惠券
        if (type == 17) {
            final String kbmyUserIsPopBestCouponInfoKey = RobotRedisKeyUtil.getKBMYUserIsPopBestCouponInfoKey(screenItemId, userPin);
            jimRedisService.del(kbmyUserIsPopBestCouponInfoKey);
        }

        // 删除慢病用药提醒卡片限制缓存
        if (type == 18) {
            if (Objects.isNull(binding.getVariable("skuName"))) {
                logger.error("FrontFassRobotRedisBackVega 18 skuName is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String skuName = binding.getVariable("skuName").toString();
            String cacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchaseCardDisplayCahceKey(screenItemId, userPin, skuName);
            jimRedisService.del(cacheKey);
            String cacheKey2 = RobotRedisKeyUtil.getChronicDiseaseRepurchaseCardDisplayTimesCahceKey(screenItemId, userPin, skuName);
            jimRedisService.del(cacheKey2);
            logger.info("FrontFassRobotRedisBackVega -> run | 慢病用药提醒卡片限制缓存已删除！pin:{},skuName:{}", userPin, skuName);
        }

        if (type == 19) {
            String filePath = "/home/export/App/newnethp-front.soa.jd.com/WEB-INF/classes/user_tag.txt";
            String encoding = "UTF-8";
            File file = new File(filePath);
            if (file.isFile() && file.exists()) {
                InputStreamReader read = null;
                try {
                    read = new InputStreamReader(Files.newInputStream(file.toPath()), encoding);

                    BufferedReader bufferedReader = new BufferedReader(read);
                    //跳过表头
                    final String readLine = bufferedReader.readLine();

                    jimRedisService.setEx(RobotRedisKeyUtil.getKBMYUserTagListRedisKey(), readLine, 30, TimeUnit.DAYS);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

        }

        if (type == 20) {
            if (Objects.isNull(binding.getVariable("skuName"))) {
                logger.error("FrontFassRobotRedisBackVega 20 skuName is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String skuName = binding.getVariable("skuName").toString();
            String cacheKey = RobotRedisKeyUtil.getChronicDiseaseRepurchasePopupCacheCardDisplayCahceKey(screenItemId, userPin, skuName);
            jimRedisService.del(cacheKey);
        }

        if (type == 21) {
            final List<String> userTagCode = screenToolClientService.getUserTagCode(userPin);
            Map map = new HashMap();
            map.put("userTagCode", userTagCode);
            return map;
        }

        if (type == 22) {
            final String redisKey1 = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(screenItemId, "12187", "首次使用血糖仪是否有协助服务");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("guessYouAsk", "首次使用血糖仪是否有协助服务");
            jsonObject.put("guessTraceAsk", "护士上门具体可以帮我做什么");
            jsonObject.put("serviceSkuIds", "100151370888,100144271632,100144621250");
            jimRedisAiRobotService.set(redisKey1, jsonObject.toJSONString());
        }


        if (type == 23) {
            List<String> list = Arrays.asList("100160577659", "100180807512", "100117809583", "100141024952", "100234748408");
            for (String lastSkuId : list) {
                final String redisKey = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(screenItemId, lastSkuId, "血糖数据如何绑定手机？");
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("replyText", "您收到血糖仪后，可以在应用商店下载京东健APP，并按照如下步骤进行设备绑定，成功绑定后，我就可以帮您解读血糖数据啦。");
                jsonObject.put("imageList", Arrays.asList("https://img14.360buyimg.com/imagetools/jfs/t1/339991/35/6547/91634/68b927b3Fabe9c22a/6ed81f87a912e628.jpg"));
                jimRedisAiRobotService.set(redisKey, jsonObject.toJSONString());
            }
        }

        if(type == 24){
            String robotUserLastDatHasBuySkuRedisKey = RobotRedisKeyUtil.getRobotUserLastDatHasBuySkuRedisKey(userPin, binding.getVariable("skuId").toString());
            jimRedisAiRobotService.set(robotUserLastDatHasBuySkuRedisKey, DateUtil.getDateTime());
            String s = jimRedisAiRobotService.get(robotUserLastDatHasBuySkuRedisKey);
            Map map = new HashMap();
            map.put("robotUserLastDatHasBuySkuRedisKey", robotUserLastDatHasBuySkuRedisKey);
            map.put("value", s);
            return map;
        }

        if(type == 25){
            String robotUserLastDatHasBuySkuRedisKey = RobotRedisKeyUtil.getRobotUserLastDatHasBuySkuRedisKey(userPin, binding.getVariable("skuId").toString());
            String s = jimRedisAiRobotService.get(robotUserLastDatHasBuySkuRedisKey);
            Map map = new HashMap();
            map.put("robotUserLastDatHasBuySkuRedisKey", robotUserLastDatHasBuySkuRedisKey);
            map.put("value", s);
            return map;
        }

        if(type == 26){
            String robotUserLastDatHasBuySkuRedisKey = RobotRedisKeyUtil.getRobotUserLastDatHasBuySkuRedisKey(userPin, binding.getVariable("skuId").toString());
            boolean del = jimRedisAiRobotService.del(robotUserLastDatHasBuySkuRedisKey);
            Map map = new HashMap();
            map.put("robotUserLastDatHasBuySkuRedisKey", robotUserLastDatHasBuySkuRedisKey);
            map.put("value", del);
            return map;
        }


        logger.info("FrontFassRobotRedisBackVega -> run | 缓存已删除screenItemId:{},pin:{}", screenItemId, userPin);
        return null;
    }
}
