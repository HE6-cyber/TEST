package com.jd.newnethp.diag.front.center.service.rpc.coupon.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.param.CouponBatchQueryParam;
import com.jd.medicine.inventory.export.service.activity.CouponBatchExportService;
import com.jd.newnethp.diag.front.center.service.rpc.coupon.CouponBatchExportServiceRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 主数据-互医优惠券batchId
 * @author chenweixu3
 * @date 2022/11/9 5:07 PM
 **/
@Slf4j
@Service
public class CouponBatchExportServiceRpcImpl implements CouponBatchExportServiceRpc {

    @Autowired
    private CouponBatchExportService couponBatchExportService;


    @Override
    public List<Long> queryCouponBatchIds(CouponBatchQueryParam couponBatchQueryParam) {
        log.info("CouponBatchExportServiceRpcImpl#queryCouponBatchIds -> couponBatchQueryParam:{}", JsonUtil.toJSONString(couponBatchQueryParam));
        if (couponBatchQueryParam == null || StringUtil.isBlank(couponBatchQueryParam.getTenantId())) {
            log.info("CouponBatchExportServiceRpcImpl#queryCouponBatchIds -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            JsfResult<List<Long>> listJsfResult = couponBatchExportService.queryCouponBatchIds(couponBatchQueryParam);
            log.info("CouponBatchExportServiceRpcImpl#queryCouponBatchIds -> result:{}", JsonUtil.toJSONString(listJsfResult));
            if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode()) && listJsfResult.getData() != null) {
                return listJsfResult.getData();
            }
        } catch (Throwable e) {
            log.error("CouponBatchExportServiceRpcImpl#queryCouponBatchIds -> has error couponBatchQueryParam:{}", JsonUtil.toJSONString(couponBatchQueryParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

}