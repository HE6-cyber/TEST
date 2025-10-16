package com.jd.newnethp.diag.front.center.service.patient.ant.vo;

import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;

/**
 * 会员信息
 *
 * @author liudehui1
 * @date 2020-05-18 11:34
 */
public class SidMemberInfoVo {
    /**
     * 会员信息
     */
    private MemberInfoDTO memberInfoDTO;
    /**
     * 会话列表
     */
    private String sid;

    public MemberInfoDTO getMemberInfoDTO() {
        return memberInfoDTO;
    }

    public void setMemberInfoDTO(MemberInfoDTO memberInfoDTO) {
        this.memberInfoDTO = memberInfoDTO;
    }

    public String getSid() {
        return sid;
    }

    public void setSid(String sid) {
        this.sid = sid;
    }
}
