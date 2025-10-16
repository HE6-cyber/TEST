package com.jd.newnethp.diag.front.center.service.patient.coupon.utils;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponOperationDTO;
import com.jd.newnethp.diag.front.center.export.dto.coupon.DiscountItemDTO;
import com.jd.newnethp.diag.front.center.export.dto.coupon.SimpleRxCouponDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.RxCouponDto;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.RxCouponInfoDto;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.RxDiscountItemDto;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.SimpleRxCouponDto;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * @Author zhangqi1011
 * @Date 2022/12/15 21:59
 * @PackageName:com.jd.newnethp.diag.front.center.service.patient.coupon.utils
 * @ClassName: CouponOperationUtil
 * @Description: 券对象转换
 * @Version 1.0
 */
public class CouponOperationUtil {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(CouponOperationUtil.class);

    /**
     * TODO 由于患者中心接口反参的时候调用外部接口后，直接使用 BeanUtil.copyProperties(dto, rxCouponDto);然后反出去的。
     * 导致遍历的时候不认为是患者中心反参这个对象。需要患者中心改下一下反参赋值。
     *
     * @param data
     * @return
     */
    public static CouponOperationDTO buildRxCouponDto(RxCouponDto data) {
        CouponOperationDTO rxCouponDto = new CouponOperationDTO();
        rxCouponDto.setAvailableCoupons(buildAvailableCoupons(data.getAvailableCoupons()));
        logger.info("CouponOperationUtil -> buildRxCouponDto, AvailableCoupons ==============");
        rxCouponDto.setUnavailableCoupons(buildAvailableCoupons(data.getUnavailableCoupons()));
        rxCouponDto.setCacheCoupons(buildCacheCoupons(data.getCacheCoupons()));
        rxCouponDto.setCouponDiscount(data.getCouponDiscount());
        rxCouponDto.setCouponUseNum(data.getCouponUseNum());
        rxCouponDto.setDongCouponDiscount(data.getDongCouponDiscount());
        rxCouponDto.setDongCouponUseNum(data.getDongCouponUseNum());
        rxCouponDto.setJingCouponUseNum(data.getJingCouponUseNum());
        rxCouponDto.setFreightCouponDiscount(data.getFreightCouponDiscount());
        rxCouponDto.setFreightCouponUseNum(data.getFreightCouponUseNum());
        rxCouponDto.setCouponIds(data.getCouponIds());
        return rxCouponDto;
    }

    private static List<SimpleRxCouponDTO> buildCacheCoupons(List<SimpleRxCouponDto> cacheCoupons) {
        List<SimpleRxCouponDTO > simpleCouponInfoDTOlist = Lists.newArrayList();
        if (CollectionUtils.isEmpty(cacheCoupons)) {
            return simpleCouponInfoDTOlist;
        }
        for (SimpleRxCouponDto simpleRxCouponDto : cacheCoupons) {
            SimpleRxCouponDTO  simpleCouponInfoDTO = new SimpleRxCouponDTO ();
            BeanUtil.copyProperties(simpleRxCouponDto, simpleCouponInfoDTO);
            simpleCouponInfoDTOlist.add(simpleCouponInfoDTO);
        }
        return simpleCouponInfoDTOlist;
    }


    private static List<CouponInfoDTO> buildAvailableCoupons(List<RxCouponInfoDto> availableCoupons) {
        List<CouponInfoDTO> couponInfoDTOlist = Lists.newArrayList();
        if (CollectionUtils.isEmpty(availableCoupons)) {
            return couponInfoDTOlist;
        }
        for (RxCouponInfoDto rxCouponInfoDto : availableCoupons) {
            couponInfoDTOlist.add(convertFromRxCouponInfoDto(rxCouponInfoDto));
        }
        return couponInfoDTOlist;
    }

