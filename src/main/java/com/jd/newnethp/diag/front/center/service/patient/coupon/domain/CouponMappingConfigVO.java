package com.jd.newnethp.diag.front.center.service.patient.coupon.domain;

import com.jd.medicine.base.common.logging.LogUtil;
import lombok.Data;
import org.slf4j.Logger;

/**
 * @Description:  优惠券映射配置信息
 * @Author liliting1
 * @Date 2022/8/22 3:01 下午
 */
@Data
public class CouponMappingConfigVO {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(CouponMappingConfigVO.class);

    /**
     * 类型 1：plus  2：新人 3：其他用户
     */
    private Integer type;

    /**
     * 活动类型
     */
    private Integer activityType;

    /**
     * 背景图片
     */
    private String backGroundImageUrl;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 操作类型
     */
    private Long operatorType;


}