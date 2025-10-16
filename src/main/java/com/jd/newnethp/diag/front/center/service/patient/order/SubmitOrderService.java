package com.jd.newnethp.diag.front.center.service.patient.order;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.VideoDiagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.QuickVideoDiagResultDTO;

/**
 * 提单服务
 *
 * @author yinqikuo
 * @date 2021-01-04 21:27
 */
public interface SubmitOrderService {

    /**
     * 药诊店极速视频
     *
     * @param diagOrderParam
     * @return
     */
    QuickVideoDiagResultDTO submitQuickVideoDiagOrderForDrugstore(VideoDiagDTO diagOrderParam);
}
