package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 判断新人逻辑-通过新人优惠券来做判断
 * 逻辑：先判断是否为新人，为新人在判断券的可用时间，满足以上则为新人
 *
 * @author pengdeman
 */
@Slf4j
@Component("proDiagNewUserCouponNewInit")
public class proDiagNewUserCouponNewInitImpl implements ProDiagInitParam {

    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc;
    @Autowired
    private CouponInfoService couponInfoService;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {

        if (Objects.isNull(proDiagGuideContext.getUserPin())) {
            log.info("proDiagNewUserCouponNewInitImpl userPin is null");
            return;
        }

        Boolean newUser = rightsInfoExportRpc.isNewUser(proDiagGuideContext.getUserPin());
        log.info("proDiagNewUserCouponNewInitImpl userPin={}, newUser={}", proDiagGuideContext.getUserPin(), newUser);
        if(newUser){
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON,true);
            return;
        }

        Long maxUsableTime = couponInfoService.getNewUserCouponMaxUsableTime(proDiagGuideContext.getUserPin());
        Long currentTime = System.currentTimeMillis();
        log.info("proDiagNewUserCouponNewInitImpl maxUsableTime={}, currentTime={}", maxUsableTime, currentTime);
        if (maxUsableTime < currentTime) {
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON,false);
        } else {
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON,true);
        }

    }
}
