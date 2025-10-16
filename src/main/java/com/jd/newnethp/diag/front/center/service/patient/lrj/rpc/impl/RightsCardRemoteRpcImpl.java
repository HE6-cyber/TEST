package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.account.UserAccountForAppExportService;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.RightsCardRemoteRpc;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2019-11-20 17:28
 */
@Service
public class RightsCardRemoteRpcImpl implements RightsCardRemoteRpc {


    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * userAccountForAppExportService
     */
    @Resource
    private UserAccountForAppExportService userAccountForAppExportService;
    /**
     * 根据兑换码兑换成权益ID
     *
     * @param pin        用户PIN
     * @param redeemCode 兑换码
     * @return 权益ID
     */
    @Override
    public Long exchangeBeneficial(String pin, String redeemCode) {
        logger.info("RightsCardRemoteRpcImpl->exchangeBeneficial,before,pin:{},redeemCode:{}", pin, redeemCode);
        JsfResult<Long> result = userAccountForAppExportService.exchangeBeneficialUseInner(redeemCode, pin);
        logger.info("RightsCardRemoteRpcImpl->exchangeBeneficial,after:{}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        } else if("30044".equals(result.getCode())){
            throw new BusinessException(AppBusinessErrorCode.ALREADY_MAX_EXCHANGE);
        } else if("30033".equals(result.getCode())){
            throw new BusinessException(AppBusinessErrorCode.REDEEM_CODE_ERROR);
        } else if("30034".equals(result.getCode())){
            throw new BusinessException(AppBusinessErrorCode.REDEEM_CODE_USED);
        } else if("30039".equals(result.getCode())){
            throw new BusinessException(AppBusinessErrorCode.REDEEM_CODE_EXPIRED_ERROR);
        }
        throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }


    @Override
    public List<UserBeneficialDTO> queryUsableOldPeopleBeneficial(String userPin) {
        try {
            logger.info("RightsCardRemoteRpcImpl-->queryUsableOldPeopleBeneficial,userPin={}", JsonUtil.toJSONString(userPin));
            JsfResult<List<UserBeneficialDTO>> jsfResult = userAccountForAppExportService.queryUsableOldPeopleBeneficial(userPin);
            logger.info("RightsCardRemoteRpcImpl-->queryUsableOldPeopleBeneficial,rpc result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("RightsCardRemoteRpcImpl-->queryUsableOldPeopleBeneficial,cause error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }
}
