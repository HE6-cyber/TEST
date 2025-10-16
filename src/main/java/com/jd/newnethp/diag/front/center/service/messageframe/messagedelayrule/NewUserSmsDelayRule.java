package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author chenweixu3
 * @date 2022/3/15 4:23 PM
 **/
@Component("newUserSmsDelayRule")
public class NewUserSmsDelayRule implements MessageDelayRuleService {

    private static final Logger logger = LogUtil.getLogger(NewUserSmsDelayRule.class);

    @Override
    public Long executeRule(SendMessageData messageDTO, MessageConfig messageConfig) {
        Date now = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);
        cal.add(Calendar.DAY_OF_MONTH, 3);
        cal.set(Calendar.HOUR_OF_DAY, getRandomHour());
        cal.set(Calendar.MINUTE, getRandomMS());
        cal.set(Calendar.SECOND, getRandomMS());
        Long result = (cal.getTimeInMillis() - now.getTime()) / 1000;
        logger.debug("NewUserSmsDelayRule#executeRule -> result={}", result);
        return result;
    }

    private static int getRandomHour() {
        int max = 20;
        int min = 18;
        Random r = new Random();
        return r.nextInt(max - min + 1) + min;
    }

    private static int getRandomMS() {
        int max = 59;
        int min = 0;
        Random r = new Random();
        return r.nextInt(max - min + 1) + min;
    }

    public static void main(String[] args) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < 10000; i++) {
//            Integer time = getRandomHour();
            Integer time = getRandomMS();
            if (map.containsKey(time)) {
                map.put(time, map.get(time) + 1);
            } else {
                map.put(time, 1);
            }
        }
        System.out.println(map);
    }

}