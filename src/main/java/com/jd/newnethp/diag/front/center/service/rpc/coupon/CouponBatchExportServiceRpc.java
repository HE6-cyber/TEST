package com.jd.newnethp.diag.front.center.service.rpc.coupon;

import com.jd.medicine.inventory.export.param.CouponBatchQueryParam;

import java.util.List;

/**
 * 主数据-互医优惠券batchId
 * @author chenweixu3
 * @date 2022/11/9 5:02 PM
 **/
public interface CouponBatchExportServiceRpc {

    /**
     * 互医优惠券batchId集合
     */
    List<Long> queryCouponBatchIds(CouponBatchQueryParam couponBatchQueryParam);

}