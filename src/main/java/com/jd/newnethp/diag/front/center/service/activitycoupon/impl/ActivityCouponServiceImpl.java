package com.jd.newnethp.diag.front.center.service.activitycoupon.impl;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.activitycoupon.ActivityCouponService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.kylin.api.pojo.CommonResponse;
import org.kylin.api.service.KylinDataService;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 活动优惠券业务实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class ActivityCouponServiceImpl implements ActivityCouponService {

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Autowired
    private KylinDataService kylinDataService;

    @Override
    public ActivityResultDTO executeMarketingActivity(String userPin, Integer activityType) {
        try {
            log.info("ActivityCouponServiceImpl->executeMarketingActivity->userPin={}, activityType={}", userPin, activityType);
            ActivityExecuteParam param = new ActivityExecuteParam();
            param.setUserPin(userPin);
            param.setActivityType(activityType);
            param.setClientIp(IpUtil.getInet4AddressNoException());
            ActivityResultDTO activityResult = deductionInfoRpc.executeMarketingActivity(param);
            log.info("ActivityCouponServiceImpl->executeMarketingActivity->activityResult={}", JsonUtil.toJSONString(activityResult));
            if (Objects.nonNull(activityResult) && Objects.equals("200", activityResult.getCode())) {
                return activityResult;
            }
        } catch (Exception e) {
            log.error("ActivityCouponServiceImpl->executeMarketingActivity->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_EXECUTE_MARKETING_ACTIVITY_ERROR, String.format("执行活动领券异常!!，logId=%s，userPin=%s，activityType=%s", MDC.get(SystemConstant.RX_LOGID), userPin, activityType));
        }
        return null;
    }

    @Override
    public List<ActivityAttendDetailDTO> getActivityAttendDetail(String userPin, Integer activityType, Long activityId, Long activityAttendId) {
        try {
            log.info("ActivityCouponServiceImpl->getActivityAttendDetail->userPin={}, activityType={}，activityId={}, activityAttendId={}", userPin, activityType, activityId, activityAttendId);
            ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
            param.setActivityType(activityType);
            param.setUserPin(userPin);
            param.setActivityId(activityId);
            param.setActivityAttendId(activityAttendId);
            List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(param);
            log.info("ActivityCouponServiceImpl->getActivityAttendDetail->activityAttendDetails={}", JsonUtil.toJSONString(activityAttendDetails));
            return activityAttendDetails;
        } catch (Exception e) {
            log.error("ActivityCouponServiceImpl->getActivityAttendDetail->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_GET_ACTIVITY_ATTEND_DETAIL_ERROR, String.format("查询参与活动详情异常!!，logId=%s，userPin=%s，activityType=%s，activityId=%s, activityAttendId=%s", MDC.get(SystemConstant.RX_LOGID), userPin, activityType, activityId, activityAttendId));
        }
        return null;
    }

    @Override
    public List<Map<String, Object>> getAlphaCoupon(Map<String, Object> param) {
        log.info("ActivityCouponServiceImpl -> getAlphaCoupon | param:{}", JSON.toJSONString(param));
        if (MapUtils.isEmpty(param)) {
            return null;
        }
        try {
            final CommonResponse data = kylinDataService.getData(param);
            log.info("ActivityCouponServiceImpl -> getAlphaCoupon | result:{}", JSON.toJSONString(data));
            if (Objects.nonNull(data) && Objects.equals(data.getResultCode(), 90)) {
                return data.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("ActivityCouponServiceImpl -> getAlphaCoupon | error", e);
        }
        return null;
    }
}
