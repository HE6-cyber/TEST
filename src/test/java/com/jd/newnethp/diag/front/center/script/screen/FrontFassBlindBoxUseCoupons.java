package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 优惠卷立即使用校验
 */
public class FrontFassBlindBoxUseCoupons extends SingletonScript {

    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassBlindBoxUseCoupons -> run | binding:{}", JSON.toJSONString(binding));
        JSONObject paramJson = JsonUtil.parseObject(JsonUtil.toJSONString(binding.getVariables()), JSONObject.class);
        Map<String, Object> result = Maps.newHashMap();
        String couponId = (String) binding.getVariable("couponId");
        String screenItemId = (String) binding.getVariable("screenItemId");
        String pin = paramJson.getString("pin");
        // 查询主站券信息里的状态
        CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
        couponGeneralParam.setCouponIdList(Arrays.asList(couponId));
        UserInfo userInfo = new UserInfo();
        userInfo.setPin(pin);
        couponGeneralParam.setUserInfo(userInfo);
        List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        //0-有效
        result.put("couponStatus", 0);
        if (CollectionUtil.isEmpty(couponGenerals)) {
            result.put("msg", "啊哦，优惠券已失效");
            result.put("couponStatus", 1);
            return result;
        }
        CouponGeneral couponGeneral = couponGenerals.stream().findFirst().orElse(null);
        if (couponGeneral == null) {
            result.put("msg", "啊哦，优惠券已失效");
            result.put("couponStatus", 1);
            return result;
        }
        boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponGeneral.getBeginTime(), couponGeneral.getEndTime());
        if (!effectiveDate) {
            result.put("msg", "啊哦，优惠券已失效");
            result.put("couponStatus", 1);
            return result;
        }
        //卷可使用状态
        if (couponGeneral.getState() == 2) {
            if (Objects.equals("170", screenItemId)){
                result.put("msg", "已领取专属优惠，您可在购药时使用");
                result.put("couponStatus", 1);
            }else {
                result.put("jumpUrl", this.getNativeJumpUrl(couponGeneral));
            }
        } else {
            result.put("msg", "啊哦，优惠券已失效");
            result.put("couponStatus", 1);
        }
        return result;
    }

    /**
     * 原生跳转url
     */
    public String getNativeJumpUrl(CouponGeneral couponGeneral) {
        String nativeUrl = "openApp.jdMobile://virtual?params=";
        //naive跳转链接
        StringBuilder jdhNativeWatchUrl = new StringBuilder(nativeUrl);
        Map<String, String> map = new HashMap<>();
        map.put("category", "jump");
        map.put("des", "productList");
        map.put("inlet", "234");
        map.put("from", "couponBatch");
        map.put("couponId", couponGeneral.getBatchId() + "");
        String maps = JsonUtil.toJSONString(map);
        return jdhNativeWatchUrl.append(maps).toString();
    }
}
