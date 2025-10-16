package com.jd.newnethp.diag.front.center.service.rpc.triage.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.export.triage.dto.LatestReferralApplyDTO;
import com.jd.newnethp.diag.export.triage.dto.TransferApplyDTO;
import com.jd.newnethp.diag.export.triage.param.DiagTransferApplyQueryParam;
import com.jd.newnethp.diag.export.triage.service.TriageInfoExport;
import com.jd.newnethp.diag.export.triage.service.gw.patient.TriageStatusExport;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageInfoServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author zhangqi1011
 * @Date 2022/8/23 10:22
 * @PackageName:com.jd.newnethp.diag.front.center.service.rpc.triage.impl
 * @ClassName: TriageInfoServiceRpcImpl
 * @Description:
 * @Version 1.0
 */
@Service
public class TriageInfoServiceRpcImpl implements TriageInfoServiceRpc {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(TriageInfoServiceRpcImpl.class);

    /**
     * triageInfoExport
     */
    @Resource
    private TriageInfoExport triageInfoExport;

    @Resource
    private TriageStatusExport triageStatusExport;

    /**
     * @param userPin
     * @param orderId
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.triage.impl.TriageInfoServiceRpcImpl.getTransferApplyByOrderIdAndUserPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public TransferApplyDTO getTransferApplyByOrderIdAndUserPin(String userPin, Long orderId) {
        logger.info("TriageInfoServiceRpcImpl-->getTransferApplyByOrderIdAndUserPin userPin:{}, orderId:{}", userPin, orderId);
        try {
            Result<TransferApplyDTO> result = triageInfoExport.getTransferApplyByOrderIdAndUserPin(RxClientUtil.getRxClientDTO(""), userPin, orderId);
            logger.info("TriageInfoServiceRpcImpl->getTransferApplyByOrderIdAndUserPin,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("TriageInfoServiceRpcImpl->getTransferApplyByOrderIdAndUserPin,error,msg:{},cause:{}", e.getMessage(),e.getCause());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    /**
     *
     * @param userPin
     * @param orderId
     * @return
     */
    @Override
    public LatestReferralApplyDTO queryDiagLatestTransferApplyInfo(String userPin, Long orderId) {
        logger.info("TriageInfoServiceRpcImpl-->queryDiagLatestTransferApplyInfo userPin:{}, orderId:{}", userPin, orderId);
        try {
            DiagTransferApplyQueryParam param = new DiagTransferApplyQueryParam();
            param.setOrderId(orderId);
            param.setUserPin(userPin);
            Result<LatestReferralApplyDTO> result = triageStatusExport.queryDiagLatestTransferApplyInfo(RxClientUtil.getClientInfoDTO(""), param);
            logger.info("TriageInfoServiceRpcImpl->queryDiagLatestTransferApplyInfo,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("TriageInfoServiceRpcImpl->queryDiagLatestTransferApplyInfo,error,msg:{},cause:{}", e.getMessage(),e.getCause());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
}
