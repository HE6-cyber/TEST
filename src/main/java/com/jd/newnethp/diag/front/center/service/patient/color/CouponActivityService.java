package com.jd.newnethp.diag.front.center.service.patient.color;

import com.jd.newnethp.diag.front.center.export.dto.CouponActivityDTO;
import com.jd.newnethp.diag.front.center.export.dto.CouponReceiveDTO;
import com.jd.newnethp.diag.front.center.export.dto.CouponRightInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.FictitiousActivityDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.CouponActivityParam;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;

/**
 * @Description: 优惠券领取统一接口
 * @Author liliting1
 * @Date 2022/8/22 11:27 上午
 */
@Validated
public interface CouponActivityService {

    /**
     * 根据页面来源、用户pin 领取优惠券并且获取优惠券弹框信息
     * @param couponActivityParam   页面来源、患者pin、租户
     * @return
     */
    CouponActivityDTO getCouponPopInfo(@Valid CouponActivityParam couponActivityParam);

    /**
     * 根据页面来源、用户pin 领取优惠券并且获取优惠券弹框信息
     * @param couponActivityParam   页面来源、患者pin、租户
     * @return
     */
    FictitiousActivityDTO queryActivityDetailByActivityId(CouponActivityParam couponActivityParam);

    /**
     * 领取虚拟优惠券
     * @param param
     * @return
     */
    CouponReceiveDTO receiveVirtualCoupon(CouponActivityParam param);

    /**
     * 查询优惠权益详情
     * @param param
     * @return
     */
    CouponRightInfoDTO queryCouponRightDetail(CouponActivityParam param);
}
