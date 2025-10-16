package com.jd.newnethp.diag.front.center.service.patient.coupon.service;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponOperationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponCacheInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuCouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.DiagSumDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.GetNethpOrderSumParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDoctorPinDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponTemplateVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;

import java.util.List;
import java.util.Map;

/**
 * @author wangmeng247
 * @date 2019/11/13 14:26:17
 */
public interface CouponInfoService {

    /**
     * 获取优惠券列表
     * @param couponRequestDTO
     * @return
     */
    CouponResultVO getCouponsList(CouponRequestDTO couponRequestDTO);

    /**
     * 智能选券
     * @param couponRequestDTO
     * @return
     */
    CouponResultVO recommendUsableCoupons(CouponRequestDTO couponRequestDTO);

    /**
     * 选中优惠券
     * @param couponRequestDTO
     * @return
     */
    CouponResultVO selectCoupon(CouponRequestDTO couponRequestDTO);

    /**
     * 反选中优惠券
     * @param couponRequestDTO
     * @return
     */
    CouponResultVO unSelectCoupon(CouponRequestDTO couponRequestDTO);

    /**
     * 清空优惠券缓存信息,失败默认会重试一次
     * @param couponRequestDTO
     */
    void flushCache(CouponRequestDTO couponRequestDTO);

    /**
     * 获取缓存中数据
     * @param couponRequestDTO
     * @return
     */
    CouponCacheInfoDTO getCouponCache(CouponRequestDTO couponRequestDTO);

    /**
     * 优惠券打标签
     *
     * @param userPin
     * @param skuCouponDTO
     * @return
     */
    void setCouponTag(String userPin, SkuCouponDTO skuCouponDTO);

    /**
     * 通天塔查询展示的新人活动优惠券
     * 带自动发券逻辑
     *
     * @param userPin 用户pin
     * @param tenantType 租户类型
     * @return 新人券展示结果
     */
    List<CouponTemplateVO> queryNewUserCouponShow(String userPin, String tenantType);

    /**
     * 查询新人活动优惠券列表（只返回领取成功的券）
     *
     * @param userPin 用户pin
     * @param tenantType 租户类型
     * @return
     */
    List<CouponTemplateDTO> queryNewUserCouponList(String userPin, String tenantType);

    /**
     * 查询新人活动优惠券列表（只返回领取成功的券）
     *
     * @param userPin 用户pin
     * @param tenantType 租户类型
     * @return
     */
    List<CouponTemplateDTO> queryUsedNewUserCouponList(String userPin, String tenantType);

    /**
     * 判断新人活动优惠券是否在有效期
     *
     * @param userPin 用户pin
     * @param tenantType 租户code
     * @return 判断结果
     */
    Boolean judgeNewUserCouponValidity(String userPin, String tenantType);

    /**
     * 根据活动类型和用户PIN获取券的有效期和券使用状态信息
     * @param userPin
     * @param activityAttendDetails
     * @param result
     * @return
     */
    Map<Long, Map<String, Object>> filterCouponByStatus(List<ActivityAttendDetailDTO> activityAttendDetails, Map<Long, Map<String, Object>> result, String userPin);

    /**
     * 查询优惠券的使用状态并返回 couponId: 优惠券状态的集合
     * @param activityAttendDetails
     * @param result
     * @return
     */
    Map<String, Map<String, Object>> filterCouponStatusByCouponIds(List<ActivityAttendDetailDTO> activityAttendDetails,Map<String, Map<String, Object>> result,String userPin);

    /**
     * 返回首页新人优惠券倒计时
     * 以天-小时为单位
     * 不足24小时的，直接展示小时为单位，截掉分钟
     * 不足1小时，展示 倒计时 不足1小时
     *
     * @param userPin
     * @param tenantType
     * @return
     */
    String queryNewUserCouponCountDown(String userPin, String tenantType);

    /**
     * 获取新人优惠券试金石灰度结果
     *
     * @param userPin 用户pin
     * @return 灰度结果
     */
    Boolean getNewUserCouponAbResult(String userPin);

    /**
     * 获取新人优惠券最大过期时间
     *
     * @param userPin 用户pin
     * @return 最大过期时间
     */
    Long getNewUserCouponMaxUsableTime(String userPin);

    /**
     * 判断是否可以发新人优惠券
     *
     * @param userPin 用户pin
     * @return 判断结果
     */
    Boolean judgeSendCoupon(String userPin);

    /**
     * 报道医生医生、轮次数量
     * @param userPin
     * @return
     */
    DoctorRoundDTO queryDoctorRoundNum(String userPin);

    /**
     * 患者优惠券列表
     * @param userPin
     * @return
     */
    PatientCouponDTO queryPatientCoupon(String userPin, Integer type);

    /**
     * 京豆及折算金额
     * @param userPin
     * @return
     */
    JingBeanDTO getJingBean(String userPin);

    /**
     * 医生列表页灰度
     *
     * @param userPin 用户pin
     * @return 灰度结果
     */
    Boolean serviceRecommendAbResult(String userPin);

    /**
     * 根据活动类型集合进行依次领券，领到一张就结束，并且返回当前id下面的第一个券
     * 此处用于预问诊券，要求此活动下只有一张券
     *
     * 【预问诊灌券专用，不是通用接口】
     *
     * @param activityTypeList 需要领取的活动类型集合
     * @param userPin  用户pin
     * @return
     */
    FillCouponDetailDTO autoFillCouponByActivityType(List<JSONObject> activityTypeList, String userPin);

    /**
     * 诊前ai识别
     *
     * @param userPin 用户pin
     * @return 灰度结果
     */
    PageTouchstoneResult diagBeforeAi(String userPin);

    /**
     * 预提单页面查询优惠券列表
     *
     * @param userPin 用户pin
     * @param channel 渠道
     * @param skuId skuId
     * @param tenantId 租户id 京东互联网-JD8888
     * @return 券信息
     */
    CouponOperationDTO queryCouponList(String userPin, Integer channel, Long skuId, String tenantId);

    /**
     * 选中优惠券
     * @param couponRequestDTO
     * @return
     */
    CouponOperationDTO chooseCoupon(CouponRequestDTO couponRequestDTO, Map request);

    /**
     * 反选中优惠券
     * @param couponRequestDTO
     * @return
     */
    CouponOperationDTO cancelCoupon(CouponRequestDTO couponRequestDTO, Map request);

    /**
     * 构建plus权益兑换券
     *
     * @param couponRequest
     * @return
     */
    com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO buildPlusExchangeCouponInfo(CouponRequestDTO couponRequest);

    /**
     * 查询plus权益兑换卡
     * 可兑换的权益卡，进行兑换，
     * @param couponRequestDTO
     * @return
     */
    CouponOperationDTO queryJdPlusBetReCard(CouponRequestDTO couponRequestDTO, Map request);

    /**
     * 查询问诊金额
     *
     * @param param 用户pin channel 渠道 skuId skuId skuNum sku数量
     * @return 获取问诊金额
     */
    DiagSumDTO getNethpOrderSum(GetNethpOrderSumParam param);
    /**
     * 查询用户所有可用优惠券
     * @param userPin
     * @return
     */
    List<PatientCouponDataDTO> getUserAllUsableCoupons(String userPin);


    /**
     * 查询sku已有的和可领取的优惠券信息
     *
     * @param couponForSkus
     * @return
     */
    List<CouponDoctorPinDTO> queryCanUseCouponsBySkus(List<CouponForSkuDTO> couponForSkus, List<Integer> activityTypeList,String tenantId);


}
