package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.VenderEmum;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
* @ClassName : AnDingVenderNameInit
* @Description :  安定venderName初始化
* @Author : ext.guoshuai5
* @Date: 2022/7/1 16:14
*/
@Deprecated
@Service
public class AnDingVenderNameInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(AnDingVenderNameInit.class);


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            ChatMessage chatMessage = (ChatMessage) sendMessageData.getParam().get("chatMessage");
            Long venderId = chatMessage.getBody().getChatinfo().getVenderId();
            return VenderEmum.fromVenderId(venderId).getVenderName();
        } catch (Exception de) {
            logger.error("AnDingVenderNameInit#initData -> has error", de);
            return "";
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.ANDING_VENDER_NAME_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.ANDING_VENDER_NAME_INIT.getKey();
    }

}