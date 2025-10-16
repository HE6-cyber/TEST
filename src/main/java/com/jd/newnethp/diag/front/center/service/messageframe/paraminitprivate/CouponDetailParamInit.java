package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 发送优惠券详情
 * 暂时不用
 * @author liujiangshan
 * @date 2021-04-12 18:27
 */
//@Service
public class CouponDetailParamInit implements MessageDataInit {

    /**
     * 日志
     */
    private static final Logger logger = LogUtil.getLogger(CouponDetailParamInit.class);

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        try {
            Map<String, Object> param= sendMessageData.getParam();
            return param.get(MessageConstants.MSG_PARAM_COUPON);
        } catch (Exception de) {
            logger.error("CouponDetailParamInit#initData -> has error", de);
            return new Object();
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COUPON_PARAM_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COUPON_PARAM_INIT.getKey();
    }

}