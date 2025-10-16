package com.jd.newnethp.diag.front.center.service.rpc.aiapp.psychology.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.ai.export.service.psy.AiPsychologyRobotExportClientService;
import com.jd.nethp.ai.export.service.psy.param.AiPsyRobotQueryGuessParam;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.psychology.PsychologyServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author lijinzhao6
 * @description: PsychologyServiceRpc
 * @date 2024/10/25 14:12
 */
@Slf4j
@Service
public class PsychologyServiceRpcImpl implements PsychologyServiceRpc {

    @Autowired
    private AiPsychologyRobotExportClientService aiPsychologyRobotExportClientService;

    /**
     * 应用
     */
    public final static String APP_NAME = "(J-dos)newnethpfront";

    @Override
    @JProfiler(jKey = "PsychologyServiceRpcImpl.getGuessWantInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<String> getGuessWantInfo(String userPin, Long itemId) {
        log.info("PsychologyServiceRpcImpl#getGuessWantInfo -> userPin={}, itemId={}", userPin, itemId);
        if (StringUtil.isBlank(userPin) || Objects.isNull(itemId)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        AiPsyRobotQueryGuessParam aiPsyRobotQueryGuessParam = new AiPsyRobotQueryGuessParam();
        aiPsyRobotQueryGuessParam.setPin(userPin);
        aiPsyRobotQueryGuessParam.setScreenItemId(itemId);

        NhpClientInfo nhpClientInfo = new NhpClientInfo();
        nhpClientInfo.setClientIp(IpUtil.getInet4AddressNoException());
        nhpClientInfo.setAppCode(FrontConstant.JDOS_APP_NAME_UMP);
        nhpClientInfo.setAppToken(FrontConstant.APP_ID);

        // 调用猜你想问杰夫接口
        JsfResult<List<String>> guessWantResult =  aiPsychologyRobotExportClientService.queryPsyRobotGuessData(aiPsyRobotQueryGuessParam, nhpClientInfo);
        log.info("PsychologyServiceRpcImpl#getGuessWantInfo -> result={}", JsonUtil.toJSONString(guessWantResult));

        if (Objects.nonNull(guessWantResult) && BusinessErrorCode.SUCCESS.getCode().equals(guessWantResult.getCode())) {
            return guessWantResult.getData();
        } else {
            throw new BusinessException(BusinessErrorCode.JSF_CALL_ERROR);
        }
    }
}
