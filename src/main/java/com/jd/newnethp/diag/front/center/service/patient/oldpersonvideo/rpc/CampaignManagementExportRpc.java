package com.jd.newnethp.diag.front.center.service.patient.oldpersonvideo.rpc;

import com.jd.newnethp.diag.man.center.export.dto.StopServiceDTO;

/**
 * 查询停诊状态
 *
 * @author wangyongpeng11
 * @date 2019-12-30 15:13
 */
public interface CampaignManagementExportRpc {
    /**
     * 查询停诊状态
     *
     * @return StopServiceDTO
     */
    StopServiceDTO getStopDiagStatus();
}