    private static CouponInfoDTO convertFromRxCouponInfoDto(RxCouponInfoDto rxCouponInfoDto) {
        CouponInfoDTO couponInfoDTO = new CouponInfoDTO();
        couponInfoDTO.setId(rxCouponInfoDto.getId());
        couponInfoDTO.setKey(rxCouponInfoDto.getKey());
        couponInfoDTO.setBatchId(rxCouponInfoDto.getBatchId());
        couponInfoDTO.setVenderId(rxCouponInfoDto.getVenderId());
        couponInfoDTO.setCouponType(rxCouponInfoDto.getCouponType());
        couponInfoDTO.setCouponStyle(rxCouponInfoDto.getCouponStyle());
        couponInfoDTO.setDiscount(rxCouponInfoDto.getDiscount());
        couponInfoDTO.setQuota(rxCouponInfoDto.getQuota());
        couponInfoDTO.setPin(rxCouponInfoDto.getPin());
        couponInfoDTO.setBeginTime(rxCouponInfoDto.getBeginTime());
        couponInfoDTO.setBeginTimeString(rxCouponInfoDto.getBeginTimeString());
        couponInfoDTO.setEndTime(rxCouponInfoDto.getEndTime());
        couponInfoDTO.setEndTimeString(rxCouponInfoDto.getEndTimeString());
        couponInfoDTO.setState(rxCouponInfoDto.getState());
        couponInfoDTO.setCouponLimitType(rxCouponInfoDto.getCouponLimitType());
        couponInfoDTO.setCouponLimitInfo(rxCouponInfoDto.getCouponLimitInfo());
        couponInfoDTO.setUseTime(rxCouponInfoDto.getUseTime());
        couponInfoDTO.setOrderId(rxCouponInfoDto.getOrderId());
        couponInfoDTO.setDepartment(rxCouponInfoDto.getDepartment());
        couponInfoDTO.setDeductType(rxCouponInfoDto.getDeductType());
        couponInfoDTO.setDesc(rxCouponInfoDto.getDesc());
        couponInfoDTO.setCouponPlatform(rxCouponInfoDto.getCouponPlatform());
        couponInfoDTO.setPlatformDetail(rxCouponInfoDto.getPlatformDetail());
        couponInfoDTO.setCouponAreaType(rxCouponInfoDto.getCouponAreaType());
        couponInfoDTO.setPlatformDescription(rxCouponInfoDto.getPlatformDescription());
        couponInfoDTO.setCouponAreaDesc(rxCouponInfoDto.getCouponAreaDesc());
        couponInfoDTO.setShopId(rxCouponInfoDto.getShopId());
        couponInfoDTO.setSupportSkuSet(rxCouponInfoDto.getSupportSkuSet());
        couponInfoDTO.setErrorMessage(rxCouponInfoDto.getErrorMessage());
        couponInfoDTO.setCreateTime(rxCouponInfoDto.getCreateTime());
        couponInfoDTO.setCurUseDiscount(rxCouponInfoDto.getCurUseDiscount());
        couponInfoDTO.setReadOnly(rxCouponInfoDto.isReadOnly());
        couponInfoDTO.setSelected(rxCouponInfoDto.isSelected());
        couponInfoDTO.setOrderNode(rxCouponInfoDto.getOrderNode());
        couponInfoDTO.setAllowOverlap(rxCouponInfoDto.getAllowOverlap());
        couponInfoDTO.setFreightSkus(rxCouponInfoDto.getFreightSkus());
        couponInfoDTO.setDongOverlap(rxCouponInfoDto.getDongOverlap());
        couponInfoDTO.setDongOverlapStr(rxCouponInfoDto.getDongOverlapStr());
        couponInfoDTO.setHighDiscount(rxCouponInfoDto.getHighDiscount());
        couponInfoDTO.setDiscountInfos(buildDiscountInfos(rxCouponInfoDto.getDiscountInfos()));
        couponInfoDTO.setOrgType(rxCouponInfoDto.getOrgType());
        couponInfoDTO.setCouponTag(rxCouponInfoDto.getCouponTag());
        couponInfoDTO.setUserLable(rxCouponInfoDto.getUserLable());
        return couponInfoDTO;
    }

    private static List<DiscountItemDTO> buildDiscountInfos(List<RxDiscountItemDto> discountInfos) {
        List<com.jd.newnethp.diag.front.center.export.dto.coupon.DiscountItemDTO> couponInfoDTOlist = Lists.newArrayList();
        if (CollectionUtils.isEmpty(discountInfos)) {
            return couponInfoDTOlist;
        }
        for (RxDiscountItemDto rxDiscountItemDto :discountInfos) {
            couponInfoDTOlist.add(convertFromRxDiscountItemDto(rxDiscountItemDto));
        }
        return couponInfoDTOlist;
    }

    private static DiscountItemDTO convertFromRxDiscountItemDto(RxDiscountItemDto rxDiscountItemDto) {
        DiscountItemDTO discountItemDTO = new DiscountItemDTO();
        discountItemDTO.setDiscount(rxDiscountItemDto.getDiscount());
        discountItemDTO.setQuota(rxDiscountItemDto.getQuota());
        return discountItemDTO;
    }

