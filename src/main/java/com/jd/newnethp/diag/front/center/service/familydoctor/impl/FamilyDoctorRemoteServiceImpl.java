package com.jd.newnethp.diag.front.center.service.familydoctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.account.UserAccountForAppExportService;
import com.jd.medicine.settlement.purse.export.account.UserBeneficialExportService;
import com.jd.medicine.settlement.purse.export.dto.BeneficialSummaryInfoDTO;
import com.jd.medicine.settlement.purse.export.dto.BeneficialsQueryDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.familydoctor.FamilyDoctorRemoteService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @author : dpy
 * @version V1.0
 * @date Date : 2022年09月28日 下午6:16
 */
@Service
public class FamilyDoctorRemoteServiceImpl implements FamilyDoctorRemoteService {
    private static final Logger logger  = LoggerFactory.getLogger(FamilyDoctorRemoteServiceImpl.class);
    @Autowired
    private UserAccountForAppExportService userAccountForAppExportService;
    @Autowired
    private UserBeneficialExportService userBeneficialExportService;
    /**
     * 分页查询所有权益列表
     * @param beneficialsQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FamilyDoctorRemoteServiceImpl.queryAllUserBeneficials", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<UserBeneficialDTO> queryAllUserBeneficials(BeneficialsQueryDTO beneficialsQueryDTO) {
        logger.info("FamilyDoctorRemoteServiceImpl-->queryAllUserBeneficials,beneficialsQueryDTO:{}", beneficialsQueryDTO);
        Pagination<UserBeneficialDTO> result;
        try {
            JsfResult<Pagination<UserBeneficialDTO>> jsfResult = userAccountForAppExportService.queryAllUserBeneficials(beneficialsQueryDTO);
            logger.info("FamilyDoctorRemoteServiceImpl-->queryAllUserBeneficials,rpc result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                result = jsfResult.getData();
                return result;
            }
        } catch (Throwable e) {
            logger.error("FamilyDoctorRemoteServiceImpl-->queryAllUserBeneficials,cause error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    /**
     *  查询用户的权益摘要信息【ES查询】
     * @param userPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FamilyDoctorRemoteServiceImpl.queryAllBeneficialES", mState = {JProEnum.TP, JProEnum.FunctionError})
    public BeneficialSummaryInfoDTO queryAllBeneficialES(String userPin) {
        logger.info("FamilyDoctorRemoteServiceImpl-->queryAllBeneficialES,userPin:{}", userPin);
        BeneficialSummaryInfoDTO result;
        try {
            JsfResult<BeneficialSummaryInfoDTO> jsfResult = userBeneficialExportService.queryAllBeneficialES(userPin);
            logger.info("FamilyDoctorRemoteServiceImpl-->queryAllBeneficialES,rpc result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                result = jsfResult.getData();
                return result;
            }
        } catch (Throwable e) {
            logger.error("FamilyDoctorRemoteServiceImpl-->queryAllBeneficialES,cause error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }
}