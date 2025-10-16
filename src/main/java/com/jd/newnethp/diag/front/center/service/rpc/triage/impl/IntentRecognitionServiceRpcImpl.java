package com.jd.newnethp.diag.front.center.service.rpc.triage.impl;

import com.jd.health.triage.api.domain.AITriageRequestBo;
import com.jd.health.triage.api.domain.AITriageResultBo;
import com.jd.health.triage.api.domain.IntentRequestBo;
import com.jd.health.triage.api.domain.IntentResultBo;
import com.jd.health.triage.api.response.ServiceResponse;
import com.jd.health.triage.api.service.IntelligentTriageService;
import com.jd.health.triage.api.service.IntentRecognitionService;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.triage.IntentRecognitionServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 购药意图识别
 * author zhangshaodi
 * @link https://cf.jd.com/pages/viewpage.action?pageId=563907904
 *
 * @date 2022/8/24 18:00
 */
@Service
public class IntentRecognitionServiceRpcImpl implements IntentRecognitionServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private IntentRecognitionService intentRecognitionService;
    @Override
    @JProfiler(jKey = "com.jd.health.triage.api.service.IntentRecognitionService.getIntentResult", mState = {JProEnum.TP, JProEnum.FunctionError})
    public IntentResultBo getIntentResult(String userPin,Long orderId, String diseaseDesc) {
        try {
            IntentRequestBo intentRequestBo = new IntentRequestBo();
            intentRequestBo.setDiseaseDesc(diseaseDesc);
            intentRequestBo.setOrderId(orderId);
            logger.info("IntentRecognitionServiceRpcImpl-->getIntentResult intentRequestBo={}", JsonUtil.toJSONString(intentRequestBo));
            ServiceResponse<IntentResultBo> intentResult = intentRecognitionService.getIntentResult(intentRequestBo);
            logger.info("IntentRecognitionServiceRpcImpl-->getIntentResult intentResult={}", JsonUtil.toJSONString(intentResult));
            if(intentResult != null && intentResult.getCode() ==0 && intentResult.getData() != null){
                return intentResult.getData();
            }
        }catch (Exception e){
            logger.error("IntentRecognitionServiceRpcImpl->getIntentResult-> Error!",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.INTENT_RECOGNITION_SERVICE_GET_INTENT_RESULT,
                    System.currentTimeMillis(),
                    String.format("购药意图识别异常。活动id=%s,userPin=%s",MDC.get(SystemConstant.RX_LOGID),userPin));
        }
        return null;
    }
}
