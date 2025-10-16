package com.jd.newnethp.diag.front.center.service.patient.rights;

import com.jd.newnethp.diag.front.center.common.domain.UserReceiveBO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FollowUpCouponDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveNewUserRightDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveRightResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveUserRightDTO;
import com.jd.newnethp.diag.front.center.service.patient.rights.param.ReceiveNewUserRightsParam;
import com.jd.newnethp.diag.front.center.service.patient.rights.param.ReceiveUserRightsParam;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 权益服务
 *
 * @author dupenglun
 * @date 2022-03-11 16:58
 */
public interface RightsService {

    /**
     * 场景：医生主页展示优惠卷
     * 查询主站所有展示优惠卷，但是其中一部分卷需要指定条件展示，在运营端配置条件
     * 比如定向人群才展示
     * 技术方案：查询主站，再查询优惠卷条件进行过滤, 把不能展示给用户的排除掉，只能做排除方式
     * 定向人群包括：
     * ①诊后患者：有已完成的诊后管理订单的患者
     * ②诊后患者-非新：有已完成诊后管理订单的患者,且产生过以下类型问诊单的患者
     * ③诊后患者-新：有已完成诊后管理订单的患者,且未产生过以下类型问诊单的患者
     */
    Set<Long> getUserNotFindActivityCoupon(String userPin, String doctorPin, Long doctorId, Map<Integer, Set<Long>> batchIdSet);

    /**
     * 查询诊后所有活动的优惠卷
     * @return
     */
    Map<Integer, Set<Long>> getActivityCoupon();

    /**
     * 领取用户权益
     *
     * @param userRightsParam userRightsParam
     * @return {@link Boolean} 是否领取成功
     */
    ReceiveRightResultDTO receiveUserRights(ReceiveUserRightsParam userRightsParam);

    /**
     * 是否已经领取过权益，以及对应的券信息
     *
     * @param userPin 用户PIN
     * @return {@link Boolean}
     */
    ReceiveUserRightDTO receivedRightsHistory(String userPin);

    /**
     * 查询是否是新人
     * @param userPin
     * @return
     */
    UserReceiveBO queryUserReceiveBo(String userPin);

    /**
     * 标记新人活动优惠券领券+发送消息
     *
     * @param userPin 用户pin
     */
    void markNewUserCouponAndSendMsg(String userPin);

    /**
     * 首页领取新人优惠券
     *
     * @param receiveNewUserRightsParam 入参
     * @return 领取信息
     */
    ReceiveNewUserRightDTO homeReceiveNewUserCoupon(ReceiveNewUserRightsParam receiveNewUserRightsParam);

    /**
     * 勿调用 手动强制领取新人优惠券
     *
     * @param receiveNewUserRightsParam 入参
     * @return 领取信息
     */
    ReceiveNewUserRightDTO mustHomeReceiveNewUserCoupon(ReceiveNewUserRightsParam receiveNewUserRightsParam);

    /**
     * 首页领取新人优惠券 增加弹窗判断
     * @param popFlag 是否判断弹窗
     * @param receiveNewUserRightsParam 入参
     * @return 领取信息
     */
    ReceiveNewUserRightDTO homeReceiveNewUserCoupon(ReceiveNewUserRightsParam receiveNewUserRightsParam,boolean popFlag);

    /**
     * 根据活动查询领取的优惠券
     *
     * @param userPin 用户PIN
     * @return {@link Boolean}
     */
    List<FollowUpCouponDTO> getCouponByActivityType(String userPin, Integer activityType);
}
