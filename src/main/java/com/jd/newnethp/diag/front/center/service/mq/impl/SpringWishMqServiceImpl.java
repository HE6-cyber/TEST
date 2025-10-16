package com.jd.newnethp.diag.front.center.service.mq.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.mq.SpringWishMqService;
import com.jd.newnethp.diag.front.center.service.mq.dto.SpringWishParam;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * 春晚祝福语消息处理
 *
 * @author chenweixu3
 * @date 2022/1/18 1:18 PM
 **/
@Service
public class SpringWishMqServiceImpl implements SpringWishMqService {

    /**
     * logger
     */
    private final static Logger logger = LogUtil.getLogger(SpringWishMqServiceImpl.class);
    private final static Integer JDPUSH_FILTER_BEGIN = 23;
    private final static Integer JDPUSH_FILTER_END = 7;

    @Resource
    private MessageFrameUtil messageFrameUtil;
    @Resource
    private AutoUmpUtil autoUmpUtil;

    @Override
    public Boolean dealSpringWish(SpringWishParam springWishParam) {
        logger.info("SpringWishMqServiceImpl#dealSpringWish -> springWishParam={}", JsonUtil.toJSONString(springWishParam));
        if (springWishParam == null ||
                StringUtils.isBlank(springWishParam.getUserPin()) ||
                StringUtils.isBlank(springWishParam.getWords()) ||
                CollectionUtils.isEmpty(springWishParam.getDiagIdList())
        ) {
            logger.error("SpringWishMqServiceImpl#dealSpringWish -> 参数错误,无法处理,返回true,springWishParam={}", JsonUtil.toJSONString(springWishParam));
            autoUmpUtil.businessAlarm("dealSpringWish_illegalArgs", "logId=" + MDC.get(SystemConstant.RX_LOGID));
            return true;
        }
        boolean result = true;
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("diagEventParam", null);
            param.put("userPin", springWishParam.getUserPin());
            param.put("words", springWishParam.getWords());
            SendMessageData sendMessageData = new SendMessageData();
            sendMessageData.setEvent("nhp_front_spring_wish");
            sendMessageData.setEventType("send_spring_wish");
            for (Long diagId : springWishParam.getDiagIdList()) {
                param.put("diagId", diagId);
                sendMessageData.setParam(param);
                sendMessageData.setBusinessId("front_msg_spring_wish_dd");
                logger.info("SpringWishMqServiceImpl#dealSpringWish -> dd sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                Map<String, MessageSendResultData> ddResult = messageFrameUtil.senMsg(sendMessageData);
                logger.info("SpringWishMqServiceImpl#dealSpringWish -> dd sendResult={}", JsonUtil.toJSONString(ddResult));
                if (!inFilter()) {
                    sendMessageData.setBusinessId("front_msg_spring_wish_jdpush");
                    logger.info("SpringWishMqServiceImpl#dealSpringWish -> jdpush sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                    Map<String, MessageSendResultData> jdpushResult = messageFrameUtil.senMsg(sendMessageData);
                    logger.info("SpringWishMqServiceImpl#dealSpringWish -> jdpush sendResult={}", JsonUtil.toJSONString(jdpushResult));
                }
            }
        } catch (Exception e) {
            logger.error("SpringWishMqServiceImpl#dealSpringWish -> has error", e);
            result = false;
        }
        return result;
    }

    private boolean inFilter() {
        int now = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return now >= JDPUSH_FILTER_BEGIN || now <= JDPUSH_FILTER_END;
    }

}