package com.jd.newnethp.diag.front.center.service.rpc.aiapp.cbt.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.nethp.ai.export.service.gw.cbt.CBTChatGwExport;
import com.jd.nethp.ai.export.service.gw.cbt.dto.CBTChatInfoDTO;
import com.jd.nethp.ai.export.service.gw.cbt.param.CBTChatParam;
import com.jd.newnethp.diag.front.center.service.rpc.aiapp.cbt.CBTChatRpc;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhangchenjian1
 * @since 2024/4/16
 */
public class CBTChatRpcImpl implements CBTChatRpc {
    
    @Resource
    private CBTChatGwExport chatGwExport;

    @Override
    public Long chat(CBTChatParam param) {
        Map map = new HashMap<>();
        JsfResult<CBTChatInfoDTO> chat = chatGwExport.chat(map);
//        JsfResult<CBTChatInfoDTO> chat = chatGwExport.chat(map);
        return 0L;
    }
}
