package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.coupon.client.domain.BatchFindRuleResult;
import com.jd.coupon.client.domain.CouponRule;
import com.jd.coupon.client.domain.FindCouponRuleResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.RobotBaseParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class RobotLiveConfigVega extends SingletonScript {
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private CouponInfoService couponInfoService;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private DuccUtil duccUtil;


    @Autowired
    private GrayscaleService grayscaleService;

    //首页用户相关数据初始化值
    //初始值中的单位是万
    private final static String robotUserCountDataCount = "{\n" +
            "    \"startDate\": \"20240707\",\n" +
            "    \"chatUserCountInit\": 56,\n" +
            "    \"quesAnswerCountInit\": 96,\n" +
            "    \"userCountIncreaseRate\": 0.01,\n" +
            "    \"quesAnswerIncreaseRate\": 0.02\n" +
            "}";

    @Override
    public Object run(Binding binding) {
        logger.info("RobotLiveConfigVega -> binding:{}", JSON.toJSONString(binding));

        RobotBaseParam robotBaseParam = (RobotBaseParam) binding.getVariable("param");
        Map result = new HashMap();
        String dataTextTemplate = "我们已陪伴%d万+用户，解答%d万+问题";
        List<Long> indexPageData = getIndexPageData(robotBaseParam.getScreenItemId());
        String userCountText = String.format(dataTextTemplate, indexPageData.get(0), indexPageData.get(1));
        result.put("userCountText", userCountText);
        Long  screenRecordId = robotBaseParam.getScreenRecordId();
        result.put("showMoodTreeHoldFlag",false);
        if (Objects.nonNull(screenRecordId)){
            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(robotBaseParam.getUserPin(), screenRecordId.toString());
            final String str = jimRedisService.get(cacheKey);
            ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);
            logger.info("RobotLiveConfigVega.screenItemInfo ={}",JsonUtil.toJSONString(screenItemInfo));
            if (Objects.nonNull(screenItemInfo)){
                String robotSceneFlag = screenItemInfo.getRobotSceneFlag();
                if (Objects.equals(robotSceneFlag, ChatbotBizCodeEnum.MOOD_TREE_HOLE.getCode())){
                    result.put("showMoodTreeHoldFlag",true);
                }
                result.put("GuaJian", this.pendant(screenItemInfo));
            }
        }
        return result;
    }

    //用户数初始值：56w，健康问题初始值：96w
    //每7日零点：用户按照5%增量更新，健康问题按10%增量更新
    //初始值、初始日期、增长比例
    //根据日期获取数值，如果未取到，根据规则计算后更新缓存
    private List<Long> getIndexPageData(Long itemId) {
        List<Long> result = new ArrayList<>();
        String today = DateUtil.getDate("yyyyMMdd");
        String chatUserCountKey = "robot_chatUserCount_" + itemId + "_" + today;
        String questionAnswerCountKey = "robot_quesAnswer_" + itemId + "_" + today;
        try {
            Long quesAnswerCount = 0L;
            Long chatUserCount = 0L;
            String chatUserCountStr = jimRedisService.get(chatUserCountKey);
            String quesAnswerCountStr = jimRedisService.get(questionAnswerCountKey);
            if (StringUtil.isEmpty(chatUserCountStr) || StringUtil.isEmpty(quesAnswerCountStr)) {
                JSONObject dataConfigObj = JsonUtil.parseObject(robotUserCountDataCount);
                String startDate = dataConfigObj.getString("startDate");
                long days = DateUtil.pastDays(DateUtil.parseDate(startDate, "yyyyMMdd"));
                long exponent = days / 2;
                Long chatUserCountInit = dataConfigObj.getLong("chatUserCountInit");
                double userCountIncreaseRate = dataConfigObj.getDouble("userCountIncreaseRate");
                userCountIncreaseRate = userCountIncreaseRate + 1;
                userCountIncreaseRate = Math.pow(userCountIncreaseRate, exponent);
                chatUserCount = Math.round(chatUserCountInit * userCountIncreaseRate);
                jimRedisService.setEx(chatUserCountKey, String.valueOf(chatUserCount), 1, TimeUnit.DAYS);

                Long quesAnswerCountInit = dataConfigObj.getLong("quesAnswerCountInit");
                double quesAnswerIncreaseRate = dataConfigObj.getDouble("quesAnswerIncreaseRate");
                quesAnswerIncreaseRate = quesAnswerIncreaseRate + 1;
                quesAnswerIncreaseRate = Math.pow(quesAnswerIncreaseRate, exponent);
                quesAnswerCount = Math.round(quesAnswerCountInit * quesAnswerIncreaseRate);
                jimRedisService.setEx(chatUserCountKey, String.valueOf(quesAnswerCount), 1, TimeUnit.DAYS);
            } else {
                chatUserCount = Long.parseLong(chatUserCountStr);
                quesAnswerCount = Long.parseLong(quesAnswerCountStr);
            }
            result.add(chatUserCount);
            result.add(quesAnswerCount);
            return result;
        } catch (Exception e) {
            logger.error("RobotLiveConfigVega#getIndexPageData run error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
    }


    private JSONObject pendant(ScreenItemInfo screenItemInfo){

        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(screenItemInfo.getPin(), "robotSessionCoupon", null, true);
        Boolean grayscaleResultBool = pageTouchstoneResult.getGrayscaleResultBool();
        if(!grayscaleResultBool){
            logger.info("RobotLiveConfigVega->pendant,该用户不在灰度中，不发送拆盲盒卡片");
            return null;
        }

        //优惠卷挂件只有营养师的泛场域才展示
        if(!Objects.equals(screenItemInfo.getScreenItemId(), 148L) && !Objects.equals(screenItemInfo.getScreenItemId(), 172L)){
            logger.info("RobotLiveConfigVega->pendant,非营养师");
            return null;
        }
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        if(StringUtil.isNotBlank(bizCode)){
            logger.info("RobotLiveConfigVega->pendant,非泛场域");
            return null;
        }
        try {
            JSONObject couponPutKeyConfig = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "coupon_put_key_config", JSONObject.class, new JSONObject());
            //营养师优惠卷相关配置
            String putKeyType = "1";
            JSONObject config = couponPutKeyConfig.getJSONObject(putKeyType);
            if(config == null){
                logger.info("RobotLiveConfigVega->pendant,未获取到配置");
                return null;
            }
            String putKey = config.getString("putKey");
            if(StringUtil.isBlank(putKey)){
                logger.info("RobotLiveConfigVega->pendant,未获取到配置");
                return null;
            }

            BatchFindRuleResult couponRuleBatch = couponGeneralServiceRpc.findCouponRuleBatch(Arrays.asList(putKey));
            if(couponRuleBatch == null || couponRuleBatch.getFindResultMap() == null || couponRuleBatch.getFindResultMap().isEmpty()){
                logger.info("RobotLiveConfigVega->pendant,未获取到优惠卷");
                return null;
            }
            FindCouponRuleResult findCouponRuleResult = couponRuleBatch.getFindResultMap().get(putKey);
            if(findCouponRuleResult == null || findCouponRuleResult.getCouponRule() == null){
                logger.info("RobotLiveConfigVega->pendant,未获取到优惠卷");
                return null;
            }
            CouponRule couponRule = findCouponRuleResult.getCouponRule();
            if(CollectionUtil.isEmpty(couponRule.getRuleExts())){
                logger.info("RobotLiveConfigVega->pendant,RuleExts is null");
                return null;
            }
            JSONObject testCouponIdJson = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "test_coupon_id", JSONObject.class, new JSONObject());
            String testCouponId = testCouponIdJson.getString(screenItemInfo.getPin());
            if (StringUtil.isBlank(testCouponId)) {
                //判断当前优惠价活动是否有效
                boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponRule.getBeginTime(), couponRule.getEndTime());
                if (!effectiveDate) {
                    logger.info("RobotLiveConfigVega->pendant,优惠卷已过期");
                    return null;
                }
                //判断该用户是否可以领优惠卷
                String roleId = couponRule.getRuleExts().get(0).getRoleId();
                Boolean validateGetCoupon = couponGeneralServiceRpc.validateGetCoupon(couponRule.getEncryptedKey(), Long.valueOf(roleId), couponRule.getActiveType(), screenItemInfo.getPin());
                if (!validateGetCoupon) {
                    return null;
                }
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("bizCode", "openBlindBox");
            jsonObject.put("round", "1");
            jsonObject.put("putKeyType", putKeyType);
            Map<String, Object> bizData = new HashMap<>();
            bizData.put("bizCode", "openBlindBox");
            bizData.put("round", "1");
            bizData.put("putKeyType", putKeyType);
            jsonObject.put("customBiz", bizData);
            jsonObject.put("sendText", "叮咚~拆开我的盲盒！");
            jsonObject.put("iconUrl", "https://img12.360buyimg.com/imagetools/jfs/t1/259503/32/3031/339060/004e7201F8bc41aed/d863190888cde361.gif");
            return jsonObject;
        } catch (Throwable e) {
            Profiler.businessAlarm("CUSTOM_UMP_KYE_RobotLiveConfigVega",System.currentTimeMillis(),"获取优惠卷挂件异常");
            logger.error("RobotLiveConfigVega->pendant,error", e);
        }
        return null;
    }


}
