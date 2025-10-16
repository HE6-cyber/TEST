package com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.account.UserAccountForAppExportService;
import com.jd.medicine.settlement.purse.export.dto.EasyAccessBeneficialDTO;
import com.jd.medicine.settlement.purse.export.dto.RightServiceDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialPackageDTO;
import com.jd.medicine.settlement.purse.export.easyAccess.RightServiceExportService;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.EasyAccessExportRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 *  绿通同步接口
 * @author chaijin12
 * @date 2020-04-14 16:22
 */
@Service
public class EasyAccessExportRpcImpl implements EasyAccessExportRpc {
    /** 日志 */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    UserAccountForAppExportService userAccountForAppExportService;

    @Resource
    RightServiceExportService rightServiceExportService;

    @Override
    public Boolean decrEasyAccessOutpatientDepatment(EasyAccessBeneficialDTO easyAccessBeneficialDTO) {
        logger.info("EasyAccessExportRpcImpl-->decrEasyAccessOutpatientDepatment,入参easyAccessBeneficialDTO={}", JsonUtil.toJSONString(easyAccessBeneficialDTO));
        //服务已下线,替换新服务
        //JsfResult<Boolean> result = easyAccessExportService.decrEasyAccessOutpatientDepatment(easyAccessBeneficialDTO);
        RightServiceDTO rightServiceDTO = new RightServiceDTO();
        BeanUtil.copyProperties(easyAccessBeneficialDTO, rightServiceDTO);
        JsfResult<Boolean> result = rightServiceExportService.syncBeneficialResidueCount(rightServiceDTO);
        logger.info("EasyAccessExportRpcImpl-->decrEasyAccessOutpatientDepatment,返回结果：{}", JsonUtil.toJSONString(result));
        if(result.isSuccess()){
            return result.getData();
        }else{
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }

    }

    @Override
    public JsfResult queryUserExternalBeneficialPackage(String userPin, Long packageId,Integer categoryCode){
        logger.info("EasyAccessExportRpcImpl-->queryUserExternalBeneficialPackage,入参userPin={},packageId={},categoryCode={}", userPin,packageId,categoryCode);
        JsfResult<UserBeneficialPackageDTO> result = userAccountForAppExportService.queryUserExternalBeneficialPackage(userPin,packageId,categoryCode);
        logger.info("EasyAccessExportRpcImpl-->queryUserExternalBeneficialPackage,返回结果：{}", JsonUtil.toJSONString(result));
        if(result.isSuccess()){
            return result;
        }else{
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }

}
