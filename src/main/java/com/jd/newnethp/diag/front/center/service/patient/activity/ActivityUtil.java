package com.jd.newnethp.diag.front.center.service.patient.activity;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.inventory.export.dto.ActivityServiceDetailDTO;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.ActivityStatusEnum;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagCareServiceCardDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PatientCouponDataDTO;
import org.apache.commons.collections.MapUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Classname ActivityUtil
 * @Description 活动转化工具
 * @Date 2023/2/6 7:47 下午
 * @Created by xuheng
 */
public class ActivityUtil {

    /**
     * 活动与可用优惠券构建  DiagCareServiceCardDTO
     * @param activityServiceDetailDTO
     * @param userAllUsableCoupons
     * @param activityPrice
     * @return
     */
    public static DiagCareServiceCardDTO buildDiagCareCardDetailDTOSResult(ActivityServiceDetailDTO activityServiceDetailDTO, List<PatientCouponDataDTO> userAllUsableCoupons, Map<String, BigDecimal> activityPrice) {
        if (activityServiceDetailDTO == null){
            return null;
        }
        Set<String> userList = null;
        if (CollectionUtil.isNotEmpty(userAllUsableCoupons)){
            userList = userAllUsableCoupons.stream().map(PatientCouponDataDTO::getCouponId).collect(Collectors.toSet());
        }

        DiagCareServiceCardDTO dto = new DiagCareServiceCardDTO();
        String paramAndReplace = FrontParseParamterUtil.findParamAndReplace("问诊优惠卡 享${discountTimes}次立减￥${virtualAmount}", JsonUtil.toJSONString(activityServiceDetailDTO));
        dto.setTitleName(paramAndReplace);
        dto.setDiscountTimes(activityServiceDetailDTO.getDiscountTimes());
        dto.setVirtualAmount(activityServiceDetailDTO.getVirtualAmount());
        dto.setDiscountCounts(NumberUtil.INTEGER_ZERO);
        //剩余可用券 =  可用券集合与活动券集合取交集
        List<com.jd.medicine.inventory.export.dto.CouponInfoDTO> couponInfoList = activityServiceDetailDTO.getCouponInfoList();
        if (CollectionUtil.isNotEmpty(couponInfoList) && CollectionUtil.isNotEmpty(userList)){
            Set<String> collect1 = couponInfoList.stream().map(com.jd.medicine.inventory.export.dto.CouponInfoDTO::getCouponId).collect(Collectors.toSet());
            collect1.retainAll(userList);
            dto.setDiscountCounts(collect1.size());
        }
        if (activityServiceDetailDTO.getEndTime() != null){
            dto.setEndTimeString(DateUtil.formatDate(activityServiceDetailDTO.getEndTime(), FrontConstant.DATE_TIME_FORMAT_STYLE2));
        }
        dto.setExpiryDate(activityServiceDetailDTO.getEffectiveDays());
        dto.setOverlap(activityServiceDetailDTO.getOverlap());
        dto.setActivityAttendId(activityServiceDetailDTO.getActivityAttendId());
        dto.setUseScope(activityServiceDetailDTO.getUseScope());
        dto.setInstructions(activityServiceDetailDTO.getInstructions());
        dto.setActivityId(activityServiceDetailDTO.getActivityId());
        dto.setIssueState(activityServiceDetailDTO.getIssueState());
        dto.setActivityStatus(ActivityStatusEnum.getActivityStatusEnum(dto.getDiscountCounts(),activityServiceDetailDTO).getStatusCode());

        if (ActivityStatusEnum.ACTIVITY_WAIT_BUY.getStatusCode().equals(dto.getActivityStatus())
                && activityServiceDetailDTO.getActivityId() != null
                && MapUtils.isNotEmpty(activityPrice)){
            BigDecimal bigDecimal = activityPrice.get(activityServiceDetailDTO.getActivityId().toString());
            dto.setPrice(bigDecimal);
        }
        return dto;
    }
}
