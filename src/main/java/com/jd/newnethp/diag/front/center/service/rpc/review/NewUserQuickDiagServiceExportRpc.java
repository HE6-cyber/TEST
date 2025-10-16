package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.newnethp.diag.review.center.export.dto.QuickDiagNewUserDataDTO;

/**
 * 极速新人判断服务RPC
 *
 * @author pengdeman
 * @date 2025/04/27 16:29
 */
public interface NewUserQuickDiagServiceExportRpc {

    /**
     * 通过参数查询非极速新人规则订单信息，有返回信息证明不是极速新人
     * @param usageScenario 使用场景：调用时使用自己的场景code，不要复制代码使用已有场景code，用来统计流量
     * @param param 入参
     * @return 返回信息
     */
    QuickDiagNewUserDataDTO queryNotQuickDiagNewUserInfo(String usageScenario, QuickDiagNewUserDataDTO param);
}
