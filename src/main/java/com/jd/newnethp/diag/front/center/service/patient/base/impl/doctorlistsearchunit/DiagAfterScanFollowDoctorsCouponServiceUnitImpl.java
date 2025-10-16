package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PriceDiscountsVolunteerDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto.DiagRelationDTO;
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
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 优惠券信息构建组件 ，用于医生列表服务
 * 诊后服务中心【去开药】【问医生】医生列表专用组件
 *
 * @author yangqijie
 * @date 2021-04-08 15:04
 */
@Slf4j
@Component("diagAfterScanFollowDoctorsCouponService")
public class DiagAfterScanFollowDoctorsCouponServiceUnitImpl implements DoctorListSearchServiceUnit {

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private NethpCouponExport nethpCouponExport;
    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;

    @Override
    @JProfiler(jKey = "doctor_list_frame_diagAfterScanFollowDoctorsCouponService_old", mState = {JProEnum.TP, JProEnum.FunctionError})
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
            Map<Long, DiagRelationDTO> doctorDiagRelationMap = (Map<Long, DiagRelationDTO>) doctorListSearchSuppor.getParamContext().get("doctorDiagRelationMap");
            if (doctorDiagRelationMap == null || doctorDiagRelationMap.size() <= 0) {
                log.info("DiagAfterScanFollowDoctorsCouponServiceUnitImpl->buildDoctorListInfo doctorDiagRelationMap结果为空");
                return;
            }
            log.info("doctorDiagRelationMap={}", JsonUtil.toJSONString(doctorDiagRelationMap));
            Set<Long> alreadyLinkedDoctorSet = this.alreadyLinkedDoctorSet(doctorListSearchSuppor.getPin(), doctorDiagRelationMap);
            if(CollectionUtils.isEmpty(alreadyLinkedDoctorSet)){
                log.info("DiagAfterScanFollowDoctorsCouponServiceUnitImpl->buildDoctorListInfo 报道关系为空,不进行后续处理");
                return;
            }

