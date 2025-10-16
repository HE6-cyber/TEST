package com.jd.newnethp.diag.front.center.service.doctor.base;

/**
 * 药代邀请医生服务
 *
 * @author fanxinxin
 * @date 2020-06-01 16:14
 */
public interface DoctorInviteService {

    /**
     * 药代邀请医生，给医生发送站内信
     * @param doctorPhone
     * @param inviteCode
     * @return
     */
    Boolean sendMessage(String doctorPhone, String inviteCode);

}
