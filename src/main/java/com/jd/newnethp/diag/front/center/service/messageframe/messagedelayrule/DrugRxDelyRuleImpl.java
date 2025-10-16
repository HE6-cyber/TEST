package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.SessionRoundSendMessageHours;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;

@Component("drugRxDely")
public class DrugRxDelyRuleImpl implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(DrugRxDelyRuleImpl.class);

    @Resource
    private DuccUtil duccUtil;

    private static final Long SEND_TIME = null;

    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        String sendSms = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_RX_SEND_SMS_HOURS,"");
        logger.info("DrugRxDelyRuleImpl-->executeRule--sendSmsConfig:{}",sendSms);
        if(StringUtil.isBlank(sendSms)){
            return SEND_TIME;
        }
        SessionRoundSendMessageHours sendMessageHours = JsonUtil.parseObject(sendSms,SessionRoundSendMessageHours.class);
        // 现在的时间 现在这个时间就是接诊时间
        Date replayTime = new Date();
        Instant instant = replayTime.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();

        LocalDateTime localReplayTime = instant.atZone(zoneId).toLocalDateTime();
        // 现在的时间加上持续时间
        LocalDateTime localDateTimeFuture = localReplayTime.plusHours(sendMessageHours.getDelayHours());
        return getSendTime(localReplayTime,localDateTimeFuture,sendMessageHours.getNotSendHours());
    }

    private Long getSendTime(LocalDateTime localReplayTime,LocalDateTime localDateTimeFuture,List<Integer> notSendHours){
        // 包含不发送+1小时
        if(notSendHours.contains(localDateTimeFuture.getHour())){
            return getSendTime(localReplayTime,localDateTimeFuture.plusHours(1),notSendHours);
        }
        return subTime(localDateTimeFuture,localReplayTime);
    }


    private Long subTime(LocalDateTime time1,LocalDateTime time2){
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zdt = time1.atZone(zoneId);
        Date date1 = Date.from(zdt.toInstant());

        ZonedDateTime zdt1 = time2.atZone(zoneId);
        Date date2 = Date.from(zdt1.toInstant());
        return (date1.getTime()-date2.getTime())/1000;
    }
}
