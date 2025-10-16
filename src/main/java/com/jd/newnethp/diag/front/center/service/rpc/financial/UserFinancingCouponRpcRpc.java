package com.jd.newnethp.diag.front.center.service.rpc.financial;

import com.jd.jr.vip.coupon.domain.FinancingCouponResult;
import com.jd.jr.vip.coupon.domain.base.Pagination;
import com.jd.jr.vip.coupon.domain.base.Result;
import com.jd.jr.vip.coupon.domain.request.FinancingCouponRequest;

/**
 * @Description:  我的优惠券列表-金融
 * @Author:liuliangliang1
 * @date:2022/10/25 15:44
 */
public interface UserFinancingCouponRpcRpc {

  Pagination<FinancingCouponResult> getPersonCoupons(FinancingCouponRequest param);
}
