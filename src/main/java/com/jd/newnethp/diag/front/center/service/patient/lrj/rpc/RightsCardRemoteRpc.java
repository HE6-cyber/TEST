package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc;

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2019-11-20 17:26
 */
public interface RightsCardRemoteRpc {

    /**
     * 查询老年机权益
     * @param userPin
     * @return
     */
    List<UserBeneficialDTO> queryUsableOldPeopleBeneficial(String userPin);

    /**
     * 根据兑换码兑换成权益ID
     * @param pin 用户PIN
     * @param redeemCode 兑换码
     * @return 权益ID
     */
    Long exchangeBeneficial(String pin , String redeemCode );
}
