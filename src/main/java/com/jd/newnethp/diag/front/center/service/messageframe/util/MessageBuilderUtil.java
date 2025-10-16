package com.jd.newnethp.diag.front.center.service.messageframe.util;

import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jdh.nethp.message.frame.domain.BuildMsgResult;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-02-24 10:19
 */
@Component
public class MessageBuilderUtil {
    /**
     * 日志
     */
    private final static Logger logger = LogUtil.getLogger(MessageBuilderUtil.class);

    /**
     * 消息框架
     */
    @Autowired
    private MessageFrameUtil messageFrameUtil;


    @AngelEyeInvoker(description="构建测试消息")
    public BuildMsgResult buildMsgBodyByEvent(SendMessageData sendMessageData){
        logger.info("MessageBuilderUtil 构建消息体,param:{}", JsonUtil.toJSONString(sendMessageData));
        BuildMsgResult result=messageFrameUtil.buildMsgBodyByEvent(sendMessageData);
        logger.info("MessageBuilderUtil 构建消息体,result:{}",JsonUtil.toJSONString(result));
        return result;
    }
}
