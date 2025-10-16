package com.jd.newnethp.diag.front.center.service.patient.coupon.domain;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SimpleCouponInfoDTO;

import java.util.List;

/**
 * @author wangmeng247
 * @date 2019/11/26 10:49:17
 */
public class CouponInfoConvertUtil {

    public static CouponResultDTO convertCouponResultDTO(CouponResultVO couponResultVO) {
        CouponResultDTO couponResultDTO = new CouponResultDTO();
        if (couponResultVO != null) {
            couponResultDTO.setCouponDiscount(couponResultVO.getCouponDiscount());
            couponResultDTO.setCouponUseNum(couponResultVO.getCouponUseNum());
            couponResultDTO.setDongCouponDiscount(couponResultVO.getDongCouponDiscount());
            couponResultDTO.setDongCouponUseNum(couponResultVO.getDongCouponUseNum());
            couponResultDTO.setJingCouponUseNum(couponResultVO.getJingCouponUseNum());
            couponResultDTO.setFreightCouponDiscount(couponResultVO.getFreightCouponDiscount());
            couponResultDTO.setFreightCouponUseNum(couponResultVO.getFreightCouponUseNum());
            couponResultDTO.setCouponIds(couponResultVO.getCouponIds());
            couponResultDTO.setOrderDueSum(couponResultVO.getOrderDueSum());
            couponResultDTO.setOrderSum(couponResultVO.getOrderSum());
            List<CouponInfoDTO> availableCoupons = couponResultVO.getAvailableCoupons();
            List<CouponInfoDTO> unavailableCoupons = couponResultVO.getUnavailableCoupons();
            List<SimpleCouponInfoDTO> cacheCoupons = couponResultVO.getCacheCoupons();

            couponResultDTO.setAvailableCoupons(availableCoupons);
            couponResultDTO.setUnavailableCoupons(unavailableCoupons);
            couponResultDTO.setCacheCoupons(cacheCoupons);
        }

        return couponResultDTO;

    }
}
