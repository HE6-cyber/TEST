package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.annotation.LogAndUmp;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.task.rule.center.export.marketing.dto.activity.AiAgentDoctorDTO;
import com.jd.nethp.task.rule.center.export.marketing.dto.activity.AiAgentDoctorParamDTO;
import com.jd.nethp.task.rule.center.export.marketing.query.AiAgentQueryExportService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.AiAgentQueryExportServiceRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * AiAgentQueryExportServiceRpc
 *
 * @author zhangzhuo11
 * @date 2025/6/9 21:16
 */
@Slf4j
@Service
public class AiAgentQueryExportServiceRpcImpl implements AiAgentQueryExportServiceRpc {

    @Resource
    private AiAgentQueryExportService aiAgentQueryExportService;

    @LogAndUmp(jKey = "AiAgentQueryExportServiceRpc.queryDoctorAgentSession")
    @Override
    public AiAgentDoctorDTO queryDoctorAgentSession(AiAgentDoctorParamDTO paramDTO) {
        log.info("AiAgentQueryExportServiceRpc.queryDoctorAgentSession param={}",JsonUtil.toJSONString(paramDTO));
        JsfResult<AiAgentDoctorDTO> jsfResult = aiAgentQueryExportService.queryDoctorAgentSession(paramDTO);
        log.info("AiAgentQueryExportServiceRpc.queryDoctorAgentSession.jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if(jsfResult == null || jsfResult.getData() == null){
            return null;
        }
        return jsfResult.getData();
    }
}
