package com.jd.newnethp.diag.front.center.service.rpc.medical.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.oplog.center.export.dto.OpExtendsInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OpLogInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OperationLogInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OperationLogInfoQueryDTO;
import com.jd.medicine.oplog.center.export.service.LogReadExportService;
import com.jd.medicine.oplog.center.export.service.LogRecordExportService;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.medical.LogExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 主数据hbase日志
 *
 * @author chenweixu3
 */
@Service
public class LogExportServiceRpcImpl implements LogExportServiceRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private LogReadExportService logReadExportService;
    @Autowired
    private LogRecordExportService logRecordExportService;
    @Autowired
    private DuccUtil duccUtil;


    @Override
    @JProfiler(jKey = "rpc.medical.LogReadExportService.getOpLogByQueryPage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<OperationLogInfoDTO> getOpLogByQueryPage(OperationLogInfoQueryDTO operationLogInfoQueryDTO) {
        try {
            logger.info("LogExportServiceRpcImpl#getOpLogByQueryPage -> operationLogInfoQueryDTO={}", JsonUtil.toJSONString(operationLogInfoQueryDTO));
            JsfResult<Pagination<OperationLogInfoDTO>> result = logReadExportService.getOpLogByQueryPage(operationLogInfoQueryDTO);
            logger.info("LogExportServiceRpcImpl#getOpLogByQueryPage -> result={}", JsonUtil.toJSONString(result));
            if (result == null) {
                logger.error("LogExportServiceRpcImpl#getOpLogByQueryPage -> result is null");
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return result.getData();
        } catch (Exception e) {
            logger.error("LogExportServiceRpcImpl#getOpLogByQueryPage -> has error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "rpc.medical.LogRecordExportService.insertOpLog", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean insertOpLog(OpLogInfoDTO opLogInfoDTO, OpExtendsInfoDTO opExtendsInfoDTO) {
        try {
            // 是否开启日志记录
            if (!duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.MESSAGE_OP_LOG_SWITCH, false)) {
                logger.info("LogExportServiceRpcImpl#insertOpLog -> 日志记录已关闭");
                return true;
            }
            logger.info("LogExportServiceRpcImpl#insertOpLog -> opLogInfoDTO={}, opExtendsInfoDTO={}", JsonUtil.toJSONString(opLogInfoDTO), JsonUtil.toJSONString(opExtendsInfoDTO));
            JsfResult<Boolean> result = logRecordExportService.insertOpLog(FrontConstant.JDOS_APP_NAME, opLogInfoDTO, opExtendsInfoDTO);
            logger.info("LogExportServiceRpcImpl#insertOpLog -> result={}", JsonUtil.toJSONString(result));
            if (result == null || !result.getData()) {
                logger.error("LogExportServiceRpcImpl#insertOpLog -> result is null");
                throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return result.getData();
        } catch (Exception e) {
            logger.error("LogExportServiceRpcImpl#insertOpLog -> has error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

}