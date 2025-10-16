package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 随访商详页-优惠券信息
 *
 * @author wufeifan5
 * @date 2022-09-21 15:23
 */
@Slf4j
@Service("surveySkuDetailCouponInit")
public class SurveySkuDetailCouponInit implements PageDisplayInitData {

    @Autowired
    public CouponInfoService couponInfoService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        log.info("SurveySkuDetailCouponInit#initData -> start");
        Map<String, Object> paramMap = pageDisplayContext.getContextParam();
        Object skuId = paramMap.get(SurveyPlanSkuConstants.KEYWORD_SKUID);
        if (Objects.isNull(skuId) || StringUtils.isEmpty(pageDisplayContext.getUserPin())) {
            log.info("SurveySkuDetailCouponInit#initData -> skuId or userPin is null, return");
            return ;
        }
        CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
        couponRequestDTO.setSkuId(Long.valueOf(skuId.toString()));
        couponRequestDTO.setUserPin(pageDisplayContext.getUserPin());
        couponRequestDTO.setChannel((Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_CHANNEL));
        CouponResultVO couponResultDTO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
        if (Objects.isNull(couponResultDTO)) {
            return;
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_COUPON, couponResultDTO);
        log.info("SurveySkuDetailCouponInit#initData -> end coupon:{}", JsonUtil.toJSONString(couponResultDTO));
    }

}