    /**
     * @param dto
     * @return
     */
    public static CouponOperationDTO buildCouponOperationDTO(com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxCouponDto dto, DuccUtil duccUtil) {
        CouponOperationDTO couponOperationDTO = new CouponOperationDTO();
        couponOperationDTO.setAvailableCoupons(buildCoupons(dto.getAvailableCoupons(), duccUtil));
        couponOperationDTO.setUnavailableCoupons(buildCoupons(dto.getUnavailableCoupons(), duccUtil));
        couponOperationDTO.setCacheCoupons(buildCacheCouponList(dto.getCacheCoupons()));
        couponOperationDTO.setCouponDiscount(dto.getCouponDiscount());
        couponOperationDTO.setCouponUseNum(dto.getCouponUseNum());
        couponOperationDTO.setDongCouponDiscount(dto.getDongCouponDiscount());
        couponOperationDTO.setDongCouponUseNum(dto.getDongCouponUseNum());
        couponOperationDTO.setJingCouponUseNum(dto.getJingCouponUseNum());
        couponOperationDTO.setFreightCouponDiscount(dto.getFreightCouponDiscount());
        couponOperationDTO.setFreightCouponUseNum(dto.getFreightCouponUseNum());
        couponOperationDTO.setCouponIds(dto.getCouponIds());
        return couponOperationDTO;
    }

    private static List<SimpleRxCouponDTO> buildCacheCouponList(List<com.jd.medicine.b2c.commoncenter.export.domain.coupon.SimpleRxCouponDto> cacheCoupons) {
        List<SimpleRxCouponDTO> simpleRxCouponDTOlist = Lists.newArrayList();
        if (CollectionUtils.isEmpty(cacheCoupons)) {
            return simpleRxCouponDTOlist;
        }
        for (com.jd.medicine.b2c.commoncenter.export.domain.coupon.SimpleRxCouponDto simpleRxCouponDto :cacheCoupons) {
        	simpleRxCouponDTOlist.add(convertFromSimpleRxCouponDto(simpleRxCouponDto));
        }
        return simpleRxCouponDTOlist;
    }

    private static SimpleRxCouponDTO convertFromSimpleRxCouponDto(com.jd.medicine.b2c.commoncenter.export.domain.coupon.SimpleRxCouponDto simpleRxCouponDto) {
        SimpleRxCouponDTO simpleRxCouponDTO = new SimpleRxCouponDTO();
        simpleRxCouponDTO.setId(simpleRxCouponDto.getId());
        simpleRxCouponDTO.setCouponType(simpleRxCouponDto.getCouponType());
        simpleRxCouponDTO.setCouponStyle(simpleRxCouponDto.getCouponStyle());
        simpleRxCouponDTO.setDiscount(simpleRxCouponDto.getDiscount());
        simpleRxCouponDTO.setSupportSkuSet(simpleRxCouponDto.getSupportSkuSet());
        return simpleRxCouponDTO;
    }

    private static List<CouponInfoDTO> buildCoupons(List<com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxCouponInfoDto> availableCoupons, DuccUtil duccUtil) {
        List<CouponInfoDTO> couponInfoDTOlist = Lists.newArrayList();
        if (CollectionUtils.isEmpty(availableCoupons)) {
            return couponInfoDTOlist;
        }

        for (com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxCouponInfoDto rxCouponInfoDto :availableCoupons) {
        	couponInfoDTOlist.add(convertRxCouponInfoDto(rxCouponInfoDto, duccUtil));
        }
        return couponInfoDTOlist;


    }

    private static CouponInfoDTO convertRxCouponInfoDto(com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxCouponInfoDto rxCouponInfoDto, DuccUtil duccUtil) {
        CouponInfoDTO couponInfoDTO = new CouponInfoDTO();
        couponInfoDTO.setId(rxCouponInfoDto.getId());
        couponInfoDTO.setKey(rxCouponInfoDto.getKey());

        // int类型券批次id字段已废弃，过度阶段新增开关，发现问题可重新予以赋值，默认为关闭不赋值
        if (duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "int_type_batch_id_using", false)) {
            couponInfoDTO.setBatchId(rxCouponInfoDto.getBatchId());
        }
        // 使用新的批次id batchIdStr TODO 待升级包版本，先使用老字段
        couponInfoDTO.setBatchIdStr(String.valueOf(rxCouponInfoDto.getBatchId()));

