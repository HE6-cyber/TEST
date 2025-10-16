package com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc;

import com.jd.newnethp.diag.message.center.export.dto.dongdong.EventMessage;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.*;

/**
 * 消息中心消息发送 rpc
 * https://cf.jd.com/pages/viewpage.action?pageId=378535683
 *
 * @author yinqikuo
 * @date 2020-11-05 14:06
 */
public interface MsgChannelExportRpc {
    /**
     * jdpush消息发送
     *
     * @param msgChannelDTO
     * @return
     */
    Boolean sendJdPushMsg(JdPushMsgChannelDTO msgChannelDTO);

    /**
     * 发送微信公众号消息
     *
     * @param msgChannelDTO
     * @return
     */
    Boolean sendWeChatMsg(WeChatMsgChannelDTO msgChannelDTO);

    /**
     * 发送咚咚消息
     *
     * @param msgChannelDTO
     * @return
     */
    Boolean sendDongDongMsg(DongDongMsgChannelDTO msgChannelDTO);
    /**
     * 发送咚咚消息
     *
     * @param msgChannelDTO
     * @return
     */
    Boolean sendDongDongMsgNew(DongDongMsgChannelDTO msgChannelDTO);

    DongDongRetDTO sendDongDongMsgNewReturn(DongDongMsgChannelDTO msgChannelDTO);

    /**
     * 发送短信
     *
     * @param msgChannelDTO
     * @return
     */
    Boolean sendSmsMsg(SmsMsgChannelDTO msgChannelDTO);

    /**
     * @param wechatMqMsgChannelDTO
     * @return
     */
    Boolean sendWechatCustomMsg(WechatMqMsgChannelDTO wechatMqMsgChannelDTO);


    Boolean sendEventMessage(EventMessage eventMessage);
}
