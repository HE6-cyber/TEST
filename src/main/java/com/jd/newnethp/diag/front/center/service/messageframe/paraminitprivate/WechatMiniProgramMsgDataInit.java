package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.WechatMiniProgramMsgDTO;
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
 * wechatMiniProgramMsgData初始化
 *
 * @author chenweixu3
 * @date 2021-05-13 18:37
 */
@Service
public class WechatMiniProgramMsgDataInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(WechatMiniProgramMsgDataInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        WechatMiniProgramMsgDTO wechatMiniProgramMsgData = null;
        try {
            wechatMiniProgramMsgData = new WechatMiniProgramMsgDTO();
            wechatMiniProgramMsgData.setAppId(sendMessageData.getParam().get("appId") + "");
            wechatMiniProgramMsgData.setWechatMsgId(sendMessageData.getParam().get("wechatMsgId") + "");
            wechatMiniProgramMsgData.setOpenId(sendMessageData.getParam().get("openId") + "");
            wechatMiniProgramMsgData.setContent(sendMessageData.getParam().get("content") + "");
            wechatMiniProgramMsgData.setMediaId(sendMessageData.getParam().get("mediaId") + "");
            wechatMiniProgramMsgData.setTitle(sendMessageData.getParam().get("title") + "");
            wechatMiniProgramMsgData.setDescription(sendMessageData.getParam().get("description") + "");
            wechatMiniProgramMsgData.setUrl(sendMessageData.getParam().get("url") + "");
            wechatMiniProgramMsgData.setThumbUrl(sendMessageData.getParam().get("thumbUrl") + "");
            wechatMiniProgramMsgData.setMiniprogramTitle(sendMessageData.getParam().get("miniprogramTitle") + "");
            wechatMiniProgramMsgData.setPagepath(sendMessageData.getParam().get("pagepath") + "");
            wechatMiniProgramMsgData.setThumbMediaId(sendMessageData.getParam().get("thumbMediaId") + "");
        } catch (DataInitException de) {
            logger.error("WechatMiniProgramMsgDataInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("WechatMiniProgramMsgDataInit#initData -> has error", e);
        }
        logger.info("WechatMiniProgramMsgDataInit#initData -> wechatMiniProgramMsgData={}", JsonUtil.toJSONString(wechatMiniProgramMsgData));
        return wechatMiniProgramMsgData;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_WECHATMINIPROGRAMMSGDATA_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_WECHATMINIPROGRAMMSGDATA_OF_MESSAGE_DATA_INIT.getKey();
    }

}