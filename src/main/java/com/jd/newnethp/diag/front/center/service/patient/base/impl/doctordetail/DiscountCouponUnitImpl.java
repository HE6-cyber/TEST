package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDoctorPinDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 医生主页-优惠券信息构建
 *
 * @author pengdeman
 * @date 2021-04-15 11:31
 */
@Slf4j
@Component("discountCoupon")
public class DiscountCouponUnitImpl implements DoctorDetailServiceUnit {

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;

    @Override
    @JProfiler(jKey = "doctor_detail_frame_discountCoupon", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse,
                                      DoctorDetailModuleDTO doctorDetailParam, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            log.info("doctor_detail_frame_discountCoupon->doctorDetailParam:{}", JsonUtil.toJSONString(doctorDetailParam));

            if(getCouponDuccResult(doctorDetailParam.getChannel()) && Objects.nonNull(queryDoctorDetailParam.getPin())
                    && Objects.nonNull(doctorDetailParam.getComponentSkuList())){
                List<CouponForSkuDTO> couponForSkus = JsonUtil.parseArray(doctorDetailParam.getComponentSkuList().toJSONString(), CouponForSkuDTO.class);
                couponForSkus.forEach(couponForSku -> couponForSku.setPin(queryDoctorDetailParam.getPin()));

                log.info("doctor_detail_frame_discountCoupon->couponForSkus:{}", JsonUtil.toJSONString(couponForSkus));

                List<CouponDoctorPinVO> couponDoctorPinVos = doctorBaseInfoService.queryCouponsBySkus(couponForSkus);

                log.info("doctor_detail_frame_discountCoupon->couponDoctorPinVos:{}", JsonUtil.toJSONString(couponDoctorPinVos));

                List<CouponDoctorPinDTO> couponDoctorPinDtos = Lists.newArrayListWithCapacity(couponDoctorPinVos.size());
                couponDoctorPinVos.forEach(couponDoctorPinVO -> {
                    CouponDoctorPinDTO couponDoctorPinDto = new CouponDoctorPinDTO();
                    BeanUtils.copyProperties(couponDoctorPinVO, couponDoctorPinDto);
                    couponDoctorPinDtos.add(couponDoctorPinDto);
                });

                if (CollectionUtils.isNotEmpty(couponDoctorPinDtos)) {
                    doctorDetailResponse.setCouponDoctorPinDtos(couponDoctorPinDtos);
                }

            }
        } catch (Exception e) {
            log.error("doctor_detail_frame_discountCoupon->error:", e);
        }
    }

    /**
     * 优惠券降级配置 并且去除相关sku服务不涉及优惠券
     *
     * @param channel 渠道
     * @return 展示结果 false不展示, true展示
     */
    private boolean getCouponDuccResult(Integer channel) {
        Boolean config = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.COUPON_DEGRADATION_KEY, true);
        Boolean isChannel = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_COUPON_SKU_LIST,String.valueOf(channel));
        log.info("doctor_detail_frame_discountCoupon->getCouponDuccResult, config={}, isChannel={}", config, isChannel);
        return config && isChannel;
    }
}
