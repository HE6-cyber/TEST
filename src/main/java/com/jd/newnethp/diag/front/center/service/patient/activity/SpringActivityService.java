package com.jd.newnethp.diag.front.center.service.patient.activity;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.BlessingDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.springwish.SpringWishActivityDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.springwish.UserActivityDoctorDataDTO;

import java.util.List;

/**
 * 春节送祝福活动接口
 *
 * @author liujiangshan1
 * @date 2022-01-18 10:35
 */
public interface SpringActivityService {

    /**
     * 查询春节活动信息
     * @param userPin
     * @return
     */
    SpringWishActivityDTO getActivityInfo(String userPin);

    /**
     * 获取用户-医生信息
     * @param userPin
     * @return
     */
    UserActivityDoctorDataDTO getUserActivityData(String userPin);


    /**
     * 获取用户祝福对应的 id
     * @param userPin
     * @param doctorPinList
     * @return
     */
    List<Long> filterUserDiagData(String userPin,List<String> doctorPinList);

    /**
     * 根据祝福语内容,获取祝福语id
     * @param wishId
     * @return
     */
    String getWishContentById(Integer wishId);

    /**
     * 医师节获取活动
     * @param userPin
     * @return
     */
    ActivityItemDTO getActivity(String userPin);

    /**
     * 医师节祝福语
     * @param userPin
     * @return
     */
    BlessingDTO getBlessing(String userPin);

    /**
     * 发送活动祝福语
     * @param userPin
     * @param blessingId
     * @param diagIdList
     * @return
     */
    Boolean sendActivityWish(String userPin,Integer blessingId,Long operateType,List<Long> diagIdList);

    /**
     * 发活动券
     * @param userPin
     * @param operateType
     * @return
     */
    Boolean sendActivityCoupon(String userPin,Long operateType);

    /**
     * 医师节发送公众号提醒
     * @param fileName
     * @return
     */
    Boolean sendActivityRemind(String fileName);

    Boolean delCatch(String key);

}
