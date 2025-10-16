package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.coupon.client.domain.BatchFindRuleResult;
import com.jd.coupon.client.domain.CouponRule;
import com.jd.coupon.client.domain.FindCouponRuleResult;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 点击拆盲盒时校验接口
 */
public class FrontFassNutritionistCouponsCheck extends SingletonScript {

    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Autowired
    private CouponInfoService couponInfoService;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = Maps.newHashMap();
        String userPin = (String) binding.getVariable("pin");
        String putKeyType = (String) binding.getVariable("putKeyType");
        if(StringUtil.isBlank(putKeyType)){
            putKeyType = "1";
        }
        JSONObject couponPutKeyConfig = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "coupon_put_key_config", JSONObject.class, new JSONObject());
        JSONObject config = couponPutKeyConfig.getJSONObject(putKeyType);
        if(config == null){
            result.put("check", false);
            result.put("msg", "😭太火爆啦，盲盒已经领完了");
            return result;
        }
        String putKey = config.getString("putKey");
        if(StringUtil.isBlank(putKey)){
            result.put("check", false);
            result.put("msg", "😭太火爆啦，盲盒已经领完了");
            return result;
        }

        BatchFindRuleResult couponRuleBatch = couponGeneralServiceRpc.findCouponRuleBatch(Arrays.asList(putKey));
        if(couponRuleBatch == null || couponRuleBatch.getFindResultMap() == null || couponRuleBatch.getFindResultMap().isEmpty()){
            result.put("check", false);
            result.put("msg", "😭太火爆啦，盲盒已经领完了");
            return result;
        }
        FindCouponRuleResult findCouponRuleResult = couponRuleBatch.getFindResultMap().get(putKey);
        if(findCouponRuleResult == null || findCouponRuleResult.getCouponRule() == null){
            result.put("check", false);
            result.put("msg", "😭太火爆啦，盲盒已经领完了");
            return result;
        }
        CouponRule couponRule = findCouponRuleResult.getCouponRule();
        if(CollectionUtil.isEmpty(couponRule.getRuleExts())){
            result.put("check", false);
            result.put("msg", "😭太火爆啦，盲盒已经领完了");
            return result;
        }
        JSONObject testCouponIdJson = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "test_coupon_id", JSONObject.class, new JSONObject());
        String testCouponId = testCouponIdJson.getString(userPin);
        if (StringUtil.isBlank(testCouponId)) {
            //判断当前优惠价活动是否有效
            boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponRule.getBeginTime(), couponRule.getEndTime());
            if (!effectiveDate) {
                result.put("check", false);
                result.put("msg", "😭太火爆啦，盲盒已经领完了");
                return result;
            }
            String roleId = couponRule.getRuleExts().get(0).getRoleId();
            Boolean validateGetCoupon = couponGeneralServiceRpc.validateGetCoupon(couponRule.getEncryptedKey(), Long.valueOf(roleId), couponRule.getActiveType(), userPin);
            if (!validateGetCoupon) {
                result.put("check", false);
                result.put("msg", "😭太火爆啦，盲盒已经领完了");
                return result;
            }
        }
        result.put("nextSession", "叮咚~拆开我的盲盒！");
        result.put("check", true);
        return result;
    }
}
