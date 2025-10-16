package com.jd.newnethp.diag.front.center.service.activitycoupon;

import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;

import java.util.List;
import java.util.Map;

/**
 * 活动优惠券业务
 * 对应活动下的优惠券相关的操作
 *
 * @author pengdeman
 */
public interface ActivityCouponService {

    /**
     * 执行营销活动，领取优惠券
     *
     * @param userPin 用户pin
     * @param activityType 活动类型 CouponActivityTypeEnum
     * @return 执行结果
     */
    ActivityResultDTO executeMarketingActivity(String userPin, Integer activityType);

    /**
     * 查询活动参与详情
     * 执行营销活动后，可通过此接口查询执行详情
     *
     * @param userPin 用户pin
     * @param activityType 活动类型 CouponActivityTypeEnum
     * @param activityId 活动id
     * @param activityAttendId 活动参与id
     * @return 活动参与详情
     */
    List<ActivityAttendDetailDTO> getActivityAttendDetail(String userPin, Integer activityType, Long activityId, Long activityAttendId);

    /**
     * 获取阿尔法平台优惠券
     */
    List<Map<String, Object>> getAlphaCoupon(Map<String, Object> param);
}
