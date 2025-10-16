package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.nethp.task.rule.center.export.marketing.dto.activity.AiAgentDoctorDTO;
import com.jd.nethp.task.rule.center.export.marketing.dto.activity.AiAgentDoctorParamDTO;

/**
 * 学术通ai学术代表查询
 *
 * @author zhangzhuo11
 * @date 2025/6/9 21:13
 */
public interface AiAgentQueryExportServiceRpc {

    AiAgentDoctorDTO queryDoctorAgentSession(AiAgentDoctorParamDTO paramDTO);

}
