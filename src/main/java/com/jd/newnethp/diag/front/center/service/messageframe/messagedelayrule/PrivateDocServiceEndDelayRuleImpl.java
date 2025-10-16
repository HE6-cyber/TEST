package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

/**
* 私人医生权益到期提醒消息发送延时规则
 * 在8:00AM~9:00AM之前，延时到8:00AM~9:00AM随机时间点发送
 * 在8:00AM~9:00AM之间，立即发送
 * 在8:00AM~9:00AM之后，延时到第二天的8:00AM~9:00AM随机时间点发送
* @Author : chenweixu3
* @Date: 2023/7/17 10:21
*/
@Slf4j
@Component("privateDocServiceEndDelayRule")
public class PrivateDocServiceEndDelayRuleImpl implements MessageDelayRuleService {

    /**
     * 消息可发送时间点开始（24小时制）
     */
    private final static int START_HOUR = 8;
    /**
     * 消息延时阈值（2分钟 单位秒）
     * 小于该值则改为立即发送
     */
    private final static int DELAY_LIMIT = 120;

    @Override
    public Long executeRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        long result;
        Date now = new Date();
        SimpleDateFormat format = new SimpleDateFormat("HH");
        int hourNow = Integer.parseInt(format.format(now));
        // 如果是在[0-8)点之间 则延时到[8-9]之间的随机时间发送
        if (hourNow < START_HOUR) {
            result = getRandomSendTime(now, false);
        }
        // 如果是在(9-24]之间，则延时到第二天的[8-9]之间的随机时间发送
        else if (hourNow > START_HOUR) {
            result = getRandomSendTime(now, true);
        }
        // 如果在[8-9]之间，则立即发送
        else {
            result = -1L;
        }
        // 如果最终计算出来的延时时间小于等于阈值，则改为立即发送
        if (result <= DELAY_LIMIT) {
            result = -1L;
        }
        log.info("PrivateDocServiceEndDelayRuleImpl#executeRule -> result:{}", result);
        return result;
    }

    /**
     * 获取随机发送时间，时间区间8-9点之间
     * @param now 当前时间
     * @param addOneDayFlag 是否向后加一天
     * @return 单位秒
     */
    private static long getRandomSendTime(Date now, boolean addOneDayFlag) {
        int hour = 8;
        int max = 59;
        int min = 0;
        Random r = new Random();
        int minutes = r.nextInt(max - min + 1) + min;
        int seconds = r.nextInt(max - min + 1) + min;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        if (addOneDayFlag) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minutes);
        calendar.set(Calendar.SECOND, seconds);
        return (calendar.getTime().getTime() - now.getTime()) / 1000L;
    }

    public static void main(String[] args) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        // 测试24小时对应发送时间
        int[] hour = new int[] {
            1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,0
        };
        Arrays.stream(hour).forEach(item -> {
            System.out.println(test24Hour(item));
        });
        // 测试获取随机发送时间
        // 8-9之前
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.HOUR_OF_DAY, 6);
        long randomSendTime = getRandomSendTime(calendar.getTime(), false) * 1000L;
        System.out.println("延时（秒）：" + getRandomSendTime(calendar.getTime(), false));
        System.out.println("延时到：" + sdf.format(calendar.getTime().getTime() + randomSendTime));
        // 8-9之后
        calendar.set(Calendar.HOUR_OF_DAY, 10);
        long randomSendTime1 = getRandomSendTime(calendar.getTime(), true) * 1000L;
        System.out.println("延时（秒）：" + getRandomSendTime(calendar.getTime(), true));
        System.out.println("延时到：" + sdf.format(calendar.getTime().getTime() + randomSendTime1));
    }

    private static String test24Hour(int hourNow) {
        // 如果是在[0-8)点之间 则延时到[8-9]之间的随机时间发送
        if (hourNow < START_HOUR) {
            return hourNow + " : 延时到[8-9]之间";
        }
        // 如果是在(9-24]之间，则延时到第二天的[8-9]之间的随机时间发送
        else if (hourNow > START_HOUR) {
            return hourNow + " : 延时到第二天的[8-9]之间";
        }
        // 如果在[8-9]之间，则立即发送
        else {
            return hourNow + " : 立即发送";
        }
    }

}