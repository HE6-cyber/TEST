package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagInfoChangeExportRpc;
import com.jd.newnethp.order.center.query.export.model.DiagSupplyInfoDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagSupplyInfoListParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.AddDiseaseDescParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.DiagSupplyInfoParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.UpdatePatientParam;
import com.jd.newnethp.trade.center.export.core.service.basediag.TradeDiagInfoChangeExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 交易问诊单信息变更接口
 *
 * @author chenweixu3
 */
@Service
public class TradeDiagInfoChangeExportRpcImpl implements TradeDiagInfoChangeExportRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Value("${com.jd.newnethp.trade.center.export.token}")
    private String tradeToken;

    @Autowired
    private TradeDiagInfoChangeExport tradeDiagInfoChangeExport;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.trade.center.export.core.service.basediag.TradeDiagInfoChangeExport.updatePatient", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean updatePatient(UpdatePatientParam updatePatientParam) {
        try {
            logger.info("TradeDiagInfoChangeExportRpcImpl#updatePatient -> updatePatientParam:{}", JsonUtil.toJSONString(updatePatientParam));
            Result<Boolean> jsfResult = tradeDiagInfoChangeExport.updatePatient(ClientUtil.buildClientInfo(tradeToken), "USER", updatePatientParam);
            logger.info("TradeDiagInfoChangeExportRpcImpl#updatePatient -> result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("TradeDiagInfoChangeExportRpcImpl#updatePatient -> has error", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.TRADE_DIAG_INFO_CHANGE_ADD_DISEASE_DESC_RPC, mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean addDiseaseDesc(AddDiseaseDescParam addDiseaseDescParam) {
        Result<Boolean> result = new JsfResult<>();
                logger.info("TradeDiagInfoChangeExportRpcImpl->addDiseaseDesc->addDiseaseDescParam={}", JsonUtil.toJSONString(addDiseaseDescParam));
        try {
            result = tradeDiagInfoChangeExport.addDiseaseDesc(ClientUtil.buildClientInfo(tradeToken), addDiseaseDescParam);
            logger.info("TradeDiagInfoChangeExportRpcImpl->addDiseaseDesc->result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), result.getCode())) {
                return Objects.isNull(result.getData()) ? null : result.getData();
            }
        } catch (Exception e) {
            logger.error("TradeDiagInfoChangeExportRpcImpl#addDiseaseDesc -> has error", e);
        }
        if (Objects.equals("201422", result.getCode())) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.HEALTH_HISTORY_AND_SUPPLEMENT_ADD_ERROR);
        }
        throw new BusinessException(RpcResultErrorCode.buildErrorResult(result));
        //throw BusinessException.asBusinessException(AppBusinessErrorCode.HEALTH_HISTORY_AND_SUPPLEMENT_ADD_ERROR);
    }

    /**
     *
     * @return
     */
    @Override
    @JProfiler(jKey = "TradeDiagInfoChangeExportRpcImpl.updateDiagSupplyInfo")
    public Boolean updateDiagSupplyInfo(DiagSupplyInfoParam diagSupplyInfoParam) {
        logger.info("TradeDiagInfoChangeExportRpcImpl -> updateDiagSupplyInfo start, updateDiagSupplyInfo={}", JsonUtil.toJSONString(diagSupplyInfoParam));
        try{
            Result<Boolean> jsfResult = tradeDiagInfoChangeExport.updateDiagSupplyInfo(ClientUtil.buildClientInfo(""), diagSupplyInfoParam);
            logger.info("TradeDiagInfoChangeExportRpcImpl -> updateDiagSupplyInfo end, result={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())){
                return null;
            }
            return jsfResult.getData();
        }catch (Throwable t){
            logger.error("TradeDiagInfoChangeExportRpcImpl -> updateDiagSupplyInfo 系统异常, exception", t);
            return null;
        }
    }

}