package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.newnethp.diag.review.center.export.dto.BatchNoDiagIdsDTO;

/**
 * @author zhaobaolin1
 * @date 2021-11-29 9:42 下午
 **/
public interface SkuDiagInfoExportRpc {

    /**
     * 查询 大药房 购买批次与问诊单对应关系
     */
    BatchNoDiagIdsDTO getBatchNoDiagIds(String batchNo);
}