            Result<List<CouponDoctorPinVO>> couponResult = nethpCouponExport.queryCouponsBySkus(couponParam);
            if (Objects.nonNull(couponResult) && Objects.nonNull(couponResult.getCode())
                    && DefaultErrorCode.SUCCESS.getCode().equals(couponResult.getCode()) && Objects.nonNull(couponResult.getData())) {
                Set<Long> doctorIdSet = doctorListItemDtos.stream().map(item -> item.getDoctorId()).collect(Collectors.toSet());
                log.info("doctor_list_frame_diagAfterScanFollowDoctorsCouponService->doctorIdSet={}", JsonUtil.toJSONString(doctorIdSet));
                Map<Long, Set<Long>> userNotFindCouponByDoctorMap = doctorBaseInfoService.getUserNotFindCouponByDoctorList(doctorIdSet, doctorListSearchSuppor.getPin());

                doctorListItemDtos.forEach(doctorListItemDto -> {

                    //如果没有报道的不进行优惠券展示
                    if(!alreadyLinkedDoctorSet.contains(doctorListItemDto.getDoctorId())){
                        log.info("doctor_list_frame_diagAfterScanFollowDoctorsCouponService->alreadyLinkedDoctorSet return");
                        return;
                    }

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
                                coupons.removeIf(coupon -> coupon.getCouponKind() == 0);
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
    @JProfiler(jKey = "doctor_list_frame_diagAfterScanFollowDoctorsCouponService", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        try {
            log.info("DiagAfterScanFollowDoctorsCouponServiceUnitImpl componentExecute->doctorInfoMap={}", JsonUtil.toJSONString(doctorInfoMap));
            log.info("DiagAfterScanFollowDoctorsCouponServiceUnitImpl componentExecute->doctorListSearchSuppor={}", JsonUtil.toJSONString(doctorListSearchSuppor));
            log.info("DiagAfterScanFollowDoctorsCouponServiceUnitImpl componentExecute->doctorItemList={}", JsonUtil.toJSONString(doctorItemList));

            if (!getCouponDuccResult(doctorListSearchSuppor.getChannel())) {
                return;
            }

            List<CouponForSkuDTO> couponParam = this.getCouponForSkuParamNew(doctorInfoMap, doctorListSearchSuppor.getPin());
            if (CollectionUtils.isEmpty(couponParam)) {
                return;
            }
            Map<Long, DiagRelationDTO> doctorDiagRelationMap = (Map<Long, DiagRelationDTO>) doctorListSearchSuppor.getParamContext().get("doctorDiagRelationMap");
            if (doctorDiagRelationMap == null || doctorDiagRelationMap.size() <= 0) {
                log.info("DiagAfterScanFollowDoctorsCouponServiceUnitImpl->buildDoctorListInfo doctorDiagRelationMap结果为空");
                return;
            }
            log.info("doctorDiagRelationMap={}", JsonUtil.toJSONString(doctorDiagRelationMap));
            Set<Long> alreadyLinkedDoctorSet = this.alreadyLinkedDoctorSet(doctorListSearchSuppor.getPin(), doctorDiagRelationMap);
            if(CollectionUtils.isEmpty(alreadyLinkedDoctorSet)){
                log.info("DiagAfterScanFollowDoctorsCouponServiceUnitImpl->buildDoctorListInfo 报道关系为空,不进行后续处理");
                return;
            }

            Result<List<CouponDoctorPinVO>> couponResult = nethpCouponExport.queryCouponsBySkus(couponParam);
            if (Objects.nonNull(couponResult) && Objects.nonNull(couponResult.getCode())
                    && DefaultErrorCode.SUCCESS.getCode().equals(couponResult.getCode()) && Objects.nonNull(couponResult.getData())) {
                Set<Long> doctorIdSet = doctorItemList.stream().map(item -> item.getDoctorId()).collect(Collectors.toSet());
                log.info("doctor_list_frame_diagAfterScanFollowDoctorsCouponService->doctorIdSet={}", JsonUtil.toJSONString(doctorIdSet));
                Map<Long, Set<Long>> userNotFindCouponByDoctorMap = doctorBaseInfoService.getUserNotFindCouponByDoctorList(doctorIdSet, doctorListSearchSuppor.getPin());

                doctorItemList.forEach(doctorListItemDto -> {

                    //如果没有报道的不进行优惠券展示
                    if(!alreadyLinkedDoctorSet.contains(doctorListItemDto.getDoctorId())){
                        log.info("doctor_list_frame_diagAfterScanFollowDoctorsCouponService->alreadyLinkedDoctorSet return");
                        return;
                    }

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
                                // 去除全品类券
                                coupons.removeIf(coupon -> coupon.getCouponKind() == 0);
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

    private List<CouponForSkuDTO> getCouponForSkuParamNew(Map<Long, DoctorDetailInfoDTO> doctorInfoMap, String pin) {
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
        log.info("discountCouponServiceUnitImpl --> getCouponForSkuParamNew --> getCouponForSkuParam{}", JsonUtil.toJSONString(couponParam));
        return couponParam;
    }

    /**
     * 已经签到的医生集合
     * <p>
     * userPin 为空, 说明没有登录,可以返回所有医生数据
     * userPin 不为空, 已经登录,该接口只能返回和userPin相关的数据
     *
     * @param userPin
     * @param doctorDiagRelationMap
     * @return
     */
    private Set<Long> alreadyLinkedDoctorSet(String userPin, Map<Long, DiagRelationDTO> doctorDiagRelationMap) {
        Set<Long> alreadyLinkedDoctorSet = null;
        if (StringUtils.isBlank(userPin)) {
            alreadyLinkedDoctorSet = doctorDiagRelationMap.values().stream()
                    .filter(o -> DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(o.getDiagType()))
                    .map(DiagRelationDTO::getDoctorId)
                    .collect(Collectors.toSet());
        } else {
            alreadyLinkedDoctorSet = doctorDiagRelationMap.values().stream()
                    .filter(o -> org.apache.commons.lang3.StringUtils.equals(o.getUserPin(), userPin))
                    .filter(o -> DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(o.getDiagType()))
                    .map(DiagRelationDTO::getDoctorId)
                    .collect(Collectors.toSet());
        }
        log.info("DiagAfterScanFollowDoctorsCouponServiceUnitImpl->alreadyLinkedDoctorSet 获得已经关注的医生pin:{}", JsonUtil.toJSONString(alreadyLinkedDoctorSet));
        return alreadyLinkedDoctorSet;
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
