package com.jd.newnethp.diag.front.center.test;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import org.junit.Test;
import org.slf4j.Logger;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Description:
 * @Author liliting1
 * @Date 2022/11/2 10:07 上午
 */

public class DateTest {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(DateTest.class);
    @Test
    public void test1(){
        List<Integer> time = Lists.newArrayList(20, 7);
       // List<Integer> time = Lists.newArrayList(7,20);

        Integer startHour = time.get(0);
        Integer endHour = time.get(1);
        LocalDateTime start = LocalDateTime.now().withHour(startHour).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = LocalDateTime.now().withHour(endHour).withMinute(0).withSecond(0).withNano(0);
        System.out.println(start+"--"+end);
//        if (startHour.compareTo(endHour) > 0) {
//            // 如果startHour > endHour 如[20,7 ]，就将start减一天
//           start = start.plusDays(-1);
//           end = end.plusDays(1);
//        }
        System.out.println(start);
        LocalDateTime now = LocalDateTime.now();
        System.out.println((start.isBefore(now) || Objects.equals(start, now))+"---"+(now.isBefore(end) || Objects.equals(end, now)));
        if ((start.isBefore(now) || Objects.equals(start, now)) || (now.isBefore(end) || Objects.equals(end, now))) {
            // start <= now <= end  命中
            System.out.println("命中");
        }
    }

    @Test
    public void test2(){

        Date startTime = DateUtil.parseDateWithPatterns("2022-11-11 23:20:00","yyyy-MM-dd HH:mm:ss");
        Date endTime = DateUtil.parseDateWithPatterns("2022-11-12 02:19:00","yyyy-MM-dd HH:mm:ss");
        System.out.println(DateUtil.isSameDay(startTime,endTime));
    }
}