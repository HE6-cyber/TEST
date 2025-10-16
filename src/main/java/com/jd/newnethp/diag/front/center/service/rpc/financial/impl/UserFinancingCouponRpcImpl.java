package com.jd.newnethp.diag.front.center.service.rpc.financial.impl;

import com.jd.jr.vip.coupon.domain.FinancingCouponResult;
import com.jd.jr.vip.coupon.domain.base.Pagination;
import com.jd.jr.vip.coupon.domain.base.Result;
import com.jd.jr.vip.coupon.domain.request.FinancingCouponRequest;
import com.jd.jr.vip.coupon.service.UserFinancingCouponRpc;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.financial.UserFinancingCouponRpcRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @Description:
 * @Author:liuliangliang1
 * @date:2022/10/25 16:39
 */
@Service
public class UserFinancingCouponRpcImpl implements UserFinancingCouponRpcRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    UserFinancingCouponRpc userFinancingCouponRpc;

    @Override
    @JProfiler(jKey = "rpc.financial.UserFinancingCouponRpcImpl.getPersonCoupons", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<FinancingCouponResult> getPersonCoupons(FinancingCouponRequest param) {
        if (Objects.isNull(param)){
            return null;
        }
        logger.info("UserFinancingCouponRpcImpl-->getPersonCoupons param={}", JsonUtil.toJSONString(param));
        Result<Pagination<FinancingCouponResult>> personCoupons = userFinancingCouponRpc.getPersonCoupons(param);
        logger.info("UserFinancingCouponRpcImpl-->getPersonCoupons personCoupons={}", JsonUtil.toJSONString(personCoupons));
        if (personCoupons.isSuccess() && personCoupons.getData() != null){
            return personCoupons.getData();
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR,"优惠卷接口返回为空");
    }
}
