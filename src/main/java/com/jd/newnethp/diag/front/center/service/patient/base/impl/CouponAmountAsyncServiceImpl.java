package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.TemplateSku;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.CouponPrice;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyAvailableServices;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuDTO;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Future;

@Slf4j
@Service
public class CouponAmountAsyncServiceImpl implements CouponAmountAsyncService {

    /**
     * 优惠券接口
     */
    @Autowired
    CouponInfoService couponInfoService;

    @Override
    @Async("doctorThreadPoolTaskExecutor")
    public Future<Boolean> queryCouponedAmount(Services services, String pin, Integer channel, String logId, boolean stripTrailingZeros) {

        log.info("coupon computed pin={} channel={}", pin, channel);
        if (Objects.isNull(services) || StringUtil.isBlank(pin) || Objects.isNull(channel)) {
            return new AsyncResult<>(true);
        }
        try {
            //优先展示义诊，有义诊时不展示折后价格
            if (services.getActivityRemainingNum() != null && services.getActivityRemainingNum() > 0) {
                return new AsyncResult<>(true);
            }
            //设置traceId
            MDC.put(SystemConstant.RX_LOGID, logId);

            CouponResultVO couponResultVO = this.getOrderSum(services.getSkuId(), pin, channel);
            BigDecimal orderSum = Objects.isNull(couponResultVO) ? null : couponResultVO.getOrderSum();
            log.info("CouponAmountAsyncServiceImpl->queryCouponedAmount,orderSum={},currentPrice={}", orderSum, services.getCurrentPrice());
            if (orderSum != null && BigDecimal.ZERO.compareTo(orderSum) != 0) {
                services.setCurrentPrice(this.processPrice(orderSum));
                services.setJdPrice(this.processPrice(couponResultVO.getOrderDueSum()));
            }
            return new AsyncResult<>(true);
        } catch (Exception e) {
            log.error("CouponAmountAsyncServiceImpl->queryCouponedAmount->计算券后价逻辑执行异常", e);
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
            MDC.remove(FrontConstant.PFTID_KEY);
        }
    }

    @Override
    @Async("pageDisplayThreadPoolTaskExecutor")
    public Future<Boolean> queryCouponedAmountSurvery(SurveyAvailableServices services, String pin, Integer channel, String logId) {
        log.info("queryCouponedAmountSurvery coupon computed pin={} channel={}", pin, channel);
        if (Objects.isNull(services) || StringUtil.isBlank(pin) || Objects.isNull(channel)) {
            return new AsyncResult<>(true);
        }
        try {
            //设置traceId
            MDC.put(SystemConstant.RX_LOGID, logId);

            CouponResultVO couponResultVO = this.getOrderSum(services.getSurveyTemplateDTO().getSkuId(), pin, channel);
            BigDecimal orderSum = Objects.isNull(couponResultVO) ? null : couponResultVO.getOrderSum();
            log.info("DoctorDetailAsyncServiceImpl->queryCouponedAmountSurvery,maxDiscountPrice={},currentPrice={}", orderSum, services.getCurrentPrice());
            if (orderSum != null && BigDecimal.ZERO.compareTo(orderSum) != 0) {
                services.setCurrentPrice(processPrice(orderSum));
                services.setJdPrice(this.processPrice(couponResultVO.getOrderDueSum()));
            }
            return new AsyncResult<>(true);
        } catch (Exception e) {
            log.error("随访计划计算优惠信息系  执行异常", e);
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
        }
    }

    /**
     * 价格四舍五入，并去掉小数点
     * @param price
     * @return
     */
    private String processPrice(BigDecimal price) {
        if (price == null) {
            return null;
        }
        if (price.equals(BigDecimal.ZERO)) {
            return "0";
        }
        if (new BigDecimal(price.intValue()).compareTo(price) == 0) {
            //是整数
            return price.setScale(0, BigDecimal.ROUND_HALF_UP).toString();
        } else {
            //包含小数
            return price.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        }
    }

