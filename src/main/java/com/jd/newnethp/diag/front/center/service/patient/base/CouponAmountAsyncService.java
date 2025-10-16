package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.TemplateSku;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.CouponPrice;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyAvailableServices;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuDTO;

import java.util.List;
import java.util.concurrent.Future;

public interface CouponAmountAsyncService {

    /**
     * 组装医生详情sku计算优惠券后相关业务数据
     * @param services
     * @param pin
     * @param channel
     * @return
     */
    Future<Boolean> queryCouponedAmount(Services services, String pin, Integer channel, String logId, boolean stripTrailingZeros);

    /**
     * 组装医生详情sku计算优惠券后相关业务数据
     * @param services
     * @param pin
     * @param channel
     * @return
     */
    Future<Boolean> queryCouponedAmountSurvery(SurveyAvailableServices services, String pin, Integer channel, String logId);

    /**
     * 随访计划更多推荐计算最优券后价
     * @param surveyPlanTemplateSkuDTO
     * @param templateSkuList
     * @return
     */
    Future<Boolean> asyncRecommendUsableCoupons(SurveyPlanTemplateSkuDTO surveyPlanTemplateSkuDTO, String userPin, Integer channel, String logId, List<TemplateSku> templateSkuList);


    /**
     * 非医计算券后价
     * @return
     */
    Future<Boolean> asyncCommonRecommendUsableCoupons(CouponPrice couponPrice, String userPin, Integer channel, String logId);

}
