package com.jd.newnethp.diag.front.center.service.patient.order.rpc;

import com.jd.newnethp.order.center.deal.export.param.SnapshotParam;
import com.jd.newnethp.order.center.query.export.param.snapshot.DiagSnapshotInfo;
import com.jd.newnethp.order.center.query.export.param.snapshot.QueryDiagSnapshotParam;

import java.util.List;

public interface OrderExportRpc {


    /**
     * 快照信息
     *
     * @param var1
     * @return
     */
    Boolean snapshotOrder(SnapshotParam var1);

    /**
     * 查询问诊快照
     *
     * @param param
     * @return
     */
    List<DiagSnapshotInfo> queryDiagSnapshotListByDiagId(QueryDiagSnapshotParam param);
}

