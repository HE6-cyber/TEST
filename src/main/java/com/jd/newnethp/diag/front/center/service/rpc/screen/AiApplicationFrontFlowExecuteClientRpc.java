package com.jd.newnethp.diag.front.center.service.rpc.screen;

import com.jd.nethp.ai.export.service.psy.param.AiPsyRobotExecuteParam;
import com.jdh.application.front.param.flow.FlowExecuteClientParam;

/**
 * @author lijinzhao6
 * @description: AI对话
 * @date 2024/3/14 20:14
 */
public interface AiApplicationFrontFlowExecuteClientRpc {


    /**
     * AI对话接口
     *
     * @param param
     * @return
     */
    Boolean aiApplicationFrontFlowExecute(FlowExecuteClientParam param);

    /**
     * ai对话接口-new
     * @param param
     * @return
     */
    Boolean llmBusinessExecute(AiPsyRobotExecuteParam param);

}
