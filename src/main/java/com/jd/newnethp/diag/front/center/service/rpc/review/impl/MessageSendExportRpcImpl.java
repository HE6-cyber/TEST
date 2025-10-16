package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.MessageSendExportRpc;
import com.jd.newnethp.diag.review.center.export.service.MessageSendExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 消息发送结果情况服务
 *
 * @author zhaobaolin1
 * @date 2021-12-09 11:36 上午
 **/
@Service
public class MessageSendExportRpcImpl implements MessageSendExportRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(MessageSendExportRpcImpl.class);

    @Resource
    private MessageSendExport messageSendExport;

    @Override
    @JProfiler(jKey = "rpc.review.MessageSendExportRpcImpl.getSupplementButtonSentTime", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long getSupplementButtonSentTime(Long diagId) {
        try {
            logger.info("MessageSendExportRpcImpl->getSupplementButtonSentTime,diagId={}", diagId);
            Result<Long> result = messageSendExport.getSupplementButtonSentTime(RxClientUtil.getRxClientDTO(null), diagId);
            logger.info("MessageSendExportRpcImpl->getSupplementButtonSentTime,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("MessageSendExportRpcImpl->getSupplementButtonSentTime,error,diagid={}", diagId);
        }
        return null;
    }
}
