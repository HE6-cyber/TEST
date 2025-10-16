package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * @author chenweixu3
 * @date 2022/1/18 3:47 PM
 **/
@Service
public class SpringWishWordsInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(SpringWishWordsInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            String springWishWords = sendMessageData.getParam().get("words") + "";
            logger.info("SpringWishWordsInit#initData -> springWishWords={}", springWishWords);
            return springWishWords;
        } catch (Exception de) {
            logger.error("SpringWishWordsInit#initData -> has error", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.SPRING_WISH_WORDS_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.SPRING_WISH_WORDS_INIT.getKey();
    }

}