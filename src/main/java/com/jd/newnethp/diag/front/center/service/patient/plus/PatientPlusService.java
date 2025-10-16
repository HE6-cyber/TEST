package com.jd.newnethp.diag.front.center.service.patient.plus;

import com.jd.medicine.settlement.purse.export.dto.CheckAndGetPlusBeneficialDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;

import java.util.List;

/**
 * 用户plus相关接口
 *
 * @author wangyongpeng11
 * @date 2019-12-20 14:55
 */
public interface PatientPlusService {
    /**
     * 用户领取plus权益
     * @param userPin
     * @return
     */
    Boolean getPlusBeneficial(String userPin);

    /**
     * 是否能领取plus权益
     * 能：立即领取
     * 不能：立即使用
     * @param userPin 用户pin
     * @return 返回结果
     */
    CheckAndGetPlusBeneficialDTO checkCanGetPlusBeneficial(String userPin);

    /**
     * 查询用户可用的plus权益
     * @param userPin
     * @return JsfResult<List<UserBeneficialDTO>>
     */
    List<UserBeneficialDTO> queryUseableJdPlusBeneficials(String userPin);
    /**
     * 判断是否是plus会员
     */
    Boolean isPlus(String userPin);

}