        couponInfoDTO.setVenderId(rxCouponInfoDto.getVenderId());
        couponInfoDTO.setCouponType(rxCouponInfoDto.getCouponType());
        couponInfoDTO.setCouponStyle(rxCouponInfoDto.getCouponStyle());
        couponInfoDTO.setDiscount(rxCouponInfoDto.getDiscount());
        couponInfoDTO.setQuota(rxCouponInfoDto.getQuota());
        couponInfoDTO.setPin(rxCouponInfoDto.getPin());
        couponInfoDTO.setBeginTime(rxCouponInfoDto.getBeginTime());
        couponInfoDTO.setBeginTimeString(rxCouponInfoDto.getBeginTimeString());
        couponInfoDTO.setEndTime(rxCouponInfoDto.getEndTime());
        couponInfoDTO.setEndTimeString(rxCouponInfoDto.getEndTimeString());
        couponInfoDTO.setState(rxCouponInfoDto.getState());
        couponInfoDTO.setCouponLimitType(rxCouponInfoDto.getCouponLimitType());
        couponInfoDTO.setCouponLimitInfo(rxCouponInfoDto.getCouponLimitInfo());
        couponInfoDTO.setUseTime(rxCouponInfoDto.getUseTime());
        couponInfoDTO.setOrderId(rxCouponInfoDto.getOrderId());
        couponInfoDTO.setDepartment(rxCouponInfoDto.getDepartment());
        couponInfoDTO.setDeductType(rxCouponInfoDto.getDeductType());
        couponInfoDTO.setDesc(rxCouponInfoDto.getDesc());
        couponInfoDTO.setCouponPlatform(rxCouponInfoDto.getCouponPlatform());
        couponInfoDTO.setPlatformDetail(rxCouponInfoDto.getPlatformDetail());
        couponInfoDTO.setCouponAreaType(rxCouponInfoDto.getCouponAreaType());
        couponInfoDTO.setPlatformDescription(rxCouponInfoDto.getPlatformDescription());
        couponInfoDTO.setCouponAreaDesc(rxCouponInfoDto.getCouponAreaDesc());
        couponInfoDTO.setShopId(rxCouponInfoDto.getShopId());
        couponInfoDTO.setSupportSkuSet(rxCouponInfoDto.getSupportSkuSet());
        couponInfoDTO.setErrorMessage(rxCouponInfoDto.getErrorMessage());
        couponInfoDTO.setCreateTime(rxCouponInfoDto.getCreateTime());
        couponInfoDTO.setCurUseDiscount(rxCouponInfoDto.getCurUseDiscount());
        couponInfoDTO.setReadOnly(rxCouponInfoDto.isReadOnly());
        couponInfoDTO.setSelected(rxCouponInfoDto.isSelected());
        couponInfoDTO.setOrderNode(rxCouponInfoDto.getOrderNode());
        couponInfoDTO.setAllowOverlap(rxCouponInfoDto.getAllowOverlap());
        couponInfoDTO.setFreightSkus(rxCouponInfoDto.getFreightSkus());
        couponInfoDTO.setDongOverlap(rxCouponInfoDto.getDongOverlap());
        couponInfoDTO.setDongOverlapStr(rxCouponInfoDto.getDongOverlapStr());
        couponInfoDTO.setHighDiscount(rxCouponInfoDto.getHighDiscount());
        couponInfoDTO.setDiscountInfos(buildDiscounts(rxCouponInfoDto.getDiscountInfos()));
        couponInfoDTO.setOrgType(rxCouponInfoDto.getOrgType());
        couponInfoDTO.setUserLable(rxCouponInfoDto.getUserLable());
        return couponInfoDTO;
    }

    private static List<DiscountItemDTO> buildDiscounts(List<com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxDiscountItemDto> discountInfos) {
        List<DiscountItemDTO> discountItemDTOlist = Lists.newArrayList();
        if (CollectionUtils.isEmpty(discountInfos)) {
            return discountItemDTOlist;
        }

        for (com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxDiscountItemDto rxDiscountItemDto :discountInfos) {
        	discountItemDTOlist.add(convertRxDiscountItemDto(rxDiscountItemDto));
        }
        return discountItemDTOlist;

    }

    private static DiscountItemDTO convertRxDiscountItemDto(com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxDiscountItemDto rxDiscountItemDto) {
        DiscountItemDTO discountItemDTO = new DiscountItemDTO();
        discountItemDTO.setDiscount(rxDiscountItemDto.getDiscount());
        discountItemDTO.setQuota(rxDiscountItemDto.getQuota());
        return discountItemDTO;
    }
}
