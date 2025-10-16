package com.jd.newnethp.diag.front.center.service.patient.plus.rpc;

import com.jd.medicine.settlement.purse.export.dto.CheckAndGetPlusBeneficialDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;

/**
 * 请填写类的描述
 *
 * @author wangyongpeng11
 * @date 2019-12-20 15:40
 */
public interface BeneficialJdPlusExportServiceRpc {
    /**
     * 是否能领取plus权益
     * 能：立即领取
     * 不能：立即使用
     * @param userPin 用户pin
     * @return 返回结果
     */
    CheckAndGetPlusBeneficialDTO checkCanGetPlusBeneficial(String userPin);

    /**
     * 用户领取plus权益
     * @param userPin
     * @return
     */
    Boolean getPlusBeneficial(String userPin);

    /**
     * 是否plus
     * @param userPin
     * @return
     */
    Boolean isPlus(String userPin);

    /**
     * 查询plus权益次数
     *
     * @param paramDTO 查询入参
     * @return plus权益次数
     */
    PlusBeneficialRemainDTO queryPlusBeneficialRemain(PlusBeneficialRemainParamDTO paramDTO);

    /**
     * 查询plus权益次数
     *
     * @param param 查询入参
     * @return plus权益次数
     */
    PlusBeneficialRemainDTO queryPlusBeneficialRemainV2(PlusBeneficialRemainParamDTO param);

}
