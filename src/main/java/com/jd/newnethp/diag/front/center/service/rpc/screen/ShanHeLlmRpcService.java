package com.jd.newnethp.diag.front.center.service.rpc.screen;


import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;

/**
 *
 * @author zhoudalin1
 * @date 2024-05-31 14:43 2024-05-31 15:39
 */
public interface ShanHeLlmRpcService {

    /**
     *
     * @param completionsRequest
     * @return
     */
    ShanHeLlmCompletionsDto llmCompletionsCall(ShanHeLlmCompletionsRequest completionsRequest);
}
