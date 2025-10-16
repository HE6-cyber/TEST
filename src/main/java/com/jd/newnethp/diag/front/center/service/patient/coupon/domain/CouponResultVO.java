package com.jd.newnethp.diag.front.center.service.patient.coupon.domain;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SimpleCouponInfoDTO;
import org.apache.commons.collections.CollectionUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 优惠券类
 * @author wangmeng247
 * @date 2019/11/25
 */
public class CouponResultVO implements Serializable {

    private static final long serialVersionUID = -3335398463481951976L;
    /**
     * 可用优惠券
     */
    private List<CouponInfoDTO> availableCoupons = new ArrayList<CouponInfoDTO>();

    /**
     * 不可用优惠券
     */
    private List<CouponInfoDTO> unavailableCoupons = new ArrayList<CouponInfoDTO>();

    /**
     * 已缓存的优惠券信息
     */
    private List<SimpleCouponInfoDTO> cacheCoupons = new ArrayList<SimpleCouponInfoDTO>();

    /**
     * 优惠券总抵扣
     */
    private BigDecimal couponDiscount;

    /**
     * 使用优惠券数量
     */
    private int couponUseNum;

    /**
     * 东券 抵扣
     */
    private BigDecimal dongCouponDiscount;

    /**
     * 使用东券数量
     */
    private int dongCouponUseNum;
    /**
     * 京券 抵扣
     */
    private BigDecimal jingCouponDiscount;
    /**
     * 使用京券数量
     */
    private int jingCouponUseNum;

    /**
     * 运费券抵扣
     */
    private BigDecimal freightCouponDiscount;

    /**
     * 使用运费券数量
     */
    private int freightCouponUseNum;

    /**
     * 优惠券ids
     */
    private String couponIds;

    /**
     * 实付金额
     */
    private BigDecimal orderSum;
    /**
     * 应付金额
     */
    private BigDecimal orderDueSum;

    public List<CouponInfoDTO> getAvailableCoupons() {
        return availableCoupons;
    }

    public void setAvailableCoupons(List<CouponInfoDTO> availableCoupons) {
        this.availableCoupons = availableCoupons;
    }

    public List<CouponInfoDTO> getUnavailableCoupons() {
        return unavailableCoupons;
    }

    public void setUnavailableCoupons(List<CouponInfoDTO> unavailableCoupons) {
        this.unavailableCoupons = unavailableCoupons;
    }

    public List<SimpleCouponInfoDTO> getCacheCoupons() {
        return cacheCoupons;
    }

    public void setCacheCoupons(List<SimpleCouponInfoDTO> cacheCoupons) {
        this.cacheCoupons = cacheCoupons;
    }

    public BigDecimal getCouponDiscount() {
        this.couponDiscount = this.getDongCouponDiscount().add(this.getFreightCouponDiscount()).add(this.getJingCouponDiscount());
        return couponDiscount;
    }

    public void setCouponDiscount(BigDecimal couponDiscount) {
        this.couponDiscount = couponDiscount;
    }

    public int getCouponUseNum() {
        this.couponUseNum = this.getDongCouponUseNum() + this.getJingCouponUseNum() + this.getFreightCouponUseNum();
        return couponUseNum;
    }

    public void setCouponUseNum(int couponUseNum) {
        this.couponUseNum = couponUseNum;
    }

    public BigDecimal getDongCouponDiscount() {
        this.dongCouponDiscount = BigDecimal.ZERO;
        if (CollectionUtils.isNotEmpty(cacheCoupons)) {
            for (SimpleCouponInfoDTO simpleRxCoupon : cacheCoupons) {
                if (simpleRxCoupon.getCouponType()==1) {
                    dongCouponDiscount = dongCouponDiscount.add(simpleRxCoupon.getDiscount());
                }
            }
        }
        return dongCouponDiscount;
    }

    public void setDongCouponDiscount(BigDecimal dongCouponDiscount) {
        this.dongCouponDiscount = dongCouponDiscount;
    }

    public int getDongCouponUseNum() {
        this.dongCouponUseNum = 0;
        if (CollectionUtils.isNotEmpty(availableCoupons)) {
            for (CouponInfoDTO couponInfoDTO : availableCoupons) {
                // 东券
                if (1 == couponInfoDTO.getCouponType()) {
                    if (couponInfoDTO.isSelected()) {
                        dongCouponUseNum++;
                    }
                }
            }
        }
        return dongCouponUseNum;
    }

