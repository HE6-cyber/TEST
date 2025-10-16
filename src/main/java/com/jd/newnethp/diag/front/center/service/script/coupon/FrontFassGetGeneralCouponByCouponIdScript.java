package com.jd.newnethp.diag.front.center.service.script.coupon;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通过券id集合查询券信息
 *
 * @author pengdeman
 */
public class FrontFassGetGeneralCouponByCouponIdScript extends SingletonScript {

    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        if (!binding.hasVariable("pin") || !binding.hasVariable("receiveCouponIdList")) {
            logger.error("FrontFassGetGeneralCouponByCouponIdScript->入参错误！param={}", binding.getVariables());
            return result;
        }
        logger.info("FrontFassGetGeneralCouponByCouponIdScript->执行查券脚本逻辑！param={}", binding.getVariables());
        List<String> couponIdList = (List<String>) binding.getVariable("receiveCouponIdList");
        String userPin = (String) binding.getVariable("pin");
        CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
        couponGeneralParam.setCouponIdList(couponIdList);
        UserInfo userInfo = new UserInfo();
        userInfo.setPin(userPin);
        couponGeneralParam.setUserInfo(userInfo);
        List<CouponGeneral> couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        result.put("couponGenerals", couponGenerals);
        logger.info("FrontFassGetGeneralCouponByCouponIdScript->查券逻辑结束！result={}", JsonUtil.toJSONString(result));
        return result;
    }
}
