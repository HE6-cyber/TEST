package com.jd.newnethp.diag.front.center.service.patient.activity.rpc;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.inventory.export.dto.*;
import com.jd.medicine.inventory.export.param.*;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 获取医生参与活动rpc服务
 *
 * @author dupenglun
 * @date 2020-11-12 16:53
 */
public interface DeductionInfoRpc {

    /**
     * 批量获取医生活动信息
     * @param param
     * @return
     */
    List<ActivitySkuInfoDTO> getDoctorActivityInfoList(DoctorActivityInfoParam param);

    /**
     * 查询医带患活动
     * @param param
     * @return
     */
    CouponActivityInfoDTO getCouponActivity(CouponActivityParam param);

    /**
     * 查询活动
     * @param activityQueryParam
     * @return
     */
    List<ActivityInfoDTO> getActivityByType(ActivityQueryParam activityQueryParam);

    /**
     * 执行活动
     * @param activityExecuteParam
     * @return
     */
    Boolean executeActivity(ActivityExecuteParam activityExecuteParam);

    /**
     * 执行活动
     * @param activityExecuteParam
     * @return
     */
    ActivityResultDTO executeMarketingActivity(ActivityExecuteParam activityExecuteParam);

    /**
     * 查询营销活动 执行明细
     * @param activityAttendDetailQueryParam
     * @return
     */
    List<ActivityAttendDetailDTO> getActivityAttendDetail(ActivityAttendDetailQueryParam activityAttendDetailQueryParam);

    /**
     * 查询营销活动 执行明细 通过活动类型集合
     * @param activityAttendDetailQueryParam
     * @return
     */
    LinkedHashMap<Integer,List<ActivityAttendDetailDTO>> getActivityAttendDetailByActivityTypeList(ActivityAttendDetailQueryParam activityAttendDetailQueryParam);

    /**
     * 获取对应周期天数
     * @param activityTypeQueryParam
     * @return
     */
    ActivityTypeDTO getActivityType(ActivityTypeQueryParam activityTypeQueryParam);

    /**
     * 查询活动维度下患者已领取券信息集合
     * @param param
     * @return
     */
    Pagination<ActivityServiceDetailDTO> getReceivedCouponListByPage(ActivityAttendDetailQueryParam param);

    /**
     * 通过活动id查询服务信息
     * @param param
     * @return
     */
    ActivityCouponInfoDTO queryActivityServiceInfo(ActivityQueryParam param);

    /**
     * 通过活动id、订单id、参与id查询活动服务信息
     * @param param
     * @return
     */
    ActivityServiceDetailDTO queryActivityServiceInfo(ActivityAttendDetailQueryParam param);

    /**
     * 根据活动ID查询活动优惠详情的接口（虚拟的）
     * @param couponActivityParam
     * @return
     */
    FictitiousActivityDTO queryActivityDetailByActivityId(com.jd.newnethp.diag.front.center.export.dto.param.CouponActivityParam couponActivityParam);

    /**
     * 通过活动类型id集合、用户pin查询用户固定天数内所有已领取到的优惠券(不判断可用状态)
     * @param param
     * @return
     */
    List<CouponInfoDTO> getReceivedCouponListByActivity(ActivityAttendDetailQueryParam param);

    /**
     * 领取优惠权益
     * @param activityExecuteParam
     * @return
     */
    ActivityResultDTO receiveVirtualCoupon(ActivityExecuteParam activityExecuteParam);


    List<CouponRightDTO> queryCouponRights(CouponRightQueryParam param);

    /**
     * 查询优惠权益详情
     * @param queryParam
     */
    CouponRightDTO queryCouponRightDetail(CouponRightQueryParam queryParam);
}
