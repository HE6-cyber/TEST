package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.newnethp.trade.center.export.core.dto.SignInfoDTO;

import java.util.List;

/**
 * @author pengdeman
 */
public interface DiagSignInfoExportRpc {

    /**
     * 电话问诊-查询补充的主诉资料
     *
     * @param diagId
     * @return
     */
    List<SignInfoDTO> querySupplementDisease(Long diagId);
}
