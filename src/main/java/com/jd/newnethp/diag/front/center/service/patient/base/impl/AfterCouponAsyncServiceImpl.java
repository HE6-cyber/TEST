package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.AfterCouponAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.Future;

/**
 * 查询诊后权益
 * author zhangshaodi
 *
 * @date 2022/8/31 14:39
 */
@Service
public class AfterCouponAsyncServiceImpl implements AfterCouponAsyncService {
    Logger logger= LoggerFactory.getLogger(getClass());
    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;

    /**
     * 异步查询诊后权益
     * @param listResult
     * @param couponForSkus
     * @return
     */
    @Override
    @Async("afterCouponPoolTaskExecutor")
    public Future<Boolean> queryCouponsBySkus(List<CouponDoctorPinVO> listResult,List<CouponForSkuDTO> couponForSkus) {
        try {
            logger.info("AfterCouponAsyncServiceImpl#queryCouponsBySkus ->couponForSkus={}", JsonUtil.toJSONString(couponForSkus));
            List<CouponDoctorPinVO> couponDoctorPinVOS = doctorBaseInfoService.queryCouponsBySkus(couponForSkus);
            logger.info("AfterCouponAsyncServiceImpl#queryCouponsBySkus ->couponResult={}", JsonUtil.toJSONString(couponDoctorPinVOS));
            if(CollectionUtil.isNotEmpty(couponDoctorPinVOS)){
                listResult.addAll(couponDoctorPinVOS);
            }
            return new AsyncResult<>(true);
        }catch (Exception e){
            logger.error("AfterCouponAsyncServiceImpl#queryCouponsBySkus -> 执行异常", e);
            return new AsyncResult<>(false);
        }
    }
}