    public void setDongCouponUseNum(int dongCouponUseNum) {
        this.dongCouponUseNum = dongCouponUseNum;
    }

    public BigDecimal getJingCouponDiscount() {
        this.jingCouponDiscount = BigDecimal.ZERO;
        if (CollectionUtils.isNotEmpty(cacheCoupons)) {
            for (SimpleCouponInfoDTO simpleRxCoupon : cacheCoupons) {
                if (simpleRxCoupon.getCouponType()==0) {
                    jingCouponDiscount = jingCouponDiscount.add(simpleRxCoupon.getDiscount());
                }
            }
        }
        return jingCouponDiscount;
    }

    public void setJingCouponDiscount(BigDecimal jingCouponDiscount) {
        this.jingCouponDiscount = jingCouponDiscount;
    }

    public int getJingCouponUseNum() {
        this.jingCouponUseNum = 0;
        if (CollectionUtils.isNotEmpty(availableCoupons)) {
            for (CouponInfoDTO coupon : availableCoupons) {
                // 京券
                if (0 == coupon.getCouponType()) {
                    if (coupon.isSelected()) {
                        jingCouponUseNum++;
                    }
                }
            }
        }
        return jingCouponUseNum;
    }

    public void setJingCouponUseNum(int jingCouponUseNum) {
        this.jingCouponUseNum = jingCouponUseNum;
    }

    public BigDecimal getFreightCouponDiscount() {
        this.freightCouponDiscount = BigDecimal.ZERO;
        if (CollectionUtils.isNotEmpty(cacheCoupons)) {
            // 运费券
            for (SimpleCouponInfoDTO simpleRxCoupon : cacheCoupons) {
                if (2 == simpleRxCoupon.getCouponType() && 2 == simpleRxCoupon.getCouponStyle()) {
                    freightCouponDiscount = freightCouponDiscount.add(simpleRxCoupon.getDiscount());
                }
            }
        }
        return freightCouponDiscount;
    }

    public void setFreightCouponDiscount(BigDecimal freightCouponDiscount) {
        this.freightCouponDiscount = freightCouponDiscount;
    }

    public int getFreightCouponUseNum() {
        this.freightCouponUseNum = 0;
        if (CollectionUtils.isNotEmpty(availableCoupons)) {
            for (CouponInfoDTO coupon : availableCoupons) {
                // 运费券
                if (2 == coupon.getCouponType() && 2 == coupon.getCouponStyle()) {
                    if (coupon.isSelected()) {
                        freightCouponUseNum++;
                    }
                }
            }
        }
        return freightCouponUseNum;
    }

    public void setFreightCouponUseNum(int freightCouponUseNum) {
        this.freightCouponUseNum = freightCouponUseNum;
    }

    public String getCouponIds() {
        this.couponIds = "";
        if (CollectionUtils.isNotEmpty(availableCoupons)) {
            for (CouponInfoDTO availableCoupon : availableCoupons) {
                if (availableCoupon.isSelected()) {
                    couponIds = availableCoupon.getId() + "," + couponIds;
                }
            }
        }
        return couponIds;
    }

    public void setCouponIds(String couponIds) {
        this.couponIds = couponIds;
    }

    public BigDecimal getOrderSum() {
        if (orderDueSum == null){
            orderDueSum = BigDecimal.ZERO;
        }
        orderSum = orderDueSum.subtract(getCouponDiscount());
        if (orderSum.compareTo(BigDecimal.ZERO) >0){
            return orderSum;
        }else{
            return BigDecimal.ZERO;
        }
    }

    public void setOrderSum(BigDecimal orderSum) {
        this.orderSum = orderSum;
    }

    public BigDecimal getOrderDueSum() {
        return orderDueSum;
    }

    public void setOrderDueSum(BigDecimal orderDueSum) {
        this.orderDueSum = orderDueSum;
    }

    /**
     * 是否小于原价
     * @return
     */
    public Boolean getLtDueSum(){
        return getOrderSum().compareTo(getOrderDueSum()) < 0;
    }
}
