package com.jd.newnethp.diag.front.center.service.patient.exchange.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.account.UserAccountForAppExportService;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialPackageDTO;
import com.jd.medicine.settlement.purse.export.redeemcode.RedeemCodeExportService;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.exchange.ExchangeBeneficialService;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 兑换码兑换权益
 *
 * @author sunxuefei10
 * @date 2020-07-20 11:15
 */
@Service
public class ExchangeBeneficialServiceImpl implements ExchangeBeneficialService {

    private Logger logger= LogUtil.getLogger(this.getClass());

    @Resource
    private RedeemCodeExportService redeemCodeExportService;

    @Resource
    private UserAccountForAppExportService userAccountForAppExportService;

    @Override
    public UserBeneficialPackageDTO exchangeStatnardBeneficial(String redeemCode, String userPin) {
        logger.info("ExchangeBeneficialServiceImpl->exchangeStatnardBeneficial,请求信息:UserPin:{}，redeemCode:{}",userPin,redeemCode);
        JsfResult<UserBeneficialPackageDTO> result=redeemCodeExportService.exchangeStandard(redeemCode,userPin);
        logger.info("ExchangeBeneficialServiceImpl->exchangeStatnardBeneficial,响应信息:{}", JsonUtil.toJSONString(result));
        if(result.isSuccess() && result.getData()!=null){
            return result.getData();
        }else{
            throw BusinessException.asBusinessException(AppBusinessErrorCode.REDEEM_CODE_EXCHANGE_FAILED);
        }
    }

    @Override
    public List<UserBeneficialPackageDTO> exchangeJDMedicineBeneficial(String userPin, Integer provider, Integer beneficialType, Integer memberGrade) {
        logger.info("ExchangeBeneficialServiceImpl->exchangeJDMedicineBeneficial,请求信息:UserPin:{}，provider:{},beneficialType:{},memberGrade:{}",userPin,provider,beneficialType,memberGrade);
        JsfResult<List<UserBeneficialPackageDTO>> result=userAccountForAppExportService.createJDMBeneficial(userPin,provider,beneficialType,memberGrade);
        logger.info("ExchangeBeneficialServiceImpl->exchangeJDMedicineBeneficial,响应信息:{}", JsonUtil.toJSONString(result));
        if(result.isSuccess() && result.getData()!=null){
            return result.getData();
        }else{
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
    }

    /**
     * 针对于京东大药房会员标准权益领取接口
     * @param userPin
     * @param provider
     * @param beneficialType
     * @param memberGrade
     * @return
     */
    @Override
    public List<UserBeneficialPackageDTO> standardReceiveForPharmacy(String userPin,Integer provider,Integer beneficialType,Integer memberGrade) {
        logger.info("ExchangeBeneficialServiceImpl->standardReceiveForPharmacy,请求信息:userPin:{},provider:{},beneficialType:{},memberGrade:{},",userPin,provider,beneficialType,memberGrade);
        JsfResult<List<UserBeneficialPackageDTO>> result = userAccountForAppExportService.standardReceiveForPharmacy(userPin,provider,beneficialType,memberGrade);
        logger.info("ExchangeBeneficialServiceImpl->standardReceiveForPharmacy,响应信息:{}", JsonUtil.toJSONString(result));
        if(result.isSuccess() && result.getData()!=null){
            return result.getData();
        }else{
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
    }

}
