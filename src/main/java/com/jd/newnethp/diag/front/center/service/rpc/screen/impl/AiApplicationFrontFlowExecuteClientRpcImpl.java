package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.ai.export.service.psy.AiPsychologyRobotExportClientService;
import com.jd.nethp.ai.export.service.psy.param.AiPsyRobotExecuteParam;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.screen.AiApplicationFrontFlowExecuteClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.application.front.client.flow.AiApplicationFrontFlowExecuteClient;
import com.jdh.application.front.dto.flow.FlowExecuteResponse;
import com.jdh.application.front.param.flow.FlowExecuteClientParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author lijinzhao6
 * @description: AiApplicationFrontFlowExecuteClientRpc
 * @date 2024/3/14 20:17
 */
@Service
public class AiApplicationFrontFlowExecuteClientRpcImpl implements AiApplicationFrontFlowExecuteClientRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private AiApplicationFrontFlowExecuteClient aiApplicationFrontFlowExecuteClient;

    @Autowired
    private AiPsychologyRobotExportClientService aiPsychologyRobotExportClientService;


    @JProfiler(jKey = "rpc.screen.AiApplicationFrontFlowExecuteClientRpcImpl.aiApplicationFrontFlowExecute", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Boolean aiApplicationFrontFlowExecute(FlowExecuteClientParam param) {
        logger.info("AiApplicationFrontFlowExecuteClientRpcImpl.aiApplicationFrontFlowExecute -> param={}", JsonUtil.toJSONString(param));
        if (param == null || StringUtil.isBlank(param.getPin())) {
            return Boolean.FALSE;
        }
        final JsfResult<FlowExecuteResponse> jsfResult = aiApplicationFrontFlowExecuteClient.aiApplicationFlowExecute(param, getNhpClientInfo());
        logger.info("ScreenToolExportRpcImpl#countScreen -> result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData().getSuccess();
        }
        return Boolean.FALSE;
    }

    @Override
    @JProfiler(jKey = "rpc.screen.AiApplicationFrontFlowExecuteClientRpcImpl.llmBusinessExecute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean llmBusinessExecute(AiPsyRobotExecuteParam param) {
        logger.info("AiApplicationFrontFlowExecuteClientRpcImpl.llmBusinessExecute -> param={}", JsonUtil.toJSONString(param));
        if (param == null || StringUtil.isBlank(param.getPin())) {
            return Boolean.FALSE;
        }
        final JsfResult<Boolean> jsfResult = aiPsychologyRobotExportClientService.llmBusinessExecute(param, getNhpClientInfo());
        logger.info("AiApplicationFrontFlowExecuteClientRpcImpl.llmBusinessExecute -> result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return Boolean.FALSE;
    }


    private NhpClientInfo getNhpClientInfo() {
        final NhpClientInfo nhpClientInfo = new NhpClientInfo();
        nhpClientInfo.setAppCode(FrontConstant.APP_NAME);
        nhpClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        nhpClientInfo.setAppToken(FrontConstant.APP_NAME);
        return nhpClientInfo;
    }

}
