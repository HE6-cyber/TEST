package com.jd.newnethp.diag.front.center.service.patient.exchange;

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialPackageDTO;

import java.util.List;

/**
 * 兑换接口服务
 *
 * @author sunxuefei10
 * @date 2020-07-20 11:13
 */
public interface ExchangeBeneficialService {

    UserBeneficialPackageDTO exchangeStatnardBeneficial(String redeemCode,String userPin);

    /**
     * 调用权益系统生成京东大药房会员权益
     * @param userPin
     * @param provider
     * @param beneficialType
     * @param memberGrade
     * @return
     */
    List<UserBeneficialPackageDTO> exchangeJDMedicineBeneficial(String userPin,Integer provider,Integer beneficialType,Integer memberGrade);

    /**
     * 针对于京东大药房会员标准权益领取接口
     * @param userPin
     * @param provider
     * @param beneficialType
     * @param memberGrade
     * @return
     */
    List<UserBeneficialPackageDTO> standardReceiveForPharmacy(String userPin,Integer provider,Integer beneficialType,Integer memberGrade);

}
