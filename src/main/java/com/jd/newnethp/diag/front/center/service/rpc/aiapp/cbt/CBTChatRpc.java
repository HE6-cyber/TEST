package com.jd.newnethp.diag.front.center.service.rpc.aiapp.cbt;

import com.jd.nethp.ai.export.service.gw.cbt.param.CBTChatParam;
import com.jd.nethp.algorithm.engineering.dispatch.export.param.PredictReceptionTimeParam;

/**
 * @author zhangchenjian1
 * @since 2024/4/16
 */
public interface CBTChatRpc {

    /**
     * CBTMODEL获取消息
     * @param param
     * @return
     */
    Long chat(CBTChatParam param);

}
