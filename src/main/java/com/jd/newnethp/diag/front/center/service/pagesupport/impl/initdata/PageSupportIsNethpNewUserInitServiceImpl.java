package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author lizhenxing17
 * @Description: 判断互医新人，将原有pageSupportIsNewUserInit，
 * 与pageSupportOprateRule判断新人进行融合
 * @date 2022/11/1 11:15
 */
@Service("pageSupportIsNethpNewUserInit")
public class PageSupportIsNethpNewUserInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(PageSupportIsNethpNewUserInitServiceImpl.class);

    @Autowired
    private OrderRightsExportRpc orderRightsExportRpc;

    @Autowired
    private CouponInfoService couponInfoService;


    @Override
    public void initData(PageSupportContext pageSupportContext) {
        String userPin = pageSupportContext.getUserPin();
        Boolean newUser = orderRightsExportRpc.isNewUser(userPin);
        // 是新人则直接返回
        if(newUser){
            logger.info("PageSupportIsNethpNewUserInitServiceImpl->initData-> is new user");
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_NEW_USER, true);
        } else {
            // 如果不是新人，则判断用户领取的新人优惠券是否过期，未过期也算新人
            Long maxUsableTime = couponInfoService.getNewUserCouponMaxUsableTime(userPin);
            Long currentTime = System.currentTimeMillis();
            logger.info("PageSupportIsNethpNewUserInitServiceImpl->initData->maxUsableTime={}, currentTime={}", maxUsableTime, currentTime);
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_NEW_USER, maxUsableTime >= currentTime);
        }
    }
}
