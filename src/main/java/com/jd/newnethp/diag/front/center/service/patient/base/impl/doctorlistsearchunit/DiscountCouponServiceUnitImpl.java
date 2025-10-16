package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PriceDiscountsVolunteerDiagDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponVO;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.NethpCouponExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 优惠券信息构建组件【第七层】
 *
 * @author pengdeman
 * @date 2021-04-08 15:04
 */
@Slf4j
@Component("floor7")
public class DiscountCouponServiceUnitImpl implements DoctorListSearchServiceUnit {

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private NethpCouponExport nethpCouponExport;
    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;
    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor7_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {
        try {
            if (!getCouponDuccResult(doctorListSearchSuppor.getChannel())) {
                return;
            }

            List<CouponForSkuDTO> couponParam = getCouponForSkuParam(doctorInfoDtoMap, doctorListSearchSuppor.getPin());
            if (CollectionUtils.isEmpty(couponParam)) {
                return;
            }

            Result<List<CouponDoctorPinVO>> couponResult = nethpCouponExport.queryCouponsBySkus(couponParam);
            log.info("doctor_list_frame_floor7->couponResult={}", JsonUtil.toJSONString(couponResult));
            if (Objects.nonNull(couponResult) && Objects.nonNull(couponResult.getCode())
                    && DefaultErrorCode.SUCCESS.getCode().equals(couponResult.getCode()) && Objects.nonNull(couponResult.getData())) {
                Set<Long> doctorIdSet = doctorListItemDtos.stream().map(item -> item.getDoctorId()).collect(Collectors.toSet());
                Map<Long, Set<Long>> userNotFindCouponByDoctorMap = doctorBaseInfoService.getUserNotFindCouponByDoctorList(doctorIdSet, doctorListSearchSuppor.getPin());

                doctorListItemDtos.forEach(doctorListItemDto -> {
                    DoctorInfoDTO doctorInfoDto = doctorInfoDtoMap.get(doctorListItemDto.getDoctorId());
                    if (Objects.nonNull(doctorInfoDto)) {
                        PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag = Objects.nonNull(doctorListItemDto.getPriceDiscountsVolunteerDiag()) ?
                                doctorListItemDto.getPriceDiscountsVolunteerDiag() : new PriceDiscountsVolunteerDiagDTO();
                        for (CouponDoctorPinVO couponVO : couponResult.getData()) {
                            List<CouponVO> coupons = couponVO.getCoupons();
                            if (CollectionUtils.isNotEmpty(coupons)) {
                                if(userNotFindCouponByDoctorMap != null && !userNotFindCouponByDoctorMap.isEmpty()) {
                                    Set<Long> doctorIdBatchIdSet = userNotFindCouponByDoctorMap.get(couponVO.getDoctorId());
                                    Iterator<CouponVO> iterator = coupons.iterator();
                                    while (iterator.hasNext()) {
                                        CouponVO coupon = iterator.next();
                                        if (doctorIdBatchIdSet.contains(coupon.getBatchId())) iterator.remove();
                                    }
                                }
                                // 去除全品类券
                                PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(doctorListSearchSuppor.getPin(), GrayscaleConstants.REMOVE_ALL_CATEGORIES_COUPON_AB, null, null);
                                if (!pageTouchstoneResult.getGrayscaleResultBool()) {
                                    coupons.removeIf(coupon -> coupon.getCouponKind() == 0);
                                }
                                if (doctorListItemDto.getDoctorId().equals(couponVO.getDoctorId()) && CollectionUtils.isNotEmpty(coupons)) {
                                    priceDiscountsVolunteerDiag.setDiscounts(true);
                                    doctorListItemDto.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
                                }
                            }
                        }
                    }
                });
            }
        } catch (Exception e) {
            log.error("DiscountCouponServiceUnitImpl -> buildDoctorListInfo -> error:", e);
        }
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_floor7", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        try {
            if (!getCouponDuccResult(doctorListSearchSuppor.getChannel())) {
                return;
            }

            List<CouponForSkuDTO> couponParam = this.getCouponForSkuParamNew(doctorInfoMap, doctorListSearchSuppor.getPin());
            if (CollectionUtils.isEmpty(couponParam)) {
                return;
            }
            Result<List<CouponDoctorPinVO>> couponResult = nethpCouponExport.queryCouponsBySkus(couponParam);
            log.info("doctor_list_frame_floor7->new couponResult={}", JsonUtil.toJSONString(couponResult));
            if (Objects.nonNull(couponResult) && Objects.nonNull(couponResult.getCode())
                    && DefaultErrorCode.SUCCESS.getCode().equals(couponResult.getCode()) && Objects.nonNull(couponResult.getData())) {
                // 组件优化
                Boolean logicSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "doctor_list_frame_floor7_switch", true);
                if (logicSwitch) {
                    for (DoctorListItemDTO item : doctorItemList) {
                        DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(item.getDoctorId());
                        if (Objects.isNull(doctorInfoDto)) {
                            continue;
                        }
                        PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag = Objects.nonNull(item.getPriceDiscountsVolunteerDiag()) ?
                                item.getPriceDiscountsVolunteerDiag() : new PriceDiscountsVolunteerDiagDTO();
                        for (CouponDoctorPinVO couponVO : couponResult.getData()) {
                            if (item.getDoctorId().equals(couponVO.getDoctorId()) && CollectionUtils.isNotEmpty(couponVO.getCoupons())) {
                                priceDiscountsVolunteerDiag.setDiscounts(true);
                                item.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
                            }
                        }
                    }
                } else {
                    Set<Long> doctorIdSet = doctorItemList.stream().map(item -> item.getDoctorId()).collect(Collectors.toSet());
                    Map<Long, Set<Long>> userNotFindCouponByDoctorMap = doctorBaseInfoService.getUserNotFindCouponByDoctorList(doctorIdSet, doctorListSearchSuppor.getPin());
                    doctorItemList.forEach(doctorListItemDto -> {
                        DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(doctorListItemDto.getDoctorId());
                        if (Objects.nonNull(doctorInfoDto)) {
                            PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag = Objects.nonNull(doctorListItemDto.getPriceDiscountsVolunteerDiag()) ?
                                    doctorListItemDto.getPriceDiscountsVolunteerDiag() : new PriceDiscountsVolunteerDiagDTO();
                            for (CouponDoctorPinVO couponVO : couponResult.getData()) {
                                List<CouponVO> coupons = couponVO.getCoupons();
                                if (CollectionUtils.isNotEmpty(coupons)) {
                                    if(userNotFindCouponByDoctorMap != null && !userNotFindCouponByDoctorMap.isEmpty()) {
                                        Set<Long> doctorIdBatchIdSet = userNotFindCouponByDoctorMap.get(couponVO.getDoctorId());
                                        Iterator<CouponVO> iterator = coupons.iterator();
                                        while (iterator.hasNext()) {
                                            CouponVO coupon = iterator.next();
                                            if (doctorIdBatchIdSet.contains(coupon.getBatchId())) iterator.remove();
                                        }
                                    }
                                    if (doctorListItemDto.getDoctorId().equals(couponVO.getDoctorId()) && CollectionUtils.isNotEmpty(coupons)) {
                                        priceDiscountsVolunteerDiag.setDiscounts(true);
                                        doctorListItemDto.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
                                    }
                                }
                            }
                        }
                    });
                }
            }
        } catch (Exception e) {
            log.error("DiscountCouponServiceUnitImpl -> buildDoctorListInfo -> error:", e);
        }
    }

    /**
     * 构造请求参数
     *
     * @param doctorInfoDtoMap 医生基础信息 Map<医生id, 医生信息>
     * @param pin pin码
     * @return 查询优惠券的参数
     */
    private List<CouponForSkuDTO> getCouponForSkuParamNew(Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap, String pin) {
        List<CouponForSkuDTO> couponParam = Lists.newArrayListWithCapacity(doctorInfoDtoMap.values().size());
        doctorInfoDtoMap.values().forEach(doctorInfoDto -> {
            CouponForSkuDTO couponForSkuDTO = new CouponForSkuDTO();
            List<Long> skus = new ArrayList<>();
            if (Objects.nonNull(doctorInfoDto.getDoctorServiceInfoList())) {
                doctorInfoDto.getDoctorServiceInfoList().forEach(doctorServiceInfoDto -> {
                    if (Objects.equals(8, doctorServiceInfoDto.getOnSellStatus()) && Objects.nonNull(doctorServiceInfoDto.getSkuId())) {
                        skus.add(doctorServiceInfoDto.getSkuId());
                    }
                });
                if (CollectionUtils.isNotEmpty(skus)) {
                    couponForSkuDTO.setDoctorId(doctorInfoDto.getDoctorId());
                    couponForSkuDTO.setPin(pin);
                    couponForSkuDTO.setSkus(skus);
                    couponParam.add(couponForSkuDTO);
                }
            }
        });
        log.info("discountCouponServiceUnitImpl --> buildDoctorListInfo --> getCouponForSkuParamNew{}", JsonUtil.toJSONString(couponParam));
        return couponParam;
    }

    /**
     * 构造请求参数
     *
     * @param doctorInfoDtoMap 医生基础信息 Map<医生id, 医生信息>
     * @param pin pin码
     * @return 查询优惠券的参数
     */
    private List<CouponForSkuDTO> getCouponForSkuParam(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, String pin) {
        List<CouponForSkuDTO> couponParam = Lists.newArrayListWithCapacity(doctorInfoDtoMap.values().size());
        doctorInfoDtoMap.values().forEach(doctorInfoDto -> {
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
        log.info("discountCouponServiceUnitImpl --> buildDoctorListInfo --> getCouponForSkuParam{}", JsonUtil.toJSONString(couponParam));
        return couponParam;
    }

    /**
     * 优惠券降级配置 并且去除相关sku服务不涉及优惠券
     *
     * @return 展示结果 false不展示, true展示
     */
    private Boolean getCouponDuccResult(Integer channel) {
        Boolean config = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.COUPON_DEGRADATION_KEY, true);
        Boolean isChannel = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_COUPON_SKU_LIST, String.valueOf(channel));
        return config && isChannel;
    }
}