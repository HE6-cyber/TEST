package com.jd.newnethp.diag.front.center.service.patient.ant.vo;

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDetailDTO;

/**
 * 用户权益信息
 *
 * @author liudehui1
 * @date 2020-05-18 16:26
 */
public class UserBeneficialDetailVo {
    /**
     * 权益信息
     */
    private UserBeneficialDetailDTO userBeneficialDetailDTO;
    /**
     * 会话id
     */
    private String sid;

    public UserBeneficialDetailDTO getUserBeneficialDetailDTO() {
        return userBeneficialDetailDTO;
    }

    public void setUserBeneficialDetailDTO(UserBeneficialDetailDTO userBeneficialDetailDTO) {
        this.userBeneficialDetailDTO = userBeneficialDetailDTO;
    }

    public String getSid() {
        return sid;
    }

    public void setSid(String sid) {
        this.sid = sid;
    }
}
