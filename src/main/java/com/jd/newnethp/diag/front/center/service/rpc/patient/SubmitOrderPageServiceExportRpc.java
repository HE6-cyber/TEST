package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/9/24 17:14
 */
public interface SubmitOrderPageServiceExportRpc {
    /**
     * 查权益卡片
     * @param userPin
     * @param cardScene
     * @return
     */
    ShowSkuInfoDTO getSubmitOrderCardInfo(String userPin, Integer cardScene);
}
