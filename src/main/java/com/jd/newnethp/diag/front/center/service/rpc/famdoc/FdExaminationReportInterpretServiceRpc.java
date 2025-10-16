package com.jd.newnethp.diag.front.center.service.rpc.famdoc;

import com.jdh.medical.famdoc.open.api.service.exam.dto.FdExaminationReportInterpretStatusDto;
import com.jdh.medical.famdoc.open.api.service.request.FdExaminationReportInterpretParam;

public interface FdExaminationReportInterpretServiceRpc {

    /**
     * 获取报告跳转地址
     * @param fdExaminationReportInterpretParam
     * @return
     */
    FdExaminationReportInterpretStatusDto getExaminationReportUrl(FdExaminationReportInterpretParam fdExaminationReportInterpretParam);
}
