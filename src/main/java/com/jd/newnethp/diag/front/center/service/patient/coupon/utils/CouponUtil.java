package com.jd.newnethp.diag.front.center.service.patient.coupon.utils;

import com.jd.couponservice.client.domain.coupon.DiscountItem;
import com.jd.couponservice.client.domain.coupon.component.CouponComponentResult;
import com.jd.couponservice.client.domain.coupon.component.CouponComponentResultWithPage;
import com.jd.couponservice.client.domain.coupon.component.CouponVOComponent;
import com.jd.couponservice.client.domain.coupon.component.SupportSkuInfo;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiscountItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SimpleCouponInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SelectCouponResult;
import org.slf4j.Logger;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 优惠券工具类
 * <p>
 *
 * @author wangmeng247
 * @date 2019/11/13
 */
public class CouponUtil {

    private static Logger logger = LogUtil.getLogger(CouponUtil.class);

    public static void translateRxCoupon(List<CouponVOComponent> couponVOs, List<CouponInfoDTO> couponInfoDTOList, DuccUtil duccUtil) {
        for (CouponVOComponent couponVO : couponVOs) {

            boolean have = false;
            for (CouponInfoDTO rxCoupon : couponInfoDTOList) {
                if (rxCoupon.getId().equals(couponVO.getId())) {
                    have = true;
                    break;
                }
            }

            if (!have) {
                CouponInfoDTO couponInfoDTO = new CouponInfoDTO();
                couponInfoDTO.setId(couponVO.getId());
                couponInfoDTO.setKey(couponVO.getKey());
                if (StringUtil.hasBlank(couponVO.getDiscount())){
                    couponInfoDTO.setDiscount(BigDecimal.ZERO);
                }else {
                    couponInfoDTO.setDiscount(new BigDecimal(couponVO.getDiscount()));
                }
                if (StringUtil.hasBlank(couponVO.getDiscount())){
                    couponInfoDTO.setQuota(BigDecimal.ZERO);
                }else {
                    couponInfoDTO.setQuota(new BigDecimal(couponVO.getQuota()));
                }
                couponInfoDTO.setBeginTimeString(dateToString8(couponVO.getBeginTime()));
                couponInfoDTO.setEndTimeString(dateToString8(couponVO.getEndTime()));
                couponInfoDTO.setCouponType(couponVO.getCouponType());
                couponInfoDTO.setCouponStyle(couponVO.getCouponStyle());
                couponInfoDTO.setCouponLimitType(couponVO.getCouponLimitType());
                couponInfoDTO.setCouponLimitInfo(couponVO.getCouponLimitInfo());
                couponInfoDTO.setCouponPlatform(couponVO.getCouponPlatform());
                couponInfoDTO.setPlatformDetail(couponVO.getPlatformDetail());
                couponInfoDTO.setPlatformDescription(couponVO.getPlatformDescription());
                couponInfoDTO.setDesc(couponVO.getDesc());
                couponInfoDTO.setSelected(couponVO.isSelected());
                couponInfoDTO.setReadOnly(couponVO.isReadOnly());
                couponInfoDTO.setState(couponVO.getState());
                if (StringUtil.hasBlank(couponVO.getCurUseDiscount())){
                    couponInfoDTO.setCurUseDiscount(BigDecimal.ZERO);
                }else {
                    couponInfoDTO.setCurUseDiscount(new BigDecimal(couponVO.getCurUseDiscount()));
                }
                // int类型券批次id字段已废弃，过度阶段新增开关，发现问题可重新予以赋值，默认为关闭不赋值
                if (duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "int_type_batch_id_using", false)) {
                    couponInfoDTO.setBatchId(couponVO.getBatchId());
                }
                // 使用新的批次id batchIdStr
                couponInfoDTO.setBatchIdStr(Objects.nonNull(couponVO.getBatchIdStr()) ? couponVO.getBatchIdStr() : String.valueOf(couponVO.getBatchId()));
                if (CollectionUtil.isNotEmpty(couponVO.getSupportSkuSet())) {
                    Set<Long> supportSkuSet = new HashSet<>(couponVO.getSupportSkuSet().size());
                    for (SupportSkuInfo supportSkuInfo : couponVO.getSupportSkuSet()){
                        Long skuId = Long.valueOf(supportSkuInfo.getSku());
                        supportSkuSet.add(skuId);
                    }
                    couponInfoDTO.setSupportSkuSet(supportSkuSet);
                }

                couponInfoDTO.setDongOverlapStr(couponVO.getDongOverlapStr());
                couponInfoDTO.setHighDiscount(couponVO.getHighDiscount());
                if (CollectionUtil.isNotEmpty(couponVO.getDiscountInfos())) {
                    List<DiscountItemDTO> rxDiscountItemList = new ArrayList<>(couponVO.getDiscountInfos().size());
                    for (DiscountItem discountItem : couponVO.getDiscountInfos()) {
                        DiscountItemDTO rxDiscountItem = new DiscountItemDTO();
                        rxDiscountItem.setDiscount(discountItem.getDiscount());
                        rxDiscountItem.setQuota(discountItem.getQuota());
                        rxDiscountItemList.add(rxDiscountItem);
                    }
                    couponInfoDTO.setDiscountInfos(rxDiscountItemList);
                }
                couponInfoDTO.setUserLabel(couponVO.getUserLabel());

                couponInfoDTOList.add(couponInfoDTO);
            }
        }
    }


    public static CouponResultVO translateCouponResultDTO(CouponComponentResultWithPage couponSopResultWithPage, DuccUtil duccUtil) {
        CouponResultVO rxCouponVO = new CouponResultVO();
        if (couponSopResultWithPage != null && couponSopResultWithPage.getSuccess()) {
            translateRxCoupon(couponSopResultWithPage.getAvailableCoupons(), rxCouponVO.getAvailableCoupons(), duccUtil);
            translateRxCoupon(couponSopResultWithPage.getUnavailableCoupons(), rxCouponVO.getUnavailableCoupons(), duccUtil);
        }
        return rxCouponVO;
    }

    public static SelectCouponResult translateSelectCouponResult(CouponComponentResult couponResult, DuccUtil duccUtil) {
        SelectCouponResult rxCouponResult = new SelectCouponResult();
        if (couponResult == null) {
            rxCouponResult.setSuccess(false);
            return rxCouponResult;
        }
        if (couponResult.getSuccess()) {
            translateRxCoupon(couponResult.getAvailableCoupons(), rxCouponResult.getCouponInfoDTOList(), duccUtil);
        }
        rxCouponResult.setSuccess(couponResult.getSuccess());
        rxCouponResult.setCode(String.valueOf(couponResult.getResultCode()));
        rxCouponResult.setMsg(couponResult.getErrorMsg());
        return rxCouponResult;
    }

    /**
     * 计算选定的当前优惠券，如果是京券与运费券，需要取小值
     */
    public static Map<String, BigDecimal> translateSelectedCoupon(Map<String, SimpleCouponInfoDTO> cachedCoupons
            , CouponInfoDTO couponInfo, Map<Long, BigDecimal> skuAfterPromotionPrice) {

        Map<String, BigDecimal> retMap = new LinkedHashMap<>();

        if (cachedCoupons != null && !cachedCoupons.isEmpty()) {
            for (String couponId : cachedCoupons.keySet()) {
                retMap.put(couponId, cachedCoupons.get(couponId).getDiscount());
            }
        }

        //没有选定的优惠券信息，不处理传入的缓存已选中信息
        if (couponInfo == null || couponInfo.getId() == null || couponInfo.getDiscount() == null) {
            return retMap;
        }

        if (couponInfo.getCouponType() == 0) {
            //京券  计算优惠券可以使用的sku,所有金额加起来的 金额 是否超过京券金额，  最终取小值作为本张优惠券使用金额
            Set<Long> skuSet = couponInfo.getSupportSkuSet();
            BigDecimal bigPrice = BigDecimal.ZERO;
            for (Long skuId : skuSet) {
                BigDecimal realPrice = skuAfterPromotionPrice.get(skuId);
                if (realPrice != null) {
                    bigPrice = bigPrice.add(realPrice);
                }
            }
            BigDecimal cachedPrice = BigDecimal.ZERO;
            if (cachedCoupons != null && !cachedCoupons.isEmpty()) {
                for (String couponId : cachedCoupons.keySet()) {
                    if (cachedCoupons.get(couponId).getCouponType() == 0) {
                        cachedPrice = cachedPrice.add(cachedCoupons.get(couponId).getDiscount());
                    }
                }
            }
            bigPrice = bigPrice.subtract(cachedPrice);
            //如果京券所有的商品的总额大于京券面额就用取京券面额的值，
            // 反之用商品总额，京券有浪费
            BigDecimal minCouponDiscount = min(bigPrice, couponInfo.getDiscount());
            retMap.put(couponInfo.getId(), minCouponDiscount);
        } else if (couponInfo.getCouponType() == 1) {
            //东券  计算优惠券可以使用的sku,所有金额加起来的 金额 是否超过京券金额，  最终取小值作为本张优惠券使用金额
            Set<Long> skuSet = couponInfo.getSupportSkuSet();
            BigDecimal bigPrice = BigDecimal.ZERO;
            for (Long skuId : skuSet) {
                BigDecimal realPrice = skuAfterPromotionPrice.get(skuId);
                if (realPrice != null) {
                    bigPrice = bigPrice.add(realPrice);
                }
            }
            BigDecimal cachedPrice = BigDecimal.ZERO;
            if (cachedCoupons != null && !cachedCoupons.isEmpty()) {
                for (String couponId : cachedCoupons.keySet()) {
                    if (cachedCoupons.get(couponId).getCouponType() == 1) {
                        cachedPrice = cachedPrice.add(cachedCoupons.get(couponId).getDiscount());
                    }
                }
            }

            //如果京券所有的商品的总额大于京券面额就用取京券面额的值，
            // 反之用商品总额，京券有浪费
            BigDecimal minCouponDiscount = min(bigPrice, couponInfo.getDiscount());
            retMap.put(couponInfo.getId(), minCouponDiscount);
        } else if (couponInfo.getCouponType() == 2 && couponInfo.getCouponStyle() == 2) {
            //暂不处理 运费券

        }

        if (retMap.get(couponInfo.getId()) != null) {
            //同步到缓存中去
            cachedCoupons.put(couponInfo.getId(), new SimpleCouponInfoDTO().setId(couponInfo.getId()).setCouponType(couponInfo.getCouponType())
            .setCouponStyle(couponInfo.getCouponStyle()).setSupportSkuSet(couponInfo.getSupportSkuSet()).setDiscount(retMap.get(couponInfo.getId())));
        }
        return retMap;
    }


    private static String dateToString8(Date date) {
        String dateString = "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            dateString = sdf.format(date);
        } catch (RuntimeException e) {
            return sdf.format(Calendar.getInstance().getTime());
        }
        return dateString;
    }

    private static BigDecimal min(BigDecimal a, BigDecimal b) {
        if (a.compareTo(b) >= 0) {
            return b;
        } else {
            return a;
        }
    }
}
