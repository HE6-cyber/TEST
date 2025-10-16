package com.jd.newnethp.diag.front.center.service.rpc.medical;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.oplog.center.export.dto.OpExtendsInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OpLogInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OperationLogInfoDTO;
import com.jd.medicine.oplog.center.export.dto.OperationLogInfoQueryDTO;

/**
 * 主数据hbase日志
 *
 * @author chenweixu3
 */
public interface LogExportServiceRpc {

    /**
     * 日志检索
     * @param operationLogInfoQueryDTO
     * @return
     */
    Pagination<OperationLogInfoDTO> getOpLogByQueryPage(OperationLogInfoQueryDTO operationLogInfoQueryDTO) throws BusinessException;

    /**
     * 日志记录
     * @param opLogInfoDTO
     * @param opExtendsInfoDTO
     * @return
     */
    Boolean insertOpLog(OpLogInfoDTO opLogInfoDTO, OpExtendsInfoDTO opExtendsInfoDTO) throws BusinessException;

}