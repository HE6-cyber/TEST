package com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.MessageCenterExportRpc;
import com.jd.newnethp.diag.message.center.export.MessageCenterExport;
import com.jd.newnethp.diag.message.center.export.dto.msgcenter.StandardJdPushMessageDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 消息中心接口
 *
 * @author zhangna12
 * @date 2020-06-02
 */
@Service
public class MessageCenterExportRpcImpl implements MessageCenterExportRpc {
    private static final Logger logger = LoggerFactory.getLogger(MessageCenterExportRpcImpl.class);

    /**
     * Field messageCenterExport
     */
    @Resource
    private MessageCenterExport messageCenterExport;

    @Override
    @JProfiler(jKey = "front.center.rpc.MessageCenterExportRpcImpl.sendJdPushMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendJdPushMessage(StandardJdPushMessageDTO messageDTO) {
        logger.info("MessageCenterExportRpcImpl -> sendJdPushMessage, messageDTO={}", JsonUtil.toJSONString(messageDTO));
        try {
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl.MessageCenterExportRpcImpl.sendJdPushMessage");
            Result<Boolean> jsfResult = messageCenterExport.sendJdPushMessage(rxClientDTO, messageDTO);
            logger.info("MessageCenterExportRpcImpl -> sendJdPushMessage, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && jsfResult.getData()!=null) {
                if(BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())){
                    return jsfResult.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("MessageCenterExportRpcImpl -> sendJdPushMessage,error", e);
        }
        return Boolean.FALSE;
    }

}