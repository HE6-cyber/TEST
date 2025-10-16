package com.jd.newnethp.diag.front.center.service.rpc.bositengGame;

import com.jd.healthy.amos.patient.service.export.diag.domain.dto.ExternalConnectorDTO;

/**
 * @Classname ExternalConnectorServiceExportRpc
 * @Description 博斯腾训练数据
 * @Date 2024/3/18 6:03 下午
 * @Created by xuheng
 */
public interface ExternalConnectorServiceExportRpc {
    /**
     *
     * @param request 请求入参
     * @return 结果
     */
    Boolean externalConnectorApi(ExternalConnectorDTO request);
}
