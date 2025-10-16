package com.jd.newnethp.diag.front.center.service.patient.iconbubble.impl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.enums.IconBubbleStyleEnum;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.IconBubbleRuleService;
import com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain.IconBubbleInfo;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 首页服务坑位京医速诊服务新人优惠券和plus气泡展示规则
 *
 * @author pengdeman
 */
@Slf4j
@Service("newUserCouponAndPlusRule")
public class NewUserCouponAndPlusRuleImpl implements IconBubbleRuleService {

    @Autowired
    private PatientPlusService patientPlusService;
    @Autowired
    private CouponInfoService couponInfoService;

    @Override
    public void replaceBubbleInfo(IconBubbleInfo iconBubbleInfo, String userPin, String tenantType) {
        log.info("NewUserCouponAndPlusRuleImpl->replaceBubbleInfo->userPin={}, tenantType={}, iconBubbleInfo={}", userPin, tenantType, JsonUtil.toJSONString(iconBubbleInfo));
        Map<String, Object> tagInfo = iconBubbleInfo.getTagInfo();
        if (StringUtil.isBlank(userPin) || MapUtils.isEmpty(tagInfo)) {
            log.error("NewUserCouponAndPlusRuleImpl->replaceBubbleInfo->have null");
            return;
        }
        try {
            // 新人优惠券标签逻辑
            Boolean flag = couponInfoService.judgeNewUserCouponValidity(userPin, tenantType);
            if (flag) {
                Map<String, String> plusTagInfo = (Map<String, String>) tagInfo.get("newUser");
                iconBubbleInfo.setBubble(plusTagInfo.get("name"));
                iconBubbleInfo.setIconUrl(plusTagInfo.get("imgUrl"));
                iconBubbleInfo.setStyleType(null);
                return;
            }

            // plus标签逻辑
            List<UserBeneficialDTO> userBeneficialDTOS = patientPlusService.queryUseableJdPlusBeneficials(userPin);
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            log.info("NewUserCouponAndPlusRuleImpl->replaceBubbleInfo->userBeneficialDTOS={}",JsonUtil.toJSONString(userBeneficialDTO));
            if (Objects.isNull(userBeneficialDTO)) {
                return;
            }
            //plus剩余次数大于0，并且权益状态可用
            if(userBeneficialDTO.getResidueCount() > 0 && userBeneficialDTO.getCurrentStatus() == 2) {
                Map<String, String> plusTagInfo = (Map<String, String>) tagInfo.get("plus");
                iconBubbleInfo.setBubble(plusTagInfo.get("name"));
                iconBubbleInfo.setIconUrl(plusTagInfo.get("imgUrl"));
                iconBubbleInfo.setStyleType(IconBubbleStyleEnum.PLUS.getType());
            }
        } catch (Exception e) {
            log.error("NewUserCouponAndPlusRuleImpl->replaceBubbleInfo->e=", e);
        }

    }
}
