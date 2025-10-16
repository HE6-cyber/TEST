package com.jd.newnethp.diag.front.center.service.patient.coupon.rpc;

import com.jd.coupon.client.domain.BatchBaseGetCouponParam;
import com.jd.coupon.client.domain.BatchFindRuleResult;
import com.jd.coupon.client.domain.BatchGetCouponResult;
import com.jd.coupon.soa.business.client.result.component.ComponentCanUseCouponResult;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.mycoupon.client.result.CouponGeneralListResult;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;

import java.util.List;

/**
 * 通用券列表服务
 *
 * @author pengdeman
 */
public interface CouponGeneralServiceRpc {

    /**
     * 通过券id查询券信息
     * 藏经阁：http://cjg.jd.com/web/method/16354?interface=com.jd.mycoupon.client.service.MyCouponGeneralService&name=getGeneralCouponByCouponId
     *
     * @param param 入参
     * @return 券信息
     */
    List<CouponGeneral> getGeneralCouponByCouponId(CouponGeneralParam param);


    /**
     * 通过userPin查询主站优惠券信息
     * 藏经阁：http://cjg.jd.com/web/method/10769?interface=com.jd.mycoupon.client.service.MyCouponGeneralService&name=getGeneralUsableCouponListByPage
     * @param userPin
     * @return
     */
    CouponGeneralListResult getGeneralUsableCouponListByPage(String userPin, Integer pageNo, Integer pageSize);

    /**
     * 根据优惠券putKey 批量获取优惠券活动所有信息
     * @param putKeyList
     * @return
     */
    BatchFindRuleResult findCouponRuleBatch(List<String> putKeyList);

    /**
     * 校验用户是否可以领取优惠卷
     * @param encryptedKey
     * @param ruleId
     * @param activeType
     * @param userPin
     * @return
     */
    Boolean validateGetCoupon(String encryptedKey, Long ruleId, String activeType, String userPin);

    /**
     * 领券接口：批量领取
     * @param pin
     * @param batchFindRuleResult  来自com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc#findCouponRuleBatch(java.util.List)
     * @return
     */
    BatchGetCouponResult batchGetCoupon(String pin,BatchFindRuleResult batchFindRuleResult);

    BatchGetCouponResult batchGetCoupon2(String pin, List<BatchBaseGetCouponParam> list);
    /**
     * 批量查询sku可用优惠券
     * @param pin
     * @param skuInfoVOList
     * @return
     */
    ComponentCanUseCouponResult findCanUseCoupons(String pin, List<ProductInfo> skuInfoVOList);

}
