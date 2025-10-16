package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagProcessConfigQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.CancelReasonConfig;
import com.jd.newnethp.trade.center.export.core.service.basediag.DiagProcessConfigQueryExport;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 问诊过程配置查询接口rpc实现
 *
 * @author zhangyafeng1
 * @date 2023-11-21 15:30
 */
@Service
public class DiagProcessConfigQueryExportRpcImpl implements DiagProcessConfigQueryExportRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(DiagProcessConfigQueryExportRpcImpl.class);

    @Autowired
    private DiagProcessConfigQueryExport diagProcessConfigQueryExport;

    /**
     * 查询取消原因枚举配置
     *
     * @param cancelReasonCodeList
     */
    @Override
    public List<CancelReasonConfig> queryCancelReasonConfig(List<Integer> cancelReasonCodeList) {
        logger.info("DiagProcessConfigQueryExportRpcImpl->queryCancelReasonConfig->cancelReasonCodeList={}", JsonUtil.toJSONString(cancelReasonCodeList));
        try {
            Result<List<CancelReasonConfig>> jsfResult = diagProcessConfigQueryExport.queryCancelReasonConfig(ClientUtil.buildClientInfo(), cancelReasonCodeList);
            logger.info("DiagProcessConfigQueryExportRpcImpl->queryCancelReasonConfig->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DiagProcessConfigQueryExportRpcImpl->queryCancelReasonConfig->error,cancelReasonCodeList={}", JsonUtil.toJSONString(cancelReasonCodeList), e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
