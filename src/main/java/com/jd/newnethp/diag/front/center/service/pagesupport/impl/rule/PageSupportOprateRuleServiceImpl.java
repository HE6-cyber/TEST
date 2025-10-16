package com.jd.newnethp.diag.front.center.service.pagesupport.impl.rule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportComponentRule;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 判断新人券是否过期
 *
 * @author zhaobaolin1
 * @date 2021-11-02 10:22 上午
 **/
@Service("pageSupportOprateRule")
public class PageSupportOprateRuleServiceImpl implements PageSupportComponentRule {

    private static Logger logger = LogUtil.getLogger(PageSupportOprateRuleServiceImpl.class);

    @Autowired
    private CouponInfoService couponInfoService;

    @Override
    public boolean check(PageSupportContext pageSupportContext, String componentId) {
        Long maxUsableTime = couponInfoService.getNewUserCouponMaxUsableTime(pageSupportContext.getUserPin());
        Long currentTime = System.currentTimeMillis();
        logger.info("PageSupportOprateRuleServiceImpl->check->maxUsableTime={}, currentTime={}", maxUsableTime, currentTime);
        return maxUsableTime >= currentTime;
    }
}