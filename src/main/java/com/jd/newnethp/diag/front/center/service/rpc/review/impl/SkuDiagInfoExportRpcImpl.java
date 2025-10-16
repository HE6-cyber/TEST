package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.SkuDiagInfoExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.BatchNoDiagIdsDTO;
import com.jd.newnethp.diag.review.center.export.service.SkuDiagInfoExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaobaolin1
 * @date 2021-11-29 9:42 下午
 **/
@Service
public class SkuDiagInfoExportRpcImpl implements SkuDiagInfoExportRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(SkuDiagInfoExportRpcImpl.class);

    @Resource
    private SkuDiagInfoExport skuDiagInfoExport;

    @Override
    @JProfiler(jKey = "rpc.review.SkuDiagInfoExportRpcImpl.getBatchNoDiagIds", mState = {JProEnum.TP, JProEnum.FunctionError})
    public BatchNoDiagIdsDTO getBatchNoDiagIds(String batchNo) {
        try {
            logger.info("SkuDiagInfoExportRpcImpl->getBatchNoDiagIds,batchNo={}", batchNo);
            Result<BatchNoDiagIdsDTO> result = skuDiagInfoExport.getBatchNoDiagIds(RxClientUtil.getRxClientDTO("getBatchNoDiagIds"), batchNo);
            logger.info("SkuDiagInfoExportRpcImpl->getBatchNoDiagIds,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("SkuDiagInfoExportRpcImpl->getBatchNoDiagIds,error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
