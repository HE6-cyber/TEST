package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.CouponActivityTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 查询新人优惠券信息
 * 目前用作判断是否有新人券，后期可扩展返回新人优惠券信息
 *
 * @author pengdeman
 */
@Slf4j
@Service("pageSupportNewUserCouponInit")
public class PageSupportNewUserCouponInitServiceImpl implements PageSupportInitData {

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "PageSupportInitData-pageSupportNewUserCouponInit", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void initData(PageSupportContext pageSupportContext) {
        log.info("PageSupportNewUserCouponInitServiceImpl->initData->start={}", System.currentTimeMillis());
        pageSupportContext.put(PageSupportConstant.HAVE_NEW_USER_COUPON, false);
        if (Objects.isNull(pageSupportContext.getUserPin())) {
            log.info("PageSupportNewUserCouponInitServiceImpl->initData->userPin is null");
            return;
        }
        String userPin = pageSupportContext.getUserPin();
        // 查询活动优惠券领取详情
        ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
        param.setActivityType(CouponActivityTypeEnum.NEW_USER.getActivityType());
        param.setUserPin(userPin);
        List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
        if (CollectionUtil.isEmpty(activityAttendDetails)){
            log.info("PageSupportNewUserCouponInitServiceImpl->initData->activityAttendDetails is null");
            return;
        }

        List<Map<String, Object>> couponInfos = Lists.newArrayListWithCapacity(activityAttendDetails.size());
        // 过滤出发送成功的优惠券
        activityAttendDetails.stream().filter(activityAttendDetail -> (Objects.nonNull(activityAttendDetail.getResultCode())
                && "999".equals(activityAttendDetail.getResultCode()) && CollectionUtil.isNotEmpty(activityAttendDetail.getResultData())))
                .forEach(activityAttendDetail -> couponInfos.addAll(activityAttendDetail.getResultData()));

        // 判断券是否在展示周期（可用券的最大截止时间）
        Long maxUsableTime = (Long) couponInfos.stream().filter(Objects::nonNull).max(Comparator.comparing(m -> (Long) m.get("endTime"))).map(m -> m.get("endTime")).orElse(0);
        log.info("PageSupportNewUserCouponInitServiceImpl->initData->maxUsableTime={}, currentTime={}", maxUsableTime, System.currentTimeMillis());
        pageSupportContext.put(PageSupportConstant.HAVE_NEW_USER_COUPON, maxUsableTime >= System.currentTimeMillis());
    }
}
