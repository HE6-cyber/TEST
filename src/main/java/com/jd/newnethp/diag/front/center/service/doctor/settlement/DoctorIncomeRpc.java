package com.jd.newnethp.diag.front.center.service.doctor.settlement;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.settlement.center.export.dto.BankAddressDTO;
import com.jd.medicine.settlement.center.export.dto.BankCardDTO;
import com.jd.medicine.settlement.center.export.dto.earning.EarningMonthDTO;
import com.jd.medicine.settlement.center.export.dto.earning.IncomeDetailDTO;
import com.jd.medicine.settlement.center.export.dto.earning.IncomeSurveyDTO;
import com.jd.medicine.settlement.center.export.param.BankCardParam;
import com.jd.medicine.settlement.center.export.param.IncomeDetailQueryDTO;

import java.util.List;

/**
 * 医生底层服务
 *
 * @author xuheng
 * @date 2019-01-10 10:28
 */
public interface DoctorIncomeRpc {

    /**
     * 医生收入概况
     * @param doctorId 医生id
     * @param month 月份
     * @return
     */
    IncomeSurveyDTO doctorIncomeSurvey(Long doctorId, String month);

    /**
     * 查询最近6个月的收入明细
     * @return
     */

    Pagination<EarningMonthDTO> queryTheLastSixMonthEarningInfo(Long doctorId, Integer pageSize, Integer pageNo);

    /**
     * 医生收入明细
     * @param incomeDetailQueryDTO 查询条件
     * @return 返回
     */
    Pagination<IncomeDetailDTO> incomeDetail(IncomeDetailQueryDTO incomeDetailQueryDTO);

    /**
     * 根据objectId businessType查询,如果已绑卡->true
     * @param objectId
     * @param businessType
     * @return
     */
    Boolean isBoundCard(Long objectId, Integer businessType);

    /**
     * 是否在白名单中
     * @param doctorId 医生id
     * @return 返回
     */
    Boolean inWhiteList(Long doctorId);
    /**
    * 获取银行卡名称
     * @return
     */
    List<BankCardDTO> getBankCardName();

    /**
     * 获取银行卡信息
     * @param bankCardParam
     * @return
     */
    BankCardDTO queryBankCardNew(BankCardParam bankCardParam);

    /**
     * 添加银行卡
     * @param bankCardParam
     * @return
     */
    Long addBankCardNew(BankCardParam bankCardParam);

    /**
     * 修改银行卡
     * @param bankCardParam
     * @return
     */
    Long editBankCardNew(BankCardParam bankCardParam);

    /**
     * 获取省信息
     * @return
     */
    List<BankAddressDTO> getAllProvices();

    /**
     * 获取市信息
     * @return
     */
    List<BankAddressDTO> getAllCitysByProviceId(String provinceId);

    /**
     * 获取银行网点信息
     * @param  bankNo,province,cityId
     * @return
     */
    List<BankCardParam> getAllBranchOfBank(String bankNo, String province, String cityId);

    /**
     * 获取平台影响力
     * @param doctorId
     * @return
     */
    Integer queryPlatformInfluence(Long doctorId);
}
