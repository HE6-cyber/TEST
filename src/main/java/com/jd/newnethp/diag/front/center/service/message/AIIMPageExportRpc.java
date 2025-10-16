package com.jd.newnethp.diag.front.center.service.message;

import com.jd.newnethp.in.diag.export.impage.dto.AIPreDiagCollectionNodesDTO;

/**
 * 待接诊AI问题收集-消息流程
 * @author ：zhangna12
 * @date ：2024/4/8 3:45 下午
 */
public interface AIIMPageExportRpc {

    /**
     * AI诊前信息收集节点变更信息
     */
    Boolean aiPreDiagCollectionProcess(AIPreDiagCollectionNodesDTO param);

    /**
     * AI诊前收集开关
     */
    Boolean aiPreDiagCollectionSwitch(Long diagId, String userPin);

}