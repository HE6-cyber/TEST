package com.jd.newnethp.diag.front.center.service.doctor.settlement.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.center.export.dto.BankAddressDTO;
import com.jd.medicine.settlement.center.export.dto.BankCardDTO;
import com.jd.medicine.settlement.center.export.dto.earning.EarningMonthDTO;
import com.jd.medicine.settlement.center.export.dto.earning.IncomeDetailDTO;
import com.jd.medicine.settlement.center.export.dto.earning.IncomeSurveyDTO;
import com.jd.medicine.settlement.center.export.param.BankCardParam;
import com.jd.medicine.settlement.center.export.param.EarningInfoParam;
import com.jd.medicine.settlement.center.export.param.IncomeDetailQueryDTO;
import com.jd.medicine.settlement.center.export.service.app.BankCardExportService;
import com.jd.medicine.settlement.center.export.service.app.BankNetQueryExportService;
import com.jd.medicine.settlement.center.export.service.app.PersonalEarningExportService;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.settlement.DoctorIncomeRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 医生底层服务
 *
 * @date 2019-01-10 10:29
 */
@Service
public class DoctorIncomeRpcImpl implements DoctorIncomeRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生信息服务
     */
    @Autowired
    private PersonalEarningExportService personalEarningExportService;

    /**
     * 银行网点信息
     */
    @Autowired
    private BankNetQueryExportService bankNetQueryExportService;

    /**
     * 银行卡管理
     */
    @Autowired
    private BankCardExportService bankCardExportService;


    @Override
    public IncomeSurveyDTO doctorIncomeSurvey(Long doctorId, String month) {
        try {
            logger.info("DoctorIncomeRpcImpl-->doctorIncomeSurvey,doctorId={},month={}", doctorId, month);
            JsfResult<IncomeSurveyDTO> result = personalEarningExportService.doctorIncomeSurvey(doctorId, month);
            logger.info("DoctorIncomeRpcImpl-->doctorIncomeSurvey,doctorId={},incomeSurveyDTOJsfResult={}", doctorId, JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorIncomeRpcImpl-->doctorIncomeSurvey,error,doctorId={}", doctorId, e);
        }
        return null;
    }

    @Override
    public Pagination<EarningMonthDTO> queryTheLastSixMonthEarningInfo(Long doctorId, Integer pageSize, Integer pageNo) {
        try {
            logger.info("DoctorIncomeRpcImpl-->queryTheLastSixMonthEarningInfo,doctorId={},pageSize={},pageNo={}", doctorId, pageSize, pageNo);
            EarningInfoParam earningInfoParam = new EarningInfoParam();
            earningInfoParam.setObjectId(doctorId);
            earningInfoParam.setPageNo(pageNo);
            earningInfoParam.setPageSize(pageSize);
            JsfResult<Pagination<EarningMonthDTO>> result = personalEarningExportService.queryTheLastSixMonthEarningInfo(earningInfoParam);
            logger.info("DoctorIncomeRpcImpl-->queryTheLastSixMonthEarningInfo,doctorId={},incomeSurveyDTOJsfResult={}", earningInfoParam.getObjectId(), JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorIncomeRpcImpl-->queryTheLastSixMonthEarningInfo,error,doctorId={}", doctorId, e);
        }
        return null;
    }

    @Override
    public Pagination<IncomeDetailDTO> incomeDetail(IncomeDetailQueryDTO incomeDetailQueryDTO) {
        try {
            logger.info("DoctorIncomeRpcImpl-->incomeDetail,doctorId={},incomeDetailQueryDTO={}", incomeDetailQueryDTO.getDoctorId(), JsonUtil.toJSONString(incomeDetailQueryDTO));
            JsfResult<Pagination<IncomeDetailDTO>> result = personalEarningExportService.incomeDetail(incomeDetailQueryDTO);
            logger.info("DoctorIncomeRpcImpl-->incomeDetail,doctorId={},incomeSurveyDTOJsfResult={}", incomeDetailQueryDTO.getDoctorId(), JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorIncomeRpcImpl-->incomeDetail,error,doctorId={}", incomeDetailQueryDTO.getDoctorId(), e);
        }
        return null;
    }

    @Override
    public Boolean isBoundCard(Long objectId, Integer businessType) {
        try {
            logger.info("DoctorIncomeRpcImpl-->isBoundCard,doctorId={},businessType={}", objectId, businessType);
            JsfResult<Boolean> result = bankCardExportService.isBoundCard(objectId, businessType);
            logger.info("DoctorIncomeRpcImpl-->isBoundCard,doctorId={},incomeSurveyDTOJsfResult={}", objectId, JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorIncomeRpcImpl-->isBoundCard,error,doctorId={}", objectId, e);
        }
        return null;
    }

    @Override
    public Boolean inWhiteList(Long doctorId) {
        try {
            logger.info("DoctorIncomeRpcImpl-->inWhiteList,doctorId={}", doctorId);
            JsfResult<Boolean> result = personalEarningExportService.inWhiteList(doctorId);
            logger.info("DoctorIncomeRpcImpl-->inWhiteList,doctorId={},incomeSurveyDTOJsfResult={}", doctorId, JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorIncomeRpcImpl-->isBoundCard,error,doctorId={}", doctorId, e);
        }
        return null;
    }


    @Override
    public List<BankCardDTO> getBankCardName() {
        logger.info("DoctorIncomeRpcImpl-->getBankCardName");
        JsfResult<List<BankCardDTO>> result = bankCardExportService.getBankCardName();
        logger.info("DoctorIncomeRpcImpl-->getBankCardName end,result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    public BankCardDTO queryBankCardNew(BankCardParam bankCardParam) {
        logger.info("DoctorIncomeRpcImpl-->queryBankCardNew,doctorId={},bankCardParam={}", bankCardParam.getObjectId(), JsonUtil.toJSONString(bankCardParam));
        JsfResult<BankCardDTO> result = bankCardExportService.queryBankCardNew(bankCardParam);
        logger.info("DoctorIncomeRpcImpl-->queryBankCardNew,doctorId={},result={}", bankCardParam.getObjectId(), JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    public Long addBankCardNew(BankCardParam bankCardParam) {
        logger.info("DoctorIncomeRpcImpl-->addBankCardNew,doctorId={},bankCardParam={}", bankCardParam.getObjectId(), JsonUtil.toJSONString(bankCardParam));
        JsfResult<Long> result = bankCardExportService.addBankCardNew(bankCardParam);
        logger.info("DoctorIncomeRpcImpl-->addBankCardNew,doctorId={},result={}", bankCardParam.getObjectId(), JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        } else if (result != null && "0001".equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        } else if (result != null && "10101".equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.CARD_ALREADY_BIND);
        } else if (result != null && "10104".equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.ACCOUNT_NOT_EXISTS);
        }
        throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    public Long editBankCardNew(BankCardParam bankCardParam) {
        logger.info("DoctorIncomeRpcImpl-->editBankCardNew,doctorId={},bankCardParam={}", bankCardParam.getObjectId(), JsonUtil.toJSONString(bankCardParam));
        JsfResult<Long> result = bankCardExportService.editBankCardNew(bankCardParam);
        logger.info("DoctorIncomeRpcImpl-->editBankCardNew,doctorId={},result={}", bankCardParam.getObjectId(), JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        } else if (result != null && "0001".equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        } else if (result != null && "10101".equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.CARD_ALREADY_BIND);
        } else if (result != null && "10104".equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.ACCOUNT_NOT_EXISTS);
        }
        throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    public List<BankAddressDTO> getAllProvices() {
        logger.info("DoctorIncomeRpcImpl-->getAllProvices,start");
        JsfResult<List<BankAddressDTO>> result = bankNetQueryExportService.getAllProvices();
        logger.info("DoctorIncomeRpcImpl-->getAllProvices,result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    public List<BankAddressDTO> getAllCitysByProviceId(String provinceId) {
        logger.info("DoctorIncomeRpcImpl-->getAllCitysByProviceId,provinceId={}", provinceId);
        JsfResult<List<BankAddressDTO>> result = bankNetQueryExportService.getAllCitysByProviceId(provinceId);
        logger.info("DoctorIncomeRpcImpl-->getAllCitysByProviceId,provinceId={},result={}", provinceId, JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    public List<BankCardParam> getAllBranchOfBank(String bankNo, String province, String cityId) {
        logger.info("DoctorIncomeRpcImpl-->getAllBranchOfBank,bankNo={},province={},cityId={}", bankNo, province, cityId);
        JsfResult<List<BankCardParam>> result = bankNetQueryExportService.getAllBranchOfBank(bankNo, province, cityId);
        logger.info("DoctorIncomeRpcImpl-->getAllBranchOfBank,bankNo={},result={}", bankNo, JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    /**
     * 获取平台影响力
     *
     * @param doctorId
     * @return
     */
    @Override
    public Integer queryPlatformInfluence(Long doctorId) {
        logger.info("DoctorIncomeRpcImpl-->queryPlatformInfluence,doctorId={}", doctorId);
        JsfResult<Integer> result = personalEarningExportService.queryPlatformInfluence(doctorId);
        logger.info("DoctorIncomeRpcImpl-->queryPlatformInfluence,result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }
}
