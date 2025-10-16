package com.jd.newnethp.diag.front.center.service.rpc.triage;

import com.jd.health.triage.api.domain.AITriageRequestBo;
import com.jd.health.triage.api.domain.AITriageResultBo;
import com.jd.health.triage.api.domain.IntentResultBo;

/**
 * 购药意图识别
 * author zhangshaodi
 *
 * @date 2022/8/24 17:58
 */
public interface IntentRecognitionServiceRpc {

    IntentResultBo getIntentResult(String userPin,Long orderId,String diseaseDesc);
}
