package com.jd.newnethp.diag.front.center.service.doctor.base.rpc;


import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorInviteDTO;


/**
 * 主数据接口
 * https://cf.jd.com/pages/viewpage.action?pageId=302776349
 *
 * @author fanxinxin
 * @date 2020-06-01 18:52
 */
public interface DoctorInviteRpc {
    /**
     * 医生同意或者是拒绝
     * @param inviteCode
     * @param doctorPin
     * @param inviteState
     * @return
     */
    Boolean doctorAgreeAndRefuse(String inviteCode, String doctorPin, Integer inviteState);

    /**
     * 查询医生是否可被邀请
     * @param inviteCode
     * @param doctorPin
     * @return
     */
    Boolean representInviteDoctorStatus(String inviteCode, String doctorPin);

    /**
     * 邀请医生成功回调
     * @param inviteCode
     * @param doctorPin
     * @return
     */
    Boolean inviteDoctorSuccess(String inviteCode, String doctorPin);

    /**
     * 获取邀请码详情
     * @param inviteCode
     * @return
     */
    DoctorInviteDTO getEnterpriseInfo(String inviteCode);

    /**
     * 邀请码是否过期
     */
    Boolean checkInviteCode(String inviteCode);
}
