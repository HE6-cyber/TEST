package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

@Slf4j
@Component
public class PreDiagNewUserInit extends AbstractPreDiagGuideCodeInitComponent {

    @Autowired
    private RightsInfoExportRpc rightsInfoExportRpc;
    @Autowired
    private CouponInfoService couponInfoService;

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        if (Objects.isNull(preDiagGuideBaseParam.getUserPin())) {
            log.info("PreDiagNewUserInit userPin is null");
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();

        Boolean newUser = rightsInfoExportRpc.isNewUser(preDiagGuideBaseParam.getUserPin());
        log.info("PreDiagNewUserInit userPin={}, newUser={}", preDiagGuideBaseParam.getUserPin(), newUser);
        if(newUser){
            context.put(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON,true);
            return context;
        }

        Long maxUsableTime = couponInfoService.getNewUserCouponMaxUsableTime(preDiagGuideBaseParam.getUserPin());
        Long currentTime = System.currentTimeMillis();
        log.info("PreDiagNewUserInit maxUsableTime={}, currentTime={}", maxUsableTime, currentTime);
        if (maxUsableTime < currentTime) {
            context.put(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON,false);
        } else {
            context.put(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON,true);
        }
        return context;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_NEW_USER;
    }

}
