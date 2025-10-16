package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.SessionRoundSendMessageHours;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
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
import java.util.Map;

@Component("graphicSessionRoundDely")
public class GraphicSessionRoundDelyRuleImpl implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(GraphicSessionRoundDelyRuleImpl.class);

    @Resource
    private DuccUtil duccUtil;

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    private static final Long SEND_TIME = (long)(60 * 60 * 24 * 2);

    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Map<String,Object> param = sendMessageData.getParam();
        Long diagId = (Long) param.get("diagId");
        String userPin = (String) param.get("userPin");
        DiagQueryParam diagQueryParam = new DiagQueryParam();
        diagQueryParam.setDiagId(diagId);
        DiagInfoDTO diagInfoDTO = null;
        try{
            logger.info("graphicSessionRoundDelyRuleImpl#getDiagInfo -> executeRule.getNethpDiagInfoByDiagId 入参 diagQueryParam:{}", JsonUtil.toJSONString(diagQueryParam));
            diagInfoDTO = orderServiceRpc.getNethpDiagInfoByDiagId(new NhpClientInfo(),diagQueryParam);
            logger.info("graphicSessionRoundDelyRuleImpl#getDiagInfo -> executeRule.getNethpDiagInfoByDiagId 反参 diagId={}, userPin={} 返回 result={}", diagId, userPin, JsonUtil.toJSONStringWithDateFormat(diagInfoDTO));

        }catch (Exception e){
            logger.info("GraphicSessionRoundDelyRuleImpl-->getDiagInfo--error!");
        }
        if(diagInfoDTO == null || diagInfoDTO.getReplyLimitNumbers() == null){
            return SEND_TIME;
        }
        String sendSms = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SESSION_ROUND_SEND_SMS_HOURS,"");
        logger.info("GraphicSessionRoundDelyRuleImpl-->getDiagInfo--sendSmsConfig:{}",sendSms);
        if(StringUtil.isBlank(sendSms)){
            return SEND_TIME;
        }
        SessionRoundSendMessageHours sendMessageHours = JsonUtil.parseObject(sendSms,SessionRoundSendMessageHours.class);
        // 现在的时间 现在这个时间就是接诊时间
        Date replayTime = diagInfoDTO.getDiagnoseStartTime();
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
