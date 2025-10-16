package com.jd.newnethp.diag.front.center.service.patient.sensitive.rpc;

import com.jd.newnethp.diag.front.center.service.patient.sensitive.param.AiSensitiveDiagSessionParam;

import java.util.List;

/**
 * AI脱敏服务
 *
 * @author dupenglun
 * @date 2021-12-15 18:27
 */
public interface SensitiveHttp {

    /**
     * 问诊单会话脱敏
     * @param aiSensitiveDiagSessionParams
     * @return
     */
    List<AiSensitiveDiagSessionParam> diagSessionSensitive(List<AiSensitiveDiagSessionParam> aiSensitiveDiagSessionParams);
}
