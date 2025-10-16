package com.jd.newnethp.diag.front.center.service.patient.coupon.rpc;

import com.jd.couponservice.client.domain.coupon.PageCondition;
import com.jd.couponservice.client.domain.param.TradeQueryParam;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.CouponClient;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.CouponRequestDto;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxCouponDto;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.SimpleRxCouponDto;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SelectCouponResult;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.TaskUserRewardsQueryParam;

import java.util.List;

/**
 * @author wangmeng247
 * @date 2019/11/13 16:14:45
 */
public interface CouponRpc {

    /**
     * 实物pop调优惠券需要改参数，联系chennilin
     * 查询优惠券列表
     * @param tradeQueryParam
     * @param pageCondition
     * @return
     */
    CouponResultVO findAllCoupons(TradeQueryParam tradeQueryParam, PageCondition pageCondition, SkuInfoVO skuInfoVO);

    /**
     * 智能选券
     * @param tradeQueryParam
     * @param pageCondition
     * @return
     */
    SelectCouponResult recommendUsableCoupons(TradeQueryParam tradeQueryParam, PageCondition pageCondition, SkuInfoVO skuInfoVO);

    /**
     * 查询优惠券
     *
     * @param id
     * @param tradeQueryParam
     * @return
     */
    CouponInfoDTO findCouponsByIds4MainTrade(String id, TradeQueryParam tradeQueryParam, SkuInfoVO skuInfoVO);

    /**
     * 检查是否可以选中
     * @param tradeQueryParam
     * @return
     */
    SelectCouponResult checkOrderSelectedCoupons(TradeQueryParam tradeQueryParam, SkuInfoVO skuInfoVO);

    /**
     * 随访优惠券
     * @param param
     * @return
     */
    List<SurveyTaskRewardDTO> queryUserTaskRewards(TaskUserRewardsQueryParam param);

    /**
     * 推荐可用优惠券
     *
     * @param couponRequestDto 请求参数
     * @param userPin 用户pin
     * @param channel 渠道
     * @return 券信息
     */
    RxCouponDto recommendUsableCoupons(CouponRequestDto couponRequestDto, String userPin, Integer channel);

    /**
     * 选中 优惠券信息
     *
     * @param couponRequestDto 优惠券参数
     * @return 优惠券列表
     */
    RxCouponDto chooseCoupon(CouponRequestDto couponRequestDto, CouponClient couponClient);

    /**
     * 取消选中
     *
     * @param couponRequestDto 优惠券参数
     * @return 优惠券列表
     */
    RxCouponDto cancelCoupon(CouponRequestDto couponRequestDto, CouponClient couponClient);

    /**
     * 获取优惠金额
     *
     * @param pin 用户pin
     * @param channel 渠道
     * @return 优惠金额信息
     */
    List<SimpleRxCouponDto> getCouponCache(String pin, Integer channel);
}
