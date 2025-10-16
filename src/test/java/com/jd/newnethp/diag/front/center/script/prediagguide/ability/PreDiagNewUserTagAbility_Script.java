package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Maps;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

public class PreDiagNewUserTagAbility_Script extends SingletonScript {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object run(Binding binding){

        ConcurrentMap<String, Object> abilityMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam preDiagGuideContext = (PreDiagGuideBaseParam) binding.getVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY);
        Boolean isNewUser = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON, Boolean.class);
        Boolean newUserMark = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_NEW_USER_COUPON_RECEVIE_MARK, Boolean.class);
        Map<String,Object> newUserReveiveCoupon = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_JD_DOCTOR_NEW_USER_COUPON, Map.class);
        Boolean isPlus = preDiagGuideContext.findContextVal(PreDiagGuideConstant.IS_PLUS, Boolean.class);
        UserBeneficialDTO plusInfo = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);
        Boolean checkNight = preDiagGuideContext.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_CHECK_NIGHT, Boolean.class);
        logger.info("PreDiagNewUserTagAbility_Script--->pin:{}",preDiagGuideContext.getUserPin());
        abilityMap.put("isHideNewUserBanner",true);
        // 夜间不出弹窗
        if(isNewUser){
            if(Objects.equals(isPlus,Boolean.TRUE) && Objects.nonNull(plusInfo)){
                return abilityMap;
            }
            if(Objects.equals(checkNight,Boolean.TRUE)){
                return abilityMap;
            }
            // 无标记证明要做第一次灌券，出初始化弹窗
            if(!newUserMark && MapUtils.isNotEmpty(newUserReveiveCoupon)){
                abilityMap.put("showNewUserPopUpWindow","show");
                Map<String,Object> newUserPopUpWindow = Maps.newHashMap();
                newUserPopUpWindow.put("backgroundImg","https://img12.360buyimg.com/imagetools/jfs/t1/92713/24/51415/74126/66eaa7ddFd91ff8f7/405032e626e26a03.png");
                newUserPopUpWindow.put("discountPrice",newUserReveiveCoupon.get("discount"));
                newUserPopUpWindow.put("discountPriceUnit","￥");
                newUserPopUpWindow.put("quotaText","满"+newUserReveiveCoupon.get("quota")+"可用");
                newUserPopUpWindow.put("couponTitle","新人问诊优惠券");
                newUserPopUpWindow.put("couponSubTitle","限京东医生可用");
                Date date = (Date) newUserReveiveCoupon.get("date");
                newUserPopUpWindow.put("couponEndText", DateUtil.formatDate(date,"yyyy.MM.dd")+"前有效");
                abilityMap.put("newUserPopUpWindow",newUserPopUpWindow);
            }
            // 新人挽留弹窗新标记
            abilityMap.put("leavePopUpWindowType","fastDiagNewUser");
        }

        return abilityMap;
    }
}