    @Override
    @Async("pageDisplayThreadPoolTaskExecutor")
    public Future<Boolean> asyncRecommendUsableCoupons(SurveyPlanTemplateSkuDTO surveyPlanTemplateSkuDTO, String userPin, Integer channel, String logId, List<TemplateSku> templateSkuList) {
        log.info("DoctorDetailAsyncServiceImpl#asyncRecommendUsableCoupons -> surveyPlanTemplateSkuDTO={}, userPin={}, channel={}", JsonUtil.toJSONString(surveyPlanTemplateSkuDTO), userPin, channel);
        if (Objects.isNull(surveyPlanTemplateSkuDTO) || StringUtil.isBlank(userPin) || Objects.isNull(channel)) {
            return new AsyncResult<>(true);
        }
        try {
            // 设置traceId
            MDC.put(SystemConstant.RX_LOGID, logId);
            TemplateSku templateSku = new TemplateSku();
            BeanUtil.copyProperties(surveyPlanTemplateSkuDTO, templateSku);
            if (templateSku.getTotalUseCount() > 100000) {
                templateSku.setTotalUseCountDesc("10w+人正在参与");
            } else if (templateSku.getTotalUseCount() < 300) {
                templateSku.setTotalUseCountDesc("");
            } else {
                templateSku.setTotalUseCountDesc(templateSku.getTotalUseCount().toString() + "人正在参与");
            }
            CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
            couponRequestDTO.setSkuId(templateSku.getSkuId());
            couponRequestDTO.setUserPin(userPin);
            couponRequestDTO.setChannel(channel);
            CouponResultVO couponResultDTO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
            if (couponResultDTO != null) {
                if (couponResultDTO.getOrderDueSum() != null && couponResultDTO.getOrderSum() != null) {
                    templateSku.setSkuPrice(couponResultDTO.getOrderDueSum());
                    templateSku.setCouponPrice(couponResultDTO.getOrderSum());
                }
            } else {
                log.error("DoctorDetailAsyncServiceImpl#asyncRecommendUsableCoupons -> 优惠券信息获取失败");
                templateSku.setCouponPrice(surveyPlanTemplateSkuDTO.getSkuPrice());
            }
            templateSkuList.add(templateSku);
            return new AsyncResult<>(true);
        } catch (Exception e) {
            log.error("DoctorDetailAsyncServiceImpl#asyncRecommendUsableCoupons -> 执行异常", e);
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
        }
    }

    @Override
    @Async("pageDisplayThreadPoolTaskExecutor")
    public Future<Boolean> asyncCommonRecommendUsableCoupons(CouponPrice couponPrice, String userPin, Integer channel, String logId) {
        log.info("asyncCommonRecommendUsableCoupons coupon computed pin={} channel={}", userPin, channel);
        if (Objects.isNull(couponPrice) || StringUtil.isBlank(userPin) || Objects.isNull(channel)) {
            return new AsyncResult<>(true);
        }
        try {
            //设置traceId
            MDC.put(SystemConstant.RX_LOGID, logId);
            MDC.put(FrontConstant.PFTID_KEY, PfinderContext.getInstance().traceId());
            CouponResultVO couponResultVO = this.getOrderSum(couponPrice.getSkuId(), userPin, channel);
            BigDecimal orderSum = Objects.isNull(couponResultVO) ? null : couponResultVO.getOrderSum();
            log.info("DoctorDetailAsyncServiceImpl->asyncCommonRecommendUsableCoupons,currentPrice={}", orderSum);
            if (orderSum != null && BigDecimal.ZERO.compareTo(orderSum) != 0) {
                couponPrice.setCurrentPrice(processPrice(orderSum));
                couponPrice.setJdPrice(this.processPrice(couponResultVO.getOrderDueSum()));
            }
            return new AsyncResult<>(true);
        } catch (Exception e) {
            log.error("非医计算价格  执行异常", e);
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
        }
    }


    /**
     * 获取优惠后的实付金额
     * @return
     */
    private CouponResultVO getOrderSum(Long skuId, String userPin, Integer channel) {
        CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
        couponRequestDTO.setUserPin(userPin);
        couponRequestDTO.setSkuId(skuId);
        couponRequestDTO.setChannel(channel);
        CouponResultVO couponResultVO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
        log.info("coupon computed couponResultVO={}", JsonUtil.toJSONString(couponResultVO));
        return couponResultVO;
    }
}
