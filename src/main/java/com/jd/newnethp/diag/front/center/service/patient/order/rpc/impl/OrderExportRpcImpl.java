package com.jd.newnethp.diag.front.center.service.patient.order.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderExportRpc;
import com.jd.newnethp.order.center.deal.export.param.SnapshotParam;
import com.jd.newnethp.order.center.deal.export.service.OrderExport;
import com.jd.newnethp.order.center.query.export.DiagInfoExport;
import com.jd.newnethp.order.center.query.export.param.snapshot.DiagSnapshotInfo;
import com.jd.newnethp.order.center.query.export.param.snapshot.QueryDiagSnapshotParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订单快照
 */
@Service
public class OrderExportRpcImpl implements OrderExportRpc {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());


    @Autowired
    private OrderExport orderExport;

    @Autowired
    private DiagInfoExport diagInfoExport;

    @Override
    public Boolean snapshotOrder(SnapshotParam snapshotParam) {
        logger.info("OrderExportRpcImpl-->snapshotOrder, snapshotParam={}", JsonUtil.toJSONString(snapshotParam));
        NhpClientInfo nhpClientInfo = ClientUtil.buildNhpClientInfo();
        JsfResult<Boolean> result = orderExport.snapshotOrder(snapshotParam, nhpClientInfo);
        logger.info("OrderExportRpcImpl-->snapshotOrder, result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        logger.info("OrderExportRpcImpl-->snapshotOrder errorMsg:{}", JsonUtil.toJSONString(rpcResultErrorCode));
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }

    @Override
    public List<DiagSnapshotInfo> queryDiagSnapshotListByDiagId(QueryDiagSnapshotParam param) {
        logger.info("OrderExportRpcImpl-->queryDiagSnapshotListByDiagId, snapshotParam={}", JsonUtil.toJSONString(param));
        NhpClientInfo nhpClientInfo = ClientUtil.buildNhpClientInfo();
        JsfResult<List<DiagSnapshotInfo>> result = diagInfoExport.queryDiagSnapshotListByDiagId(param, nhpClientInfo);
        logger.info("OrderExportRpcImpl-->queryDiagSnapshotListByDiagId, result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
        logger.info("OrderExportRpcImpl-->queryDiagSnapshotListByDiagId errorMsg:{}", JsonUtil.toJSONString(rpcResultErrorCode));
        throw BusinessException.asBusinessException(rpcResultErrorCode);
    }
}
