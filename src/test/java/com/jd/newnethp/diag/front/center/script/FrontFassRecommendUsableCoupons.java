package com.jd.newnethp.diag.front.center.script;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

public class FrontFassRecommendUsableCoupons extends SingletonScript {

    @Autowired
    CouponInfoService couponInfoService;
    @Override
    public Object run(Binding binding) {
        String userPin = (String) binding.getVariable("pin");
        logger.info("FrontFaasRecommendUsableCoupons-->run:{}",JsonUtil.toJSONString(binding.getVariables()));
        CouponRequestDTO couponRequestDTO = JsonUtil.parseObject(JsonUtil.toJSONString(binding.getVariables()),CouponRequestDTO.class);
        if (couponRequestDTO.getSkuId() == null || couponRequestDTO.getSkuId()<=0 ){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        couponRequestDTO.setUserPin(userPin);
        Map<String,Object> result = Maps.newHashMap();
        result.put("result",JsonUtil.toJSONString(couponInfoService.recommendUsableCoupons(couponRequestDTO)));
        return result;
    }
}
