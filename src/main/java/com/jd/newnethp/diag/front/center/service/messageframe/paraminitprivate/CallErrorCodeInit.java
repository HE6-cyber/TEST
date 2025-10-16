package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 发送优惠券详情
 *
 * @author liujiangshan
 * @date 2021-04-12 18:27
 */
@Service
public class CallErrorCodeInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(CallErrorCodeInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            Map<String, Object> param= sendMessageData.getParam();
            return param.get(MessageConstants.MSG_PARAM_CALL_ERROR);
        } catch (Exception de) {
            logger.error("CouponDetailParamInit#initData -> has error", de);
            return new Object();
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.CALL_ERROR_CODE_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.CALL_ERROR_CODE_INIT.getKey();
    }

}