package com.jd.newnethp.diag.front.center.service.rpc.coupon;

import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;

import java.util.List;

/**
 * 优惠券查询
 * @author pengdeman
 */
public interface NethpCouponExportRpc {

    /**
     * 查询sku可领的优惠券
     * @param usageScenario 使用场景，调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param couponParam
     * @return
     */
    List<CouponDoctorPinVO> queryCouponsBySkus(String usageScenario, List<CouponForSkuDTO> couponParam);
}
