package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagIngNewExportRpc;
import com.jd.newnethp.trade.center.identify.export.DiagIngNewExport;
import com.jd.newnethp.trade.center.identify.export.dto.DiagIngInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/6/9 22:21
 */
@Service
public class DiagIngNewExportRpcImpl implements DiagIngNewExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DiagIngNewExport diagIngNewExport;
    @Override
    public ArrayList<DiagIngInfo> queryDiagIngNew(String userPin) {
        try {
            logger.info("DiagIngNewExportRpcImpl->queryDiagIngNew, userPin:{}", userPin);
            Result<ArrayList<DiagIngInfo>> result = diagIngNewExport.queryDiagIngNew(new NhpClientInfo());
            logger.info("DiagIngNewExportRpcImpl->queryDiagIngNew, userPin:{} result:{}", userPin,JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) || result.getData() != null) {
                return result.getData();
            }
        }catch (Throwable e){
            logger.error("DiagIngNewExportRpcImpl-->queryDiagIngNew,系统异常.", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
}
