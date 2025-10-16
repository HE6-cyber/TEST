package com.jd.newnethp.diag.front.center.service.rpc.triage;

import com.jd.newnethp.diag.export.triage.dto.LatestReferralApplyDTO;
import com.jd.newnethp.diag.export.triage.dto.TransferApplyDTO;

/**
 * @Author zhangqi1011
 * @Date 2022/8/23 10:19
 * @PackageName:com.jd.newnethp.diag.front.center.service.rpc.triage
 * @ClassName: TriageInfoServiceRpc
 * @Description: 转诊信息服务
 * @Version 1.0
 */
public interface TriageInfoServiceRpc {


    /**
     *
     * @param userPin
     * @param orderId
     * @return
     */
    TransferApplyDTO getTransferApplyByOrderIdAndUserPin(String userPin, Long orderId);


    /**
     *
     * @return
     */
    LatestReferralApplyDTO queryDiagLatestTransferApplyInfo(String userPin, Long orderId);

}
