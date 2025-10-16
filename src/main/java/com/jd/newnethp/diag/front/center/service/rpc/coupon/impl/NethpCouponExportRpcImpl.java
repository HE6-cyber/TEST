package com.jd.newnethp.diag.front.center.service.rpc.coupon.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.coupon.NethpCouponExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.NethpCouponExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 优惠券查询实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class NethpCouponExportRpcImpl implements NethpCouponExportRpc {

    @Autowired
    private NethpCouponExport nethpCouponExport;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.NETHP_COUPON_QUERY_COUPONS_BY_SKUS, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<CouponDoctorPinVO> queryCouponsBySkus(String usageScenario, List<CouponForSkuDTO> couponParam) {
        if (log.isInfoEnabled()) {
            log.info("NethpCouponExportRpcImpl->queryCouponsBySkus->usageScenario={}, couponParam={}", usageScenario, JsonUtil.toJSONString(couponParam));
        }
        if (StringUtil.isBlank(usageScenario)) {
            log.error("NethpCouponExportRpcImpl->queryCouponsBySkus->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.NETHP_COUPON_QUERY_COUPONS_BY_SKUS + "_" + usageScenario);
            Result<List<CouponDoctorPinVO>> jsfResult = nethpCouponExport.queryCouponsBySkus(couponParam);
            if (log.isInfoEnabled()) {
                log.info("NethpCouponExportRpcImpl->queryCouponsBySkus->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            }
            if (Objects.nonNull(jsfResult) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), jsfResult.getCode())) {
                return jsfResult.getData();
            }
            throw BusinessException.asBusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        } catch (Exception e) {
            log.error("NethpCouponExportRpcImpl->queryCouponsBySkus->RPC invoke error=", e);
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
    }
}
