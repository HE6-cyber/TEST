package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagSignInfoExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.SignInfoDTO;
import com.jd.newnethp.trade.center.export.core.service.sign.DiagSignInfoExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author pengdeman
 */
@Slf4j
@Service
public class DiagSignInfoExportRpcImpl implements DiagSignInfoExportRpc {

    @Autowired
    private DiagSignInfoExport diagSignInfoExport;

    @Override
    @JProfiler(jKey = UmpEndPointConstant.QUERY_SUPPLEMENT_DISEASE, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SignInfoDTO> querySupplementDisease(Long diagId) {
        log.info("DiagSignInfoExportRpcImpl->querySupplementDisease->diagId={}", diagId);
        try {
            Result<List<SignInfoDTO>> jsfResult = diagSignInfoExport.querySupplementDisease(RxClientUtil.getNhpClientInfo(), diagId);
            log.info("DiagSignInfoExportRpcImpl->querySupplementDisease->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            log.error("DiagSignInfoExportRpcImpl->querySupplementDisease->error=", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
