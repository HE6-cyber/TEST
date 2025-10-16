package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.account.UserAccountForAppExportService;
import com.jd.medicine.settlement.purse.export.dto.ExternalBeneficialInfoDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.SurplusTimesRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SurplusTimesRpcImpl implements SurplusTimesRpc {
    /** logger*/
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportService accountForAppExportService;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.impl.SurplusTimesRpcImpl.queryBeneficalResidueCount", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ExternalBeneficialInfoDTO queryBeneficalResidueCount(String ownerPin, Long beneficialId) {
        logger.info("SurplusTimesRpcImpl-->queryBeneficalResidueCount before rcp call| 入参ownerPin={},beneficialId={}",ownerPin,beneficialId);
        ExternalBeneficialInfoDTO result = null;
        // 直接远程rpc调用外部服务实现
        JsfResult<ExternalBeneficialInfoDTO> integerJsfResult = accountForAppExportService.queryExternalBeneficial(ownerPin, beneficialId);
        logger.info("SurplusTimesRpcImpl-->queryBeneficalResidueCount after rcp call| booleanJsfResult={}", JsonUtil.toJSONString(integerJsfResult));
        if (integerJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(integerJsfResult.getCode()) && integerJsfResult.getData() != null){
            return integerJsfResult.getData();
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
    }
}
