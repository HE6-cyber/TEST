package com.jd.newnethp.diag.front.center.service.message.impl;

import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.message.MessagePlatFormExportRpc;
import com.jd.newnethp.diag.message.platform.trigger.MessagePlatFormExport;
import com.jd.newnethp.diag.message.platform.trigger.dto.RequestMessage;
import com.jd.newnethp.diag.message.platform.trigger.dto.ResponseMessage;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 消息平台export接口
 * @author ：zhangna12
 * @date ：2024/4/15 2:39 下午
 */
@Service
public class MessagePlatFormExportRpcImpl implements MessagePlatFormExportRpc {
    private static final Logger log = LoggerFactory.getLogger(MessagePlatFormExportRpcImpl.class);

    @Resource
    private MessagePlatFormExport messagePlatFormExport;

    /**
     * 发送消息
     * 使用场景：待接诊页AI收集患者病情，发送消息
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.MessagePlatFormExportRpcImpl.sendMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ResponseMessage sendMessage(RequestMessage requestMessage) {
        log.info("MessagePlatFormExportRpcImpl -> sendMessage, requestMessage={}", JsonUtil.toJSONString(requestMessage));
        try{
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.MessagePlatFormExportRpcImpl.sendMessage");
            ResponseMessage jsfResult = messagePlatFormExport.sendMessage(rxClientDTO, requestMessage);
            log.info("MessagePlatFormExportRpcImpl -> sendMessage, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            return jsfResult;
        }catch (Throwable t){
            log.error("MessagePlatFormExportRpcImpl -> sendMessage error.", t);
        }
        return null;
    }
}
