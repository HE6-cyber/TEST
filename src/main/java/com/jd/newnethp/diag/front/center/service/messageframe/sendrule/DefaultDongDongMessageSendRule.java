package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.springframework.stereotype.Component;

/**
 * 发送咚咚消息默认规则
 */
@Component("defaultDongDongMessageSendRule")
public class DefaultDongDongMessageSendRule extends AbstractSendMsgRule {

    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        return true;
    }

}