package com.jd.newnethp.diag.front.center.service.rpc.jdhapp;

import com.jdh.message.sdk.dto.ai.AiMainSuitResponse;

import java.util.Map;

/**
 * @Author liliting1
 * @Date 2023/9/19
 * @Description:
 * @Version 1.0
 */
public interface JdhAiAssistantGwServiceRpc {


    AiMainSuitResponse queryAiMainSuitAndPatientId(Map map);
}
