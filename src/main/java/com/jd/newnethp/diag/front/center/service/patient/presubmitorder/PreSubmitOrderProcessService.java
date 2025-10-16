package com.jd.newnethp.diag.front.center.service.patient.presubmitorder;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.dto.ProcessResult;

/**
 * 预提单前置处理逻辑
 *
 * @author pengdeman
 * @date 2022/4/22
 */
public interface PreSubmitOrderProcessService {

    /**
     * 提单前置预处理
     *
     * @param diagOrderParam 提单参数
     * @return 直接结果
     */
    ProcessResult preSubmitOrderProcess(DiagOrderParam diagOrderParam);
}
