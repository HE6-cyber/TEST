package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Objects;

/**
 * desc:免打扰时段判断#JudgeDisturbFunction{startHour,endHour}
 *
 * @author chenweixu3
 * @date 2023-11-22
 */
@Slf4j
@Service("ParseFunction_JudgeDisturbFunction")
public class JudgeDisturbFunction implements ParseFunction {

    @Override
    @JProfiler(jKey = "front.center.messageframe.parsefunctionimpl.JudgeDisturbFunction.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        log.info("JudgeDisturbFunction#execute -> param:{}", param);
        String result = Boolean.FALSE.toString();
        try {
            String[] paramsList = param.split(",");
            if (paramsList.length == 2) {
                Calendar now = Calendar.getInstance();
                int startHour = Integer.parseInt(paramsList[0]);
                int endHour = Integer.parseInt(paramsList[1]);
                // 7,7
                if (startHour == endHour) {
                    if (Objects.equals(now.get(Calendar.HOUR_OF_DAY), startHour)) {
                        result = Boolean.TRUE.toString();
                    }
                }
                // 23,7
                else if (startHour > endHour) {
                    if (now.get(Calendar.HOUR_OF_DAY) >= startHour || now.get(Calendar.HOUR_OF_DAY) <= endHour) {
                        result = Boolean.TRUE.toString();
                    }
                }
                // 7,10
                else {
                    if (now.get(Calendar.HOUR_OF_DAY) >= startHour && now.get(Calendar.HOUR_OF_DAY) <= endHour) {
                        result = Boolean.TRUE.toString();
                    }
                }
            }
        } catch (Exception e) {
            log.error("JudgeDisturbFunction#execute -> has error", e);
        }
        log.info("JudgeDisturbFunction#execute -> result {}", result);
        return result;
    }

    public static void main(String[] args) {
        for (int i = 0; i < 24; i++) {
            Calendar now = Calendar.getInstance();
            now.set(Calendar.HOUR_OF_DAY, i);
            test(now);
        }
    }

    private static void test(Calendar now) {
        String result = Boolean.FALSE.toString();
        String param = "23,7";
        String[] paramsList = param.split(",");
        if (paramsList.length == 2) {
            int startHour = Integer.parseInt(paramsList[0]);
            int endHour = Integer.parseInt(paramsList[1]);
            // 7,7
            if (startHour == endHour) {
                if (Objects.equals(now.get(Calendar.HOUR_OF_DAY), startHour)) {
                    result = Boolean.TRUE.toString();
                }
            }
            // 23,7
            else if (startHour > endHour) {
                if (now.get(Calendar.HOUR_OF_DAY) >= startHour || now.get(Calendar.HOUR_OF_DAY) <= endHour) {
                    result = Boolean.TRUE.toString();
                }
            }
            // 7,10
            else {
                if (now.get(Calendar.HOUR_OF_DAY) >= startHour && now.get(Calendar.HOUR_OF_DAY) <= endHour) {
                    result = Boolean.TRUE.toString();
                }
            }
        }
        System.out.println("now="+now.get(Calendar.HOUR_OF_DAY)+",是否免打扰："+result);
    }

}