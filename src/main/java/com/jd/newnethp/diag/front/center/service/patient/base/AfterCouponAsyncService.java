package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;

import java.util.List;
import java.util.concurrent.Future;

/**
 * 查询诊后权益
 * author zhangshaodi
 *
 * @date 2022/8/31 14:38
 */
public interface AfterCouponAsyncService {

    /**
     * 异步查询诊后权益
     * @param list
     * @param couponForSkus
     * @return
     */
    Future<Boolean> queryCouponsBySkus(List<CouponDoctorPinVO> list, List<CouponForSkuDTO> couponForSkus);
}
