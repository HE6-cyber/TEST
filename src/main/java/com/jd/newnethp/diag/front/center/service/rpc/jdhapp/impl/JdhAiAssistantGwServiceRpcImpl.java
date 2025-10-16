package com.jd.newnethp.diag.front.center.service.rpc.jdhapp.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.jdhapp.JdhAiAssistantGwServiceRpc;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.message.sdk.dto.ai.AiMainSuitResponse;
import com.jdh.message.sdk.service.gw.JdhAiAssistantGwService;
import com.jdh.trade.basis.base.ResultBuilder;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * @Author liliting1
 * @Date 2023/9/19
 * @Description:
 * @Version 1.0
 */
@Service
public class JdhAiAssistantGwServiceRpcImpl implements JdhAiAssistantGwServiceRpc {

    private static final Logger logger = LogUtil.getLogger(JdhAiAssistantGwServiceRpcImpl.class);

    @Resource
    private JdhAiAssistantGwService jdhAiAssistantGwService;

    @Override
    public AiMainSuitResponse queryAiMainSuitAndPatientId(Map map) {
        Object o = map.get("userPin");
        logger.info("JdhAiAssistantGwServiceRpcImpl-->queryAiMainSuitAndPatientId,param={}", JsonUtil.toJSONString(map));
        try {
            ResultBuilder<AiMainSuitResponse> resultBuilder = jdhAiAssistantGwService.queryAiMainSuit(map);
            logger.info("JdhAiAssistantGwServiceRpcImpl-->queryAiMainSuitAndPatientId,result={}", JsonUtil.toJSONString(resultBuilder));
            if(resultBuilder != null && "0".equals(resultBuilder.getCode().toString()) && resultBuilder.getData() != null){
                return resultBuilder.getData();
            }
        } catch (Exception e) {
            logger.error("JdhAiAssistantGwServiceRpcImpl-->queryAiMainSuitAndPatientId exception", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMONRPC_ERROR,
                    System.currentTimeMillis(),
                    String.format("查询ai主诉和患者信息异常,traceId=%s,userPin=%s", MDC.get("PFTID"),o));
      }
        return null;
    }
}
