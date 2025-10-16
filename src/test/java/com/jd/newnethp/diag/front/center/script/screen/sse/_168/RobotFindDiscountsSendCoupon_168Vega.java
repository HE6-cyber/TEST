package com.jd.newnethp.diag.front.center.script.screen.sse._168;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 168找优惠意图-发送优惠券卡片
 * @date 2025/4/17 18:03
 */
public class RobotFindDiscountsSendCoupon_168Vega extends SingletonScript {

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Resource
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotFindDiscountsSendCoupon_168Vega.binding={}", JsonUtil.toJSONString(binding));
        Map bodyMap = new HashMap();
        //业务主脚本,根据bizcode进行业务逻辑处理
        ChatbotStreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");

        String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");

        /**
         * 同一个检测id下，如果用户多次触发优惠券，非首次触发情况下查看首次优惠券是否失效或者已使用，
         * 如果未失效且未使用，则非首次触发时展示固定话术和优惠券卡片，固定话术为：“您已领取过该优惠券，立刻购买享受限时优惠！”
         */
        String cacheKey = getCacheKey(Collections.singletonList(skuId), screenItemInfo);
        final String cacheValue = jimRedisService.get(cacheKey);
        if (StringUtil.isNotBlank(cacheValue)) {
            logger.info("RobotFindDiscountsSendCoupon_168Vega->run->从缓存中获取优惠券信息：{}", cacheValue);
            JSONObject card = JsonUtil.parseObject(cacheValue);
            card.put("backGroundImage", "https://img14.360buyimg.com/imagetools/jfs/t1/302549/27/23795/53310/68824acdF05b6f069/5fe88c8f1a021869.png");
            //取出优惠券,校验优惠券有效期及状态
            String couponId = card.getJSONObject("templateData").getString("couponId");
            //查主站的优惠券信息状态
            CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
            couponGeneralParam.setCouponIdList(Collections.singletonList(couponId));
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(screenItemInfo.getPin());
            couponGeneralParam.setUserInfo(userInfo);
            List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
            //能查到优惠券并且是缓存中已经领取过的
            if (CollectionUtil.isNotEmpty(couponGenerals)) {
                CouponGeneral couponGeneral = couponGenerals.stream().findFirst().orElse(null);
                boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponGeneral.getBeginTime(), couponGeneral.getEndTime());
                if (effectiveDate && couponGeneral.getState() == 2) {
                    //返回固定话术
                    listener.onLLmEvaluateTextEvent("您已领取过该优惠券，立刻购买享受限时优惠！", false);
                    //返回优惠券卡片
                    JSONObject jsonObject1 = new JSONObject();
                    jsonObject1.put("data", card);
                    jsonObject1.put("position", "suffix");
                    jsonObject1.put("code", "00010259");
                    listener.onAttachmentEvent(Collections.singletonList(jsonObject1));
                    setExistFlag(screenItemInfo);

                    //结束流程
                    bodyMap.put("isFinish", true);
                    return bodyMap;
                }
            }
        }


        Map<String, Object> fassParam = Maps.newHashMap();
        fassParam.put("screenItemInfo", screenItemInfo);
        fassParam.put("skuList", Collections.singletonList(skuId));
        Map map = fassExecuteService.executeFaasScriptList(fassParam, Collections.singletonList("BuildSkuConsultCouponAttachment"));
        if (Objects.isNull(map) || MapUtils.isEmpty(map) || !map.containsKey("templateData")) {
            listener.onLLmTextEvent("这个商品已经是最低价啦，您可以放心选购！当然，我也可以给您推荐其他适合的商品呀~");
            bodyMap.put("isFinish", true);
            return bodyMap;
        }
        JSONObject card = new JSONObject(map);
        //发送折扣消息
        String discount = card.getJSONObject("templateData").getString("discount");
        String couponMessage = String.format("已为您找到一张专属优惠券，点击领取可享限时%s折优惠券!", discount);
        listener.onLLmTextEvent(couponMessage);

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", map);
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "00010259");
        listener.onAttachmentEvent(Collections.singletonList(jsonObject1));

        setExistFlag(screenItemInfo);

        bodyMap.put("isFinish", true);
        return bodyMap;

    }

    private void setExistFlag(ScreenItemInfo screenItemInfo) {
        final String existKey = "robot_has_push_sku_coupon_card_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        jimRedisService.setEx(existKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
    }

    /*
     获取缓存key
  */
    private static String getCacheKey(List<String> skuList, ScreenItemInfo screenItemInfo) {
        return "BuildSkuConsultCouponAttachment_" + screenItemInfo.getPin() + "_" + skuList.get(0);
    }
}
