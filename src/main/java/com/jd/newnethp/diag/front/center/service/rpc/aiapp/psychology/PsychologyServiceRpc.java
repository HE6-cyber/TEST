package com.jd.newnethp.diag.front.center.service.rpc.aiapp.psychology;

import java.util.List;

public interface PsychologyServiceRpc {

    /**
     * 根据userPin和流程Id查询猜你想问接口的结果
     * @param userPin
     * @param itemId
     * @return
     */
    List<String> getGuessWantInfo(String userPin, Long itemId);

}
