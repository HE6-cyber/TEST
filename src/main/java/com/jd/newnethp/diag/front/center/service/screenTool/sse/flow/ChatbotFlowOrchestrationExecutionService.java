package com.jd.newnethp.diag.front.center.service.screenTool.sse.flow;

import java.util.Map;

/**
 * 流程编排执行service
 */
public interface ChatbotFlowOrchestrationExecutionService {

    /**
     * 编排执行的参数
     * @param processParam
     */
    void   chatBotFlowProcess(Map<String,Object> processParam);




}
