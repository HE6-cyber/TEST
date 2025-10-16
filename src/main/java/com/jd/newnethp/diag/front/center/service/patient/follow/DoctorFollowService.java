package com.jd.newnethp.diag.front.center.service.patient.follow;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorFollowDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorFollowResultDTO;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowQueryDTO;

import java.util.List;

/**
 * 医生关注服务
 *
 * @author yinqikuo
 * @date 2020-08-14 11:08
 */
public interface DoctorFollowService {
    /**
     * 关注
     *
     * @param doctorFollowDTO
     * @return
     */
    Boolean follow(com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO);


    /**
     * 取消关注
     *
     * @param doctorFollowDTO
     * @return
     */
    Boolean unfollow(com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO);

    /**
     * 获取当前用户已关注医生列表
     *
     * @param doctorFollowQueryDTO
     * @return
     */
    List<DoctorFollowDTO> getFollowListByUserPin(DoctorFollowQueryDTO doctorFollowQueryDTO);

    /**
     * 获取当前用户已关注医生列表
     * 返回了总数
     * @param doctorFollowQueryDTO
     * @return
     */
    Pagination getFollowListByUserPinWithTotalNumber(DoctorFollowQueryDTO doctorFollowQueryDTO);

    /**
     * 统计用户关注医生数量
     *
     * @param doctorFollowQueryDTO
     * @return
     */
    int countDoctorFollow(DoctorFollowQueryDTO doctorFollowQueryDTO);

    /**
     * 关注医生返回关注信息
     * @param doctorFollowDTO
     * @return
     */
    DoctorFollowResultDTO followWithResult(com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO);

    /**
     * 查询患者是否关注过医生
     * @param doctorFollowDTO
     * @return
     */
    DoctorFollowResultDTO isFirstFollowDoctor(
            com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO);

    /**
     * 查询是否已经关注
     * @param doctorFollowDTO
     * @return
     */
    Boolean isFollowed(com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO);

    /**
     * 获取医生关注患者列表
     *
     * @param doctorFollowQueryDTO
     * @return
     */
    Pagination<DoctorFollowDTO> getDoctorFollowUserList(DoctorFollowQueryDTO doctorFollowQueryDTO);
}
