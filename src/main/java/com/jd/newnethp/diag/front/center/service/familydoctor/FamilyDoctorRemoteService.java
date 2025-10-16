package com.jd.newnethp.diag.front.center.service.familydoctor;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.settlement.purse.export.dto.BeneficialSummaryInfoDTO;
import com.jd.medicine.settlement.purse.export.dto.BeneficialsQueryDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;

/**
 * @author : dpy
 * @version V1.0
 * @Description: 家庭医生rpc
 * @date Date : 2022年09月28日 下午6:15
 */
public interface FamilyDoctorRemoteService {
    /**
     * 分页查询所有权益列表
     *
     * @param beneficialsQueryDTO
     * @return Pagination<UserBeneficialDTO>
     */
    Pagination<UserBeneficialDTO> queryAllUserBeneficials(BeneficialsQueryDTO beneficialsQueryDTO);
    /**
     * 查询用户的权益摘要信息【ES查询】
     * @param userPin
     * @return
     */
    BeneficialSummaryInfoDTO queryAllBeneficialES(String userPin);
}