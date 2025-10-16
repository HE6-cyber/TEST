package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Objects;
import java.util.Random;

/**
 * desc:免打扰补发延时消息时间计算
 *
 * @author chenweixu3
 * @date 2023-11-22
 */
@Slf4j
@Component("disturbReissueDelayTimeRule")
public class DisturbReissueDelayTimeRuleImpl implements MessageDelayRuleService {
    
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        long result = -1L;
        try {
            int startHour = 23;
            int endHour = 6;
            String stringConfig = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "disturbReissueDelayTimeRule_config", "");
            if (StringUtil.isNotBlank(stringConfig)) {
                JSONObject jsonConfig = JsonUtil.parseObject(stringConfig);
                JSONObject businessConfig = (JSONObject) jsonConfig.get(messageConfig.getBusinessId());
                if (Objects.nonNull(businessConfig)) {
                    startHour = businessConfig.getInteger("startHour");
                    endHour = businessConfig.getInteger("endHour");
                }
            }
            Calendar now = Calendar.getInstance();
            boolean isDisturb = isDisturb(now, startHour, endHour);
            if (isDisturb) {
                result = getDelayTimeInSecond(now, startHour, endHour);
            }
        } catch (Exception e) {
            log.error("DisturbReissueDelayTimeRuleImpl#executeRule -> has error!，延时设置为-1", e);
        }
        log.info("DisturbReissueDelayTimeRuleImpl#executeRule -> result:{}", result);
        return result;
    }

    private static boolean isDisturb(Calendar now, int startHour, int endHour) {
        boolean result = Boolean.FALSE;
        // 7,7
        if (startHour == endHour) {
            if (Objects.equals(now.get(Calendar.HOUR_OF_DAY), startHour)) {
                result = Boolean.TRUE;
            }
        }
        // 23,7
        else if (startHour > endHour) {
            if (now.get(Calendar.HOUR_OF_DAY) >= startHour || now.get(Calendar.HOUR_OF_DAY) <= endHour) {
                result = Boolean.TRUE;
            }
        }
        // 7,10
        else {
            if (now.get(Calendar.HOUR_OF_DAY) >= startHour && now.get(Calendar.HOUR_OF_DAY) <= endHour) {
                result = Boolean.TRUE;
            }
        }
        return result;
    }

    private static long getDelayTimeInSecond(Calendar now, int startHour, int endHour) {
        long result = -1L;
        Calendar sendTime = Calendar.getInstance();
        int sendHour;
        boolean plusDay = false;
        // 7,7
        if (startHour == endHour) {
            sendHour = startHour + 1;
        }
        // 22,7
        else if (startHour > endHour) {
            sendHour = endHour + 1;
            if (now.get(Calendar.HOUR_OF_DAY) >= startHour) {
                plusDay = true;
            }
        }
        // 7,10
        else {
            sendHour = endHour + 1;
        }
        if (plusDay) {
            sendTime.add(Calendar.DAY_OF_MONTH, 1);
        }
        sendTime.set(Calendar.HOUR_OF_DAY, sendHour);
        int minutesMax = 9;
        int minutesMin = 0;
        int secondsMax = 59;
        int secondsMin = 0;
        Random r = new Random();
        int minutes = r.nextInt(minutesMax - minutesMin + 1) + minutesMin;
        int seconds = r.nextInt(secondsMax - secondsMin + 1) + secondsMin;
        sendTime.set(Calendar.MINUTE, minutes);
        sendTime.set(Calendar.SECOND, seconds);
        result = (sendTime.getTime().getTime() - now.getTime().getTime()) / 1000;
        return result < 35 ? -1L : result;
    }

    public static void main(String[] args) {
        for (int i = 0; i < 24; i++) {
            Calendar now = Calendar.getInstance();
            now.set(Calendar.HOUR_OF_DAY, i);
            boolean isDisturb = isDisturb(now, 23, 7);
            long delayTime = isDisturb ? getDelayTimeInSecond(now, 23, 7) : -1L;
            System.out.println("now:"+now.get(Calendar.HOUR_OF_DAY)+"isDisturb:"+isDisturb+",delayTime:"+delayTime);
        }
    }

}