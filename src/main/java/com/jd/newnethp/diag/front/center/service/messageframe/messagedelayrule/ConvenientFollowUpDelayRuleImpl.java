package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.SessionRoundSendMessageHours;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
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
import java.util.Objects;

/**
 * 便捷复诊二期-B单短信延时规则
 * @author 张凯
 */
@Component("convenientFollowUpDelay")
public class ConvenientFollowUpDelayRuleImpl implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(ConvenientFollowUpDelayRuleImpl.class);
    private static final Long SEND_TIME = 24 * 10L;
    private static final Long NO_DELAY = -1L;

    @Resource
    private DuccUtil duccUtil;
    @Autowired
    private OrderServiceRpc orderServiceRpc;


    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        // 查询问诊单信息
        DiagInfoDTO diagInfoDTO = null;
        try {
            Map<String, Object> param = sendMessageData.getParam();
            Long diagId = (Long) param.get("diagId");
            DiagQueryParam diagQueryParam = new DiagQueryParam();
            diagQueryParam.setDiagId(diagId);
            logger.info("ConvenientFollowUpDelayRuleImpl#executeRule -> executeRule.getNethpDiagInfoByDiagId 入参 diagQueryParam:{}", JsonUtil.toJSONString(diagQueryParam));
            diagInfoDTO = orderServiceRpc.getNethpDiagInfoByDiagId(new NhpClientInfo(), diagQueryParam);
            logger.info("ConvenientFollowUpDelayRuleImpl#executeRule -> executeRule.getNethpDiagInfoByDiagId 返回 result={}", JsonUtil.toJSONString(diagInfoDTO));
        } catch (Exception e) {
            logger.info("ConvenientFollowUpDelayRuleImpl#executeRule -> has error", e);
        }
        if (Objects.isNull(diagInfoDTO)) {
            logger.info("ConvenientFollowUpDelayRuleImpl#executeRule -> diagInfoDTO is null");
            return NO_DELAY;
        }
        // 场景值过滤
        InnerBusinessData innerBusinessDataInfo = diagInfoDTO.getInnerBusinessDataInfo();
        if (Objects.isNull(innerBusinessDataInfo)) {
            return NO_DELAY;
        }
        if (!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_SCENE_LIST, String.valueOf(innerBusinessDataInfo.getBusinessScene()))) {
            return NO_DELAY;
        }
        // 获取配置
        String sendSms = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_UP_SEND_SMS_HOURS, "");
        if (StringUtil.isBlank(sendSms)) {
            return SEND_TIME;
        }
        SessionRoundSendMessageHours sendMessageHours = JsonUtil.parseObject(sendSms, SessionRoundSendMessageHours.class);
        // 计算延时时间
        Long delaySecond = dateHandle(diagInfoDTO, sendMessageHours);
        logger.info("ConvenientFollowUpDelayRuleImpl#executeRule -> delaySecond={}", delaySecond);
        return delaySecond;
    }

    /**
     * 时间处理 by 凯哥奇妙逻辑
     */
    private Long dateHandle(DiagInfoDTO diagInfoDTO,SessionRoundSendMessageHours sendMessageHours){
        // 现在的时间 现在这个时间就是接诊时间
        Date replayTime = diagInfoDTO.getDiagnoseStartTime();
        Instant instant = replayTime.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDateTime localReplayTime = instant.atZone(zoneId).toLocalDateTime();
        // 现在的时间加上持续时间
        LocalDateTime localDateTimeFuture = localReplayTime.plusHours(Objects.isNull(sendMessageHours.getDelayHours()) ? SEND_TIME : sendMessageHours.getDelayHours());
        Integer futureHour = localDateTimeFuture.getHour();
        // 这里要有排序
        List<Integer> sendHours = sendMessageHours.getSendHours();
        if (CollectionUtil.isEmpty(sendHours)) {
            return subTime(localReplayTime, localDateTimeFuture);
        }
        // 如果包含期望时间直接时间相减返回
        if (sendHours.contains(futureHour)) {
            return subTime(localReplayTime, localDateTimeFuture);
        }
        // 如果发送的小时数再发送区间配置内 期望发送小时大于最小时间,小于最大时间
        if (sendHours.get(0) <= futureHour && futureHour <= sendHours.get(sendHours.size()-1)) {
            for (Integer h : sendHours) {
                // 找到大于目标小时的就近时间
                if (h > futureHour) {
                    // 最终发送事件=futureHour+(h-hour)
                    return subTime(localReplayTime,localDateTimeFuture.plusHours(h - futureHour));
                }
            }
        } else {
            // 期望发送时间不在预期发送小时区间内但是大于最大时间
            if (futureHour > sendHours.get(sendHours.size() - 1)) {
                // 要跨天发送,用24小时减期望小时+后一天的最小小时,就是最终发送时间
                return subTime(localReplayTime, localDateTimeFuture.plusHours(24 - futureHour + sendHours.get(0)));
            }
            // 期望发送时间不在预期发送小时区间内但是小于最小时间
            if (futureHour < sendHours.get(0)) {
                // 当天发送,用最小小时减去期望小时+期望时间就是最终发送时间
                return subTime(localReplayTime, localDateTimeFuture.plusHours(sendHours.get(0) - futureHour));
            }
        }
        return subTime(localReplayTime, localDateTimeFuture);
    }

    /**
     * 最终的时间减去接诊时间取S
     */
    private Long subTime(LocalDateTime time1,LocalDateTime time2){
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zdt = time1.atZone(zoneId);
        Date date1 = Date.from(zdt.toInstant());
        ZonedDateTime zdt1 = time2.atZone(zoneId);
        Date date2 = Date.from(zdt1.toInstant());
        long second = (date2.getTime() - date1.getTime()) / 1000;
        return second <= 0 ? SEND_TIME : second;
    }

}