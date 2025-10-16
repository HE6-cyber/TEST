package com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.MsgChannelExportRpc;
import com.jd.newnethp.diag.message.center.export.MsgChannelExport;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.EventMessage;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.*;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 消息中心消息发送 rpc
 * https://cf.jd.com/pages/viewpage.action?pageId=378535683
 *
 * @author yinqikuo
 * @date 2020-11-05 14:09
 */
@Service
public class MsgChannelExportRpcImpl implements MsgChannelExportRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 消息发送远程接口
     */
    @Autowired
    private MsgChannelExport msgChannelExport;

    /**
     * jdpush消息发送
     *
     * @param msgChannelDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.impl.MsgChannelExportRpcImpl.sendJdPushMsg", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendJdPushMsg(JdPushMsgChannelDTO msgChannelDTO) {
        logger.info("MsgChannelExportRpcImpl-->sendJdPushMsg rpc, jdPushMsgChannelDTO={}", JsonUtil.toJSONString(msgChannelDTO));
        Result<Boolean> result = msgChannelExport.sendJdPushMsg(ClientUtil.getRxClientDTO(null), msgChannelDTO);
        logger.info("MsgChannelExportRpcImpl-->sendJdPushMsg rpc result={}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {

            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 发送微信公众号消息
     *
     * @param msgChannelDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.impl.MsgChannelExportRpcImpl.sendWeChatMsg", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendWeChatMsg(WeChatMsgChannelDTO msgChannelDTO) {
        logger.info("MsgChannelExportRpcImpl-->sendWeChatMsg rpc, weChatMsgChannelDTO={}", JsonUtil.toJSONString(msgChannelDTO));
        Result<Boolean> result = msgChannelExport.sendWeChatMsg(ClientUtil.getRxClientDTO(null), msgChannelDTO);
        logger.info("MsgChannelExportRpcImpl-->sendWeChatMsg rpc result={}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {

            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 发送咚咚消息
     *
     * @param msgChannelDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.impl.MsgChannelExportRpcImpl.sendDongDongMsg", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendDongDongMsg(DongDongMsgChannelDTO msgChannelDTO) {
        logger.info("MsgChannelExportRpcImpl-->sendDongDongMsg rpc, dongDongMsgChannelDTO={}", JsonUtil.toJSONString(msgChannelDTO));
        Result<Boolean> result = msgChannelExport.sendDongDongMsgBydiagId(ClientUtil.getRxClientDTO(null), msgChannelDTO);
        logger.info("MsgChannelExportRpcImpl-->sendDongDongMsg rpc result={}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {

            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
    /**
     * 发送咚咚消息
     *
     * @param msgChannelDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.impl.MsgChannelExportRpcImpl.sendDongDongMsgNew", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendDongDongMsgNew(DongDongMsgChannelDTO msgChannelDTO) {
        logger.info("MsgChannelExportRpcImpl-->sendDongDongMsgNew rpc, dongDongMsgChannelDTO={}", JsonUtil.toJSONString(msgChannelDTO));
        Result<Boolean> result = msgChannelExport.sendDongDongMsg(ClientUtil.getRxClientDTO(null), msgChannelDTO);
        logger.info("MsgChannelExportRpcImpl-->sendDongDongMsgNew rpc result={}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {

            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
    /**
     * 发送咚咚消息
     *
     * @param msgChannelDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.MsgChannelExportRpcImpl.sendDongDongMsgNewReturn", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DongDongRetDTO sendDongDongMsgNewReturn(DongDongMsgChannelDTO msgChannelDTO) {
        logger.info("MsgChannelExportRpcImpl-->sendDongDongMsgNewReturn rpc, dongDongMsgChannelDTO={}", JsonUtil.toJSONString(msgChannelDTO));
        Result<DongDongRetDTO> result = msgChannelExport.sendDongDongMsgNew(ClientUtil.getRxClientDTO(null), msgChannelDTO);
        logger.info("MsgChannelExportRpcImpl-->sendDongDongMsgNewReturn rpc result={}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {

            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
    /**
     * 发送短信
     *
     * @param msgChannelDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.impl.MsgChannelExportRpcImpl.sendSmsMsg", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendSmsMsg(SmsMsgChannelDTO msgChannelDTO) {
        logger.info("MsgChannelExportRpcImpl-->sendSmsMsg rpc, msgChannelDTO={}", JsonUtil.toJSONString(msgChannelDTO));
        Result<Boolean> result = msgChannelExport.sendSmsMsg(ClientUtil.getRxClientDTO(null), msgChannelDTO);
        logger.info("MsgChannelExportRpcImpl-->sendSmsMsg rpc result={}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {

            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.impl.MsgChannelExportRpcImpl.sendWechatCustomMsg", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendWechatCustomMsg(WechatMqMsgChannelDTO wechatMqMsgChannelDTO) {
        try {
            RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
            logger.info("MsgChannelExportRpcImpl->sendWechatCustomMsg rpc call param rxClientDTO:{},wechatMqMsgChannelDTO:{}", JsonUtil.toJSONString(rxClientDTO), JsonUtil.toJSONString(wechatMqMsgChannelDTO));
            Result<Boolean> result = msgChannelExport.sendWechatCustomMsg(rxClientDTO, wechatMqMsgChannelDTO);
            logger.info("MsgChannelExportRpcImpl->sendWechatCustomMsg rpc call result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("MsgChannelExportRpcImpl-->sendWechatCustomMsg,cause error", e);
        }
        return false;
    }

    @Override
    public Boolean sendEventMessage(EventMessage eventMessage) {
        logger.info("MsgChannelExportRpcImpl-->sendEventMessage rpc, eventMessage={}", JsonUtil.toJSONString(eventMessage));
        Result<Boolean> result = msgChannelExport.sendEventMessage(ClientUtil.getRxClientDTO(null), eventMessage);
        logger.info("MsgChannelExportRpcImpl-->sendEventMessage rpc result={}", JsonUtil.toJSONString(result));
        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {
            return result.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }
}
