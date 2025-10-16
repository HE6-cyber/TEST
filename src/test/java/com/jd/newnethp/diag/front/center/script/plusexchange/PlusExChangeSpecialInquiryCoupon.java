package com.jd.newnethp.diag.front.center.script.plusexchange;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;

/**
 * 兑换PLUS专享问诊权益券 文案配置
 * @author yaohongwei1
 * @date 2023/5/19 15:44
 */
public class PlusExChangeSpecialInquiryCoupon extends SingletonScript {

    @Override
    public Object run(Binding binding) {
        logger.info("PlusExChangeSpecialInquiryCoupon->start query");
        Map<String, Map<String, Object>> result = new HashMap<>();
        Map<String, Object> afterUseCouponNotBestPricePopup = new HashMap<>();
        afterUseCouponNotBestPricePopup.put("title", "您有PLUS问诊权益可抵10元");
        afterUseCouponNotBestPricePopup.put("subTitle", "");
        Map<String, String> buttonText = new HashMap<>();
        buttonText.put("returnButtonText", "暂不兑换");
        buttonText.put("confirmButtonText", "确认兑换");
        afterUseCouponNotBestPricePopup.put("buttonText", buttonText);
        afterUseCouponNotBestPricePopup.put("bottomText", "升级需扣减1次PLUS问诊权益，兑换后不可退还");
        afterUseCouponNotBestPricePopup.put("backGroundImg", "https://img11.360buyimg.com/imagetools/jfs/t1/222295/9/26948/81273/6476d1a2F681791e8/f3ee1af78fbb814c.png");
        afterUseCouponNotBestPricePopup.put("photoUrl", "https://img14.360buyimg.com/imagetools/jfs/t1/52270/9/21418/116208/646db85fF2b6a191e/7aecce35f58a24c0.png");
        result.put("afterUseCouponNotBestPricePopup", afterUseCouponNotBestPricePopup);
        Map<String, Object> unusedCouponToPayPopup = new HashMap<>();
        unusedCouponToPayPopup.put("title", "您有PLUS问诊权益可抵10元");
        unusedCouponToPayPopup.put("subTitle", "");
        Map<String, String> buttonText2 = new HashMap<>();
        buttonText2.put("returnButtonText", "暂不兑换");
        buttonText2.put("confirmButtonText", "确认兑换");
        unusedCouponToPayPopup.put("buttonText", buttonText2);
        unusedCouponToPayPopup.put("bottomText", "升级需扣减1次PLUS问诊权益，兑换后不可退还");
        unusedCouponToPayPopup.put("backGroundImg", "https://img11.360buyimg.com/imagetools/jfs/t1/222295/9/26948/81273/6476d1a2F681791e8/f3ee1af78fbb814c.png");
        unusedCouponToPayPopup.put("photoUrl", "https://img14.360buyimg.com/imagetools/jfs/t1/52270/9/21418/116208/646db85fF2b6a191e/7aecce35f58a24c0.png");
        result.put("unusedCouponToPayPopup", unusedCouponToPayPopup);
        logger.info("PlusExChangeSpecialInquiryCoupon->result:{}",JsonUtil.toJSONString(result));
        return result;
    }
}
