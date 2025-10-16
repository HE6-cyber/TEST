package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit.vega;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PriceDiscountsVolunteerDiagDTO;
import com.jd.newnethp.diag.front.center.service.rpc.coupon.NethpCouponExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生列表优惠券组件
 * @author pengdeman
 */
public class DoctorListCouponScript extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private NethpCouponExportRpc nethpCouponExportRpc;

    @Override
    public Object run(Binding binding) {
        List<DoctorListItemDTO> doctorItemList = null;
        if (Objects.nonNull(binding.getVariable("doctorItemList"))) {
            doctorItemList = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
            logger.info("DoctorListCouponScript doctorItemList = {}", JsonUtil.toJSONString(doctorItemList));
        }
        if (CollectionUtil.isEmpty(doctorItemList)) {
            return null;
        }

        DoctorListSearchSupportDTO doctorListSearchSuppor = null;
        if (Objects.nonNull(binding.getVariable("doctorListSearchSuppor"))) {
            doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
            logger.info("DoctorListCouponScript doctorListSearchSuppor = {}", JsonUtil.toJSONString(doctorListSearchSuppor));
        }

        Map<Long, DoctorDetailInfoDTO> doctorInfoMap = null;
        if (Objects.nonNull(binding.getVariable("doctorInfoMap"))) {
            doctorInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("doctorInfoMap");
            logger.info("DoctorListCouponScript doctorInfoMap = {}", JsonUtil.toJSONString(doctorInfoMap));
        }
        if (Objects.isNull(doctorInfoMap)) {
            return null;
        }

        if (!this.shiledCouponByChannel(doctorListSearchSuppor.getChannel())) {
            logger.info("DoctorListCouponScript channel={} shiled coupon", doctorListSearchSuppor.getChannel());
            return null;
        }

        List<CouponForSkuDTO> couponParam = this.getCouponForSkuParam(doctorInfoMap, doctorListSearchSuppor.getPin());
        if (CollectionUtils.isEmpty(couponParam)) {
            return null;
        }
        List<CouponDoctorPinVO> couponResult = nethpCouponExportRpc.queryCouponsBySkus("doctorListComponent", couponParam);
        logger.info("DoctorListCouponScript->couponResult={}", JsonUtil.toJSONString(couponResult));
        if (CollectionUtil.isNotEmpty(couponResult)) {
            List<Long> couponDoctorIds = couponResult.stream().map(CouponDoctorPinVO::getDoctorId).collect(Collectors.toList());
            for (DoctorListItemDTO item : doctorItemList) {
                DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(item.getDoctorId());
                if (Objects.isNull(doctorInfoDto)) {
                    continue;
                }
                PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag = Objects.nonNull(item.getPriceDiscountsVolunteerDiag()) ?
                        item.getPriceDiscountsVolunteerDiag() : new PriceDiscountsVolunteerDiagDTO();
                if (couponDoctorIds.contains(item.getDoctorId())) {
                    priceDiscountsVolunteerDiag.setDiscounts(true);
                    item.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
                    logger.info("DoctorListCouponScript->用户pin【{}】访问的医生列表中，医生【{}】存在可使用的优惠券！", doctorListSearchSuppor.getPin(), item.getDoctorId());
                }
            }
        }
        return null;
    }

    private List<CouponForSkuDTO> getCouponForSkuParam(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, String pin) {
        List<CouponForSkuDTO> couponParam = Lists.newArrayListWithCapacity(doctorInfoMap.values().size());
        doctorInfoMap.values().forEach(doctorInfoDto -> {
            CouponForSkuDTO couponForSkuDTO = new CouponForSkuDTO();
            List<Long> skus = new ArrayList<>();
            if (Objects.nonNull(doctorInfoDto.getDoctorServiceInfoList())) {
                doctorInfoDto.getDoctorServiceInfoList().forEach(doctorServiceInfoDto -> {
                    if (Objects.nonNull(doctorServiceInfoDto.getSkuId())) {
                        skus.add(doctorServiceInfoDto.getSkuId());
                    }
                });
                couponForSkuDTO.setDoctorId(doctorInfoDto.getDoctorId());
                couponForSkuDTO.setPin(pin);
                couponForSkuDTO.setSkus(skus);
                couponParam.add(couponForSkuDTO);
            }
        });
        logger.info("DoctorListCouponScript getCouponForSkuParam={}", JsonUtil.toJSONString(couponParam));
        return couponParam;
    }

    private boolean shiledCouponByChannel(Integer channel) {
        return duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_COUPON_SKU_LIST, String.valueOf(channel));
    }
}
